package px.ui;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_BGRA;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;

import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.regex.Pattern;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;

/**
 * Fenêtre OpenGL (LWJGL/GLFW) avec synchronisation verticale : chaque image est présentée sur un
 * retour de balayage de l'écran, sans déchirure ni saccade de minuterie.
 *
 * <p><b>Cadence.</b> Le jeu d'origine tourne à 50 Hz (PAL). Un écran à 144 Hz ou 60 Hz ne peut pas
 * montrer 50 images/s régulièrement : certaines restent affichées plus longtemps que d'autres, et le
 * décor qui défile semble trembler. Quand le rafraîchissement de l'écran est proche d'un multiple de
 * 50 Hz (à 5 % près : 50, 100, 144, 150, 200…), le jeu est calé dessus : une trame toutes les k
 * images, soit 48 trames/s à 144 Hz (4 % plus lent, mais parfaitement fluide) ; le son suit
 * ({@link Clock}). Sinon (60 Hz…), 50 trames/s à l'horloge, présentées en synchro verticale.
 * {@code -Dpx.sync=50} force les 50 Hz stricts.
 *
 * <p>Au démarrage, la carte graphique utilisée est affichée ; si c'est une puce intégrée, un
 * avertissement explique comment donner la carte dédiée à Java.
 *
 * <p>Même contrat que {@link GameWindow} : tampon 0xRRGGBB 640×576, écrans {@link Screen}, touches
 * livrées comme des {@link KeyEvent} AWT ; F11 / Alt+Entrée plein écran, F12 capture.
 */
public final class GlWindow implements Screen.Host {

    private static final int W = GameWindow.WIDTH, H = GameWindow.HEIGHT;
    private static final Pattern INTEGRATED = Pattern.compile(
            "Intel.*(HD|UHD|Iris)|AMD Radeon\\(TM\\) (Vega )?Graphics|Radeon\\(TM\\) Graphics|Microsoft Basic Render|llvmpipe|SwiftShader",
            Pattern.CASE_INSENSITIVE);

    private final String title;
    private final int[] fb = new int[W * H];
    private final ByteBuffer pixels = ByteBuffer.allocateDirect(W * H * 4).order(ByteOrder.nativeOrder());
    private final ArrayDeque<KeyEvent> keys = new ArrayDeque<>();
    private final Canvas keySource = new Canvas();

    private long window;
    private int texture;
    private Screen screen, pending;
    private boolean running = true;
    private boolean fullscreen;
    private final int[] windowed = new int[4];

    public GlWindow(String title) {
        this.title = title;
    }

    /** Essaie d'ouvrir une fenêtre OpenGL ; null si impossible (le jeu repassera en Java2D). */
    public static GlWindow tryCreate(String title) {
        try {
            GlWindow w = new GlWindow(title);
            w.open();
            return w;
        } catch (Throwable t) {
            System.err.println("ATTENTION : fenêtre OpenGL impossible (" + t + ") : rendu Java2D");
            return null;
        }
    }

    private void open() {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new IllegalStateException("glfwInit");
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        long mon = glfwGetPrimaryMonitor();
        GLFWVidMode mode = glfwGetVideoMode(mon);
        double s = Math.min(mode.width() * 0.9 / W, mode.height() * 0.85 / H);
        s = s >= 1 ? Math.floor(s) : s;
        int ww = (int) (W * s), wh = (int) (H * s);
        window = glfwCreateWindow(ww, wh, title, 0, 0);
        if (window == 0) throw new IllegalStateException("glfwCreateWindow");
        glfwSetWindowPos(window, (mode.width() - ww) / 2, (mode.height() - wh) / 2);
        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        glfwSwapInterval(1);
        reportRenderer();

        texture = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, texture);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, W, H, 0, GL_BGRA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
        glEnable(GL_TEXTURE_2D);

        glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> onKey(key, scancode, action, mods));
        glfwSetWindowCloseCallback(window, win -> running = false);
    }

    /** Règle commune : dire quelle carte rend l'image, et prévenir franchement si c'est l'intégrée. */
    private static void reportRenderer() {
        String renderer = glGetString(GL_RENDERER), vendor = glGetString(GL_VENDOR);
        System.out.println("[px] carte graphique : " + renderer + " (" + vendor + ", OpenGL " + glGetString(GL_VERSION) + ")");
        if (renderer != null && INTEGRATED.matcher(renderer).find()) {
            String msg = "La carte graphique utilisée est la puce INTÉGRÉE : " + renderer + ".\n"
                    + "Pour utiliser la carte dédiée : Paramètres Windows → Système → Affichage → Graphiques,\n"
                    + "ajouter " + ProcessHandle.current().info().command().orElse("java.exe")
                    + " → « Hautes performances », puis relancer le jeu.";
            System.err.println("ATTENTION : " + msg.replace('\n', ' '));
            new Thread(() -> javax.swing.JOptionPane.showMessageDialog(null, msg, "Project X — carte graphique",
                    javax.swing.JOptionPane.WARNING_MESSAGE), "px-gpu-warning").start();
        }
    }

    @Override
    public void setScreen(Screen next) {
        pending = next;
    }

    @Override
    public void quit() {
        running = false;
    }

    /** Boucle principale, sur le fil appelant (celui qui a créé la fenêtre) ; rend la main à la fermeture. */
    public void start(Screen first) {
        pending = first;
        glfwShowWindow(window);
        Pacer pacer = new Pacer();
        while (running) {
            glfwPollEvents();
            int frames = pacer.framesToRun(currentRefreshRate());
            for (int i = 0; i < frames && running; i++) step();
            draw();
            glfwSwapBuffers(window);
            pacer.swapped();
        }
        if (screen != null) screen.dispose();
        glfwDestroyWindow(window);
        glfwTerminate();
        System.exit(0);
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
        KeyEvent e;
        while ((e = keys.poll()) != null) {
            if (screen == null) continue;
            if (e.getID() == KeyEvent.KEY_PRESSED) screen.keyPressed(e); else screen.keyReleased(e);
        }
        if (screen != null && pending == null) screen.update();
        if (screen != null) screen.render(fb);
    }

    private void draw() {
        IntBuffer ib = pixels.asIntBuffer();
        ib.put(fb);                               // 0x00RRGGBB en petit-boutiste = octets B,G,R,0 → GL_BGRA
        glBindTexture(GL_TEXTURE_2D, texture);
        glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, W, H, GL_BGRA, GL_UNSIGNED_BYTE, pixels);
        int[] fw = new int[1], fh = new int[1];
        glfwGetFramebufferSize(window, fw, fh);
        glViewport(0, 0, fw[0], fh[0]);
        glClearColor(0, 0, 0, 1);
        glClear(GL_COLOR_BUFFER_BIT);
        var r = GameWindow.viewport(fw[0], fh[0]);
        glViewport(r.x, fh[0] - r.y - r.height, r.width, r.height);
        glColor4f(1, 1, 1, 1);
        glBegin(GL_QUADS);
        glTexCoord2f(0, 0); glVertex2f(-1, 1);
        glTexCoord2f(1, 0); glVertex2f(1, 1);
        glTexCoord2f(1, 1); glVertex2f(1, -1);
        glTexCoord2f(0, 1); glVertex2f(-1, -1);
        glEnd();
    }

    // ------------------------------------------------------------------ cadence

    private long refreshCheckedAt;
    private int refreshRate = 60;

    /** Rafraîchissement de l'écran qui porte la fenêtre (revu chaque seconde : la fenêtre peut changer d'écran). */
    private int currentRefreshRate() {
        long now = System.nanoTime();
        if (now - refreshCheckedAt < 1_000_000_000L) return refreshRate;
        refreshCheckedAt = now;
        long mon = fullscreen ? glfwGetWindowMonitor(window) : monitorUnderWindow();
        GLFWVidMode m = glfwGetVideoMode(mon != 0 ? mon : glfwGetPrimaryMonitor());
        if (m != null && m.refreshRate() > 0) refreshRate = m.refreshRate();
        return refreshRate;
    }

    private long monitorUnderWindow() {
        int[] x = new int[1], y = new int[1], w = new int[1], h = new int[1];
        glfwGetWindowPos(window, x, y);
        glfwGetWindowSize(window, w, h);
        int cx = x[0] + w[0] / 2, cy = y[0] + h[0] / 2;
        var mons = glfwGetMonitors();
        if (mons == null) return 0;
        for (int i = 0; i < mons.limit(); i++) {
            long mon = mons.get(i);
            int[] mx = new int[1], my = new int[1];
            glfwGetMonitorPos(mon, mx, my);
            GLFWVidMode vm = glfwGetVideoMode(mon);
            if (vm != null && cx >= mx[0] && cx < mx[0] + vm.width() && cy >= my[0] && cy < my[0] + vm.height()) return mon;
        }
        return 0;
    }

    /**
     * Décide combien de trames du jeu faire avant chaque présentation. Calé : une trame toutes les k
     * synchros (k = arrondi(rafraîchissement / 50), si l'écart reste sous 5 %). Libre : horloge 50 Hz.
     * Si la synchro verticale n'est pas respectée (présentations bien plus rapides que l'écran), on
     * repasse en libre.
     */
    private final class Pacer {
        private final boolean strict = "50".equals(System.getProperty("px.sync"));
        private int lastRate = -1, k;
        private boolean locked;
        private int swapCount;
        private long lastTime = System.nanoTime(), measureStart = lastTime;
        private int measured;
        private double accumulator;
        private boolean vsyncBroken;

        int framesToRun(int rate) {
            if (rate != lastRate) {
                lastRate = rate;
                k = Math.max(1, (int) Math.round(rate / 50.0));
                double fps = (double) rate / k;
                locked = !strict && !vsyncBroken && Math.abs(fps - 50) / 50 <= 0.05;
                Clock.setFps(locked ? fps : 50);
                swapCount = 0;
                System.out.printf(Locale.ROOT, "[px] écran %d Hz : %s%n", rate, locked
                        ? String.format(Locale.ROOT, "jeu calé sur la synchro verticale, une trame toutes les %d images (%.1f trames/s)", k, fps)
                        : "50 trames/s à l'horloge (pas de multiple de 50 Hz à 5 % près : défilement moins régulier)");
            }
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1e9;
            lastTime = now;
            if (locked) return swapCount % k == 0 ? 1 : 0;
            accumulator += Math.min(dt, 0.1) * 50;
            int n = (int) accumulator;
            accumulator -= n;
            return Math.min(n, 3);
        }

        void swapped() {
            swapCount++;
            if (!locked || vsyncBroken) return;
            measured++;
            long now = System.nanoTime();
            if (measured == 120) {
                double perSwap = (now - measureStart) / 1e9 / measured;
                if (perSwap < 0.6 / lastRate) {
                    vsyncBroken = true;
                    System.err.printf(Locale.ROOT, "ATTENTION : la synchro verticale n'est pas appliquée (%.1f ms par image au lieu de %.1f) : cadence à l'horloge%n",
                            perSwap * 1000, 1000.0 / lastRate);
                    lastRate = -1;
                    glfwSwapInterval(0);
                }
                measured = 0;
                measureStart = now;
            }
        }
    }

    // ------------------------------------------------------------------ clavier

    private void onKey(int key, int scancode, int action, int mods) {
        if (action == GLFW_PRESS && (key == GLFW_KEY_F11 || (key == GLFW_KEY_ENTER && (mods & GLFW_MOD_ALT) != 0))) {
            toggleFullscreen();
            return;
        }
        if (action == GLFW_PRESS && key == GLFW_KEY_F12) {
            screenshot();
            return;
        }
        int vk = toVk(key, scancode);
        if (vk == KeyEvent.VK_UNDEFINED) return;
        int id = action == GLFW_RELEASE ? KeyEvent.KEY_RELEASED : KeyEvent.KEY_PRESSED;
        int m = ((mods & GLFW_MOD_SHIFT) != 0 ? KeyEvent.SHIFT_DOWN_MASK : 0)
                | ((mods & GLFW_MOD_CONTROL) != 0 ? KeyEvent.CTRL_DOWN_MASK : 0)
                | ((mods & GLFW_MOD_ALT) != 0 ? KeyEvent.ALT_DOWN_MASK : 0);
        keys.add(new KeyEvent(keySource, id, System.currentTimeMillis(), m, vk, KeyEvent.CHAR_UNDEFINED));
    }

    /**
     * Code AWT de la touche. Les lettres suivent la disposition du clavier (GLFW donne la position
     * QWERTY : sur un clavier AZERTY, la touche A arriverait comme Q), comme le fait AWT.
     */
    private static int toVk(int key, int scancode) {
        if (key >= GLFW_KEY_A && key <= GLFW_KEY_Z || key == GLFW_KEY_SEMICOLON || key == GLFW_KEY_COMMA) {
            String name = glfwGetKeyName(key, scancode);
            if (name != null && name.length() == 1) {
                char c = Character.toUpperCase(name.charAt(0));
                if (c >= 'A' && c <= 'Z') return KeyEvent.VK_A + (c - 'A');
            }
        }
        if (key >= GLFW_KEY_A && key <= GLFW_KEY_Z) return KeyEvent.VK_A + (key - GLFW_KEY_A);
        if (key >= GLFW_KEY_0 && key <= GLFW_KEY_9) return KeyEvent.VK_0 + (key - GLFW_KEY_0);
        if (key >= GLFW_KEY_F1 && key <= GLFW_KEY_F12) return KeyEvent.VK_F1 + (key - GLFW_KEY_F1);
        return switch (key) {
            case GLFW_KEY_UP -> KeyEvent.VK_UP;
            case GLFW_KEY_DOWN -> KeyEvent.VK_DOWN;
            case GLFW_KEY_LEFT -> KeyEvent.VK_LEFT;
            case GLFW_KEY_RIGHT -> KeyEvent.VK_RIGHT;
            case GLFW_KEY_SPACE -> KeyEvent.VK_SPACE;
            case GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER -> KeyEvent.VK_ENTER;
            case GLFW_KEY_ESCAPE -> KeyEvent.VK_ESCAPE;
            case GLFW_KEY_TAB -> KeyEvent.VK_TAB;
            case GLFW_KEY_BACKSPACE -> KeyEvent.VK_BACK_SPACE;
            case GLFW_KEY_LEFT_CONTROL, GLFW_KEY_RIGHT_CONTROL -> KeyEvent.VK_CONTROL;
            case GLFW_KEY_LEFT_SHIFT, GLFW_KEY_RIGHT_SHIFT -> KeyEvent.VK_SHIFT;
            case GLFW_KEY_LEFT_ALT, GLFW_KEY_RIGHT_ALT -> KeyEvent.VK_ALT;
            default -> KeyEvent.VK_UNDEFINED;
        };
    }

    // ------------------------------------------------------------------ plein écran, capture

    private void toggleFullscreen() {
        fullscreen = !fullscreen;
        if (fullscreen) {
            int[] x = new int[1], y = new int[1], w = new int[1], h = new int[1];
            glfwGetWindowPos(window, x, y);
            glfwGetWindowSize(window, w, h);
            windowed[0] = x[0]; windowed[1] = y[0]; windowed[2] = w[0]; windowed[3] = h[0];
            long mon = monitorUnderWindow();
            if (mon == 0) mon = glfwGetPrimaryMonitor();
            GLFWVidMode m = glfwGetVideoMode(mon);
            int rate = pal50Rate(mon, m);
            if (rate != m.refreshRate()) System.out.println("[px] plein écran : écran passé de " + m.refreshRate() + " à " + rate + " Hz (multiple de 50 Hz : défilement fluide)");
            glfwSetWindowMonitor(window, mon, 0, 0, m.width(), m.height(), rate);
        } else {
            glfwSetWindowMonitor(window, 0, windowed[0], windowed[1], windowed[2], windowed[3], GLFW_DONT_CARE);
        }
        glfwSwapInterval(1);
        refreshCheckedAt = 0;
    }

    /**
     * Plein écran : si le rafraîchissement actuel n'est pas un multiple de 50 Hz (60 Hz…), cherche un
     * mode de même définition à 50, 100, 150 ou 200 Hz (le plus élevé) ; sinon garde l'actuel.
     */
    private static int pal50Rate(long mon, GLFWVidMode current) {
        int cur = current.refreshRate();
        int k = Math.max(1, Math.round(cur / 50f));
        if (Math.abs(cur / (double) k - 50) / 50 <= 0.05 || "50".equals(System.getProperty("px.sync"))) return cur;
        var modes = glfwGetVideoModes(mon);
        int best = cur;
        boolean found = false;
        if (modes != null) for (int i = 0; i < modes.limit(); i++) {
            GLFWVidMode.Buffer b = modes;
            GLFWVidMode v = b.get(i);
            if (v.width() != current.width() || v.height() != current.height()) continue;
            int r = v.refreshRate(), n = Math.max(1, Math.round(r / 50f));
            if (Math.abs(r / (double) n - 50) / 50 > 0.05) continue;
            if (!found || r > best) { best = r; found = true; }
        }
        return best;
    }

    private void screenshot() {
        try {
            java.nio.file.Path dir = java.nio.file.Path.of(System.getProperty("user.home"), ".projectx", "screenshots");
            java.nio.file.Files.createDirectories(dir);
            String name = "px-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")) + ".png";
            BufferedImage copy = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
            copy.setRGB(0, 0, W, H, fb, 0, W);
            javax.imageio.ImageIO.write(copy, "png", dir.resolve(name).toFile());
            System.out.println("[px] capture : " + dir.resolve(name).toAbsolutePath());
        } catch (java.io.IOException ex) {
            System.err.println("ATTENTION : capture impossible : " + ex.getMessage());
        }
    }
}
