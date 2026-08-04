package com.example.pluginhost;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public interface IPlugin {
    void onCreate(Activity proxyActivity, android.content.Context pluginContext, Bundle savedInstanceState);
    View onCreateView();
    void onStart();
    void onResume();
    void onPause();
    void onStop();
    void onDestroy();
    void onActivityResult(int requestCode, int resultCode, Intent data);
}
