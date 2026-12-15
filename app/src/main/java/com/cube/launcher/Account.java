package com.cube.launcher;
import android.content.*;
import org.json.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class Account {
    public String name, uuid, type = "offline", token = "0", skinPath = "";
    public static String offlineUuid(String name){
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString();
    }
    public static Account offline(String name){ Account a = new Account(); a.name = name; a.uuid = offlineUuid(name); return a; }
    JSONObject toJson() throws JSONException {
        return new JSONObject().put("name", name).put("uuid", uuid).put("type", type).put("token", token).put("skin", skinPath);
    }
    static Account from(JSONObject o){
        Account a = new Account(); a.name = o.optString("name"); a.uuid = o.optString("uuid");
        a.type = o.optString("type"); a.token = o.optString("token"); a.skinPath = o.optString("skin"); return a;
    }
    static SharedPreferences sp(Context c){ return c.getSharedPreferences("cfg", 0); }
    public static List<Account> all(Context c){
        List<Account> l = new ArrayList<>();
        try { JSONArray a = new JSONArray(sp(c).getString("accounts", "[]"));
            for (int i = 0; i < a.length(); i++) l.add(from(a.getJSONObject(i))); } catch (Exception ignored) {}
        return l;
    }
    public static void saveAll(Context c, List<Account> l){
        try { JSONArray a = new JSONArray(); for (Account x : l) a.put(x.toJson());
            sp(c).edit().putString("accounts", a.toString()).apply(); } catch (Exception ignored) {}
    }
    public static int selected(Context c){ return sp(c).getInt("sel", 0); }
    public static void select(Context c, int i){ sp(c).edit().putInt("sel", i).apply(); }
    public static Account current(Context c){
        List<Account> l = all(c); if (l.isEmpty()) return null;
        int i = selected(c); return l.get(Math.min(i, l.size() - 1));
    }
}
