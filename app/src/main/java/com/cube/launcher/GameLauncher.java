package com.cube.launcher;
import android.content.Context;
import java.io.File;
import java.util.*;
public class GameLauncher {
    public static File gameDir(Context c){ return new File(c.getExternalFilesDir(null), "game"); }
    public static File runtimeJava(Context c){ return new File(c.getFilesDir(), "runtime/bin/java"); }
    public static List<String> buildCommand(Context c, Account a, String version, int ramMb, String mainClass, String classpath){
        File gd = gameDir(c);
        List<String> cmd = new ArrayList<>();
        cmd.add(runtimeJava(c).getAbsolutePath());
        cmd.add("-Xms" + Math.max(256, ramMb / 2) + "M"); cmd.add("-Xmx" + ramMb + "M");
        cmd.add("-XX:+UseSerialGC"); cmd.add("-XX:TieredStopAtLevel=1"); cmd.add("-Xshare:auto");
        cmd.add("-XX:+DisableExplicitGC"); cmd.add("-Dfile.encoding=UTF-8");
        cmd.add("-cp"); cmd.add(classpath); cmd.add(mainClass);
        cmd.addAll(Arrays.asList("--username", a.name, "--uuid", a.uuid.replace("-", ""), "--accessToken", a.token,
            "--userType", a.type.equals("microsoft") ? "msa" : "legacy", "--version", version,
            "--gameDir", gd.getAbsolutePath(), "--assetsDir", new File(gd, "assets").getAbsolutePath(), "--assetIndex", version));
        return cmd;
    }
    public static boolean runtimeInstalled(Context c){ return runtimeJava(c).exists(); }
    public static Process start(Context c, List<String> cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(gameDir(c)); pb.redirectErrorStream(true);
        pb.redirectOutput(new File(gameDir(c), "latest.log"));
        return pb.start();
    }
}
