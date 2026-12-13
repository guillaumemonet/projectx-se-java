package px.engine.front;

import px.engine.Mem;

/**
 * Programme d'intro d'un niveau (le même code pour les 5 ; seules l'image et la palette changent),
 * traduit en Java. Une liste Copper donne à chaque ligne ses 6 pointeurs de plans : l'image apparaît en
 * se dépliant verticalement depuis le centre (63 trames), puis se replie sur sa seconde moitié et se
 * redéplie (60 trames), une étape par trame à la ligne 255. Le programme rend la main avec la liste
 * Copper de l'image en place ; le chargeur garde l'image affichée pendant le chargement.
 */
public final class LevelIntro extends BeamProgram {

    private static final int LIST = 0xf89e, LINES = 0xf8a4, LIST_END = 0x1129e, MIRROR = 0x12c70;
    private static final int SRC = 0x53c, DST = 0x540, SIDE = 0x544, TICK = 0x546, PALETTE = 0xdc;
    private static final int SCREEN = 0x12cd6, IMAGE = 0x746;

    public LevelIntro(Mem m, int h0) {
        super(m, h0);
    }

    @Override
    protected void run() {
        int flag = m.l(h0 + 0x2), palette = m.l(h0 + 0x12);            // opérandes propres à chaque intro
        if (m.w(flag) == 0) m.custom(0x09a, 0x4000);
        m.l(h0 + PALETTE, palette);
        int p = h0 + SCREEN;
        for (int i = 0, a1 = h0 + 0x21d7a; i < 6; i++, a1 += 8, p += 0x2800) {
            m.w(a1 + 6, p);
            m.w(a1 + 2, p >>> 16);
        }
        buildList(h0 + IMAGE);
        palette();
        for (int i = 0; i < 32; i++) m.l(h0 + 0x21cfa + 4 * i, m.l(h0 + 0xf76a + 4 * i));
        zoom(h0 + IMAGE, h0 + SCREEN);
        zoom(h0 + SCREEN, h0 + SCREEN);
        if (m.w(flag) == 0) m.custom(0x09a, 0xc000);
        a[0] = h0 + 0x21cfa;
        a[1] = m.l(h0 + PALETTE);
        a[2] = h0 + SCREEN;
        a[3] = h0 + 0x21fb2;
        m.customL(0x080, h0 + 0x21cd6);
    }

    /** {@code h0_c0} : les 32 couleurs dans la liste Copper */
    private void palette() {
        int a0 = m.l(h0 + PALETTE);
        for (int i = 0; i < 32; i++) m.w(h0 + 0xf76c + 4 * i, m.w(a0 + 2 * i));
    }

    /** {@code h0_e0} : une attente et 6 pointeurs de plans par ligne, de la ligne $2c à la ligne $12b */
    private void buildList(int image) {
        m.l(h0 + SRC, image);
        int a0 = h0 + LIST, d7 = image, d0 = 0x2c01ff00;
        int last = m.l(h0 + 0x196);                                     // dernière ligne avant $ffe1fffe
        while (true) {
            m.l(a0, d0);
            a0 += 4;
            d0 += 0x1000000;
            for (int k = 0; k < 6; k++) {
                m.w(a0, 0xe0 + 4 * k);
                m.w(a0 + 2, d7 >>> 16);
                m.w(a0 + 4, 0xe2 + 4 * k);
                m.w(a0 + 6, d7);
                a0 += 8;
                if (k < 5) d7 += 0x2800;
            }
            d7 -= 0xc7d8;
            if (d0 == 0x2c01ff00) return;
            if (d0 == 0xe1fffe) {
                d0 = 0x101ff00;
                continue;
            }
            if (d0 == last) d0 = 0xffe1fffe;
        }
    }

    /** {@code h0_39a} : dépliage de l'image {@code src} (moitié haute) / {@code dst} (moitié basse) */
    private void zoom(int src, int dst) {
        m.customL(0x080, h0 + 0xf746);
        m.l(h0 + SRC, src);
        m.l(h0 + DST, dst);
        int d2 = 0x80, d3 = 0, d4 = 0;
        do {
            waitLine(255);
            window(d2);
            int a0 = h0 + LINES + d3;
            for (int d1 = 0; d1 <= 0x80; d1++, a0 += 0x34) {
                int d0 = divu(d1 * 0x82, d2);
                if (Integer.compareUnsigned(a0, h0 + LIST_END) <= 0) line(a0, d0);
            }
            if (tick()) d4 += 0x34;
            d3 += d4;
            d2 -= divu(d4, 0x34);
        } while (d2 - 1 >= 0);
        m.b(h0 + SIDE, m.u8(h0 + SIDE) ^ 1);
        d2 = 1;
        do {
            waitLine(255);
            window(d2);
            int a0 = h0 + LINES + d3;
            for (int d1 = 0; d1 < 0x80; d1++, a0 += 0x34) {
                int d0 = divu(d1 * 0x82, d2);
                if (Integer.compareUnsigned(a0, h0 + LIST_END) <= 0 && Integer.compareUnsigned(a0, h0 + LIST) >= 0) line(a0, d0);
            }
            if (tick()) d4 -= 0x34;
            d3 -= d4;
            if (d3 < 0) d3 = 0;
            d2 += divu(d4, 0x34);
        } while (Integer.compareUnsigned(d2, 0x81) < 0);
    }

    /** fenêtre verticale (DIWSTRT / DIWSTOP dans la liste Copper) */
    private void window(int d2) {
        int d6 = (0xac - d2) & 0xffff;
        m.b(h0 + 0xf74c, d6);
        m.b(h0 + 0xf750, 0x157 - d6);
    }

    /** une trame sur 4 */
    private boolean tick() {
        m.w(h0 + TICK, m.w(h0 + TICK) + 1);
        if (m.w(h0 + TICK) <= 3) return false;
        m.w(h0 + TICK, 0);
        return true;
    }

    /** {@code h0_548} / {@code h0_64a} : pointeurs de la ligne {@code a0} et de sa symétrique */
    private void line(int a0, int d0) {
        int q = (d0 & 0xffff) * 0x28, p, mirror;
        if ((m.u8(h0 + SIDE) & 1) == 0) {
            int s = m.l(h0 + SRC);
            p = s + q;
            mirror = s + 0x2800 - q;
        } else {
            int s = m.l(h0 + DST);
            p = s + 0x2800 - q;
            mirror = s + q;
        }
        pointers(a0, p);
        pointers(h0 + MIRROR - (a0 - (h0 + LIST)) + 6, mirror);
    }

    private void pointers(int a, int p) {
        for (int k = 0; k < 6; k++, p += 0x2800) {
            m.w(a + 8 * k + 4, p);
            m.w(a + 8 * k, p >>> 16);
        }
    }
}
