    // ------------------------------------------------------------------ niveau 2 : codes d'apparition

    //@apparition 1 -> { m.w(h0 + MAX_OBJECTS, 3); m.w(h0 + 0x6540, ~m.w(h0 + 0x6540)); create(spawnX(), spawnY(), h0 + (m.w(h0 + 0x6540) != 0 ? 0x70b4 : 0x7042), 0); }
    //@apparition 2 -> column2();
    //@apparition 3 -> { m.w(h0 + MAX_OBJECTS, 0x10); create(m.w(h0 + 0x668e), 0xce, h0 + 0x7198, 0); }
    //@apparition 4 -> m.w(h0 + 0x668e, spawnX() + 0x90);
    //@apparition 5 -> { m.w(h0 + MAX_OBJECTS, 0x10); create((short) (spawnX() - 0x20), spawnY(), h0 + 0x720a, 0); }
    //@apparition 6 -> snake();
    //@apparition 7 -> { m.w(h0 + MAX_OBJECTS, 8); create((short) (spawnX() - 8), (short) (spawnY() - 6), h0 + 0x7528, 0); }
    //@apparition 8 -> { threeAt(0x760c, 0x767e, 0x76f0); m.l(h0 + 0x92ae, h0 + 0x92b2); }
    //@apparition 9 -> m.w(h0 + 0x6878, spawnX() + 0xc0);
    //@apparition 10 -> { m.w(h0 + MAX_OBJECTS, 8); create(m.w(h0 + 0x68b2), 0xe4, h0 + 0x78b8, 0); }
    //@apparition 11 -> m.w(h0 + 0x68b2, spawnX() + 0x60);
    //@apparition 12 -> { m.w(h0 + MAX_OBJECTS, 0x10); create(spawnX(), spawnY(), h0 + 0x792a, 0); }
    //@apparition 13 -> { m.w(h0 + MAX_OBJECTS, 8); create((short) (spawnX() - 0x1b0), spawnY(), h0 + 0x799c, 0); }
    //@apparition 14 -> { if (m.w(h0 + 0xa90) != 0) return; m.w(h0 + MAX_OBJECTS, 0xb); create(spawnX(), spawnY(), h0 + 0x7b64, 0); }
    //@apparition 15 -> create(spawnX(), spawnY(), h0 + 0x7bd6, 0);
    //@apparition 16 -> { m.w(h0 + 0x6a66, spawnX() + 0xa0); m.w(h0 + 0x6a68, spawnY()); }
    //@apparition 17 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(m.w(h0 + 0x6a66), m.w(h0 + 0x6a68), h0 + 0x7c48, 0); }
    //@apparition 18 -> { m.w(h0 + 0x69a2, spawnX()); m.w(h0 + 0x69a4, spawnY()); m.w(h0 + 0x69a2, m.w(h0 + 0x69a2) - 4); m.w(h0 + 0x69a4, m.w(h0 + 0x69a4) - 5); }
    //@apparition 19 -> threeSparks();
    //@apparition 20 -> craneArrives();
    //@apparition 21 -> { short d0 = (short) (spawnX() - 0x32); m.w(h0 + 0x6b6c, d0); m.w(h0 + 0xa730, d0 + 0x5c); m.w(h0 + 0xa732, 0xdc); }
    //@apparition 22 -> { m.w(h0 + 0x6bd6, 0); m.w(h0 + MAX_OBJECTS, 0xd); create(spawnX(), spawnY(), h0 + 0x7fd8, 0); }
    //@apparition 23 -> { if (enemiesRemain()) return; m.w(h0 + 0x6bd6, 0); m.w(h0 + MAX_OBJECTS, 0xd); create(spawnX(), spawnY(), h0 + 0x7fd8, 0); }
    //@apparition 24 -> threeAt(0x7762, 0x77d4, 0x7846);
    //@apparition 25 -> { m.w(h0 + MAX_OBJECTS, 8); create(spawnX(), spawnY(), h0 + 0x80bc, 0); create(spawnX(), spawnY(), h0 + 0x812e, 0); }
    //@apparition 26 -> killAll();
    //@apparition 27 -> bossArrives2();
    //@apparition 28 -> { m.l(h0 + 0xbf32, m.l(h0 + 0x6d4c)); m.l(h0 + 0xbf2e, m.l(h0 + 0x6d50)); }
    //@apparition 36 -> { if (m.w(h0 + 0xa72a) != 0) return; m.w(h0 + MAX_OBJECTS, 0xb); create(spawnX(), spawnY(), h0 + 0x7b64, 0); }
    //@apparition 37 -> m.w(h0 + 0x6bd6, 1);
    //@apparition 38 -> geyser();
    //@apparition 39 -> { m.w(h0 + 0x577e, -1); nextWave(); }
    //@apparition 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> { m.w(h0 + 0x577e, code - 37); nextWave(); }
    //@apparition 54 -> sound(0x2c, 2);
    //@apparition 55 -> sound(0x28, 2);
    //@apparition 56, 58 -> m.w(h0 + 0x6ea4, 1);
    //@apparition 57 -> weaponVoice();
    //@apparition 59 -> m.w(h0 + 0x1fa, 0);
    //@apparition 60 -> { m.w(h0 + 0x67c, m.w(h0 + 0x1b2) - 0x190); m.l(h0 + 0x58a2, 0); }
    //@apparition 61 -> toggleAlt();
    //@apparition 62 -> { if (m.w(h0 + 0xa72a) != 0) m.w(h0 + 0x1a8, 0); }
    //@apparition 63 -> m.w(h0 + 0x1a8, 0);

    /**
     * a5 laissé par le code précédent à l'entrée de la routine (les codes d'apparition s'en servent) :
     * fourni par l'oracle dans les tests ; en jeu, l'objet créé en dernier.
     */
    public int entryA5;

    short spawnX() { return m.w(h0 + 0x1b6); }

    short spawnY() { return m.w(h0 + 0x1b8); }

    /** Crée et note l'objet comme le ferait a5 (inchangé si la création échoue). */
    int createA5(int x, int y, int def) {
        int obj = create(x, y, def, 0);
        if (obj >= 0) entryA5 = obj;
        return obj;
    }

    /**
     * {@code h0_6574} : quatre méduses l'une sous l'autre ({@code h0_7126}), vitesses tirées de
     * {@code h0_6646} ou {@code h0_664e} en alternance. Bogue d'origine : le premier appel saute la
     * création et écrit la vitesse dans l'objet laissé en a5.
     */
    void column2() {
        m.w(h0 + MAX_OBJECTS, 0xd);
        m.l(h0 + 0x6642, h0 + 0x6646);
        m.w(h0 + 0x6640, ~m.w(h0 + 0x6640));
        if (m.w(h0 + 0x6640) != 0) m.l(h0 + 0x6642, h0 + 0x664e);
        nextSpeed(spawnX(), entryA5);
        for (int dy : new int[]{0x1a, 0x34, 0x4e}) {
            int obj = createA5(spawnX(), (short) (spawnY() + dy), h0 + 0x7126);
            nextSpeed(obj, obj);
        }
    }

    /** {@code h0_6628} : si d0 ≥ 0, vx de l'objet a5 = vitesse suivante de la table. */
    private void nextSpeed(int d0, int a5) {
        if ((short) d0 < 0) return;
        int a2 = m.l(h0 + 0x6642);
        m.l(h0 + 0x6642, a2 + 2);
        m.w(a5 + 0x12, m.w(a2));
    }

    /** {@code h0_66ba} : le serpent : tête, sept anneaux et queue, en file à gauche de l'écran. */
    void snake() {
        m.w(h0 + MAX_OBJECTS, 0xe);
        create((short) (scrollX() - 0x46), spawnY(), h0 + 0x72ee, 0);
        create((short) (scrollX() - 0x55), 0x38, h0 + 0x7360, 0);
        for (int d : new int[]{0x6a, 0x7f, 0x94, 0xa9, 0xbe}) create((short) (scrollX() - d), 0x38, h0 + 0x73d2, 0);
        create((short) (scrollX() - 0xe6), 0x38, h0 + 0x7444, 0);
    }

    /** {@code h0_67e6} / {@code h0_6bd8} : trois objets côte à côte en ({@code h0_6878} − $2a·k, $a0). */
    void threeAt(int a, int b, int c) {
        int k = 0;
        for (int def : new int[]{a, b, c}) {
            m.w(h0 + MAX_OBJECTS, 0x10);
            create((short) (m.w(h0 + 0x6878) - k), 0xa0, h0 + def, 0);
            k += 0x2a;
        }
    }

    /** {@code h0_692e} : trois étincelles autour de ({@code h0_69a2}, {@code h0_69a4}). */
    void threeSparks() {
        m.w(h0 + MAX_OBJECTS, 0xd);
        create(m.w(h0 + 0x69a2), (short) (m.w(h0 + 0x69a4) - 2), h0 + 0x7a0e, 0);
        create((short) (m.w(h0 + 0x69a2) + 6), m.w(h0 + 0x69a4), h0 + 0x7a80, 0);
        create((short) (m.w(h0 + 0x69a2) + 0xc), (short) (m.w(h0 + 0x69a4) - 2), h0 + 0x7af2, 0);
    }

    /**
     * {@code h0_6a6a} : la grue ({@code h0_7cba}) et quatre maillons de sa chaîne ({@code h0_a73c}…).
     * Bogue d'origine : le cinquième maillon n'est pas créé, {@code h0_a74c} reçoit le quatrième.
     */
    void craneArrives() {
        m.w(h0 + MAX_OBJECTS, 0xd);
        createA5(m.w(h0 + 0x6b6c), 0x1c, h0 + 0x7cba);
        m.w(h0 + 0xa72a, 1);
        int slot = 0xa73c;
        for (int def : new int[]{0x7d2c, 0x7d9e, 0x7e10, 0x7e82}) {
            createA5(m.w(h0 + 0xa730), m.w(h0 + 0xa732), h0 + def);
            m.l(h0 + slot, entryA5);
            slot += 4;
        }
        m.l(h0 + 0xa74c, entryA5);
    }

    /** {@code h0_4ea0} : chaque objet reçoit un coup mortel (vie 1, tir {@code h0_d4ce}). */
    void killAll() {
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj == 0) continue;
            m.w(obj + 0x10, 1);
            hit(m.l(obj + 8), obj, h0 + 0xd4ce, 0);
        }
    }

    /** {@code h0_6c9a} : arrivée du boss du niveau 2 : musique, décor, trois parties ({@code h0_bf3e}…). */
    void bossArrives2() {
        m.w(h0 + 0x3134, 0x1d);
        m.b(h0 + 0x3136, 0);
        m.w(h0 + 0xcd88, 1);
        m.w(h0 + 0xe3c, 0);
        toggleCopperPart();
        m.l(h0 + 0x1f6, h0 + 0xcd12);
        m.w(h0 + MAX_OBJECTS, 0xc);
        int slot = 0xbf3e;
        for (int def : new int[]{0x8284, 0x82f6, 0x8368}) {
            createA5(spawnX(), 0x50, h0 + def);
            m.l(h0 + slot, entryA5);
            slot += 4;
        }
    }

    /** {@code h0_6d54} : une fois sur trois environ, un geyser ({@code h0_8212}) et son annonce. */
    void geyser() {
        if (m.w(h0 + 0xa90) != 0) return;
        if ((short) (random(0x14) - 8) < 0) return;
        if (createA5(spawnX(), spawnY(), h0 + 0x8212) < 0) return;
        speakNow(h0 + 0x386e);
    }

    // ------------------------------------------------------------------ niveau 2 : démarrage

    /**
     * {@code h0_16b50} : liste Copper du dégradé ({@code h2_278a6}) : 61 lignes (attente, couleur $1b4 =
     * valeur de {@code h0_16bda}), puis les attentes recalées ({@link #gradientWaits}).
     */
    void gradientInit() {
        int d1 = m.uw(h0 + 0x16b4e) - (divu(m.l(h0 + 0x1c0), 0x5c) & 0xffff);
        int a0 = h0 + 0x16bda, a1 = h2 + 0x278a6;
        for (int i = 0; i < 0x3d; i++, a1 += 8, a0 += 4) {
            m.w(a1, (d1 << 8) | 1);
            m.w(a1 + 2, 0xff00);
            m.w(a1 + 4, 0x1b4);
            m.w(a1 + 6, m.w(a0));
            d1 += m.w(a0 + 2);
        }
        gradientWaits();
    }
