package com.example.pluginhost;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Build;
import dalvik.system.DexClassLoader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * 最小 PluginManager：加载 apk -> 建立 DexClassLoader、Resources -> 提取 native lib（按 ABI）
 */
public class PluginManager {
    private static PluginManager sInstance;
    private final Context hostContext;

    public static synchronized PluginManager getInstance(Context ctx) {
        if (sInstance == null) sInstance = new PluginManager(ctx.getApplicationContext());
        return sInstance;
    }

    private PluginManager(Context ctx) { this.hostContext = ctx; }

    public static class PluginApk {
        public DexClassLoader classLoader;
        public Resources resources;
        public AssetManager assetManager;
        public String apkPath;
        public File nativeLibDir;
    }

    public PluginApk loadPlugin(String apkPath) throws Exception {
        File apkFile = new File(apkPath);
        if (!apkFile.exists()) throw new IllegalArgumentException("apk not found: " + apkPath);

        File optDir = hostContext.getDir("plugin_opt", Context.MODE_PRIVATE);
        File libDir = hostContext.getDir("plugin_lib", Context.MODE_PRIVATE);

        DexClassLoader dLoader = new DexClassLoader(
                apkFile.getAbsolutePath(),
                optDir.getAbsolutePath(),
                libDir.getAbsolutePath(),
                hostContext.getClassLoader()
        );

        AssetManager assetManager = AssetManager.class.newInstance();
        Method m = AssetManager.class.getMethod("addAssetPath", String.class);
        m.invoke(assetManager, apkFile.getAbsolutePath());
        Resources hostRes = hostContext.getResources();
        Resources pluginRes = new Resources(assetManager, hostRes.getDisplayMetrics(), hostRes.getConfiguration());

        extractNativeLibsForBestAbi(apkFile, libDir);

        PluginApk pkg = new PluginApk();
        pkg.classLoader = dLoader;
        pkg.resources = pluginRes;
        pkg.assetManager = assetManager;
        pkg.apkPath = apkFile.getAbsolutePath();
        pkg.nativeLibDir = libDir;
        return pkg;
    }

    private void extractNativeLibsForBestAbi(File apkFile, File destDir) throws Exception {
        if (!destDir.exists()) destDir.mkdirs();
        String[] supported = Build.SUPPORTED_ABIS;
        ZipFile zip = new ZipFile(apkFile);
        for (String abi : supported) {
            boolean found = false;
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (name.startsWith("lib/" + abi + "/") && name.endsWith(".so")) {
                    found = true;
                    String fileName = name.substring(name.lastIndexOf('/') + 1);
                    File out = new File(destDir, fileName);
                    try (InputStream is = zip.getInputStream(e);
                         FileOutputStream fos = new FileOutputStream(out)) {
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = is.read(buf)) > 0) fos.write(buf, 0, r);
                    }
                }
            }
            if (found) { zip.close(); return; }
            zip.close();
            zip = new ZipFile(apkFile);
        }
        zip.close();
    }

    public void loadAllNativeLibs(PluginApk pkg) {
        File dir = pkg.nativeLibDir;
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.getName().endsWith(".so")) {
                try { System.load(f.getAbsolutePath()); } catch (UnsatisfiedLinkError e) { e.printStackTrace(); }
            }
        }
    }

    public ContextWrapper createPluginContext(Context host, PluginApk pkg) {
        return new PluginContextWrapper(host, pkg.classLoader, pkg.assetManager, pkg.resources);
    }

    private static class PluginContextWrapper extends ContextWrapper {
        private final DexClassLoader cl;
        private final AssetManager am;
        private final Resources res;

        PluginContextWrapper(Context base, DexClassLoader cl, AssetManager am, Resources res) {
            super(base);
            this.cl = cl;
            this.am = am;
            this.res = res;
        }

        @Override public Resources getResources() { return res; }
        @Override public AssetManager getAssets() { return am; }
        @Override public ClassLoader getClassLoader() { return cl; }
    }
}
