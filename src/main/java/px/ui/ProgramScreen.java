package px.ui;

import java.awt.event.KeyEvent;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import px.disk.HunkExe;
import px.engine.Mem;
import px.engine.front.BeamProgram;
import px.engine.front.ProgramRunner;
import px.game.AmigaDisplay;
import px.game.Machine;

/**
 * Fait tourner un programme du front-end (logo, fin…) et montre l'écran qu'il programme,
 * jusqu'à ce qu'il rende la main ; puis passe à l'écran suivant. Une touche permet de passer.
 */
public final class ProgramScreen implements Screen {

    private final Screen.Host host;
    private final Machine program;
    private final Supplier<Screen> next;
    private final AmigaDisplay display = new AmigaDisplay();
    private final int maxFrames;
    private final boolean stopMusic;
    private final boolean holdUntilKey;
    private final ProgramRunner runner;
    private boolean done;

    /**
     * @param java       le programme traduit en Java
     * @param maxFrames  sécurité : passe à la suite au bout de ce nombre de trames
     * @param stopMusic  coupe la musique en cours (sinon elle continue, comme pour l'attente du menu)
     */
    public ProgramScreen(Screen.Host host, byte[] exe, BiFunction<Mem, Integer, BeamProgram> java,
                         int maxFrames, boolean stopMusic, Supplier<Screen> next) {
        this(host, new Machine(new HunkExe(exe)), java, maxFrames, stopMusic, false, next);
    }

    /**
     * @param holdUntilKey quand le programme a rendu la main, garder son dernier écran jusqu'à une touche
     */
    public ProgramScreen(Screen.Host host, Machine program, BiFunction<Mem, Integer, BeamProgram> java,
                         int maxFrames, boolean stopMusic, boolean holdUntilKey, Supplier<Screen> next) {
        this.host = host;
        this.stopMusic = stopMusic;
        this.holdUntilKey = holdUntilKey;
        this.next = next;
        this.maxFrames = maxFrames;
        this.program = program;
        program.blankDisplay();
        runner = new ProgramRunner(program, java);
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
                runner.frame();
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
