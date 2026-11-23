"""Corrections à la main de Level3.java engendré par port.py depuis Level2.java (différences du niveau 3).

Usage : port_fixes_l3.py Level3.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
    # h0_aeea : décompactage des graphismes de fin : 6 trames au niveau 3
    ("        frameWait.accept(8);                                             // durée sur le 68000 : 8 trames",
     "        frameWait.accept(6);                                             // durée sur le 68000 : 6 trames"),
    # durées sur le 68000 au niveau 3 : démarrage plus long, décompactage plus court
    ("frameWait.accept(3);                                              // démarrage : 2,8 trames sur le 68000",
     "frameWait.accept(6);                                              // démarrage : 5,8 trames sur le 68000"),
    ("static final int UNPACK_FRAMES = 11, SCROLL_INIT_FRAMES = 1;", "static final int UNPACK_FRAMES = 9, SCROLL_INIT_FRAMES = 1;"),
    # h0_b00e : 1re colonne dans le hunk 2 (bb6, dae, fa6, 119e au niveau 3)
    ("""        int[][] c = {{0x4db4, 4, 0x17362}, {0x4db4, 0x100, 0x173e2}, {0x4fac, 4, 0x17362}, {0x4fac, 0x100, 0x173e2},
                {0x4db4, 0xa0, 0x17462}, {0x4db4, 0x19c, 0x174e2}, {0x4fac, 0xa0, 0x17462}, {0x4fac, 0x19c, 0x174e2},
                {unmapped(0, 0x526e), 4, 0x173a2}, {unmapped(0, 0x526e), 0x100, 0x17422}, {unmapped(0, 0x5466), 4, 0x173a2}, {unmapped(0, 0x5466), 0x100, 0x17422},
                {unmapped(0, 0x526e), 0xa0, 0x174a2}, {unmapped(0, 0x526e), 0x19c, 0x17522}, {unmapped(0, 0x5466), 0xa0, 0x174a2}, {unmapped(0, 0x5466), 0x19c, 0x17522}};""",
     """        int[][] c = {{0xbb6, 4, 0x17362}, {0xbb6, 0x100, 0x173e2}, {0xdae, 4, 0x17362}, {0xdae, 0x100, 0x173e2},
                {0xbb6, 0xa0, 0x17462}, {0xbb6, 0x19c, 0x174e2}, {0xdae, 0xa0, 0x17462}, {0xdae, 0x19c, 0x174e2},
                {0xfa6, 4, 0x173a2}, {0xfa6, 0x100, 0x17422}, {0x119e, 4, 0x173a2}, {0x119e, 0x100, 0x17422},
                {0xfa6, 0xa0, 0x174a2}, {0xfa6, 0x19c, 0x17522}, {0x119e, 0xa0, 0x174a2}, {0x119e, 0x19c, 0x17522}};"""),
    # h0_a98c : la reprise du niveau 3 arrête aussi le tremblement (h0_1a4)
    ("""        m.l(h0 + 0x1ac, 0); m.l(h0 + 0x1b0, 0); m.l(h0 + 0x1b4, 0);
        m.w(h0 + 0x1a2, 0);""", """        m.l(h0 + 0x1ac, 0); m.l(h0 + 0x1b0, 0); m.l(h0 + 0x1b4, 0); m.l(h0 + 0x1a4, 0);
        m.w(h0 + 0x1a2, 0);"""),
    # pas de dégradé au niveau 3 (h0_16b50 / h0_16b9c du niveau 2)
    ("""        if (m.w(h0 + 0x65e) != 0) return 0x70;                            // h0_aea : niveau fini
        gradientInit();
""", """        if (m.w(h0 + 0x65e) != 0) return 0x70;                            // h0_aea : niveau fini
"""),
    ("""        if (m.w(h0 + 0x65e) != 0) return 0x70;
        gradientInit();
