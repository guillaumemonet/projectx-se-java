package px.engine.front;

import px.engine.Mem;

/**
 * Routine de fondu de palette commune aux programmes du front-end (logo : variables en {@code h0_690},
 * meilleurs scores : {@code h0_1ef2}) : mêmes variables dans le même ordre, mêmes tables.
 * <ul>
 *   <li>mode 2 : du noir (ou des couleurs de la liste) vers une palette, composantes accumulées en 8.8 ;</li>
 *   <li>mode 3 : de la liste Copper vers le noir ;</li>
 *   <li>mode 1 : éclair, la liste prend d'un coup d'autres couleurs puis revient d'un cran par étape.</li>
 * </ul>
 * Une étape tous les {@code DELAY} appels ; {@code DONE} passe à 1 à la fin.
 */
final class PaletteFade {

    private static final int MODE = 0, DELAY = 2, COUNT = 4, DONE = 6, N = 8, SRC = 0xa, DST = 0xe, DIRS = 0x12;

    private final Mem m;
    private final int v, STEPS, ACC;

    /** Variables en {@code vars}, pas en +$74, cumuls en +$134 (logo, meilleurs scores). */
    PaletteFade(Mem m, int vars) {
        this(m, vars, 0x74);
    }

    /** Pas en {@code vars + steps}, cumuls $c0 octets plus loin (la fin : +$72). */
    PaletteFade(Mem m, int vars, int steps) {
        this.m = m;
        this.v = vars;
        this.STEPS = steps;
        this.ACC = steps + 0xc0;
    }

    boolean done() {
        return m.w(v + DONE) != 0;
    }

    void delay(int frames) {
        m.w(v + DELAY, frames);
    }

    /** pas de chaque composante : (valeur × 256) / 15 */
    private void steps(int src, int stride, int n) {
        int a3 = v + STEPS;
        for (int i = 0; i < n; i++, src += stride, a3 += 6) {
            int w = m.uw(src);
            m.w(a3, BeamProgram.divu(w & 0xf00, 15));
            m.w(a3 + 2, BeamProgram.divu((w << 4) & 0xf00, 15));
            m.w(a3 + 4, BeamProgram.divu((w << 8) & 0xf00, 15));
        }
    }

    private void clearAcc() {
        for (int i = 0; i < 0x30; i++) m.l(v + ACC + 4 * i, 0);
    }

    /** Mode 2 : la liste Copper {@code dst} va vers les couleurs {@code src} ({@code h0_30a} / {@code h0_1b8c}). */
    void inInit(int dst, int src, int n) {
        m.w(v + MODE, 2);
        clearAcc();
        steps(src, 2, n);
        m.w(v + N, n);
        m.l(v + DST, dst - 2);
        m.l(v + SRC, src - 2);
        m.w(v + DONE, 0);
    }

    /** Mode 3 : les couleurs de la liste Copper {@code dst} vont vers le noir ({@code h0_4b6} / {@code h0_1d1e}). */
    void outInit(int dst, int n) {
        m.w(v + MODE, 3);
        clearAcc();
        steps(dst + 2, 4, n);
        int a3 = v + ACC, a2 = dst + 2;
        for (int i = 0; i < n; i++, a2 += 4, a3 += 6) {
            int w = m.uw(a2);
            m.w(a3, w & 0xf00);
            m.w(a3 + 2, (w & 0xf0) << 4);
            m.w(a3 + 4, (w & 0xf) << 8);
        }
        m.w(v + N, n);
        m.l(v + DST, dst - 2);
        m.w(v + DONE, 0);
    }

    /** compteur du délai : vrai quand une étape doit avoir lieu */
    private boolean tick(int mode) {
        if (m.w(v + MODE) != mode || m.w(v + DONE) != 0) return false;
        m.w(v + COUNT, m.w(v + COUNT) + 1);
        if ((short) (m.w(v + COUNT) - m.w(v + DELAY)) < 0) return false;
        m.w(v + COUNT, 0);
        return true;
    }

