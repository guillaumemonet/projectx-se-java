    // ------------------------------------------------------------------ niveau 5 : apparitions

    /** {@code h0_665a} : répartiteur des codes d'apparition de la carte du niveau 5 (table {@code h0_67ba}). */
    void spawn5(int code) {
        short x = spawnX(), y = spawnY();
        switch (code) {
            case 0, 54, 55, 58 -> { }                                       // rts
            case 1 -> rowOfFour(0x7f7e, 0x712a);
            case 2 -> rowOfFour(0x7fbe, 0x71ac);
            case 3 -> rowOfFour(0x7ff8, 0x722e);
            case 4 -> { m.w(h0 + 0x6b22, 0); m.w(h0 + MAX_OBJECTS, 0xd); m.w(h0 + 0x6ae4, 0); create(x, y, h0 + 0x72b0, h0 + 0xef36); }
            case 5 -> m.w(h0 + 0x6ae4, 1);
            case 6 -> {
                if (m.w(h0 + 0x6b22) == 0) {
                    if (screenBusy()) return;                               // h0_5152 : retour à l'appelant
                    m.w(h0 + 0x6b22, 1);
                }
                m.w(h0 + MAX_OBJECTS, 7);
                create(x, y, h0 + 0x7436, 0);
            }
            case 7 -> { m.w(h0 + MAX_OBJECTS, 5); create(x, y, h0 + 0x753a, h0 + 0xef4a); }
            case 8 -> { m.w(h0 + MAX_OBJECTS, 0xe); create(x, y, h0 + 0x763e, 0); create(spawnX(), spawnY(), h0 + 0x76c0, 0); }
            case 9 -> { m.w(h0 + 0x6b22, 0); m.w(h0 + MAX_OBJECTS, 0xd); m.w(h0 + 0x6ae4, 0); create(x, y, h0 + 0x7332, h0 + 0xef36); }
            case 10 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(x, y, h0 + 0x7742, h0 + 0xef5e); }
            case 11 -> { m.w(h0 + MAX_OBJECTS, 0xd); create((short) (x - 0x20), y, h0 + 0x77c4, 0); }
            case 12 -> { m.w(h0 + MAX_OBJECTS, 0xb); create(x, y, h0 + 0x78c8, 0); }
            case 13 -> {
                m.w(h0 + MAX_OBJECTS, 0xd);
                m.l(h0 + 0x8fb8, h0 + 0x8fbc);
                m.w(h0 + 0x8fb4, x + 0x60);
                m.w(h0 + 0x8fb6, y + 0x60);
                for (int k = 0; k < 10; k++) create(spawnX(), spawnY(), h0 + (k == 5 ? 0x79cc : 0x794a), 0);
            }
            case 14 -> m.w(h0 + 0x6d76, x + 0x20);
            case 15 -> {                                                    // h0_6d78 : objets actifs retirés
                for (int i = 0; i < 16; i++) {
                    int obj = m.l(h0 + SLOTS + 4 * i);
                    if (obj != 0 && m.w(obj + 0x4e) == 0) remove(obj);
                }
            }
            case 16 -> { m.w(h0 + MAX_OBJECTS, 0xc); create(x, y, h0 + 0x74b8, 0); }
            case 17 -> m.w(h0 + 0x6e02, x + 0x90);
            case 18 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(m.w(h0 + 0x6e02), y, h0 + 0x7a4e, 0); }
            case 19 -> bossArrives5();
            case 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38 -> { }
            case 39 -> { m.w(h0 + 0x5a4e, -1); nextWave(); }
            case 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> { m.w(h0 + 0x5a4e, code - 37); nextWave(); }
            case 56 -> sound(0x2e, 2);
            case 57 -> weaponVoice();
            case 59 -> m.w(h0 + 0x2e6, 0);
            case 60 -> { m.w(h0 + 0x768, m.w(h0 + 0x29e) - 0x190); m.l(h0 + 0x5b72, 0); }
            case 61 -> m.w(h0 + 0x2d6, ~m.w(h0 + 0x2d6));
            case 62, 63 -> m.w(h0 + 0x294, 0);
            default -> throw new Untranslated("code d'apparition " + code + " (niveau 5)");
        }
    }

    /** Quatre objets {@code def} en (x, x + $18, x + $30, x + $48) ; {@code counter} (long) remis à zéro. */
    void rowOfFour(int counter, int def) {
        m.w(h0 + MAX_OBJECTS, 0xc);
        m.l(h0 + counter, 0);
        for (int dx = 0; dx < 0x60; dx += 0x18) create((short) (spawnX() + dx), spawnY(), h0 + def, 0);
    }

    /** {@code h0_5152} : un objet actif (état &lt; 1) dans les 15 premiers emplacements. */
    boolean screenBusy() {
        for (int i = 0; i < 15; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0 && m.w(obj + 0x4e) < 1) return true;
        }
        return false;
    }

    /** {@code h0_6e04} : arrivée du boss du niveau 5 : musique, liste Copper, boss ({@code h0_7ad0}). */
    void bossArrives5() {
        m.w(h0 + 0x335a, 0x1d);
        m.b(h0 + 0x335c, 0);
        m.w(h0 + 0xfb0, 0);
        toggleCopperPart();
        m.w(h0 + 0x6e56, 1);
        m.l(h0 + 0x2e2, h0 + 0xa95a);
        m.w(h0 + MAX_OBJECTS, 5);
        create(spawnX(), 0x30, h0 + 0x7ad0, 0);
    }

    //@objet 0x52b2 -> shadow(obj);

    /**
     * {@code h0_52b2} : objet rattaché (créé par {@code h0_5190} avec a1 = image) : suit son parent (+$2e) ;
     * retiré quand le parent meurt (état &lt; 0) ou n'a plus d'emplacement.
     */
    void shadow(int obj) {
        int parent = m.l(obj + 0x2e);
        m.l(m.l(obj + 0x1e), m.l(parent + 0x1a));
        if (m.w(parent + 0x4e) < 0 || m.l(parent + 0x26) == 0) remove(obj);
    }
