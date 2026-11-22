package px.engine.l1;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Semaphore;
import px.engine.Mem;
import px.game.AmigaBus;
import px.game.OriginalLevel;

/**
 * Fait tourner le niveau 1 en Java (démarrage, boucle principale, interruption Copper, VBL,
 * interruption audio, reprise après une mort, sortie) sur la même couche matérielle que l'émulateur
 * (mémoire, blitter, Paula, affichage) : le 68000 n'exécute rien.
 *
 * <p>Le code du niveau tourne dans son propre fil, qui alterne strictement avec celui des trames.
 * Il reprend la main en début de trame (après la VBL qui l'a libéré), ou à la ligne 256 pour les
 * attentes du faisceau ({@code h0_96}), comme sur le 68000. Si un tour de boucle principale
 * rencontre une routine non traduite, ses écritures sont annulées et le 68000 fait ce tour ; Java
 * reprend dès qu'il attend de nouveau la VBL.
 */
public final class Level1Runner {

    private final OriginalLevel g;
    private final AmigaBus bus;
    private final Mem m;
    private final Level1 l;
    private final int waitPc1, waitPc2, entryPc;

    private Thread main;
    private final Semaphore toMain = new Semaphore(0), toFrame = new Semaphore(0);
    /** ce que le fil du niveau a fait en rendant la main */
    private volatile int state;
    private static final int WAITING = 0, HANDBACK = 1, EXIT = 2, FINISHED = 3;
    private volatile String reason;
    private volatile int exitPc;
    /** le fil du niveau attend la ligne 256 (sinon le début de trame) */
    private volatile boolean atLine256;
    /** la trame en cours a passé la ligne 256 */
    private volatile boolean pastLine256;
    /** la boucle principale attend la VBL (état « au repos », comparable au 68000) */
    private volatile boolean idle;
    private Map<Integer, Byte> undo;
    private int copperLine;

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
        l.frameWait = n -> { for (int i = 0; i < n; i++) yieldFrame(false); };
        l.lineWait = () -> yieldFrame(true);
        l.interruptsOn = this::pendingInterrupts;
        l.framesRun = true;
        this.waitPc1 = g.base[0] + 0x928;
        this.waitPc2 = g.base[0] + 0x92e;
        this.entryPc = g.base[0];
    }

    /** Graine du hasard imposée au démarrage (outils de test : celle de l'original). */
    public void seedOverride(Runnable r) {
        l.seedOverride = r;
    }

    /** Une trame : en Java dès que possible (entrée du niveau ou attente de la VBL), sinon par le 68000. */
    public void frame() {
        if (g.finished) return;
        if (main == null) {
            if (g.cpu.pc == entryPc && g.frame == 0) start(true);
            else if (g.cpu.pc >= waitPc1 && g.cpu.pc <= waitPc2 && !g.cpu.supervisor) start(false);
        }
        if (main == null) {
            g.runFrame();
            cpuFrames++;
            return;
        }
        copperLine = g.copperInterruptLine();                          // liste Copper du début de trame
        pastLine256 = false;
        if (!atLine256) {
            resume();
            if (afterResume()) return;
        }
        interrupts();
        javaFrames++;
    }

    /** Traite ce que le fil du niveau a fait ; vrai si la trame est finie (68000 ou niveau terminé). */
    private boolean afterResume() {
        switch (state) {
            case HANDBACK -> {                     // ce tour est rendu au 68000, qui attend en h0_928
                handbacks.merge(reason, 1, Integer::sum);
                main = null;
                state = WAITING;
                g.cpu.pc = waitPc1;
                g.runFrame();
                cpuFrames++;
                return true;
            }
            case EXIT -> {                         // sortie vers du code non traduit : le 68000 continue
                main = null;
                state = WAITING;
                g.cpu.a[7] += 4;
                g.cpu.pc = exitPc;
                g.runFrame();
                cpuFrames++;
                return true;
            }
            case FINISHED -> {                     // niveau quitté : le chargeur lit d7
                main = null;
                g.cpu.pc = OriginalLevel.EXIT;
                g.finished = true;
                javaFrames++;
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** Interruptions de la trame en Java : son par tranches (interruption audio), Copper, ligne 256, VBL. */
    private void interrupts() {
        int produced = 0;
        // interruption Copper : seulement si la liste Copper courante la déclenche, à sa ligne
        int copperSlice = copperLine < 0 ? -1 : copperLine * SLICES / OriginalLevel.PAL_LINES + 1;
        for (int slice = 1; slice <= SLICES; slice++) {
            if (slice == copperSlice) {
                if (enabled()) l.copperInterrupt();
                else copperPending = true;                        // INTREQ posé par le Copper, servi plus tard
            }
            if (slice == LINE256_SLICE) {
                pastLine256 = true;
                if (main != null && atLine256) {
                    resume();
                    if (state != WAITING) throw new IllegalStateException("niveau 1 : sortie à la ligne 256");
                }
            }
            int upto = OriginalLevel.AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(g.audio, produced * 2, upto - produced);
            produced = upto;
            if ((bus.pendingInterrupts() & 0x780) != 0 && bus.read32(0x70) == g.base[0] + 0x20e2) l.audioInterrupt();
        }
        if (enabled()) l.verticalBlank();
        else vblPending = true;
        g.frame++;
    }

    /** interruptions Copper et VBL arrivées pendant que le 68000 les masquait (pause) */
    private boolean copperPending, vblPending;

    private boolean enabled() {
        return (bus.read16(0xdff01c) & 0x4000) != 0;
    }

    /** Réouverture des interruptions : niveau 3 en attente, Copper avant VBL (l'audio suit à la fin de la tranche). */
    private void pendingInterrupts() {
        if (copperPending) l.copperInterrupt();
        if (vblPending) l.verticalBlank();
        copperPending = vblPending = false;
    }

    private static final int SLICES = 16;
    /** tranche où le faisceau atteint la ligne 256 */
    private static final int LINE256_SLICE = 256 * SLICES / OriginalLevel.PAL_LINES + 1;

    private void start(boolean fromEntry) {
        state = WAITING;
        atLine256 = false;
        int block = g.cpu.a[0];
        // pile du 68000 comme dans la boucle principale (jsr h0_904 depuis h0_58), pour lui rendre la main
        if (fromEntry) g.cpu.push32(g.base[0] + 0x5e);
        main = new Thread(() -> levelThread(fromEntry, block), "niveau 1");
        main.setDaemon(true);
        main.start();
    }

    /** Donne la main au fil du niveau jusqu'à ce qu'il attende ou s'arrête. */
    private void resume() {
        toMain.release();
        toFrame.acquireUninterruptibly();
    }

    /** Côté niveau : rend la main ; reprise au début de la trame suivante, ou à la ligne 256. */
    private void yieldFrame(boolean line256) {
        atLine256 = line256;
        toFrame.release();
        toMain.acquireUninterruptibly();
    }

    private void levelThread(boolean fromEntry, int block) {
        toMain.acquireUninterruptibly();
        try {
            if (fromEntry) {
                int next = l.levelEntry(block);
                atLine256 = false;
                if (next != Level1.RESTART) { finish(next); return; }
                l.mainPreamble();
            }
            while (true) {
                idle = true;
                while (m.w(g.base[0] + 0x294) == 0) yieldFrame(false);   // attente de la VBL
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
                if (r == 2) { finish(0x70); return; }                   // Échap
                if (r == 1) {                                             // fin de boucle : reprise du niveau
                    int next;
                    try {
                        next = l.afterMainLoop();
                    } catch (Level1.Untranslated u) {
                        handbacks.merge("reprise : " + u.getMessage(), 1, Integer::sum);
                        exitPc = g.base[0] + 0x5e;
                        state = EXIT;
                        return;
                    }
                    if (next != Level1.RESTART) { finish(next); return; }
                }
                l.mainPreamble();
            }
        } catch (RuntimeException ex) {
            reason = "erreur : " + ex;
            state = HANDBACK;
            System.err.println("ATTENTION : moteur Java du niveau 1 : " + ex);
            ex.printStackTrace();
        } finally {
            toFrame.release();
        }
    }

    /** Sortie du niveau en Java, comme le 68000 rend la main au chargeur (d7 = touche). */
    private void finish(int at) {
        try {
            int key = l.levelExit(at);
            g.cpu.d[0] = 0;
            g.cpu.d[7] = (g.cpu.d[7] & ~0xff) | key;
            state = FINISHED;
        } catch (Level1.Untranslated u) {
            handbacks.merge("sortie : " + u.getMessage(), 1, Integer::sum);
            exitPc = g.base[0] + at;
            state = EXIT;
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
