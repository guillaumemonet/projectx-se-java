"""Corrections à la main de Level4.java engendré par port.py depuis Level3.java (différences du niveau 4).

Usage : port_fixes_l4.py Level4.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
    # h0_b26e… : au niveau 4, le premier tir latéral teste d'abord le x de l'autre tir (non signé), puis le sien (signé)
    ("""        if (m.w(h0 + 0xbbde) != 0) {
            m.w(h0 + 0xbbde, 0);
        } else {
            if (second) { shotSprite(a1); return; }
            if (Integer.compareUnsigned(d7 & 0xffff, m.uw(a1)) > 0) { shotSprite(a1); return; }
            m.w(a1, 0x3e80);""", """        int other = second ? h0 + 0xb26e : h0 + 0xb2ae;
        if (!second && Integer.compareUnsigned(d7 & 0xffff, m.uw(other)) > 0) { shotSprite(a1); return; }
        if (m.w(h0 + 0xbbde) != 0) {
            m.w(h0 + 0xbbde, 0);
        } else {
            if (second) { shotSprite(a1); return; }
            if ((short) ((short) d7 - m.w(a1)) >= 0) { shotSprite(a1); return; }
            m.w(a1, 0x3e80);"""),
    # h0_a1c2 : reprise du niveau 4 : eau (h0_b08 = $9f, vague h0_b78), gerbe créée (h0_77be), ligne d'eau placée
    ("""        m.l(h0 + 0x2c0, 0); m.l(h0 + 0x2c4, 0); m.l(h0 + 0x2c8, 0); m.l(h0 + 0x2b8, 0);
        m.w(h0 + 0x2b6, 0);""", """        m.l(h0 + 0x2c0, 0); m.l(h0 + 0x2c4, 0); m.l(h0 + 0x2c8, 0);
        m.w(h0 + 0x2be, 0);
        m.l(h0 + 0xb08, 0x9f);
        m.l(h0 + 0x2b8, 0);
        m.w(h0 + 0x4b20, 0);
        m.w(h0 + 0x2b6, 0);
        m.w(h0 + 0x6fda, 0);"""),
    ("""        m.w(h0 + 0x2f0, 1);
        m.w(h0 + 0x34d4, 0);
        m.b(h0 + 0x34d6, 0);
        musicStart();""", """        m.w(h0 + 0x2f0, 1);
        m.l(h0 + 0xb74, h0 + 0xb78);
        m.w(h0 + 0x34d4, 0);
        m.b(h0 + 0x34d6, 0);
        musicStart();"""),
    ("""        objectsReset();
        panelGraphics();
        for (int i = 0; i < 0xc8; i++) lineWait.run();""", """        objectsReset();
        m.w(h0 + MAX_OBJECTS, 0x10);
        create(0x61a8, 0x200, h0 + 0x77be, 0);                           // gerbe de l'eau (h0_8d86)
        m.w(h0 + MAX_OBJECTS, 0);
        m.w(h0 + 0x5518, 0);
        panelGraphics();
        for (int i = 0; i < 0xc8; i++) lineWait.run();"""),
    ("""        scrollInit(start);
        m.w(h0 + FADE_RATE, 1);""", """        scrollInit(start);
        m.l(h0 + 0x2ac, 0x33c);
        waterLine();
        m.w(h0 + FADE_RATE, 1);"""),
    # h0_2942 : pas de bascule de la voie 0 au niveau 4
    ("        if (voice == 0 && m.w(h0 + unmapped(0, 0xaa8)) != 0) voice = 1;\n", ""),
    # h0_49b4 : sous l'eau, vitesse 1 (pas de 3 trames), filtre audio allumé ; vitesse maximale −1
    ("""        short d1 = m.w(p + 0x24);
        boolean d2 = false, d3 = false;""", """        short d1 = m.w(p + 0x24);
        if ((short) ((short) (m.w(p + 4) + 0xa) - m.w(h0 + 0xb72)) >= 0) {
            if (m.l(m.l(h0 + 0x268) + 8) == 2) {
                m.cia(0xbfe001, m.cia(0xbfe001) & ~2);                   // filtre audio allumé
                m.w(h0 + 0x4b20, 1);
            }
            d1 = 1;
            m.w(p + 0x2c, 3);
        } else {
            m.cia(0xbfe001, m.cia(0xbfe001) | 2);
            m.w(h0 + 0x4b20, 0);
        }
        boolean d2 = false, d3 = false;"""),
    ("""        clampSpeed(vx, m.w(p + 0x20));
        clampSpeed(vy, m.w(p + 0x20));""", """        short max = m.w(p + 0x20);
        if (m.w(h0 + 0x4b20) != 0 && (short) (max - 2) >= 0) max--;
        clampSpeed(vx, max);
        clampSpeed(vy, m.w(p + 0x20));"""),
    # h0_a8de : $118 octets recopiés au niveau 4
    ("        for (int i = 0; i < 0x120; i += 4) m.l(h2 + 0x2360a + i, m.l(src + i));", "        for (int i = 0; i < 0x118; i += 4) m.l(h2 + 0x2360a + i, m.l(src + i));"),
    # h0_a90a : 1re colonne dans le hunk 2 (bf0, de8, fe0, 11d8 au niveau 4)
    ("""        int[][] c = {{0xe8c, 4, 0x17d7c}, {0xe8c, 0x100, 0x17dfc}, {0x1084, 4, 0x17d7c}, {0x1084, 0x100, 0x17dfc},
                {0xe8c, 0xa0, 0x17e7c}, {0xe8c, 0x19c, 0x17efc}, {0x1084, 0xa0, 0x17e7c}, {0x1084, 0x19c, 0x17efc},
                {0x127c, 4, 0x17dbc}, {0x127c, 0x100, 0x17e3c}, {0x1474, 4, 0x17dbc}, {0x1474, 0x100, 0x17e3c},
                {0x127c, 0xa0, 0x17ebc}, {0x127c, 0x19c, 0x17f3c}, {0x1474, 0xa0, 0x17ebc}, {0x1474, 0x19c, 0x17f3c}};""",
     """        int[][] c = {{0xbf0, 4, 0x17d7c}, {0xbf0, 0x100, 0x17dfc}, {0xde8, 4, 0x17d7c}, {0xde8, 0x100, 0x17dfc},
                {0xbf0, 0xa0, 0x17e7c}, {0xbf0, 0x19c, 0x17efc}, {0xde8, 0xa0, 0x17e7c}, {0xde8, 0x19c, 0x17efc},
                {0xfe0, 4, 0x17dbc}, {0xfe0, 0x100, 0x17e3c}, {0x11d8, 4, 0x17dbc}, {0x11d8, 0x100, 0x17e3c},
                {0xfe0, 0xa0, 0x17ebc}, {0xfe0, 0x19c, 0x17f3c}, {0x11d8, 0xa0, 0x17ebc}, {0x11d8, 0x19c, 0x17f3c}};"""),
    # objets de $68 octets aux niveaux 4 et 5
    ("        while (m.l(obj + 0x26) != 0) obj += 0x80;", "        while (m.l(obj + 0x26) != 0) obj += 0x68;"),
    ("        for (int i = 0; i < 0x800; i++) m.b(h0 + OBJECTS + i, 0);", "        for (int i = 0; i < 0x680; i++) m.b(h0 + OBJECTS + i, 0);"),
    ("OBJECTS = 0x50f4 /* NIVEAU 3, sans équivalent */;", "OBJECTS = 0x555a;"),
    # tremblement : seconde hauteur $8e1f79 au niveau 4
    ("        m.l(h2 + 0x235c2, 0x8e2079);", "        m.l(h2 + 0x235c2, 0x8e1f79);"),
    # boucle principale du niveau 4 (h0_930…h0_988) : ligne d'eau et gerbe en fin
    ("""        for (int r : new int[]{0xa85a, 0x16dc, 0x1634, 0xb476, 0x1750, 0x52b2, 0x4caa, 0x4f62, 0x1306,
                0xc904, 0x1c44, 0x446c, 0x52fc, 0xfd6, 0xfd6, 0xe6a, 0xd56, 0xd1a}) {""", """        for (int r : new int[]{0xa85a, 0x16dc, 0x1634, 0xb476, 0x1750, 0x52b2, 0x4caa, 0x4f62, 0x1306,
                0xc904, 0x1c44, 0x446c, 0x52fc, 0xfd6, 0xe6a, 0xd56, 0xd1a, 0xb0c, 0xc76}) {"""),
    ("""                case -0x9ee -> screenShake();
""", """                case 0xd1a -> screenShake();
                case 0xb0c -> waterLine();
                case 0xc76 -> splashCheck();
"""),
    # VBL : montée de l'eau avant les routines du vaisseau
    ("""        if (m.w(h0 + 0x288) == 1) keyboard();
        if (m.w(h0 + 0x284) != 0) {
            steer();""", """        if (m.w(h0 + 0x288) == 1) keyboard();
        if (m.w(h0 + 0x284) != 0) {
            waterRise();
            steer();"""),
]

METHODS = {
    'void enemyReset()': '''
    /** {@code h0_a7ec} : variables des ennemis du niveau 4 remises à zéro. */
    void enemyReset() {
        for (int a : new int[]{0x8e24, 0x6a5a, 0x6ac6, 0x6b24, 0x6daa, 0x6e94, 0x6b66, 0x6b68, 0x6ede, 0x6ee0})
            m.w(h0 + a, 0);
    }''',
    # h0_480a : couleurs de l'arme aussi dans la liste Copper sous l'eau (h2_2397e) et h2_23818/1c (+$10)
    'void weaponColours(int p)': '''
    /** {@code h0_480a} : couleurs de l'arme (+$5c) dans les trois listes Copper ; sous l'eau, +$10. */
    void weaponColours(int p) {
        int a0 = switch (m.w(p + 0x5c)) {
            case 1 -> h2 + 0x23a3e;
            case 2 -> h2 + 0x23a32;
            case 3 -> h2 + 0x23a36;
            case 4 -> h2 + 0x23a3a;
            default -> p;
        };
        for (int c : new int[]{0x23556, 0x23722, 0x2397e}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
        m.w(h2 + 0x23818, m.w(a0) + 0x10);
        m.w(h2 + 0x2381c, m.w(a0 + 2) + 0x10);
    }''',
    # h0_c0f2 : au niveau 4 le missile vise (x + $30, y) et son image suit la direction (h0_1030, cible x + $50)
    'private void steerMissile(int a1, int target)': '''
    /**
     * {@code h0_c0f2} : tous les 3 pas, vx ±2 vers x + $30 de la cible, vy ±2 vers son y (bornées à ±8) ;
     * image d'après la direction vers (x + $50, y) de la cible ({@code h0_1030}, table {@code h0_c1cc}).
     */
    private void steerMissile(int a1, int target) {
        m.w(a1 + 0x20, m.w(a1 + 0x20) + 1);
        if ((short) (m.w(a1 + 0x20) - 3) >= 0) {
            m.w(a1 + 0x20, 0);
            m.w(a1 + 0xc, m.w(a1 + 0xc) + ((short) (m.w(a1) - (short) (m.w(target + 0x1a) + 0x30)) < 0 ? 2 : -2));
            m.w(a1 + 0x10, m.w(a1 + 0x10) + ((short) (m.w(a1 + 4) - m.w(target + 0x1c)) < 0 ? 2 : -2));
        }
        short d0 = m.w(a1 + 0xc), d1 = m.w(a1 + 0x10);
        if ((short) (d0 - 8) >= 0) d0 = 8;
        if ((short) (d0 + 8) < 0) d0 = -8;
        m.w(a1 + 0xc, d0);
        if ((short) (d1 - 8) >= 0) d1 = 8;
        if ((short) (d1 + 8) < 0) d1 = -8;
        m.w(a1 + 0x10, d1);
        m.w(a1, m.w(a1) + d0);
        m.w(a1 + 4, m.w(a1 + 4) + d1);
        shotSprite(a1);
        int dir = direction(m.uw(a1), m.uw(a1 + 4), (m.w(target + 0x1a) + 0x50) & 0xffff, m.uw(target + 0x1c));
        dir = (short) dir;
        m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xc1cc + (short) (dir * 4)));
    }''',
    # h0_166ba : couleurs recopiées, plus deux palettes assombries pour le dessous de l'eau
    'void copperColours()': '''
    /**
     * {@code h0_166ba} : couleurs recopiées dans les autres listes Copper, plus deux palettes sous l'eau :
     * {@code h2_23804} (rouge −2, bleu −1) et {@code h2_23780} (chaque composante −1), depuis {@code h2_23544}.
     */
    void copperColours() {
        for (int i = 0; i < 0x7c; i++) m.b(h2 + 0x2396a + i, m.u8(h2 + 0x23802 + i));
        for (int i = 0; i < 0x80; i += 4) m.l(h2 + 0x232e2 + i, m.l(h2 + 0x2353e + i));
        for (int i = 0; i < 0x1f; i++) {
            int c = m.uw(h2 + 0x23544 + 4 * i);
            int r = c & 0xf00;
            c &= 0xf0ff;
            r = r >= 0x200 ? r - 0x200 : 0;
            c |= r;
            int b = c & 0xf;
            c &= 0xfff0;
            if (b != 0) b--;
            m.w(h2 + 0x23804 + 4 * i, c | b);
        }
        for (int i = 0; i < 0x1f; i++) {
            int c = m.uw(h2 + 0x23544 + 4 * i);
            int r = c & 0xf00;
            c &= 0xf0ff;
            if (r != 0) r -= 0x100;
            c |= r;
            int g = c & 0xf0;
            c &= 0xff0f;
            if (g != 0) g -= 0x10;
            c |= g;
            int b = c & 0xf;
            c &= 0xfff0;
            if (b != 0) b--;
            m.w(h2 + 0x23780 + 4 * i, c | b);
        }
        copperCopy();
    }''',
    # h0_6926 : table des codes d'apparition du niveau 4
    'void spawn(int code)': '''
    /** {@code h0_6926} : répartiteur des codes d'apparition de la carte du niveau 4 (64 entrées). */
    void spawn(int code) {
        short x = spawnX(), y = spawnY();
        switch (code) {
            case 0, 35, 36, 37, 38, 55, 56, 58 -> { }                          // rts
            case 1 -> { m.w(h0 + MAX_OBJECTS, 0xc); create(x, y, h0 + 0x72aa, 0); }
            case 2 -> m.w(h0 + 0x6a5a, x);
            case 3 -> { m.w(h0 + MAX_OBJECTS, 0xa); create(x, y, h0 + 0x732c, 0); create((short) (spawnX() + 0x2c), spawnY(), h0 + 0x732c, 0); }
            case 4 -> { m.w(h0 + 0x6ab8, x); m.w(h0 + 0x6ab8, m.w(h0 + 0x6ab8) + 0x20); }
            case 5 -> { m.w(h0 + MAX_OBJECTS, 0xb); create(x, y, h0 + 0x73ae, 0); create((short) (spawnX() + 0x2e), spawnY(), h0 + 0x73ae, 0); }
            case 6 -> { m.w(h0 + 0x6b24, x); m.w(h0 + 0x6b24, m.w(h0 + 0x6b24) + 0x50); }
            case 7 -> m.w(h0 + 0x6ac6, x);
            case 8 -> { m.w(h0 + MAX_OBJECTS, 9); create(x, y, h0 + 0x74b2, 0); }
            case 9 -> { m.w(h0 + 0x6b66, x); m.w(h0 + 0x6b68, x + 0x160); }
            case 10 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7534, 0); }
            case 11 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x75b6, 0); }
            case 12 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7638, 0); }
            case 13 -> { m.w(h0 + MAX_OBJECTS, 9); create(x, y, h0 + 0x773c, 0); }
            case 14 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7840, 0); }
            case 15 -> { m.w(h0 + 0x8e24, 0); m.w(h0 + 0x8e26, 0); }
            case 16 -> m.w(h0 + MAX_OBJECTS, 8);
            case 17 -> m.w(h0 + 0x8e26, 1);
            case 18 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, (short) (y - 0x14), h0 + 0x78c2, 0); }
            case 19 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, (short) (y - 0x18), h0 + 0x78c2, 0); }
            case 20 -> machineArrives4();
            case 21 -> {
                short d0 = (short) (x - 0x30);
                m.w(h0 + 0x6daa, d0);
                m.w(h0 + 0x914a, d0 + 0x5c);
                m.w(h0 + 0x914c, 0x100);
            }
            case 22 -> { m.w(h0 + MAX_OBJECTS, 0xe); create(x, y, h0 + 0x7dd6, 0); }
            case 23 -> { m.w(h0 + MAX_OBJECTS, 0xe); create(x, y, h0 + 0x7e58, 0); }
            case 24 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, (short) (y + 8), h0 + 0x8060, 0); }
            case 25 -> { m.w(h0 + MAX_OBJECTS, 0xd); create((short) (x + 2), (short) (y + 0xc), h0 + 0x8060, 0); }
            case 26 -> { m.w(h0 + MAX_OBJECTS, 0xd); create((short) (x + 2), (short) (y + 0x10), h0 + 0x8060, 0); }
            case 27 -> m.w(h0 + 0x6e94, x + 0xe0);
            case 28 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(m.w(h0 + 0x6ede), m.w(h0 + 0x6ee0), h0 + 0x80e2, 0); }
            case 29 -> { m.w(h0 + 0x6ede, x + 0x40); m.w(h0 + 0x6ee0, y + 0x10); }
            case 30 -> { m.w(h0 + MAX_OBJECTS, 0xb); create(x, y, h0 + 0x7430, 0); create((short) (spawnX() + 0x2e), spawnY(), h0 + 0x7430, 0); }
            case 31 -> { m.w(h0 + MAX_OBJECTS, 9); short d0 = (short) (x + 0x10); m.w(h0 + 0x6b66, d0); m.w(h0 + 0x6b68, d0 + 0x60); }
            case 32 -> bossArrives4();
            case 33 -> { m.w(h0 + 0x6a5a, x); m.w(h0 + 0x6a5a, m.w(h0 + 0x6a5a) + 0x120); }
            case 34 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x773c, 0); }
            case 39 -> { m.w(h0 + 0x5c1a, -1); nextWave(); }
            case 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> { m.w(h0 + 0x5c1a, code - 37); nextWave(); }
            case 54 -> { if ((m.cia(0xbfe001) & 2) != 0) return; sound(0x2c, 2); }   // voix seulement sous l'eau (filtre allumé)
            case 57 -> weaponVoice();
            case 59 -> { m.w(h0 + 0x2f0, 0); m.w(h0 + 0x2be, 1); }                    // l'eau monte
            case 60 -> { m.w(h0 + 0x772, m.w(h0 + 0x29e) - 0x190); m.l(h0 + 0x5d3e, 0); m.w(h0 + 0x690e, m.w(h0 + 0x690e) + 1); }
            case 61 -> m.w(h0 + 0x2e0, ~m.w(h0 + 0x2e0));
            case 62 -> { if (m.w(h0 + 0x9144) != 0) m.w(h0 + 0x294, 0); }
            case 63 -> m.w(h0 + 0x294, 0);
            default -> throw new Untranslated("code d'apparition " + code + " (niveau 4)");
        }
    }

    /** {@code h0_6ca2} : la machine du niveau 4 ({@code h0_7944}) et cinq maillons ({@code h0_9156}…). */
    void machineArrives4() {
        m.w(h0 + MAX_OBJECTS, 0xd);
        createA5(m.w(h0 + 0x6daa), 0x30, h0 + 0x7944);
        m.w(h0 + 0x9144, 1);
        int slot = 0x9156;
        for (int def : new int[]{0x79c6, 0x7a48, 0x7aca, 0x7b4c, 0x7bce}) {
            createA5(m.w(h0 + 0x914a), m.w(h0 + 0x914c), h0 + def);
            m.l(h0 + slot, entryA5);
            slot += 4;
        }
    }

    /** {@code h0_6f88} : arrivée du boss du niveau 4 : musique, liste Copper, boss ({@code h0_8164}). */
    void bossArrives4() {
        m.w(h0 + 0x34d4, 0x1d);
        m.b(h0 + 0x34d6, 0);
        m.w(h0 + 0x112a, 0);
        toggleCopperPart();
        m.w(h0 + 0x6fda, 1);
        m.l(h0 + 0x2ec, h0 + 0xa7b2);
        m.w(h0 + MAX_OBJECTS, 5);
        create(spawnX(), 0x30, h0 + 0x8164, 0);
    }''',
}

# expressions régulières, appliquées avant les corrections
REGEX = [
    (r'unmapped\(0, OBJECTS\)', 'OBJECTS'),
]

fixes_lib.apply(sys.argv[1], FIXES, METHODS, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau4'), 'niveau 4', REGEX)
