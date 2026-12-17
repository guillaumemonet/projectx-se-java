package px.android;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import px.ui.Screen;

/**
 * L'image du jeu et sa boucle : à chaque image de l'écran, le nombre de trames PAL (50 par seconde) que
 * l'horloge demande, puis le tampon 640×576 affiché centré, à ses proportions.
 */
final class GameView extends GLSurfaceView implements GLSurfaceView.Renderer, Screen.Host {

    private static final int W = Screen.WIDTH, H = Screen.HEIGHT;

    private record KeyInput(int key, boolean pressed) { }

    private final ConcurrentLinkedQueue<KeyInput> keys = new ConcurrentLinkedQueue<>();
    private final int[] fb = new int[W * H];
    private final ByteBuffer pixels = ByteBuffer.allocateDirect(W * H * 4).order(ByteOrder.nativeOrder());
    private final IntBuffer pixelInts = pixels.asIntBuffer();
    private final FloatBuffer quad = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
    /** appelé quand l'écran change de besoin : texte à taper ou non */
    private final Consumer<Boolean> onText;
    private final Runnable onQuit;

    private volatile Screen screen;
    private Screen pending;
    private boolean quitting, text;
    private int program, texture, width = 1, height = 1;
    private long lastTime;
    private double accumulator;

    GameView(Context context, Consumer<Boolean> onText, Runnable onQuit) {
        super(context);
        this.onText = onText;
        this.onQuit = onQuit;
        //            x   y  u  v
        quad.put(new float[]{-1, 1, 0, 0, 1, 1, 1, 0, -1, -1, 0, 1, 1, -1, 1, 1}).position(0);
        setEGLContextClientVersion(2);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
    }

    /** Premier écran ; les suivants passent par {@link #setScreen}. */
    void start(Screen first) {
        queueEvent(() -> pending = first);
    }

    void key(int key, boolean pressed) {
        keys.add(new KeyInput(key, pressed));
    }

    Screen screen() {
        return screen;
    }

    @Override
    public void setScreen(Screen next) {
        pending = next;
    }

    @Override
    public void quit() {
        if (quitting) return;
        quitting = true;
        post(onQuit);
    }

    @Override
    public void onResume() {
        super.onResume();
        queueEvent(() -> lastTime = 0);
    }

    // ------------------------------------------------------------------ fil de rendu

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, shader(GLES20.GL_VERTEX_SHADER,
                "attribute vec4 p; varying vec2 t; void main() { gl_Position = vec4(p.xy, 0.0, 1.0); t = p.zw; }"));
        // tampon 0x00RRGGBB petit-boutiste : octets B, G, R, 0
        GLES20.glAttachShader(program, shader(GLES20.GL_FRAGMENT_SHADER,
                "precision mediump float; varying vec2 t; uniform sampler2D s; void main() { gl_FragColor = vec4(texture2D(s, t).bgr, 1.0); }"));
        GLES20.glBindAttribLocation(program, 0, "p");
        GLES20.glLinkProgram(program);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException("shader : " + GLES20.glGetProgramInfoLog(program));
        int[] id = new int[1];
        GLES20.glGenTextures(1, id, 0);
        texture = id[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, W, H, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
    }

    private static int shader(int type, String source) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, source);
        GLES20.glCompileShader(s);
        return s;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int w, int h) {
        width = w;
        height = h;
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        if (lastTime != 0 && !quitting) {
            accumulator += Math.min((now - lastTime) / 1e9, 0.1) * Screen.FPS;
            int n = (int) accumulator;
            accumulator -= n;
            n = Math.min(n, 3);
            for (int i = 0; i < n; i++) step();
            long stepped = System.nanoTime();
            if (n > 0 && screen != null) {
                screen.render(fb);
                upload();
            }
            measure(n, stepped - now, System.nanoTime() - stepped);
        }
        lastTime = now;
        draw();
    }

    private long measureStart, stepTime, renderTime, longest;
    private int steps, images;

    /** Durées moyennes toutes les 5 s dans le journal, après {@code adb shell setprop log.tag.px DEBUG}. */
    private void measure(int n, long step, long render) {
        steps += n;
        if (n > 0) images++;
        stepTime += step;
        renderTime += render;
        longest = Math.max(longest, step + render);
        long now = System.nanoTime(), elapsed = now - measureStart;
        if (elapsed < 5_000_000_000L) return;
        if (measureStart != 0 && images > 0 && Log.isLoggable("px", Log.DEBUG))
            Log.d("px", String.format(Locale.ROOT, "%s : %.1f trames/s, %.1f images/s ; trame %.2f ms, image %.2f ms, pire %.1f ms",
                    screen == null ? "-" : screen.getClass().getSimpleName(), steps * 1e9 / elapsed, images * 1e9 / elapsed,
                    stepTime / 1e6 / steps, renderTime / 1e6 / images, longest / 1e6));
        measureStart = now;
        stepTime = renderTime = longest = 0;
        steps = images = 0;
    }

    private void step() {
        Screen p = pending;
        if (p != null) {
            pending = null;
            Screen old = screen;
            screen = p;
            if (old != null && old != p) old.dispose();
            p.onShow();
        }
        Screen s = screen;
        for (KeyInput k; (k = keys.poll()) != null; ) {
            if (s == null) continue;
            if (k.pressed()) s.keyPressed(k.key()); else s.keyReleased(k.key());
        }
        if (s == null) return;
        if (pending == null) s.update();
        boolean wants = s.wantsText();
        if (wants != text) {
            text = wants;
            post(() -> onText.accept(wants));
        }
    }

    private void upload() {
        pixelInts.position(0);
        pixelInts.put(fb);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glTexSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, W, H, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels);
    }

    private void draw() {
        GLES20.glViewport(0, 0, width, height);
        GLES20.glClearColor(0, 0, 0, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        int vw = imageWidth(width, height), vh = vw * H / W;
        GLES20.glViewport((width - vw) / 2, (height - vh) / 2, vw, vh);
        GLES20.glUseProgram(program);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0, 4, GLES20.GL_FLOAT, false, 16, quad);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    }

    /** Largeur de l'image du jeu dans une vue de cette taille. */
    static int imageWidth(int w, int h) {
        return Math.min(w, h * W / H);
    }
}
