package com.cube.launcher;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import android.os.*;
public class Net {
    public static final ExecutorService POOL = Executors.newFixedThreadPool(4);
    static final Handler MAIN = new Handler(Looper.getMainLooper());
    public static void ui(Runnable r){ MAIN.post(r); }
    public interface Task<T>{ T run() throws Exception; }
    public interface Done<T>{ void ok(T v); void fail(Exception e); }
    public static <T> void async(Task<T> t, Done<T> d){
        POOL.execute(() -> { try { T v = t.run(); ui(() -> d.ok(v)); } catch (Exception e){ ui(() -> d.fail(e)); } });
    }
    public static String request(String method, String url, String body, String contentType, String bearer) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000); c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "CubeLauncher/1.0 (android)");
        c.setRequestProperty("Accept", "application/json");
        if (bearer != null) c.setRequestProperty("Authorization", "Bearer " + bearer);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", contentType);
            try (OutputStream o = c.getOutputStream()) { o.write(body.getBytes(StandardCharsets.UTF_8)); }
        }
        int code = c.getResponseCode();
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        String s = in == null ? "" : read(in);
        if (code >= 400 && !url.contains("/token")) throw new IOException("HTTP " + code + ": " + s);
        return s;
    }
    public static String get(String url) throws IOException { return request("GET", url, null, null, null); }
    static String read(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] buf = new byte[8192]; int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        return b.toString("UTF-8");
    }
    public interface Progress { void on(long done, long total); }
    public static void download(String url, File out, Progress p) throws IOException {
        out.getParentFile().mkdirs();
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "CubeLauncher/1.0 (android)");
        long total = c.getContentLengthLong(), done = 0;
        File tmp = new File(out.getPath() + ".part");
        try (InputStream in = new BufferedInputStream(c.getInputStream(), 65536); OutputStream o = new FileOutputStream(tmp)) {
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) { o.write(buf, 0, n); done += n; if (p != null) p.on(done, total); }
        }
        if (!tmp.renameTo(out)) throw new IOException("rename failed");
    }
}
