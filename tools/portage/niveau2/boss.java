    // ------------------------------------------------------------------ niveau 2 : boss (trois parties)

    //@coup 0x17a2 -> { }                                                   // morceau du vaisseau : rts
    //@init 0xb764 -> { m.l(obj + 0x42, h0 + 0xbf56); m.l(obj + 0x3e, h0 + 0xbf56); m.w(obj + 0x1a, scrollX() + 0x1c8); m.w(obj + 0x12, 0x2e); picture(obj, 0x11088); m.w(obj + 0x46, 0x96); }
    //@objet 0xb79c -> bossCore2(obj);
    //@init 0xb902 -> picture(obj, 0x11088);
    //@objet 0xb910 -> { bossLifePicture(obj, 0xbef6); bossFollow(obj, 0x28); }
    //@objet 0xb992 -> { bossLifePicture(obj, 0xbf12); bossFollow(obj, 0x44); }
    //@objet 0xba14 -> bossStop(obj);
    //@objet 0xba92 -> bossFlash(obj);
    //@objet 0xbcec -> { show(obj); m.w(obj + 0x12, m.w(obj + 0x12) - 1); if (m.w(obj + 0x12) >= 0) return; m.l(obj, h0 + 0xb79c); m.l(h0 + 0xbf36, h0 + 0xc104); }
    //@objet 0xbd12 -> show(obj);
    //@objet 0xbd1e -> bossOpen(obj);
    //@init 0xbdce -> bossDebrisInit(obj, 0x14, 0xa);
    //@init 0xbe00 -> bossDebrisInit(obj, 0xc, 6);
    //@objet 0xbe32 -> bossDebris(obj);
    //@init 0xbe9e -> picture(obj, 0x1118c);
    //@objet 0xbeac -> { move2(obj); leaveOrShow(obj, -0x20); }

    /** Image d'une partie du boss selon sa vie (table de 7 images, une par tranche de $fa) ; bruit quand elle change. */
    void bossLifePicture(int obj, int table) {
        int life = m.uw(obj + 0x10);
        if ((short) (life - 1) < 0) return;
        int idx = (short) (divu(life, 0xfa) & 0xffff) * 4;
        int a2 = m.l(obj + 0x1e);
        int a4 = m.l(h0 + table + (short) idx);
        if (a4 != m.l(a2 + 0xa) && m.w(h0 + 0x6ea4) != 0) {
            soundPlain(0x14, 0);
            soundPlain(0x14, 1);
        }
        m.l(a2 + 0xa, m.l(h0 + table + (short) idx));
    }

    /** Parties 2 et 3 : collées sous le cœur ({@code h0_bf3e}), décalées de dy. */
    void bossFollow(int obj, int dy) {
        m.l(obj + 0x1a, m.l(m.l(h0 + 0xbf3e) + 0x1a));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        show(obj);
    }

    /**
     * {@code h0_b79c} : cœur du boss : ondule (table +$3e) ; suit en x la table {@code h0_bf36} ;
     * au bout, s'arrête ({@code h0_ba14}) ; lâche des grappes ({@code h0_83da}, {@code h0_844c}).
     */
    void bossCore2(int obj) {
        bossLifePicture(obj, 0xbeda);
        short d0 = nextOf(obj, (short) 0xff80);
        m.w(obj + 0x1c, d0 + 0x12);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            int a1 = m.l(h0 + 0xbf36);
            short x = m.w(a1);
            if (x != (short) 0xff80) {
                x = (short) (x + scrollX() + 0xe);
                m.l(h0 + 0xbf36, a1 + 4);
                m.w(obj + 0x1a, x);
            } else {
                m.l(obj, h0 + 0xba14);
                m.w(obj + 0x46, random(0x32) + 0x64);
            }
        } else {
            m.l(h0 + 0xbf36, h0 + 0xbfec);
        }
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) {
            m.w(obj + 0x48, random(0x19) + 0x32);
            create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x2c), h0 + 0x83da, 0);
            sound(0x17, 1);
            create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x38), h0 + 0x844c, 0);
        }
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        if (m.w(obj + 0x12) >= 0) m.w(obj + 0x1a, m.w(obj + 0x1a) - 2);
        show(obj);
    }

    /** {@code h0_ba14} : le boss s'arrête : images notées ({@code h0_bf3a}…), les trois parties clignotent. */
    void bossStop(int obj) {
        int core = m.l(h0 + 0xbf3e);
        m.w(core + 0x14, 2);
        int a1 = m.l(core + 0x1e);
        m.l(h0 + 0xbf3a, m.l(a1 + 0x12));
        m.l(h0 + 0xbf4a, m.l(a1 + 0xa));
        m.l(h0 + 0xbf4e, m.l(m.l(m.l(h0 + 0xbf42) + 0x1e) + 0xa));
        m.l(h0 + 0xbf52, m.l(m.l(m.l(h0 + 0xbf46) + 0x1e) + 0xa));
        m.l(m.l(h0 + 0xbf3e), h0 + 0xba92);
        m.w(m.l(h0 + 0xbf3e) + 0x12, 0);
        m.l(m.l(h0 + 0xbf42), h0 + 0xbd12);
        m.l(m.l(h0 + 0xbf46), h0 + 0xbd12);
        show(obj);
    }

    /**
     * {@code h0_ba92} : les parties sont cachées ; au bout de +$14 trames, le boss s'ouvre
     * ({@code h0_bd1e}, image {@code h0_1538c}) et son image est recopiée au blitter dans {@code h3_43b22}.
     */
    void bossFlash(int obj) {
        for (int p : new int[]{0xbf3e, 0xbf42, 0xbf46}) {
            int a2 = m.l(m.l(h0 + p) + 0x1e);
            m.l(a2 + 0x12, 0);
            m.l(a2 + 0x44, 0);
        }
        show(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        if (m.w(obj + 0x14) != 0) return;
        m.l(obj, h0 + 0xbd1e);
        m.w(obj + 0x14, 0xc8);
        for (int p : new int[]{0xbf3e, 0xbf42, 0xbf46}) m.l(m.l(m.l(h0 + p) + 0x1e) + 0x2a, h0 + 0x1538c);
        int d0 = m.l(h0 + 0xbf3a) - (h3 + 0x31ba2);
        if (d0 < 0) d0 = m.l(h0 + 0xbf3a) - (h3 + 0x1fc22);
        int a1 = h3 + 0x43b22 + d0, a0 = m.l(h0 + 0xbf3a);
        m.customL(0x44, 0xffffffff);
        m.customL(0x40, 0x09f00000);
        m.custom(0x64, 0x1e);
        m.custom(0x66, 0x1e);
        for (int i = 0; i < 5; i++, a0 += 0x3980, a1 += 0x3980) {
            m.customL(0x50, a0);
            m.customL(0x54, a1);
            m.custom(0x58, 0x1c08);
        }
    }

    /**
     * {@code h0_bd1e} : boss ouvert : lâche des débris ({@code h0_84be} / {@code h0_8530}) ; au bout de
     * $c8 trames, se referme ({@code h0_bbaa}).
     */
    void bossOpen(int obj) {
        m.w(obj + 0x14, m.w(obj + 0x14) - 1);
        if (m.w(obj + 0x14) == 0) { bossClose(); return; }
        if (m.w(obj + 0x14) < 0) { show(obj); return; }
        show(obj);
        if ((short) (m.w(obj + 0x14) - 0x32) < 0) return;
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        if (m.w(obj + 0x12) >= 0) return;
        copyBytes(h0 + 0x8684, h0 + 0x86c0, 30);
        m.w(obj + 0x12, random(2));
        short x = (short) (m.w(obj + 0x1a) + 0x18), y = (short) (m.w(obj + 0x1c) + 0xa);
        int def = 0x84be;
        m.w(h0 + 0xbdcc, ~m.w(h0 + 0xbdcc));
        if (m.w(h0 + 0xbdcc) != 0) {
            def = 0x8530;
            y = (short) (y + 0x46);
        }
        create(x, y, h0 + def, 0);
        sound(0x17, m.w(h0 + 0x5d4c) != 0 ? 0 : 1);
    }

    /** Recopie de n octets (mots longs puis un mot, comme les {@code move.l (a2)+,(a1)+} d'origine). */
    private void copyBytes(int src, int dst, int n) {
        int i = 0;
        for (; i + 4 <= n; i += 4) m.l(dst + i, m.l(src + i));
        if (i < n) m.w(dst + i, m.w(src + i));
    }

    /**
     * {@code h0_bbaa} : le boss se referme : il repart ({@code h0_bcec}), les parties reprennent leur
     * image, et le décor sous lui est redessiné : 14 × 8 cases recopiées de la planche ({@code h1_0}) dans
     * l'écran ({@code h0_13f00}), aux positions {@code h0_bf2e} / {@code h0_bf32} de la carte.
     */
    void bossClose() {
        int a1 = m.l(h0 + 0xbf3e);
        m.l(a1, h0 + 0xbcec);
        m.w(a1 + 0x12, 4);
        m.w(a1 + 0x36, 1);
        m.l(m.l(a1 + 0x1e) + 0x2a, m.l(h0 + 0xbf4a));
        a1 = m.l(h0 + 0xbf42);
        m.l(a1, h0 + 0xb910);
        m.l(m.l(a1 + 0x1e) + 0x2a, m.l(h0 + 0xbf4e));
        a1 = m.l(h0 + 0xbf46);
        m.l(a1, h0 + 0xb992);
        m.l(m.l(a1 + 0x1e) + 0x2a, m.l(h0 + 0xbf52));
        int a5 = m.l(h0 + 0xbf2e), a6 = m.l(h0 + 0xbf32) - 0x568;
        for (int row = 0; row < 0xe; row++) {
            int a3 = a5;
            a5 += 0x2e0;
            a6 += 0x568;
            for (int col = 0; col < 8; col++, a3 += 2) {
                int tile = m.w(a6) & 0x3ff;
                a6 += 2;
                int a0 = m.l(h1 + (short) (tile * 4));
                int dst = a3 + h0 + 0x13f00;
                for (int plane = 0; plane < 5; plane++, dst += 0x3980, a0 += 0x5000)
                    for (int k = 0; k < 16; k++) m.w(dst + 0x2e * k, m.w(a0 + 0x28 * k));
            }
        }
        copyBytes(h0 + 0x8684, h0 + 0x86c0, 30);
    }

    /** {@code h0_bdce} / {@code h0_be00} : débris du boss : part vers le haut à gauche. */
    void bossDebrisInit(int obj, int spread, int min) {
        m.w(obj + 0x46, 0);
        picture(obj, 0x11198);
        m.w(obj + 0x14, 0xfffc);
        m.w(obj + 0x12, -(short) (random(spread) + min));
    }

    /** {@code h0_be32} : débris : freine en x et retombe une trame sur deux ; détruit en bas ou à gauche. */
    void bossDebris(int obj) {
        move2(obj);
        m.b(obj + 0x46, ~m.u8(obj + 0x46));
        if (m.u8(obj + 0x46) != 0 && m.w(obj + 0x12) != 0) m.w(obj + 0x12, m.w(obj + 0x12) + 1);
        m.b(obj + 0x47, ~m.u8(obj + 0x47));
        if (m.u8(obj + 0x47) != 0) m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        if ((short) (m.w(obj + 0x1c) - 0xc8) >= 0 || pastLeft(obj, -0x20)) { crash(obj, -8, -8); return; }
        show(obj);
    }
