package px.engine.front;

import px.engine.Mem;

/**
 * Programme des meilleurs scores (embarqué dans l'exécutable du menu), traduit en Java. Appelé comme le
 * fait le menu : d0/d1 = scores des joueurs 1/2, d2/d3 = leurs vaisseaux, a0 = table des scores du
 * chargeur (10 × score, vaisseau, puis 10 noms de 8 lettres), a1 = octet clavier du chargeur.
 *
 * <p>Arrivée du titre (fondu, barres qui descendent), puis pour chaque joueur qui entre dans la table :
 * son rang, la saisie du nom (lettres, chiffres, Retour arrière, Entrée ou tir), l'insertion. Ensuite la
 * table défile, avec ses éclairs (tracés au blitter, double tampon) et ses deux étincelles qui retombent,
 * jusqu'au tir, au bouton de la souris ou à la fin du compte à rebours ; fondu au noir et retour (d0 = 1
 * si une saisie ou un bouton a eu lieu).
 *
 * <p>Seul le mode « appelé par le menu » ({@code h0_168} ≠ 0) est traduit : c'est celui du jeu. Seul, le
 * programme jouerait sa propre musique ({@code h0_20f0}).
 */
public final class Hiscores extends BeamProgram {

    private static final int CALLED = 0x168, SCORE1 = 0xb52, SCORE2 = 0xb56, CRAFT1 = 0xb5a, CRAFT2 = 0xb5e, TABLE = 0x2a84,
            KEY = 0x2c34, SHOWN = 0x2b68, COUNTDOWN_ON = 0x2c2c, COUNTDOWN = 0x2c30, RESULT = 0x2c2e, CRAFT = 0x580,
            CURSOR = 0x80e, NAME = 0x816, NAME_LAST = 0x81d, NAME_BUFFER = 0x7ce, FONT = 0x22f8, BARS_TOP = 0xdde,
            BARS_FLAG = 0xe50, BUFFER = 0x12c0, BUFFER_FLIP = 0x12c4, SPARK1 = 0x11d2, SPARK2 = 0x11f2, SLOTS = 0x11be,
            LIGHTNING = 0x16c8, SEED = 0x19bc, DIGITS_DONE = 0x502;
    private static final int[] BOLTS = {0x2c38, 0x2c78, 0x2cb8};
    private static final int SPRITES = 0x17f6, SPRITE_SIZE = 0x1c;

    private final PaletteFade fade;

    public Hiscores(Mem m, int h0) {
        super(m, h0);
        fade = new PaletteFade(m, h0 + 0x1ef2);
    }

    /** registres d'entrée (posés par l'appelant dans le 68000) */
    private int d0, d1, d2, d3, a0, a1;

    public Hiscores registers(int[] d, int[] a) {
        d0 = d[0];
        d1 = d[1];
        d2 = d[2];
        d3 = d[3];
        a0 = a[0];
        a1 = a[1];
        return this;
    }

    private int at(int off) {
        return h0 + off;
    }

    @Override
    protected void run() {
        if (m.w(at(CALLED)) == 0) {                                     // programme lancé seul
            m.custom(0x09a, 0x4000);
            a0 = at(0x2a88);
            a1 = at(0x217a);
            d0 = at(0x38c10);
            d1 = 0;
            d2 = 1;
            d3 = 2;
        }
        frame();
        m.customL(0x080, at(0x244c));
        frame();
        m.l(at(SCORE1), d0);
        m.l(at(SCORE2), d1);
        m.l(at(CRAFT1), d2);
        m.l(at(CRAFT2), d3);
        m.l(at(TABLE), a0);
        m.l(at(KEY), a1);
        init();
        titleIn();
        fade.delay(2);
        while (true) {
            if (m.l(at(0x20e6)) != 0) m.l(at(0x20e6), m.l(at(0x20e6)) - 1);
            music();
            update();
            if (fade.flashStep()) copperFix();
            if (fade.inStep()) copperFix();
            outStep();
            waitByteAtLeast(0xab);
            if (m.l(at(SCORE1)) != 0) entry(SCORE1, CRAFT1, 0xb4e, 0xa7a, 0xad3);
            else if (m.l(at(SCORE2)) != 0) entry(SCORE2, CRAFT2, 0xb50, 0xae4, 0xb3d);
            if (m.l(at(SCORE1)) == 0 && m.l(at(SCORE2)) == 0 && m.w(at(SHOWN)) == 0) {
                tableText();
                drawTable();
                m.w(at(SHOWN), 1);
                m.w(at(0x26be), 0xffd8);
                m.w(at(COUNTDOWN_ON), 1);
            }
            waitLine(0xaa);
            scroll();
            boolean leave = false;
            if (m.w(at(COUNTDOWN_ON)) != 0) {
                if (fire()) leave = true;
                else {
                    m.l(at(COUNTDOWN), m.l(at(COUNTDOWN)) - 1);
                    if (m.l(at(COUNTDOWN)) < 0) leave = true;
                }
            }
            if (!leave) {
                if ((m.cia(0xbfe001) & 0x40) != 0) continue;
                m.w(at(RESULT), 1);
            }
            break;
        }
        if (fire()) m.w(at(RESULT), 1);
        titleOut();
        if (m.w(at(CALLED)) == 0) m.custom(0x09a, 0xc000);
        d[0] = m.uw(at(RESULT));
    }