    /** Étape du mode 2 ({@code h0_394} / {@code h0_1c08}) ; faux si rien n'a été fait (autre mode, fini, délai). */
    boolean inStep() {
        if (!tick(2)) return false;
        int a0 = m.l(v + DST), a1 = m.l(v + SRC), n = m.uw(v + N);
        int a2 = v + STEPS, a3 = v + ACC;
        int d6 = n * 3, d7 = d6;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            a1 += 2;
            for (int c = 0; c < 3; c++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * c);
                if ((m.w(a0) & mask) == (m.w(a1) & mask)) continue;
                m.w(a3, m.w(a3) + m.w(a2));
                m.w(a0, (m.w(a0) & ~mask) + ((m.uw(a3) & 0xf00) >> (4 * c)));
                d7 = (d7 & ~0xffff) | ((d7 - 1) & 0xffff);
            }
        }
        if (d7 == d6) {
            m.w(v + DONE, 1);
            m.w(v + MODE, 0);
        }
        return true;
    }

    /** Étape du mode 3 ({@code h0_590} / {@code h0_1dea}) ; faux si rien n'a été fait. */
    boolean outStep() {
        if (!tick(3)) return false;
        int a0 = m.l(v + DST), n = m.uw(v + N);
        int a2 = v + STEPS, a3 = v + ACC;
        int d7 = 0;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            for (int c = 0; c < 3; c++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * c);
                if ((m.w(a0) & mask) == 0) continue;
                m.w(a3, m.w(a3) - m.w(a2));
                m.w(a0, (m.w(a0) & ~mask) + ((m.uw(a3) & 0xf00) >> (4 * c)));
                d7++;
            }
        }
        if ((short) d7 == 0) {
            m.w(v + DONE, 1);
            m.w(v + MODE, 0);
        }
        return true;
    }

    /**
     * Mode 1 ({@code h0_19da}) : la liste Copper {@code copper} prend les couleurs {@code flash}, puis revient
     * d'un cran par composante et par étape vers {@code normal}.
     */
    void flashInit(int flash, int normal, int copper, int n) {
        m.w(v + MODE, 1);
        m.w(v + N, n);
        m.l(v + SRC, normal);
        m.l(v + DST, copper);
        int a2 = flash, a1 = normal, a3 = v + DIRS;
        for (int i = n & 0xff; ; ) {
            for (int c = 0; c < 3; c++) {
                int mask = 0xf00 >> (4 * c);
                int d1 = m.uw(a2) & mask, d2 = m.uw(a1) & mask;
                m.b(a3++, d2 < d1 ? 0xff : d2 > d1 ? 1 : 0);
            }
            a2 += 2;
            a1 += 2;
            i = (i - 1) & 0xff;
            if (i == 0) break;
        }
        int a = copper + 2;
        for (int i = n & 0xff, a0 = flash; ; a0 += 2, a += 4) {
            m.w(a, m.w(a0));
            i = (i - 1) & 0xff;
            if (i == 0) break;
        }
        m.w(v + DONE, 0);
    }

    /** Étape du mode 1 ({@code h0_1a8c}) ; faux si rien n'a été fait. */
    boolean flashStep() {
        if (m.w(v + MODE) != 1 || m.w(v + DONE) != 0) return false;
        m.w(v + COUNT, m.w(v + COUNT) + 1);
        if ((short) (m.w(v + COUNT) - m.w(v + DELAY)) < 0) return false;
        m.w(v + COUNT, 0);
        int n = m.uw(v + N);
        int a0 = m.l(v + DST) + 2, a1 = m.l(v + SRC), a3 = v + DIRS;
        int d7 = 0;
        for (int i = n & 0xff; ; ) {
            int w = m.uw(a0), target = m.uw(a1);
            if ((w & 0xf00) == (target & 0xf00)) d7++;
            else m.w(a0, (m.uw(a0) & 0xff) | (((((w & 0xf00) >>> 8) + m.u8(a3)) & 0xff) << 8));
            a3++;
            w = m.uw(a0);
            if ((w & 0xf0) == (target & 0xf0)) d7++;
            else m.w(a0, (m.uw(a0) & 0xf0f) | ((((((w & 0xf0) >>> 4) + m.u8(a3)) & 0xff) << 4) & 0xffff));
            a3++;
            w = m.uw(a0);
            if ((w & 0xf) == (target & 0xf)) d7++;
            else m.w(a0, (m.uw(a0) & 0xff0) | (((w & 0xf) + m.u8(a3)) & 0xff));
            a3++;
            a1 += 2;
            a0 += 4;
            i = (i - 1) & 0xff;
            if (i == 0) break;
        }
        d7 &= 0xff;
        if ((short) BeamProgram.divu(d7, 3) == (short) n) {
            m.w(v + DONE, 1);
            m.w(v + MODE, 0);
        }
        return true;
    }
}
