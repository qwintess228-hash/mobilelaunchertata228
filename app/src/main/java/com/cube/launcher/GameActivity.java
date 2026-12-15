package com.cube.launcher;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
public class GameActivity extends Activity {
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        FrameLayout root = new FrameLayout(this);
        SurfaceView sv = new SurfaceView(this);
        root.addView(sv);
        ControlsView cv = new ControlsView(this, false);
        cv.sink = new ControlsView.KeySink() {
            public void key(String k, boolean down){ GameBridge.sendKey(k, down); }
            public void look(float dx, float dy){ GameBridge.sendLook(dx, dy); }
        };
        root.addView(cv);
        setContentView(root);
        GameBridge.attach(this, sv, getIntent().getStringExtra("version"));
    }
}