    /** {@code h0_1606} : ligne 255, puis 256 ; puis la musique */
    private void frame() {
        waitLine(255);
        waitLine(256);
        music();
    }

    /** {@code h0_20ea} : musique du programme lancé seul */
    private void music() {
        if (m.w(at(CALLED)) != 0) return;
        throw new UnsupportedOperationException("meilleurs scores lancés seuls (musique h0_20f0) : non traduit");
    }

    /** {@code h0_1dea} et sa suite : fondu au noir, puis la liste Copper et le fond qui s'assombrit */
    private void outStep() {
        if (!fade.outStep()) return;
        copperFix();
        if (m.w(at(0x289a)) != 0) m.w(at(0x289a), m.w(at(0x289a)) - 0x111);
    }

    /** {@code h0_1b6a} */
    private void copperFix() {
        m.w(at(0x289a), m.w(at(0x28c6)));
        m.l(at(0x2618), 0x01006600);
    }

    // ------------------------------------------------------------------ saisie

    /** {@code h0_506} / {@code h0_542} puis {@code h0_584} : un joueur qui a fait un score */
    private void entry(int score, int craft, int shownFlag, int rankText, int rankDest) {
        int d0 = m.l(at(score));
        if (d0 - m.l(m.l(at(TABLE)) + 0x48) < 0) {                     // pas dans la table
            m.l(at(score), 0);
            return;
        }
        m.w(at(RESULT), 1);
        rank(score, shownFlag, rankText, rankDest);
        int d7 = m.l(at(craft));
        m.l(at(CRAFT), d7);
        int keyAt = m.l(at(KEY));
        if (fire()) {
            validate(score);
            return;
        }
        int key = m.u8(keyAt);
        if (key == 0) return;
        if (key == 0x44) {
            validate(score);
            return;
        }
        if (key == 0x41) {                                              // Retour arrière
            int c = m.l(at(CURSOR));
            m.b(c, 0x20);
            if (c != at(NAME)) {
                m.l(at(CURSOR), c - 1);
                m.b(c - 1, 0x20);
                redrawName();
                return;
            }
        }
        int ch = translate(key);
        if (ch == 0) return;
        int c = m.l(at(CURSOR));
        if (c != at(NAME_LAST)) m.l(at(CURSOR), c + 1);
        m.b(c, ch);
        redrawName();
    }

    /** {@code h0_820} : code clavier → lettre (0 si la touche n'en donne pas) */
    private int translate(int key) {
        int a5 = at(0x866), a6 = at(0x840);
        while (true) {
            if ((m.u8(a5++) & 0xff) == (key & 0xff)) return m.u8(a6);
            a6++;
            if ((byte) m.u8(a5) < 0) return 0;
        }
    }

    /** {@code h0_604} */
    private void redrawName() {
        clearPlanes(at(0x1d9f4), 0x314);
        text(at(0x812));
    }

