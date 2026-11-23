    // ------------------------------------------------------------------ niveau 5 : boucle principale

    /**
     * {@code h0_b0e} : bandes de la liste Copper : quatre attentes ({@code h2_1b6a2}…) à partir de la ligne
     * $62 moins le défilement vertical ($2e octets par ligne), et deux couleurs qui défilent dans la table
     * {@code h0_bb2} (pointeurs {@code h0_baa} et {@code h0_bae}, mot $ffff = reboucler).
     */
    void copperBands() {
        int q = (short) divu(m.l(h0 + 0x2ac), 0x2e);
        int d0 = ((0x62 - q) & 0xffff) << 24;
        d0 |= 0x1ff00;                                                   // attente : ligne, masque $ff00
        m.l(h2 + 0x1b6a2, d0);
        d0 += 0x14000000;
        m.l(h2 + 0x1b6aa, d0);
        d0 += 0x51000000;
        m.l(h2 + 0x1b6b2, d0);
        d0 += 0x10000000;
        m.l(h2 + 0x1b6ba, d0);
        int a0 = bandColour(0xbaa);
        m.w(h2 + 0x1b6a8, m.w(a0));
        m.w(h2 + 0x1b6c0, m.w(a0));
        a0 = bandColour(0xbae);
        m.w(h2 + 0x1b6b0, m.w(a0));
        m.w(h2 + 0x1b6b8, m.w(a0));
    }

    private int bandColour(int ptr) {
        m.l(h0 + ptr, m.l(h0 + ptr) + 2);
        int a0 = m.l(h0 + ptr);
        if (m.w(a0) == -1) { a0 = h0 + 0xbb2; m.l(h0 + ptr, a0); }
        return a0;
    }

    //@appel 0xa95a -> endOfLevel5();

    /** {@code h0_a95a} (appel différé, arrivée du boss) : nouvelles images décompressées, masque refait, tir rendu possible. */
    void endOfLevel5() {
        unpack(h0 + 0x23b10, h3 + 0x6c22);
        buildMask();
        frameWait.accept(5);                                             // durée sur le 68000 : 5 trames
        m.w(h0 + 0x2e6, 1);
    }
