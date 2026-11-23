    // ------------------------------------------------------------------ niveau 5 : ennemis

    //@coup 0x7d28 -> { flashWithParent(obj); simpleHit(obj, shot); }
    //@coup 0x7d52 -> { flashWithParent(obj); debrisHitAt(obj, shot, 0, 0, 3); }
    //@coup 0x7d82 -> { flash(obj); debrisHitAt(obj, shot, 0x10, 0x10, 2); }
    //@coup 0x7d9c -> coreHit5(obj, shot);
    //@coup 0x7e04 -> bossHit5(obj, shot);
    //@init 0x7f42 -> rowInit(obj, 0x805c, 0xee96, 0x7f7e);
    //@init 0x7f82 -> rowInit(obj, 0x811c, 0xeec2, 0x7fbe);
    //@init 0x7fc2 -> rowInit(obj, 0x81e8, 0xef06, 0x7ff8);
    //@objet 0x7ffc -> { if (rowPathY(obj, 0x18)) m.l(obj, h0 + 0x8036); move(obj); leaveOrShow(obj, -0x20); }
    //@objet 0x8036 -> { move(obj); leaveOrShow(obj, -0x20); }
    //@init 0x82a8 -> { picture(obj, 0xef2a); m.w(obj + 0x46, 0); }
    //@objet 0x82ba -> gunship(obj, 0x88, 0x88, 0xc0, 0x834e);
    //@objet 0x834e -> gunshipRun(obj, 0x82ba);
    //@objet 0x83b8 -> gunship(obj, 0x1c, 0x20, 0x58, 0x844c);
    //@objet 0x844c -> gunshipRun(obj, 0x83b8);
    //@objet 0x84b6 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); move(obj); leaveOrShow(obj, -0x80); }
    //@init 0x84e0 -> { picture(obj, 0xef72); sound(0x15, 1); }
    //@objet 0x8500 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); move(obj); leaveOrShow(obj, -0x40); }
    //@init 0x852a, 0x8598 -> { picture(obj, 0xf22a); sound(0x15, 1); }
    //@objet 0x854a -> bossFlame(obj, 4);
    //@objet 0x85b8 -> bossFlame(obj, 0x51);
    //@init 0x8606 -> { m.w(h0 + MAX_OBJECTS, 7); picture(obj, 0xef9e); m.w(obj + 0x12, -(short) (random(8) + 4)); m.w(obj + 0x1c, random(0xb2) + 0x26); }
    //@init 0x864e -> { picture(obj, 0xef9e); m.w(obj + 0x12, -(short) (random(8) + 4)); m.w(obj + 0x1c, random(0x8e) + 0x2e); }
    //@objet 0x868e -> { move(obj); leaveOrShow(obj, -0x20); }
    //@init 0x86b4 -> { picture(obj, 0xefd2); m.l(obj + 0x42, h0 + 0x87cc); m.l(obj + 0x3e, h0 + 0x87cc); m.w(obj + 0x46, 0xc); }
    //@objet 0x86d8 -> wave5(obj);
    //@init 0x874c -> bomberInit5(obj);
    //@objet 0x879a -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14)); move(obj); leaveOrShow(obj, -0x20); }
    //@init 0x8822 -> { m.l(obj + 0x3e, h0 + 0x88ac); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x14); picture(obj, 0xf032); m.l(obj + 0x42, h0 + 0x88ac); m.w(obj + 0x46, 0); }
    //@init 0x883e -> { m.l(obj + 0x3e, h0 + 0x88fc); picture(obj, 0xf076); m.l(obj + 0x42, h0 + 0x88ac); m.w(obj + 0x46, 0); }
    //@objet 0x8862 -> { move(obj); m.w(obj + 0x1c, m.w(obj + 0x46) + nextIn(obj, 0x3e, 0x42, 2) + 4); leaveOrShow(obj, -0x20); }
    //@init 0x8952 -> { picture(obj, 0xf0ba); m.w(obj + 0x46, 0x32); }
    //@objet 0x8966 -> spinner(obj);
    //@objet 0x89be -> spinnerFire(obj);
    //@init 0x8a0e -> { m.w(obj + 0x1a, m.w(obj + 0x1a) + 0x40); picture(obj, 0xf122); m.w(obj + 0x46, 0xe1); m.l(obj + 0x42, h0 + 0x8b5c); m.l(obj + 0x3e, h0 + 0x8b3a); m.w(obj + 0x48, random(0x19)); }
    //@objet 0x8a4e -> dropper5(obj);
    //@init 0x8af0 -> { picture(obj, 0xf12e); sound(0x17, 1); }
    //@objet 0x8b0e -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); move(obj); leaveOrShow(obj, -0x20); }
    //@init 0x8b8e -> { picture(obj, 0xf13a); m.w(obj + 0x46, 0); m.w(obj + 0x48, 0); }
    //@objet 0x8ba4 -> diveBomber(obj);
    //@objet 0x8c1a -> diveBomberFall(obj);
    //@init 0x8cca -> ringInit(obj, 0x8eb4);
    //@init 0x8d14 -> ringInit(obj, 0x8db4);
    //@objet 0x8d5e -> ring(obj);
    //@init 0x9440 -> { picture(obj, 0xf18e); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x10); m.w(obj + 0x1c, 0x130); }
    //@objet 0x945a -> fountain(obj);
    //@init 0x94b0 -> boss5Init(obj);
    //@objet 0x94f8 -> boss5(obj);
    //@objet 0x961c -> { m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) < 0) { m.l(obj + 0xc, h0 + 0x7d06); m.l(obj + 8, h0 + 0x7e04); m.l(obj, h0 + 0x9646); } show(obj); }
    //@objet 0x9646 -> boss5Wander(obj);

    /** {@code h0_5f20} : y = mot +2 de la table +$3e, plus dy ; au bout ($ff80), elle repart (+$42) et y ne change pas : vrai. */
    boolean rowPathY(int obj, int dy) {
        int a1 = m.l(obj + 0x3e);
        short d3 = m.w(a1 + 2);
        if (d3 == (short) 0xff80) { m.l(obj + 0x3e, m.l(obj + 0x42)); return true; }
        m.l(obj + 0x3e, a1 + 4);
        m.w(obj + 0x1c, d3 + dy);
        return false;
    }

    /** Formation en ligne : table {@code path} décalée de {@code counter} (+$10 à chaque objet). */
    void rowInit(int obj, int path, int anim, int counter) {
        m.l(obj + 0x3e, h0 + path);
        m.l(obj + 0x42, h0 + path);
        picture(obj, anim);
        m.w(obj + 0x46, 0);
        m.l(obj + 0x3e, m.l(obj + 0x3e) + m.l(h0 + counter));
        m.l(h0 + counter, m.l(h0 + counter) + 0x10);
    }

    /**
     * {@code h0_82ba} / {@code h0_83b8} : vaisseau qui recule avec le défilement jusqu'à x = écran + $d2,
     * puis, au bout d'un délai au hasard, fonce vers le vaisseau (y borné à [lo, hi[, {@code min} sinon).
     */
    void gunship(int obj, int lo, int min, int hi, int next) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 2);
        if ((short) ((short) (scrollX() + 0xd2) - m.w(obj + 0x1a)) >= 0) {
            m.w(obj + 0x1a, m.w(obj + 0x1a) + 2);
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            if (m.w(obj + 0x46) < 0) {
                m.w(obj + 0x46, random(0x4b) + 8);
                short d0 = (short) (m.w(h0 + 0x6ec) - 0x1c), d1 = (short) (m.w(h0 + 0x6f0) - 8);
                if ((short) (d1 - lo) < 0) d1 = (short) min;
                if ((short) (d1 - hi) >= 0) d1 = (short) hi;
                m.w(obj + 0x32, d0);
                m.w(obj + 0x34, d1);
                m.l(obj + 0x3a, h0 + next);
                m.l(obj, h0 + 0x5da0);
                m.w(obj + 0x36, 6);
                m.w(obj + 0x38, 6);
            }
        }
        show(obj);
    }

    /** {@code h0_834e} / {@code h0_844c} : charge vers la droite (+8) ; au bord, revient et tire ({@code h0_73b4}). */
    void gunshipRun(int obj, int back) {
        if (m.w(h0 + 0x6ae4) != 0) { m.w(obj + 0x12, 0); m.l(obj, h0 + 0x84b6); }
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 8);
        if ((short) ((short) (scrollX() + 0xe0) - m.w(obj + 0x1a)) >= 0) { show(obj); return; }
        m.l(obj, h0 + back);
        show(obj);
        create((short) (m.w(obj + 0x1a) + 0x36), (short) (m.w(obj + 0x1c) + 0x14), h0 + 0x73b4, 0);
    }

    /** {@code h0_854a} / {@code h0_85b8} : flamme du boss : accélère vers la gauche ; tant que vx ≥ -6, collée au boss. */
    void bossFlame(int obj, int dy) {
        m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        move(obj);
        if (pastLeft(obj, -0x40)) { remove(obj); return; }
        if ((short) (m.w(obj + 0x12) + 6) >= 0) {
            m.w(obj + 0x1a, m.w(h0 + 0x96b8) - 0x10);
            m.w(obj + 0x1c, m.w(h0 + 0x96ba) + dy);
        }
        show(obj);
    }

    /** {@code h0_86d8} : ondule (table +$3e) en avançant ; tire ({@code h0_75bc}) toutes les $b trames. */
    void wave5(int obj) {
        m.w(obj + 0x1c, nextIn(obj, 0x3e, 0x42, 2) + 0xc);
        move(obj);
        if (pastLeft(obj, -0x50)) { remove(obj); return; }
        show(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.w(obj + 0x46, 0xa);
        create((short) (m.w(obj + 0x1a) - 8), (short) (m.w(obj + 0x1c) + 0xf), h0 + 0x75bc, 0);
    }

    /** {@code h0_874c} : vy pris dans la table {@code h0_8792} (pointeur {@code h0_878e}, fin $ff80) ; bruit $15. */
    void bomberInit5(int obj) {
        picture(obj, 0xefde);
        m.l(h0 + 0x878e, m.l(h0 + 0x878e) + 2);
        int a0 = m.l(h0 + 0x878e);
        if (m.w(a0) == (short) 0xff80) { a0 = h0 + 0x8792; m.l(h0 + 0x878e, a0); }
        m.w(obj + 0x14, m.w(a0));
        sound(0x15, 2);
    }

    /** {@code h0_8966} : toupie : ralentit une fois +$46 sous $1f40 ; au bout du compte, s'arrête pour tirer. */
    void spinner(int obj) {
        if ((short) (m.w(obj + 0x46) - 0x1f40) >= 0) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        move(obj);
        if (pastLeft(obj, -0x20)) { remove(obj); return; }
        show(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.l(obj, h0 + 0x89be);
        picture(obj, 0xf0c6);
        m.w(obj + 0x46, 0xc);
        show(obj);
        spinnerFire(obj);
    }

    /** {@code h0_89be} : à mi-course ($46 = 6), un tir ({@code h0_73b4}) ; ensuite, repart ({@code h0_8966}). */
    void spinnerFire(int obj) {
        show(obj);
        if (m.w(obj + 0x46) == 6)
            create((short) (m.w(obj + 0x1a) + 7), (short) (m.w(obj + 0x1c) + 7), h0 + 0x73b4, 0);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        m.l(obj, h0 + 0x8966);
        m.w(obj + 0x46, 0x3e80);
    }

    /** {@code h0_8a4e} : suit une table de y ; part vers la gauche au bout de $e1 trames ; en haut, lâche des bombes ({@code h0_7846}). */
    void dropper5(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.w(obj + 0x12, m.w(obj + 0x12) - 1);
            m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        }
        int a1 = m.l(obj + 0x3e);
        short d0 = m.w(a1);
        if (d0 == (short) 0xe000) { a1 = m.l(obj + 0x42); m.l(obj + 0x3e, a1); d0 = m.w(a1); }
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        m.w(obj + 0x1c, d0 + 0x30);
        if ((short) (m.w(obj + 0x1c) - 0x64) < 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) - 1);
            if (m.w(obj + 0x48) < 0) {
                m.w(obj + 0x48, random(0x19) + 0xc);
                create(m.w(obj + 0x1a), (short) (m.w(obj + 0x1c) + 0x18), h0 + 0x7846, 0);
            }
        }
        leaveOrShow(obj, -0x40);
    }

    /** {@code h0_8ba4} : ralentit une trame sur deux ; passé le vaisseau (x + $28), plonge vers lui ({@code h0_8c1a}). */
    void diveBomber(int obj) {
        m.w(obj + 0x46, ~m.w(obj + 0x46));
        if (m.w(obj + 0x46) != 0) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        move(obj);
        if ((short) ((short) (m.w(h0 + 0x6ec) + 0x28) - m.w(obj + 0x1a)) >= 0) {
            if ((short) (m.w(h0 + 0x6f2) - m.w(obj + 0x1c)) >= 0) {
                m.w(obj + 0x58, 1);
                picture(obj, 0xf16a);
            } else {
                m.w(obj + 0x58, -1);
                picture(obj, 0xf146);
            }
            m.l(obj, h0 + 0x8c1a);
        }
        leaveOrShow(obj, -0x20);
    }

    /** {@code h0_8c1a} : plongée : vx → 0, vy ± 1 toutes les 3 trames ; s'écrase sur le décor (deux rangées). */
    void diveBomberFall(int obj) {
        if (m.w(obj + 0x12) != 0) m.w(obj + 0x12, m.w(obj + 0x12) - 1);
        short d0 = m.w(obj + 0x58);
        m.w(obj + 0x48, m.w(obj + 0x48) + 1);
        if ((short) (m.w(obj + 0x48) - 3) >= 0) {
            m.w(obj + 0x48, 0);
            m.w(obj + 0x14, m.w(obj + 0x14) + d0);
        }
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if (m.w(obj + 0x1c) < 0 || (short) (m.w(obj + 0x1c) - 0x120) >= 0 || pastLeft(obj, -0x20)) { remove(obj); return; }
        show(obj);
        int a1 = h1 + 0x2800 + ((((m.uw(obj + 0x1a) + 0x10) & 0xffff) >>> 4) << 1);
        a1 += m.w(h0 + 0xcaae + (short) (2 * (short) (m.w(obj + 0x1c) + 0x28)));
        if (m.w(a1) == 0 && m.w(a1 - 0x450) == 0) return;
        crash(obj, -8, 0);
    }

    /** {@code h0_8cca} / {@code h0_8d14} : maillon d'anneau : table de positions {@code h0_8fb8} (+$68 par maillon). */
    void ringInit(int obj, int anims) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 4);
        m.w(obj + 0x1c, m.w(obj + 0x1c) - 4);
        picture(obj, anims);
        m.l(obj + 0x60, h0 + anims);
        m.l(obj + 0x42, h0 + 0x8fbc);
        m.l(obj + 0x3e, m.l(h0 + 0x8fb8));
        m.l(h0 + 0x8fb8, m.l(h0 + 0x8fb8) + 0x68);
        m.w(obj + 0x58, m.w(obj + 0x1a));
        m.w(obj + 0x5c, m.w(obj + 0x1c));
    }

    /** {@code h0_8d5e} : maillon : suit sa table autour de (+$58, +$5c) ; image tournée vers le centre ({@code h0_8fb4}). */
    void ring(int obj) {
        pathXY(obj, m.w(obj + 0x58), m.w(obj + 0x5c));
        show(obj);
        int dir = direction((m.w(obj + 0x1a) + 0x10) & 0xffff, (m.w(obj + 0x1c) + 0x10) & 0xffff,
                m.uw(h0 + 0x8fb4), m.uw(h0 + 0x8fb6));
        m.l(m.l(obj + 0x1e) + 0x2a, m.l(obj + 0x60) + ((short) dir << 4));
    }

    /** {@code h0_945a} : jet : retombe (vy + 1) ; en montant sous y = $da, caché (affichage + $c8). */
    void fountain(int obj) {
        move2(obj);
        m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        if (pastLeft(obj, -0x20)) { remove(obj); return; }
        show(obj);
        if (m.w(obj + 0x14) >= 0) return;
        if ((short) (m.w(obj + 0x1c) - 0xda) < 0) return;
        int a2 = m.l(obj + 0x1e);
        m.w(a2 + 2, m.w(a2 + 2) + 0xc8);
    }

    /** {@code h0_94b0} : boss du niveau 5 : trois tables (x +$3e, décalage +$58, y +$60). */
    void boss5Init(int obj) {
        picture(obj, 0xf1ca);
        m.l(obj + 0x58, h0 + 0x96bc);
        m.l(obj + 0x5c, h0 + 0x96bc);
        m.l(obj + 0x42, h0 + 0x99a8);
        m.l(obj + 0x3e, h0 + 0x99a8);
        m.l(obj + 0x60, h0 + 0x9a3a);
        m.l(obj + 0x64, h0 + 0x9a3a);
        m.w(obj + 0x48, 0x64);
        m.w(obj + 0x14, 0);
    }

    /**
     * {@code h0_94f8} : boss du niveau 5 : si le vaisseau entre dans sa gueule (x à moins de $43 à droite,
     * y dans [y + $17, y + $43[), il s'ouvre ({@code h0_961c}) ; sinon il suit ses tables et crache tour à
     * tour deux flammes ({@code h0_7bd4} / {@code h0_7b52}) toutes les $15 trames. Position notée en {@code h0_96b8}.
     */
    void boss5(int obj) {
        short px = m.w(h0 + 0x6ec), py = m.w(h0 + 0x6f0);
        short d0 = m.w(obj + 0x1a);
        if ((short) (d0 - px) < 0 && (short) ((short) (d0 + 0x43) - px) >= 0) {
            short y0 = (short) (m.w(obj + 0x1c) + 0x17);
            if ((short) (y0 - py) < 0 && (short) ((short) (y0 + 0x2c) - py) >= 0) {
                m.l(obj, h0 + 0x961c);
                picture(obj, 0xf1d6);
                m.w(obj + 0x46, 0xc);
                show(obj);
                return;
            }
        }
        if (m.w(obj + 0x12) >= 0) m.w(obj + 0x12, m.w(obj + 0x12) - 4);
        m.w(obj + 0x46, nextIn(obj, 0x58, 0x5c, 4));
        short x = nextIn(obj, 0x3e, 0x42, 2);
        m.w(obj + 0x1a, x + m.w(obj + 0x46) + scrollX() - 0x30 + m.w(obj + 0x12));
        m.w(obj + 0x1c, nextIn(obj, 0x60, 0x64, 2) + 0x18);
        m.w(obj + 0x48, m.w(obj + 0x48) - 1);
        if (m.w(obj + 0x48) < 0) {
            m.w(obj + 0x48, 0x14);
            m.w(obj + 0x14, ~m.w(obj + 0x14));
            create((short) (m.w(obj + 0x1a) - 0x10), (short) (m.w(obj + 0x1c) + 4),
                    h0 + (m.w(obj + 0x14) != 0 ? 0x7bd4 : 0x7b52), 0);
        }
        show(obj);
        m.w(h0 + 0x96b8, m.w(obj + 0x1a));
        m.w(h0 + 0x96ba, m.w(obj + 0x1c));
    }

    /** {@code h0_9646} : boss ouvert : erre vers un point au hasard de l'écran ({@code h0_5da0}, pas de 1). */
    void boss5Wander(int obj) {
        short d0 = (short) (random(0xe0) + scrollX());
        if (m.w(h0 + 0x294) != 0) d0 += 0x60;
        m.w(obj + 0x32, d0);
        d0 = (short) (random(0xa0) + 0x20);
        if (m.w(h0 + 0x294) != 0) d0 += 0x40;
        m.w(obj + 0x34, d0);
        m.w(obj + 0x36, 1);
        m.w(obj + 0x38, 1);
        m.l(obj + 0x3a, h0 + 0x9646);
        m.l(obj, h0 + 0x5da0);
        show(obj);
    }

    /**
     * {@code h0_7d9c} : cœur : ne compte que si le vaisseau est à droite de {@code h0_6d76} ; détruit,
     * tous les objets reçoivent un coup mortel.
     */
    void coreHit5(int obj, int shot) {
        if (Integer.compareUnsigned(m.uw(h0 + 0x6d76), m.uw(h0 + 0x6ec)) > 0) return;
        flash(obj);
        if (simpleHit(obj, shot) == 0) return;
        for (int i = 0; i < 16; i++) {
            int o = m.l(h0 + SLOTS + 4 * i);
            if (o == 0) continue;
            m.w(o + 0x10, -1);
            simpleHit(o, h0 + 0xb0c0);
        }
    }

    /** {@code h0_7e04} : coup sur le boss ouvert ; détruit : fin du niveau (+5000 points, fondu). */
    void bossHit5(int obj, int shot) {
        flash(obj);
        if (debrisHitAt(obj, shot, 0x10, 0x18, 3) == 0) return;
        m.l(h0 + 0x2d8, 0x64);
        m.l(h0 + 0x75c, m.l(h0 + 0x75c) + 0x1388);
        m.w(h0 + 0x2e6, 0);
        m.w(h0 + FADE_RATE, 1);
        fadeTo(h2 + 0x1b8c6, h2 + 0x1b886, h2 + 0x1b46a, 0x20);
    }