    /** {@code h0_618} : nom validé, inséré dans la table */
    private void validate(int score) {
        int a5 = at(NAME), a6 = at(NAME_BUFFER);
        for (int i = 0; i < 9; i++) m.b(a6 + i, 0);
        if (m.l(a5) == 0x20202020 && m.l(a5 + 4) == 0x20202020) {
            m.b(a5, 'A');
            m.b(a5 + 1, 'N');
            m.b(a5 + 2, 'O');
            m.b(a5 + 3, 'N');
        }
        for (int i = 0; i < 8; i++) {
            int c = m.u8(a5 + i);
            if ((byte) (c - 1) < 0) c = 0x20;
            m.b(a6 + i, c);
        }
        int d0 = m.l(at(score));
        m.l(at(score), 0);
        insert(m.l(at(TABLE)), d0, m.l(at(CRAFT)));
        clearPlanes(at(0x1ca54), 0x2614);
        for (int i = 0; i < 8; i++) m.b(at(NAME) + i, 0);
        m.l(at(CURSOR), at(NAME));
        m.w(at(RESULT), 1);
    }

    /** {@code h0_b78} : insertion d'un score (et de son nom) dans la table, en décalant la suite */
    private void insert(int table, int score, int craft) {
        int a0 = table, a1 = table + 0x48;
        int n = 10;
        while (score - m.l(a0) < 0) {
            a0 += 8;
            if (--n == 0) return;
        }
        if (a1 != a0) {
            do {
                m.l(a1, m.l(a1 - 8));
                m.l(a1 + 4, m.l(a1 - 4));
                m.l(a1 + 0x50, m.l(a1 + 0x48));
                m.l(a1 + 0x54, m.l(a1 + 0x4c));
                a1 -= 8;
            } while (a1 != a0 && table - a1 < 0);
        }
        m.l(a0, score);
        m.l(a0 + 4, craft);
        for (int i = 0; i < 8; i++) m.b(a0 + 0x50 + i, m.u8(at(NAME_BUFFER) + i));
    }

    /** {@code h0_88c} / {@code h0_8be} : le texte du rang, une seule fois */
    private void rank(int score, int shownFlag, int rankText, int rankDest) {
        if (m.w(at(shownFlag)) != 0) return;
        m.w(at(shownFlag), 1);
        int d2 = m.l(at(score)), a0 = at(0x94a);
        for (int n = 16; n > 0; n--) {
            if (d2 - m.l(a0) < 0) break;
            a0 += 0x14;
        }
        a0 -= 0x24;
        for (int i = 0; i < 16; i++) m.b(at(rankDest) + i, m.u8(a0 + i));
        text(at(rankText));
    }

    /** trois plans effacés au blitter ({@code h0_6e2}, {@code h0_758}) */
    private void clearPlanes(int a0, int size) {
        m.customL(0x040, 0x01000000);
        m.custom(0x066, 0);
        for (int k = 0; k < 3; k++, a0 += 0x2800) {
            m.customL(0x054, a0);
            m.custom(0x058, size);
        }
    }

    // ------------------------------------------------------------------ table

    /** {@code h0_194} : les 10 lignes de la table en texte (score cadré à droite, nom) */
    private void tableText() {
        int a0 = m.l(at(TABLE)), a2 = a0 + 0x50, a1 = at(0x2b71);
        for (int k = 0; k < 10; k++) {
            digits(m.l(a0));
            for (int i = 0; i < 8; i++) m.b(a1 + 7 + i, m.u8(a2++));
            a0 += 8;
            int a5 = at(0x2e2), a6 = a1;
            for (int i = 0; i < 6; i++) m.b(a6 + i, 0x20);
            a6 += 6;
            for (int i = 0; i < 6; i++) {
                int c = m.u8(--a5);
                if (c != 0x20) m.b(--a6, c);
            }
            a1 += 0x13;
        }
    }

    /** {@code h0_41c} : chiffres du score en {@code h0_2dc}, sans zéros de tête, puis des espaces */
    private void digits(int d0) {
        int a0 = at(0x2dc), a1 = at(0x4da);
        if (Integer.compareUnsigned(d0, 0x3b9ac9ff) > 0) {
            for (int i = 0; i < 9; i++) m.b(a0 + i, 0x39);
            a0 += 9;
        } else {
            m.l(at(DIGITS_DONE), 0);
            int d2 = 0x30;
            while (m.l(a1) != 0) {
                int d1 = m.l(a1);
                d0 -= d1;
                d2 = (d2 & ~0xff) | ((d2 + 1) & 0xff);
                if (d0 != 0) {
                    if (d0 > 0) continue;
                    d0 += d1;
                    d2--;
                }
                a1 += 4;
                if (m.u8(at(DIGITS_DONE)) != 0 || (d2 & 0xff) != 0x30) {
                    m.b(a0++, d2);
                    m.b(at(DIGITS_DONE), 1);
                }
                d2 = 0x30;
            }
        }
        while (m.u8(a0) != 0) m.b(a0++, 0x20);
        for (int i = 0; i < 8; i++) m.b(a0++, 0x20);
    }

