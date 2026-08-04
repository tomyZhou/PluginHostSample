package com.cocosplugin;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.example.pluginhost.IPlugin;

/**
 * 插件示例入口。真实集成时，把这里替换为 Cocos 初始化流程并返回 Cocos 提供的 View（SurfaceView/GLSurfaceView）。
 */
public class PluginEntry implements IPlugin {
    private SurfaceView surfaceView;
    private Context pluginContext;

    @Override
    public void onCreate(Activity proxyActivity, Context pluginContext, Bundle savedInstanceState) {
        this.pluginContext = pluginContext;
        surfaceView = new SurfaceView(pluginContext);
        surfaceView.setBackgroundColor(Color.rgb(30, 150, 200));
    }

    @Override
    public View onCreateView() {
        FrameLayout layout = new FrameLayout(pluginContext);
        layout.addView(surfaceView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        TextView tv = new TextView(pluginContext);
        tv.setText("Plugin (Cocos) Loaded");
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(22);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        layout.addView(tv, lp);
        return layout;
    }

    @Override public void onStart() {}
    @Override public void onResume() {}
    @Override public void onPause() {}
    @Override public void onStop() {}
    @Override public void onDestroy() {}
    @Override public void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {}
}
