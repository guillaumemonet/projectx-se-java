package px.engine.front;

import px.engine.Mem;

/**
 * Programme du logo Team 17 (hires entrelacé) traduit en Java : deux listes Copper (une par demi-trame),
 * fondu d'entrée de la palette depuis le noir, 250 trames d'attente (le tir écourte), fondu au noir.
 * Chaque trame : attente de la ligne 255 puis de la ligne 288 ({@code h0_12c}).
 */
public final class Team17Logo extends BeamProgram {

    // variables du fondu
    private static final int MODE = 0x690, DELAY = 0x692, COUNT = 0x694, DONE = 0x696, N = 0x698, SRC = 0x69a, DST = 0x69e;
    private static final int STEPS = 0x704, ACC = 0x7c4;

    public Team17Logo(Mem m, int h0) {
        super(m, h0);
    }

    @Override
    protected void run() {
        planes(h0 + 0x9a8, h0 + 0xb2c, 4);
        planes(h0 + 0xafc, h0 + 0xb7c, 4);
        pointer(h0 + 0x9cc, h0 + 0x9d8);
        pointer(h0 + 0xb20, h0 + 0x884);
        fadeInInit(h0 + 0x928, h0 + 0x28b2c, 16);
        frame();
        for (int i = 0; i < 32; i++) m.custom(0x180 + 2 * i, 0);
        m.custom(0x100, 0xc204);
        while (true) {                                                   // ligne 160 d'une trame courte
            waitLine(0xa0);
            if ((m.chipRead.applyAsInt(0x004) & 0x8000) == 0) break;
        }
        m.customL(0x080, h0 + 0x884);
        frame();
        do {
            copyList();
            frame();
            fadeInStep();
        } while (m.w(h0 + DONE) == 0);
        for (int n = 250; n > 0; n--) {
            if (fire()) break;
            frame();
        }
        fadeOutInit(h0 + 0x928, h0 + 0x28b2c, 16);
        frame();
        do {
            copyList();
            frame();
            fadeOutStep();
        } while (m.w(h0 + DONE) == 0);
        d[0] = 0;
    }

    /** {@code h0_12c} : ligne 255, puis ligne 288 */
    private void frame() {
        waitLine(255);
        waitLine(288);
    }

    /** {@code h0_26} : n pointeurs de plans (mot fort en +2, faible en +6), un plan tous les $a000 octets */
    private void planes(int a0, int p, int n) {
        for (int i = 0; i < n; i++, a0 += 8, p += 0xa000) pointer(a0, p);
    }

    private void pointer(int a0, int p) {
        m.w(a0 + 6, p);
        m.w(a0 + 2, p >>> 16);
    }

    /** {@code h0_142} : copie des 16 couleurs dans la liste de l'autre demi-trame */
    private void copyList() {
        for (int i = 0; i < 16; i++) m.l(h0 + 0xa7c + 4 * i, m.l(h0 + 0x928 + 4 * i));
    }

    /** pas de chaque composante : (valeur × 256) / 15 */
    private void steps(int src, int stride, int n) {
        int a3 = h0 + STEPS;
        for (int i = 0; i < n; i++, src += stride) {
            int w = m.uw(src);
            m.w(a3, divu(w & 0xf00, 15));
            m.w(a3 + 2, divu((w << 4) & 0xf00, 15));
            m.w(a3 + 4, divu((w << 8) & 0xf00, 15));
            a3 += 6;
        }
    }

    private void clearAcc() {
        for (int i = 0; i < 0x30; i++) m.l(h0 + ACC + 4 * i, 0);
    }

    /** {@code h0_30a} : fondu du noir vers les couleurs {@code src} (liste Copper {@code dst}) */
    private void fadeInInit(int dst, int src, int n) {
        m.w(h0 + MODE, 2);
        clearAcc();
        steps(src, 2, n);
        m.w(h0 + N, n);
        m.l(h0 + DST, dst - 2);
        m.l(h0 + SRC, src - 2);
        m.w(h0 + DONE, 0);
    }

    /** {@code h0_4b6} : fondu des couleurs de la liste Copper {@code dst} vers le noir */
    private void fadeOutInit(int dst, int src, int n) {
        m.w(h0 + MODE, 3);
        clearAcc();
        steps(dst + 2, 4, n);
        int a3 = h0 + ACC, a2 = dst + 2;
        for (int i = 0; i < n; i++, a2 += 4) {
            int w = m.uw(a2);
            m.w(a3, w & 0xf00);
            m.w(a3 + 2, (w & 0xf0) << 4);
            m.w(a3 + 4, (w & 0xf) << 8);
            a3 += 6;
        }
        m.w(h0 + N, n);
        m.l(h0 + DST, dst - 2);
        m.w(h0 + DONE, 0);
    }

    /** compteur de trames du fondu : vrai quand le délai est écoulé */
    private boolean tick(int mode) {
        if (m.w(h0 + MODE) != mode || m.w(h0 + DONE) != 0) return false;
        m.w(h0 + COUNT, m.w(h0 + COUNT) + 1);
        if ((short) (m.w(h0 + COUNT) - m.w(h0 + DELAY)) < 0) return false;
        m.w(h0 + COUNT, 0);
        return true;
    }

    /** {@code h0_394} */
    private void fadeInStep() {
        if (!tick(2)) return;
        int a0 = m.l(h0 + DST), a1 = m.l(h0 + SRC), n = m.uw(h0 + N);
        int a2 = h0 + STEPS, a3 = h0 + ACC;
        int d6 = n * 3, d7 = d6;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            a1 += 2;
            for (int c = 0; c < 3; c++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * c);
                if ((m.w(a0) & mask) == (m.w(a1) & mask)) continue;
                m.w(a3, m.w(a3) + m.w(a2));
                int v = (m.w(a3) & 0xf00) >> (4 * c);
                m.w(a0, (m.w(a0) & ~mask) + v);
                d7 = (d7 & ~0xffff) | ((d7 - 1) & 0xffff);
            }
        }
        if (d7 == d6) {
            m.w(h0 + DONE, 1);
            m.w(h0 + MODE, 0);
        }
    }

    /** {@code h0_590} */
    private void fadeOutStep() {
        if (!tick(3)) return;
        int a0 = m.l(h0 + DST), n = m.uw(h0 + N);
        int a2 = h0 + STEPS, a3 = h0 + ACC;
        int d7 = 0;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            for (int c = 0; c < 3; c++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * c);
                if ((m.w(a0) & mask) == 0) continue;
                m.w(a3, m.w(a3) - m.w(a2));
                int v = (m.uw(a3) & 0xf00) >> (4 * c);
                m.w(a0, (m.w(a0) & ~mask) + v);
                d7++;
            }
        }
        if ((short) d7 == 0) {
            m.w(h0 + DONE, 1);
            m.w(h0 + MODE, 0);
        }
    }
}