    /** {@code h0_22c} : le texte de la table et l'icône du vaisseau de chaque ligne */
    private void drawTable() {
        m.w(at(0x26be), 0xffd8);
        text(at(0x2b6a));
        int a1 = at(0x1d1f0), a0 = m.l(at(TABLE)) + 4;
        m.customL(0x044, 0xffffffff);
        m.customL(0x040, 0x09f00000);
        m.custom(0x064, 0);
        m.custom(0x066, 0x24);
        for (int k = 0; k < 10; k++) {
            int craft = m.l(a0);
            a0 += 8;
            int a2 = at(0x38c8) + (short) ((craft & 0xffff) * 0x2c);
            for (int p = 0; p < 3; p++) {
                m.customL(0x050, a2);
                m.customL(0x054, a1);
                m.custom(0x058, 0x2c2);
                a1 += 0x2800;
                a2 += 0x84;
            }
            a1 -= 0x7800;
            a1 += 0x1e0;
        }
    }

    /** {@code h0_172} : la table descend d'une ligne par trame jusqu'à sa place */
    private void scroll() {
        if (m.w(at(SHOWN)) == 0) return;
        int a0 = at(0x26b8);
        if (m.l(a0) == 0xd301ff00) return;
        m.l(a0, m.l(a0) + 0x1000000);
    }

    /**
     * {@code h0_217c} : texte au blitter ({@code a0} : x, y puis les lettres ; 0 = ligne suivante, négatif =
     * fin) avec la police {@code h0_22f8} : pour chaque lettre, un masque (OU de ses plans) puis chaque plan
     * posé à travers le masque, décalé au pixel près.
     */
    private void text(int a0) {
        int f = at(FONT);
        int d0 = m.uw(a0), d1 = m.uw(a0 + 2);
        a0 += 4;
        int d7 = d0;
        int mask = at(0x234c);
        while (true) {
            int a2 = m.l(f);
            int d3 = shiftBits(d0);
            a2 += d0 >>> 3;
            a2 += ((m.l(f + 0xc) + 4) & 0xffff) * (d1 & 0xffff);
            int d4 = 0;
            int ch = m.u8(a0++);
            if (ch != 0x20) {
                int a3 = m.l(f + 0x24);
                boolean found = false;
                while (true) {
                    if (m.u8(a3++) == ch) {
                        found = true;
                        break;
                    }
                    d4 += 2;
                    if (m.u8(a3) == 0) break;
                }
                if (!found) return;
                a3 = m.l(f + 0x20) + d4;
                m.customL(0x040, 0x01000000);
                m.customL(0x054, mask);
                m.custom(0x066, 2);
                m.custom(0x058, 0x401);
                int planes = m.l(f + 8), stride = m.l(f + 0x1c);
                m.customL(0x044, 0xffffffff);
                m.customL(0x040, 0x0dfc0000);
                m.custom(0x064, m.l(f + 0x18) + 2);
                m.custom(0x066, 2);
                m.custom(0x062, 2);
                int src = a3;
                for (int n = planes & 0xffff; ; ) {
                    m.customL(0x050, src);
                    m.customL(0x04c, mask);
                    m.customL(0x054, mask);
                    m.custom(0x058, 0x401);
                    src += stride;
                    n = (n - 1) & 0xffff;
                    if (n == 0) break;
                }
                m.customL(0x044, 0xffff0000);
                m.custom(0x042, d3);
                m.custom(0x040, d3 | 0xfe2);
                m.custom(0x062, 0);
                m.custom(0x064, m.w(f + 0x1a));
                m.custom(0x066, m.w(f + 0xe));
                m.custom(0x060, m.w(f + 0xe));
                int count = m.l(f + 8), planeStride = m.l(f + 4), glyphStride = m.l(f + 0x1c);
                int size = ((m.w(f + 0x16) << 6) + 2) & 0xffff;
                for (int n = count & 0xff; ; ) {
                    m.customL(0x04c, mask);
                    m.customL(0x050, a3);
                    m.customL(0x048, a2);
                    m.customL(0x054, a2);
                    m.custom(0x058, size);
                    a2 += planeStride;
                    a3 += glyphStride;
                    n = (n - 1) & 0xff;
                    if (n == 0) break;
                }
            }
            d0 += m.l(f + 0x10);
            int c = (byte) m.u8(a0);
            if (c < 0) return;
            if (c == 0) {
                a0++;
                d0 = d7;
                d1 += m.l(f + 0x14);
            }
        }
    }

