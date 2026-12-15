package com.cube.launcher;
import android.app.Activity;
import android.view.SurfaceView;
import android.widget.Toast;
public class GameBridge {
    // Hook point: forward input to the GLFW/LWJGL native layer of your rendering backend.
    public static void attach(Activity a, SurfaceView sv, String version){
        if (!GameLauncher.runtimeInstalled(a))
            Toast.makeText(a, "Java runtime not installed in files/runtime. Add a JRE + LWJGL/GL bridge.", Toast.LENGTH_LONG).show();
    }
    public static void sendKey(String key, boolean down){ /* native: glfwKey(key, down) */ }
    public static void sendLook(float dx, float dy){ /* native: glfwCursorPos delta */ }
}
