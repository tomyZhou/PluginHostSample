package com.example.pluginhost;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.Nullable;

public class ProxyActivity extends Activity {
    public static final String EXTRA_APK_PATH = "extra_apk_path";
    public static final String EXTRA_PLUGIN_CLASS = "extra_plugin_class";

    private PluginManager.PluginApk pluginApk;
    private IPlugin pluginInstance;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String apkPath = getIntent().getStringExtra(EXTRA_APK_PATH);
        String pluginClass = getIntent().getStringExtra(EXTRA_PLUGIN_CLASS);

        try {
            PluginManager pm = PluginManager.getInstance(this);
            pluginApk = pm.loadPlugin(apkPath);

            // 若插件包含 native 库，宿主可选择在加载完 apk 后立刻加载
            pm.loadAllNativeLibs(pluginApk);

            android.content.Context pluginCtx = pm.createPluginContext(this, pluginApk);
            Class<?> clazz = pluginApk.classLoader.loadClass(pluginClass);
            Object obj = clazz.getDeclaredConstructor().newInstance();
            if (!(obj instanceof IPlugin)) throw new RuntimeException("plugin class must implement IPlugin");
            pluginInstance = (IPlugin) obj;

            pluginInstance.onCreate(this, pluginCtx, savedInstanceState);
            View v = pluginInstance.onCreateView();
            if (v != null) setContentView(v);
            else setContentView(new android.widget.FrameLayout(this));
            pluginInstance.onStart();
            pluginInstance.onResume();
        } catch (Exception ex) {
            ex.printStackTrace();
            finish();
        }
    }

    @Override protected void onStart() { super.onStart(); if (pluginInstance != null) pluginInstance.onStart(); }
    @Override protected void onResume() { super.onResume(); if (pluginInstance != null) pluginInstance.onResume(); }
    @Override protected void onPause()  { if (pluginInstance != null) pluginInstance.onPause(); super.onPause(); }
    @Override protected void onStop()   { if (pluginInstance != null) pluginInstance.onStop(); super.onStop(); }
    @Override protected void onDestroy(){ if (pluginInstance != null) pluginInstance.onDestroy(); super.onDestroy(); }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (pluginInstance != null) pluginInstance.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }
}