    /** décalage au pixel ({@code d3} de {@code h0_219a}-{@code h0_21a6}) */
    private static int shiftBits(int d0) {
        int d3 = (d0 & 0xffff0000) | (d0 & 0xf);
        d3 = (d3 << 16) | (d3 >>> 16);
        d3 >>>= 4;
        return (d3 & 0xffff0000) | (d3 & 0xf000);
    }

    // ------------------------------------------------------------------ initialisation, titre

    /** {@code h0_c08} */
    private void init() {
        m.customL(0x080, at(0x244c));
        frame();
        m.w(at(0x26be), 0);
        for (int i = 0; i < 0x20; i++) m.b(at(SPARK1) + i, 0);
        for (int i = 0; i < 0x20; i++) m.b(at(SPARK2) + i, 0);
        m.l(at(BARS_TOP), 0xfe01ff00);
        for (int k = 0, a = at(0x2900); k < 3; k++, a += 8) pointer(a, at(0x24254));
        m.l(at(SLOTS), at(0x11c2));
        m.w(at(0x11e2), 0xfffd);
        m.w(at(0x1202), 0xfffc);
        m.l(at(0x2c44), 0);
        m.l(at(0x2c84), 0);
        m.l(at(0x2cc4), 0);
        m.l(at(LIGHTNING), at(0x2a30));
        m.l(at(SEED), at(0x24254));                                     // h0_1962 : d0, d0 + d1 (d1 = 0)
        m.l(at(SEED) + 4, at(0x24254));
        rng();                                                          // h0_1962 continue dans h0_196c
        planes3(at(0x15254));
        glyphs(at(0x1556), at(0x1456));
        reset(at(BOLTS[0]), 0);
        reset(at(BOLTS[1]), 1);
        for (int k = 0, p = at(0x1ca54); k < 3; k++, p += 0x2800) pointer(at(0x261c) + 8 * k, p);
        for (int k = 0, p = at(0x1e55c); k < 3; k++, p += 0x2800) pointer(at(0x28e0) + 8 * k, p);
        for (int i = 0; i < 8; i++) spriteSet(at(SPRITES) + SPRITE_SIZE * i);
        for (int i = 0; i < 8; i++) spritePos(at(SPRITES) + SPRITE_SIZE * i);
        m.l(at(0x257c), 0x00968020);
        for (int i = 0; i < 8; i++) m.w(at(0x28c0) + 2 + 4 * i, 0);
        for (int i = 0; i < 8; i++) m.w(at(0x2580) + 2 + 4 * i, 0);
        frame();
        m.customL(0x080, at(0x24d8));
        frame();
        m.w(at(0x289a), 0x555);
    }

    private void pointer(int a, int p) {
        m.w(a + 6, p);
        m.w(a + 2, p >>> 16);
    }

    /** {@code h0_15d6} : les trois plans affichés */
    private void planes3(int p) {
        for (int k = 0; k < 3; k++, p += 0x2800) pointer(at(0x2600) + 8 * k, p);
    }

    /** {@code h0_1434} : adresses des images des éclairs (x, y ; x négatif = fin) */
    private void glyphs(int a0, int a1) {
        while (true) {
            int x = m.uw(a0), y = m.uw(a0 + 2);
            a0 += 4;
            if ((short) x < 0) return;
            m.l(a1, at(0x3a54) + (short) y * 0x28 + (x >>> 3));
            a1 += 4;
        }
    }

    /** {@code h0_16cc} */
    private void reset(int bolt, int type) {
        m.w(bolt + 0x10, 0);
        m.w(bolt + 8, type);
        m.l(bolt, 0);
    }

