package px.engine.front;

import px.engine.Mem;

/**
 * Programme d'origine du front-end (logo, intros, meilleurs scores, menu, fin) traduit en Java. Ces
 * programmes se calent sur le faisceau ({@code VHPOSR}) : le code Java attend une ligne par
 * {@link #waitLine}, et {@link ProgramRunner} le reprend quand le faisceau y arrive. Le temps d'exécution
 * du 68000 n'existe pas ici : tout le travail entre deux attentes a lieu à la ligne de reprise.
 */
public abstract class BeamProgram {

    /** Attentes du faisceau (fournies par {@link ProgramRunner}). */
    public interface Beam {
        /** Jusqu'à la ligne {@code line} (0-312) : dans cette trame si le faisceau ne l'a pas passée, sinon la suivante. */
        void waitLine(int line);

        /** Jusqu'au début de la trame suivante (après sa VBL). */
        void nextFrame();

        /** Ligne où le programme a repris. */
        int line();
    }

    protected final Mem m;
    protected final int h0;
    Beam beam;
    /** registres rendus au chargeur (d0-d7, a0-a7), recopiés dans la machine à la fin */
    public final int[] d = new int[8], a = new int[8];

    protected BeamProgram(Mem m, int h0) {
        this.m = m;
        this.h0 = h0;
    }

    /** Le programme, jusqu'à son {@code rts} final. */
    protected abstract void run();

    /** VBL de fin de trame (si le programme en a installé une). */
    protected void verticalBlank() {
    }

    protected final void waitLine(int line) {
        beam.waitLine(line);
    }

    protected final void nextFrame() {
        beam.nextFrame();
    }

    /**
     * {@code cmpi.b #v,VHPOSR / bcs} : attend une ligne dont l'octet bas vaut au moins {@code v} ; sans attendre
     * si le faisceau y est déjà.
     */
    protected final void waitByteAtLeast(int v) {
        if ((beam.line() & 0xff) >= v) return;
        waitLine(v);
    }

    /** {@code divu.w} : reste:quotient ; débordement : dividende inchangé. */
    protected static int divu(int dividend, int divisor) {
        int dv = divisor & 0xffff;
        long q = Integer.toUnsignedLong(dividend) / dv, r = Integer.toUnsignedLong(dividend) % dv;
        if (q > 0xffff) return dividend;
        return (int) ((r << 16) | q);
    }

    /** bouton de tir de la manette (port 1), actif à 0 */
    protected final boolean fire() {
        return (m.cia(0xbfe001) & 0x80) == 0;
    }
}