""", """        if (m.w(h0 + 0x65e) != 0) return 0x70;
"""),
    ("""            m.w(h2 + 0x23b02, m.w(h2 + 0x23ed4));
            gradientWaits();
            for (int i = 0; i < 0x120; i += 4)""", """            for (int i = 0; i < 0x120; i += 4)"""),
    ("""        gradientWaits();
        panelColours();
        copperCopy();
        int a0 = h2 + 0x23eac;""", """        panelColours();
        copperCopy();
        int a0 = h2 + 0x23eac;"""),
    # h0_4bf4 : trois capsules à la fois au niveau 3 (une seule au niveau 2)
    ("if ((short) (m.w(h0 + 0x4dca) - 1) >= 0) { remove(obj); return; }", "if ((short) (m.w(h0 + 0x4dca) - 3) >= 0) { remove(obj); return; }"),
    # objets de $80 octets au niveau 3 ($58 au niveau 2)
    ("        while (m.l(obj + 0x26) != 0) obj += 0x58;", "        while (m.l(obj + 0x26) != 0) obj += 0x80;"),
    ("        for (int i = 0; i < 0x580; i++) m.b(h0 + OBJECTS + i, 0);", "        for (int i = 0; i < 0x800; i++) m.b(h0 + OBJECTS + i, 0);"),
    # boucle principale du niveau 3 (h0_818…h0_86e) : pas de dégradé ; tremblement de l'écran h0_9ee à la fin
    ("""        for (int r : new int[]{0xaf5e, 0x12c6, 0x121e, 0xbb7a, 0xbb7a, 0x133a, 0x4e4c, 0x484a, 0x4b02, 0x1030,
                0xcffe, 0x182e, 0x408c, 0x4e96, 0xa68, 0xd00, 0xb94, 0xa2a}) {""", """        for (int r : new int[]{0xaf5e, 0x12c6, 0x121e, 0xbb7a, 0x133a, 0x4e4c, 0x484a, 0x4b02, 0x1030,
                0xcffe, 0x182e, 0x408c, 0x4e96, 0xa68, 0xd00, 0xb94, 0xa2a, 0x9ee}) {"""),
    ("""                case 0x4e4c -> objectLoop();
""", """                case 0x4e4c -> objectLoop();
                case 0x9ee -> screenShake();
"""),
    # h0_634a : pas de pointeurs h0_6d4c / h0_6d50 au niveau 3 (servaient au boss du niveau 2)
    ("""        m.l(h0 + unmapped(0, 0x6d4c), a0);
""", ""),
    ("""        m.l(h0 + unmapped(0, 0x6d50), a1);
""", ""),
    # h0_4762 : butée droite du vaisseau toujours $12e au niveau 3
    ("int maxX = m.w(h0 + unmapped(0, 0xcd88)) != 0 ? 0xfe : 0x12e;", "int maxX = 0x12e;"),
    # h0_4428 : le niveau 3 charge h2_23dd4 mais n'y écrit pas (deux listes Copper seulement)
    ("""        };
        for (int c : new int[]{0x23ab0, 0x23c84, 0x23dd4}) {""", """        };
        for (int c : new int[]{0x23ab0, 0x23c84}) {"""),
]

METHODS = {
    # h0_af0a : variables des ennemis du niveau 3 remises à zéro
    'void enemyReset()': '''
    /** {@code h0_af0a} : variables des ennemis du niveau 3 remises à zéro (balancier, vers, volcan, boss). */
    void enemyReset() {
        m.w(h0 + 0x8f34, 0);
        m.l(h0 + 0x8780, h0 + 0x8784);
        m.w(h0 + 0x9262, 0);
        m.w(h0 + 0x9ec8, 0);
    }''',
    # h0_6638 : table des codes d'apparition du niveau 3
    'void spawn(int code)': '''
    /** {@code h0_6638} : répartiteur des codes d'apparition de la carte du niveau 3 (64 entrées). */
    void spawn(int code) {
        short x = spawnX(), y = spawnY();
        switch (code) {
            case 0, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 54, 58 -> { }      // rts
            case 1 -> { m.w(h0 + MAX_OBJECTS, 7); create(x, y, h0 + 0x6ff6, 0); }
            case 2 -> m.w(h0 + 0x676c, x);
            case 3 -> { m.w(h0 + MAX_OBJECTS, 7); create(x, y, h0 + 0x712a, 0); }
            case 4 -> { m.w(h0 + MAX_OBJECTS, 7); create(x, y, h0 + 0x71c4, 0); }
            case 5 -> { m.w(h0 + MAX_OBJECTS, 0xd); threeInRow(h0 + 0x725e); }
            case 6 -> { m.w(h0 + 0x6838, x); m.w(h0 + 0x6838, m.w(h0 + 0x6838) + 0x20); }
            case 7 -> { m.w(h0 + MAX_OBJECTS, 8); create((short) (m.w(h0 + 0x6874) - 6), 0xd2, h0 + 0x7392, 0); }
            case 8 -> m.w(h0 + 0x6874, x + 0x10);
            case 9 -> { m.w(h0 + MAX_OBJECTS, 0xc); create(x, y, h0 + 0x742c, 0); }
            case 10 -> {
                if (m.w(h0 + 0x9b4c) != 0) return;
                m.w(h0 + MAX_OBJECTS, 0xc);
                create(x, y, h0 + 0x74c6, 0);
                create((short) (spawnX() + 0x59), spawnY(), h0 + 0x74c6, 0);
            }
            case 11 -> m.w(h0 + 0x6902, 1);
            case 12 -> m.w(h0 + 0x6902, 0);
            case 13 -> { m.w(h0 + MAX_OBJECTS, 9); create(x, y, h0 + 0x7560, 0); }
            case 14 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(m.w(h0 + 0x6960), y, h0 + 0x75fa, 0); }
            case 15 -> m.w(h0 + 0x6960, x + 0x90);
            case 16 -> {
                m.w(h0 + MAX_OBJECTS, 0xb);
                create((short) (x + 0x10), y, h0 + 0x7694, 0);
                create((short) (spawnX() + 0x1c), (short) (spawnY() + 0x30), h0 + 0x772e, 0);
            }
            case 17 -> m.w(h0 + 0x69c0, x);
            case 18 -> { m.w(h0 + MAX_OBJECTS, 0xd); threeInRow(h0 + 0x72f8); }
            case 19 -> { m.w(h0 + 0x6838, x); m.w(h0 + 0x6a40, m.w(h0 + 0x6a40) + 0x20); }   // bogue d'origine : h0_6a40
            case 20 -> { m.w(h0 + MAX_OBJECTS, 0xe); create(x, y, h0 + 0x7862, 0); create(spawnX(), spawnY(), h0 + 0x78fc, 0); }
            case 21 -> {
                m.w(h0 + 0x6ad2, x);
                m.w(h0 + 0x6ad4, y);
                m.w(h0 + 0x6ad2, m.w(h0 + 0x6ad2) - 8);
                m.w(h0 + 0x6ad4, m.w(h0 + 0x6ad4) - 0x21);
            }
            case 22 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7aca, 0); }
            case 23 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7b64, 0); }
            case 24 -> { m.w(h0 + MAX_OBJECTS, 0xe); create(x, y, h0 + 0x7996, 0); create(spawnX(), spawnY(), h0 + 0x7a30, 0); }
            case 25 -> machineArrives();
            case 26 -> {
                short d0 = (short) (x - 0x30);
                m.w(h0 + 0x6c4e, d0);
                m.w(h0 + 0x9b52, d0 + 0x5c);
                m.w(h0 + 0x9b54, 0x13a);
            }
            case 27 -> bossArrives3();
            case 28 -> { m.w(h0 + MAX_OBJECTS, 7); create(x, y, h0 + 0x7090, 0); }
            case 39 -> { m.w(h0 + 0x5934, -1); nextWave(); }
            case 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> { m.w(h0 + 0x5934, code - 37); nextWave(); }
            case 55 -> sound(0x2c, 2);
            case 56 -> sound(0xa, 1);
            case 57 -> weaponVoice();
            case 59 -> m.w(h0 + 0x1d8, 0);
            case 60 -> m.w(h0 + 0x65a, m.w(h0 + 0x18a) - 0x190);
            case 61 -> m.w(h0 + 0x1c8, ~m.w(h0 + 0x1c8));
            case 62 -> { if (m.w(h0 + 0x9b4c) != 0) m.w(h0 + 0x180, 0); }
            case 63 -> m.w(h0 + 0x180, 0);
            default -> throw new Untranslated("code d'apparition " + code + " (niveau 3)");
        }
    }

    /** Trois objets côte à côte en (x, x + $26, x + $4c). */
    void threeInRow(int def) {
        for (int dx : new int[]{0, 0x26, 0x4c}) create((short) (spawnX() + dx), spawnY(), def, 0);
    }

    /**
     * {@code h0_6b40} : quand l'écran est vide, la machine ({@code h0_7e66}) et cinq pièces
     * ({@code h0_9b5e}…), créées en ({@code h0_9b52}, {@code h0_9b54}).
     */
    void machineArrives() {
        if (enemiesRemain()) return;
        m.w(h0 + MAX_OBJECTS, 0xd);
        createA5(m.w(h0 + 0x6c4e), 0x70, h0 + 0x7e66);
        m.w(h0 + 0x9b4c, 1);
        int slot = 0x9b5e;
        for (int def : new int[]{0x7f00, 0x7f9a, 0x8034, 0x80ce, 0x8168}) {
            createA5(m.w(h0 + 0x9b52), m.w(h0 + 0x9b54), h0 + def);
            m.l(h0 + slot, entryA5);
            slot += 4;
        }
    }

    /** {@code h0_6c50} : arrivée du boss du niveau 3 : musique, liste Copper, deux parties. */
    void bossArrives3() {
        m.w(h0 + 0x30be, 0x1d);
        m.b(h0 + 0x30c0, 0);
        m.w(h0 + 0xe54, 0);
        toggleCopperPart();
        m.l(h0 + 0x1d4, h0 + 0xaeea);
        m.w(h0 + MAX_OBJECTS, 0xc);
        create(spawnX(), 0x10, h0 + 0x829c, 0);
        create(spawnX(), 0x10, h0 + 0x8336, 0);
    }''',
    # h0_c7de : au niveau 3 les missiles tombent : vy +2 seulement vers le bas, +1 de gravité, x fixe, image fixe
    'private void steerMissile(int a1, int target)': '''
    /**
     * {@code h0_c7de} : tous les 3 pas, vx ±2 vers la cible et vy +2 si elle est plus bas (bornées à ±8) ;
     * puis vy + 1 (gravité), y avance de l'ancien vy, x ne bouge pas ; image fixe ({@code h0_c8ae} + $20).
     */
    private void steerMissile(int a1, int target) {
        m.w(a1 + 0x20, m.w(a1 + 0x20) + 1);
        if ((short) (m.w(a1 + 0x20) - 3) >= 0) {
            m.w(a1 + 0x20, 0);
            m.w(a1 + 0xc, m.w(a1 + 0xc) + ((short) (m.w(a1) - m.w(target + 0x1a)) < 0 ? 2 : -2));
            if ((short) (m.w(a1 + 4) - m.w(target + 0x1c)) < 0) m.w(a1 + 0x10, m.w(a1 + 0x10) + 2);
        }
        short d0 = m.w(a1 + 0xc), d1 = m.w(a1 + 0x10);
        if ((short) (d0 - 8) >= 0) d0 = 8;
        if ((short) (d0 + 8) < 0) d0 = -8;
        m.w(a1 + 0xc, d0);
        if ((short) (d1 - 8) >= 0) d1 = 8;
        if ((short) (d1 + 8) < 0) d1 = -8;
        m.w(a1 + 0x10, d1);
        m.w(a1 + 0x10, m.w(a1 + 0x10) + 1);
        m.w(a1 + 4, m.w(a1 + 4) + d1);
        shotSprite(a1);
        m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xc8ae + 0x20));
    }''',
}

fixes_lib.apply(sys.argv[1], FIXES, METHODS, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau3'), 'niveau 3')
