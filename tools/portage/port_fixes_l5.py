"""Corrections à la main de Level5.java engendré par port.py depuis Level4.java (différences du niveau 5).

Usage : port_fixes_l5.py Level5.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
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
