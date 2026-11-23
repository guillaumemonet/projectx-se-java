"""Corrections à la main de Level5.java engendré par port.py depuis Level4.java (différences du niveau 5).

Usage : port_fixes_l5.py Level5.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
    # durée sur le 68000 du défilement initial au niveau 5 : 2 trames
    ("""    static final int UNPACK_FRAMES = 9, SCROLL_INIT_FRAMES = 1;""", """    static final int UNPACK_FRAMES = 9, SCROLL_INIT_FRAMES = 2;"""),
    # h0_aa5c : options du niveau 5 (h2_bb6, h2_dae, h2_fa6, h2_119e)
    ("""        int[][] c = {{unmapped(0, 0xbf0), 4, 0x17458}, {unmapped(0, 0xbf0), 0x100, 0x174d8}, {0xc6e, 4, 0x17458}, {0xc6e, 0x100, 0x174d8},
                {unmapped(0, 0xbf0), 0xa0, 0x17558}, {unmapped(0, 0xbf0), 0x19c, 0x175d8}, {0xc6e, 0xa0, 0x17558}, {0xc6e, 0x19c, 0x175d8},
                {0xe66, 4, 0x17498}, {0xe66, 0x100, 0x17518}, {0x105e, 4, 0x17498}, {0x105e, 0x100, 0x17518},
                {0xe66, 0xa0, 0x17598}, {0xe66, 0x19c, 0x17618}, {0x105e, 0xa0, 0x17598}, {0x105e, 0x19c, 0x17618}};""",
     """        int[][] c = {{0xbb6, 4, 0x17458}, {0xbb6, 0x100, 0x174d8}, {0xdae, 4, 0x17458}, {0xdae, 0x100, 0x174d8},
                {0xbb6, 0xa0, 0x17558}, {0xbb6, 0x19c, 0x175d8}, {0xdae, 0xa0, 0x17558}, {0xdae, 0x19c, 0x175d8},
                {0xfa6, 4, 0x17498}, {0xfa6, 0x100, 0x17518}, {0x119e, 4, 0x17498}, {0x119e, 0x100, 0x17518},
                {0xfa6, 0xa0, 0x17598}, {0xfa6, 0x19c, 0x17618}, {0x119e, 0xa0, 0x17598}, {0x119e, 0x19c, 0x17618}};"""),
    # h0_a3b6 : reprise du niveau 5 : ni eau ni gerbe ; bandes Copper remises au début de leur table
    ("""        m.l(h0 + unmapped(0, 0xb08), 0x9f);
        m.l(h0 + unmapped(0, 0x2b8), 0);
        m.w(h0 + unmapped(0, 0x4b20), 0);
        m.w(h0 + unmapped(0, 0x2b6), 0);
        m.w(h0 + 0x6e56, 0);
""", ""),
    ("""        m.l(h0 + unmapped(0, 0xb74), h0 + unmapped(0, 0xb78));
""", ""),
    ("""        if (m.l(h0 + 0x2d0) != 0) m.w(p + 0x78, 0);
        enemyReset();
""", """        if (m.l(h0 + 0x2d0) != 0) m.w(p + 0x78, 0);
        m.l(h0 + 0xbaa, h0 + 0xbb2);
        m.l(h0 + 0xbae, h0 + 0xbce);
        copperBands();
"""),
    ("""        m.w(h0 + MAX_OBJECTS, 0x10);
        create(0x61a8, 0x200, h0 + unmapped(0, 0x77be), 0);                           // gerbe de l'eau (h0_8d86(N1))
        m.w(h0 + MAX_OBJECTS, 0);
        m.w(h0 + 0x534c, 0);
""", ""),
    ("""        m.l(h0 + 0x2ac, 0x33c);
        waterLine();
""", """        m.l(h0 + 0x2ac, 0x33c);
"""),
    # h0_27e4 : voix $1b-$2e au niveau 5
    ("""        boolean speech = (short) (n - 0x2e) < 0 && n >= 0x1b;""", """        boolean speech = (short) (n - 0x2f) < 0 && n >= 0x1b;"""),
    # h0_4e88 : au plus 2 capsules au niveau 5
    ("""        if ((short) (m.w(h0 + 0x505e) - 3) >= 0) { remove(obj); return; }""", """        if ((short) (m.w(h0 + 0x505e) - 2) >= 0) { remove(obj); return; }"""),
    # h0_46b4 : couleurs de l'arme : trois listes Copper, pas d'eau
    ("""        m.w(h2 + unmapped(2, 0x23818), m.w(a0) + 0x10);
        m.w(h2 + unmapped(2, 0x2381c), m.w(a0 + 2) + 0x10);
