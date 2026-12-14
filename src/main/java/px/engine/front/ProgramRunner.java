package px.engine.front;

import java.util.concurrent.Semaphore;
import java.util.function.BiFunction;
import px.engine.Mem;
import px.game.AmigaBus;
import px.game.OriginalLevel;

/**
 * Fait tourner un programme du front-end traduit en Java ({@link BeamProgram}) sur la couche matérielle
 * de l'émulateur (mémoire, affichage, Paula) à la place du 68000. Le programme tourne dans son propre fil,
 * qui alterne strictement avec celui des trames : chaque trame parcourt les 313 lignes et reprend le
 * programme à la ligne qu'il attend ; puis bascule trame longue / courte (entrelacé) et VBL, comme
 * {@link OriginalLevel#runFrame()}.
 */
public final class ProgramRunner {

    private final OriginalLevel g;
    private final AmigaBus bus;
    public final BeamProgram program;

    private Thread thread;
    private final Semaphore toProgram = new Semaphore(0), toFrame = new Semaphore(0);
    private volatile boolean done;
    private volatile long targetFrame;
    private volatile int targetLine, line;
    private volatile RuntimeException error;

    private static final int SLICES = 16;

    public ProgramRunner(OriginalLevel g, BiFunction<Mem, Integer, BeamProgram> factory) {
        this.g = g;
        this.bus = g.bus;
        program = factory.apply(memory(g), g.base[0]);
        program.beam = new BeamProgram.Beam() {
            @Override
            public void waitLine(int l) {
                targetFrame = l > line ? g.frame : g.frame + 1;
                targetLine = l;
                yieldToFrame();
            }

            @Override
            public void nextFrame() {
                targetFrame = g.frame + 1;
                targetLine = 0;
                yieldToFrame();
            }

            @Override
            public int line() {
                return line;
            }
        };
    }

    /** La mémoire du programme : celle de l'émulateur, puces et CIA par le bus. */
    public static Mem memory(OriginalLevel g) {
        AmigaBus bus = g.bus;
        Mem m = new Mem(bus.ram);
        m.chips = (r, v) -> bus.write16(0xdff000 | r, v);
        m.chipRead = r -> bus.read16(0xdff000 | r);
        m.ciaRead = bus::read8;
        m.ciaWrite = (a, v) -> { bus.write8(a, v); return 0; };
        return m;
    }

    /** Une trame. */
    public void frame() {
        if (g.finished) return;
        if (thread == null) start();
        int produced = 0;
        for (int l = 0; l < OriginalLevel.PAL_LINES; l++) {
            line = l;
            if (!done && targetFrame == g.frame && targetLine == l) resume();
            if (done) {
                finish();
                return;
            }
            if ((l + 1) % 20 == 0 || l == OriginalLevel.PAL_LINES - 1) {
                int upto = OriginalLevel.AUDIO_FRAMES * (l + 1) / OriginalLevel.PAL_LINES;
                bus.paula.render(g.audio, produced * 2, upto - produced);
                produced = upto;
            }
        }
        if ((bus.custom[0x100 >> 1] & 4) != 0 || bus.laceSeen) bus.longFrame = !bus.longFrame; else bus.longFrame = true;
        bus.requestInterrupt(5);                        // INTREQR bit 5 lu par le gestionnaire, comme sur le 68000
        program.verticalBlank();
        if (g.cpu.intMask < 3) bus.acknowledgeInterrupt(5);
        g.frame++;
    }

    private void start() {
        targetFrame = g.frame;
        targetLine = 0;
        thread = new Thread(() -> {
            toProgram.acquireUninterruptibly();
            try {
                program.run();
            } catch (RuntimeException ex) {
                error = ex;
                System.err.println("ATTENTION : programme Java du front-end : " + ex);
                ex.printStackTrace();
            } finally {
                done = true;
                toFrame.release();
            }
        }, "front");
        thread.setDaemon(true);
        thread.start();
    }

    private void resume() {
        targetFrame = -1;
        toProgram.release();
        toFrame.acquireUninterruptibly();
    }

    private void yieldToFrame() {
        toFrame.release();
        toProgram.acquireUninterruptibly();
    }

    private void finish() {
        System.arraycopy(program.d, 0, g.cpu.d, 0, 8);
        System.arraycopy(program.a, 0, g.cpu.a, 0, 7);
        g.cpu.pc = OriginalLevel.EXIT;
        g.finished = true;
    }

    public RuntimeException error() {
        return error;
    }

    public boolean finished() {
        return g.finished;
    }
}