    /** {@code h0_de2} : fondu d'entrée du titre, ses barres descendent de 30 lignes */
    private void titleIn() {
        fade.delay(2);
        fade.inInit(at(0x28c0), at(0x2a54), 8);
        m.w(at(BARS_FLAG), 0);
        do {
            frame();
            if (fade.inStep()) copperFix();
            int top = m.l(at(BARS_TOP)) - 0x1000000;
            if (top - 0xe001ff00 < 0) top = 0xe001ff00;
            m.l(at(BARS_TOP), top);
            m.w(at(BARS_FLAG), 1);
            bars();
        } while (m.w(at(BARS_FLAG)) == 0 || !fade.done());
    }

    /** {@code h0_e52} : fondu au noir de la table puis du titre, ses barres remontent */
    private void titleOut() {
        m.l(at(0x257c), 0x00960020);
        for (int i = 0; i < 8; i++) m.w(at(0x2580) + 2 + 4 * i, 0);
        for (int i = 0; i < 0x75; i++) m.l(at(0x26c0) + 4 * i, 0x00980000);
        fade.delay(2);
        fade.outInit(at(0x25e0), 8);
        fade.delay(1);
        do {
            frame();
            outStep();
        } while (!fade.done());
        fade.delay(2);
        fade.outInit(at(0x28c0), 8);
        m.w(at(BARS_FLAG), 0);
        do {
            frame();
            outStep();
            int top = m.l(at(BARS_TOP)) + 0x1000000;
            if (top - 0xfe01ff00 >= 0) top = 0xfe01ff00;
            m.l(at(BARS_TOP), top);
            m.w(at(BARS_FLAG), 1);
            bars();
        } while (m.w(at(BARS_FLAG)) == 0 || !fade.done());
    }

    /** {@code h0_daa} : liste Copper des barres (une attente toutes les 3 lignes, une couleur) */
    private void bars() {
        int a0 = at(0x2a18), a1 = at(0x2918), d0 = m.l(at(BARS_TOP));
        while (true) {
            m.l(a1, d0);
            a1 += 4;
            d0 += 0x3000000;
            m.w(a1, 0x19e);
            a1 += 2;
            int c = m.w(a0);
            a0 += 2;
            if (c < 0) {
                m.l(a1 - 2, 0xfffffffe);
                return;
            }
            m.w(a1, c);
            a1 += 2;
        }
    }

    // ------------------------------------------------------------------ animation de la table

    /** {@code h0_1212} */
    private void update() {
        m.w(at(0x2582), 0);
        for (int b : BOLTS) m.w(at(b + 0x10), m.w(at(b + 0x10)) + 1);
        m.w(at(0x25e2), 0);
        for (int b : BOLTS) flash(at(b));
        spark(at(SPARK1));
        spark(at(SPARK2));
        trails();
        int shown = at(0xda54), drawn = at(0x15254);
        int flip = ~m.w(at(BUFFER_FLIP)) & 0xffff;
        m.w(at(BUFFER_FLIP), flip);
        if (flip != 0) {
            int t = shown;
            shown = drawn;
            drawn = t;
        }
        planes3(drawn);
        m.l(at(BUFFER), shown);
        for (int b : BOLTS) clearBolt(at(b));
        int[] types = {0, 1, 0};
        for (int i = 0; i < 3; i++) {
            if (bolt(at(BOLTS[i]), m.l(at(BUFFER)))) reset(at(BOLTS[i]), types[i]);
        }
    }

    /** {@code h0_166e} : à la 6ᵉ trame d'un éclair, le ciel s'illumine */
    private void flash(int bolt) {
        if (m.w(bolt + 0x10) != 6) return;
        int type = m.uw(bolt + 8);
        m.w(at(0x1ef8), 0);
        fade.flashInit(at(0x2a44), at(0x2a54), at(0x28c0), 8);
        m.w(at(0x25e2), 0x111);
        int a0;
        while (true) {
            a0 = m.l(at(LIGHTNING));
            if (m.w(a0) >= 0) break;
            m.l(at(LIGHTNING), at(0x2a30));
        }
        int a1 = at(0x2580);
        if (type == 0) a1 += 0x10;
        m.w(a1 + 2, m.w(a0));
        m.w(a1 + 6, m.w(a0 + 2));
        m.w(a1 + 0xa, m.w(a0 + 4));
        m.l(at(LIGHTNING), m.l(at(LIGHTNING)) + 6);
    }

