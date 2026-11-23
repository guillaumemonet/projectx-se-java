    // ------------------------------------------------------------------ niveau 3 : boucle principale

    /**
     * {@code h0_9ee} : tremblement de l'écran : tant que le compte à rebours {@code h0_1a4} n'est pas
     * négatif, le début de la fenêtre d'affichage (liste Copper {@code h2_23b24}) alterne d'une trame à
     * l'autre entre deux hauteurs.
     */
    void screenShake() {
        m.l(h0 + 0x1a4, m.l(h0 + 0x1a4) - 1);
        if (m.l(h0 + 0x1a4) < 0) return;
        m.l(h2 + 0x23b24, 0x8e1c79);
        m.w(h0 + 0x1a2, ~m.w(h0 + 0x1a2));
        if (m.w(h0 + 0x1a2) == 0) return;
        m.l(h2 + 0x23b24, 0x8e2079);
    }
    //@appel 0xaeea -> endOfLevelGraphics();
