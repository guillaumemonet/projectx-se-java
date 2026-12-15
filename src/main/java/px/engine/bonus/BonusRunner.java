package px.engine.bonus;

import java.util.concurrent.Semaphore;
import px.engine.Mem;
import px.engine.StageRunner;
import px.game.AmigaBus;
import px.game.Machine;

/**
 * Fait tourner le bonus traduit en Java ({@link Bonus}) sur les puces simulées (mémoire, blitter, Paula,
 * affichage).
 *
 * <p>Chaque trame, comme sur le matériel : le programme reprend en début de trame s'il attendait la trame suivante,
 * à la ligne 255 puis à la ligne 304 s'il attendait le faisceau ; la VBL termine la trame. Le programme
 * tourne dans son propre fil, qui alterne strictement avec celui des trames.
 */
public final class BonusRunner implements StageRunner {

    private final Machine g;
    private final AmigaBus bus;
    public final Bonus bonus;
    private final int h0;

    private Thread thread;
    private final Semaphore toBonus = new Semaphore(0), toFrame = new Semaphore(0);
    private enum Wait { FRAME, LINE255, LINE304, DONE }
    private volatile Wait wait = Wait.FRAME;
    /** la boucle principale attend la ligne 255 (« au repos ») */
    private volatile boolean rest;
    private volatile int result;
    private volatile RuntimeException error;

    private static final int SLICES = 16;
    private static final int SLICE255 = 255 * SLICES / Machine.PAL_LINES + 1;
    private static final int SLICE304 = 304 * SLICES / Machine.PAL_LINES + 1;

    public BonusRunner(Machine g) {
        this.g = g;
        this.bus = g.bus;
        this.h0 = g.base[0];
        Mem m = new Mem(bus.ram);
        m.chips = (r, v) -> bus.write16(0xdff000 | r, v);
        m.chipRead = r -> bus.read16(0xdff000 | r);
        m.ciaRead = bus::read8;
        m.ciaWrite = (a, v) -> { bus.write8(a, v); return 0; };
        bonus = new Bonus(m, h0);
        bonus.beam = new Bonus.Beam() {
            @Override
            public void nextFrame() {
                yieldTo(Wait.FRAME);
            }

            @Override
            public void line255() {
                rest = true;
                yieldTo(Wait.LINE255);
                rest = false;
            }

            @Override
            public void line304() {
                yieldTo(Wait.LINE304);
            }
        };
    }

    /** Une trame. */
    @Override
    public void frame() {
        if (g.finished) return;
        if (thread == null) start();
        if (wait == Wait.FRAME) resume();
        int produced = 0;
        for (int slice = 1; slice <= SLICES; slice++) {
            if (slice == SLICE255 && wait == Wait.LINE255) resume();
            if (slice == SLICE304 && wait == Wait.LINE304) resume();
            if (wait == Wait.DONE) {
                finish();
                return;
            }
            int upto = Machine.AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(g.audio, produced * 2, upto - produced);
            produced = upto;
        }
        // VBL : seulement si le programme l'a installée et ouverte
        if ((bus.read16(0xdff01c) & 0x4020) == 0x4020 && bus.read32(0x6c) == h0 + 0x2de2) bonus.verticalBlank();
        g.frame++;
    }

    private void start() {
        int a0 = g.a[0], a1 = g.a[1];
        thread = new Thread(() -> {
            toBonus.acquireUninterruptibly();
            try {
                result = bonus.run(a0, a1);
            } catch (RuntimeException ex) {
                error = ex;
                System.err.println("ATTENTION : moteur Java du bonus : " + ex);
                ex.printStackTrace();
            } finally {
                wait = Wait.DONE;
                toFrame.release();
            }
        }, "bonus");
        thread.setDaemon(true);
        thread.start();
    }

    private void resume() {
        toBonus.release();
        toFrame.acquireUninterruptibly();
    }

    private void yieldTo(Wait w) {
        wait = w;
        toFrame.release();
        toBonus.acquireUninterruptibly();
    }

    /** Programme terminé : retour au chargeur avec d0 (0, ou −1 : abandon). */
    private void finish() {
        g.d[0] = error == null ? result : 0;
        g.finished = true;
    }

    /** Erreur du programme traduit (null si aucune). */
    public RuntimeException error() {
        return error;
    }

    @Override
    public boolean atRest() {
        return rest && wait == Wait.LINE255;
    }
}
