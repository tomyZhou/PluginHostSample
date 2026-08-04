package com.example.pluginhost;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int REQ_PICK_APK = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Button btn = new Button(this);
        btn.setText("Load plugin APK and start");
        btn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQ_PICK_APK);
        });
        setContentView(btn);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PICK_APK && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            try {
                File out = new File(getFilesDir(), "plugin.apk");
                try (InputStream is = getContentResolver().openInputStream(uri);
                     FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = is.read(buf)) > 0) fos.write(buf, 0, r);
                }
                Intent i = new Intent(this, ProxyActivity.class);
                i.putExtra(ProxyActivity.EXTRA_APK_PATH, out.getAbsolutePath());
                i.putExtra(ProxyActivity.EXTRA_PLUGIN_CLASS, "com.cocosplugin.PluginEntry");
                startActivity(i);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}