    /** {@code h0_12e0} : efface l'éclair de l'image précédente */
    private void clearBolt(int bolt) {
        if (m.l(bolt + 0xc) == 0) return;
        int d0 = m.l(at(BUFFER)) + m.l(bolt + 0xc);
        m.customL(0x040, 0x01000000);
        m.custom(0x066, 0x1c);
        for (int k = 0; k < 3; k++, d0 += 0x2800) {
            m.customL(0x054, d0);
            m.custom(0x058, 0x1d86);
        }
    }

    /** {@code h0_135a} : image suivante d'un éclair ; vrai à la fin de son animation */
    private boolean bolt(int bolt, int buffer) {
        int a2 = m.l(bolt);
        if (a2 == 0 || m.l(a2) == 0) return true;
        m.l(bolt, a2 + 4);
        m.l(bolt + 0xc, m.l(bolt + 4));
        m.customL(0x044, 0xffffffff);
        m.customL(0x040, 0x0dfc0000);
        m.custom(0x062, 0x1c);
        m.custom(0x064, 0x1c);
        m.custom(0x066, 0x1c);
        if (m.w(bolt + 8) == 0) {
            orBlit(bolt, m.l(a2), buffer);
            orBlit(bolt, m.l(a2 - 0xc), buffer + 0x2800);
        } else {
            orBlit(bolt, m.l(a2), buffer);
            orBlit(bolt, m.l(a2), buffer + 0x5000);
            orBlit(bolt, m.l(a2 - 0xc), buffer + 0x2800);
            orBlit(bolt, m.l(a2 - 0xc), buffer + 0x5000);
        }
        return false;
    }

    /** {@code h0_1402} */
    private void orBlit(int bolt, int src, int dst) {
        dst += m.l(bolt + 4);
        m.customL(0x050, src);
        m.customL(0x04c, dst);
        m.customL(0x054, dst);
        m.custom(0x058, 0x1d86);
    }

    /** {@code h0_10a4} : une étincelle qui jaillit, retombe et, en touchant le sol, lance un éclair */
    private void spark(int a0) {
        if (m.w(a0 + 4) == 0) {
            if (m.l(a0) != 0) {
                m.l(at(SLOTS), m.l(at(SLOTS)) + 4);
                int bolt = m.l(m.l(at(SLOTS)));
                if (bolt == -1) {
                    m.l(at(SLOTS), at(0x11c2));
                    bolt = m.l(at(0x11c2));
                }
                if (m.l(bolt) != 0) return;
                m.l(bolt, at(0x1462));
                int d0 = (short) (m.w(a0) - 0x20);
                if (d0 < 0) d0 = 0;
                if ((short) (d0 - 0xd0) >= 0) d0 = 0xd0;
                int d7 = ((d0 & 0xfff0) & 0xffff) >>> 3;
                d0 = (short) (m.w(a0 + 2) - 0x5b);
                if (d0 < 0) d0 = 0;
                if ((short) (d0 - 0x79) >= 0) d0 = 0x79;
                d7 += ((short) (d0 + 1)) * 0x28;
                m.l(bolt + 4, d7);
            }
            m.w(a0 + 0xe, 3);
            int r = random(2) + 8;
            m.w(a0 + 4, -r);
            int x = (random(0x50) + 0x78) & 0xffff;
            m.w(a0, x);
            int dx = m.w(a0 + 0x10);
            if ((short) (x - 0x96) < 0) dx = -dx;
            m.w(a0 + 8, dx);
            m.w(a0 + 2, 0xe6);
        }
        m.w(a0, m.w(a0) + m.w(a0 + 8));
        m.w(a0 + 0xe, m.w(a0 + 0xe) - 1);
        if (m.w(a0 + 0xe) == 0) {
            m.w(a0 + 0xe, 3);
            if (m.w(a0 + 4) != 0) m.w(a0 + 4, m.w(a0 + 4) + 1);
        }
        m.w(a0 + 2, m.w(a0 + 2) + m.w(a0 + 4));
    }

    /** {@code h0_19a8} : nombre au hasard dans [0, n] */
    private int random(int n) {
        int d0 = (n + 1) & 0xffff;
        if (d0 == 0) return n + 1;
        int hi = rng();
        return (int) (((hi >>> 16) & 0xffff) % d0);
    }

