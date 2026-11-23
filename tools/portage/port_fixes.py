"""Corrections à la main de Level2.java engendré par port.py (là où le niveau 2 diffère du niveau 1).

Usage : port_fixes.py Level2.java — chaque correction doit s'appliquer exactement une fois.
  FIXES   : remplacements de texte ;
  METHODS : méthodes remplacées en entier (repérées par leur signature, corps par appariement d'accolades).
"""
import glob, os, re, sys

FIXES = [
    # démarrage du niveau 2 (h0_c72a) : pas d'étoiles
    ("""        frameWait.accept(1);                                              // ~0,8 trame sur le 68000
        starPointers();
        starsInit();
""", """        frameWait.accept(3);                                              // démarrage : 2,8 trames sur le 68000
"""),
    # h0_63a4 au niveau 2 : fini après la ligne 256 de la trame suivante (une trame et demie)
    ("""        m.w(h0 + 0x1a8, saved);
        frameWait.accept(SCROLL_INIT_FRAMES);""", """        m.w(h0 + 0x1a8, saved);
        frameWait.accept(SCROLL_INIT_FRAMES);
        lineWait.run();"""),
    # durées sur le 68000 au niveau 2 : h0_63a4 (défilement initial, 800 pas) dure 2 trames
    ("static final int UNPACK_FRAMES = 11, SCROLL_INIT_FRAMES = 1;", "static final int UNPACK_FRAMES = 11, SCROLL_INIT_FRAMES = 1;"),
    # reprise du niveau 2 (h0_c788)
    ("""        m.w(h0 + 0x3134, 1);
        m.b(h0 + 0x3136, 0);
        musicStart();""", """        m.w(h0 + 0x3134, 0);
        m.b(h0 + 0x3136, 0);
        musicStart();"""),
    ("""        objectsReset();
        panelGraphics();
        int start = m.w(h0 + 0x67c);
        if (m.w(h0 + 0x1e8) != 0 || m.l(h0 + 0x1e4) != 0) start = 0x1b10;""", """        objectsReset();
        panelGraphics();
        for (int i = 0; i < 0xc8; i++) lineWait.run();                   // h0_cca2 : $c8 trames
        int start = m.w(h0 + 0x67c);
        if (m.w(h0 + 0x1e8) != 0 || m.l(h0 + 0x1e4) != 0) start = 0;"""),
    ("""        m.w(h0 + 0xe3c, m.w(h0 + 0x1f0));
        m.w(h0 + 0x1c4, m.w(h0 + 0x1f2));
        panelColours();
        copperCopy();
        if (m.w(h0 + 0x1c4) == 0) {""", """        m.w(h0 + 0xe3c, m.w(h0 + 0x1f0));
        m.w(h0 + 0x1c4, -1);
        panelColours();
        copperCopy();
        m.w(h0 + 0x1c4, m.w(h0 + 0x1f2));
        if (m.w(h0 + 0x1c4) == 0) {"""),
    ("""        m.customL(0x80, h2 + unmapped(2, 0x23946));
        m.l(h0 + 0x178, h2 + unmapped(2, 0x23946));""", """        m.customL(0x80, h2 + 0x275e6);
        m.l(h0 + 0x178, h2 + 0x275e6);"""),
    # h0_ce6a : la 1re colonne est dans le hunk 2 (4e7e, 5076, 526e, 5466 au niveau 2)
    ("""        int[][] c = {{0x9e0, 4, 0x18f02}, {0x9e0, 0x100, 0x18f82}, {0xe00, 4, 0x18f02}, {0xe00, 0x100, 0x18f82},
                {0x9e0, 0xa0, 0x19002}, {0x9e0, 0x19c, 0x19082}, {0xe00, 0xa0, 0x19002}, {0xe00, 0x19c, 0x19082},
                {unmapped(0, 0xebc), 4, 0x18f42}, {unmapped(0, 0xebc), 0x100, 0x18fc2}, {0x11ee, 4, 0x18f42}, {0x11ee, 0x100, 0x18fc2},
                {unmapped(0, 0xebc), 0xa0, 0x19042}, {unmapped(0, 0xebc), 0x19c, 0x190c2}, {0x11ee, 0xa0, 0x19042}, {0x11ee, 0x19c, 0x190c2}};""",
     """        int[][] c = {{0x4e7e, 4, 0x18f02}, {0x4e7e, 0x100, 0x18f82}, {0x5076, 4, 0x18f02}, {0x5076, 0x100, 0x18f82},
                {0x4e7e, 0xa0, 0x19002}, {0x4e7e, 0x19c, 0x19082}, {0x5076, 0xa0, 0x19002}, {0x5076, 0x19c, 0x19082},
                {0x526e, 4, 0x18f42}, {0x526e, 0x100, 0x18fc2}, {0x5466, 4, 0x18f42}, {0x5466, 0x100, 0x18fc2},
                {0x526e, 0xa0, 0x19042}, {0x526e, 0x19c, 0x190c2}, {0x5466, 0xa0, 0x19042}, {0x5466, 0x19c, 0x190c2}};"""),
    # interruptions du niveau 2 (h2_162) : pas d'étoiles dans l'interruption Copper ; fondus dans l'ordre h0_1737a, h0_17596, h0_171d6
    ("""        music();
        stars();
        if (m.w(h0 + 0x1c6) == 0) {""", """        music();
        if (m.w(h0 + 0x1c6) == 0) {"""),
    ("""        fadeStep();
        fadeSmooth();
        fadeOut();
        weaponPanelDelay();""", """        fadeSmooth();
        fadeOut();
        fadeStep();
        weaponPanelDelay();"""),
    # démarrage du niveau 2 : pas d'attentes de 50 trames (h0_96 au niveau 1) ; dégradé (h0_16b50) après h0_ad2
    ("""        m.custom(0x9a, 0xc000);
        waitFrames50();
        m.custom(0x34, 0xff01);                                           // h0_203a : POTGO
        m.custom(0x34, 0xff01);
        waitFrames50();
""", """        m.custom(0x9a, 0xc000);
        m.custom(0x34, 0xff01);                                           // h0_203a : POTGO
        m.custom(0x34, 0xff01);
"""),
    ("""        if (m.w(h0 + 0x680) != 0) return 0x70;
        int d1 = levelRestart();""", """        if (m.w(h0 + 0x680) != 0) return 0x70;
        gradientInit();
        int d1 = levelRestart();"""),
    ("""        if (m.w(h0 + 0x680) != 0) return 0x70;                            // h0_ad2 : niveau fini
""", """        if (m.w(h0 + 0x680) != 0) return 0x70;                            // h0_ad2 : niveau fini
        gradientInit();
"""),
    # boucle principale du niveau 2 (h0_83a…h0_892)
    ("""        for (int r : new int[]{0xcdba, 0x12ae, 0x1206, 0xd9d6, 0x1322, 0x4f16, 0x4914, 0x4bcc, 0x1018, 0xee34,
                0x18a4, 0x4138, 0x4f60, 0xa12}) {""", """        for (int r : new int[]{0xcdba, 0x12ae, 0x1206, 0x16b9c, 0xd9d6, 0x1322, 0x4f16, 0x4914, 0x4bcc, 0x1018,
                0xee34, 0x18a4, 0x4138, 0x4f60, 0xa50, 0xce8, 0xb7c, 0xa12}) {"""),
    # h0_25be : au niveau 2, les voix sont les sons $1b à $2d ($2e est un bruitage)
    ("boolean speech = (short) (n - 0x2f) < 0 && n >= 0x1b;", "boolean speech = (short) (n - 0x2e) < 0 && n >= 0x1b;"),
    # h0_5960 : au niveau 2, un tir ennemi qui touche le décor disparaît
    ("""        m.l(m.l(obj + 0x1e), m.l(obj + 0x1a));
    }

    /** {@code h0_5a64}""",
     """        m.l(m.l(obj + 0x1e), m.l(obj + 0x1a));
        if (sceneryUnder(obj)) removeKeepCount(obj);
    }

    /** {@code h0_5a64}"""),
    # routines de la boucle principale propres au niveau 2
    ("""                case 0x4f16 -> objectLoop();
""", """                case 0x4f16 -> objectLoop();
                case 0xa50 -> voiceZeroRelease();
                case 0xb7c -> sceneryHitsShip();
                case 0xce8 -> shotsHitScenery();
                case 0x16b9c -> gradientWaits();
"""),
    # h0_4cbe : une seule capsule de bonus à la fois au niveau 2
    ("if ((short) (m.w(h0 + 0x4e94) - 3) >= 0) { remove(obj); return; }",
     "if ((short) (m.w(h0 + 0x4e94) - 1) >= 0) { remove(obj); return; }"),
    # h0_aa0 : bruitages seulement si h0_f0 = 2 ; voie 0 changée en 1 quand h0_a90 est posé
    ("""        voice = (short) voice;
""", """        voice = (short) voice;
        if (m.w(h0 + 0xf0) != 2) return;
        if (voice == 0 && m.w(h0 + 0xa90) != 0) voice = 1;
"""),
    # h0_1a8a : objets dont l'entrée d'affichage (+$1e) a +$12 négatif : pas de boîte
    ("if (obj == 0 || m.w(obj + 0x4e) < 0) continue;",
     "if (obj == 0 || m.w(obj + 0x4e) < 0 || m.l(m.l(obj + 0x1e) + 0x12) < 0) continue;"),
    # h0_389e : plafonds des améliorations (h0_800…) et numéros des annonces vocales du niveau 2
    ("d7 = m.uw(h0 + 0x800); d6 = 0x1c; d5 = 0x20;", "d7 = m.uw(h0 + 0x800); d6 = 0x1b; d5 = 0x20;"),
    ("cap = 0x8f4; d7 = upgradeEnd(", "cap = 0x800; d7 = upgradeEnd("),
    ("d7 = m.uw(h0 + 0x802); d6 = 0x2c; d5 = 0x20;", "d7 = m.uw(h0 + 0x802); d6 = 0x27; d5 = 0x20;"),
    ("upgradeEnd(p, h0 + 0x640, 0x20, 0x2b,", "upgradeEnd(p, h0 + 0x640, 0x20, 0x29,"),
    ("upgradeEnd(p, h0 + 0x644, 0x30, 0x2d,", "upgradeEnd(p, h0 + 0x644, 0x30, 0x28,"),
    ("upgradeEnd(p, h0 + 0x648, 0x30, 0x24,", "upgradeEnd(p, h0 + 0x648, 0x30, 0x23,"),
    ("upgradeEnd(p, h0 + 0x64c, 0x24, 0x21,", "upgradeEnd(p, h0 + 0x64c, 0x24, 0x20,"),
    ("upgradeEnd(p, h0 + 0x650, 0x20, 0x22,", "upgradeEnd(p, h0 + 0x650, 0x20, 0x21,"),
    ("upgradeEnd(p, h0 + 0x652, 0x30, 0x23,", "upgradeEnd(p, h0 + 0x652, 0x30, 0x22,"),
    # h0_3bcc : le bouclier ne dépend pas de h0_685e au niveau 2 ; annonce h0_383e
    ("if (m.w(h0 + 0x6ea4) != 0 || m.w(p + 0x56) != 0) return;", "if (m.w(p + 0x56) != 0) return;"),
    ("speakNow(h0 + unmapped(0, 0x37ea));", "speakNow(h0 + 0x383e);"),
    # h0_3e36 : tables des réglages de tirs du niveau 2
    ("""            case 1 -> { field = 0x3c; table = 0x3e8c; }
            case 2 -> { field = 0x4c; table = 0x3ea8; }
            case 3 -> { field = 0x50; table = 0x3ec4; }
            case 4 -> { field = 0x52; table = 0x3ee0; }""", """            case 1 -> { field = 0x3c; table = 0x3f06; }
            case 2 -> { field = 0x4c; table = 0x3f22; }
            case 3 -> { field = 0x50; table = 0x3f3e; }
            case 4 -> { field = 0x52; table = 0x3f5a; }"""),
    # h0_f540 : objet en 3 plans masqués : décalage à l'écran retenu dans l'entrée de base (+$1e)
    ("""            } else if (mode > 0) {
                for (int p = 0; p < 3; p++) {""", """            } else if (mode > 0) {
                m.w(a2 - d2 + 0x1e, a1 - d0);                             // h0_f540
                d7 = 0;
                for (int p = 0; p < 3; p++) {"""),
    # h0_4818 : butée droite du vaisseau à $fe quand h0_cd88 est posé (niveau 2)
    ("        if (m.uw(s) > 0x12e) m.w(s, 0x12e);",
     "        int maxX = m.w(h0 + 0xcd88) != 0 ? 0xfe : 0x12e;                  // h0_4818\n"
     "        if (m.uw(s) > maxX) m.w(s, maxX);"),
    # h0_485e : compteur h0_1c8 décompté avant le bouclier
    ("""    void shieldTimer() {
        int p = h0 + PLAYER;""", """    void shieldTimer() {
        if (m.w(h0 + 0x1c8) != 0) m.w(h0 + 0x1c8, m.w(h0 + 0x1c8) - 1);
        int p = h0 + PLAYER;"""),
    # h0_2ed0 : effets de la musique du niveau 2 : 0 ($b), 2 (vitesse), 4/5 (glissement), 8 (pente $c)
    ("ligne suivante du morceau : notes, instruments, effets 1 (volume), 6, 7 (saut). */",
     "ligne suivante du morceau : notes, instruments, effets 0, 1 (volume), 2 (vitesse),\n"
     "     * 4/5 (hauteur), 6, 7 (saut), 8 (glissement par trame). */"),
    ("""                int fx = d[3] & 0xff, arg = d[4] & 0xff;
                if (fx == 1) {""", """                int fx = d[3] & 0xff, arg = d[4] & 0xff;
                if (fx == 0) m.b(a[1] + 0xb, arg);
                if (fx == 1) {"""),
    ("""                if (fx == 6) m.b(a[1] + 0x1b, arg);""", """                if (fx == 2) {
                    m.b(h0 + 0x3139, arg);
                    m.b(h0 + 0x313a, arg);
                }
                if (fx == 4) m.w(a[1], m.w(a[1]) - arg);
                if (fx == 5) {
                    m.w(a[1], m.w(a[1]) + arg);
                    m.b(a[1] + 0xb, 0);
                }
                if (fx == 6) m.b(a[1] + 0x1b, arg);"""),
    ("""                    m.b(h0 + 0x313f, arg);
                    m.b(h0 + 0x313e, 0xff);
                }""", """                    m.b(h0 + 0x313f, arg);
                    m.b(h0 + 0x313e, 0xff);
                }
                if (fx == 8) m.b(a[1] + 0xc, arg);"""),
    # adresses dans une suite de conditions (non reconnue par port.py)
    ("int seg = n == 6 ? 0xbf88 : n == 5 ? 0xbfc8 : n == 4 ? 0xc008 : n == 3 ? 0xc048 : n == 2 ? 0xc088 : 0;",
     "int seg = n == 6 ? 0xd88e : n == 5 ? 0xd8ce : n == 4 ? 0xd90e : n == 3 ? 0xd94e : n == 2 ? 0xd98e : 0;"),
    # h0_ce3e : le niveau 2 recopie $120 octets (niveau 1 : $118)
    ("partie de liste Copper choisie par {@code h0_1c4}, recopiée ($118 octets).",
     "partie de liste Copper choisie par {@code h0_1c4}, recopiée ($120 octets)."),
    ("for (int i = 0; i < 0x118; i += 4) m.l(h2 + 0x27776 + i, m.l(src + i));",
     "for (int i = 0; i < 0x120; i += 4) m.l(h2 + 0x27776 + i, m.l(src + i));"),
]

