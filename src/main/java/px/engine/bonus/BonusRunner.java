package px.engine.bonus;

import java.util.concurrent.Semaphore;
import px.engine.Mem;
import px.engine.StageRunner;
import px.game.AmigaBus;
import px.game.OriginalLevel;

/**
 * Fait tourner le bonus traduit en Java ({@link Bonus}) sur la couche matérielle de l'émulateur (mémoire,
 * blitter, Paula, affichage) : le 68000 n'exécute rien.
 *
 * <p>Chaque trame, comme sur le matériel (et comme l'émulateur, dont le faisceau repart de la ligne 0 à
 * chaque VBL pendant le bonus) : le programme reprend en début de trame s'il attendait la trame suivante,
 * à la ligne 255 puis à la ligne 304 s'il attendait le faisceau ; la VBL termine la trame. Le programme
 * tourne dans son propre fil, qui alterne strictement avec celui des trames.
 */
public final class BonusRunner implements StageRunner {

    private final OriginalLevel g;
    private final AmigaBus bus;
    public final Bonus bonus;
    private final int h0;

    private Thread thread;
    private final Semaphore toBonus = new Semaphore(0), toFrame = new Semaphore(0);
    private enum Wait { FRAME, LINE255, LINE304, DONE }
    private volatile Wait wait = Wait.FRAME;
    /** la boucle principale attend la ligne 255 (« au repos », comparable au 68000) */
    private volatile boolean rest;
    private volatile int result;
    private volatile RuntimeException error;

    public long javaFrames, cpuFrames;

    private static final int SLICES = 16;
    private static final int SLICE255 = 255 * SLICES / OriginalLevel.PAL_LINES + 1;
    private static final int SLICE304 = 304 * SLICES / OriginalLevel.PAL_LINES + 1;

    public BonusRunner(OriginalLevel g) {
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

    /** Une trame : en Java dès l'entrée du programme (sinon le 68000). */
    @Override
    public void frame() {
        if (g.finished) return;
        if (thread == null) {
            if (g.frame == 0 && g.cpu.pc == h0) start();
            else {
                g.runFrame();
                cpuFrames++;
                return;
            }
        }
        if (wait == Wait.FRAME) resume();
        int produced = 0;
        for (int slice = 1; slice <= SLICES; slice++) {
            if (slice == SLICE255 && wait == Wait.LINE255) resume();
            if (slice == SLICE304 && wait == Wait.LINE304) resume();
            if (wait == Wait.DONE) {
                finish();
                return;
            }
            int upto = OriginalLevel.AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(g.audio, produced * 2, upto - produced);
            produced = upto;
        }
        // VBL : seulement si le programme l'a installée et ouverte
        if ((bus.read16(0xdff01c) & 0x4020) == 0x4020 && bus.read32(0x6c) == h0 + 0x2de2) bonus.verticalBlank();
        g.frame++;
        javaFrames++;
    }

    private void start() {
        int a0 = g.cpu.a[0], a1 = g.cpu.a[1];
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
        g.cpu.d[0] = error == null ? result : 0;
        g.cpu.pc = OriginalLevel.EXIT;
        g.finished = true;
        javaFrames++;
    }

    /** Erreur du programme traduit (null si aucune). */
    public RuntimeException error() {
        return error;
    }

    @Override
    public boolean atRest() {
        if (thread != null) return rest && wait == Wait.LINE255;
        return cpuAtRest(g);
    }

    /** Le 68000 attend la ligne 255 dans la boucle principale du bonus ({@code h0_c4}-{@code h0_d4}). */
    public static boolean cpuAtRest(OriginalLevel g) {
        int pc = g.cpu.pc - g.base[0];
        return pc >= 0xc4 && pc <= 0xd4 && !g.cpu.supervisor;
    }

    @Override
    public String summary() {
        long all = javaFrames + cpuFrames;
        return String.format("bonus en Java : %d trames sur %d (%.1f %%)%s", javaFrames, all,
                all == 0 ? 0.0 : 100.0 * javaFrames / all, error == null ? "" : " ; erreur : " + error);
    }
}
