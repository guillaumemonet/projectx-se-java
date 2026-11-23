"""Corrections à la main de Level4.java engendré par port.py depuis Level3.java (différences du niveau 4).

Usage : port_fixes_l4.py Level4.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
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