    /** {@code h0_196c} : générateur 64 bits du programme */
    private int rng() {
        int lo = m.l(at(SEED)), hi = m.l(at(SEED) + 4);
        lo = (lo & 0xffffff00) | (lo & 0x0e) | 0x20;
        long x = ((long) hi << 32) | (lo & 0xffffffffL);
        x = x + (x << 1) + (x << 17);
        m.l(at(SEED), (int) x);
        m.l(at(SEED) + 4, (int) (x >>> 32));
        return (int) (x >>> 32);
    }

    /** {@code h0_fde} : les deux étincelles et leurs traînées (8 sprites) */
    private void trails() {
        m.l(at(0x184a), m.l(at(0x182e)));
        m.l(at(0x182e), m.l(at(0x1812)));
        m.l(at(0x1812), m.l(at(0x17f6)));
        m.w(at(0x17f6), m.w(at(SPARK1)));
        m.w(at(0x17f8), m.w(at(SPARK1) + 2));
        m.l(at(0x18ba), m.l(at(0x189e)));
        m.l(at(0x189e), m.l(at(0x1882)));
        m.l(at(0x1882), m.l(at(0x1866)));
        m.w(at(0x1866), m.w(at(SPARK2)));
        m.w(at(0x1868), m.w(at(SPARK2) + 2));
        for (int i = 0; i < 8; i++) spritePos(at(SPRITES) + SPRITE_SIZE * i);
    }

    /** {@code h0_16da} : l'image d'un sprite dans la liste Copper */
    private void spriteSet(int a0) {
        int d0;
        if (m.l(a0 + 0x10) != 0) {
            int a1 = m.l(a0 + 0x10);
            m.l(a0 + 0x14, a1);
            m.w(a0 + 0x18, m.w(a1 + 6));
            d0 = m.l(a1);
        } else d0 = m.l(a0 + 0xc);
        int a1 = m.l(a0 + 8);
        m.w(a1 + 0xe, m.w(a1 + 0xe) | m.w(a0 + 6));
        m.w(a1 + 6, d0);
        m.w(a1 + 2, d0 >>> 16);
    }

    /** {@code h0_1710} : position (et animation) d'un sprite */
    private void spritePos(int a0) {
        int a1 = m.l(a0 + 8);
        if (m.l(a0 + 0x10) != 0) {
            m.w(a0 + 0x18, m.w(a0 + 0x18) - 1);
            if (m.w(a0 + 0x18) < 0) {
                m.l(a0 + 0x14, m.l(a0 + 0x14) + 8);
                while (true) {
                    int a2 = m.l(a0 + 0x14), d0 = m.l(a2);
                    if (d0 < 0) {
                        m.l(a0 + 0x14, m.l(a0 + 0x10));
                        continue;
                    }
                    m.w(a0 + 0x18, m.w(a2 + 6));
                    m.w(a1 + 6, d0);
                    m.w(a1 + 2, d0 >>> 16);
                    break;
                }
            }
        }
        m.w(a1 + 0xe, m.w(a1 + 0xe) & 0x80);
        int d0 = (m.w(a0) + 0x80) & 0xffff;
        if ((d0 & 1) != 0) m.w(a1 + 0xe, m.w(a1 + 0xe) | 1);
        m.b(a1 + 0xb, d0 >>> 1);
        d0 = (m.w(a0 + 2) + 0x2c) & 0xffff;
        int d1 = (d0 + m.w(a0 + 4)) & 0xffff;
        if ((short) (d1 - 0x100) >= 0) {
            d1 = (d1 - 0xff) & 0xffff;
            m.b(a1 + 0xf, m.u8(a1 + 0xf) | 2);
        }
        m.b(a1 + 0xe, d1);
        if ((short) (d0 - 0x100) >= 0) {
            d0 = (d0 - 0xff) & 0xffff;
            m.b(a1 + 0xf, m.u8(a1 + 0xf) | 4);
        }
        m.b(a1 + 0xa, d0);
        if (m.w(a0 + 6) != 0) {
            m.w(a1 + 0x1a, m.w(a1 + 0xa));
            m.w(a1 + 0x1e, m.w(a1 + 0xe));
            int p = (m.uw(a1 + 2) << 16) | m.uw(a1 + 6);
            p += m.w(a0 + 4) * 4 + 4;
            m.w(a1 + 0x16, p);
            m.w(a1 + 0x12, p >>> 16);
        }
    }
}
