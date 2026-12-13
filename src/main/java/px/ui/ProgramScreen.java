package px.ui;

import java.awt.event.KeyEvent;
import java.util.function.Supplier;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.OriginalLevel;

/**
 * Exécute un programme d'origine (logo, intro…) dans l'émulateur et montre l'écran qu'il programme,
 * jusqu'à ce qu'il rende la main ; puis passe à l'écran suivant. Une touche permet de passer.
 */
public final class ProgramScreen implements Screen {

    private final Screen.Host host;
    private final OriginalLevel program;
    private final Supplier<Screen> next;
    private final AmigaDisplay display = new AmigaDisplay();
    private final int maxFrames;
    private final boolean stopMusic;
    private final boolean holdUntilKey;
    /** traduction Java du programme (null : le 68000) */
    private px.engine.front.ProgramRunner runner;
    private boolean done;

    /**
     * @param prepare    réglages avant exécution (registres, mémoire), peut être null
     * @param maxFrames  sécurité : passe à la suite au bout de ce nombre de trames
     * @param stopMusic  coupe la musique en cours (sinon elle continue, comme pour l'attente du menu)
     */
    public ProgramScreen(Screen.Host host, byte[] exe, java.util.function.Consumer<OriginalLevel> prepare,
                         int maxFrames, boolean stopMusic, Supplier<Screen> next) {
        this(host, new OriginalLevel(new HunkExe(exe)), prepare, maxFrames, stopMusic, false, next);
    }

    /**
     * @param holdUntilKey quand le programme a rendu la main, garder son dernier écran jusqu'à une touche
     */
    public ProgramScreen(Screen.Host host, OriginalLevel program, java.util.function.Consumer<OriginalLevel> prepare,
                         int maxFrames, boolean stopMusic, boolean holdUntilKey, Supplier<Screen> next) {
        this.host = host;
        this.stopMusic = stopMusic;
        this.holdUntilKey = holdUntilKey;
        this.next = next;
        this.maxFrames = maxFrames;
        this.program = program;
        program.blankDisplay();
        if (prepare != null) prepare.accept(program);
    }

    /** Le programme joué par sa traduction Java plutôt que par le 68000 (sauf {@code -Dpx.java=false}). */
    public ProgramScreen java(java.util.function.BiFunction<px.engine.Mem, Integer, px.engine.front.BeamProgram> factory) {
        if (!"false".equals(System.getProperty("px.java"))) runner = new px.engine.front.ProgramRunner(program, factory);
        return this;
    }

    @Override
    public void onShow() {
        if (stopMusic) Music.stop();
    }

    @Override
    public void update() {
        if (done) return;
        if (!program.finished && program.frame < maxFrames) {
            try {
                if (runner != null) runner.frame(); else program.runFrame();
            } catch (RuntimeException ex) {
                System.err.println("ATTENTION : programme d'origine interrompu : " + ex.getMessage());
                program.finished = true;
            }
        }
        if ((program.finished && !holdUntilKey) || program.frame >= maxFrames) finish();
    }

    private void finish() {
        if (done) return;
        done = true;
        host.setScreen(next.get());
    }

    @Override
    public void render(int[] fb) {
        display.render(program.bus, 16);
        GameScreen.blit(display, fb);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) host.quit();
        else finish();
    }
}
