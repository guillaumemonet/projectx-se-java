package px.android;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import px.ui.Key;

/**
 * Commandes tactiles, dessinées par-dessus le jeu, dans les bandes noires autant que possible : manette à
 * gauche, TIR et ACTIVER à droite, petits boutons en haut. Pour la saisie du nom, deux blocs de lettres les
 * remplacent.
 */
@SuppressLint("ViewConstructor")
final class TouchControls extends View {

    interface Listener {
        void key(int key, boolean pressed);
    }

    private record Button(String label, int key, float x, float y, float rx, float ry, boolean round) {
        boolean hit(float px, float py) {
            float m = round ? 1.2f : 1f;
            return Math.abs(px - x) <= rx * m && Math.abs(py - y) <= ry * m;
        }
    }

    private final Listener listener;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG),
            label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Button> game = new ArrayList<>(), letters = new ArrayList<>();
    private boolean text;

    private float homeX, homeY, radius;             // manette au repos
    private float stickX, stickY, thumbX, thumbY;   // manette tenue
    private int stickPointer = -1;
    private final Map<Integer, Button> held = new HashMap<>();
    private Set<Integer> down = new HashSet<>();

    TouchControls(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        line.setStyle(Paint.Style.STROKE);
        label.setTextAlign(Paint.Align.CENTER);
    }

    void setText(boolean on) {
        if (text == on) return;
        releaseAll();
        text = on;
        invalidate();
    }

    void releaseAll() {
        stickPointer = -1;
        held.clear();
        apply();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        float side = Math.max((w - GameView.imageWidth(w, h)) / 2f, h * 0.36f);
        radius = Math.min(side * 0.42f, h * 0.24f);
        homeX = side / 2;
        homeY = h * 0.64f;
        line.setStrokeWidth(h / 270f);
        float right = w - side / 2, big = Math.min(side * 0.27f, h * 0.15f), small = big * 0.72f;
        game.clear();
        game.add(new Button("TIR", Key.CONTROL, right + side * 0.14f, h * 0.72f, big, big, true));
        game.add(new Button("ACTIVER", Key.SPACE, right - side * 0.20f, h * 0.43f, small, small, true));
        float tiny = Math.min(side * 0.17f, h * 0.075f), top = h * 0.11f;
        game.add(new Button("PAUSE", Key.P, right + side * 0.22f, top, tiny * 1.2f, tiny * 0.7f, false));
        game.add(new Button("BARRE", Key.S, right - side * 0.22f, top, tiny * 1.2f, tiny * 0.7f, false));
        game.add(new Button("ÉCHAP", Key.ESCAPE, homeX, top, tiny * 1.2f, tiny * 0.7f, false));

        letters.clear();
        String all = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        float cw = side / 4.3f, rh = h / 6f;
        for (int i = 0; i < all.length(); i++) {
            boolean l = i < 18;
            int n = l ? i : i - 18;
            float x0 = l ? side / 2 : w - side / 2;
            letters.add(new Button(all.substring(i, i + 1), all.charAt(i),
                    x0 + (n % 4 - 1.5f) * cw, rh * (n / 4 + 0.6f), cw * 0.45f, rh * 0.45f, false));
        }
        float y = rh * 5.5f, lx = side / 2, rx = w - side / 2;
        letters.add(new Button("ESPACE", Key.SPACE, lx, y, cw * 1.9f, rh * 0.38f, false));
        letters.add(new Button("←", Key.BACK_SPACE, rx - cw, y, cw * 0.9f, rh * 0.38f, false));
        letters.add(new Button("OK", Key.ENTER, rx + cw, y, cw * 0.9f, rh * 0.38f, false));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int i = e.getActionIndex(), id = e.getPointerId(i);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                float x = e.getX(i), y = e.getY(i);
                Button b = find(x, y);
                if (b != null) held.put(id, b);
                else if (!text && stickPointer < 0 && x < getWidth() * 0.45f) {
                    stickPointer = id;
                    boolean near = Math.hypot(x - homeX, y - homeY) < radius * 1.2;
                    stickX = near ? homeX : x;
                    stickY = near ? homeY : y;
                    thumbX = x;
                    thumbY = y;
                }
            }
            case MotionEvent.ACTION_MOVE -> {
                for (int p = 0; p < e.getPointerCount(); p++) {
                    if (e.getPointerId(p) != stickPointer) continue;
                    thumbX = e.getX(p);
                    thumbY = e.getY(p);
                    // au-delà du bord, la manette suit le pouce : changer de sens reste immédiat
                    double d = Math.hypot(thumbX - stickX, thumbY - stickY);
                    if (d > radius) {
                        stickX += (float) ((thumbX - stickX) * (d - radius) / d);
                        stickY += (float) ((thumbY - stickY) * (d - radius) / d);
                    }
                }
            }
            case MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                if (id == stickPointer) stickPointer = -1;
                held.remove(id);
            }
            case MotionEvent.ACTION_CANCEL -> {
                stickPointer = -1;
                held.clear();
            }
            default -> { }
        }
        apply();
        return true;
    }

    private Button find(float x, float y) {
        for (Button b : text ? letters : game) if (b.hit(x, y)) return b;
        return null;
    }

    /** Touches tenues maintenant, comparées à celles d'avant. */
    private void apply() {
        Set<Integer> now = new HashSet<>();
        for (Button b : held.values()) now.add(b.key());
        if (stickPointer >= 0) directions(thumbX - stickX, thumbY - stickY, radius * 0.22f, now);
        for (int k : down) if (!now.contains(k)) listener.key(k, false);
        for (int k : now) if (!down.contains(k)) listener.key(k, true);
        down = now;
        invalidate();
    }

    /** Huit directions : un axe compte s'il dépasse tan(22,5°) fois l'autre. */
    static void directions(float dx, float dy, float dead, Set<Integer> out) {
        if (Math.hypot(dx, dy) < dead) return;
        float ax = Math.abs(dx), ay = Math.abs(dy);
        if (ax > ay * 0.414f) out.add(dx < 0 ? Key.LEFT : Key.RIGHT);
        if (ay > ax * 0.414f) out.add(dy < 0 ? Key.UP : Key.DOWN);
    }

    @Override
    protected void onDraw(Canvas c) {
        for (Button b : text ? letters : game) {
            fill.setColor(held.containsValue(b) ? 0x88ffffff : 0x22ffffff);
            line.setColor(0x66ffffff);
            label.setColor(0xccffffff);
            if (b.round()) {
                c.drawCircle(b.x(), b.y(), b.rx(), fill);
                c.drawCircle(b.x(), b.y(), b.rx(), line);
            } else {
                float r = b.ry() * 0.35f;
                c.drawRoundRect(b.x() - b.rx(), b.y() - b.ry(), b.x() + b.rx(), b.y() + b.ry(), r, r, fill);
                c.drawRoundRect(b.x() - b.rx(), b.y() - b.ry(), b.x() + b.rx(), b.y() + b.ry(), r, r, line);
            }
            label.setTextSize(Math.min(b.ry() * 0.8f, b.rx() * 2.4f / Math.max(2, b.label().length())));
            c.drawText(b.label(), b.x(), b.y() + label.getTextSize() * 0.35f, label);
        }
        if (text) return;
        boolean on = stickPointer >= 0;
        float x = on ? stickX : homeX, y = on ? stickY : homeY;
        fill.setColor(0x18ffffff);
        line.setColor(0x55ffffff);
        c.drawCircle(x, y, radius, fill);
        c.drawCircle(x, y, radius, line);
        fill.setColor(on ? 0x88ffffff : 0x33ffffff);
        c.drawCircle(on ? thumbX : x, on ? thumbY : y, radius * 0.4f, fill);
    }
}
