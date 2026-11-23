    // ------------------------------------------------------------------ niveau 3 : ennemis

    //@coup 0x8566 -> rockHit(obj, shot);
    //@coup 0x85b6 -> nestHit(obj);
    //@coup 0x85f6 -> volcanoHit(obj, shot);
    //@coup 0x87c8 -> machineHit(obj, shot);
    //@coup 0x8830 -> bossHit3(obj, shot);
    //@init 0x89f8 -> waverInit(obj);
    //@objet 0x8a62 -> waver(obj);
    //@init 0x8b02 -> { picture(obj, 0xf332); fallerInit(obj, -0x40, 0x40, true); }
    //@init 0x8b58 -> { picture(obj, 0xf33e); fallerInit(obj, -0x44, 0x44, false); }
    //@objet 0x8b9c -> faller(obj);
    //@init 0x8c1a -> { picture(obj, 0xf34a); m.w(obj + 0x46, 0); m.w(h0 + 0x8c42, ~m.w(h0 + 0x8c42)); if (m.w(h0 + 0x8c42) != 0) return; m.w(obj + 0x46, -0x20); m.w(obj + 0x48, 0); }
    //@objet 0x8c44, 0x8cc0 -> climber(obj);
    //@init 0x8ca8 -> { picture(obj, 0xf34a); m.w(obj + 0x46, 0); m.w(obj + 0x48, 0); }
    //@init 0x8d24 -> lavaBallInit(obj);
    //@objet 0x8dc0 -> lavaBall(obj);
    //@init 0x8e80 -> { picture(obj, 0xf52e); m.l(obj + 0x42, h0 + 0x8ac4); m.l(obj + 0x3e, h0 + 0x8ac4); m.w(obj + 0x46, m.w(obj + 0x1c)); m.w(obj + 0x48, 0xe); m.w(h0 + 0x8ebc, ~m.w(h0 + 0x8ebc)); if (m.w(h0 + 0x8ebc) != 0) m.l(obj + 0x3e, m.l(obj + 0x3e) + 0x1e); }
    //@objet 0x8ebe -> { m.l(obj + 0x3e, m.l(obj + 0x3e) + 2); int a1 = m.l(obj + 0x3e); if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); } m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1)); leaveOrShow(obj, -0x20); }
    //@init 0x8efc -> { picture(obj, 0xf56a); m.w(obj + 0x1c, 0x80); m.w(h0 + 0x8f34, m.w(h0 + 0x8f34) + 1); if ((short) (m.w(h0 + 0x8f34) - 2) >= 0) m.w(h0 + 0x8f34, -1); m.w(obj + 0x14, m.w(h0 + 0x8f34)); m.w(obj + 0x48, 0); }
    //@objet 0x8f36 -> swayer(obj);
    //@init 0x8f8e -> sparkInit3(obj);
    //@objet 0x8ffc -> spark3(obj);
    //@init 0x90b8 -> { picture(obj, 0xf63a); m.w(obj + 0x1c, 0x130); }
    //@objet 0x90cc -> { move2(obj); m.w(obj + 0x14, m.w(obj + 0x14) + 1); if ((short) (m.w(obj + 0x14) + 6) >= 0) m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xf646); leaveOrShow(obj, -0x20); }
    //@init 0x9112 -> nestInit(obj);
    //@objet 0x9164 -> nest(obj);
    //@init 0x924e -> { picture(obj, 0xf75e); m.w(obj + 0x46, 6); }
    //@objet 0x9270 -> nestDoor(obj);
    //@init 0x92de -> wormInit(obj);
    //@objet 0x9368 -> worm(obj);
    //@init 0x9494 -> { m.l(obj + 0x3e, h0 + 0x9512); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x14); m.l(obj + 0x42, h0 + 0x9512); picture(obj, 0xf34a); m.w(obj + 0x46, 0); }
    //@init 0x94a4 -> { m.l(obj + 0x3e, h0 + 0x9562); m.l(obj + 0x42, h0 + 0x9512); picture(obj, 0xf34a); m.w(obj + 0x46, 0); }
    //@objet 0x94c8 -> { move(obj); m.l(obj + 0x3e, m.l(obj + 0x3e) + 2); int a1 = m.l(obj + 0x3e); if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); } m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1) + 0x20); leaveOrShow(obj, -0x20); }
    //@init 0x95b8 -> geyserJetInit(obj);
    //@objet 0x9666 -> { move2(obj); if (m.w(obj + 0x1c) < 0) { remove(obj); return; } leaveOrShow(obj, -0x10); }
    //@init 0x969c -> { picture(obj, 0xf6de); m.w(obj + 0x48, 0x14); m.l(obj + 0x42, h0 + 0x8ac4); m.l(obj + 0x3e, h0 + 0x8ac4); m.w(obj + 0x46, m.w(obj + 0x1c)); m.w(obj + 0x46, m.w(obj + 0x46) - 0x40); }
    //@objet 0x96cc -> mine(obj);
    //@init 0x97b6 -> picture(obj, 0xf702);
    //@objet 0x97c4 -> { m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14)); if ((short) (m.w(obj + 0x1c) - 0x130) >= 0) { remove(obj); return; } if (rockAt(obj, 0x10, 0x10)) { fragmentHits(obj); return; } show(obj); }
    //@init 0x981a -> picture(obj, 0xf6ea);
    //@objet 0x9828 -> { m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14)); if (m.w(obj + 0x1c) < 0) { remove(obj); return; } if (rockAt(obj, 0x10, -0x10)) { fragmentHits(obj); return; } show(obj); }
    //@init 0x987c -> picture(obj, 0xf70e);
    //@objet 0x988a -> { move(obj); if (pastLeft(obj, -0x10)) { remove(obj); return; } if (rockAt(obj, 0x10, 0x10)) { fragmentHits(obj); return; } show(obj); }
    //@init 0x98e6 -> picture(obj, 0xf6f6);
    //@objet 0x98f4 -> { move(obj); if ((short) ((short) (scrollX() + 0x150) - m.w(obj + 0x1a)) < 0) { remove(obj); return; } if (rockAt(obj, 0x10, -0x10)) { fragmentHits(obj); return; } show(obj); }
    //@init 0x9974 -> { m.l(obj + 0x3e, h0 + 0x9512); m.l(obj + 0x42, h0 + 0x9512); picture(obj, 0xf37e); m.w(obj + 0x46, 0); }
    //@init 0x9984 -> { m.l(obj + 0x3e, h0 + 0x9562); m.l(obj + 0x42, h0 + 0x9512); picture(obj, 0xf3c2); m.w(obj + 0x46, 0); }
    //@objet 0x99aa -> { move(obj); m.l(obj + 0x3e, m.l(obj + 0x3e) + 2); int a1 = m.l(obj + 0x3e); if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); } m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1)); leaveOrShow(obj, -0x20); }
    //@init 0x99f0 -> { picture(obj, 0xf732); m.l(obj + 0x42, h0 + 0x9c90); m.l(obj + 0x3e, h0 + 0x9c90); m.w(obj + 0x12, m.w(obj + 0x1a)); m.w(obj + 0x14, m.w(obj + 0x1c)); m.w(obj + 0x46, 0x32); m.w(obj + 0x48, 0x1c2); }
    //@objet 0x9a26 -> machine(obj);
    //@init 0x9bae -> { picture(obj, 0xf746); m.w(obj + 0x46, 0x7d00); }
    //@objet 0x9bc2 -> machineLink(obj);
    //@init 0x9c46 -> { picture(obj, 0xf752); sound(0x17, 1); }
    //@objet 0x9c64 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); move(obj); leaveOrShow(obj, -0x10); }
    //@init 0x9e34 -> bossInit3(obj, 0xf776, 0x9fc2, 0xa1ee, 0xa280, 0x64);
    //@init 0x9e7e -> bossInit3b(obj);
    //@objet 0x9eca -> boss3(obj);
    //@init 0x9f88 -> { picture(obj, 0xf76a); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x20); }
    //@objet 0x9f9c -> { move(obj); leaveOrShow(obj, -0x60); }

    /** Rocher sous (x + dx, y + dy) : mot de la carte des collisions ({@code h1_2800}), x / 16. */
    boolean rockAt(int obj, int dx, int dy) {
        int a1 = h1 + 0x2800 + ((((m.uw(obj + 0x1a) + dx) & 0xffff) >>> 4) << 1);
        int row = (short) (m.w(obj + 0x1c) + dy);
        a1 += m.uw(h0 + 0xd02e + (short) (2 * row)) & 0xfffe;
        return m.w(a1) != 0;
    }

    /** {@code h0_9950} : éclat qui touche le décor en descendant : détruit. */
    void fragmentHits(int obj) {
        if (m.w(obj + 0x14) < 0) return;
        crash(obj, 0, 0);
    }

    /** {@code h0_8566} : coup sur un rocher : son entrée d'affichage clignote ; vie ordinaire. */
    void rockHit(int obj, int shot) {
        int a0 = m.l(obj + 0x1e);
        if ((short) (m.w(a0 + 0x1c) - 0x3e80) < 0) {
            m.w(a0 + 0x48, m.w(a0 + 0x48) - 1);
            if (m.w(a0 + 0x48) < 0) {
                m.w(a0 + 0x1c, 0);
                m.w(a0 + 0x48, 0xe);
            }
        }
        m.w(a0 + 4, -1);                                                 // h0_d2ce
        int p = m.l(obj + 0x50);
        if (p != 0) {
            m.w(m.l(p + 0x1e) + 4, -1);
            if ((short) (m.w(p + 0x1c) - 0x4074) < 0) m.w(obj + 0x10, 0x60);
        }
        simpleHit(obj, shot);
    }

    /** {@code h0_85b6} : coup sur le nid : il disparaît au bout de +$46 coups (sauf fin de niveau). */
    void nestHit(int obj) {
        if (m.w(h0 + 0x180) == 0) {
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            if (m.w(obj + 0x46) < 0) {
                m.w(h0 + 0x9262, 1);
                remove(obj);
                sound(0x14, 2);
                r0 = 0x14;                                               // d0, d2 laissés au test des boîtes
                r2 = 2;
                return;
            }
        }
        sound(0x10, 1);
        r0 = 0x10;
        r2 = 1;
    }

    /** {@code h0_85f6} : coup sur le volcan, seulement quand il est ouvert ({@code h0_9162}). */
    void volcanoHit(int obj, int shot) {
        if (m.w(h0 + 0x9162) == 0) return;
        sound(0x10, 0);
        picture(obj, 0xf6ca);
        r0 = m.w(shot + 0x14);                                           // d0 laissé au test des boîtes
        m.w(obj + 0x10, m.w(obj + 0x10) - r0);
        if (m.w(obj + 0x10) >= 0) return;
        throw new Untranslated("h0_8636");
    }

    /** {@code h0_87c8} : coup sur la machine : éclats ; détruite, ses cinq maillons tombent ({@code h0_9c1c}). */
    void machineHit(int obj, int shot) {
        flashWithParent(obj);
        if (debrisHitAt(obj, shot, 0, 0, 3) == 0) return;
        m.w(h0 + 0x9b4c, 0);                                             // h0_87fa
        m.w(h0 + 0x180, 1);
        for (int i = 0; i < 5; i++) {
            int o = m.l(h0 + 0x9b5e + 4 * i);
            m.w(o + 0x46, 2 * i);
            m.l(o, h0 + 0x9c1c);
        }
        r0 = 0;
        r1 = 10;
    }

    /** {@code h0_8830} : coup sur le boss : éclats ; les deux parties détruites, fin du niveau. */
    void bossHit3(int obj, int shot) {
        flashWithParent(obj);
        if (debrisHitAt(obj, shot, -0x10, 0x18, 3) == 0) return;
        m.w(h0 + 0x9ec8, m.w(h0 + 0x9ec8) - 1);
        if (m.w(h0 + 0x9ec8) != 0) return;
        m.l(h0 + 0x1ca, 0x64);
        m.w(h0 + 0x1d8, 0);
        m.l(h0 + 0x64e, m.l(h0 + 0x64e) + 0x1388);
    }

    /** {@code h0_89f8} : ondulant : hauteur et vitesse au hasard ; en haut de l'écran, il descend. */
    void waverInit(int obj) {
        picture(obj, 0xf2c6);
        m.w(obj + 0x1c, random(0x60) + 0x50);
        m.w(obj + 0x12, -(short) (random(5) + 4));
        m.l(obj + 0x42, h0 + 0x8ac4);
        m.l(obj + 0x3e, h0 + 0x8ac4);
        m.w(obj + 0x46, m.w(obj + 0x1c));
        m.w(obj + 0x48, 0);
        if ((short) (m.w(obj + 0x1c) - 0x80) >= 0) return;
        m.w(obj + 0x48, 0xfffc);
    }

    /** {@code h0_8a62} : ondulant : table de y ; passé le point {@code h0_676c}, sa ligne glisse de +$48. */
    void waver(int obj) {
        move(obj);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1));
        if ((short) (m.w(obj + 0x46) - 0x20) >= 0 && (short) (m.w(h0 + 0x676c) - m.w(obj + 0x1a)) >= 0)
            m.w(obj + 0x46, m.w(obj + 0x46) + m.w(obj + 0x48));
        leaveOrShow(obj, -0x30);
    }

    /** {@code h0_8b02} / {@code h0_8b58} : rocher qui tombe d'en haut, x au hasard ; un gros fait trembler l'écran. */
    void fallerInit(int obj, int y, int h, boolean big) {
        m.w(obj + 0x1c, y);
        short d0 = (short) -random(0x138);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d0);
        m.w(obj + 0x46, h);
        m.w(obj + 0x48, 0);
        if (big && (short) (d0 + 0x100) >= 0) return;
        if (big) m.l(h0 + 0x1a4, 0x19);
        sound(0xb, 1);
    }

    /** {@code h0_8b9c} : rocher qui tombe ; se brise sur le décor (sous lui, à +$46). */
    void faller(int obj) {
        m.w(obj + 0x48, ~m.w(obj + 0x48));
        if (m.w(obj + 0x48) != 0) m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        int a1 = h1 + 0x2800 + ((((m.uw(obj + 0x1a) + 0x10) & 0xffff) >>> 4) << 1);
        int row = (short) (m.w(obj + 0x1c) + m.w(obj + 0x46));
        a1 += m.w(h0 + 0xd02e + (short) (2 * row));
        if (m.u8(a1) != 0 || m.u8(a1 + 1) != 0) {
            crash(obj, -8, 0x1c);
            return;
        }
        show(obj);
    }

    /** {@code h0_8c44} / {@code h0_8cc0} : grimpeur : après le point {@code h0_6838} + $46, monte par à-coups. */
    void climber(int obj) {
        move(obj);
        short d0 = (short) (m.w(h0 + 0x6838) + m.w(obj + 0x46));
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) + 1);
            if ((short) (m.w(obj + 0x48) - 3) >= 0
                    && (m.w(obj + 0x46) != (short) 0xffe0 || (short) (m.w(obj + 0x48) - 5) >= 0)) {
                m.w(obj + 0x48, 0);
                m.w(obj + 0x14, m.w(obj + 0x14) - 1);
            }
            m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_8d24} : boule de lave : vitesse au hasard ; une sur six est grosse et fait trembler l'écran. */
    void lavaBallInit(int obj) {
        m.w(obj + 0x12, random(8) - 4);
        m.w(obj + 0x14, -(short) (random(0xa) + 0xa));
        int a1 = m.l(obj + 0x1e);
        m.w(obj + 0x48, 0);
        m.l(a1 + 0x2a, h0 + 0xf406);
        m.w(h0 + 0x8dbe, m.w(h0 + 0x8dbe) + 1);
        if ((short) (m.w(h0 + 0x8dbe) - 6) >= 0) {
            m.w(h0 + 0x8dbe, 0);
            m.l(a1 + 0x2a, h0 + 0xf49a);
            m.l(h0 + 0x1a4, 0x12);
            m.w(obj + 0x48, 0x94);
        }
        m.w(obj + 0x46, 0);
    }

    /** {@code h0_8dc0} : boule de lave : retombe ; image selon le sens ; détruite sur le décor ou en bas. */
    void lavaBall(int obj) {
        move2(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        int a2 = m.l(obj + 0x1e);
        int d0 = m.uw(obj + 0x48);
        show(obj);
        if ((short) (m.w(obj + 0x14) + 6) >= 0) {
            m.l(a2 + 0xa, h0 + 0xf412);
            m.l(a2 + 0xa, m.l(a2 + 0xa) + d0);
            if (m.w(obj + 0x12) < 0) {
                m.l(a2 + 0xa, h0 + 0xf456);
                m.l(a2 + 0xa, m.l(a2 + 0xa) + d0);
            }
        }
        int a1 = h1 + 0x2800 + ((((m.uw(obj + 0x1a) + 0x10) & 0xffff) >>> 4) << 1);
        int y = m.w(obj + 0x1c);
        if (y < 0) y = 0;
        a1 += m.uw(h0 + 0xd02e + (short) (2 * ((y + 0x10) & 0xffff))) & 0xfffe;
        if (m.u8(a1) == 0 && m.u8(a1 + 1) == 0 && (short) (m.w(obj + 0x1c) - 0x130) < 0) return;
        if (m.w(obj + 0x14) < 0) return;
        crash(obj, 0, 0);
    }

    /** {@code h0_8f36} : se balance : vy ralenti vers 0 toutes les 4 trames ; ne bouge en y que si {@code h0_6902}. */
    void swayer(int obj) {
        move(obj);
        short d0 = m.w(obj + 0x14);
        if (m.w(h0 + 0x6902) != 0) m.w(obj + 0x1c, m.w(obj + 0x1c) + d0);
        m.w(obj + 0x48, m.w(obj + 0x48) + 1);
        if ((short) (m.w(obj + 0x48) - 4) >= 0) {
            m.w(obj + 0x48, 0);
            short v = m.w(obj + 0x14);
            if (v < 0) m.w(obj + 0x14, v - 1);
            else if (v > 0) m.w(obj + 0x14, v + 1);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_8f8e} : étincelle du volcan : part du bas de l'écran, x et vitesse au hasard. */
    void sparkInit3(int obj) {
        m.w(obj + 0x14, -(short) (random(0xc) + 0xc));
        m.w(obj + 0x12, random(0x10) - 8);
        m.w(obj + 0x1a, random(0x140) + scrollX());
        picture(obj, 0xf5b6);
        if (m.w(obj + 0x12) >= 0) picture(obj, 0xf5aa);
        m.w(obj + 0x1c, 0x130);
    }

    /** {@code h0_8ffc} : étincelle : retombe ; détruite sur le décor ; disparaît hors de l'écran. */
    void spark3(int obj) {
        move2(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        if ((short) (m.w(obj + 0x14) + 6) >= 0) {
            int a2 = m.l(obj + 0x1e);
            m.l(a2 + 0xa, h0 + 0xf5fe);
            if (m.w(obj + 0x12) >= 0) m.l(a2 + 0xa, h0 + 0xf5c2);
        }
        int a1 = h1 + 0x2800 + ((((m.uw(obj + 0x1a) + 0x10) & 0xffff) >>> 4) << 1);
        a1 += (short) (m.w(h0 + 0xd02e + (short) (2 * ((m.w(obj + 0x1c) + 0x18) & 0xffff))) & 0xfffe);
        if (m.w(a1) != 0) { crash(obj, 0, 0); return; }
        if ((short) (m.w(obj + 0x1c) - 0x130) >= 0) { remove(obj); return; }
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        d0 = (short) (d0 + 0x170);
        if ((short) (d0 - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_9112} : nid : devient {@code h0_9270} ; minuteries de ponte. */
    void nestInit(int obj) {
        m.l(obj, h0 + 0x9270);
        picture(obj, 0xf67a);
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 0xc);
        m.w(obj + 0x1c, m.w(obj + 0x1c) - 0x10);
        m.w(obj + 0x46, 0x10);
        m.w(obj + 0x48, 0);
        m.w(obj + 0x32, 0x28);
        m.w(obj + 0x34, 0xaa);
        m.w(obj + 0x36, 0x10e);
        m.w(obj + 0x38, 0);
        m.l(obj + 0x3e, 0x2a8);
        m.w(h0 + 0x9162, 0);
    }

    /** {@code h0_9164} : volcan ouvert : crache des boules ({@code h0_77c8}) et relance des rochers ({@code h0_712a}). */
    void nest(int obj) {
        m.w(h0 + 0x9162, m.w(h0 + 0x9162) + 1);
        m.l(obj + 0x3e, m.l(obj + 0x3e) - 1);
        if (m.l(obj + 0x3e) < 0) m.w(h0 + 0x180, 1);
        m.w(obj + 0x36, m.w(obj + 0x36) - 1);
        if (m.w(obj + 0x36) < 0) {
            m.w(obj + 0x36, random(0x3c) + 0x50);
            m.w(obj + 0x38, ~m.w(obj + 0x38));
        }
        if (m.w(obj + 0x38) == 0) {
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            if (m.w(obj + 0x46) < 0) {
                m.w(obj + 0x46, random(2));
                create((short) (m.w(h0 + 0x69c0) - 0xd), 0x84, h0 + 0x77c8, 0);
                sound(0x15, 0);
            }
        }
        show(obj);
        if ((short) ((short) (scrollX() + 0x20) - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        m.w(obj + 0x34, m.w(obj + 0x34) - 1);
        if (m.w(obj + 0x34) >= 0) return;
        m.w(obj + 0x34, random(0x28) + 0x14);
        create(spawnX(), spawnY(), h0 + 0x712a, 0);
    }

    /** {@code h0_9270} : volcan fermé : clignote quand le nid ({@code h0_9262}) est détruit, puis s'ouvre. */
    void nestDoor(int obj) {
        if (m.w(h0 + 0x9262) != 0) {
            m.w(obj + 0x32, m.w(obj + 0x32) - 1);
            if (m.w(obj + 0x32) < 0) {
                picture(obj, 0xf6be);
                m.l(obj, h0 + 0x9164);
                m.w(obj + 0x46, 0x19);
                show(obj);
                return;
            }
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            if (m.w(obj + 0x46) < 0) {
                m.w(obj + 0x46, random(4));
                int a2 = m.l(obj + 0x1e);
                m.w(obj + 0x48, ~m.w(obj + 0x48));
                m.l(a2 + 0x2a, h0 + (m.w(obj + 0x48) != 0 ? 0xf67a : 0x1398e));
            }
        }
        show(obj);
    }

    /** {@code h0_92de} : ver : table de y ({@code h0_93ea}), un sur deux plus haut ; vitesse verticale au hasard. */
    void wormInit(int obj) {
        picture(obj, 0xf686);
        m.l(obj + 0x42, h0 + 0x93ea);
        m.l(obj + 0x3e, h0 + 0x93ea);
        m.w(obj + 0x46, m.w(obj + 0x1c) + 3);
        m.w(obj + 0x32, 2);
        m.w(obj + 0x48, 0);
        m.w(h0 + 0x9364, ~m.w(h0 + 0x9364));
        if (m.w(h0 + 0x9364) != 0) {
            m.l(obj + 0x3e, m.l(obj + 0x3e) + 0xa);
            m.w(obj + 0x46, m.w(obj + 0x46) - 0x14);
        }
        m.w(obj + 0x14, random(4) - 2);
        m.w(h0 + 0x9366, m.w(h0 + 0x9366) + 1);
        if ((short) (m.w(h0 + 0x9366) - 8) < 0) return;
        m.w(h0 + 0x9366, 0);
        m.w(obj + 0x14, m.w(obj + 0x14) + 4);
        m.l(h0 + 0x1a4, 0xe);
    }

    /** {@code h0_9368} : ver : accélère à gauche, ondule ; image selon le sens vertical. */
    void worm(int obj) {
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        move(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) + m.w(obj + 0x14));
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1));
        if (pastLeft(obj, -0x20)) { remove(obj); return; }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        m.w(obj + 0x32, m.w(obj + 0x32) - 1);
        if (m.w(obj + 0x32) >= 0) return;
        int d1 = h0 + ((short) (m.w(obj + 0x48) - m.w(obj + 0x1c)) < 0 ? 0xf6a2 : 0xf686);
        if (m.l(a2 + 0xa) != d1) m.l(a2 + 0x2a, d1);
        m.w(obj + 0x48, m.w(obj + 0x1c));
    }

    /** {@code h0_95b8} : jet de geyser : trois positions et directions tour à tour ({@code h0_9664}). */
    void geyserJetInit(int obj) {
        int a1 = m.l(obj + 0x1e);
        short d0 = m.w(h0 + 0x6ad2), d1 = m.w(h0 + 0x6ad4);
        m.w(h0 + 0x9664, m.w(h0 + 0x9664) + 1);
        if ((short) (m.w(h0 + 0x9664) - 3) >= 0) m.w(h0 + 0x9664, 0);
        int k = m.w(h0 + 0x9664);
        int dx, dy, anim, vx;
        if (k == 0) { dx = 0x28; dy = 0x10; anim = 0xf71a; vx = 4; }
        else if (k == 2) { dx = 0x18; dy = 0x10; anim = 0xf6ea; vx = 0; }
        else { dx = 0xa; dy = 0x11; anim = 0xf726; vx = -4; }
        m.w(obj + 0x1a, d0 + dx);
        m.w(obj + 0x1c, d1 + dy);
        m.l(a1 + 0x2a, h0 + anim);
        m.w(obj + 0x12, vx);
        m.w(obj + 0x14, 0xfffc);
    }

    /** {@code h0_96cc} : mine : ondule ; au bout de $14 trames, éclate en quatre éclats. */
    void mine(int obj) {
        move(obj);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1) + 0x20);
        if (pastLeft(obj, -0x30)) { remove(obj); return; }
        show(obj);
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) != 0) return;
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        create((short) (x + 0x10), (short) (y - 0x10), h0 + 0x7bfe, 0);
        create((short) (x + 0x10), (short) (y + 0x24), h0 + 0x7c98, 0);
        create((short) (x - 0xc), (short) (y + 0x10), h0 + 0x7dcc, 0);
        create((short) (x + 0x24), (short) (y + 0x10), h0 + 0x7d32, 0);
    }

    /**
     * {@code h0_9a26} : la machine suit sa trajectoire et calcule le pas de sa chaîne (cinquième de l'écart
     * au crochet {@code h0_9b52}/{@code h0_9b54}) ; lâche des charges ({@code h0_8202}). Sortie à gauche :
     * elle et ses cinq maillons disparaissent.
     */
    void machine(int obj) {
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) m.w(h0 + 0x180, 1);
        pathXY(obj, m.w(obj + 0x12), m.w(obj + 0x14));
        if (pastLeft(obj, -0x40)) {
            remove(obj);
            m.w(h0 + 0x9b4c, 0);
            for (int i = 0; i < 5; i++) remove(m.l(h0 + 0x9b5e + 4 * i));
            return;
        }
        show(obj);
        int d0 = (m.w(obj + 0x1a) + 0x14) & 0xffff;
        m.w(h0 + 0x9b56, d0);
        int d1 = (m.w(obj + 0x1c) + 0x54) & 0xffff;
        m.w(h0 + 0x9b5a, d1);
        int d2 = (m.w(h0 + 0x9b52) - d0) & 0xffff, d3 = (m.w(h0 + 0x9b54) - d1) & 0xffff;
        boolean neg = (short) d2 < 0;
        if (neg) d2 = -d2 & 0xffff;
        d2 = d2 / 5;
        d3 = d3 / 5;
        if (neg) d2 = -d2;
        m.w(h0 + 0x9b58, d2);
        m.w(h0 + 0x9b5c, d3);
        m.w(h0 + 0x9b50, 0x18 - d3);
        m.w(h0 + 0x9b4e, m.uw(obj + 0x1c) / 0xa);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, random(0x14) + 0xa);
        picture(obj, 0xf732);
        create((short) (m.w(obj + 0x1a) - 8), (short) (m.w(obj + 0x1c) + 0x27), h0 + 0x8202, 0);
    }

    /** {@code h0_9bc2} : maillon n° +$12 de la chaîne de la machine. */
    void machineLink(int obj) {
        short y = m.w(h0 + 0x9b5a);
        m.w(h0 + 0x9b5a, y + m.w(h0 + 0x9b5c));
        m.w(obj + 0x1c, y);
        short x = m.w(h0 + 0x9b56);
        m.w(h0 + 0x9b56, x + m.w(h0 + 0x9b58));
        m.w(obj + 0x1a, x);
        int k = m.uw(obj + 0x12);
        int d0 = k * m.uw(h0 + 0x9b50);
        if (k == 3) d0 -= m.w(h0 + 0x9b4e);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d0);
        show(obj);
    }

    /** {@code h0_9e34} : partie du boss : trois tables (décalage x +$58, x +$3e, y +$60), compte des parties. */
    void bossInit3(int obj, int anim, int t58, int t3e, int t60, int wait) {
        picture(obj, anim);
        m.l(obj + 0x58, h0 + t58);
        m.l(obj + 0x5c, h0 + t58);
        m.l(obj + 0x42, h0 + t3e);
        m.l(obj + 0x3e, h0 + t3e);
        m.l(obj + 0x60, h0 + t60);
        m.l(obj + 0x64, h0 + t60);
        m.w(obj + 0x48, wait);
        m.w(h0 + 0x9ec8, m.w(h0 + 0x9ec8) + 1);
    }

    /** {@code h0_9e7e} : seconde partie du boss, décalée dans ses tables. */
    void bossInit3b(int obj) {
        picture(obj, 0xf7ba);
        m.l(obj + 0x58, h0 + 0xa0d6);
        m.l(obj + 0x5c, h0 + 0x9fc2);
        m.l(obj + 0x42, h0 + 0xa1ee);
        m.l(obj + 0x3e, h0 + 0xa236);
        m.l(obj + 0x60, h0 + 0xa2c8);
        m.l(obj + 0x64, h0 + 0xa280);
        m.w(obj + 0x48, 0x96);
        m.w(h0 + 0x9ec8, m.w(h0 + 0x9ec8) + 1);
    }

    /** Mot suivant d'une table (pointeur à +p, début à +q, $e000 = reboucler), le pointeur avançant de n. */
    private short nextIn(int obj, int p, int q, int n) {
        m.l(obj + p, m.l(obj + p) + n);
        int a1 = m.l(obj + p);
        if (m.w(a1) == (short) 0xe000) { a1 = m.l(obj + q); m.l(obj + p, a1); }
        return m.w(a1);
    }

    /** {@code h0_9eca} : partie du boss : glisse en place (+$12 → 0), suit ses trois tables, lâche des bombes ({@code h0_83d0}). */
    void boss3(int obj) {
        if (m.w(obj + 0x12) >= 0) m.w(obj + 0x12, m.w(obj + 0x12) - 4);
        m.w(obj + 0x46, nextIn(obj, 0x58, 0x5c, 4));
        short d0 = nextIn(obj, 0x3e, 0x42, 2);
        m.w(obj + 0x1a, d0 + m.w(obj + 0x46) + scrollX() - 0x18 + m.w(obj + 0x12));
        m.w(obj + 0x1c, nextIn(obj, 0x60, 0x64, 2));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 0x18);
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) {
            m.w(obj + 0x48, random(0x50) + 0x28);
            create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x20), h0 + 0x83d0, 0);
        }
        show(obj);
    }
