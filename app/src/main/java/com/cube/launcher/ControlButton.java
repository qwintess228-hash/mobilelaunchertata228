package com.cube.launcher;
import org.json.*;
import java.util.*;
public class ControlButton {
    public String label, key; public float x, y, size;
    public ControlButton(String label, String key, float x, float y, float size){ this.label=label; this.key=key; this.x=x; this.y=y; this.size=size; }
    public static String toJson(List<ControlButton> l){
        JSONArray a = new JSONArray();
        try { for (ControlButton b : l) a.put(new JSONObject().put("l", b.label).put("k", b.key).put("x", b.x).put("y", b.y).put("s", b.size)); } catch (Exception ignored) {}
        return a.toString();
    }
    public static List<ControlButton> fromJson(String s){
        List<ControlButton> l = new ArrayList<>();
        try { JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i);
                l.add(new ControlButton(o.getString("l"), o.getString("k"), (float) o.getDouble("x"), (float) o.getDouble("y"), (float) o.getDouble("s"))); }
        } catch (Exception ignored) {}
        return l;
    }
    public static List<ControlButton> defaults(){
        List<ControlButton> l = new ArrayList<>();
        l.add(new ControlButton("W","W",.11f,.52f,.09f)); l.add(new ControlButton("A","A",.04f,.68f,.09f));
        l.add(new ControlButton("S","S",.11f,.84f,.09f)); l.add(new ControlButton("D","D",.18f,.68f,.09f));
        l.add(new ControlButton("JUMP","SPACE",.86f,.68f,.10f)); l.add(new ControlButton("SNEAK","LSHIFT",.74f,.84f,.09f));
        l.add(new ControlButton("INV","E",.74f,.10f,.07f)); l.add(new ControlButton("CHAT","T",.84f,.10f,.07f));
        l.add(new ControlButton("MENU","ESC",.94f,.06f,.06f));
        l.add(new ControlButton("ATK","MOUSE0",.90f,.45f,.09f)); l.add(new ControlButton("USE","MOUSE1",.78f,.55f,.09f));
        return l;
    }
}