METHODS = {
    # h0_c12c : départ du niveau 2 (arrivée du vaisseau, bouclier de départ h0_1c8)
    'void getReady()': '''
    /**
     * {@code h0_c12c} : « GET READY » : le vaisseau entre par la gauche (48 trames), message affiché
     * après le fondu, départ au tir ; protection de départ ($96 pas, {@code h0_658} et {@code h0_1c8}).
     */
    void getReady() {
        statusBlits();
        m.w(h0 + 0x198, 1);
        m.l(h0 + 0x1c0, 0x33c);
        int s = h0 + SHIP_SPRITE;
        m.w(s, -0x20);
        m.w(s + 2, 0x70);
        m.l(h0 + SHIP_SPRITE2, m.l(s));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        m.l(h2 + 0x278a2, 0x960020);
        getReadyMessage();
        for (int i = 0; i < 0x30; i++) {
            waitVbl();
            m.w(s, m.w(s) + 3);
            m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 3);
            statusBlits();
            spriteControl(s);
            spriteControl(h0 + SHIP_SPRITE2);
            statusSprites();
            m.l(h2 + 0x278a2, 0x968020);
            m.w(h0 + 0xfe4e, scrollX() + 0x60);
            m.w(h0 + 0xfe50, 0x140);
            drawObjects();
        }
        m.w(h0 + 0x1aa, 1);
        m.w(h0 + PLAYER, scrollX() + m.w(s));
        m.w(h0 + 0x606, m.w(s + 2));
        m.w(h0 + 0x658, 0x96);
        m.w(h0 + 0x1c8, 0x96);
        m.w(h0 + 0x656, 1);
    }''',
    'private void getReadyMessage()': '''
    /**
     * {@code h0_c228} : pendant le fondu, la liste Copper du haut est recopiée ($120 octets) et le
     * dégradé recalé ; puis couleurs du panneau, « GET READY » et attente du tir.
     */
    private void getReadyMessage() {
        while (true) {
            m.w(h2 + 0x27714, m.w(h2 + 0x27cd6));
            gradientWaits();
            for (int i = 0; i < 0x120; i += 4) m.l(h2 + 0x27776 + i, m.l(h2 + 0x274c6 + i));
            if (m.w(h0 + FADE_DONE) != 0) break;
            if (!framesRun) throw new Untranslated("attente du fondu hors moteur");
            frameWait.accept(1);
        }
        gradientWaits();
        panelColours();
        copperCopy();
        int a0 = h2 + 0x27cae;
        for (int c : new int[]{0x276c2, 0x27896, 0x27bd2}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
        int sprite = h0 + 0xfe4e;
        int anim = h0 + (m.w(h0 + 0x674) == 1 ? 0x151e8 : 0x151f4);
        if (m.l(h0 + 0x1e4) != 0) anim = h0 + 0x15218;
        m.l(sprite + 0x2a, anim);
        for (int i = 0; i < 2; i++) {
            m.w(sprite, scrollX() + 0x60);
            m.w(sprite + 2, 0x80);
            drawObjects();
        }
        m.w(h0 + 0xc346, 0x80);
        int d1 = m.l(h0 + 0x1e4) != 0 ? 0x64 : 0x1b7740;
        while (true) {
            waitVbl();
            if (--d1 == 0) break;
            if (((m.cia(0xbfe001) >>> (m.l(h0 + 0x60c) & 7)) & 1) == 0) break;
        }
        m.w(h0 + 0x1a8, 1);
    }''',
    # h0_d27a : au niveau 2, chaque tir reçoit aussi un décalage (+$28, d6)
    'private void shot(int a0, int a1, int d0, int d1, int d2, int d7)': '''
    /** {@code h0_d4a2} : structure d'un tir : position (d1, d2), départ, sprite a1, d0, d7, décalage d6 (+$28). */
    private void shot(int a0, int a1, int d0, int d1, int d2, int d7, int d6) {
        m.w(a0, d1);
        m.w(a0 + 4, d2);
        m.w(a0 + 0x18, d1);
        m.w(a0 + 0x1a, d2);
        m.w(a0 + 4, 0x150);
        m.l(a0 + 8, a1);
        m.w(a0 + 0xc, 0);
        m.w(a0 + 0x10, d0);
        m.w(a0 + 0x28, d6);
        m.w(a0 + 0x14, d7);
    }''',
    'void shotsReset()': '''
    /** {@code h0_d27a} : tous les tirs du joueur rangés, missiles et rayon remis à zéro, sprites d'option. */
    void shotsReset() {
        int[][] a = {{0xd4ce, 0xfe4e, -1, 0xbc}, {0xd50e, 0xfeb4, 0, 0xbc}, {0xd54e, 0xff1a, 1, 0xbc}, {0xd58e, 0xff80, 0, 0xbc},
                {0xd7ce, 0x100b2, -16, -0xb4}, {0xd80e, 0x10118, 0x10, 0x39c}};
        for (int[] s : a) shot(h0 + s[0], h0 + s[1], s[2], 0x3e80, 0x12c, 8, s[3]);
        for (int[] s : new int[][]{{0xd5ce, 0xffe6}, {0xd60e, 0x1004c}, {0xd64e, 0x1017e}, {0xd68e, 0x101e4}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 0x20, 0x172);
        shot(h0 + 0xd6ce, h0 + 0x16ade, 0, 0, -20, 8, -0x2de);
        shot(h0 + 0xd70e, h0 + 0x16afa, 0, 0, -20, 8, -0x2de);
        shot(h0 + 0xd74e, h0 + 0x16b16, 0, 0, 0x12c, 8, 0x50a);
        shot(h0 + 0xd78e, h0 + 0x16b32, 0, 0, 0x12c, 8, 0x50a);
        m.l(h0 + 0xd9ce, 0);
        m.w(h0 + 0xe74c, 1);
        m.w(h0 + 0xe768, 0x3e80);
        m.w(h0 + 0xe76a, 0xa0);
        m.l(h0 + 0xe774, 1);
        m.w(h0 + 0xe79c, 0);
        m.l(h0 + 0xe76c, h0 + 0xe7a6);
        for (int e : new int[]{0xffe6, 0x1004c, 0x1017e, 0x101e4}) m.w(h0 + e, 0x7d00);
        m.l(h0 + 0xe29a, h0 + 0x155e4);
        optionSprites();
        for (int[] s : new int[][]{{0xd84e, 0xfe4e}, {0xd88e, 0xfeb4}, {0xd8ce, 0xff1a}, {0xd90e, 0xff80},
                {0xd94e, 0x1017e}, {0xd98e, 0x101e4}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 8, 0xc0);
    }''',
    # h0_cd32 : variables des ennemis du niveau 2 remises à zéro
    'void enemyReset()': '''
    /** {@code h0_cd32} : variables des ennemis du niveau 2 remises à zéro, voie 0 muette, grue et boss oubliés. */
    void enemyReset() {
        m.w(h0 + 0xa90, 0);
        m.w(h0 + 0xa92, 0);
        m.l(h0 + 0x92ae, h0 + 0x92b2);
        m.w(h0 + 0xa72a, 0);
        m.w(h0 + 0x6bd6, 0);
        m.custom(0xa8, 0);
        for (int i = 0; i < 30; i += 4) {
            if (i + 4 <= 30) m.l(h0 + 0x86c0 + i, m.l(h0 + 0x8684 + i));
            else m.w(h0 + 0x86c0 + i, m.w(h0 + 0x8684 + i));
        }
        m.w(h0 + 0xcd88, 0);
    }''',
    # h0_3f76 : entrées de 16 octets ; le mot +10 va dans les quatre canons (+$28)
    'private void shotImages(int p)': '''
    /**
     * {@code h0_3f76} : images des tirs principaux et latéraux selon l'arme et son niveau (entrées de
     * 16 octets ; le mot +10 est recopié dans les quatre canons, +$28).
     */
    private void shotImages(int p) {
        int field, table;
        switch (m.w(p + 0x5c)) {
            case 1 -> { field = 0x3c; table = 0x4008; }
            case 2 -> { field = 0x4c; table = 0x4068; }
            case 3 -> { field = 0x50; table = 0x40d8; }
            case 4 -> { field = 0x52; table = 0x4108; }
            default -> { return; }
        }
        int d0 = (m.uw(p + field) - 1) & 0xffff;
        d0 <<= 4;
        int a = h0 + table + (short) d0;
        m.l(h0 + 0xe29a, m.l(a));
        m.l(h0 + 0xe128, m.l(a + 4));
        int w = m.w(a + 10);
        for (int g : new int[]{0xd4f6, 0xd536, 0xd576, 0xd5b6}) m.w(h0 + g, w);
    }''',
    # h0_643e : table des codes d'apparition propre au niveau 2 (à traduire)
    'void spawn(int code)': '''
    /** {@code h0_643e} : répartiteur des codes d'apparition de la carte du niveau 2 (64 entrées). */
    void spawn(int code) {
        switch (code) {
            case 0, 29, 30, 31, 32, 33, 34, 35 -> { }                      // rts
            default -> throw new Untranslated("code d'apparition " + code + " (niveau 2)");
        }
    }''',
    # h0_6144 : au niveau 2, chaque case recopie aussi son 6e plan dans la carte des collisions (h1_2800)
    'private void columnStep()': '''
    /**
     * {@code h0_6144} : une case de la colonne entrante par trame : recopiée dans les trois écrans
     * (5 plans), son plan de collision dans {@code h1_2800} ($2e octets par ligne), puis le code
     * d'apparition de la case.
     */
    private void columnStep() {
        if (m.w(h0 + 0x1a8) == 0) return;
        m.w(h0 + 0x6426, m.w(h0 + 0x6426) + 1);
        if (m.uw(h0 + 0x6426) > 0x14) {
            if (m.w(h0 + 0x6426) != 0x20) return;
            m.w(h0 + 0x6426, 0);
            m.l(h0 + 0x642e, 0);
            m.l(h0 + 0x6432, 0);
            m.l(h0 + 0x6436, m.l(h0 + 0x6436) + 2);
            return;
        }
        int a0 = m.l(h0 + 0x642a) + m.l(h0 + 0x6432) + m.l(h0 + 0x6436);
        m.w(h0 + 0x1b8, m.uw(h0 + 0x6426) << 4);
        m.w(h0 + 0x1b6, scrollX() + 0x160);
        int word = m.uw(a0);
        int tile = word & 0x3ff;
        m.l(h0 + 0x6d4c, a0);
        int d0 = m.l(h0 + 0x642e) + m.l(h0 + 0x6436);
        m.l(h0 + 0x633c, d0);
        int a1 = h3 + 0x1fc22 + d0;
        m.l(h0 + 0x642e, m.l(h0 + 0x642e) + 0x2e0);
        m.l(h0 + 0x6432, m.l(h0 + 0x6432) + 0x578);
        int src = m.l(h1 + (short) (tile * 4));
        m.l(h0 + 0x6338, src);
        m.l(h0 + 0x6d50, a1);
        for (int copy = 0; copy < 3; copy++) {                         // trois écrans
            for (int plane = 0; plane < 5; plane++) {
                for (int row = 0; row < 16; row++) m.w(a1 + row * 0x2e, m.w(src + row * 0x28));
                a1 += 0x3980;
                src += 0x5000;
            }
            src -= 0x19000;
        }
        int s2 = m.l(h0 + 0x6338) + 0x19000, c = h1 + 0x2800 + m.l(h0 + 0x633c);
        for (int row = 0; row < 16; row++) m.w(c + row * 0x2e, m.w(s2 + row * 0x28));
        if (m.w(h0 + 0x198) == 0) return;
        int code = word >>> 10;
        if (code != 0) m.l(h0 + 0x4f7e, 0);
        spawn(code);
    }''',
    # h0_e8c4 : les lasers latéraux du niveau 2 s'arrêtent sur le décor (bitmap h1_2800, $2e octets par ligne)
    'private void laserUp(int p, int a1)': '''
    /** {@code h0_e8c4} : laser latéral vers le haut ; arrêté par le décor ({@link #laserScenery}). */
    private void laserUp(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) - 0xe);
        int a2 = m.l(a1 + 8);
        if ((short) (m.w(a2 + 2) - 0x10) >= 0) {
            m.w(a2 + 2, m.w(a2 + 2) - 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) - 0x284);
        } else {
            m.l(a2, 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xe97e) < 0) {
                m.l(h0 + 0xe97e, 3);
                laserStart(p, a1, -0x14);
                return;
            }
        }
        laserScenery(a1);
    }''',
    # h0_e9a0
    'private void laserDown(int p, int a1)': '''
    /** {@code h0_e9a0} : laser latéral vers le bas ; arrêté par le décor. */
    private void laserDown(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) + 0xe);
        if ((short) (m.w(a1 + 4) - 0x140) < 0) {
            int a2 = m.l(a1 + 8);
            m.w(a2 + 2, m.w(a2 + 2) + 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) + 0x284);
        } else {
            m.l(m.l(a1 + 8), 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xea5a) < 0) {
                m.l(h0 + 0xea5a, 3);
                laserStart(p, a1, 0x16);
                return;
            }
        }
        laserScenery(a1);
    }

    /**
     * Départ d'un laser latéral ({@code h0_e8f6} / {@code h0_e9d2}) : position du vaisseau, pointeur
     * dans le décor ({@code h1_2800} + x/16 mots + y × $2e + décalage +$28), sprite du vaisseau.
     */
    private void laserStart(int p, int a1, int dy) {
        m.w(a1 + 0xc, 0);
        m.w(a1, m.w(p) + 4);
        m.w(a1 + 4, m.w(p + 4) + dy);
        int a2 = h1 + 0x2800 + ((m.uw(p) >>> 4) << 1);
        int lo = (m.uw(p + 4) * 0x2e) & 0xffff;
        int d6 = ((short) lo & 0xffff0000) | ((lo + m.w(a1 + 0x28)) & 0xffff);     // ext.l puis add.w
        m.l(a1 + 0x2c, a2 + d6);
        a2 = m.l(a1 + 8);
        m.l(a2, m.l(h0 + SHIP_SPRITE));
        m.w(a2 + 2, m.w(a2 + 2) + dy);
        m.w(a2, m.w(a2) + 4);
        fire &= 0xffff0000;
    }

    /** {@code h0_e962} : laser sur du décor : rangé hors de l'écran (x = $1fe4), sprite effacé. */
    private void laserScenery(int a1) {
        if (m.w(m.l(a1 + 0x2c)) == 0) return;
        m.w(a1, 0x1fe4);
        m.l(m.l(a1 + 8), 0x3500005);
    }''',
    # routines de coup du niveau 2 (champ +8 des objets) : h0_86f2, h0_871c, h0_8872, h0_88da, h0_88fa,
    # h0_8914, h0_8978 ; les éclats en escalier de h0_5da8
    'void hit(int routine, int obj, int shot, int a0)': '''
    void hit(int routine, int obj, int shot, int a0) {
        if (TRACE) System.out.printf("[coup] h0_%x objet h0_%x tir %x a0 %x%n", routine - h0, obj - h0, shot, a0);
        switch (routine - h0) {
            case 0x92 -> { }
            case 0x86f2 -> { flashWithParent(obj); simpleHit(obj, shot); }
            case 0x871c -> triadHit(obj, shot);
            case 0x8872 -> {
                flashWithParent(obj);
                if (debrisHitAt(obj, shot, 0, 0, 3) == 0) return;
                m.w(h0 + 0xa72a, 0);                                     // h0_88a4
                m.w(h0 + 0x1a8, 1);
                for (int i = 0; i < 4; i++) {
                    int o = m.l(h0 + 0xa73c + 4 * i);
                    m.w(o + 0x46, 2 * i);
                    m.l(o, h0 + 0xa7fa);
                }
                r0 = 0;
                r1 = 8;
            }
            case 0x88da -> { flash(obj); stairDebrisHit(obj, shot, 8, 0, 2, 3); }
            case 0x88fa -> { flash(obj); debrisHitAt(obj, shot, 0x10, 0x10, 2); }
            case 0x8914 -> {
                flash(obj);
                if (simpleHit(obj, shot) == 0) return;
                for (int i = 0; i < 16; i++) {                            // h0_8932 : les autres du même type
                    int o = m.l(h0 + SLOTS + 4 * i);
                    if (o == 0 || m.l(o + 8) != h0 + 0x8914) continue;
                    r3 = (short) (m.w(shot + 0x14) - 1);
                    m.w(o + 0x10, r3);
                    simpleHit(o, shot);
                }
            }
            case 0x8978 -> { flash(obj); debrisHitAt(obj, shot, 0, 0, 3); }
            case 0x4e68 -> pickUp(obj, shot);
            default -> throw new Untranslated(String.format("coup h0_%x", routine - h0));
        }
    }

    /** L'objet et son parent (+$50) clignotent. */
    void flashWithParent(int obj) {
        flash(obj);
        int p = m.l(obj + 0x50);
        if (p != 0) m.w(m.l(p + 0x1e) + 4, -1);
    }

    /** {@code h0_5d4e} avec d0 = dx. */
    int debrisHitAt(int obj, int shot, int dx, int dy, int pieces) {
        r0 = (short) dx;
        r1 = (short) dy;
        r2 = (short) pieces;
        return damage(obj, shot, dx, dy, pieces, true);
    }

    /**
     * {@code h0_871c} : ensemble de trois objets ({@code h0_bf3e}, {@code h0_bf42}, {@code h0_bf46}) ; tant que
     * {@code h0_bf36} n'a pas atteint {@code h0_c10c}, la vie du touché baisse et les trois clignotent.
     */
    void triadHit(int obj, int shot) {
        int d0 = m.l(h0 + 0xbf36);
        r0 = (short) d0;
        if (d0 - (h0 + 0xc10c) >= 0) {
            if (m.l(m.l(h0 + 0xbf3e)) != h0 + 0xb79c) return;
            for (int i = 0; i < 30; i += 4) {                             // h0_8854 : h0_86a2 → h0_86c0
                if (i + 4 <= 30) m.l(h0 + 0x86c0 + i, m.l(h0 + 0x86a2 + i));
                else m.w(h0 + 0x86c0 + i, m.w(h0 + 0x86a2 + i));
            }
            return;
        }
        r0 = m.w(shot + 0x14);
        m.w(obj + 0x10, m.w(obj + 0x10) - r0);
        flash(m.l(h0 + 0xbf3e));
        flash(m.l(h0 + 0xbf42));
        flash(m.l(h0 + 0xbf46));
        if (m.w(m.l(h0 + 0xbf3e) + 0x10) >= 0) return;
        if (m.w(m.l(h0 + 0xbf42) + 0x10) >= 0) return;
        if (m.w(m.l(h0 + 0xbf46) + 0x10) >= 0) return;
        remove(m.l(h0 + 0xbf42));                                        // h0_8788 : les trois détruits
        remove(m.l(h0 + 0xbf46));
        damage(m.l(h0 + 0xbf3e), h0 + 0xd4ce, 0x10, 0x20, 5, true);
        m.l(h0 + 0x1ec, 0x64);
        copperColours(h2 + 0x27d22, h2 + 0x276aa, 0x20);
        m.w(h0 + 0x176c8, 2);
        fadeTo(h2 + 0x27d22, h2 + 0x27ca2, h2 + 0x276aa, 0x20);
        sound(0x13, 0);
        sound(0x14, 1);
        m.w(h0 + 0x1fa, 0);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x1388);
        r0 = 0x14;
        r1 = 0x20;
        r2 = 1;
    }

    /**
     * {@code h0_5da8} : comme {@code h0_5d4e}, mais détruit, les éclats n'ont pas de vitesse et partent en
     * escalier (x + $22 et y + 0, step, 3·step… chacun).
     */
    int stairDebrisHit(int obj, int shot, int dx, int dy, int pieces, int step) {
        r0 = (short) dx;
        r1 = (short) dy;
        r2 = (short) pieces;
        r3 = (short) step;
        if (m.w(obj + 0x4e) != 0) return r0;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) {
            int voice = m.w(h0 + 0x5d4c) != 0 ? 0 : 1;
            sound(m.w(obj + 0x18), voice);
            r2 = (short) voice;
            r0 = 0;
            return 0;
        }
        sound(0x14, 1);
        r3 = (short) step;
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + dx);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        m.w(obj + 0x46, 0x10);
        m.l(obj, h0 + 0x5e68);
        picture(obj, 0x16734);
        m.w(h0 + 0x6006, 0xfff8);
        m.w(h0 + 0x6006, 0);                                             // h0_5f6a : bne vers l'instruction suivante
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        short d7 = 0;
        m.custom(0x9a, 0x4000);
        for (int i = (short) pieces; ; ) {
            x += 0x22;
            y += d7;
            short saved = m.w(h0 + MAX_OBJECTS);
            m.w(h0 + MAX_OBJECTS, 0x10);                                      // h0_4fa6
            int piece = create(x, y, h0 + 0x600a, 0);
            m.w(h0 + MAX_OBJECTS, saved);
            if (piece >= 0) m.w(piece + 0x14, 0);
            d7 += step;
            i = (short) (i - 1);
            if (i == 0) break;
        }
        m.custom(0x9a, 0xc000);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x190);
        r0 = (short) 0xffff;
        return 0xffff;
    }''',
    # routines de la boucle principale propres au niveau 2 (placées après objectLoop)
    'void objectLoop()': '''
    /** {@code h0_4f16} : routine de chaque objet, puis marque les entrées d'affichage libres. */
    void objectLoop() {
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0) object(m.l(obj), obj);
        }
        for (int i = 0; i < 16; i++) {
            int e = m.l(h0 + DISPLAY_FREE + 4 * i);
            if (e != 0) m.w(e, -1);
        }
    }

    /**
     * {@code h0_a50} : un son continu sur la voie 0 avance {@code h0_a90} à chaque trame ; quand le
     * compteur n'a pas bougé depuis la trame précédente, la voie 0 est coupée (volume et longueur nuls).
     */
    void voiceZeroRelease() {
        if (m.w(h0 + 0xa90) == 0) return;
        if (m.w(h0 + 0xa90) != m.w(h0 + 0xa92)) {
            m.w(h0 + 0xa92, m.w(h0 + 0xa90));
            return;
        }
        m.w(h0 + 0xa90, 0);
        m.w(h0 + 0xa92, 0);
        m.custom(0xa8, 0);
        m.custom(0xa4, 0);
    }

    /** BZERO du dernier blit (DMACONR bit 13). */
    boolean blitZero() {
        if (m.blitter != null) return m.blitter.zero;
        return (m.uw(0xdff002) & 0x2000) != 0;
    }

    /**
     * {@code h0_b7c} : collision du vaisseau avec le décor. Les 20 lignes de 48 pixels de la carte du
     * décor ({@code h1_2800}, $2e octets par ligne, adresses de ligne {@code h0_ee64}) sous le vaisseau
     * sont recopiées en {@code h2_45c6}, puis le blitter fait le ET avec le masque du vaisseau
     * ({@code h2_454e}) : un résultat non nul blesse comme un ennemi (sauf bouclier).
     */
    void sceneryHitsShip() {
        int x = m.uw(h0 + 0x600);
        int a0 = h1 + 0x2800 + ((x >>> 4) << 1);
        int y = m.uw(h0 + 0x604);
        a0 += 2 + m.uw(h0 + 0xee64 + (short) (2 * y));
        int a1 = h2 + 0x45c6;
        for (int k = 0; k < 20; k++, a1 += 6) {
            m.l(a1, m.l(a0 + 0x2e * k));
            m.w(a1 + 4, m.w(a0 + 0x2e * k + 4));
        }
        int shift = (x & 0xf) << 12;
        m.customL(0x44, 0xffff0000);
        m.custom(0x42, shift);
        m.custom(0x40, shift | 0xcc0);
        m.customL(0x62, 0);
        m.customL(0x4c, h2 + 0x45c6);
        m.customL(0x50, h2 + 0x454e);
        m.custom(0x58, 0x503);
        if (blitZero()) return;
        if (m.w(h0 + 0x1c8) != 0) return;
        m.w(h0 + 0x660, -1);
        if (m.w(h0 + 0x1da) != 0) return;
        m.w(h0 + 0x664, m.w(h0 + 0x664) - 1);
        if (m.w(h0 + 0x664) >= 0) return;
        m.w(h0 + 0x668, 2);
    }

    /**
     * {@code h0_ce8} : un tir du joueur (affiché) dont le point de la carte du décor ({@code h1_2800})
     * est plein repart de sa position de départ (+$18, +$1a).
     */
    void shotsHitScenery() {
        int d6 = ((m.uw(h0 + 0x1ae) >>> 4) << 1) & 0xffff;
        int a0 = h0 + (m.w(h0 + 0x65c) == 4 ? 0x1acc : 0x1af0);
        do {
            int a1 = m.l(a0);
            a0 += 4;
            int a2 = m.l(a1 + 8);
            if (m.l(a2 + 0x12) == 0) continue;
            short d7 = (short) ((m.w(a2 + 0x1e) & ~1) + m.w(a1 + 0x28) + d6);
            if (m.w(h1 + 0x2800 + d7) == 0) continue;
            m.w(a1, m.w(a1 + 0x18));
            m.w(a1 + 4, m.w(a1 + 0x1a));
        } while (m.l(a0) != 0);
    }

    /**
     * {@code h0_16b9c} : attentes Copper du dégradé ({@code h2_278a6}, 61 lignes de 8 octets) : la
     * première ligne remonte avec le défilement vertical ({@code h0_1c0} / $5c), écarts {@code h0_16bdc}.
     */
    void gradientWaits() {
        int d1 = m.uw(h0 + 0x16b4e) - (divu(m.l(h0 + 0x1c0), 0x5c) & 0xffff);
        int a0 = h0 + 0x16bdc, a1 = h2 + 0x278a6;
        for (int i = 0; i < 0x3d; i++, a1 += 8, a0 += 4) {
            m.w(a1, (d1 << 8) | 1);
            d1 += m.w(a0);
        }
    }''',
}


