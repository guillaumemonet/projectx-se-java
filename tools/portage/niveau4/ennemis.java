    // ------------------------------------------------------------------ niveau 4 : ennemis

    //@coup 0x8462 -> { flash(obj); debrisHitAt(obj, shot, -4, 0x15, 3); }
    //@coup 0x84e2 -> snakeHit(obj, shot);
    //@coup 0x8534 -> bossHit4(obj, shot);
    //@init 0x86b8 -> { picture(obj, 0xef50); m.w(obj + 0x12, -(short) (random(3) + 6)); }
    //@objet 0x86e0 -> diver(obj);
    //@init 0x8726 -> { picture(obj, 0xef94); m.w(obj + 0x1c, 0xc8); m.w(obj + 0x46, 0); if ((short) (m.w(h0 + 0x6ac6) - m.w(obj + 0x1c)) >= 0) m.w(obj + 0x1c, 0x78); }
    //@objet 0x8752 -> riser(obj);
    //@init 0x87b6 -> { m.l(obj + 0x42, h0 + 0x8870); m.l(obj + 0x3e, h0 + 0x8870); picture(obj, 0xefb4); m.w(obj + 0x1c, 0x40); m.w(obj + 0x46, 0); }
    //@objet 0x87de -> swooper(obj);
    //@init 0x8910 -> dropInit(obj);
    //@objet 0x8972 -> drop(obj);
    //@init 0x8a36 -> { m.l(obj + 0x3e, h0 + 0x8c68); m.l(obj + 0x42, h0 + 0x8c68); picture(obj, 0xf030); m.w(obj + 0x46, 0x28); m.w(obj + 0x48, 0xc8); }
    //@objet 0x8a60 -> turretA(obj);
    //@objet 0x8ad4 -> turretB(obj);
    //@objet 0x8b52 -> turretC(obj);
    //@init 0x8be2 -> picture(obj, 0xf044);
    //@objet 0x8bf0 -> { move(obj); if (pastLeft(obj, -0x10)) { remove(obj); return; } show(obj); if (rockAt(obj, 0x10, 8)) crash(obj, 0, 0); }
    //@init 0x8ce6 -> { picture(obj, 0xf050); m.w(obj + 0x12, -(short) (random(3) + 3)); }
    //@objet 0x8d0e -> { move(obj); if (pastLeft(obj, -0x20)) { remove(obj); return; } show(obj); if (rockAt(obj, 0x10, 8)) crash(obj, 0, 0); }
    //@init 0x8d86 -> { picture(obj, 0xf0c4); m.w(def + 0x46, 0); m.l(h0 + 0x8dae, obj); m.w(h0 + 0xd16, 0); m.w(h0 + 0xd18, 0); }
    //@objet 0x8db2 -> waterSplash(obj);
    //@init 0x8de6 -> { m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(h0 + 0x8e24)); picture(obj, 0xf120); m.w(obj + 0x46, random(0x32) + 0x32); m.w(h0 + 0x8e24, m.w(h0 + 0x8e24) + 0xc); m.w(obj + 0x1c, m.w(obj + 0x1c) + 6); }
    //@objet 0x8e28 -> surfacer(obj);
    //@objet 0x8e7a -> { move(obj); enemyFire(obj, 0x10, 1, 0x32, 1); m.w(obj + 0x1c, m.w(h0 + 0xb72) - 0x10); leaveOrShow(obj, -0x20); }
    //@init 0x8ece -> { picture(obj, 0xf184); m.w(obj + 0x46, random(0xbe) + 0x5a); }
    //@objet 0x8ef4 -> { m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) < 0) { m.l(obj, h0 + 0x8f2c); m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xf190); } leaveOrShow(obj, -0x18); }
    //@objet 0x8f2c -> sinker(obj);
    //@init 0x8fba -> { picture(obj, 0xf1b4); m.l(obj + 0x42, h0 + 0x92c8); m.l(obj + 0x3e, h0 + 0x92c8); m.w(obj + 0x12, m.w(obj + 0x1a)); m.w(obj + 0x14, m.w(obj + 0x1c)); m.w(obj + 0x46, 0x32); m.w(obj + 0x48, 0x1c2); }
    //@objet 0x8ff0 -> machine4(obj);
    //@init 0x91a6 -> { picture(obj, 0xf1c0); m.w(obj + 0x46, 0x7d00); }
    //@init 0x91ba -> { picture(obj, 0xf1cc); m.w(obj + 0x46, 0x7d00); }
    //@objet 0x91ce -> machineLink4(obj);
    //@objet 0x9228 -> { m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) >= 0) { show(obj); return; } m.w(obj + 0x10, -1); flashWithParent(obj); simpleHit(obj, h0 + 0xaf6e); }
    //@init 0x9252 -> { picture(obj, 0xf1d8); short vy = m.w(obj + 0x14); if (vy != 0) picture(obj, vy < 0 ? 0xf1e4 : 0xf1f0); sound(0x17, 1); }
    //@objet 0x928a -> { m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14)); if ((short) (m.w(obj + 0x1c) - 0x30) < 0) { remove(obj); return; } m.w(obj + 0x12, m.w(obj + 0x12) - 1); move(obj); leaveOrShow(obj, -0x10); }
    //@init 0x946c -> snakeInit4(obj, 5, 0x7f5c);
    //@init 0x9508 -> snakeInit4(obj, 0xa, 0x7fde);
    //@objet 0x95a4, 0x9632 -> { move(obj); m.w(obj + 0x1c, m.w(obj + 0x46) + nextIn(obj, 0x3e, 0x42, 2)); leaveOrShow(obj, -0x10); }
    //@init 0x95ea -> { picture(obj, 0xf778); m.l(obj + 0x42, h0 + 0x9678); m.w(obj + 0x46, m.w(obj + 0x1c)); }
    //@init 0x9606 -> { picture(obj, 0xf7ec); m.l(obj + 0x42, h0 + 0x9678); m.w(obj + 0x46, m.w(obj + 0x1c)); }
    //@init 0x9622 -> { m.l(obj + 0x42, h0 + 0x9678); m.w(obj + 0x46, m.w(obj + 0x1c)); }
    //@init 0x96a2 -> { picture(obj, 0xf860); m.w(obj + 0x48, random(0x64) + 0x32); m.w(obj + 0x46, m.w(obj + 0x1c)); }
    //@objet 0x96ce -> jumper(obj);
    //@objet 0x9776 -> jumperAir(obj);
    //@init 0x97cc -> { m.w(obj + 0x1a, m.w(obj + 0x1a) - 8); picture(obj, 0xf96c); m.w(obj + 0x14, -(short) (random(0xb) + 9)); m.w(obj + 0x46, 0); }
    //@objet 0x97fe -> leaper(obj);
    //@init 0x9856 -> { m.w(obj + 0x1a, m.w(h0 + 0x6b24) - 0x20); picture(obj, 0xf008); m.w(obj + 0x1c, 0); m.w(obj + 0x14, 0x10); m.w(h0 + 0x9896, ~m.w(h0 + 0x9896)); if (m.w(h0 + 0x9896) == 0) return; m.w(obj + 0x14, 0xc); picture(obj, 0xf008); }
    //@objet 0x9898 -> { move2(obj); if (m.w(obj + 0x14) != 0) m.w(obj + 0x14, m.w(obj + 0x14) - 1); leaveOrShow(obj, -0x10); }
    //@init 0x98d0 -> { picture(obj, 0xf9d0); m.l(obj + 0x42, h0 + 0x9ade); m.l(obj + 0x3e, h0 + 0x9ade); m.w(obj + 0x46, m.w(obj + 0x1c)); m.w(obj + 0x58, 0x19); m.w(obj + 0x48, 0); }
    //@objet 0x98fe -> boss4(obj);
    //@objet 0x99c0 -> boss4Dive(obj);
    //@objet 0x9a28 -> { m.w(obj + 0x1a, m.w(obj + 0x1a) + 1); if ((short) ((short) (scrollX() + 0xf0) - m.w(obj + 0x1a)) < 0) { m.l(obj, h0 + 0x98fe); picture(obj, 0xf9d0); m.l(obj + 8, h0 + 0x8c); m.l(obj + 0xc, h0 + 0x8402); m.w(obj + 0x58, 1); } show(obj); }
    //@init 0x9a72 -> picture(obj, 0xfab0);
    //@init 0x9a80 -> picture(obj, 0xfabc);
    //@init 0x9a8e -> picture(obj, 0xfac8);
    //@objet 0x9a9c -> { move2(obj); short y = m.w(obj + 0x1c); if ((short) (y - 0x30) < 0 || (short) (y - 0x100) >= 0) { remove(obj); return; } leaveOrShow(obj, -0x20); }

    /** {@code h0_84e2} : coup sur la tête du serpent : morte, elle tue tous ses segments (+$2e), puis elle-même. */
    void snakeHit(int obj, int shot) {
        flash(obj);
        r0 = m.w(shot + 0x14);
        m.w(obj + 0x10, m.w(obj + 0x10) - r0);
        if (m.w(obj + 0x10) >= 0) return;
        int dx = r0, dy = r1;
        for (int a5 = m.l(obj + 0x2e); a5 != 0; a5 = m.l(a5 + 0x2e)) {
            m.w(a5 + 0x10, -1);
            dx = -8;
            dy = -8;
            damage(a5, h0 + 0xaf6e, -8, -8, 0, false);
        }
        r0 = (short) dx;
        r1 = (short) dy;
        damage(obj, h0 + 0xaf6e, dx, dy, 0, false);
    }

    /**
     * {@code h0_8534} : coup sur le boss du niveau 4 : il ne compte que si le vaisseau est derrière lui,
     * entre ses bras (x à moins de $59 à droite, y dans sa fente). Détruit : fin du niveau.
     */
    void bossHit4(int obj, int shot) {
        short px = m.w(h0 + 0x6f6), py = m.w(h0 + 0x6fa);
        short d0 = m.w(obj + 0x1a);
        if ((short) (d0 - px) >= 0) return;
        d0 = (short) (d0 + 0x59);
        if ((short) (d0 - px) < 0) return;
        d0 = (short) (m.w(obj + 0x1c) + 0x10);
        if ((short) (d0 - py) >= 0) return;
        d0 = (short) (d0 + 0x1f);
        if ((short) (d0 - py) < 0) return;
        flash(obj);
        if (debrisHitAt(obj, shot, 0, 0x20, 3) == 0) return;
        m.l(h0 + 0x2e2, 0x64);
        m.w(h0 + FADE_RATE, 1);
        m.w(h0 + 0x70e, 0);
        m.w(h0 + 0x712, 0);
        m.w(h0 + 0x2f0, 0);
        m.l(h0 + 0x766, m.l(h0 + 0x766) + 0x1388);
        fadeTo(h2 + 0x23a82, h2 + 0x23a42, h2 + 0x2353e, 0x20);
    }

    /** {@code h0_86e0} : plongeur : passé le point {@code h0_6a5a}, descend de 2 entre y = $8c et $d6. */
    void diver(int obj) {
        move(obj);
        if ((short) (m.w(h0 + 0x6a5a) - m.w(obj + 0x1a)) >= 0) {
            short y = m.w(obj + 0x1c);
            if ((short) (y - 0x8c) >= 0 && (short) (y - 0xd6) < 0) m.w(obj + 0x1c, y + 2);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_8752} : monte vers la surface après le point {@code h0_6ab8} (une trame sur deux). */
    void riser(int obj) {
        move2(obj);
        if (m.w(obj + 0x14) == 0 && (short) (m.w(obj + 0x1c) - 0xc8) < 0) m.w(obj + 0x1c, m.w(obj + 0x1c) + 8);
        m.w(obj + 0x46, ~m.w(obj + 0x46));
        if (m.w(obj + 0x46) != 0 && (short) (m.w(h0 + 0x6ab8) - m.w(obj + 0x1a)) >= 0) {
            m.w(obj + 0x14, m.w(obj + 0x14) - 1);
            m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xefa0);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_87de} : après le point {@code h0_6b24}, suit une trajectoire (x relatif à ce point). */
    void swooper(int obj) {
        move2(obj);
        if ((short) (m.w(h0 + 0x6b24) - m.w(obj + 0x1a)) >= 0) {
            m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xefc0);
            int d0 = pathXYOnce(obj, (short) (m.w(h0 + 0x6b24) - 0x142), -1);
            m.w(obj + 0x12, 0);
            if ((short) d0 != 0) {
                m.w(obj + 0x1a, m.w(obj + 0x1a) - 0xa);
                m.l(obj, h0 + 0x884c);
            }
        }
        leaveOrShow(obj, 0);
    }

    /** {@code h0_8910} : goutte : x au hasard entre {@code h0_6b66} et {@code h0_6b68} (bornés à l'écran), en haut. */
    void dropInit(int obj) {
        picture(obj, 0xf024);
        m.w(obj + 0x46, 0);
        m.w(obj + 0x48, 0);
        short d0 = m.w(h0 + 0x6b66);
        if ((short) (d0 - scrollX()) < 0) d0 = (short) scrollX();
        short d1 = m.w(h0 + 0x6b68);
        short d2 = (short) (scrollX() + 0x160);
        if ((short) (d1 - d2) >= 0) d1 = d2;
        int range = (short) (d1 - d0);
        m.w(obj + 0x1a, random(range) + d0);
        m.w(obj + 0x1c, 0);
    }

    /** {@code h0_8972} : goutte : tombe en accélérant ; dans l'eau, ralentit puis éclate ; éclate sur le décor. */
    void drop(int obj) {
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if (m.w(obj + 0x48) == 0) {
            m.w(obj + 0x46, m.w(obj + 0x46) + 1);
            if ((short) (m.w(obj + 0x46) - 2) >= 0) {
                m.w(obj + 0x46, 0);
                m.w(obj + 0x14, m.w(obj + 0x14) + 1);
            }
        }
        if (rockAt(obj, 0x10, 0x20)) { crash(obj, 0, 0); return; }
        if (m.w(obj + 0x48) == 0 && (short) ((short) (m.w(h0 + 0xb72) - 4) - m.w(obj + 0x1c)) < 0) {
            m.w(obj + 0x14, 3);
            m.w(obj + 0x48, random(0x14) + 0xa);
        }
        if (m.w(obj + 0x48) != 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) - 1);
            if (m.w(obj + 0x48) == 1) { crash(obj, 0, 0); return; }
        }
        show(obj);
    }

    /** Tourelles ({@code h0_8a60}…) : table de y + $30 ; sortie à gauche à $60. */
    private boolean turretPath(int obj) {
        m.w(obj + 0x1c, 0x30 + nextIn(obj, 0x3e, 0x42, 2));
        if (pastLeft(obj, -0x60)) { remove(obj); return false; }
        show(obj);
        return true;
    }

    /** Tir de tourelle ({@code h0_76ba}) en (x + $10, y + $30). */
    private void turretShot(int obj) {
        create((short) (m.w(obj + 0x1a) + 0x10), (short) (m.w(obj + 0x1c) + 0x30), h0 + 0x76ba, 0);
    }

    /** {@code h0_8a60} : tourelle : tire quand y = $32 sur la seconde moitié de sa table. */
    void turretA(int obj) {
        if (!turretPath(obj)) return;
        if (m.w(obj + 0x1c) != 0x32) return;
        if (m.l(obj + 0x3e) - (h0 + 0x8cd2) < 0) return;
        turretShot(obj);
    }

    /** {@code h0_8ad4} : tourelle : tire au hasard. */
    void turretB(int obj) {
        if (!turretPath(obj)) return;
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, random(0x32) + 0x19);
        turretShot(obj);
    }

    /** {@code h0_8b52} : tourelle qui avance (accélère après +$48 trames) et tire au hasard. */
    void turretC(int obj) {
        move(obj);
        if (!turretPath(obj)) return;
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, random(0x32) + 0x19);
        turretShot(obj);
    }

    /** {@code h0_8db2} : gerbe d'eau : posée sur la ligne d'eau, visible +$46 trames, puis rangée hors de l'écran. */
    void waterSplash(int obj) {
        m.w(obj + 0x1c, m.w(h0 + 0xb72) - 4);
        show(obj);
        if (m.w(obj + 0x46) != 0) {
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            return;
        }
        m.w(obj + 0x1c, 0x200);
        m.w(obj + 0x1a, 0x61a8);
    }

    /** {@code h0_8e28} : remonte vers la surface ; arrivé, nage à la surface en tirant ({@code h0_8e7a}). */
    void surfacer(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0 && m.w(obj + 0x14) != (short) 0xfffb) m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) ((short) (m.w(h0 + 0xb72) - 0x10) - m.w(obj + 0x1c)) >= 0) m.l(obj, h0 + 0x8e7a);
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_8f2c} : coule ; sous l'eau, vitesse 4 ; s'écrase sur le décor. */
    void sinker(int obj) {
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (m.w(h0 + 0xb72) - m.w(obj + 0x1c)) < 0) m.w(obj + 0x14, 4);
        if (rockAt(obj, 0x10, 0x18)) { crash(obj, 0, 0); return; }
        leaveOrShow(obj, -0x18);
    }

    /** {@code h0_8ff0} : machine du niveau 4 : comme celle du niveau 3, charges tour à tour ({@code h0_9114}). */
    void machine4(int obj) {
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) m.w(h0 + 0x294, 1);
        pathXY(obj, m.w(obj + 0x12), m.w(obj + 0x14));
        if (pastLeft(obj, -0x40)) {                                      // h0_9116
            remove(obj);
            m.w(h0 + 0x9144, 0);
            for (int i = 0; i < 5; i++) remove(m.l(h0 + 0x9156 + 4 * i));
            return;
        }
        show(obj);
        int d0 = (m.w(obj + 0x1a) + 0x12) & 0xffff;
        m.w(h0 + 0x914e, d0);
        int d1 = (m.w(obj + 0x1c) + 0x62) & 0xffff;
        m.w(h0 + 0x9152, d1);
        int d2 = (m.w(h0 + 0x914a) - d0) & 0xffff, d3 = (m.w(h0 + 0x914c) - d1) & 0xffff;
        boolean neg = (short) d2 < 0;
        if (neg) d2 = -d2 & 0xffff;
        d2 = d2 / 5;
        d3 = d3 / 5;
        if (neg) d2 = -d2;
        m.w(h0 + 0x9150, d2);
        m.w(h0 + 0x9154, d3);
        m.w(h0 + 0x9148, 0x18 - d3);
        m.w(h0 + 0x9146, m.uw(obj + 0x1c) / 0xa);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, random(0x14) + 6);
        picture(obj, 0xf1b4);
        short x = (short) (m.w(obj + 0x1a) - 8), y = (short) (m.w(obj + 0x1c) + 0x1f);
        m.w(h0 + 0x9114, m.w(h0 + 0x9114) + 1);
        int def = 0x7c50;
        if (m.w(h0 + 0x9114) != 1) {
            def = 0x7cd2;
            if (m.w(h0 + 0x9114) != 2) { def = 0x7d54; m.w(h0 + 0x9114, 0); }
        }
        create(x, y, h0 + def, 0);
    }

    /** {@code h0_91ce} : maillon de la chaîne de la machine du niveau 4. */
    void machineLink4(int obj) {
        short y = m.w(h0 + 0x9152);
        m.w(h0 + 0x9152, y + m.w(h0 + 0x9154));
        m.w(obj + 0x1c, y);
        short x = m.w(h0 + 0x914e);
        m.w(h0 + 0x914e, x + m.w(h0 + 0x9150));
        m.w(obj + 0x1a, x);
        int k = m.uw(obj + 0x12);
        int d0 = k * m.uw(h0 + 0x9148);
        if (k == 3) d0 -= m.w(h0 + 0x9146);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d0);
        show(obj);
    }

    /**
     * {@code h0_946c} / {@code h0_9508} : serpent : la tête crée n segments à sa suite ($f à droite), chacun
     * en retard sur la table de y ; images {@code h0_f208} (+$74), queue {@code tail} ; chaînés par +$2e.
     */
    void snakeInit4(int obj, int n, int tail) {
        picture(obj, 0xf1fc);
        m.l(obj + 0x42, h0 + 0x9678);
        m.l(obj + 0x3e, h0 + 0x9678);
        m.w(obj + 0x46, m.w(obj + 0x1c));
        int a0 = h0 + 0x969e, a2 = h0 + 0xf208, a4 = obj;
        short d1 = (short) (m.w(obj + 0x1a) + 0x1f), d2 = m.w(obj + 0x1c);
        int a5 = obj;
        for (int d0 = n; d0 != 0; d0--) {
            int seg = create(d1, d2, h0 + (d0 == 1 ? tail : 0x7eda), 0);
            if (seg >= 0) a5 = seg;
            int a6 = a5;
            m.l(a6 + 0x3e, a0);
            m.l(a4 + 0x2e, a6);
            a4 = a6;
            if (d0 != 1) {
                m.l(m.l(a6 + 0x1e) + 0x2a, a2);
                a2 += 0x74;
            }
            d1 = (short) (d1 + 0xf);
            a0 -= 2;
        }
        m.l(a4 + 0x2e, 0);
    }

    /** {@code h0_96ce} : sauteur au repos : de temps en temps saute (vitesse au hasard, vers le point {@code h0_6e94}). */
    void jumper(int obj) {
        if (m.w(obj + 0x48) == 0x19) m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xf8f8);
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) {
            m.w(obj + 0x48, random(0x28) + 0x1e);
            m.w(obj + 0x14, -(short) (random(8) + 0xb));
            m.l(obj, h0 + 0x9776);
            picture(obj, 0xf8d4);
            short d0 = (short) (random(4) - 2);
            if ((short) (m.w(h0 + 0x6e94) - m.w(obj + 0x1a)) < 0 && d0 >= 0) d0 = (short) -d0;
            m.w(obj + 0x12, d0);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_9776} : sauteur en l'air : retombe jusqu'à sa hauteur de départ (+$46). */
    void jumperAir(int obj) {
        move2(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        if ((short) (m.w(obj + 0x46) - m.w(obj + 0x1c)) < 0) {
            m.w(obj + 0x1c, m.w(obj + 0x46));
            m.l(obj, h0 + 0x96ce);
            picture(obj, 0xf860);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_97fe} : bondit : accélère à gauche (jusqu'à −$a, une trame sur deux), retombe. */
    void leaper(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) + 1);
        if ((short) (m.w(obj + 0x46) - 2) >= 0) {
            m.w(obj + 0x46, 0);
            if (m.w(obj + 0x12) != (short) 0xfff6) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        }
        move(obj);
        if (m.w(obj + 0x14) != 0) m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        leaveOrShow(obj, -0x10);
    }

    /** {@code h0_98fe} : boss du niveau 4 : nage (table, $ff80 = reboucler) ; arrivé à gauche, plonge ; lâche des bulles. */
    void boss4(int obj) {
        move(obj);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xff80) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1) + 0xc);
        if ((short) ((short) (scrollX() + 0x18) - m.w(obj + 0x1a)) >= 0) {
            m.w(obj + 0x48, ~m.w(obj + 0x48));
            m.l(obj, h0 + 0x99c0);
        }
        show(obj);
        m.w(obj + 0x58, m.w(obj + 0x58) - 1);
        if (m.w(obj + 0x58) != 0) return;
        m.w(obj + 0x58, 0x32);
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        create(x, (short) (y + 0x20), h0 + 0x81e6, 0);
        create(x, (short) (y + 0x2c), h0 + 0x8268, 0);
        create(x, (short) (y + 0x35), h0 + 0x82ea, 0);
    }

    /** {@code h0_99c0} : boss qui plonge : à une hauteur donnée, il s'ouvre (coup {@code h0_8534}) et recule ({@code h0_9a28}). */
    void boss4Dive(int obj) {
        m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xfaa4);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xff80) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        boolean open = m.w(obj + 0x48) != 0 ? m.w(a1) == 0 : m.w(a1) == 0x5e;
        if (open) {
            m.l(obj + 8, h0 + 0x8534);
            m.l(obj + 0xc, h0 + 0x8414);
            m.l(obj, h0 + 0x9a28);
        }
        m.w(obj + 0x1c, m.w(obj + 0x46) + m.w(a1) + 0xc);
        show(obj);
    }
