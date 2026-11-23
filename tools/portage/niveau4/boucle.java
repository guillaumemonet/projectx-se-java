    // ------------------------------------------------------------------ niveau 4 : boucle principale, eau

    /**
     * {@code h0_b0c} : ligne d'eau : hauteur de base {@code h0_b08} plus la vague (table {@code h0_b78},
     * mot négatif = reboucler), moins le défilement vertical ($2e octets par ligne) ; elle place deux
     * attentes de la liste Copper ({@code h2_23776}, {@code h2_237fa}) et la ligne {@code h0_b72}.
     */
    void waterLine() {
        int d7 = m.l(h0 + 0xb08);
        m.l(h0 + 0xb74, m.l(h0 + 0xb74) + 2);
        int a0 = m.l(h0 + 0xb74);
        if (m.w(a0) < 0) { a0 = h0 + 0xb78; m.l(h0 + 0xb74, a0); }
        int d0 = m.uw(a0);
        int d2 = d0;
        int q = (short) divu(m.l(h0 + 0x2ac), 0x2e);
        d0 = (d0 - q + d7) & 0xffff;
        d2 = (d2 + d7 - 0x1a) & 0xffff;
        m.w(h0 + 0xb72, d2);
        int v = ((d0 & 0xff) << 24) | 0x71fffe;
        m.l(h2 + 0x23776, v);
        m.l(h2 + 0x237fa, v + 0x1000000);
    }

    /**
     * {@code h0_c76} : le vaisseau entre dans l'eau ou en sort (bas du vaisseau contre {@code h0_b72}) :
     * gerbe ({@code h0_8dae}) à sa position et bruit $a, sauf en mort ou pendant la protection.
     */
    void splashCheck() {
        short d0 = (short) (m.w(h0 + 0x6fc) + 0x14);
        m.w(h0 + 0xd18, m.w(h0 + 0xd16));
        m.w(h0 + 0xd16, (short) (d0 - m.w(h0 + 0xb72)) >= 0 ? 1 : 0);
        if (m.w(h0 + 0xd16) == m.w(h0 + 0xd18)) return;
        if (m.w(h0 + 0x712) == 0) return;
        if (m.w(h0 + 0x6fda) != 0) return;
        int a0 = m.l(h0 + 0x8dae);
        m.l(m.l(a0 + 0x1e) + 0x2a, h0 + 0xf0c4);
        m.w(a0 + 0x46, 0xb);
        m.w(a0 + 0x1a, m.w(h0 + 0x6f6) + 4);
        m.w(a0 + 0x1c, m.w(h0 + 0xb72) - 4);
        if (m.w(h0 + 0x712) < 0) return;
        sound(0xa, 0);
    }

    /** VBL du niveau 4 ({@code h2_1ba}) : l'eau monte d'un pas toutes les 4 trames jusqu'à $58, si {@code h0_2be}. */
    void waterRise() {
        if (m.w(h0 + 0x2be) == 0 || m.w(h0 + 0x284) == 0) return;
        m.w(h0 + 0x2bc, m.w(h0 + 0x2bc) + 1);
        if ((short) (m.w(h0 + 0x2bc) - 4) < 0) return;
        m.w(h0 + 0x2bc, 0);
        if (m.l(h0 + 0xb08) - 0x58 < 0) return;
        m.l(h0 + 0xb08, m.l(h0 + 0xb08) - 1);
    }

    //@appel 0xa7b2 -> endOfLevel4();
    //@appel 0xa7c4 -> endOfLevelGraphics();

    /**
     * {@code h0_a7b2} (appel différé de la fin du niveau 4) : vaisseau arrêté, défilement coupé le temps de
     * décompresser les nouvelles images et de refaire le plan de masque ({@code h0_a7c4}), puis repris.
     */
    void endOfLevel4() {
        m.w(h0 + 0x70e, 0);
        m.w(h0 + 0x712, 0);
        m.w(h0 + 0x284, 0);
        unpack(h0 + 0x22398, h3 + 0x6c22);
        buildMask();
        frameWait.accept(9);                                             // durée sur le 68000 : 9 trames
        m.w(h0 + 0x2f0, 1);
        m.w(h0 + 0x284, 1);
    }
