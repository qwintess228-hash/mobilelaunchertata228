package com.cube.launcher;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
    FrameLayout content; LinearLayout nav;
    LinearLayout accList; ImageView skinPreview; String selectedVersion = "";
    Spinner versionSpin; TextView status;
    static final int PICK_SKIN = 7;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(UI.BG); getWindow().setNavigationBarColor(UI.BG);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(UI.BG);
        content = new FrameLayout(this); root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        nav = new LinearLayout(this); nav.setBackgroundColor(UI.CARD);
        String[] tabs = {"Play", "Accounts", "Browse", "Controls"};
        for (int i = 0; i < tabs.length; i++) { final int k = i;
            TextView t = UI.text(this, tabs[i], 14, UI.TEXT, true); t.setGravity(Gravity.CENTER);
            t.setPadding(0, UI.dp(this, 16), 0, UI.dp(this, 16)); t.setOnClickListener(v -> show(k));
            nav.addView(t, new LinearLayout.LayoutParams(0, -2, 1)); }
        root.addView(nav); setContentView(root);
        if (Account.all(this).isEmpty()) show(1); else show(0);
    }
    void show(int i){
        content.removeAllViews();
        for (int k = 0; k < nav.getChildCount(); k++) ((TextView) nav.getChildAt(k)).setTextColor(k == i ? UI.ACCENT : UI.SUB);
        ScrollView sv = new ScrollView(this);
        View v = i == 0 ? playPage() : i == 1 ? accountPage() : i == 2 ? browsePage() : controlsPage();
        if (i == 2) content.addView(v); else { sv.addView(v); content.addView(sv); }
    }
    View playPage(){
        LinearLayout p = UI.page(this);
        p.addView(UI.text(this, "Cube Launcher", 28, UI.TEXT, true));
        Account a = Account.current(this);
        LinearLayout c1 = UI.card(this);
        c1.addView(UI.text(this, a == null ? "No account" : a.name + "  (" + a.type + ")", 18, UI.TEXT, true));
        c1.addView(UI.text(this, a == null ? "Add one in Accounts" : a.uuid, 11, UI.SUB, false));
        p.addView(c1);
        LinearLayout c2 = UI.card(this);
        c2.addView(UI.text(this, "Version", 14, UI.SUB, false));
        versionSpin = new Spinner(this); c2.addView(versionSpin);
        final EditText ram = UI.input(this, "RAM, MB"); ram.setText(String.valueOf(Account.sp(this).getInt("ram", 1536)));
        ram.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); c2.addView(ram);
        status = UI.text(this, "", 12, UI.SUB, false); c2.addView(status);
        p.addView(c2);
        final List<String> ids = new ArrayList<>();
        Net.async(() -> { JSONArray vs = new JSONObject(Net.get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")).getJSONArray("versions");
            JSONArray out = new JSONArray(); for (int i = 0; i < vs.length(); i++) if (vs.getJSONObject(i).getString("type").equals("release")) out.put(vs.getJSONObject(i)); return out; },
            new Net.Done<JSONArray>() {
                public void ok(JSONArray vs){ try { for (int i = 0; i < vs.length(); i++) ids.add(vs.getJSONObject(i).getString("id"));
                    versionSpin.setAdapter(new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_dropdown_item, ids));
                    selectedVersion = ids.get(0); versionSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        public void onItemSelected(AdapterView<?> pa, View v, int pos, long id){ selectedVersion = ids.get(pos); }
                        public void onNothingSelected(AdapterView<?> pa){} }); } catch (Exception ignored) {} }
                public void fail(Exception e){ status.setText("Offline: " + e.getMessage()); } });
        p.addView(UI.button(this, "Download & Play", v -> {
            if (selectedVersion.isEmpty()) return;
            int r = 1536; try { r = Integer.parseInt(ram.getText().toString()); } catch (Exception ignored) {}
            Account.sp(this).edit().putInt("ram", r).apply();
            downloadAndPlay(selectedVersion); }));
        return p;
    }
    void downloadAndPlay(final String ver){
        if (Account.current(this) == null) { UI.toast(this, "Add an account first"); return; }
        Net.async(() -> {
            JSONArray vs = new JSONObject(Net.get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")).getJSONArray("versions");
            String url = null; for (int i = 0; i < vs.length(); i++) if (vs.getJSONObject(i).getString("id").equals(ver)) url = vs.getJSONObject(i).getString("url");
            JSONObject meta = new JSONObject(Net.get(url));
            File jar = new File(GameLauncher.gameDir(this), "versions/" + ver + "/" + ver + ".jar");
            if (!jar.exists()) Net.download(meta.getJSONObject("downloads").getJSONObject("client").getString("url"), jar,
                (d, t) -> Net.ui(() -> status.setText("Downloading " + (d * 100 / Math.max(1, t)) + "%")));
            return ver; },
            new Net.Done<String>() {
                public void ok(String v){ status.setText("Ready"); startActivity(new Intent(MainActivity.this, GameActivity.class).putExtra("version", v)); }
                public void fail(Exception e){ status.setText("Error: " + e.getMessage()); } });
    }
    View accountPage(){
        LinearLayout p = UI.page(this);
        p.addView(UI.text(this, "Accounts", 26, UI.TEXT, true));
        LinearLayout off = UI.card(this);
        off.addView(UI.text(this, "Offline account", 16, UI.TEXT, true));
        final EditText nick = UI.input(this, "Nickname"); off.addView(nick);
        off.addView(UI.button(this, "Add offline", v -> {
            String n = nick.getText().toString().trim();
            if (!n.matches("[A-Za-z0-9_]{3,16}")) { UI.toast(this, "3-16 chars: letters, digits, _"); return; }
            List<Account> l = Account.all(this); l.add(Account.offline(n)); Account.saveAll(this, l); show(1); }));
        p.addView(off);
        LinearLayout ms = UI.card(this);
        ms.addView(UI.text(this, "Microsoft account", 16, UI.TEXT, true));
        final EditText cid = UI.input(this, "Azure Application (client) ID"); cid.setText(Account.sp(this).getString("cid", "")); ms.addView(cid);
        final TextView code = UI.text(this, "", 14, UI.SUB, false); ms.addView(code);
        ms.addView(UI.button(this, "Sign in with Microsoft", v -> {
            final String id = cid.getText().toString().trim(); Account.sp(this).edit().putString("cid", id).apply();
            Net.async(() -> MicrosoftAuth.startDeviceCode(id), new Net.Done<JSONObject>() {
                public void ok(final JSONObject dc){
                    code.setText("Open " + dc.optString("verification_uri") + " and enter code: " + dc.optString("user_code"));
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dc.optString("verification_uri"))));
                    Net.async(() -> MicrosoftAuth.finish(id, dc), new Net.Done<Account>() {
                        public void ok(Account a){ List<Account> l = Account.all(MainActivity.this); l.add(a); Account.saveAll(MainActivity.this, l); show(1); }
                        public void fail(Exception e){ code.setText("Failed: " + e.getMessage()); } }); }
                public void fail(Exception e){ code.setText("Failed: " + e.getMessage()); } }); }));
        p.addView(ms);
        List<Account> all = Account.all(this); int sel = Account.selected(this);
        for (int i = 0; i < all.size(); i++) { final int k = i; final Account a = all.get(i);
            LinearLayout row = UI.card(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            ImageView h = new ImageView(this); Bitmap hb = a.skinPath.isEmpty() ? null : UI.head(a.skinPath);
            if (hb != null) h.setImageBitmap(hb); else h.setBackground(UI.round(UI.ACCENT, UI.dp(this, 10)));
            row.addView(h, new LinearLayout.LayoutParams(UI.dp(this, 48), UI.dp(this, 48)));
            LinearLayout info = new LinearLayout(this); info.setOrientation(LinearLayout.VERTICAL); info.setPadding(UI.dp(this, 12), 0, 0, 0);
            info.addView(UI.text(this, a.name + (k == sel ? "  ✓" : ""), 16, UI.TEXT, true)); info.addView(UI.text(this, a.type, 12, UI.SUB, false));
            row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            row.setOnClickListener(v -> { Account.select(this, k); show(1); });
            row.setOnLongClickListener(v -> { new AlertDialog.Builder(this).setItems(new String[]{"Choose skin (PNG 64x64)", "Delete"}, (d, w) -> {
                if (w == 0) { Account.select(this, k); Intent it = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/png");
                    startActivityForResult(it, PICK_SKIN); }
                else { List<Account> l = Account.all(this); l.remove(k); Account.saveAll(this, l); show(1); } }).show(); return true; });
            p.addView(row); }
        p.addView(UI.text(this, "Tap = select, long press = skin / delete", 12, UI.SUB, false));
        return p;
    }
    @Override protected void onActivityResult(int rq, int rs, Intent d){
        if (rq == PICK_SKIN && rs == RESULT_OK && d != null) {
            try { List<Account> l = Account.all(this); Account a = l.get(Account.selected(this));
                File f = new File(getFilesDir(), "skins/" + a.name + ".png"); f.getParentFile().mkdirs();
                try (InputStream in = getContentResolver().openInputStream(d.getData()); OutputStream o = new FileOutputStream(f)) {
                    byte[] buf = new byte[8192]; int n; while ((n = in.read(buf)) > 0) o.write(buf, 0, n); }
                a.skinPath = f.getAbsolutePath(); Account.saveAll(this, l); show(1);
            } catch (Exception e) { UI.toast(this, "Skin error: " + e.getMessage()); }
        }
    }
    View browsePage(){
        LinearLayout p = UI.page(this);
        p.addView(UI.text(this, "Modrinth", 26, UI.TEXT, true));
        final Spinner type = new Spinner(this);
        type.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Mods", "Resource packs", "Shaders"}));
        p.addView(type);
        final EditText q = UI.input(this, "Search..."); p.addView(q);
        final EditText gv = UI.input(this, "Game version (optional, e.g. 1.20.1)"); p.addView(gv);
        final ListView lv = new ListView(this); lv.setDividerHeight(0);
        final List<JSONObject> items = new ArrayList<>();
        final BaseAdapter ad = new BaseAdapter() {
            public int getCount(){ return items.size(); } public Object getItem(int i){ return items.get(i); } public long getItemId(int i){ return i; }
            public View getView(int i, View cv, ViewGroup pa){
                JSONObject o = items.get(i); LinearLayout c = UI.card(MainActivity.this);
                c.addView(UI.text(MainActivity.this, o.optString("title"), 16, UI.TEXT, true));
                c.addView(UI.text(MainActivity.this, o.optString("description"), 12, UI.SUB, false));
                c.addView(UI.text(MainActivity.this, "⬇ " + o.optInt("downloads"), 11, UI.ACCENT, false));
                AbsListView.LayoutParams lp = new AbsListView.LayoutParams(-1, -2); c.setLayoutParams(lp); return c; }
        };
        lv.setAdapter(ad);
        lv.setOnItemClickListener((pa, v, pos, id) -> {
            final JSONObject o = items.get(pos); final int t = type.getSelectedItemPosition();
            Net.async(() -> Modrinth.install(GameLauncher.gameDir(this), o.getString("project_id"), t, gv.getText().toString().trim()),
                new Net.Done<String>() { public void ok(String n){ UI.toast(MainActivity.this, "Installed: " + n); }
                    public void fail(Exception e){ UI.toast(MainActivity.this, e.getMessage()); } });
            UI.toast(this, "Downloading..."); });
        p.addView(UI.button(this, "Search", v -> Net.async(() -> Modrinth.search(q.getText().toString(), type.getSelectedItemPosition(), gv.getText().toString().trim(), 0),
            new Net.Done<JSONArray>() { public void ok(JSONArray h){ items.clear(); for (int i = 0; i < h.length(); i++) items.add(h.optJSONObject(i)); ad.notifyDataSetChanged(); }
                public void fail(Exception e){ UI.toast(MainActivity.this, e.getMessage()); } })));
        p.addView(lv, new LinearLayout.LayoutParams(-1, 0, 1));
        p.addView(UI.text(this, "Tap an item to install the newest compatible file", 11, UI.SUB, false));
        return p;
    }
    View controlsPage(){
        LinearLayout p = new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL);
        final ControlsView cv = new ControlsView(this, true);
        LinearLayout bar = new LinearLayout(this); bar.setPadding(8, 8, 8, 8);
        bar.addView(UI.button(this, "Add", v -> {
            final EditText l = UI.input(this, "Label"); final EditText k = UI.input(this, "Key: W, SPACE, F5, MOUSE0...");
            LinearLayout w = UI.page(this); w.addView(l); w.addView(k);
            new AlertDialog.Builder(this).setView(w).setPositiveButton("Add", (d, x) -> cv.addButton(l.getText().toString(), k.getText().toString().toUpperCase())).show(); }));
        bar.addView(UI.button(this, "Size", v -> cv.sizeDialog()));
        bar.addView(UI.button(this, "Delete", v -> cv.deleteDialog()));
        bar.addView(UI.button(this, "Reset", v -> cv.reset()));
        p.addView(bar); p.addView(cv, new LinearLayout.LayoutParams(-1, 0, 1));
        return p;
    }
}
