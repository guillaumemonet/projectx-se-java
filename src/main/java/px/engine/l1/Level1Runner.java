package px.engine.l1;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Semaphore;
import px.engine.Mem;
import px.game.AmigaBus;
import px.game.OriginalLevel;

/**
 * Fait tourner le niveau 1 en Java (boucle principale, interruption Copper, VBL, interruption audio)
 * sur la même couche matérielle que l'émulateur (mémoire, blitter, Paula, affichage) : seul le 68000
 * s'arrête.
 *
 * <p>Le 68000 garde ce qui n'est pas encore traduit : l'initialisation du niveau, la destruction du
 * vaisseau et le redémarrage, la pause, la fin du niveau. Java prend la main dès que le 68000 attend
 * la VBL dans la boucle principale ({@code h0_928}) ; si un tour de boucle rencontre une routine non
 * traduite, ses écritures sont annulées et ce tour est rendu au 68000.
 *
 * <p>La boucle principale tourne dans son propre fil, qui alterne strictement avec celui des trames :
 * elle s'exécute juste après la VBL qui l'a libérée, avant l'interruption Copper de la trame suivante,
 * comme dans l'émulateur.
 */
public final class Level1Runner {

    private final OriginalLevel g;
    private final AmigaBus bus;
    private final Mem m;
    private final Level1 l;
    private final int waitPc1, waitPc2;

    private Thread main;
    private final Semaphore toMain = new Semaphore(0), toFrame = new Semaphore(0);
    /** ce que le fil de la boucle a fait en rendant la main */
    private volatile int state;
    private static final int WAITING = 0, HANDBACK = 1, EXIT = 2, ESCAPE = 3;
    private volatile String reason;
    private volatile int exitPc;
    /** la boucle principale attend la VBL (état « au repos », comparable au 68000) */
    private volatile boolean idle;
    private Map<Integer, Byte> undo;

    public long javaFrames, cpuFrames;
    public final Map<String, Integer> handbacks = new TreeMap<>();

    public Level1Runner(OriginalLevel g) {
        this.g = g;
        this.bus = g.bus;
        this.m = new Mem(bus.ram);
        m.chips = (r, v) -> bus.write16(0xdff000 | r, v);
        m.chipRead = r -> bus.read16(0xdff000 | r);
        m.ciaRead = bus::read8;
        m.writes = a -> {
            if (undo != null) undo.putIfAbsent(a, bus.ram[a]);
        };
        this.l = new Level1(m, g.base);
        l.frameWait = n -> { for (int i = 0; i < n; i++) yieldFrame(); };
        l.framesRun = true;
        this.waitPc1 = g.base[0] + 0x928;
        this.waitPc2 = g.base[0] + 0x92e;
    }

    /** Une trame : en Java si la boucle principale y est, sinon par le 68000. */
    public void frame() {
        if (g.finished) return;
        if (main == null && g.cpu.pc >= waitPc1 && g.cpu.pc <= waitPc2 && !g.cpu.supervisor) start();
        if (main == null) {
            g.runFrame();
            cpuFrames++;
            return;
        }
        copperLine = g.copperInterruptLine();                          // liste Copper du début de trame
        resume();
        switch (state) {
            case HANDBACK -> {                     // ce tour est rendu au 68000, qui attend en h0_928
                handbacks.merge(reason, 1, Integer::sum);
                main = null;
                g.cpu.pc = waitPc1;
                g.runFrame();
                cpuFrames++;
            }
            case EXIT, ESCAPE -> {                 // fin de la boucle principale : le 68000 continue
                main = null;
                if (state == ESCAPE) {
                    g.cpu.a[7] += 4;
                    g.cpu.pc = g.base[0] + 0x70;
                } else {
                    g.cpu.a[7] += 4;
                    g.cpu.pc = exitPc;
                }
                g.runFrame();
                cpuFrames++;
            }
            default -> {
                interrupts();
                javaFrames++;
            }
        }
    }

    /** Interruptions de la trame en Java : son par tranches (interruption audio), Copper, VBL. */
    private void interrupts() {
        int produced = 0;
        // interruption Copper : seulement si la liste Copper courante la déclenche, à sa ligne
        int line = copperLine;
        int copperSlice = line < 0 ? -1 : line * SLICES / OriginalLevel.PAL_LINES + 1;
        for (int slice = 1; slice <= SLICES; slice++) {
            if (slice == copperSlice) l.copperInterrupt();
            int upto = OriginalLevel.AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(g.audio, produced * 2, upto - produced);
            produced = upto;
            if ((bus.pendingInterrupts() & 0x780) != 0 && bus.read32(0x70) == g.base[0] + 0x20e2) l.audioInterrupt();
        }
        l.verticalBlank();
        g.frame++;
    }

    private static final int SLICES = 16;
    private int copperLine;

    private void start() {
        state = WAITING;
        main = new Thread(this::mainLoop, "boucle principale niveau 1");
        main.setDaemon(true);
        main.start();
    }

    /** Donne la main au fil de la boucle jusqu'à ce qu'il attende la trame suivante ou s'arrête. */
    private void resume() {
        toMain.release();
        toFrame.acquireUninterruptibly();
    }

    /** Côté boucle : rend la main aux trames et attend la suivante. */
    private void yieldFrame() {
        toFrame.release();
        toMain.acquireUninterruptibly();
    }

    private void mainLoop() {
        toMain.acquireUninterruptibly();
        try {
            while (true) {
                idle = true;
                while (m.w(g.base[0] + 0x294) == 0) yieldFrame();       // attente de la VBL
                idle = false;
                undo = new LinkedHashMap<>();
                bus.ramWrite = m.writes;                                 // blits annulables aussi
                int r;
                try {
                    r = l.mainIteration();
                } catch (Level1.Untranslated u) {
                    for (var e : undo.entrySet()) bus.ram[e.getKey()] = e.getValue();
                    reason = u.getMessage();
                    state = HANDBACK;
                    return;
                } finally {
                    undo = null;
                    bus.ramWrite = null;
                }
                if (r == 2) {
                    state = ESCAPE;
                    return;
                }
                if (r == 1) {                                             // fin de boucle : reprise du niveau
                    int next;
                    try {
                        next = l.afterMainLoop();
                    } catch (Level1.Untranslated u) {
                        handbacks.merge("reprise : " + u.getMessage(), 1, Integer::sum);
                        next = 0x5e;
                    }
                    if (next != Level1.RESTART) {
                        exitPc = g.base[0] + next;
                        state = EXIT;
                        return;
                    }
                }
                l.mainPreamble();
            }
        } catch (RuntimeException ex) {
            reason = "erreur : " + ex;
            state = HANDBACK;
            System.err.println("ATTENTION : moteur Java du niveau 1 : " + ex);
        } finally {
            toFrame.release();
        }
    }

    /** Vrai si le niveau est « au repos » : boucle principale en attente de la VBL (Java ou 68000). */
    public boolean atRest() {
        if (main != null) return idle;
        return g.cpu.pc >= waitPc1 && g.cpu.pc <= waitPc2 && !g.cpu.supervisor;
    }

    /** Part des trames jouées en Java. */
    public String summary() {
        long all = javaFrames + cpuFrames;
        return String.format("niveau 1 en Java : %d trames sur %d (%.1f %%) ; rendu au 68000 : %s",
                javaFrames, all, all == 0 ? 0.0 : 100.0 * javaFrames / all, handbacks);
    }
}
