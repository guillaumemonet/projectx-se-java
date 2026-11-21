package px.ui;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.LockSupport;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Fenêtre principale (reprise de banshee-java) : tampon logique 640×576, c'est-à-dire la grille d'un
 * écran PAL hires entrelacé de 288 lignes (le jeu utilise 281 lignes ; les écrans fixes de 256 lignes
 * sont centrés). Un écran lowres 320×256 y est doublé dans les deux sens, un écran hires
 * 640×256 doublé verticalement : les proportions d'origine sont respectées. Mise à l'échelle entière
 * au plus proche, bandes noires ; F11 ou Alt+Entrée bascule le plein écran.
 *
 * <p>Boucle : fil dédié, pas fixe de 20 ms (VBL PAL 50 Hz), rendu actif par {@link BufferStrategy}.
 * Rendu Java2D uniquement : aucun contexte OpenGL n'est ouvert.
 */
public final class GameWindow implements Screen.Host {

    public static final int WIDTH = 640;
    public static final int HEIGHT = 576;
    /** hauteur des écrans fixes (512 = 256 lignes doublées) ; ils sont centrés verticalement */
    public static final int BASE_HEIGHT = 512;
    public static final int Y0 = (HEIGHT - BASE_HEIGHT) / 2;
    public static final int FPS = 50;
    private static final long FRAME_NANOS = 1_000_000_000L / FPS;

    private final JFrame frame;
    private final Canvas canvas = new Canvas();
    private final BufferedImage framebuffer = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final int[] fb = ((DataBufferInt) framebuffer.getRaster().getDataBuffer()).getData();
    private final ConcurrentLinkedQueue<KeyEvent> keys = new ConcurrentLinkedQueue<>();
    private final Object renderLock = new Object();

    private volatile Screen screen;
    private volatile Screen pending;
    private volatile boolean running = true;
    private boolean fullscreen;
    private Rectangle windowedBounds;

    public GameWindow(String title) {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quit();
            }
        });
        canvas.setBackground(Color.BLACK);
        canvas.setIgnoreRepaint(true);
        canvas.setFocusable(true);
        canvas.setFocusTraversalKeysEnabled(false);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        double s = Math.min(screenSize.width * 0.9 / WIDTH, screenSize.height * 0.85 / HEIGHT);
        s = s >= 1 ? Math.floor(s) : s;
        canvas.setPreferredSize(new Dimension((int) (WIDTH * s), (int) (HEIGHT * s)));
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11 || (e.getKeyCode() == KeyEvent.VK_ENTER && e.isAltDown())) {
                    toggleFullscreen();
                    e.consume();
                    return;
                }
                if (e.getKeyCode() == KeyEvent.VK_F12) {
                    screenshot();
                    e.consume();
                    return;
                }
                keys.add(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                keys.add(e);
            }
        });
        frame.getContentPane().setBackground(Color.BLACK);
        frame.add(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    /** F12 : capture de l'image affichée (taille d'origine 640×576) dans {@code screenshots/}. */
    private void screenshot() {
        try {
            java.nio.file.Path dir = java.nio.file.Path.of("screenshots");
            java.nio.file.Files.createDirectories(dir);
            String name = "px-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")) + ".png";
            BufferedImage copy;
            synchronized (renderLock) {
                copy = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
                copy.getGraphics().drawImage(framebuffer, 0, 0, null);
            }
            javax.imageio.ImageIO.write(copy, "png", dir.resolve(name).toFile());
            System.out.println("[px] capture : " + dir.resolve(name).toAbsolutePath());
        } catch (java.io.IOException ex) {
            System.err.println("ATTENTION : capture impossible : " + ex.getMessage());
        }
    }

    public void start(Screen first) {
        pending = first;
        SwingUtilities.invokeLater(() -> {
            frame.setVisible(true);
            canvas.requestFocusInWindow();
            Thread loop = new Thread(this::run, "px-loop");
            loop.start();
        });
    }

    @Override
    public void setScreen(Screen next) {
        pending = next;
    }

    @Override
    public void quit() {
        running = false;
    }

    private void run() {
        long next = System.nanoTime();
        while (running) {
            Screen p = pending;
            if (p != null) {
                pending = null;
                Screen old = screen;
                screen = p;
                if (old != null && old != p) old.dispose();
                p.onShow();
            }
            Screen s = screen;
            KeyEvent e;
            while ((e = keys.poll()) != null) {
                if (s == null) continue;
                if (e.getID() == KeyEvent.KEY_PRESSED) s.keyPressed(e); else s.keyReleased(e);
            }
            if (s != null && pending == null) s.update();
            render();
            next += FRAME_NANOS;
            long now = System.nanoTime();
            if (now - next > 5 * FRAME_NANOS) next = now;
            while ((now = System.nanoTime()) < next) LockSupport.parkNanos(next - now);
        }
        Screen s = screen;
        if (s != null) s.dispose();
        SwingUtilities.invokeLater(() -> {
            frame.dispose();
            System.exit(0);
        });
    }

    private void render() {
        Screen s = screen;
        if (s != null) s.render(fb);
        synchronized (renderLock) {
            if (!canvas.isDisplayable() || canvas.getWidth() <= 0) return;
            try {
                BufferStrategy bs = canvas.getBufferStrategy();
                if (bs == null) {
                    canvas.createBufferStrategy(2);
                    return;
                }
                do {
                    do {
                        Graphics2D g = (Graphics2D) bs.getDrawGraphics();
                        try {
                            int w = canvas.getWidth(), h = canvas.getHeight();
                            g.setColor(Color.BLACK);
                            g.fillRect(0, 0, w, h);
                            Rectangle r = viewport(w, h);
                            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                            g.drawImage(framebuffer, r.x, r.y, r.width, r.height, null);
                        } finally {
                            g.dispose();
                        }
                    } while (bs.contentsRestored());
                    bs.show();
                } while (bs.contentsLost());
                Toolkit.getDefaultToolkit().sync();
            } catch (IllegalStateException ex) {
                // composant recréé (bascule plein écran) : on réessaie à la trame suivante
            }
        }
    }

    static Rectangle viewport(int w, int h) {
        double fit = Math.min((double) w / WIDTH, (double) h / HEIGHT);
        if (fit >= 1) fit = Math.floor(fit);
        int vw = Math.max(1, (int) (WIDTH * fit)), vh = Math.max(1, (int) (HEIGHT * fit));
        return new Rectangle((w - vw) / 2, (h - vh) / 2, vw, vh);
    }

    private void toggleFullscreen() {
        synchronized (renderLock) {
            GraphicsDevice gd = frame.getGraphicsConfiguration().getDevice();
            fullscreen = !fullscreen;
            if (fullscreen) windowedBounds = frame.getBounds();
            frame.dispose();
            frame.setUndecorated(fullscreen);
            if (fullscreen) {
                if (gd.isFullScreenSupported()) gd.setFullScreenWindow(frame);
                else {
                    frame.setBounds(gd.getDefaultConfiguration().getBounds());
                    frame.setVisible(true);
                }
            } else {
                if (gd.getFullScreenWindow() == frame) gd.setFullScreenWindow(null);
                if (windowedBounds != null) frame.setBounds(windowedBounds);
                frame.setVisible(true);
            }
            canvas.requestFocusInWindow();
        }
    }
}
