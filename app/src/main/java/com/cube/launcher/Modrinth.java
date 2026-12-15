package com.cube.launcher;
import org.json.*;
import java.io.File;
import java.net.URLEncoder;
public class Modrinth {
    public static final String[] TYPES = {"mod", "resourcepack", "shader"};
    public static final String[] DIRS = {"mods", "resourcepacks", "shaderpacks"};
    public static JSONArray search(String q, int typeIdx, String gameVersion, int offset) throws Exception {
        String facets = "[[\"project_type:" + TYPES[typeIdx] + "\"]" + (gameVersion.isEmpty() ? "" : ",[\"versions:" + gameVersion + "\"]") + "]";
        String url = "https://api.modrinth.com/v2/search?limit=20&offset=" + offset + "&query=" + URLEncoder.encode(q, "UTF-8")
            + "&facets=" + URLEncoder.encode(facets, "UTF-8");
        return new JSONObject(Net.get(url)).getJSONArray("hits");
    }
    public static String install(File gameDir, String projectId, int typeIdx, String gameVersion) throws Exception {
        String url = "https://api.modrinth.com/v2/project/" + projectId + "/version";
        String f = "";
        if (!gameVersion.isEmpty()) f += "game_versions=" + URLEncoder.encode("[\"" + gameVersion + "\"]", "UTF-8");
        if (typeIdx == 0) f += (f.isEmpty() ? "" : "&") + "loaders=" + URLEncoder.encode("[\"fabric\"]", "UTF-8");
        if (!f.isEmpty()) url += "?" + f;
        JSONArray vs = new JSONArray(Net.get(url));
        if (vs.length() == 0) throw new Exception("No compatible version");
        JSONArray files = vs.getJSONObject(0).getJSONArray("files");
        JSONObject file = files.getJSONObject(0);
        for (int i = 0; i < files.length(); i++) if (files.getJSONObject(i).optBoolean("primary")) file = files.getJSONObject(i);
        File out = new File(new File(gameDir, DIRS[typeIdx]), file.getString("filename"));
        Net.download(file.getString("url"), out, null);
        return out.getName();
    }
}
