    // ------------------------------------------------------------------ niveau 2 : ennemis

    //@init 0x8a72 -> rampInit(obj);
    //@objet 0x8acc -> rampA(obj);
    //@objet 0x8b0a -> rampB(obj);
    //@init 0x8b4e -> { picture(obj, 0x10ad4); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8bc2); m.w(obj + 0x46, m.w(obj + 0x1c) - 0x40); }
    //@objet 0x8b78 -> jellyfish(obj);
    //@init 0x8bf4 -> { picture(obj, 0x10b18); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8c9a); m.w(obj + 0x46, 0); m.w(obj + 0x48, 0); }
    //@objet 0x8c1a -> hopper(obj);
    //@init 0x8cbc -> { picture(obj, 0x10bf4); m.w(obj + 0x46, 0x96); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8de2); m.w(obj + 0x48, random(0x19)); }
    //@objet 0x8cf6 -> dropper(obj);
    //@init 0x8d98 -> { picture(obj, 0x10c00); sound(0x17, 1); }
    //@objet 0x8db6 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x20); }
    //@init 0x8e04 -> { picture(obj, 0x10ce4); m.l(obj + 0x42, h0 + 0x9248); m.l(obj + 0x3e, h0 + 0x9248); m.w(obj + 0x48, 0x24); m.w(h0 + 0x8fd8, m.w(obj + 0x1c)); }
    //@init 0x8e30 -> snakeHeadInit(obj);
    //@init 0x8e72 -> snakeRingInit(obj);
    //@init 0x8fda -> { picture(obj, 0x10c9c); m.l(obj + 0x42, h0 + 0x9248); m.l(obj + 0x3e, h0 + 0x9248); }
    //@objet 0x8ff8 -> snakeLead(obj);
    //@objet 0x9070 -> snakeTail(obj);
    //@objet 0x90f0 -> snakeHead(obj);
    //@objet 0x91c4 -> snakeRing(obj);
    //@init 0x91fe -> { picture(obj, 0x10c00); sound(0x17, 1); }
    //@objet 0x921c -> { m.w(obj + 0x12, m.w(obj + 0x12) + 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveRightOrShow(obj, 0x150); }
    //@init 0x9276 -> bomberInit(obj);
    //@objet 0x92b8 -> bomber(obj);
    //@init 0x935a -> picture(obj, 0x10d04);
    //@objet 0x9368 -> bomb(obj);
    //@init 0x949a -> pathInit2(obj, 0x10d10, 0x9594);
    //@init 0x94b8 -> pathInit2(obj, 0x10d64, 0x959e);
    //@init 0x94d6 -> pathInit2(obj, 0x10db8, 0x95a8);
    //@init 0x94f4 -> pathInit2(obj, 0x10d10, 0x9654);
    //@init 0x9512 -> pathInit2(obj, 0x10d64, 0x965e);
    //@init 0x9530 -> pathInit2(obj, 0x10db8, 0x9668);
    //@objet 0x954e -> { move(obj); m.w(obj + 0x1c, nextOf(obj, (short) 0xff80) + 0x38); leaveOrShow(obj, -0x20); }
    //@init 0x970e -> splashInit(obj);
    //@objet 0x9774 -> splash(obj);
    //@init 0x97ce -> { picture(obj, 0x10e2c); m.l(obj + 0x42, h0 + 0x992c); m.l(obj + 0x3e, h0 + 0x992c); m.w(obj + 0x46, 0x1f4); m.w(obj + 0x48, 0x18); m.w(obj + 0x14, 0xa0); sound(0x31, 0); }
    //@objet 0x980e -> sub(obj);
    //@init 0x987c, 0x9890, 0x98a4 -> { picture(obj, 0x10a90); m.w(obj + 0x46, 0); m.w(obj + 0x14, -(short) (random(8) + 4)); }
    //@objet 0x98d0 -> spark(obj);
    //@init 0xa2bc -> { picture(obj, 0x10e40); m.l(obj + 0x42, h0 + 0xa2b4); m.l(obj + 0x3e, h0 + 0xa2b4); m.w(obj + 0x46, 0x1f4); m.w(obj + 0x48, 0xffa0); m.w(obj + 0x14, 0xa0); sound(0x31, 0); }
    //@objet 0xa2fe -> subBack(obj);
    //@init 0xa360 -> fishInit(obj, 0x1c);
    //@init 0xa36a -> fishInit(obj, 8);
    //@objet 0xa3b4 -> fish(obj);
    //@init 0xa400 -> { picture(obj, 0x10ad4); m.l(obj + 0x42, h0 + 0xa4ac); m.l(obj + 0x3e, h0 + 0xa4ac); m.w(obj + 0x46, m.w(obj + 0x1a)); }
    //@objet 0xa424 -> swimmer(obj);
    //@objet 0xa46c -> swimmerAway(obj);
    //@init 0xa824 -> { picture(obj, 0x10f54); sound(0x17, 1); }
    //@objet 0xa842 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x10); }
    //@init 0xaa12 -> { picture(obj, 0x10f60); m.l(obj + 0x42, h0 + 0xab6c); m.l(obj + 0x3e, h0 + 0xab6c); m.w(obj + 0x46, 4); }
    //@objet 0xaa36 -> volcano(obj);
    //@objet 0xaa98 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x50); }
    //@init 0xaac2 -> lavaInit(obj);
    //@objet 0xab06 -> lava(obj);
    //@init 0xb27c -> turretInit(obj, 0xb4fa);
    //@init 0xb2a4 -> turretInit(obj, 0xb5b2);
    //@objet 0xb2cc -> turret(obj);
    //@init 0xb3c0 -> aimedInit(obj);
    //@objet 0xb45c -> aimed(obj);
    //@init 0xb66e -> { m.w(obj + 0x46, 0x32); picture(obj, 0x11018); sound(0x2e, 0); m.w(h0 + 0xa90, 1); }
    //@objet 0xb69c -> geyserRise(obj);
    //@objet 0xb708 -> { m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1); m.l(obj, h0 + 0xb72e); m.w(obj + 0x1c, 8); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x50); show(obj); }
    //@objet 0xb72e -> { m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1); m.w(obj + 0x1c, 0x150); show(obj); m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) < 0) remove(obj); }

    /** x += vx */
    private void move(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
    }

    /** x += vx, y += vy */
    private void move2(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
    }

    /** {@code cmp.w $1a(a0),d0 ; bpl h0_5104} avec d0 = bord gauche + d : l'objet est-il sorti à gauche ? */
    private boolean pastLeft(int obj, int d) {
        return (short) ((short) (scrollX() + d) - m.w(obj + 0x1a)) >= 0;
    }

    /** sort à gauche (bord + d) : retiré ; sinon affiché. */
    private void leaveOrShow(int obj, int d) {
        if (pastLeft(obj, d)) remove(obj);
        else show(obj);
    }

    /** {@code bmi h0_5104} avec d0 = bord gauche + d : sorti à droite → retiré ; sinon affiché. */
    private void leaveRightOrShow(int obj, int d) {
        if ((short) ((short) (scrollX() + d) - m.w(obj + 0x1a)) < 0) remove(obj);
        else show(obj);
    }

    /** Mot suivant d'une table (+$3e) ; {@code end} : reprendre au début (+$42). */
    private short nextOf(int obj, short end) {
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == end) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); }
        short d0 = m.w(a1);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        return d0;
    }

    /** Coup mortel par le décor ou en bas de l'écran ({@code h0_5cd4} avec le tir {@code h0_d4ce}). */
    private void crash(int obj, int dx, int dy) {
        m.w(obj + 0x10, -1);
        damage(obj, h0 + 0xd4ce, dx, dy, 0, false);
    }

    /** Décor plein sous l'objet (octet +$5c de la carte {@code h1_2800}, x / 8). */
    private boolean sceneryUnder(int obj) {
        int a1 = h1 + 0x2800 + (short) (m.uw(obj + 0x1a) >>> 3);
        a1 += m.w(h0 + 0xee64 + (short) (2 * m.w(obj + 0x1c)));
        return m.u8(a1 + 0x5c) != 0;
    }

    /** L'image change (+$2a) si l'image courante (+$a) n'est pas déjà {@code anim}. */
    private void pictureIfNew(int obj, int anim) {
        int a1 = m.l(obj + 0x1e);
        if (m.l(a1 + 0xa) != h0 + anim) m.l(a1 + 0x2a, h0 + anim);
    }

    /** {@code h0_8a72} : y de $a0 à $c0 par pas de $10, voix 0/1 en alternance. */
    void rampInit(int obj) {
        picture(obj, 0x10ab4);
        m.w(h0 + 0x8aca, m.w(h0 + 0x8aca) + 0x10);
        if ((short) (m.w(h0 + 0x8aca) - 0xd0) >= 0) m.w(h0 + 0x8aca, 0xa0);
        m.w(obj + 0x1c, m.w(h0 + 0x8aca));
        m.w(h0 + 0x8ac8, m.w(h0 + 0x8ac8) + 1);
        if ((short) (m.w(h0 + 0x8ac8) - 2) >= 0) m.w(h0 + 0x8ac8, 0);
        sound(0x11, m.w(h0 + 0x8ac8));
    }

    /** {@code h0_8acc} : accélère vers le haut à gauche. */
    void rampA(int obj) {
        m.w(obj + 0x12, m.w(obj + 0x12) - 2);
        m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        move2(obj);
        leaveOrShow(obj, -0x80);
    }

    /** {@code h0_8b0a} : comme {@link #rampA}, vy une trame sur deux ({@code h0_8b08}). */
    void rampB(int obj) {
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        m.w(h0 + 0x8b08, ~m.w(h0 + 0x8b08));
        if (m.w(h0 + 0x8b08) != 0) m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        move2(obj);
        leaveOrShow(obj, -0x80);
    }

    /** {@code h0_8b78} : avance, y = +$46 + table ($e000 = reboucler). */
    void jellyfish(int obj) {
        move(obj);
        short d0 = nextOf(obj, (short) 0xe000);
        m.w(obj + 0x1c, m.w(obj + 0x46) + d0);
        leaveOrShow(obj, -0x10);
    }

    /** {@code h0_8c1a} : y = table + $40 ; après un tour, l'image suit le sens vertical. */
    void hopper(int obj) {
        move(obj);
        int a1 = m.l(obj + 0x3e);
        if (m.w(a1) == (short) 0xe000) {
            m.w(obj + 0x46, 1);
            a1 = m.l(obj + 0x42);
            m.l(obj + 0x3e, a1);
        }
        short d0 = m.w(a1);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        m.w(obj + 0x1c, d0 + 0x40);
        if (pastLeft(obj, -0x10)) { remove(obj); return; }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        if (m.w(obj + 0x46) == 0) return;
        short prev = m.w(obj + 0x48);
        m.w(obj + 0x48, m.w(obj + 0x1c));
        int anim = h0 + ((short) (prev - m.w(obj + 0x1c)) < 0 ? 0x10bc8 : 0x10b9c);
        if (m.l(a2 + 0xa) == anim) return;
        m.l(a2 + 0x2a, anim);
    }

    /** {@code h0_8cf6} : attend, puis part à gauche ; lâche des bombes ({@code h0_727c}) en haut de l'écran. */
    void dropper(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.w(obj + 0x12, m.w(obj + 0x12) - 1);
            move(obj);
        }
        short d0 = nextOf(obj, (short) 0xe000);
        m.w(obj + 0x1c, d0 + 0x10);
        if ((short) (m.w(obj + 0x1c) - 0x64) < 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) - 1);
            if (m.w(obj + 0x48) < 0) {
                m.w(obj + 0x48, random(0x19) + 0xc);
                create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x18), h0 + 0x727c, 0);
            }
        }
        leaveOrShow(obj, -0x40);
    }

    /** {@code h0_8e30} : tête du serpent : historiques des y ({@code h0_8f58}) et des images ({@code h0_8ec8}). */
    void snakeHeadInit(int obj) {
        picture(obj, 0x10c0c);
        m.l(obj + 0x42, h0 + 0x9248);
        m.l(obj + 0x3e, h0 + 0x9248);
        m.l(h0 + 0x8ec4, h0 + 0x8ec8);
        m.l(h0 + 0x8ec0, m.l(obj + 0x1e));
        m.l(h0 + 0x8ebc, h0 + 0x8f58);
        m.l(h0 + 0x8eb8, 0x14);
    }

    /** {@code h0_8e72} : anneau : suit la tête avec un retard croissant dans les deux historiques. */
    void snakeRingInit(int obj) {
        picture(obj, 0x10c0c);
        m.l(obj + 0x42, h0 + 0x9248);
        m.l(h0 + 0x8ebc, m.l(h0 + 0x8ebc) + 8);
        m.l(obj + 0x3e, m.l(h0 + 0x8ebc));
        m.l(h0 + 0x8ec4, m.l(h0 + 0x8ec4) + m.l(h0 + 0x8eb8));
        m.l(h0 + 0x8eb8, m.l(h0 + 0x8eb8) - 4);
        m.l(obj + 0x46, m.l(h0 + 0x8ec4));
    }

    /** {@code h0_8ff8} : premier du serpent : ondule ; toutes les $24 trames, un projectile ({@code h0_74b6}). */
    void snakeLead(int obj) {
        move(obj);
        short d0 = nextOf(obj, (short) 0xe000);
        m.w(obj + 0x1c, d0 + m.w(h0 + 0x8fd8));
        if ((short) ((short) (scrollX() + 0x150) - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        show(obj);
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) >= 0) return;
        m.w(obj + 0x48, 0x24);
        create((short) (m.w(obj + 0x1a) + 0x20), (short) (m.w(obj + 0x1c) + 0x14), h0 + 0x74b6, 0);
    }

    /** {@code h0_9070} : queue du serpent : image selon le sens vertical (+$38 : y précédent). */
    void snakeTail(int obj) {
        move(obj);
        short d0 = (short) (nextOf(obj, (short) 0xe000) + m.w(h0 + 0x8fd8));
        m.w(obj + 0x1c, d0);
        pictureIfNew(obj, (short) (d0 - m.w(obj + 0x38)) < 0 ? 0x10c9c : 0x10cc0);
        m.w(obj + 0x38, m.w(obj + 0x1c));
        leaveRightOrShow(obj, 0x150);
    }

    /** {@code h0_90f0} : tête du serpent : tire, ondule et note y et image dans les historiques. */
    void snakeHead(int obj) {
        enemyFire(obj, 0x10, 0x10, 0x19, 2);
        move(obj);
        short d0 = (short) (nextOf(obj, (short) 0xe000) + m.w(h0 + 0x8fd8));
        m.w(obj + 0x1c, d0);
        pictureIfNew(obj, (short) (d0 - m.w(obj + 0x46)) < 0 ? 0x10c0c : 0x10c30);
        m.w(obj + 0x46, m.w(obj + 0x1c));
        if ((short) ((short) (scrollX() + 0x1d0) - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        for (int a3 = h0 + 0x8f54, i = 0; i < 0x23; i++, a3 -= 4) m.l(a3, m.l(a3 - 4));
        m.w(h0 + 0x8f58, m.w(obj + 0x1c));
        for (int a3 = h0 + 0x8f96, i = 0; i < 0x1f; i++, a3 -= 2) m.l(a3, m.l(a3 - 2));
        m.l(h0 + 0x8ec8, m.l(a2 + 0x18));
    }

    /** {@code h0_91c4} : anneau : y et image relus dans les historiques de la tête. */
    void snakeRing(int obj) {
        move(obj);
        m.w(obj + 0x1c, m.w(m.l(obj + 0x3e)));
        m.l(m.l(obj + 0x1e) + 0x2a, m.l(m.l(obj + 0x46)));
        leaveRightOrShow(obj, 0x150);
    }

    /** {@code h0_9276} : bombardier : hauteur du largage tirée de {@code h0_92ae}. */
    void bomberInit(int obj) {
        picture(obj, 0x10cf0);
        m.w(obj + 0x46, 0x55);
        m.l(obj + 0x42, h0 + 0x93ba);
        m.l(obj + 0x3e, h0 + 0x93ba);
        m.w(obj + 0x48, 0);
        int a0 = m.l(h0 + 0x92ae);
        m.w(obj + 0x14, m.w(a0));
        m.l(h0 + 0x92ae, a0 + 2);
    }

    /** {@code h0_92b8} : bombardier : attend, puis accélère à gauche et lâche sa bombe à la hauteur +$14. */
    void bomber(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            if (m.w(obj + 0x46) == -1) sound(0x30, 1);
            m.w(obj + 0x48, ~m.w(obj + 0x48));
            if (m.w(obj + 0x48) != 0) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
            move(obj);
            pathY(obj, 9);
            if (m.w(obj + 0x14) == m.w(obj + 0x1c)) {
                create((short) (m.w(obj + 0x1a) + 8), (short) (m.w(obj + 0x1c) + 0x10), h0 + 0x759a, 0);
                sound(0x18, 1);
            }
        }
        leaveOrShow(obj, -0x40);
    }

    /** {@code h0_9368} : bombe : tombe en accélérant ; explose au sol (y ≥ $c8). */
    void bomb(int obj) {
        move(obj);
        if (m.w(obj + 0x12) != (short) 0xfffa) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        if ((short) (m.w(obj + 0x1c) - 0xc8) < 0) return;
        crash(obj, -8, -8);
    }

    /** {@code h0_949a}… : image et table de y. */
    void pathInit2(int obj, int anim, int table) {
        picture(obj, anim);
        m.l(obj + 0x42, h0 + table);
        m.l(obj + 0x3e, h0 + table);
    }

    /** {@code h0_970e} : gerbe d'eau : vitesse au hasard, son $30 sur la voie libre. */
    void splashInit(int obj) {
        m.w(obj + 0x12, random(8) - 4);
        m.w(obj + 0x14, -(short) (random(0xb) + 0xb));
        picture(obj, 0x10e0c);
        m.w(obj + 0x46, 0);
        sound(0x30, m.w(h0 + 0x5d4c) != 0 ? 0 : 1);
    }

    /** {@code h0_9774} : gerbe : retombe ; en descente, autre image ; détruite en bas de l'écran. */
    void splash(int obj) {
        move2(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        int a2 = m.l(obj + 0x1e);
        if (m.w(obj + 0x14) >= 0) m.l(a2 + 0xa, h0 + 0x10e20);
        show(obj);
        if ((short) (m.w(obj + 0x1c) - 0xc8) < 0) return;
        if (m.w(obj + 0x14) < 0) return;
        crash(obj, 0, 0);
    }

    /** {@code h0_980e} : sous-marin : trajectoire (+$3e) qui recule peu à peu ; lâche des mines ({@code h0_727c}). */
    void sub(int obj) {
        m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if ((short) pathXYOnce(obj, (short) (scrollX() + m.w(obj + 0x48)), 0) < 0) { remove(obj); return; }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        if (m.w(obj + 0x14) >= 0) return;
        if (m.l(a2 + 0x18) != h0 + 0x10e2c) return;
        m.w(obj + 0x14, 0xa0);
        create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x18), h0 + 0x727c, 0);
    }

    /** {@code h0_98d0} : étincelle : monte en ralentissant ; s'éteint en haut ou dans le décor. */
    void spark(int obj) {
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        m.w(obj + 0x46, ~m.w(obj + 0x46));
        if (m.w(obj + 0x46) != 0) m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        move(obj);
        if ((short) (m.w(obj + 0x1c) - 0x10) < 0) { remove(obj); return; }
        show(obj);
        if (sceneryUnder(obj)) remove(obj);
    }

    /** {@code h0_a2fe} : sous-marin qui revient : trajectoire lue à l'envers, tire. */
    void subBack(int obj) {
        m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1);
        m.w(obj + 0x48, m.w(obj + 0x48) + 1);
        m.l(obj + 0x3e, m.l(obj + 0x3e) - 4);
        m.l(obj + 0x1a, m.l(m.l(obj + 0x3e)));
        m.w(obj + 0x1a, m.w(obj + 0x1a) + (short) (scrollX() + m.w(obj + 0x48)));
        if ((short) ((short) (scrollX() + 0x150) - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        if (m.l(a2 + 0x18) != h0 + 0x10e40) return;
        enemyFire(obj, 0, 0x10, 0x20, 2);
    }

    /** {@code h0_a360} / {@code h0_a36a} : poisson : vitesse et hauteur au hasard. */
    void fishInit(int obj, int wait) {
        m.w(obj + 0x46, wait);
        m.w(obj + 0x12, -(short) (random(6) + 4));
        m.w(obj + 0x1c, random(0x48) + 0x20);
        picture(obj, 0x10e54);
        m.w(obj + 0x48, 0);
    }

    /** {@code h0_a3b4} : poisson : après +$46 trames, plonge (une trame sur deux) et rebondit à y = $a0. */
    void fish(int obj) {
        move(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.w(obj + 0x48, ~m.w(obj + 0x48));
            if (m.w(obj + 0x48) != 0) m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        }
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (m.w(obj + 0x1c) - 0xa0) >= 0) m.w(obj + 0x14, m.w(obj + 0x14) - 2);
        leaveOrShow(obj, -0x10);
    }

    /** {@code h0_a424} : nageur : trajectoire (x relatif à son départ) ; au bout, s'en va ({@code h0_a46c}). */
    void swimmer(int obj) {
        if (pathXYOnce(obj, m.w(obj + 0x46), -0xc) != 0) {
            m.w(obj + 0x12, 0);
            m.w(h0 + 0xa4aa, ~m.w(h0 + 0xa4aa));
            m.w(obj + 0x46, m.w(h0 + 0xa4aa));
            m.l(obj, h0 + 0xa46c);
        }
        leaveOrShow(obj, -0x10);
    }

    /** {@code h0_a46c} : nageur qui s'en va à gauche, en montant ou en descendant (un sur deux). */
    void swimmerAway(int obj) {
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        move(obj);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 1);
        if (m.w(obj + 0x46) != 0) m.w(obj + 0x1c, m.w(obj + 0x1c) - 2);
        leaveOrShow(obj, -0x10);
    }

    /** {@code h0_aa36} : volcan : trajectoire ; crache de la lave ({@code h0_804a}) toutes les 5 trames. */
    void volcano(int obj) {
        int d0 = pathXYOnce(obj, (short) (scrollX() + 0x18), 8);
        if (m.w(h0 + 0x6bd6) != 0 || (short) d0 != 0) m.l(obj, h0 + 0xaa98);
        show(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, 4);
        create((short) (m.w(obj + 0x1a) + 0xe), (short) (m.w(obj + 0x1c) + 0x28), h0 + 0x804a, 0);
    }

    /** {@code h0_aac2} : goutte de lave : part vers le haut à gauche. */
    void lavaInit(int obj) {
        picture(obj, 0x10a90);
        short d0 = (short) (random(6) + 2);
        m.w(obj + 0x14, 0xfffd);
        m.w(obj + 0x12, -d0);
        m.w(obj + 0x46, 3);
        sound(0x1a, 1);
    }

    /** {@code h0_ab06} : goutte de lave : retombe (vy + 1 toutes les 4 trames) ; s'éteint dans le décor. */
    void lava(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.w(obj + 0x14, m.w(obj + 0x14) + 1);
            m.w(obj + 0x46, 3);
        }
        move2(obj);
        show(obj);
        if (pastLeft(obj, -8)) { remove(obj); return; }
        if (sceneryUnder(obj)) remove(obj);
    }

    /** {@code h0_b27c} / {@code h0_b2a4} : tourelle : trajectoire, $258 trames de vie. */
    void turretInit(int obj, int table) {
        m.l(obj + 0x42, h0 + 0xb4fa);
        m.l(obj + 0x3e, h0 + table);
        picture(obj, 0x10fa8);
        m.w(obj + 0x46, 0x258);
        m.w(obj + 0x48, 0);
    }

    /** {@code h0_b2cc} : tourelle : glisse en place (+$12 → 0), puis tire des projectiles visés ({@code h0_81a0}). */
    void turret(int obj) {
        pathXY(obj, (short) (m.w(obj + 0x12) + scrollX() + 8), -8);
        if (m.w(obj + 0x12) >= 0) m.w(obj + 0x12, m.w(obj + 0x12) - 4);
        if (m.w(obj + 0x12) < 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) - 1);
            if (m.w(obj + 0x48) < 0) {
                m.w(obj + 0x48, random(0x14) + 0x10);
                create((short) (m.w(obj + 0x1a) + 8), (short) (m.w(obj + 0x1c) + 8), h0 + 0x81a0, 0);
                picture(obj, 0x10fa8);
            }
        }
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.l(obj, h0 + 0xb374);
            m.w(obj + 0x12, 0);
            m.w(obj + 0x14, 0);
            m.w(obj + 0x46, 0);
        }
        int a2 = m.l(obj + 0x1e);
        show(obj);
        if (m.w(obj + 0x48) == 8) m.l(a2 + 0x2a, h0 + 0x10f74);
    }

    /** {@code h0_b3c0} : projectile visé : vitesse = 2 × écart au vaisseau / ($58, $50), au moins (2, 2). */
    void aimedInit(int obj) {
        picture(obj, 0x10fd4);
        int d2 = (m.w(h0 + 0x600) + 0x10) & 0xffff, d3 = (m.w(h0 + 0x604) + 0xa) & 0xffff;
        int d0 = m.uw(obj + 0x1a), d1 = m.uw(obj + 0x1c);
        boolean left = false, up = false;
        if ((short) (d2 - d0) < 0) { int t = d0; d0 = d2; d2 = t; left = true; }
        if ((short) (d3 - d1) < 0) { int t = d1; d1 = d3; d3 = t; up = true; }
        d2 = (((d2 - d0) & 0xffff) / 0x58 * 2) & 0xffff;
        d3 = (((d3 - d1) & 0xffff) / 0x50 * 2) & 0xffff;
        if (d2 == 0 && d3 == 0) { d2 = 2; d3 = 2; }
        if (left) d2 = -d2;
        if (up) d3 = -d3;
        m.w(obj + 0x12, d2);
        m.w(obj + 0x14, d3);
        sound(0x1a, 1);
    }

    /** {@code h0_b45c} : projectile visé : disparaît hors de l'écran ; détruit par le décor. */
    void aimed(int obj) {
        short x = m.w(obj + 0x1a);
        short d7 = (short) (scrollX() - 0x10);
        if ((short) (d7 - x) >= 0) { remove(obj); return; }
        d7 = (short) (d7 + 0x170);
        if ((short) (d7 - x) < 0) { remove(obj); return; }
        short y = m.w(obj + 0x1c);
        if (y < 0 || (short) (y - 0x140) >= 0) { remove(obj); return; }
        move2(obj);
        show(obj);
        int a1 = h1 + 0x2800 + ((m.uw(obj + 0x1a) >>> 4) << 1);
        a1 += m.uw(h0 + 0xee64 + (short) (2 * m.w(obj + 0x1c))) & ~1;
        if (m.w(a1 + 0x228) == 0) return;
        crash(obj, 0, -8);
    }

    /** {@code h0_b69c} : geyser : attend $32 trames sous l'écran, puis jaillit (voix $2f, fondu des couleurs). */
    void geyserRise(int obj) {
        m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) {
            m.w(obj + 0x1c, 0x150);
            show(obj);
            return;
        }
        m.w(obj + 0x46, 0xa);
        m.l(obj, h0 + 0xb708);
        m.w(obj + 0x1c, 8);
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x50);
        show(obj);
        soundSpeech(0x2f);
        m.w(h0 + 0x176c8, 2);
        fadeTo(h2 + 0x27d22, h2 + 0x27ca2, h2 + 0x276aa, 0x20);
    }

    /** {@code h0_25ce} : son joué comme une voix (voie 2, en flux). */
    void soundSpeech(int n) {
        m.w(h0 + 0x24d6, 1);
        m.b(h0 + 0x25a0, 0xff);
        play(n, 2);
    }

    /** {@code h0_25e2} : son ordinaire sans les tests d'entrée ({@code h0_aa0}). */
    void soundPlain(int n, int voice) {
        if (voice == 2 && m.l(h0 + 0x37e0) != 0) return;
        m.w(h0 + 0x25a0, 0);
        play(n, voice);
    }

    // la grue ({@code h0_7cba}) et sa chaîne ({@code h0_7d2c}…)
    //@init 0xa5d4 -> { picture(obj, 0x10eec); m.l(obj + 0x42, h0 + 0xa86e); m.l(obj + 0x3e, h0 + 0xa86e); m.w(obj + 0x12, m.w(obj + 0x1a)); m.w(obj + 0x14, m.w(obj + 0x1c)); m.w(obj + 0x46, 0x32); m.w(obj + 0x48, 0x1c2); }
    //@objet 0xa60a -> crane(obj);
    //@init 0xa78c -> { picture(obj, 0x10f00); m.w(obj + 0x46, 0x7d00); }
    //@objet 0xa7a0 -> chainLink(obj);
    //@objet 0xa7fa -> { m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) >= 0) { show(obj); return; } m.w(obj + 0x10, -1); flashWithParent(obj); simpleHit(obj, h0 + 0xd4ce); }

    /**
     * {@code h0_a60a} : la grue suit sa trajectoire ; elle calcule le pas de sa chaîne (du crochet en
     * ({@code h0_a730}, {@code h0_a732}) à elle, quart de l'écart) et lâche des charges ({@code h0_7f66}).
     * Sortie à gauche : elle et sa chaîne disparaissent.
     */
    void crane(int obj) {
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) m.w(h0 + 0x1a8, 1);
        pathXY(obj, m.w(obj + 0x12), m.w(obj + 0x14));
        if (pastLeft(obj, -0x58)) {
            remove(obj);
            for (int i = 0; i < 4; i++) remove(m.l(h0 + 0xa73c + 4 * i));
            return;
        }
        show(obj);
        int d0 = (m.w(obj + 0x1a) + 0x14) & 0xffff;
        m.w(h0 + 0xa734, d0);
        int d1 = (m.w(obj + 0x1c) + 0x54) & 0xffff;
        m.w(h0 + 0xa738, d1);
        int d2 = (m.w(h0 + 0xa730) - d0) & 0xffff, d3 = (m.w(h0 + 0xa732) - d1) & 0xffff;
        boolean neg = (short) d2 < 0;
        if (neg) d2 = -d2 & 0xffff;
        d2 = d2 / 4;
        d3 = d3 / 4;
        if (neg) d2 = -d2;
        m.w(h0 + 0xa736, d2);
        m.w(h0 + 0xa73a, d3);
        m.w(h0 + 0xa72e, 0x18 - d3);
        m.w(h0 + 0xa72c, m.uw(obj + 0x1c) / 0xd);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, random(0x28) + 0x14);
        picture(obj, 0x10eec);
        create((short) (m.w(obj + 0x1a) - 8), (short) (m.w(obj + 0x1c) + 0x27), h0 + 0x7f66, 0);
    }

    /** {@code h0_a7a0} : maillon n° +$12 (1 à 3) de la chaîne, placé pas à pas du crochet vers la grue. */
    void chainLink(int obj) {
        short y = m.w(h0 + 0xa738);
        m.w(h0 + 0xa738, y + m.w(h0 + 0xa73a));
        m.w(obj + 0x1c, y);
        short x = m.w(h0 + 0xa734);
        m.w(h0 + 0xa734, x + m.w(h0 + 0xa736));
        m.w(obj + 0x1a, x);
        int k = m.uw(obj + 0x12);
        int d0 = k * m.uw(h0 + 0xa72e);
        if (k == 3) d0 -= m.w(h0 + 0xa72c);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d0);
        show(obj);
    }
