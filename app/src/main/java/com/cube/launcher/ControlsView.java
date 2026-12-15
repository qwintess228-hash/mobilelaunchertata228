package com.cube.launcher;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class ControlsView extends View {
    public interface KeySink { void key(String key, boolean down); void look(float dx, float dy); }
    public boolean editMode; public KeySink sink;
    public List<ControlButton> buttons;
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG), text = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Map<Integer, ControlButton> held = new HashMap<>();
    final Map<Integer, float[]> lookPtr = new HashMap<>();
    ControlButton dragging; float offX, offY;
    public ControlsView(Context c, boolean edit){
        super(c); editMode = edit;
        buttons = ControlButton.fromJson(Account.sp(c).getString("controls", ""));
        if (buttons.isEmpty()) buttons = ControlButton.defaults();
        stroke.setStyle(Paint.Style.STROKE); stroke.setStrokeWidth(4); stroke.setColor(0xFF6C5CE7);
        text.setColor(Color.WHITE); text.setTextAlign(Paint.Align.CENTER); text.setFakeBoldText(true);
    }
    public void save(){ Account.sp(getContext()).edit().putString("controls", ControlButton.toJson(buttons)).apply(); }
    public void reset(){ buttons = ControlButton.defaults(); save(); invalidate(); }
    public void addButton(String label, String key){ buttons.add(new ControlButton(label, key, .5f, .5f, .09f)); save(); invalidate(); }
    float px(ControlButton b){ return b.x * getWidth(); }
    float py(ControlButton b){ return b.y * getHeight(); }
    float rad(ControlButton b){ return b.size * getHeight(); }
    @Override protected void onDraw(Canvas c){
        if (editMode) c.drawColor(0xFF15151F);
        for (ControlButton b : buttons) {
            boolean down = held.containsValue(b);
            fill.setColor(down ? 0xAA6C5CE7 : 0x66000000);
            c.drawCircle(px(b), py(b), rad(b), fill); c.drawCircle(px(b), py(b), rad(b), stroke);
            text.setTextSize(rad(b) * (b.label.length() > 2 ? .5f : .8f));
            c.drawText(b.label, px(b), py(b) + text.getTextSize() * .35f, text);
        }
    }
    ControlButton hit(float x, float y){
        for (int i = buttons.size() - 1; i >= 0; i--) { ControlButton b = buttons.get(i);
            float dx = x - px(b), dy = y - py(b); if (dx*dx + dy*dy <= rad(b)*rad(b)) return b; }
        return null;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        int a = e.getActionMasked(), idx = e.getActionIndex(), id = e.getPointerId(idx);
        if (editMode) {
            if (a == MotionEvent.ACTION_DOWN) { dragging = hit(e.getX(), e.getY());
                if (dragging != null) { offX = e.getX() - px(dragging); offY = e.getY() - py(dragging); } }
            else if (a == MotionEvent.ACTION_MOVE && dragging != null) {
                dragging.x = Math.max(0, Math.min(1, (e.getX() - offX) / getWidth()));
                dragging.y = Math.max(0, Math.min(1, (e.getY() - offY) / getHeight())); invalidate(); }
            else if (a == MotionEvent.ACTION_UP && dragging != null) { final ControlButton b = dragging; dragging = null; save(); }
            return true;
        }
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
            ControlButton b = hit(e.getX(idx), e.getY(idx));
            if (b != null) { held.put(id, b); if (sink != null) sink.key(b.key, true); invalidate(); }
            else lookPtr.put(id, new float[]{e.getX(idx), e.getY(idx)});
        } else if (a == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < e.getPointerCount(); i++) { float[] p = lookPtr.get(e.getPointerId(i));
                if (p != null) { if (sink != null) sink.look(e.getX(i) - p[0], e.getY(i) - p[1]); p[0] = e.getX(i); p[1] = e.getY(i); } }
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP || a == MotionEvent.ACTION_CANCEL) {
            ControlButton b = held.remove(id); if (b != null && sink != null) sink.key(b.key, false);
            lookPtr.remove(id); invalidate();
        }
        return true;
    }
    public void editDialog(){
        final ControlButton[] sel = {null};
        setOnLongClickListener(v -> false);
    }
    public void deleteDialog(){
        String[] names = new String[buttons.size()];
        for (int i = 0; i < names.length; i++) names[i] = buttons.get(i).label + " (" + buttons.get(i).key + ")";
        new AlertDialog.Builder(getContext()).setTitle("Delete button").setItems(names, (d, w) -> { buttons.remove(w); save(); invalidate(); }).show();
    }
    public void sizeDialog(){
        final SeekBar sb = new SeekBar(getContext()); sb.setMax(100); sb.setProgress(50);
        String[] names = new String[buttons.size()];
        for (int i = 0; i < names.length; i++) names[i] = buttons.get(i).label;
        new AlertDialog.Builder(getContext()).setTitle("Resize button").setItems(names, (d, w) -> {
            final ControlButton b = buttons.get(w); sb.setProgress((int)(b.size * 500));
            new AlertDialog.Builder(getContext()).setTitle(b.label).setView(sb).setPositiveButton("OK", (dd, ww) -> {
                b.size = Math.max(.03f, sb.getProgress() / 500f); save(); invalidate(); }).show();
        }).show();
    }
}
