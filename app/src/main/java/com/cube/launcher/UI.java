package com.cube.launcher;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public class UI {
    public static final int BG = 0xFF121218, CARD = 0xFF1E1E2A, ACCENT = 0xFF6C5CE7, TEXT = 0xFFEDEDF5, SUB = 0xFF9A9AB0;
    public static int dp(Context c, int v){ return (int)(v * c.getResources().getDisplayMetrics().density); }
    public static GradientDrawable round(int color, int r){ GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(r); return g; }
    public static TextView text(Context c, String s, int sp, int color, boolean bold){
        TextView t = new TextView(c); t.setText(s); t.setTextSize(sp); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    public static Button button(Context c, String s, View.OnClickListener l){
        Button b = new Button(c); b.setText(s); b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setBackground(round(ACCENT, dp(c, 14))); b.setOnClickListener(l);
        b.setPadding(dp(c, 16), dp(c, 8), dp(c, 16), dp(c, 8)); return b;
    }
    public static EditText input(Context c, String hint){
        EditText e = new EditText(c); e.setHint(hint); e.setHintTextColor(SUB); e.setTextColor(TEXT);
        e.setBackground(round(CARD, dp(c, 12))); e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12)); e.setSingleLine(true); return e;
    }
    public static LinearLayout card(Context c){
        LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(round(CARD, dp(c, 18))); int p = dp(c, 14); l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 0, 0, dp(c, 10)); l.setLayoutParams(lp); return l;
    }
    public static LinearLayout page(Context c){
        LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); int p = dp(c, 14); l.setPadding(p, p, p, p); return l;
    }
    public static void toast(Context c, String s){ Toast.makeText(c, s, Toast.LENGTH_LONG).show(); }
    public static Bitmap head(String path){
        Bitmap s = BitmapFactory.decodeFile(path); if (s == null || s.getWidth() < 64) return null;
        Bitmap h = Bitmap.createBitmap(s, 8, 8, 8, 8);
        Bitmap o = Bitmap.createBitmap(s, 40, 8, 8, 8);
        Bitmap out = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888); Canvas cv = new Canvas(out);
        cv.drawBitmap(h, 0, 0, null); cv.drawBitmap(o, 0, 0, null);
        return Bitmap.createScaledBitmap(out, 96, 96, false);
    }
}
