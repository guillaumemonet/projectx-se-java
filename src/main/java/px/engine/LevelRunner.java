package px.engine;

import java.util.concurrent.Semaphore;
import px.game.AmigaBus;
import px.game.Machine;

/**
 * Fait tourner un niveau ({@link LevelCode} : démarrage, boucle principale, interruption Copper, VBL,
 * interruption audio, reprise après une mort, sortie) sur les puces simulées (mémoire, blitter, Paula,
 * affichage).
 *
 * <p>Le code du niveau tourne dans son propre fil, qui alterne strictement avec celui des trames.
 * Il reprend la main en début de trame (après la VBL qui l'a libéré), ou à la ligne 256 pour les
 * attentes du faisceau, comme sur l'Amiga.
 */
public final class LevelRunner implements StageRunner {

    private final Machine g;
    private final AmigaBus bus;
    private final Mem m;
    private final LevelCode l;
    private final String name;

    private Thread main;
    private final Semaphore toMain = new Semaphore(0), toFrame = new Semaphore(0);
    /** le niveau a rendu la main au chargeur */
    private volatile boolean done;
    private volatile RuntimeException error;
    /** le fil du niveau attend la ligne 256 (sinon le début de trame) */
    private volatile boolean atLine256;
    /** la boucle principale attend la VBL (état « au repos ») */
    private volatile boolean idle;
    private int copperLine;

    /** Niveau 1 à 5. */
    public static LevelRunner forStage(Machine g, int stage) {
        return switch (stage) {
            case 1 -> new LevelRunner(g, "niveau 1", (m, base) -> new px.engine.l1.Level1(m, base));
            case 2 -> new LevelRunner(g, "niveau 2", (m, base) -> new px.engine.l2.Level2(m, base));
            case 3 -> new LevelRunner(g, "niveau 3", (m, base) -> new px.engine.l3.Level3(m, base));
            case 4 -> new LevelRunner(g, "niveau 4", (m, base) -> new px.engine.l4.Level4(m, base));
            case 5 -> new LevelRunner(g, "niveau 5", (m, base) -> new px.engine.l5.Level5(m, base));
            default -> throw new IllegalArgumentException("niveau " + stage);
        };
    }

    public LevelRunner(Machine g, String name, java.util.function.BiFunction<Mem, int[], LevelCode> code) {
        this.g = g;
        this.bus = g.bus;
        this.m = new Mem(bus.ram);
        m.chips = (r, v) -> bus.write16(0xdff000 | r, v);
        m.chipRead = r -> bus.read16(0xdff000 | r);
        m.ciaRead = bus::read8;
        m.ciaWrite = (a, v) -> { bus.write8(a, v); return 0; };
        this.name = name;
        this.l = code.apply(m, g.base);
        l.frameWait = n -> { for (int i = 0; i < n; i++) yieldFrame(false); };
        l.lineWait = () -> yieldFrame(true);
        l.interruptsOn = this::pendingInterrupts;
        l.framesRun = true;
    }

    /** Graine du hasard imposée au démarrage (tests : celle de l'original). */
    public void seedOverride(Runnable r) {
        l.seedOverride = r;
    }

    /** Une trame. */
    @Override
    public void frame() {
        if (g.finished) return;
        if (error != null) throw error;
        if (main == null) start();
        copperLine = g.copperInterruptLine();                          // liste Copper du début de trame
        if (!atLine256) {
            resume();
            if (done) {
                g.finished = true;
                return;
            }
        }
        interrupts();
        if (strayAudio) {                          // l'original part dans le chargeur : la démo s'arrête là
            g.d[0] = 0;
            g.d[7] = 0x45;
            g.finished = true;
        }
    }

    /** Interruptions de la trame : son par tranches (interruption audio), Copper, ligne 256, VBL. */
    private void interrupts() {
        int produced = 0;
        // interruption Copper : seulement si la liste Copper courante la déclenche, à sa ligne
        int copperSlice = copperLine < 0 ? -1 : copperLine * SLICES / Machine.PAL_LINES + 1;
        for (int slice = 1; slice <= SLICES; slice++) {
            if (slice == copperSlice) {
                if (enabled()) l.copperInterrupt();
                else copperPending = true;                        // INTREQ posé par le Copper, servi plus tard
            }
            if (slice == LINE256_SLICE) {
                if (atLine256) {
                    resume();
                    if (done) throw new IllegalStateException(name + " : sortie à la ligne 256");
                }
            }
            int upto = Machine.AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(g.audio, produced * 2, upto - produced);
            produced = upto;
            if ((bus.pendingInterrupts() & 0x780) != 0) {
                if (bus.read32(0x70) == l.audioHandler()) l.audioInterrupt();
                else strayAudio = true;
            }
        }
        if (enabled()) l.verticalBlank();
        else vblPending = true;
        g.frame++;
    }

    /**
     * Interruption audio ouverte sans que le niveau ait posé son gestionnaire ({@code $70} contient encore
     * le code du chargeur, {@code jsr $32ee}) : en démo, le niveau 2 joue une voix en flux (sons $1b-$2d,
     * canal 2) alors que le gestionnaire n'est posé qu'avec la musique ; l'original part alors dans la
     * vérification de la disquette 1 et ne revient pas. Le remake arrête la démo à cette trame, comme un
     * abandon (retour au titre).
     */
    private boolean strayAudio;

    /** interruptions Copper et VBL arrivées pendant que le niveau les masquait (pause) */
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
    private static final int LINE256_SLICE = 256 * SLICES / Machine.PAL_LINES + 1;

    private void start() {
        int block = g.a[0];
        main = new Thread(() -> levelThread(block), name);
        main.setDaemon(true);
        main.start();
    }

    /** Donne la main au fil du niveau jusqu'à ce qu'il attende ou s'arrête. */
    private void resume() {
        toMain.release();
        toFrame.acquireUninterruptibly();
        if (error != null) throw error;
    }

    /** Côté niveau : rend la main ; reprise au début de la trame suivante, ou à la ligne 256. */
    private void yieldFrame(boolean line256) {
        atLine256 = line256;
        toFrame.release();
        toMain.acquireUninterruptibly();
    }

    private void levelThread(int block) {
        toMain.acquireUninterruptibly();
        try {
            int next = l.levelEntry(block);
            if (next == LevelCode.RESTART) next = mainLoop();
            int key = l.levelExit(next);                                  // le chargeur lit d7
            g.d[0] = 0;
            g.d[7] = key;
        } catch (RuntimeException ex) {
            error = ex;
        } finally {
            done = true;
            toFrame.release();
        }
    }

    /** La boucle principale, reprises après une mort comprises ; renvoie l'adresse de sortie. */
    private int mainLoop() {
        while (true) {
            l.mainPreamble();
            idle = true;
            while (m.w(l.vblFlag()) == 0) yieldFrame(false);             // attente de la VBL
            idle = false;
            switch (l.mainIteration()) {
                case 2 -> { return ESCAPE; }
                case 1 -> {                                               // fin de boucle : reprise du niveau, ou sortie
                    int next = l.afterMainLoop();
                    if (next != LevelCode.RESTART) return next;
                }
                default -> { }
            }
        }
    }

    /** sortie par Échap */
    private static final int ESCAPE = 0x70;

    /** Vrai si le niveau est « au repos » : boucle principale en attente de la VBL. */
    @Override
    public boolean atRest() {
        return idle;
    }
}