def method_span(s, sig):
    i = s.find(sig)
    if i < 0 or s.find(sig, i + 1) >= 0:
        sys.exit(f'méthode à revoir : {sig}')
    start = s.rfind('\n', 0, i) + 1
    # commentaire javadoc juste au-dessus
    prev = s.rfind('\n', 0, start - 1) + 1
    while s[prev:start].strip().startswith(('*', '/**')):
        start = prev
        prev = s.rfind('\n', 0, start - 1) + 1
    j = s.index('{', i)
    depth = 0
    while True:
        depth += {'{': 1, '}': -1}.get(s[j], 0)
        j += 1
        if depth == 0:
            return start, j


p = sys.argv[1]
s = open(p, encoding='utf-8', newline='').read()
nl = '\r\n' if '\r\n' in s else '\n'
for old, new in FIXES:
    old, new = old.replace('\n', nl), new.replace('\n', nl)
    n = s.count(old)
    if n != 1:
        sys.exit(f'correction à revoir ({n} occurrences) : {old[:80]}')
    s = s.replace(old, new)
for sig, body in METHODS.items():
    a, b = method_span(s, sig)
    s = s[:a] + body.strip('\n').replace('\n', nl) + s[b:]
# Traductions propres au niveau 2 écrites à la main : tools/portage/niveau2/*.java (membres de la classe,
# indentés de 4). Une ligne « //@objet 0x8acc -> rampe(obj); » (ou @init, @coup, @apparition, @appel)
# ajoute ce cas à l'aiguillage correspondant ; le reste du fichier est inséré avant la fin de la classe.
ANCHORS = {
    'objet': 'case 0x5918 -> enemyShot(obj);',
    'init': 'case 0x598c -> aimShot(obj);',
    'coup': 'case 0x4e68 -> pickUp(obj, shot);',
    'apparition': 'case 0, 29, 30, 31, 32, 33, 34, 35 -> { }',
    'appel': 'case 0xcd12 -> endOfLevelGraphics();',
}
cases = {k: [] for k in ANCHORS}
parts = []
for f in sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau2', '*.java'))):
    t = open(f, encoding='utf-8').read().replace('\r\n', '\n')
    for kind, case in re.findall(r'^\s*//@(\w+)\s+(.*?)\s*$', t, re.M):
        if kind not in cases:
            sys.exit(f'{f} : aiguillage inconnu @{kind}')
        cases[kind].append(case)
    parts.append(t.strip('\n'))
for kind, anchor in ANCHORS.items():
    if not cases[kind]:
        continue
    i = s.find(anchor)
    if i < 0 or s.find(anchor, i + 1) >= 0:
        sys.exit(f'repère à revoir : {anchor}')
    line = s.rfind('\n', 0, i) + 1
    indent = s[line:i]
    s = s[:line] + ''.join(f'{indent}case {c}{nl}' for c in cases[kind]) + s[line:]
if parts:
    end = s.rstrip().rfind('}')
    s = s[:end] + nl + (nl + nl).join(parts).replace('\n', nl) + nl + s[end:]
open(p, 'w', encoding='utf-8', newline='').write(s)
print(len(FIXES), 'corrections,', len(METHODS), 'méthodes remplacées,', len(parts), 'fichiers du niveau 2,',
      sum(map(len, cases.values())), 'cas')