""", ""),
    # h0_639e : le défilement commence par remplir les registres de -1
    ("""                case 0x63f8 -> scroll();""", """                case 0x639e, 0x63f8 -> scroll();"""),
    # h0_b0e : bandes de la liste Copper (niveau5/boucle.java)
    ("""                case 0x50e6 -> objectLoop();""", """                case 0x50e6 -> objectLoop();
                case 0xb0e -> copperBands();"""),
    # h0_480c : pas d'eau au niveau 5 (vitesse normale, pas de filtre audio, plafond entier)
    ("""        short d1 = m.w(p + 0x24);
        if ((short) ((short) (m.w(p + 4) + 0xa) - m.w(h0 + unmapped(0, 0xb72))) >= 0) {
            if (m.l(m.l(h0 + 0x268) + 8) == 2) {
                m.cia(0xbfe001, m.cia(0xbfe001) & ~2);                   // filtre audio allumé
                m.w(h0 + unmapped(0, 0x4b20), 1);
            }
            d1 = 1;
            m.w(p + 0x2c, 3);
        } else {
            m.cia(0xbfe001, m.cia(0xbfe001) | 2);
            m.w(h0 + unmapped(0, 0x4b20), 0);
        }
""", """        short d1 = m.w(p + 0x24);
"""),
    ("""        short max = m.w(p + 0x20);
        if (m.w(h0 + unmapped(0, 0x4b20)) != 0 && (short) (max - 2) >= 0) max--;
        clampSpeed(vx, max);""", """        clampSpeed(vx, m.w(p + 0x20));"""),
    # h2_1b0 : VBL sans montée de l'eau
    ("""            waterRise();
            steer();""", """            steer();"""),
    # h0_926 : boucle principale du niveau 5
    ("""0xe5c, 0xcf0, 0xaf6, 0xb0e, unmapped(0, 0xb0c), unmapped(0, 0xc76)}) {""", """0xe5c, 0xcf0, 0xaf6, 0xb0e}) {"""),
]

METHODS = {
    # h0_b6b4 : lasers latéraux du niveau 5 : décomptes seulement si h0_c5b4 ≠ -1 (aussi pour ceux du bas), y figé sous -$200
    'void sideLasers()': '''
    /**
     * {@code h0_b6b4} (interruption Copper) : lasers latéraux (SIDE, +$44) : deux vers le haut, deux vers le
     * bas, $e pixels par trame ; repartent du vaisseau toutes les 4 trames. Les deux décomptes
     * ({@code h0_c5b4}, {@code h0_c6a4}) n'avancent que si {@code h0_c5b4} n'est pas à -1.
     */
    void sideLasers() {
        int p = h0 + PLAYER;
        fire = m.l(h0 + 0xb6d8);
        if (m.w(p + 0x44) != 0) {
            if (m.l(h0 + 0xc5b4) != -1) m.l(h0 + 0xc5b4, m.l(h0 + 0xc5b4) - 1);
            laserUp(p, h0 + 0xb2c0);
            laserUp(p, h0 + 0xb300);
        }
        fire = m.l(h0 + 0xb6d8);
        if (m.w(p + 0x44) == 0) return;
        if (m.l(h0 + 0xc5b4) != -1) m.l(h0 + 0xc6a4, m.l(h0 + 0xc6a4) - 1);
        laserDown(p, h0 + 0xb340);
        laserDown(p, h0 + 0xb380);
    }''',
    'private void laserUp(int p, int a1)': '''
    /** {@code h0_c4f2} : laser latéral vers le haut ; arrêté par le décor ({@link #laserScenery}). */
    private void laserUp(int p, int a1) {
        if ((short) (m.w(a1 + 4) + 0x200) >= 0) m.w(a1 + 4, m.w(a1 + 4) - 0xe);
        int a2 = m.l(a1 + 8);
        if ((short) (m.w(a2 + 2) - 0x10) >= 0) {
            m.w(a2 + 2, m.w(a2 + 2) - 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) - 0x284);
        } else {
            m.l(a2, 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xc5b4) < 0) {
                m.l(h0 + 0xc5b4, 3);
                laserStart(p, a1, -0x14);
                return;
            }
        }
        laserScenery(a1);
    }''',
    'private void laserDown(int p, int a1)': '''
    /** {@code h0_c5e2} : laser latéral vers le bas ; arrêté par le décor. */
    private void laserDown(int p, int a1) {
        if ((short) (m.w(a1 + 4) + 0x200) >= 0) m.w(a1 + 4, m.w(a1 + 4) + 0xe);
        if ((short) (m.w(a1 + 4) - 0x140) < 0) {
            int a2 = m.l(a1 + 8);
            m.w(a2 + 2, m.w(a2 + 2) + 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) + 0x284);
        } else {
            m.l(m.l(a1 + 8), 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xc6a4) < 0) {
                m.l(h0 + 0xc6a4, 3);
                laserStart(p, a1, 0x16);
                return;
            }
        }
        laserScenery(a1);
    }''',
    # h0_15e3c : pas de palettes sous l'eau au niveau 5
    'void copperColours()': '''
    /** {@code h0_15e3c} : couleurs recopiées dans les autres listes Copper ({@code h2_1b7ae}, {@code h2_1b20e}). */
    void copperColours() {
        for (int i = 0; i < 0x7c; i++) m.b(h2 + 0x1b7ae + i, m.u8(h2 + 0x1b46e + i));
        for (int i = 0; i < 0x80; i += 4) m.l(h2 + 0x1b20e + i, m.l(h2 + 0x1b46a + i));
        copperCopy();
    }''',
    # h0_665a : codes d'apparition du niveau 5 (niveau5/apparitions.java)
    'void spawn(int code)': '''
    /** {@code h0_665a} : code d'apparition (voir {@link #spawn5}). */
    void spawn(int code) {
        spawn5(code);
    }''',
    # h0_5190 : avec a1 ≠ 0, un objet rattaché (h0_52b2, image a1) est créé d'abord, puis l'objet ; emplacements échangés
    'int create(int x, int y, int def, int parent)': '''
    /**
     * {@code h0_5190} : crée un objet d'après la définition {@code def} en (x, y) ; -1 si le plafond
     * ({@code MAX_OBJECTS}) est atteint ou pendant la mort. Avec une image {@code parent} ≠ 0, un objet
     * rattaché ({@code h0_52b2}) qui affiche cette image est créé d'abord, puis l'objet, qui prend son
     * emplacement (les deux sont échangés) ; l'objet le note en +$50, le rattaché le suit (+$2e).
     */
    int create(int x, int y, int def, int parent) {
        int max = m.uw(h0 + MAX_OBJECTS);
        if (max <= m.uw(h0 + OBJECT_COUNT)) return -1;                  // bls (non signé)
        if (m.w(h0 + 0x754) != 0) return -1;
        if (parent == 0) return createOne(x, y, def);
        int follower = createOne(x, y, def);
        if (follower < 0) return -1;
        m.l(follower, h0 + 0x52b2);
        m.l(m.l(follower + 0x1e) + 0x2a, parent);
        int obj = createOne(x, y, def);
        if (obj < 0) return -1;
        m.l(obj + 0x50, follower);
        m.l(follower + 0x2e, obj);
        m.l(follower + 0xc, h0 + 0x7c56);
        m.l(follower + 8, h0 + 0x8c);
        int s1 = m.l(obj + 0x26), s2 = m.l(follower + 0x26);
        int t = m.l(s1);
        m.l(s1, m.l(s2));
        m.l(s2, t);
        m.l(obj + 0x26, s2);
        m.l(follower + 0x26, s1);
        return obj;
    }

    /** {@code h0_520a} : un emplacement libre, une structure ($68 octets), une entrée d'affichage ; init de la définition. */
    int createOne(int x, int y, int def) {
        int slot = -1;
        for (int i = 0; i < 16; i++) if (m.l(h0 + SLOTS + 4 * i) == 0) { slot = h0 + SLOTS + 4 * i; break; }
        if (slot < 0) return -1;
        int obj = h0 + OBJECTS;
        while (m.l(obj + 0x26) != 0) obj += 0x68;
        m.l(slot, obj);
        m.l(obj + 0x26, slot);
        int entry = h0 + DISPLAY_FREE;
        while (m.l(entry) == 0) entry += 4;
        m.l(obj + 0x22, entry);
        m.l(obj + 0x1e, m.l(entry));
        m.l(entry, 0);
        m.l(obj, m.l(def));
        m.l(obj + 0x12, m.l(def + 0x12));
        m.l(obj + 8, m.l(def + 8));
        m.l(obj + 0xc, m.l(def + 0xc));
        int life = m.uw(def + 0x10);
        if (m.l(h0 + 0x2cc) != 0) life >>>= 1;                           // facile : vie divisée par deux
        m.w(obj + 0x10, life);
        m.w(obj + 0x16, m.w(def + 0x16));
        m.w(obj + 0x18, m.w(def + 0x18));
        m.w(obj + 0x1a, x);
        m.w(obj + 0x1c, y);
        m.w(obj + 0x4e, 0);
        m.l(obj + 0x50, 0);
        m.l(obj + 0x54, m.l(h0 + 0x5348));
        init(m.l(def + 4), obj, def, x);
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) + 1);
        return obj;
    }''',
}

REGEX = [
]

fixes_lib.apply(sys.argv[1], FIXES, METHODS, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau5'), 'niveau 5', REGEX)
