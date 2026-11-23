package px.engine.l2;

import px.engine.Mem;

/**
 * Niveau 1 : routines du code d'origine traduites en Java, sur la mémoire {@link Mem} disposée comme
 * l'original. Les noms {@code hN_xxxx} des commentaires sont ceux des listings de
 * {@code gradle coverage} (hunk N, décalage xxxx) ; chaque routine est vérifiée par le test de
 * parité qui la compare, appel par appel, au code d'origine.
 *
 * <p>Objets (ennemis, tirs ennemis, explosions…) : 16 emplacements ({@code h0_517e}, pointeurs vers
 * des structures de {@code $58} octets en {@code h0_51be}). Champs connus :
 * <pre>
 *   +$00 routine courante      +$10 vie            +$12/$14 vitesse x/y (mots)
 *   +$1a x   +$1c y            +$1e entrée d'affichage (on y recopie x,y)
 *   +$22 emplacement de l'entrée d'affichage       +$26 emplacement dans h0_517e
 *   +$4e état (−1 = libre)
 * </pre>
 */
public final class Level2 extends px.engine.LevelCode {

    final Mem m;
    /** adresses de chargement des hunks (comme le chargeur d'origine) */
    final int h0, h1, h2, h3;

    public Level2(Mem m, int[] base) {
        this.m = m;
        this.h0 = base[0];
        this.h1 = base[1];
        this.h2 = base[2];
        this.h3 = base[3];
    }

    // ------------------------------------------------------------------ variables globales (hunk 0)

    int scrollX() { return m.w(h0 + 0x1ae); }

    /** {@code h0_517c} : nombre d'objets actifs */
    static final int OBJECT_COUNT = 0x517c;

    /**
     * Routine d'objet courante (champ {@code +0}) : exécute sa traduction et renvoie vrai, ou faux si
     * elle n'est pas encore traduite.
     */
    public boolean runObject(int routine, int obj) {
        try {
            object(routine, obj);
            return true;
        } catch (Untranslated u) {
            untranslated = u.getMessage();
            return false;
        }
    }

    /** Routine d'objet ; {@link Untranslated} si elle n'est pas traduite. */
    void object(int routine, int obj) {
        {
            switch (routine - h0) {
                case 0xb79c -> bossCore2(obj);
                case 0xb910 -> { bossLifePicture(obj, 0xbef6); bossFollow(obj, 0x28); }
                case 0xb992 -> { bossLifePicture(obj, 0xbf12); bossFollow(obj, 0x44); }
                case 0xba14 -> bossStop(obj);
                case 0xba92 -> bossFlash(obj);
                case 0xbcec -> { show(obj); m.w(obj + 0x12, m.w(obj + 0x12) - 1); if (m.w(obj + 0x12) >= 0) return; m.l(obj, h0 + 0xb79c); m.l(h0 + 0xbf36, h0 + 0xc104); }
                case 0xbd12 -> show(obj);
                case 0xbd1e -> bossOpen(obj);
                case 0xbe32 -> bossDebris(obj);
                case 0xbeac -> { move2(obj); leaveOrShow(obj, -0x20); }
                case 0x8acc -> rampA(obj);
                case 0x8b0a -> rampB(obj);
                case 0x8b78 -> jellyfish(obj);
                case 0x8c1a -> hopper(obj);
                case 0x8cf6 -> dropper(obj);
                case 0x8db6 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x20); }
                case 0x8ff8 -> snakeLead(obj);
                case 0x9070 -> snakeTail(obj);
                case 0x90f0 -> snakeHead(obj);
                case 0x91c4 -> snakeRing(obj);
                case 0x921c -> { m.w(obj + 0x12, m.w(obj + 0x12) + 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveRightOrShow(obj, 0x150); }
                case 0x92b8 -> bomber(obj);
                case 0x9368 -> bomb(obj);
                case 0x954e -> { move(obj); m.w(obj + 0x1c, nextOf(obj, (short) 0xff80) + 0x38); leaveOrShow(obj, -0x20); }
                case 0x9774 -> splash(obj);
                case 0x980e -> sub(obj);
                case 0x98d0 -> spark(obj);
                case 0xa2fe -> subBack(obj);
                case 0xa3b4 -> fish(obj);
                case 0xa424 -> swimmer(obj);
                case 0xa46c -> swimmerAway(obj);
                case 0xa842 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x10); }
                case 0xaa36 -> volcano(obj);
                case 0xaa98 -> { m.w(obj + 0x12, m.w(obj + 0x12) - 1); m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12)); leaveOrShow(obj, -0x50); }
                case 0xab06 -> lava(obj);
                case 0xb2cc -> turret(obj);
                case 0xb45c -> aimed(obj);
                case 0xb69c -> geyserRise(obj);
                case 0xb708 -> { m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1); m.l(obj, h0 + 0xb72e); m.w(obj + 0x1c, 8); m.w(obj + 0x1a, m.w(obj + 0x1a) - 0x50); show(obj); }
                case 0xb72e -> { m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1); m.w(obj + 0x1c, 0x150); show(obj); m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) < 0) remove(obj); }
                case 0xa60a -> crane(obj);
                case 0xa7a0 -> chainLink(obj);
                case 0xa7fa -> { m.w(obj + 0x46, m.w(obj + 0x46) - 1); if (m.w(obj + 0x46) >= 0) { show(obj); return; } m.w(obj + 0x10, -1); flashWithParent(obj); simpleHit(obj, h0 + 0xd4ce); }
                case 0x5918 -> enemyShot(obj);
                case -0x861e -> driftLeft(obj);
                case -0x8bd4 -> straight(obj);
                case -0x9dc4 -> { enemyFire(obj, 8, 4, 0x258, 1); waveY(obj); }
                case -0x9dd8 -> waveY(obj);
                case -0x9e5a -> { enemyFire(obj, 8, 4, 0xc8, 1); flyLeft(obj); }
                case -0x999e -> pathFiring(obj, 0);
                case -0x979c -> pathFiring(obj, -0x50);
                case 0x5e68 -> explosion(obj);
                case 0x4d30 -> pod(obj);
                case 0x5ac0 -> homeXThenY(obj);
                case 0x5b76 -> homeX(obj);
                case 0x5bcc -> homeY(obj);
                case -0xa096 -> fall(obj);
                case -0xa652 -> sinkBossPart(obj);
                case -0xa69a -> bossShot(obj);
                case -0x9fee -> carrier(obj);
                case -0x8a2c -> chaser(obj);
                case -0xa194 -> bossRise(obj);
                case -0xa2d2 -> followCore(obj, -0x50);
                case -0xa2f0 -> followCore(obj, 0x50);
                case -0xa1dc -> bossPart(obj);
                case -0xa30e -> bossWait(obj);
                case -0xa406 -> bossCoreMove(obj);
                case -0xa504 -> bossCoreLeave(obj);
                case -0x9cf8 -> bouncer(obj);
                case -0x9cac -> scrollAway(obj, 0x30);
                case 0x8a4c -> debris(obj);
                case -0x810a -> wreck(obj);
                case -0x9a18 -> gunshipArrive(obj);
                case -0x9a5c -> gunship(obj);
                case -0x9b3e -> gunshipCharge(obj);
                case 0x5fd2 -> shard(obj);
                case 0x150e -> shipPiece(obj);
                case 0x1848 -> trail(obj);
                case -0x8ca0 -> swarm(obj);
                case -0x8d16 -> swarmFall(obj);
                case -0x9bca -> gunshipBack(obj);
                default -> throw new Untranslated(String.format("h0_%x", routine - h0));
            }
        }
    }

    // ------------------------------------------------------------------ systèmes de la trame

    /**
     * Routine de la boucle principale, de l'interruption Copper ou du VBL : exécute sa traduction et
     * renvoie vrai, ou faux si elle n'est pas (entièrement) traduite.
     */
    public boolean system(int routine) {
        try {
            int r = routine - h0;
            switch (r) {
                case 0x4f16 -> objectLoop();
                case 0xa50 -> voiceZeroRelease();
                case 0xb7c -> sceneryHitsShip();
                case 0xce8 -> shotsHitScenery();
                case 0x16b9c -> gradientWaits();
                case 0x60a8 -> scroll();
                case 0x6144 -> columnStep();
                case 0x462e -> steer();
                case 0x477a -> movePlayer();
                case 0x4bcc -> statusBlits();
                case 0xa12 -> {
                    int a0 = m.l(h0 + 0x1f6);
                    if (a0 != 0) { m.l(h0 + 0x1f6, 0); call(a0, 0); }
                }
                case 0x4f60 -> deferred();
                case 0x92 -> { }                                          // rts (VBL : routine h0_194 vide)
                case 0x12ae -> { if (m.w(h0 + 0x1e8) != 0) throw new Untranslated("h0_12be (enregistrement de démo)"); }
                case 0x1206 -> { if (m.l(h0 + 0x1e4) != 0) throw new Untranslated("h0_1216 (démo)"); }
                case 0x1322 -> death();
                case 0x1fb8 -> { if (m.w(h0 + 0x1e8) != 0 || m.l(h0 + 0x1e4) != 0) throw new Untranslated("h0_1f38 (démo)"); }
                case 0x4138 -> cheatKey();
                case 0xdac2 -> sideLasers();
                case 0xd9d6 -> weapons();
                case 0x1f0a -> wiggle();
                case 0x1f94 -> recoil();
                case 0x2026 -> { if (m.w(h0 + 0x2038) != 0) m.w(h0 + 0x2038, m.w(h0 + 0x2038) - 1); }
                case 0x2064 -> weaponPanelDelay();
                case 0x207c -> speechEnd();
                case 0x3674 -> swapScreens();
                case 0x378a -> speechQueue();
                case -0x14eda -> stars();
                case 0x1018 -> scoreDisplay();
                case 0x4914 -> shipAnimation();
                case 0xcdba -> panelBlit();
                case 0xd0ae -> statusSprites();
                case 0x18a4 -> collisions();
                case 0x2936 -> soundUpdate();
                case 0x1706e -> keyboard();
                case 0x171d6 -> fadeStep();
                case 0x1737a -> fadeSmooth();
                case 0x17596 -> fadeOut();
                case 0x2c46 -> music();
                case 0x2d20 -> musicNotes();
                case 0xee34 -> drawObjects();
                case 0x389e -> activateUpgrade();
                default -> throw new Untranslated(routine >= h3 ? String.format("h3_%x", routine - h3)
                        : routine >= h2 ? String.format("h2_%x", routine - h2)
                        : routine >= h1 ? String.format("h1_%x", routine - h1) : String.format("h0_%x", r));
            }
            return true;
        } catch (Untranslated u) {
            untranslated = u.getMessage();
            return false;
        }
    }

    /** {@code h0_4f16} : routine de chaque objet, puis marque les entrées d'affichage libres. */
    void objectLoop() {
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0) object(m.l(obj), obj);
        }
        for (int i = 0; i < 16; i++) {
            int e = m.l(h0 + DISPLAY_FREE + 4 * i);
            if (e != 0) m.w(e, -1);
        }
    }

    /**
     * {@code h0_a50} : un son continu sur la voie 0 avance {@code h0_a90} à chaque trame ; quand le
     * compteur n'a pas bougé depuis la trame précédente, la voie 0 est coupée (volume et longueur nuls).
     */
    void voiceZeroRelease() {
        if (m.w(h0 + 0xa90) == 0) return;
        if (m.w(h0 + 0xa90) != m.w(h0 + 0xa92)) {
            m.w(h0 + 0xa92, m.w(h0 + 0xa90));
            return;
        }
        m.w(h0 + 0xa90, 0);
        m.w(h0 + 0xa92, 0);
        m.custom(0xa8, 0);
        m.custom(0xa4, 0);
    }

    /** BZERO du dernier blit (DMACONR bit 13). */
    boolean blitZero() {
        if (m.blitter != null) return m.blitter.zero;
        return (m.uw(0xdff002) & 0x2000) != 0;
    }

    /**
     * {@code h0_b7c} : collision du vaisseau avec le décor. Les 20 lignes de 48 pixels de la carte du
     * décor ({@code h1_2800}, $2e octets par ligne, adresses de ligne {@code h0_ee64}) sous le vaisseau
     * sont recopiées en {@code h2_45c6}, puis le blitter fait le ET avec le masque du vaisseau
     * ({@code h2_454e}) : un résultat non nul blesse comme un ennemi (sauf bouclier).
     */
    void sceneryHitsShip() {
        int x = m.uw(h0 + 0x600);
        int a0 = h1 + 0x2800 + ((x >>> 4) << 1);
        int y = m.uw(h0 + 0x604);
        a0 += 2 + m.uw(h0 + 0xee64 + (short) (2 * y));
        int a1 = h2 + 0x45c6;
        for (int k = 0; k < 20; k++, a1 += 6) {
            m.l(a1, m.l(a0 + 0x2e * k));
            m.w(a1 + 4, m.w(a0 + 0x2e * k + 4));
        }
        int shift = (x & 0xf) << 12;
        m.customL(0x44, 0xffff0000);
        m.custom(0x42, shift);
        m.custom(0x40, shift | 0xcc0);
        m.customL(0x62, 0);
        m.customL(0x4c, h2 + 0x45c6);
        m.customL(0x50, h2 + 0x454e);
        m.custom(0x58, 0x503);
        if (blitZero()) return;
        if (m.w(h0 + 0x1c8) != 0) return;
        m.w(h0 + 0x660, -1);
        if (m.w(h0 + 0x1da) != 0) return;
        m.w(h0 + 0x664, m.w(h0 + 0x664) - 1);
        if (m.w(h0 + 0x664) >= 0) return;
        m.w(h0 + 0x668, 2);
    }

    /**
     * {@code h0_ce8} : un tir du joueur (affiché) dont le point de la carte du décor ({@code h1_2800})
     * est plein repart de sa position de départ (+$18, +$1a).
     */
    void shotsHitScenery() {
        int d6 = ((m.uw(h0 + 0x1ae) >>> 4) << 1) & 0xffff;
        int a0 = h0 + (m.w(h0 + 0x65c) == 4 ? 0x1acc : 0x1af0);
        do {
            int a1 = m.l(a0);
            a0 += 4;
            int a2 = m.l(a1 + 8);
            if (m.l(a2 + 0x12) == 0) continue;
            short d7 = (short) ((m.w(a2 + 0x1e) & ~1) + m.w(a1 + 0x28) + d6);
            if (m.w(h1 + 0x2800 + d7) == 0) continue;
            m.w(a1, m.w(a1 + 0x18));
            m.w(a1 + 4, m.w(a1 + 0x1a));
        } while (m.l(a0) != 0);
    }

    /**
     * {@code h0_16b9c} : attentes Copper du dégradé ({@code h2_278a6}, 61 lignes de 8 octets) : la
     * première ligne remonte avec le défilement vertical ({@code h0_1c0} / $5c), écarts {@code h0_16bdc}.
     */
    void gradientWaits() {
        int d1 = m.uw(h0 + 0x16b4e) - (divu(m.l(h0 + 0x1c0), 0x5c) & 0xffff);
        int a0 = h0 + 0x16bdc, a1 = h2 + 0x278a6;
        for (int i = 0; i < 0x3d; i++, a1 += 8, a0 += 4) {
            m.w(a1, (d1 << 8) | 1);
            d1 += m.w(a0);
        }
    }

    /**
     * {@code h0_60a8} : une trame sur deux, le décor avance ({@code h0_1ae}) et le réglage fin
     * (BPLCON1) change ; à chaque trame, pointeurs des 5 plans dans les deux parties de la liste Copper.
     */
    void scroll() {
        m.w(h0 + 0x1ba, ~m.w(h0 + 0x1ba));
        boolean step = m.w(h0 + 0x1ba) != 0;
        if (step && m.w(h0 + 0x1a8) != 0) {
            m.w(h0 + 0x1ae, m.w(h0 + 0x1ae) + 1);
            m.w(h0 + 0x1b2, m.w(h0 + 0x1b2) + 1);
        }
        int x = m.uw(h0 + 0x1ae);
        int d0 = m.l(h0 + 0x1bc) + m.l(h0 + 0x1c0) + (x >>> 3);
        int d6 = d0;
        for (int i = 0; i < 5; i++, d0 += 0x3980) {
            m.w(h2 + 0x2774e + 8 * i + 6, d0);
            m.w(h2 + 0x2774e + 8 * i + 2, d0 >>> 16);
        }
        d6 += 0x3028;
        for (int i = 0; i < 5; i++, d6 += 0x3980) {
            m.w(h2 + 0x27c3e + 8 * i + 6, d6);
            m.w(h2 + 0x27c3e + 8 * i + 2, d6 >>> 16);
        }
        if (!step) return;
        int d2 = ~x & 0xf;
        d2 |= d2 << 4;
        m.w(h2 + 0x2774c, d2);
        m.w(h2 + 0x27bbc, d2);
    }

    /** structure du joueur 1 ; sprite du vaisseau (deux moitiés de 16 pixels) */
    static final int PLAYER = 0x600, SHIP_SPRITE = 0x16aa6, SHIP_SPRITE2 = 0x16ac2;

    /**
     * {@code h0_462e} (VBL) : la manette (ou la démo) accélère le vaisseau, sinon il freine ; une fois
     * toutes les reload + 1 trames ; vitesse bornée. Voir {@link px.engine.PlayerMotion#steer}.
     */
    void steer() {
        if (m.w(h0 + 0x1aa) == 0) return;
        int p = h0 + PLAYER;
        int joy = m.uw(m.l(p + 8)) & 0x303;
        if (m.l(h0 + 0x1e4) != 0) joy = m.uw(h0 + 0x12a6);
        m.w(p + 0x2c, m.w(p + 0x2c) - 1);
        if (m.w(p + 0x2c) >= 0) return;
        m.w(p + 0x2c, m.w(p + 0x28));
        short d1 = m.w(p + 0x24);
        boolean d2 = false, d3 = false;
        int vx = p + 0x18, vy = p + 0x1c;
        switch (joy) {
            case 0x100 -> { m.w(vy, m.w(vy) - d1); d2 = true; }
            case 0x103 -> { m.w(vy, m.w(vy) - d1); m.w(vx, m.w(vx) + d1); }
            case 0x003 -> { m.w(vx, m.w(vx) + d1); d3 = true; }
            case 0x002 -> { m.w(vx, m.w(vx) + d1); m.w(vy, m.w(vy) + d1); }
            case 0x001 -> { m.w(vy, m.w(vy) + d1); d2 = true; }
            case 0x301 -> { m.w(vy, m.w(vy) + d1); m.w(vx, m.w(vx) - d1); }
            case 0x300 -> { if (m.w(h0 + 0x1fb6) == 0) { m.w(vx, m.w(vx) - d1); d3 = true; } }
            case 0x200 -> { m.w(vx, m.w(vx) - d1); m.w(vy, m.w(vy) - d1); }
            default -> { d2 = true; d3 = true; }
        }
        // freinage : h0_4730 / h0_46fe / h0_4712
        while (true) {
            if (d2) {
                d2 = false;
                if (m.w(vx) != 0) m.w(vx, m.w(vx) > 0 ? m.w(vx) - d1 : m.w(vx) + d1);
                if (d3) {
                    if (m.w(vy) != 0) { m.w(vy, m.w(vy) > 0 ? m.w(vy) - d1 : m.w(vy) + d1); d3 = false; }
                    break;
                }
                continue;
            }
            if (d3) {
                if (m.w(vy) != 0) { m.w(vy, m.w(vy) > 0 ? m.w(vy) - d1 : m.w(vy) + d1); d3 = false; }
            }
            break;
        }
        clampSpeed(vx, m.w(p + 0x20));
        clampSpeed(vy, m.w(p + 0x20));
    }

    /** {@code h0_473a} : |v| ≤ max (le mot est réécrit quand il atteint la borne). */
    private void clampSpeed(int field, short max) {
        short v = m.w(field);
        if (v < 0) {
            short neg = (short) -max;
            if ((short) (v - neg) < 0) m.w(field, neg);
        } else if ((short) (v - max) >= 0) m.w(field, max);
    }

    /**
     * {@code h0_477a} (interruption Copper) : bouclier, position du vaisseau, butées, décalage vertical
     * du décor (y/6), position dans le monde, mots de contrôle des deux sprites.
     */
    void movePlayer() {
        if (m.w(h0 + 0x668) == 0 && m.w(h0 + 0x1aa) == 0) return;
        shieldTimer();
        int p = h0 + PLAYER, s = h0 + SHIP_SPRITE;
        m.w(s, m.w(s) + m.w(p + 0x18));
        m.w(p + 6, m.w(p + 6) + m.w(p + 0x1c));
        short minY = m.w(h0 + 0x4778);
        if ((short) (minY - m.w(p + 6)) >= 0) m.w(p + 6, minY);
        if ((short) (m.w(p + 6) - 0xf8) >= 0) m.w(p + 6, 0xf8);
        int y = m.uw(p + 6);
        int q = divu(y, 6);
        short d1 = (short) (y + (short) q);
        m.w(p + 4, d1);
        m.l(h0 + 0x1c0, (q & 0xffff) * 0x2e);
        m.w(p, m.w(s));
        m.w(p, m.w(p) + m.w(h0 + 0x1ae));
        m.w(s + 2, m.w(p + 6));
        if (m.w(s + 2) < 0) m.w(s + 2, 0);
        if (m.uw(s + 2) > 0xf9) m.w(s + 2, 0xf9);
        if (m.w(s) < 0) m.w(s, 0);
        int maxX = m.w(h0 + 0xcd88) != 0 ? 0xfe : 0x12e;                  // h0_4818
        if (m.uw(s) > maxX) m.w(s, maxX);
        m.l(h0 + SHIP_SPRITE2, m.l(s));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        spriteControl(s);
        spriteControl(h0 + SHIP_SPRITE2);
    }

    /** {@code h0_485e} : décompte du bouclier (+$58) ; à 1, il s'éteint ; à $4b, annonce. */
    void shieldTimer() {
        if (m.w(h0 + 0x1c8) != 0) m.w(h0 + 0x1c8, m.w(h0 + 0x1c8) - 1);
        int p = h0 + PLAYER;
        if (m.w(p + 0x58) == 0) return;
        m.w(p + 0x58, m.w(p + 0x58) - 1);
        if (m.w(p + 0x58) == 1) {
            m.w(p + 0x56, 0);
            int a1 = h3 + 0x564d6;
            for (int k = 0; k < 6; k++) m.l(a1 + 0x2e * k, 0);
            for (int k = 0; k < 6; k++) m.w(a1 + 4 + 0x2e * k, 0);
            return;
        }
        if (m.w(p + 0x58) != 0x4b) return;
        if (m.w(h0 + 0x3c08) == 0) return;
        m.w(h0 + 0x3c08, 0);
        m.w(h0 + 0x3808, 0);                                              // h0_374a : annonce
        m.l(h0 + 0x380a, 0);
        m.l(h0 + 0x37e4, h0 + 0x3856);
        m.l(h0 + 0x37e0, 0);
    }

    /**
     * {@code h0_169b6} : mots de contrôle d'un sprite matériel d'après sa position (+0 x, +2 y,
     * +4 hauteur ; +6 sprite attaché, dont les pointeurs suivent ; +$10 animation).
     */
    void spriteControl(int a0) {
        int a1 = m.l(a0 + 8);
        if (m.l(a0 + 0x10) != 0) throw new Untranslated("h0_14d3a (sprite animé)");
        m.w(a1 + 0xe, m.w(a1 + 0xe) & 0x80);
        int d0 = (m.w(a0) + 0x78) & 0xffff;
        if ((d0 & 1) != 0) m.w(a1 + 0xe, m.w(a1 + 0xe) | 1);
        d0 >>>= 1;
        m.b(a1 + 0xb, d0);
        short y = m.w(a0 + 2);
        if (y == 0xf4) y = 0xf5;
        y += 0x1c;
        short y2 = (short) (y + m.w(a0 + 4));
        if ((short) (y2 - 0x100) >= 0) { y2 -= 0x100; m.b(a1 + 0xf, m.u8(a1 + 0xf) | 2); }
        m.b(a1 + 0xe, y2);
        if ((short) (y - 0x100) >= 0) { y -= 0x100; m.b(a1 + 0xf, m.u8(a1 + 0xf) | 4); }
        m.b(a1 + 0xa, y);
        if (m.w(a0 + 6) == 0) return;
        m.w(a1 + 0x1a, m.w(a1 + 0xa));
        m.w(a1 + 0x1e, m.w(a1 + 0xe));
        int ptr = (m.uw(a1 + 2) << 16) | m.uw(a1 + 6);
        ptr += m.w(a0 + 4) * 4 + 8;
        m.w(a1 + 0x16, ptr);
        m.w(a1 + 0x12, ptr >>> 16);
    }

    /**
     * {@code h0_4bcc} : tremblement du vaisseau touché ({@code h0_660}) et recopie au blitter de la
     * barre d'état (4 blocs de $542 : 21 lignes × 2 mots).
     */
    void statusBlits() {
        m.custom(0x96, 0x8400);
        m.customL(0x64, 0);
        m.customL(0x40, 0x9f00000);
        m.customL(0x44, -1);
        int a0 = m.l(h0 + 0x4cb6);
        if (m.w(h0 + 0x660) != 0) {
            m.w(h0 + 0x606, m.w(h0 + 0x606) - 2);
            m.w(h0 + 0x4cba, ~m.w(h0 + 0x4cba));
            if (m.w(h0 + 0x4cba) != 0) m.w(h0 + 0x606, m.w(h0 + 0x606) + 4);
            m.w(h0 + 0x660, 0);
        }
        int a1 = m.l(h0 + 0xce66) + 0x48;
        for (int k = 0; k < 4; k++) {
            if (k > 0) { a0 += 0x58; a1 += 0xfc; }
            m.customL(0x50, a0);
            m.customL(0x54, a1);
            m.custom(0x58, 0x542);
        }
        m.custom(0x96, 0x400);
    }

    /** {@code h0_1f0a} (VBL) : allers-retours rapides gauche-droite de la manette (compteur {@code h0_1d6}). */
    void wiggle() {
        m.l(h0 + 0x1ce, m.l(h0 + 0x1ce) - 1);
        m.l(h0 + 0x1d2, m.l(h0 + 0x1d2) - 1);
        int d0 = m.uw(m.l(h0 + 0x608)) & 0x303;
        if (d0 == 0x103 || d0 == 0x3 || d0 == 0x2) {
            m.l(h0 + 0x1d2, 2);
            if (m.l(h0 + 0x1ce) < 0) return;
            m.l(h0 + 0x1d6, m.l(h0 + 0x1d6) + 1);
            m.l(h0 + 0x1d2, -1);
        } else if (d0 == 0x301 || d0 == 0x300 || d0 == 0x200) {
            m.l(h0 + 0x1ce, 2);
            if (m.l(h0 + 0x1d2) < 0) return;
            m.l(h0 + 0x1d6, m.l(h0 + 0x1d6) + 1);
            m.l(h0 + 0x1ce, -1);
        }
    }

    /** {@code h0_1f94} (VBL) : recul du vaisseau (+2 px par trame pendant {@code h0_1fb6} trames). */
    void recoil() {
        if (m.w(h0 + 0x1fb6) == 0) return;
        m.w(h0 + 0x1fb6, m.w(h0 + 0x1fb6) - 1);
        if (m.w(h0 + 0x1fb6) == 0) { m.l(h0 + 0xf7e6, 0); return; }
        m.w(h0 + SHIP_SPRITE, m.w(h0 + SHIP_SPRITE) + 2);
    }

    /** {@code h0_2064} (VBL) : affichage différé de l'arme dans le panneau. */
    void weaponPanelDelay() {
        if (m.w(h0 + 0x44d4) == 0) return;
        m.w(h0 + 0x44d4, m.w(h0 + 0x44d4) - 1);
        if (m.w(h0 + 0x44d4) != 0) return;
        weaponPanel();
    }

    /** {@code h0_44a8} : image de l'arme du joueur 1 (+$30) dans le panneau : pointeur de plan dans la liste Copper. */
    void weaponPanel() {
        int d0 = (short) ((m.uw(h0 + PLAYER + 0x30) * 0x114) & 0xffff);
        int d1 = h2 + 0xd85c + d0;
        m.w(h2 + 0x27b12 + 6, d1);
        m.w(h2 + 0x27b12 + 2, d1 >>> 16);
        panelD1 = (d1 << 16) | (d1 >>> 16);                              // swap d1
    }

    /** d1 laissé par {@link #weaponPanel} ({@code swap}) */
    private int panelD1;

    /** {@code h0_207c} (VBL) : fin de voix : 4 trames après, voie 2 rendue aux bruitages. */
    void speechEnd() {
        if (m.w(h0 + 0x24d6) == 0) return;
        m.l(h0 + 0x20b6, m.l(h0 + 0x20b6) + 1);
        if (m.l(h0 + 0x20b6) - 4 < 0) return;
        m.w(h0 + 0x3808, 0);
        m.w(h0 + 0x24d6, 0);
        m.l(h0 + 0x20b6, 0);
        m.custom(0x9a, 0x200);
    }

    /** {@code h0_3674} (Copper) : écran prêt : bascule du double tampon ({@code h0_1bc}). */
    void swapScreens() {
        if (m.w(h0 + 0x36a4) == 0) return;
        m.w(h0 + 0x36a4, 0);
        if (m.w(h0 + 0x36a2) == 0) return;
        m.w(h0 + 0x36a2, 0);
        m.l(h0 + 0x1bc, m.l(h0 + 0xf0e4));
    }

    /** {@code h0_378a} (VBL) : file des annonces vocales. */
    void speechQueue() {
        if (m.l(h0 + 0x380a) != 0) m.l(h0 + 0x380a, m.l(h0 + 0x380a) - 1);
        if (m.l(h0 + 0x37e0) != 0) { m.l(h0 + 0x37e0, m.l(h0 + 0x37e0) - 1); return; }
        int a0 = m.l(h0 + 0x37e4);
        int d0 = m.l(a0);
        if (d0 == 0) { m.w(h0 + 0x3808, 0); return; }
        m.l(h0 + 0x37e0, m.l(a0 + 4));
        m.l(h0 + 0x37e4, m.l(h0 + 0x37e4) + 8);
        if (m.w(h0 + 0x3808) != 0) {                                     // h0_25d6 : voix forcée sur la voie 2
            m.b(h0 + 0x25a0, 0xff);
            play(d0, 2);
        } else {
            sound(d0, 2);
        }
    }

    /** {@code h0_14eda(N1)} (Copper) : étoiles du fond : trois plans à vitesses 1/2, 1/2 et 2 (sprites). */
    void stars() {
        int a0 = h2 + unmapped(2, 0x22065);
        int n = (m.l(h0 + unmapped(0, 0x14e32)) & 0xffff) + 1;
        m.w(h0 + unmapped(0, 0x14e36), ~m.w(h0 + unmapped(0, 0x14e36)));
        boolean all = m.w(h0 + unmapped(0, 0x14e36)) != 0;
        for (int i = 0; i < n; i++, a0 += 0x18) {
            if (all) m.b(a0, m.u8(a0) - 1);
            m.b(a0 + 8, m.u8(a0 + 8) - 1);
            m.b(a0 + 0x10, m.u8(a0 + 0x10) - 2);
        }
    }

    /**
     * {@code h0_1018} : score à l'écran, un chiffre par trame de la boucle principale : pas 1-6 les
     * chiffres ({@code h0_112c}), pas 7 les vies ({@code h0_678}), pas 8 nouveau calcul des chiffres.
     */
    void scoreDisplay() {
        scoreDisplay(true);
    }

    /** @param playerPanel chiffres dans le panneau du joueur courant ({@code h0_674}) ; faux : celui du joueur 1 */
    void scoreDisplay(boolean playerPanel) {
        m.w(h0 + 0x112a, m.w(h0 + 0x112a) + 1);
        short step = m.w(h0 + 0x112a);
        int a0, a1;
        if (step == 8) {
            m.w(h0 + 0x112a, 0);
            m.l(h0 + 0x2a0, 0);
            m.l(h0 + 0x2a4, 0);
            int d0 = m.l(h0 + 0x670);
            if (Integer.compareUnsigned(d0, 999999) >= 0) d0 = 999999;
            toDecimal(d0);
            m.l(h0 + 0x112c, 0x30303030);
            m.w(h0 + 0x1130, 0x3030);
            int src = h0 + 0x2a6, dst = h0 + 0x1132;
            for (int i = 0; i < 6; i++) {
                int c = m.u8(--src);
                if (c != 0) m.b(--dst, c);
            }
            return;
        }
        if (step == 7) {
            a0 = h0 + 0x31492 + m.w(h0 + 0x678);
            a1 = h2 + 0x5663;
            if (m.w(h0 + 0x674) == 2) a1 += 0x1a;
        } else {
            int digit = (short) (m.u8(h0 + 0x112c + (short) (step - 1)) - 0x30);
            a0 = h0 + 0x31492 + digit;
            a1 = h2 + 0x5665;
            if (playerPanel && m.w(h0 + 0x674) == 2) a1 += 0x1a;
            a1 += (short) (step - 1);
        }
        for (int k = 0; k < 8; k++) m.b(a1 + k * 0x28, m.u8(a0 + k * 0xa));
    }

    /** {@code h0_113c} : nombre en chiffres ASCII ({@code h0_2a0}), sans zéros de tête. */
    void toDecimal(int d0) {
        int a0 = h0 + 0x2a0, a1 = h0 + 0x11da;
        if (Integer.compareUnsigned(d0, 0x3b9ac9ff) > 0) {
            m.l(a0, 0x39393939);
            m.l(a0 + 4, 0x39393939);
            m.b(a0 + 8, 0x39);
            a0 += 9;
        } else {
            m.l(h0 + 0x1202, 0);
            int d2 = 0x30;
            while (m.l(a1) != 0) {
                int d1 = m.l(a1);
                d0 -= d1;
                d2++;
                if (d0 != 0) {
                    if (d0 > 0) continue;
                    d0 += d1;
                    d2--;
                }
                a1 += 4;
                if (m.u8(h0 + 0x1202) != 0 || (d2 & 0xff) != 0x30) {
                    m.b(a0++, d2);
                    m.b(h0 + 0x1202, 1);
                }
                d2 = 0x30;
            }
        }
        while (m.u8(a0) != 0) m.b(a0++, 0);
    }

    /** {@code h0_4914} : animation du vaisseau selon sa vitesse verticale (droit, montée, descente). */
    void shipAnimation() {
        shipAnimStep();
        int p = h0 + PLAYER;
        short vy = m.w(p + 0x1c);
        int a0 = h0 + (vy == 0 ? 0x4a24 : vy < 0 ? 0x49d4 : 0x49fc);
        int a6 = m.l(a0 + 4);
        boolean found = false;
        for (int a2; (a2 = m.l(a0)) != 0; a0 += 8) {
            if (a2 == m.l(h0 + 0x49d0)) { a6 = m.l(a0 + 4); found = true; break; }
        }
        if (!found && m.w(p + 0x1c) == 0) return;
        if (a6 == m.l(h0 + 0x49d0)) return;
        m.l(h0 + 0x49d0, a6);
        m.l(h0 + 0x49ca, a6);
        int d0 = m.uw(a6 + 6);
        m.l(h0 + 0x4cb6, m.l(a6));
        m.w(h0 + 0x49ce, d0 >>> 1);
    }

    /** {@code h0_4994} : image suivante de l'animation du vaisseau. */
    void shipAnimStep() {
        m.w(h0 + 0x49ce, m.w(h0 + 0x49ce) - 1);
        if (m.w(h0 + 0x49ce) >= 0) return;
        m.l(h0 + 0x49ca, m.l(h0 + 0x49ca) + 8);
        int a0 = m.l(h0 + 0x49ca);
        if (m.l(a0) < 0) { a0 = m.l(h0 + 0x49d0); m.l(h0 + 0x49ca, a0); }
        m.w(h0 + 0x49ce, m.w(a0 + 6));
        m.l(h0 + 0x4cb6, m.l(a0));
    }

    /** {@code h0_cdba} : recopie au blitter du panneau qui défile ({@code h2_565e} → {@code h3_434}). */
    void panelBlit() {
        if (m.w(h0 + 0x1ac) != 0) return;
        m.custom(0x96, 0x8400);
        m.custom(0x42, 0);
        int d0 = ((m.uw(h0 + 0x1ae) & 0xf) << 12) | 0x9f0;
        m.custom(0x40, d0);
        m.customL(0x44, 0xffff0000);
        m.custom(0x64, 0xfffe);
        m.custom(0x66, 4);
        m.customL(0x50, h2 + 0x565e);
        m.customL(0x54, h3 + 0x434);
        m.custom(0x58, 0x215);
        m.custom(0x96, 0x400);
    }

    /**
     * {@code h0_d0ae} (Copper) : sprites des options et de la barre d'état : mots de contrôle, pointeurs
     * dans la liste Copper ; effacés pendant un clignotement.
     */
    void statusSprites() {
        for (int a : new int[]{0x16ade, 0x16afa, 0x16b16, 0x16b32}) spriteControl(h0 + a);
        int a6 = m.l(h0 + 0xce66);
        copySpritePos(a6, h0 + 0xd242, 0);
        copySpritePos(a6, h0 + 0xd262, 0x9c);
        copySpritePos(a6 + 0x1f8, h0 + 0xd252, 0);
        copySpritePos(a6 + 0x1f8, h0 + 0xd272, 0x9c);
        int d6 = m.w(h0 + 0x644) != 0 ? 0 : 0x44;
        statusPointers(a6, h2 + 0x27672, h2 + 0x2766a, h2 + 0x2767a, d6);
        statusPointers(a6 + 0x1f8, h2 + 0x27692, h2 + 0x2768a, h2 + 0x2769a, d6);
        if ((m.w(h0 + 0x658) & 1) == 0 && m.w(h0 + 0x66c) == 0 && m.w(h0 + 0x4cbc) == 0) return;
        for (int o : new int[]{0x45, 0x141, 0x23d, 0x339}) m.b(a6 + o, 0);
    }

    private void copySpritePos(int a1, int src, int off) {
        m.w(a1 + off, m.w(src + 2));
        m.w(a1 + off + 2, m.w(src + 6));
        m.w(a1 + off + 2, m.w(a1 + off + 2) | 0x80);
        m.l(a1 + off + 0xfc, m.l(a1 + off));
    }

    private void statusPointers(int a1, int pos, int ptrA, int ptrB, int d6) {
        m.w(a1 + 0x44, m.w(pos + 2));
        m.w(a1 + 0x46, m.w(pos + 6));
        m.l(a1 + 0x140, m.l(a1 + 0x44));
        int d0 = a1 + d6;
        m.w(ptrA + 6, d0);
        m.w(ptrA + 2, d0 >>> 16);
        d0 += 0xfc;
        m.w(ptrB + 6, d0);
        m.w(ptrB + 2, d0 >>> 16);
    }

    // ------------------------------------------------------------------ collisions

    /** liste des boîtes de collision des objets ({@code h0_1b30} : x1, x2, y1, y2, objet ; −1 à la fin) */
    static final int BOXES = 0x1b30;

    /**
     * {@code h0_18a4} (boucle principale) : en jeu ({@code h0_1ec} &lt; 0), boîtes des objets, tirs du
     * joueur contre les ennemis (deux listes de tirs), puis vaisseau contre ennemis, tirs et capsules.
     */
    void collisions() {
        if (m.l(h0 + 0x1ec) >= 0) return;
        buildBoxes();
        shotsHit();
        sideShotsHit();
        playerHit();
    }

    /** {@code h0_1a6c} : boîtes de chaque objet actif (liste +$c : largeur, hauteur, dx, dy ; mot &lt; 0 à la fin). */
    void buildBoxes() {
        int a6 = h0 + BOXES;
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj == 0 || m.w(obj + 0x4e) < 0 || m.l(m.l(obj + 0x1e) + 0x12) < 0) continue;
            int a2 = m.l(obj + 0xc);
            do {
                short x1 = (short) (m.w(obj + 0x1a) + m.w(a2 + 4));
                m.w(a6, x1);
                m.w(a6 + 2, x1 + m.w(a2));
                short y1 = (short) (m.w(obj + 0x1c) + m.w(a2 + 6));
                m.w(a6 + 4, y1);
                m.w(a6 + 6, y1 + m.w(a2 + 2));
                m.l(a6 + 8, obj);
                a6 += 12;
                a2 += 8;
            } while (m.w(a2) >= 0);
        }
        m.w(a6, -1);
    }

    /** Recouvrement d'une boîte de la liste avec (x1..x2, y1..y2) : comparaisons signées 16 bits de l'original. */
    private boolean overlaps(int box, short x1, short x2, short y1, short y2) {
        short bx1 = m.w(box), bx2 = m.w(box + 2), by1 = m.w(box + 4), by2 = m.w(box + 6);
        return (short) (bx2 - x1) >= 0 && (short) (bx1 - x2) < 0 && (short) (by2 - y1) >= 0 && (short) (by1 - y2) < 0;
    }

    /**
     * {@code h0_1972} : chaque tir du joueur (structures de sprite, liste {@code h0_1af0} ou
     * {@code h0_1a3a(N1)}) contre chaque ennemi (état &lt; 1) : routine de coup de l'ennemi (+8), puis le
     * tir repart de sa position de départ.
     */
    void shotsHit() {
        int a0 = h0 + (m.w(h0 + 0x65c) == 4 ? 0x1acc : 0x1af0);
        do {
            int a1 = m.l(a0);
            a0 += 4;
            int a2 = m.l(m.l(m.l(a1 + 8) + 0x18));
            r0 = (short) (m.w(a1) + m.w(a2 + 8));
            r2 = (short) (m.w(a1 + 4) + m.w(a2 + 0xa));
            r1 = (short) (r0 + m.w(a2 + 4));
            r3 = (short) (r2 + m.w(a2 + 6));
            for (int box = h0 + BOXES; m.w(box) >= 0; box += 12) {
                if (!overlaps(box, r0, r1, r2, r3)) continue;
                int obj = m.l(box + 8);
                if ((short) (m.w(obj + 0x4e) - 1) >= 0) continue;
                if (m.w(h0 + 0x65c) != 4 && m.l(h0 + 0x462a) - m.l(h0 + 0x610) < 0) continue;
                hit(m.l(obj + 8), obj, a1, a0);
                m.w(a1, m.w(a1 + 0x18));
                m.w(a1 + 4, m.w(a1 + 0x1a));
            }
        } while (m.l(a0) != 0);
    }

    /** {@code h0_1a0e} : seconde liste de tirs ({@code h0_1b1c}, boîtes 16×16). */
    void sideShotsHit() {
        int a0 = h0 + 0x1b1c;
        do {
            int a1 = m.l(a0);
            a0 += 4;
            r0 = m.w(a1);
            r2 = m.w(a1 + 4);
            r1 = (short) (r0 + 0x10);
            r3 = (short) (r2 + 0x10);
            for (int box = h0 + BOXES; m.w(box) >= 0; box += 12) {
                if (!overlaps(box, r0, r1, r2, r3)) continue;
                int obj = m.l(box + 8);
                int sprite = m.l(a1 + 8);
                m.w(sprite, 0x1fe4);
                hit(m.l(obj + 8), obj, a1, sprite);
                m.w(a1, 0x1fe4);
            }
        } while (m.l(a0) != 0);
    }

    /**
     * {@code h0_18c0} : le vaisseau (boîte 16×8 décalée de (12, 8)) contre les objets : capsule
     * (état 1) ramassée, tir ennemi (état 2) qui blesse, ennemi (état &lt; 1) qui fait trembler et blesse.
     */
    void playerHit() {
        short x1 = (short) (m.w(h0 + PLAYER) + 4 + 8), y1 = (short) (m.w(h0 + PLAYER + 4) + 4 + 4);
        short x2 = (short) (x1 + 0x10), y2 = (short) (y1 + 8);
        entryD1 = setw(entryD1, x2);                                       // d1 laissé à la boucle (h0_9e4)
        for (int box = h0 + BOXES; m.w(box) >= 0; box += 12) {
            if (!overlaps(box, x1, x2, y1, y2)) continue;
            int obj = m.l(box + 8);
            if ((short) (m.w(obj + 0x4e) - 1) < 0) {
                m.w(h0 + 0x660, -1);
                if (m.w(h0 + 0x656) != 0 || m.w(h0 + 0x1da) != 0) return;
                m.w(h0 + 0x664, m.w(h0 + 0x664) - 1);
                if (m.w(h0 + 0x664) >= 0) return;
                m.w(h0 + 0x668, 1);
                return;
            }
            if (m.w(obj + 0x4e) == 1) pickUp(obj, h0 + PLAYER);
            else shotHitsPlayer(obj);
        }
    }

    /** {@code h0_5a30} : tir ennemi sur le vaisseau : bouclier −$44 ; le tir disparaît. */
    void shotHitsPlayer(int obj) {
        if (m.w(h0 + 0x656) != 0 || m.w(h0 + 0x1da) != 0) return;
        m.w(h0 + 0x664, m.w(h0 + 0x664) - 0x44);
        if (m.w(h0 + 0x664) < 0) m.w(h0 + 0x668, 1);
        removeKeepCount(obj);
    }

    /** {@code h0_4e68} : capsule ramassée par le vaisseau : son 1, l'arme monte d'un cran. */
    void pickUp(int obj, int by) {
        if (by != h0 + PLAYER) return;
        sound(1, 0);
        m.w(h0 + 0x4e94, m.w(h0 + 0x4e94) - 1);
        removeNoCount(obj);
        int p = h0 + PLAYER;
        if (m.w(p + 0x30) == 9) return;                                   // h0_414e
        m.w(p + 0x30, m.w(p + 0x30) + 1);
        weaponPanel();
        entryD1 = panelD1;
        demoUpgrade(p);
    }

    /**
     * {@code h0_4172} : démo ({@code h0_1dc}, posé seulement par la démo) : quand le curseur atteint le
     * cran suivant de la suite enregistrée (octets pointés par +$8c, 0 = fin), l'amélioration est prise.
     */
    void demoUpgrade(int a0) {
        if (m.l(h0 + 0x1dc) == 0) return;
        int a1 = m.l(a0 + 0x8c);
        if (m.u8(a1) == 0 || m.u8(a1) != (m.w(a0 + 0x30) & 0xff)) return;
        m.l(a0 + 0x8c, a1 + 1);
        int saved = entryD1;
        entryD1 = panelD1;                                                 // d1 de h0_44a8
        activateUpgrade();
        entryD1 = saved;
    }

    /** {@code h0_4138} : triche (h0_1cc) : la touche HELP monte l'arme d'un cran. */
    void cheatKey() {
        if (m.w(h0 + 0x1cc) == 0 || m.u8(h0 + 0x188) != 0x5f) return;
        int p = h0 + PLAYER;
        if (m.w(p + 0x30) == 9) return;
        m.w(p + 0x30, m.w(p + 0x30) + 1);
        weaponPanel();
        demoUpgrade(p);
    }

    /**
     * Routine de coup d'un objet (champ +8), appelée quand un tir du joueur le touche : a5 = objet,
     * a1 = tir, a0 = selon l'appelant.
     */
    /**
     * Registres d0-d3 (mots bas) de l'original pendant les collisions : ils tiennent la boîte du tir,
     * et les routines de coup les modifient, si bien qu'après un premier coup un tir ne touche en
     * général plus rien pendant ce passage (comportement d'origine, reproduit).
     */
    short r0, r1, r2, r3;

    void hit(int routine, int obj, int shot, int a0) {
        if (TRACE) System.out.printf("[coup] h0_%x objet h0_%x tir %x a0 %x%n", routine - h0, obj - h0, shot, a0);
        switch (routine - h0) {
            case 0x17a2 -> { }                                                   // morceau du vaisseau : rts
            case 0x92 -> { }
            case 0x86f2 -> { flashWithParent(obj); simpleHit(obj, shot); }
            case 0x871c -> triadHit(obj, shot);
            case 0x8872 -> {
                flashWithParent(obj);
                if (debrisHitAt(obj, shot, 0, 0, 3) == 0) return;
                m.w(h0 + 0xa72a, 0);                                     // h0_88a4
                m.w(h0 + 0x1a8, 1);
                for (int i = 0; i < 4; i++) {
                    int o = m.l(h0 + 0xa73c + 4 * i);
                    m.w(o + 0x46, 2 * i);
                    m.l(o, h0 + 0xa7fa);
                }
                r0 = 0;
                r1 = 8;
            }
            case 0x88da -> { flash(obj); stairDebrisHit(obj, shot, 8, 0, 2, 3); }
            case 0x88fa -> { flash(obj); debrisHitAt(obj, shot, 0x10, 0x10, 2); }
            case 0x8914 -> {
                flash(obj);
                if (simpleHit(obj, shot) == 0) return;
                for (int i = 0; i < 16; i++) {                            // h0_8932 : les autres du même type
                    int o = m.l(h0 + SLOTS + 4 * i);
                    if (o == 0 || m.l(o + 8) != h0 + 0x8914) continue;
                    r3 = (short) (m.w(shot + 0x14) - 1);
                    m.w(o + 0x10, r3);
                    simpleHit(o, shot);
                }
            }
            case 0x8978 -> { flash(obj); debrisHitAt(obj, shot, 0, 0, 3); }
            case 0x4e68 -> pickUp(obj, shot);
            default -> throw new Untranslated(String.format("coup h0_%x", routine - h0));
        }
    }

    /** L'objet et son parent (+$50) clignotent. */
    void flashWithParent(int obj) {
        flash(obj);
        int p = m.l(obj + 0x50);
        if (p != 0) m.w(m.l(p + 0x1e) + 4, -1);
    }

    /** {@code h0_5d4e} avec d0 = dx. */
    int debrisHitAt(int obj, int shot, int dx, int dy, int pieces) {
        r0 = (short) dx;
        r1 = (short) dy;
        r2 = (short) pieces;
        return damage(obj, shot, dx, dy, pieces, true);
    }

    /**
     * {@code h0_871c} : ensemble de trois objets ({@code h0_bf3e}, {@code h0_bf42}, {@code h0_bf46}) ; tant que
     * {@code h0_bf36} n'a pas atteint {@code h0_c10c}, la vie du touché baisse et les trois clignotent.
     */
    void triadHit(int obj, int shot) {
        int d0 = m.l(h0 + 0xbf36);
        r0 = (short) d0;
        if (d0 - (h0 + 0xc10c) >= 0) {
            if (m.l(m.l(h0 + 0xbf3e)) != h0 + 0xb79c) return;
            for (int i = 0; i < 30; i += 4) {                             // h0_8854 : h0_86a2 → h0_86c0
                if (i + 4 <= 30) m.l(h0 + 0x86c0 + i, m.l(h0 + 0x86a2 + i));
                else m.w(h0 + 0x86c0 + i, m.w(h0 + 0x86a2 + i));
            }
            return;
        }
        r0 = m.w(shot + 0x14);
        m.w(obj + 0x10, m.w(obj + 0x10) - r0);
        flash(m.l(h0 + 0xbf3e));
        flash(m.l(h0 + 0xbf42));
        flash(m.l(h0 + 0xbf46));
        if (m.w(m.l(h0 + 0xbf3e) + 0x10) >= 0) return;
        if (m.w(m.l(h0 + 0xbf42) + 0x10) >= 0) return;
        if (m.w(m.l(h0 + 0xbf46) + 0x10) >= 0) return;
        remove(m.l(h0 + 0xbf42));                                        // h0_8788 : les trois détruits
        remove(m.l(h0 + 0xbf46));
        damage(m.l(h0 + 0xbf3e), h0 + 0xd4ce, 0x10, 0x20, 5, true);
        m.l(h0 + 0x1ec, 0x64);
        copperColours(h2 + 0x27d22, h2 + 0x276aa, 0x20);
        m.w(h0 + 0x176c8, 2);
        fadeTo(h2 + 0x27d22, h2 + 0x27ca2, h2 + 0x276aa, 0x20);
        sound(0x13, 0);
        sound(0x14, 1);
        m.w(h0 + 0x1fa, 0);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x1388);
        r0 = 0x14;
        r1 = 0x20;
        r2 = 1;
    }

    /**
     * {@code h0_5da8} : comme {@code h0_5d4e}, mais détruit, les éclats n'ont pas de vitesse et partent en
     * escalier (x + $22 et y + 0, step, 3·step… chacun).
     */
    int stairDebrisHit(int obj, int shot, int dx, int dy, int pieces, int step) {
        r0 = (short) dx;
        r1 = (short) dy;
        r2 = (short) pieces;
        r3 = (short) step;
        if (m.w(obj + 0x4e) != 0) return r0;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) {
            int voice = m.w(h0 + 0x5d4c) != 0 ? 0 : 1;
            sound(m.w(obj + 0x18), voice);
            r2 = (short) voice;
            r0 = 0;
            return 0;
        }
        sound(0x14, 1);
        r3 = (short) step;
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + dx);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        m.w(obj + 0x46, 0x10);
        m.l(obj, h0 + 0x5e68);
        picture(obj, 0x16734);
        m.w(h0 + 0x6006, 0xfff8);
        m.w(h0 + 0x6006, 0);                                             // h0_5f6a : bne vers l'instruction suivante
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        short d7 = 0;
        m.custom(0x9a, 0x4000);
        for (int i = (short) pieces; ; ) {
            x += 0x22;
            y += d7;
            short saved = m.w(h0 + MAX_OBJECTS);
            m.w(h0 + MAX_OBJECTS, 0x10);                                      // h0_4fa6
            int piece = create(x, y, h0 + 0x600a, 0);
            m.w(h0 + MAX_OBJECTS, saved);
            if (piece >= 0) m.w(piece + 0x14, 0);
            d7 += step;
            i = (short) (i - 1);
            if (i == 0) break;
        }
        m.custom(0x9a, 0xc000);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x190);
        r0 = (short) 0xffff;
        return 0xffff;
    }

    /** {@code h0_5cd4} appelé avec d0 = d1 = 0. */
    int simpleHit(int obj, int shot) {
        r0 = 0;
        r1 = 0;
        return damage(obj, shot, 0, 0, 0, false);
    }

    /** {@code h0_5d4e} appelé avec d0 = 0, d1 = dy, d2 = nombre d'éclats. */
    int debrisHit(int obj, int shot, int dy, int pieces) {
        r0 = 0;
        r1 = (short) dy;
        r2 = (short) pieces;
        return damage(obj, shot, 0, dy, pieces, true);
    }

    /** {@code h0_f104} : l'objet clignote (entrée d'affichage +4). */
    void flash(int obj) {
        m.w(m.l(obj + 0x1e) + 4, -1);
    }

    /** Dégâts d'un tir : +$14 du tir, ×4 pour le PLASMA chargé (image $c65c-$c6ec, au-delà de $3e80). */
    private int shotDamage(int shot) {
        short d3 = m.w(shot + 0x14);
        int a4 = m.l(shot + 8);
        int anim = m.l(a4 + 0xa);
        if (anim - (h0 + 0xdf62) >= 0 && Integer.compareUnsigned(anim, h0 + 0xdff2) <= 0
                && (short) (m.w(a4 + 0x1c) - 0x3e80) >= 0) d3 = (short) (d3 * 4);
        return d3;
    }

    /**
     * {@code h0_5cd4} / {@code h0_5d4e} : l'objet perd la vie du tir ; touché : son +$18 ; détruit :
     * bruit d'explosion, explosion décalée de (dx, dy), +100 points ({@code h0_5e28}) ou, avec
     * débris ({@code h0_5d4e}), {@code pieces} éclats et +400 points ({@code h0_5e80}).
     * Renvoie −1 ($ffff) si l'objet est détruit, 0 sinon.
     */
    int damage(int obj, int shot, int dx, int dy, int pieces, boolean debris) {
        if (m.w(obj + 0x4e) != 0) return r0;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) {
            int voice = m.w(h0 + 0x5d4c) != 0 ? 0 : 1;
            sound(m.w(obj + 0x18), voice);
            r2 = (short) voice;
            r0 = 0;
            return 0;
        }
        r0 = (short) 0xffff;
        if (debris) {
            sound(0x14, 1);
        } else {
            m.w(h0 + 0x5d4a, ~m.w(h0 + 0x5d4a));
            int n = m.w(h0 + 0x5d4a) != 0 ? 0x13 : 0x12;
            m.w(h0 + 0x5d4c, ~m.w(h0 + 0x5d4c));
            sound(n, m.w(h0 + 0x5d4c) != 0 ? 1 : 0);
        }
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + dx);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        m.w(obj + 0x46, 0x10);
        m.l(obj, h0 + 0x5e68);
        picture(obj, 0x16734);
        if (!debris) {
            m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x64);
            return 0xffff;
        }
        m.w(h0 + 0x6006, 0xfff8);
        if (pieces == 1) m.w(h0 + 0x6006, 0);
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        m.custom(0x9a, 0x4000);
        for (int i = (short) pieces; ; ) {
            x += 0x1c;
            short saved = m.w(h0 + MAX_OBJECTS);
            m.w(h0 + MAX_OBJECTS, 0x10);                                      // h0_4fa6
            int piece = create(x, y, h0 + 0x600a, 0);
            m.w(h0 + MAX_OBJECTS, saved);
            if (piece >= 0) {
                m.w(h0 + 0x6006, -m.w(h0 + 0x6006));
                m.w(piece + 0x14, m.w(h0 + 0x6006));
            }
            i = (short) (i - 1);
            if (i == 0) break;
        }
        m.custom(0x9a, 0xc000);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x190);
        return 0xffff;
    }

    /** {@code h0_802c(N1)} : le canonnier n'est touché que de face ; détruit : il devient une épave, +5000. */
    void gunshipHit(int obj, int shot) {
        short d0 = (short) (m.w(obj + 0x1a) + 8);
        r0 = d0;
        r1 = m.w(shot);
        if ((short) (m.w(shot) - d0) < 0) return;
        m.w(h0 + unmapped(0, 0x8278), m.w(obj + 0x1a));
        m.w(h0 + unmapped(0, 0x827a), m.w(obj + 0x1c));
        flash(obj);
        if (m.w(obj + 0x4e) != 0) return;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) return;
        r0 = 0x12;
        r2 = 0;
        m.w(obj + 0x10, 0x7d00);
        m.l(obj + 8, h0 + 0x17a2);
        m.l(obj + 0xc, h0 + 0x85a2);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x4e, 1);
        m.l(obj, h0 + unmapped(0, 0x810a));
        m.l(m.l(obj + 0x1e) + 0xa, h0 + unmapped(0, 0xf13e));
        m.w(h0 + 0x1fa, 0);
        m.l(h0 + 0x670, m.l(h0 + 0x670) + 0x1388);
        m.l(h0 + unmapped(0, 0x8234), h0 + unmapped(0, 0x8238));
        m.w(h0 + MAX_OBJECTS, 0xf);
        m.l(h0 + 0x8a38, h0 + 0x8a3c);
        m.w(h0 + 0x1fa, 0);
        sound(0x12, 0);
    }

    /** {@code h0_82e4(N1)} : cœur du boss touché : les trois parties prennent les dégâts ; une détruite, tout explose. */
    void bossHit(int shot) {
        int[] parts = {BOSS_TOP, BOSS_CORE, BOSS_BOTTOM};
        for (int p : parts) if (m.l(h0 + p) == 0) return;
        for (int p : parts) flash(m.l(h0 + p));
        for (int p : parts) debrisHit(m.l(h0 + p), shot, 0xa, 1);
        boolean any = false;
        for (int p : parts) if (m.w(m.l(h0 + p) + 0x4e) != 0) { any = true; break; }
        if (!any) return;
        for (int p : parts) {
            int part = m.l(h0 + p);
            m.w(part + 0x10, 0xf830);
            debrisHit(part, shot, 0xa, 1);
        }
        m.l(h0 + 0x4f7e, h0 + 0x69a6);
    }

    /**
     * {@code h0_2936} (VBL) : évolution des bruitages sur les 4 voies : durée (+$c ; à zéro la voie
     * est coupée et la routine s'arrête là), glissement de période (+2/+3/+7, pas de 4, plancher $aa),
     * glissement de volume (+4/+5/+6, entre 0 et $40).
     */
    void soundUpdate() {
        if (m.w(h0 + 0x192) == 0) return;
        for (int v = 0; v < 4; v++) {
            int a0 = h0 + VOICES + v * 0x14;
            int per = 0xa6 + 0x10 * v, vol = 0xa8 + 0x10 * v;
            if (m.u8(a0) == 0) continue;
            if (m.u8(a0 + 1) == 0) {
                if (m.w(a0 + 0xc) == -1) {
                    m.custom(per - 2, 2);
                } else {
                    m.w(a0 + 0xc, m.w(a0 + 0xc) - 1);
                    if (m.w(a0 + 0xc) == 0) {
                        if (m.l(a0 + 0x10) != 0) throw new Untranslated("h0_2914 (suite de sons)");
                        stopVoice(v);
                        return;
                    }
                }
            }
            if (m.u8(a0 + 2) != 0) {
                if (m.u8(a0 + 7) == 0) {
                    m.b(a0 + 7, m.u8(a0 + 3));
                    if ((byte) m.u8(a0 + 3) >= 0) {
                        m.w(a0 + 8, m.w(a0 + 8) + 4);
                    } else {
                        m.b(a0 + 7, -(byte) m.u8(a0 + 7));
                        if ((short) (m.w(a0 + 8) - 0xaa) > 0) m.w(a0 + 8, m.w(a0 + 8) - 4);
                    }
                    m.custom(per, m.w(a0 + 8));
                }
                m.b(a0 + 7, m.u8(a0 + 7) - 1);
            }
            if (m.u8(a0 + 4) == 0) continue;
            short level = m.w(a0 + 0xa);
            if (level <= 0 || (short) (level - 0x40) >= 0) continue;
            if (m.u8(a0 + 6) == 0) {
                m.b(a0 + 6, m.u8(a0 + 5));
                if ((byte) m.u8(a0 + 6) < 0) {
                    m.b(a0 + 6, -(byte) m.u8(a0 + 6));
                    m.w(a0 + 0xa, m.w(a0 + 0xa) - 4);
                    m.custom(vol, m.w(a0 + 0xa));
                    continue;
                }
                m.w(a0 + 0xa, m.w(a0 + 0xa) + 4);
                m.custom(vol, m.w(a0 + 0xa));
            }
            m.b(a0 + 6, m.u8(a0 + 6) - 1);
        }
    }

    /**
     * {@code h0_1706e} (VBL, une trame sur deux) : clavier : code de la touche lu au port série du CIA A
     * ({@code h0_188} enfoncée, {@code h0_189} relâchée), puis accusé de réception.
     */
    void keyboard() {
        m.custom(0x9a, 8);
        int d0 = ~m.cia(0xbfec01) & 0xff;
        boolean up = (d0 & 1) != 0;
        d0 = (d0 >>> 1) & 0x7f;
        if (up) {
            m.b(h0 + 0x189, d0);
            m.b(h0 + 0x188, 0);
        } else {
            m.b(h0 + 0x188, d0);
            m.b(h0 + 0x189, 0);
        }
        if ((m.cia(0xbfed01) & 8) != 0) m.cia(0xbfec01);             // octet reçu : poignée de main
        m.custom(0x9c, 8);
    }

    /** couleurs : liste Copper visée ({@code h0_176d4}), couleurs cibles ({@code h0_176d0}), nombre */
    static final int FADE_MODE = 0x176c6, FADE_DONE = 0x176cc, FADE_TICK = 0x176ca, FADE_RATE = 0x176c8,
            FADE_COUNT = 0x176ce, FADE_TARGET = 0x176d0, FADE_COPPER = 0x176d4;

    /** Attente entre deux pas de fondu ; vrai quand le pas est dû. */
    private boolean fadeDue(int mode) {
        if (m.w(h0 + FADE_MODE) != mode || m.w(h0 + FADE_DONE) != 0) return false;
        m.w(h0 + FADE_TICK, m.w(h0 + FADE_TICK) + 1);
        if ((short) (m.w(h0 + FADE_TICK) - m.w(h0 + FADE_RATE)) < 0) return false;
        m.w(h0 + FADE_TICK, 0);
        return true;
    }

    private void fadeFinished() {
        m.w(h0 + FADE_DONE, 1);
        m.w(h0 + FADE_MODE, 0);
    }

    /** {@code h0_171d6} : fondu mode 1 : chaque composante avance d'un cran vers la cible (sens de {@link #fadeTo}). */
    void fadeStep() {
        if (!fadeDue(1)) return;
        int n = m.uw(h0 + FADE_COUNT) & 0xff;
        int a0 = m.l(h0 + FADE_COPPER) + 2, a1 = m.l(h0 + FADE_TARGET), a3 = h0 + 0x176d8;
        int same = 0;
        int[][] comps = {{0xf00, 8, 0x0ff}, {0xf0, 4, 0xf0f}, {0xf, 0, 0xff0}};
        do {
            for (int[] c : comps) {
                int d1 = m.uw(a0) & c[0], d2 = m.uw(a1) & c[0];
                if (d1 == d2) {
                    same = (same + 1) & 0xff;
                    a3++;
                } else {
                    int v = (((d1 >>> c[1]) + m.u8(a3++)) & 0xff) << c[1];
                    m.w(a0, m.uw(a0) & c[2]);
                    m.w(a0, m.uw(a0) | (v & 0xffff));
                }
            }
            a1 += 2;
            a0 += 4;
            n = (n - 1) & 0xff;
        } while (n != 0);
        if ((divu(same, 3) & 0xffff) == m.uw(h0 + FADE_COUNT)) fadeFinished();          // divu.w #3 ; cmp.w
        copperColours();
    }

    /** {@code h0_1737a} : fondu mode 2 : accumulateurs ({@code h0_177fa}) qui avancent de pas fixes ({@code h0_1773a}). */
    void fadeSmooth() {
        if (!fadeDue(2)) return;
        int a0 = m.l(h0 + FADE_COPPER), a1 = m.l(h0 + FADE_TARGET);
        int n = m.uw(h0 + FADE_COUNT);
        int total = (n & 0xffff) * 3;
        int left = total;
        int a2 = h0 + 0x1773a, a3 = h0 + 0x177fa;
        int[][] comps = {{0xf00, 0, 0xf0ff}, {0xf0, 4, 0xff0f}, {0xf, 8, 0xfff0}};
        for (int i = n; ; ) {
            a0 += 4;
            a1 += 2;
            for (int[] c : comps) {
                if ((m.uw(a0) & c[0]) != (m.uw(a1) & c[0])) {
                    m.w(a3, m.w(a3) + m.w(a2));
                    int v = (m.uw(a3) & 0xf00) >>> c[1];
                    m.w(a0, m.uw(a0) & c[2]);
                    m.w(a0, m.uw(a0) + v);
                    left = (left & 0xffff0000) | ((left - 1) & 0xffff);
                }
                a2 += 2;
                a3 += 2;
            }
            i = (i - 1) & 0xffff;
            if (i == 0) break;
        }
        if (left == total) fadeFinished();
        copperColours();
    }

    /** {@code h0_17596} : fondu mode 3 : vers le noir, par les mêmes accumulateurs. */
    void fadeOut() {
        if (!fadeDue(3)) return;
        int n = m.uw(h0 + FADE_COUNT);
        int a0 = m.l(h0 + FADE_COPPER);
        int changes = 0;
        int a2 = h0 + 0x1773a, a3 = h0 + 0x177fa;
        int[][] comps = {{0xf00, 0, 0xf0ff}, {0xf0, 4, 0xff0f}, {0xf, 8, 0xfff0}};
        for (int i = n; ; ) {
            a0 += 4;
            for (int[] c : comps) {
                if ((m.uw(a0) & c[0]) != 0) {
                    m.w(a3, m.w(a3) - m.w(a2));
                    int v = (m.uw(a3) & 0xf00) >>> c[1];
                    m.w(a0, m.uw(a0) & c[2]);
                    m.w(a0, m.uw(a0) + v);
                    changes = (changes & 0xffff0000) | ((changes + 1) & 0xffff);
                }
                a2 += 2;
                a3 += 2;
            }
            i = (i - 1) & 0xffff;
            if (i == 0) break;
        }
        if (changes == 0) fadeFinished();
        copperColours();
    }

    /** {@code h0_178ba} : recopie des couleurs dans les autres listes Copper. */
    void copperColours() {
        for (int i = 0; i < 0x7c; i++) m.b(h2 + 0x27bc2 + i, m.u8(h2 + 0x276ae + i));
        m.l(h2 + 0x27c6e, m.l(h2 + 0x276aa));
        for (int i = 0; i < 0x80; i += 4) m.l(h2 + 0x27446 + i, m.l(h2 + 0x276aa + i));
        copperCopy();
    }

    /** {@code h0_ce3e} : partie de liste Copper choisie par {@code h0_1c4}, recopiée ($120 octets). */
    void copperCopy() {
        int src = h2 + (m.w(h0 + 0x1c4) != 0 ? 0x274c6 : 0x273a6);
        for (int i = 0; i < 0x120; i += 4) m.l(h2 + 0x27776 + i, m.l(src + i));
    }

    // ------------------------------------------------------------------ musique

    /** état des 4 voies de la musique ({@code h0_30b4}, $20 octets par voie) ; morceau ({@code h2_1fa48}) */
    static final int MUSIC = 0x30b4, SONG = 0x1fa48;

    /**
     * {@code h0_2c46} (interruption Copper) : lecteur de musique. Chaque trame : glissement de période
     * et registres son de chaque voie (sauf celles prises par un bruitage) ; tous les {@code h0_313a}
     * pas, nouvelle ligne du morceau ({@code h0_2de6}) et, à la VBL suivante, départ des notes
     * ({@code h0_2d20}). Le code d'origine garde ses registres en mémoire d'un appel à l'autre
     * ({@code h0_2c06} → {@code h0_2ce0}) : ils sont reproduits ici tels quels.
     */
    void music() {
        if (m.w(h0 + 0x192) == 0) return;
        int[] d = new int[8], a = new int[7];
        for (int i = 0; i < 8; i++) d[i] = m.l(h0 + 0x2c06 + 4 * i);
        for (int i = 0; i < 7; i++) a[i] = m.l(h0 + 0x2c06 + 32 + 4 * i);
        a[0] = h0 + MUSIC;
        for (int v = 0; v < 4; v++, a[0] += 0x20) {
            if (m.w(h0 + 0x24ce + 2 * v) != 0) continue;                 // voie prise par un bruitage
            int reg = 0xa0 + 0x10 * v;
            int d4 = (byte) m.u8(a[0] + 0xc);
            d[4] = (d[4] & 0xffff0000) | (d4 & 0xffff);
            m.w(a[0], m.w(a[0]) + (short) d4);
            m.custom(reg + 6, m.w(a[0]));
            m.customL(reg, m.l(a[0] + 4));
            m.custom(reg + 4, m.w(a[0] + 8));
        }
        d[0] = 0xffff;                                                     // dbf terminé
        a[1] = 0xdff0a0 + 0x40;
        m.b(h0 + 0x3139, m.u8(h0 + 0x3139) - 1);
        if (m.u8(h0 + 0x3139) != 0) return;
        m.b(h0 + 0x3139, m.u8(h0 + 0x313a));
        musicRow(d, a);
        m.custom(0x96, m.uw(h0 + 0x3140));
        m.l(h0 + 0x194, h0 + 0x2d20);
        for (int i = 0; i < 8; i++) m.l(h0 + 0x2ce0 + 4 * i, d[i]);
        for (int i = 0; i < 7; i++) m.l(h0 + 0x2ce0 + 32 + 4 * i, a[i]);
    }

    /** {@code h0_2de6} : ligne suivante du morceau : notes, instruments, effets 0, 1 (volume), 2 (vitesse),
     * 4/5 (hauteur), 6, 7 (saut), 8 (glissement par trame). */
    private void musicRow(int[] d, int[] a) {
        m.w(h0 + 0x3140, 0);
        a[0] = h2 + SONG;
        int a3 = 0xdff0a0;
        d[0] = 3;
        d[7] = (d[7] & 0xffff0000) | 1;
        a[1] = h0 + MUSIC;
        for (int v = 0; v < 4; v++) {
            if (m.w(h0 + 0x24ce + 2 * v) == 0) {
                d[1] = (m.uw(h0 + 0x3134) << 4) & 0xffff;
                d[2] = d[0] << 2;
                d[1] += d[2];
                d[1] += 0x200;
                d[2] = (d[2] & 0xffff0000) | m.uw(a[0] + (short) d[1]);
                m.b(h0 + 0x3137, m.u8(a[0] + (short) d[1] + 2));
                m.b(h0 + 0x3138, m.u8(a[0] + (short) d[1] + 3));
                d[2] = (d[2] & 0xffff0000) | ((d[2] - 1) & 0xffff);
                d[2] = (d[2] & 0xffff) * 0x30;
                d[3] = (m.uw(a[0] + 0x1e) << 4) & 0xffff;
                d[3] += d[2];
                d[4] = 0x200 | m.u8(h0 + 0x3136);
                d[4] += d[3];
                a[2] = d[4] + a[0];
                d[3] = m.u8(a[2]);
                if (d[3] != 0) {
                    d[3] = (d[3] + m.u8(h0 + 0x3138)) & 0xff;
                    d[3] = ((short) (byte) d[3]) & 0xffff;
                    a[4] = h2 + 0x1f9ac;
                    d[3] = (d[3] << 1) & 0xffff;
                    m.w(a[1], m.w(a[4] + (short) d[3] - 2));
                    if ((byte) d[5] < 0xe) {
                        m.b(a[1], m.u8(a[1]) | 0x80);
                        m.b(a[1] + 2, 0xff);
                    }
                    d[3] &= 0xffff0000;
                    d[3] = (d[3] & 0xffffff00) | ((m.u8(a[2] + 1) >>> 4) & 0xf);
                    if ((d[3] & 0xff) == 0) d[3] = (d[3] & 0xffffff00) | m.u8(a[1] + 3);
                    d[4] = (d[4] & 0xffffff00) | (m.u8(a[2] + 1) & 0xf);
                    d[4] = (d[4] & 0xffffff00) | (m.u8(a[2] + 2) & 0xf);
                    m.b(a[1] + 3, d[3]);
                    m.w(h0 + 0x3140, m.uw(h0 + 0x3140) | (d[7] & 0xffff));
                }
                d[4] &= 0xffff0000;
                d[3] = (d[3] & 0xffff0000) | (m.u8(a[2] + 1) & 0xf);
                d[4] = (d[4] & 0xffffff00) | m.u8(a[2] + 2);
                int fx = d[3] & 0xff, arg = d[4] & 0xff;
                if (fx == 0) m.b(a[1] + 0xb, arg);
                if (fx == 1) {
                    m.custom((a3 & 0x1fe) + 8, d[4] & 0xffff);
                    m.b(a[1] + 2, arg);
                }
                if (fx == 2) {
                    m.b(h0 + 0x3139, arg);
                    m.b(h0 + 0x313a, arg);
                }
                if (fx == 4) m.w(a[1], m.w(a[1]) - arg);
                if (fx == 5) {
                    m.w(a[1], m.w(a[1]) + arg);
                    m.b(a[1] + 0xb, 0);
                }
                if (fx == 6) m.b(a[1] + 0x1b, arg);
                if (fx == 7) {
                    m.b(h0 + 0x313f, arg);
                    m.b(h0 + 0x313e, 0xff);
                }
                if (fx == 8) m.b(a[1] + 0xc, arg);
            }
            a3 += 0x10;
            a[1] += 0x20;
            d[7] = (d[7] & 0xffff0000) | ((d[7] << 1) & 0xffff);
            d[0] = (d[0] & 0xffff0000) | ((d[0] - 1) & 0xffff);
        }
        a[3] = a3;
        if (m.u8(h0 + 0x313e) != 0) {
            m.b(h0 + 0x313e, 0);
            m.b(h0 + 0x3136, 0);
            m.b(h0 + 0x3135, m.u8(h0 + 0x313f));
            return;
        }
        m.b(h0 + 0x3136, m.u8(h0 + 0x3136) + 3);
        if (m.u8(h0 + 0x3136) != 0x30) return;
        m.b(h0 + 0x3136, 0);
        m.w(h0 + 0x3134, m.w(h0 + 0x3134) + 1);
        a[0] = h2 + SONG;
        d[1] = (d[1] & 0xffff0000) | m.uw(a[0] + 0x1e);
        if ((short) d[1] == m.w(h0 + 0x3134)) m.w(h0 + 0x3134, 0);
    }

    /** {@code h0_2d20} (VBL après une nouvelle ligne) : départ des notes marquées (bit 15 de la période). */
    void musicNotes() {
        m.l(h0 + 0x194, h0 + 0x92);
        int a2 = h0 + MUSIC, reg = 0xa0;
        int d1 = 1;
        for (int v = 0; v < 4; v++, a2 += 0x20, reg += 0x10) {
            if ((m.u8(a2) & 0x80) != 0) d1 = startNote(a2, reg, d1);
            d1 = (d1 << 1) & 0xffff;
        }
    }

    /** {@code h0_301c} : échantillon de l'instrument, longueur, volume, boucle ; DMA de la voie. */
    private int startNote(int a2, int reg, int d1) {
        m.b(a2, m.u8(a2) & 0x7f);
        m.custom(reg + 6, m.w(a2));
        int instr = m.u8(a2 + 3);
        int a3 = h2 + SONG, d7 = (instr << 5) + 0x18;
        int d4 = m.l(h2 + 0x1fa0c + (short) (instr << 2) - 4);
        if (d4 != 0) {
            m.customL(reg, d4);
            m.custom(reg + 4, m.w(a3 + (short) d7));
            m.custom(reg + 8, m.u8(a2 + 2) * 0x101);                     // move.b → octet bas de AUDxVOL
            if (m.u8(a2 + 2) == 0xff) m.custom(reg + 8, m.w(a3 + (short) d7 + 6));
            m.w(a2 + 8, m.w(a3 + (short) d7 + 4));
            int d6 = m.uw(a3 + (short) d7 + 2);
            d4 += d6;
            d6 = (d6 & 0xffff) >>> 1;
            m.l(a2 + 4, d4);
            if (m.w(a2 + 8) != 1) {
                if ((d6 & 0xffff) != 0) {
                    d6 = (d6 + m.w(a2 + 8)) & 0xffff;
                    m.custom(reg + 4, d6);
                } else {
                    m.custom(reg + 4, m.w(a2 + 8));
                    m.customL(reg, m.l(a2 + 4));
                }
                d1 = (d1 + 0x8000) & 0xffff;
                m.custom(0x96, d1);
                return d1;
            }
        }
        m.l(a2 + 4, h0 + 0x30b2);
        d1 = (d1 + 0x8000) & 0xffff;
        m.custom(0x96, d1);
        return d1;
    }

    // ------------------------------------------------------------------ affichage des objets (bobs)

    private static int setw(int reg, int v) {
        return (reg & 0xffff0000) | (v & 0xffff);
    }

    /** {@code h0_ee34} (boucle principale) : objets dessinés au blitter dans l'écran caché, puis bascule demandée. */
    void drawObjects() {
        drawBobs(h0 + 0xf77a, h3 + 0x1fc22, h3 + 0x31ba2, 0x3980);
        m.w(h0 + 0x36a2, -1);
    }

    /**
     * {@code h0_f260} : double tampon : écrans alternés ({@code h0_ee60}) et, pour chaque entrée
     * d'affichage, deux zones de sauvegarde ($32 octets d'écart). Passe 1 : on remet le décor sous
     * chaque objet (5 plans). Passe 2, de la dernière entrée à la première : animation, coordonnées
     * à l'écran, découpe aux quatre bords, puis dessin masqué (normal ; +4 &gt; 0 : 3 plans masqués et
     * 2 plans pleins ; +4 &lt; 0 : silhouette, une fois).
     */
    void drawBobs(int list, int screenA, int screenB, int planeSize) {
        int d0 = screenA, d1 = screenB, d2 = 0, d3 = planeSize;
        m.w(h0 + 0xee60, ~m.w(h0 + 0xee60));
        if (m.w(h0 + 0xee60) != 0) { int t = d0; d0 = d1; d1 = t; d2 = 0x32; }
        m.l(h0 + 0xf0e4, d0);
        d1 = ((m.uw(h0 + 0x1ae) & 0xfff0) >>> 3) + 2;
        d0 += d1;
        int a5 = h0 + 0xee64;
        m.custom(0x96, 0x8400);
        m.customL(0x44, -1);
        m.customL(0x40, 0x9f00000);
        int a0 = list + 4;
        int d4, d5 = 0, d6, d7;
        // passe 1 : décor remis
        do {
            int a2 = m.l(a0) + d2;
            a0 += 4;
            d6 = m.l(a2 + 0x12);
            if (d6 == 0) continue;
            d5 = setw(d5, m.w(a2 + 0x20));
            m.custom(0x66, m.w(a2 + 0x28));
            m.custom(0x64, m.w(a2 + 0x28));
            d4 = d6 - d0;
            d7 = m.l(a2 + 6) + d4 + d1;
            for (int p = 0; p < 5; p++) {
                if (p > 0) { d6 += d3; d7 += d3; }
                m.customL(0x50, d7);
                m.customL(0x54, d6);
                m.custom(0x58, d5);
            }
        } while (m.l(a0) != 0);
        // passe 2 : objets dessinés
        d7 = 0;
        int a1, a3, a4;
        do {
            d6 = 0;
            a0 -= 4;
            int a2 = m.l(a0);
            d4 = setw(0, ((m.uw(h0 + 0x1ae) & 0xfff0) + 0x10));
            m.w(a2, m.w(a2) - (short) d4);
            m.l(a2 + 0x32, m.l(a2));
            if (m.l(a2 + 0x2a) != 0) {
                d4 = m.l(a2 + 0x2a);
                m.l(a2 + 0x2a, 0);
                m.l(a2 + 0xa, d4);
                d4 -= 8;
                m.l(a2 + 0x18, d4);
                m.w(a2 + 0x1c, 0);
            }
            m.w(a2 + 0x1c, m.w(a2 + 0x1c) - 1);
            if (m.w(a2 + 0x1c) < 0) {
                m.l(a2 + 0x18, m.l(a2 + 0x18) + 8);
                a3 = m.l(a2 + 0x18);
                if (m.l(a3) < 0) { a3 = m.l(a2 + 0xa); m.l(a2 + 0x18, a3); }
                m.w(a2 + 0x1c, m.w(a3 + 6));
            }
            m.l(a2 + 0x4a, m.l(a2 + 0x18));
            a2 += d2;
            a3 = m.l(m.l(a2 + 0x18));
            a1 = d0;
            m.l(a2 + 0x20, m.l(a3 + 0x1a));
            m.l(a2 + 0x24, m.l(a3 + 0x1e));
            m.w(a2 + 0x28, m.w(a3 + 0x22));
            d7 = setw(d7, m.w(a2) + m.w(a3 + 8));
            a4 = m.l(a3 + 0x24);
            m.l(a2 + 0x12, 0);
            d6 = setw(d6, d7);
            d6 = setw(d6, (short) d6 + m.w(a3 + 4));
            d6 = setw(d6, (short) d6 - 0x170);
            if ((short) d6 >= 0) {                                        // déborde à droite
                if ((short) ((short) d7 - 0x160) >= 0) continue;
                d5 = setw(d5, m.w(a3 + 4) - (short) d6);
                d5 = setw(d5, (d5 & 0xffff) >>> 4);
                d6 = setw(d6, m.uw(a3 + 4) >>> 4);
                d6 = setw(d6, (short) d6 - (short) d5);
                d6 = setw(d6, (d6 & 0xffff) << 1);
                m.w(a2 + 0x28, m.w(a2 + 0x28) + (short) d6);
                m.w(a2 + 0x26, m.w(a2 + 0x26) + (short) d6);
                d1 = setw(d1, m.w(a3 + 0x1a) & 0xffc0);
                d1 = setw(d1, (short) d1 + (short) d5);
                m.w(a2 + 0x20, d1);
            }
            d5 = setw(d5, 0);
            d6 = setw(d6, d7);
            if ((short) d6 < 0) {                                         // déborde à gauche
                d1 = setw(d1, (short) d7 + m.w(a3 + 4));
                if ((short) ((short) d1 - 0x10) < 0) continue;
                d6 = setw(d6, -(short) d6);
                d1 = setw(d1, d6);
                d6 = setw(d6, (d6 & 0xffff) >>> 4);
                m.w(a2 + 0x20, m.w(a2 + 0x20) - (short) d6);
                d6 = setw(d6, (d6 & 0xffff) << 1);
                d6 = (short) d6;                                          // ext.l
                m.l(a2 + 0x22, m.l(a2 + 0x22) + d6);
                a4 += d6;
                m.w(a2 + 0x28, m.w(a2 + 0x28) + (short) d6);
                m.w(a2 + 0x26, m.w(a2 + 0x26) + (short) d6);
                d6 = setw(d6, 0xf);
                d1 = setw(d1, d1 & 0xf);
                d6 = setw(d6, (short) d6 - (short) d1);
                d7 = setw(d7, 0x160);
                d7 = setw(d7, (short) d7 + (short) d6);
                d5 = setw(d5, 2);
                d7 = setw(d7, (short) d7 + 1);
            }
            d7 = setw(d7, (d7 & 0xffff) >>> 3);
            a1 += d7;
            d7 = setw(d7, m.w(a2 + 2) + m.w(a3 + 0xa));
            d6 = setw(d6, (short) d7 + m.w(a3 + 6));
            d6 = setw(d6, (short) d6 - 0x140);
            if ((short) d6 >= 0) {                                        // déborde en bas
                if ((short) ((short) d6 - m.w(a3 + 6)) >= 0) continue;
                d1 = setw(d1, m.w(a2 + 0x20));
                m.w(a2 + 0x20, m.w(a2 + 0x20) & 0x3f);
                d1 = setw(d1, (d1 & 0xffff) >>> 6);
                d1 = setw(d1, (short) d1 - (short) d6);
                d1 = setw(d1, (d1 & 0xffff) << 6);
                m.w(a2 + 0x20, m.w(a2 + 0x20) | (d1 & 0xffff));
            }
            if ((short) d7 < 0) {                                         // déborde en haut
                d6 = setw(d6, d7);
                d6 = setw(d6, -(short) d6);
                if ((short) ((short) d6 - m.w(a3 + 6)) >= 0) continue;
                d5 = setw(d5, d1);
                d1 = setw(d1, m.w(a2 + 0x20));
                m.w(a2 + 0x20, m.w(a2 + 0x20) & 0x3f);
                d1 = setw(d1, (d1 & 0xffff) >>> 6);
                d1 = setw(d1, (short) d1 - (short) d6);
                d1 = setw(d1, (d1 & 0xffff) << 6);
                m.w(a2 + 0x20, m.w(a2 + 0x20) | (d1 & 0xffff));
                d1 = setw(d1, m.w(a3 + 0x14));
                d1 = (d1 & 0xffff) * (d6 & 0xffff);
                d1 = (short) d1;                                          // ext.l
                m.l(a2 + 0x22, m.l(a2 + 0x22) + d1);
                a4 += d1;
                d1 = setw(d1, d5);
            } else {
                d7 = (short) d7;                                          // ext.l
                d7 = setw(d7, (short) d7 + (short) d7);
                d7 = setw(d7, (short) d7 - (short) d5);
                d7 = setw(d7, m.w(a5 + (short) d7));
                a1 += d7;
            }
            m.l(a2 + 0x12, a1);
            d5 = setw(d5, m.w(a2 + 0x20));
            d6 = setw(d6, m.w(a2) + m.w(a3 + 8));
            d6 = (d6 << 16) | (d6 >>> 16);                                // swap
            d6 >>>= 4;
            m.custom(0x42, d6);
            d6 = setw(d6, (d6 & 0xffff) | 0xfca);
            m.custom(0x40, d6);
            m.customL(0x44, 0xffff0000);
            m.custom(0x60, m.w(a2 + 0x28));
            m.custom(0x66, m.w(a2 + 0x28));
            m.custom(0x62, m.w(a2 + 0x26));
            m.custom(0x64, m.w(a2 + 0x26));
            d1 = m.l(a2 + 0x22);
            d4 = m.l(a3 + 0x16);
            short mode = m.w(a2 + 4);
            if (mode == 0) {
                for (int p = 0; p < 5; p++) {
                    if (p > 0) { a1 += d3; d1 += d4; }
                    m.customL(0x48, a1);
                    m.customL(0x54, a1);
                    m.customL(0x4c, d1);
                    m.customL(0x50, a4);
                    m.custom(0x58, d5);
                }
            } else if (mode > 0) {
                m.w(a2 - d2 + 0x1e, a1 - d0);                             // h0_f540
                d7 = 0;
                for (int p = 0; p < 3; p++) {
                    m.customL(0x48, a1);
                    m.customL(0x54, a1);
                    m.customL(0x4c, d1);
                    m.customL(0x50, a4);
                    m.custom(0x58, d5);
                    a1 += d3;
                    if (p < 2) d1 += d4;
                }
                m.custom(0x42, 0);
                d6 = setw(d6, (d6 & 0xf000) | 0xd0c);
                m.custom(0x40, d6);
                m.custom(0x62, m.w(a2 + 0x28));
                for (int p = 0; p < 2; p++) {
                    if (p > 0) a1 += d3;
                    m.customL(0x50, a4);
                    m.customL(0x54, a1);
                    m.customL(0x4c, a1);
                    m.custom(0x58, d5);
                }
            } else {
                m.w(a2 + 4, ~m.w(a2 + 4));
                d6 = setw(d6, (d6 & 0xf000) | 0xdfc);
                m.custom(0x40, d6);
                m.custom(0x42, 0);
                m.custom(0x62, m.w(a2 + 0x28));
                for (int p = 0; p < 5; p++) {
                    m.customL(0x50, a4);
                    m.customL(0x4c, a1);
                    m.customL(0x54, a1);
                    m.custom(0x58, d5);
                    a1 += d3;
                }
            }
        } while (m.l(a0 - 4) != 0);
        m.custom(0x96, 0x400);
    }

    static final boolean TRACE = Boolean.getBoolean("px.trace");

    /**
     * Valeur de d1 à l'entrée de la routine système en cours (reste de la routine précédente) :
     * le code d'origine s'en sert sans l'avoir posée ({@code h0_64fa(N1)}).
     */
    public int entryD1;


    /**
     * {@code h0_4f60} : appel différé ({@code h0_4f7e}), posé par un coup fatal (vague suivante, fin
     * du boss) ; fait quand l'écran est vide d'ennemis.
     */
    void deferred() {
        if (m.l(h0 + 0x4f7e) == 0) return;
        if (enemiesRemain()) return;
        int a0 = m.l(h0 + 0x4f7e);
        m.l(h0 + 0x4f7e, 0);
        switch (a0 - h0) {
            case -0x626c -> spawn(4);
            case -0x6714 -> spawn(20);
            case -0x64f6 -> afterBoss(entryD1);
            default -> throw new Untranslated(String.format("h0_%x (appel différé)", a0 - h0));
        }
    }

    /**
     * {@code h0_69a6} : après le boss, quand l'écran est vide : vague de 9 ennemis {@code h0_792e(N1)}
     * (leur position vient de la trajectoire ; celle de la création est un reste de registres).
     */
    void afterBoss(int d1) {
        if (enemiesRemain()) return;
        m.w(h0 + unmapped(0, 0x8c9e), 0);
        m.w(h0 + unmapped(0, 0x8c58), 0);
        m.l(h0 + unmapped(0, 0x8c5a), h0 + unmapped(0, 0x8c5e));
        nextWave();
        m.w(h0 + MAX_OBJECTS, 9);
        int d0 = 0;
        for (int i = 0; i < 9; i++) {
            int r = create((short) d0, (short) d1, h0 + unmapped(0, 0x792e), 0);
            d0 = r < 0 ? 0xffff : 0;
        }
    }

    /** {@code h0_8c0c(N1)} : ennemi de la vague : trajectoire {@code h0_8d48(N1)} décalée de $10 à chaque fois, image suivante. */
    void swarmInit(int obj) {
        int a1 = m.l(obj + 0x1e);
        int a2 = h0 + unmapped(0, 0x8d48);
        m.l(obj + 0x42, a2);
        a2 += m.l(h0 + unmapped(0, 0x8c9a));
        m.l(h0 + unmapped(0, 0x8c9a), m.l(h0 + unmapped(0, 0x8c9a)) + 0x10);
        m.l(obj + 0x3e, a2);
        m.l(a1 + 0x2a, m.l(m.l(h0 + unmapped(0, 0x8c5a))));
        m.l(h0 + unmapped(0, 0x8c5a), m.l(h0 + unmapped(0, 0x8c5a)) + 4);
        m.w(obj + 0x46, 0x118);
        m.w(obj + 0x48, m.w(h0 + unmapped(0, 0x8c58)));
        m.w(h0 + unmapped(0, 0x8c58), m.w(h0 + unmapped(0, 0x8c58)) + 0xc);
    }

    /** {@code h0_8ca0(N1)} : ennemi de la vague : trajectoire ; au signal {@code h0_8c9e(N1)}, il tombe ({@code h0_8d16(N1)}). */
    void swarm(int obj) {
        if (m.w(h0 + unmapped(0, 0x8c9e)) != 0) {
            m.l(obj, h0 + unmapped(0, 0x8d16));
            m.w(obj + 0x46, random(0x19));
            m.w(obj + 0x14, 0);
            show(obj);
            return;
        }
        short d1 = (short) (scrollX() + m.w(obj + 0x46));
        if (m.w(obj + 0x46) > 0) {
            m.w(obj + 0x48, m.w(obj + 0x48) - 3);
            if (m.w(obj + 0x48) < 0) {
                m.w(obj + 0x46, m.w(obj + 0x46) - 6);
                m.w(obj + 0x48, -1);
            }
        }
        pathXY(obj, d1, 0x18);
        show(obj);
    }

    /** {@code h0_8d16(N1)} : chute après un délai au hasard. */
    void swarmFall(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) {
            m.w(obj + 0x14, m.w(obj + 0x14) + 1);
            m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
            if ((short) (m.w(obj + 0x1c) - 0x120) >= 0) { remove(obj); return; }
        }
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        show(obj);
    }

    /** {@code h0_5fd2} : éclat d'explosion. */
    void shard(int obj) {
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) < 0) { explosionEnd(obj); return; }
        show(obj);
    }

    // ------------------------------------------------------------------ armes du joueur

    /** registre d6 de l'original pendant les armes : son mot bas dit « un tir peut partir » ; chaque tir l'efface */
    int fire;

    /** CIA A, port A : bouton de tir du joueur (+$c = numéro du bit) ; vrai si appuyé */
    private boolean firePressed(int p) {
        return ((m.cia(0xbfe001) >>> (m.l(p + 0xc) & 7)) & 1) == 0;
    }

    /** Une des images d'arme à rayon ($138ea, $138f6, $1390a) est-elle affichée ? */
    private boolean beamFrame(int anim) {
        return anim == h0 + 0x15608 || anim == h0 + 0x15614 || anim == h0 + 0x15628;
    }

    /** Position d'un tir recopiée dans sa structure de sprite (+8). */
    private void shotSprite(int a1) {
        int a2 = m.l(a1 + 8);
        m.w(a2, m.w(a1));
        m.w(a2 + 2, m.w(a1 + 4));
    }

    /**
     * {@code h0_d9d6} (boucle principale) : armes du joueur 1 : cadence ({@code h0_d9ce}), bouton de
     * tir ({@code h0_4550}), PLASMA chargé, tirs latéraux, canons, missiles à tête chercheuse, rayon.
     */
    void weapons() {
        int p = h0 + PLAYER;
        fire = 0;
        m.l(h0 + 0xd9ce, m.l(h0 + 0xd9ce) - 1);
        if (m.l(h0 + 0xd9ce) < 0) {
            fire = m.l(p + 0x10);
            boolean keep = m.w(h0 + 0x1fa) != 0 && (m.w(p + 0x5c) == 4 || m.w(h0 + 0x1fc) != 0);
            if (!keep && fire != 1) fire = 0;
        }
        m.l(h0 + 0xd9d2, fire);
        m.l(h0 + 0xdae6, m.l(h0 + 0xd9d2));
        fireButton();
        fire = m.l(h0 + 0xd9d2);
        if (m.w(p + 0x5c) != 4) {
            fire = m.l(h0 + 0xd9d2);
            if (m.l(h0 + 0x462a) - m.l(p + 0x10) < 0) {
                chargedShot(p);
                weaponsEnd(p);
                return;
            }
            fire = m.l(h0 + 0xd9d2);
            if ((short) (m.w(p + 0x5c) - 3) < 0) {                       // h0_dff2 : tirs latéraux
                int d7 = (short) (scrollX() + 0x160);
                sideShot(p, h0 + 0xd7ce, false, d7);
                sideShot(p, h0 + 0xd80e, true, d7);
            }
            fire = m.l(h0 + 0xd9d2);
        }
        if (m.w(p + 0x5c) == 4) {
            beam(p);
        } else {                                                         // h0_e130 : canons
            int d7 = (short) (scrollX() + 0x160);
            gun(p, h0 + 0xd4ce, d7);
            gun(p, h0 + 0xd50e, d7);
            if (beamFrame(m.l(h0 + 0xff24))) {
                if (!(m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 3)) {
                    gun(p, h0 + 0xd54e, d7);
                    if (!(m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 2)) gun(p, h0 + 0xd58e, d7);
                }
            } else {
                gun(p, h0 + 0xd54e, d7);
                gun(p, h0 + 0xd58e, d7);
            }
        }
        weaponsEnd(p);
    }

    /** {@code h0_da5e} : missiles, recul, puis réglages selon l'arme. */
    private void weaponsEnd(int p) {
        fire = m.l(h0 + 0xd9d2);
        if (m.w(p + 0x48) != 0) homingMissiles(p);
        recoilShot(p);
        if (m.w(p + 0x5c) == 3) {                                        // h0_daf4 : MAGMA
            m.w(h0 + 0x100b2, 0x3e80); m.w(h0 + 0x100b4, 0x160);
            m.w(h0 + 0x10118, 0x3e80); m.w(h0 + 0x1011a, 0x160);
            m.w(h0 + 0x1017e, 0x7d00); m.w(h0 + 0x10180, 0x160);
            m.w(h0 + 0x101e4, 0x7d00); m.w(h0 + 0x101e6, 0x160);
            if (m.w(p + 0x50) == 1) return;
            if (!beamFrame(m.l(h0 + 0xff24))) return;
            if (m.w(p + 0x50) != 2) { m.w(h0 + 0xff1a, 0x7d00); m.w(h0 + 0xff1c, 0x160); }
            m.w(h0 + 0xff80, 0x7d00); m.w(h0 + 0xff82, 0x160);
            m.w(h0 + 0x100b2, 0x3e80); m.w(h0 + 0x100b4, 0x160);
            m.w(h0 + 0x10118, 0x3e80); m.w(h0 + 0x1011a, 0x160);
            return;
        }
        if ((short) (m.w(p + 0x5c) - 3) < 0) return;                     // h0_dc70
        m.w(h0 + 0x100b2, 0x3e80); m.w(h0 + 0x100b4, 0x160);
        m.w(h0 + 0x10118, 0x3e80); m.w(h0 + 0x1011a, 0x160);
    }

    /** {@code h0_da74} : pendant le recul ({@code h0_1fb6}), la flamme suit le vaisseau. */
    private void recoilShot(int p) {
        if (m.w(h0 + 0x1fb6) == 0) return;
        int a2 = h0 + 0x1024a;
        short d0 = (short) (m.w(p) + 3 * m.w(p + 0x18));
        short d1 = (short) (m.w(p + 6) + 3 * m.w(p + 0x1c));
        d1 += (short) divu(m.l(h0 + 0x1c0), 0x2e);
        d0 -= 2;
        d1 += 4;
        m.w(a2, d0);
        m.w(a2 + 2, d1);
    }

    /**
     * {@code h0_4550} : bouton de tir : durée d'appui ({@code +$10}) ; relâché, remise à zéro au-delà du
     * seuil {@code h0_462a} ; bruit de tir au premier appui, ou tous les 3 pas en tir automatique.
     */
    void fireButton() {
        int p = h0 + PLAYER;
        if (m.l(h0 + 0x1e4) != 0) m.w(h0 + 0x1fa, m.w(h0 + 0x12a4));
        if (m.w(h0 + 0x1fa) == 0) return;
        boolean pressed = false;
        if (m.w(p + 0x6c) == 0 && m.w(p + 0x68) == 0) {
            if (m.l(h0 + 0x1e4) != 0 && m.w(h0 + 0x12a4) != 0) pressed = true;
            else pressed = firePressed(p);
        }
        if (pressed) {
            m.l(p + 0x10, m.l(p + 0x10) + 1);
        } else {
            m.w(h0 + 0x1fe, 0);
            if (m.l(h0 + 0x462a) - m.l(p + 0x10) >= 0) m.l(p + 0x10, 0);
        }
        if (m.w(h0 + 0x1fc) == 0 && m.w(p + 0x5c) != 4) {
            if (m.l(p + 0x10) != 1) return;
        } else {
            m.w(h0 + 0x1fe, m.w(h0 + 0x1fe) + 1);
            if ((short) (m.w(h0 + 0x1fe) - 3) < 0) return;
            m.w(h0 + 0x1fe, 0);
        }
        sound(m.w(h0 + 0x4608), 2);
    }

    /** les quatre tirs principaux */
    private static final int[] GUNS = {0xd4ce, 0xd50e, 0xd54e, 0xd58e};

    /**
     * {@code h0_dc9c} : PLASMA chargé (+$40 = niveau) : tir tenu, la charge plafonne ($18/$1a/$23),
     * les quatre tirs restent devant le vaisseau ; au lâcher, ils partent ({@code h0_ddf8}).
     */
    private void chargedShot(int p) {
        if (m.w(p + 0x40) == 0) {
            m.l(h0 + 0xd9ce, 2);
            m.l(h0 + 0xd9d2, 2);
            m.l(h0 + 0xdf5e, 0);
            m.l(p + 0x10, 2);
            return;
        }
        if (firePressed(p)) {
            int level = m.w(p + 0x40);
            int cap = level == 1 ? 0x18 : level == 2 ? 0x1a : level == 3 ? 0x23 : -1;
            if (cap >= 0 && m.l(p + 0x10) - cap >= 0) m.l(p + 0x10, cap);
            if (m.l(h0 + 0xdf5e) == 0) {
                int d5 = m.l(h0 + 0x462a);
                d5 = setw(d5, d5 + 1);
                if (d5 == m.l(p + 0x10)) {
                    sound(2, 0);
                    for (int g : GUNS) m.l(m.l(h0 + g + 8) + 0x2a, h0 + unmapped(0, 0x13926));
                }
                short d0 = (short) (m.w(p) + 0xb), d1 = (short) (m.w(p + 4) + 1);
                for (int g : GUNS) {
                    int a1 = h0 + g, a2 = m.l(a1 + 8);
                    m.w(a1, d0);
                    m.w(a2, d0);
                    m.w(a1 + 4, d1);
                    m.w(a2 + 2, d1);
                }
                return;
            }
        }
        m.l(h0 + 0xdf5e, m.l(h0 + 0xdf5e) + 1);
        int d7 = (short) (scrollX() + 0x160);
        int a2 = h0 + 0xdf62;
        if (m.l(h0 + 0x610) - 0x1a >= 0) {
            a2 += 0x30;
            if (m.l(h0 + 0x610) - 0x23 >= 0) a2 += 0x30;
        }
        short speed = m.w(h0 + 0xe298);
        for (int g : GUNS) m.w(h0 + g + 0xc, speed);
        for (int i = 0; i < 4; i++) m.l(m.l(h0 + GUNS[i] + 8) + 0x2a, a2 + 0xc * i);
        sound(0xe, 0);
        if ((short) (m.w(m.l(h0 + 0xd4d6) + 0x1c) - 0x3e80) < 0)
            for (int g : GUNS) m.w(m.l(h0 + g + 8) + 0x1c, 0x36b0);
        gun(p, h0 + 0xd4ce, d7);
        if (m.l(h0 + 0xdf5e) - 2 < 0) return;
        gun(p, h0 + 0xd50e, d7);
        if (m.l(h0 + 0xdf5e) - 3 < 0) return;
        gun(p, h0 + 0xd54e, d7);
        if (m.l(h0 + 0xdf5e) - 3 < 0) return;
        m.l(p + 0x10, 2);
        m.l(h0 + 0xdf5e, 0);
    }

    /**
     * {@code h0_e1d0} : un tir principal : avance (+$c ×2) ; sorti à droite, il est rangé ($3e80) et,
     * si un tir peut partir, il repart du vaisseau (+$24, +$a) ; sinon il accélère jusqu'à la vitesse
     * {@code h0_e298} (doublée pour le rayon MAGMA).
     */
    private void gun(int p, int a1, int d7) {
        m.w(a1, m.w(a1) + 2 * m.w(a1 + 0xc));
        if ((short) ((short) d7 - m.w(a1)) < 0) {
            m.w(a1, 0x3e80);
            if ((short) fire != 0) {
                m.l(h0 + 0xd9ce, m.w(h0 + 0x1fc) != 0 ? 3 : 2);
                m.w(a1 + 0xc, 0);
                m.w(a1, m.w(p));
                m.w(a1, m.w(a1) + 0x24);
                m.w(a1 + 4, m.w(p + 4));
                m.w(a1 + 4, m.w(a1 + 4) + 0xa);
                shotSprite(a1);
                m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xe29a));
                fire &= 0xffff0000;
                return;
            }
        }
        short d0 = m.w(h0 + 0xe298);
        if (m.w(p + 0x5c) == 3 && beamFrame(m.l(m.l(a1 + 8) + 0xa))) d0 += d0;
        if (d0 != m.w(a1 + 0xc)) m.w(a1 + 0xc, m.w(a1 + 0xc) + 2);
        shotSprite(a1);
    }

    /**
     * {@code h0_e022} : tir latéral (haut, puis bas) : avance de $18, dérive verticale (+$10, quartée
     * avec le LAZER) ; le premier sorti repart avec le second à la trame suivante ({@code h0_e126}).
     */
    private void sideShot(int p, int a1, boolean second, int d7) {
        m.w(a1, m.w(a1) + 0x18);
        short d5 = m.w(a1 + 0x10);
        if ((short) (m.w(p + 0x5c) - 2) >= 0) d5 = d5 < 0 ? (short) -((-d5 & 0xffff) >>> 2) : (short) ((d5 & 0xffff) >>> 2);
        m.w(a1 + 4, m.w(a1 + 4) + d5);
        if (m.w(h0 + 0xe126) != 0) {
            m.w(h0 + 0xe126, 0);
        } else {
            if (second) { shotSprite(a1); return; }
            if (Integer.compareUnsigned(d7 & 0xffff, m.uw(a1)) > 0) { shotSprite(a1); return; }
            m.w(a1, 0x3e80);
            if ((short) fire == 0) { shotSprite(a1); return; }
            m.w(h0 + 0xe126, 1);
        }
        m.l(h0 + 0xe12c, 0xc);
        m.w(a1 + 0xc, 0);
        int a2 = m.l(a1 + 8);
        m.w(a1, m.w(p) + 0x16);
        short d0 = (short) (m.w(p + 4) + (second ? 0xd : -7));
        if ((short) (m.w(p + 0x5c) - 2) >= 0) d0 += second ? 4 : 1;
        m.w(a1 + 4, d0);
        m.l(a2 + 0x2a, m.l(h0 + 0xe128));
        if (second) m.l(a2 + 0x2a, m.l(a2 + 0x2a) + 0x24);
        shotSprite(a1);
        fire &= 0xffff0000;
    }

    /** {@code h0_e2a2} : rayon (arme 4) : segments qui avancent, tête du rayon, extension tant que le tir est tenu. */
    private void beam(int p) {
        m.w(h0 + 0xe3e2, m.w(h0 + 0xe3e2) + 4);
        for (int a : new int[]{0xd88e, 0xd8ce, 0xd90e, 0xd94e, 0xd98e}) {
            m.w(h0 + a, m.w(h0 + a) + 0x20);                             // h0_caf2(N1) : addi.w #$20,0(a1)
            shotSprite(h0 + a);
        }
        beamSegments();
        m.l(h0 + 0xe3e6, m.l(h0 + 0xe3e6) - 1);
        if (!firePressed(p)) m.l(p + 0x10, 0);
        m.l(h0 + 0xe3f2, m.l(h0 + 0xe3f2) - 1);
        m.l(h0 + 0xe3ee, m.l(h0 + 0xe3ee) - 1);
        int d7 = (short) (scrollX() + 0x160);
        int a1 = h0 + 0xd84e;
        m.w(a1, m.w(a1) + m.w(a1 + 0xc));
        launch:
        if ((short) ((short) d7 - m.w(a1)) < 0) {
            m.w(a1, 0x3e80);
            if (m.l(h0 + 0xe3ee) >= 0) break launch;
            m.l(h0 + 0xe3ee, 0);
            if (m.l(h0 + 0xe3f2) < 0) {
                if (!firePressed(p) || m.w(h0 + 0x1fa) == 0 || m.w(p + 0x6c) != 0 || m.w(p + 0x68) != 0) break launch;
                m.l(h0 + 0xe3f2, 6);
            }
            m.w(a1 + 0xc, m.w(h0 + 0xe3f6));
            m.w(a1, m.w(p) + 0x1a);
            m.w(a1 + 4, m.w(p + 4) + 6);
            m.l(h0 + 0xe3e6, 6);
            m.w(h0 + 0xe3e2, m.w(a1));
            m.w(h0 + 0xe3e4, m.w(a1 + 4));
            shotSprite(a1);
            m.l(m.l(a1 + 8) + 0x2a, h0 + 0x154d0);
            m.w(h0 + 0xe3f6, 0x20);
            return;
        }
        shotSprite(a1);
        m.w(h0 + 0xe3f6, 0x20);
    }

    /** {@code h0_e410} : le segment du rayon dû à ce pas ({@code h0_e3e6} = 6..2) prend la position de la tête. */
    private void beamSegments() {
        int a4 = m.l(h0 + 0xe29a);
        m.w(h0 + 0xe3ea, ~m.w(h0 + 0xe3ea));
        if (m.w(h0 + 0xe3ea) != 0) a4 += 0x3c;
        short d3 = m.w(h0 + 0xe3e2), d4 = m.w(h0 + 0xe3e4);
        int n = (short) m.l(h0 + 0xe3e6);
        int seg = n == 6 ? h0 + 0xd88e : n == 5 ? h0 + 0xd8ce : n == 4 ? h0 + 0xd90e : n == 3 ? h0 + 0xd94e : n == 2 ? h0 + 0xd98e : 0;
        if (seg == 0) return;
        int a1 = seg, a2 = m.l(a1 + 8);
        m.w(a1, d3);
        m.w(a1 + 4, d4);
        m.w(a2, d3);
        m.w(a2 + 2, d4);
        m.l(a2 + 0x2a, n == 2 ? h0 + 0x154dc : a4);
    }

    /** {@code h0_e4fa} : missiles à tête chercheuse (BUILD, +$48 = nombre, 1-4). */
    private void homingMissiles(int p) {
        m.w(h0 + 0xe74c, m.w(h0 + 0xe74c) - 1);
        homing(p, h0 + 0xd5ce);
        if ((short) (m.w(p + 0x48) - 2) < 0) return;
        homing(p, h0 + 0xd60e);
        if ((short) (m.w(p + 0x5c) - 3) >= 0) return;
        if ((short) (m.w(p + 0x48) - 3) < 0) return;
        homing(p, h0 + 0xd64e);
        if ((short) (m.w(p + 0x48) - 4) < 0) return;
        homing(p, h0 + 0xd68e);
    }

    /** {@code h0_e554} : un missile : à l'écran, il vire vers sa cible ; sinon il peut repartir et choisir une cible. */
    private void homing(int p, int a1) {
        short x = m.w(a1);
        boolean onScreen = (short) (scrollX() - x) < 0 && (short) ((short) (scrollX() + 0x160) - x) >= 0
                && m.w(a1 + 4) >= 0 && (short) (m.w(a1 + 4) - 0x140) < 0;
        if (onScreen) {
            int target = m.l(a1 + 0x1c);
            if (m.w(target + 0x4e) == 0) {
                steerMissile(a1, target);
                return;
            }
            chooseTarget(a1);
        } else if ((short) fire != 0 && m.w(h0 + 0xe74c) < 0) {
            m.w(a1 + 4, 0x190);
            m.w(h0 + 0xe74c, 4);
            short d0 = m.w(p);
            m.w(a1 + 4, m.w(p + 4));
            d0 += 0xa;
            m.w(a1, d0);
            m.w(a1 + 0xc, 4);
            m.w(a1 + 0x10, 4);
            chooseTarget(a1);
        }
        m.w(a1, m.w(a1) + m.w(a1 + 0xc));
        m.w(a1 + 4, m.w(a1 + 4) + m.w(a1 + 0x10));
        shotSprite(a1);
    }

    /** {@code h0_e5b6} : cible = premier ennemi actif qui n'est pas déjà visé par un autre missile. */
    private void chooseTarget(int a1) {
        int a3 = h0 + 0xe74e;
        boolean found = false;
        for (int i = 0; i < 15; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj == 0) continue;
            a3 = obj;
            if (m.w(a3 + 0x4e) != 0) continue;
            if (a3 == m.l(h0 + 0xd5ea) || a3 == m.l(h0 + 0xd62a) || a3 == m.l(h0 + 0xd66a) || a3 == m.l(h0 + 0xd6aa)) continue;
            found = true;
            break;
        }
        if (!found && m.w(a3 + 0x4e) != 0) a3 = h0 + 0xe74e;
        m.l(a1 + 0x1c, a3);
        m.l(a1 + 0x20, 0);
    }

    /** {@code h0_e63a} : virage vers la cible tous les 3 pas (±2, vitesse bornée à ±8), image selon la direction. */
    private void steerMissile(int a1, int target) {
        m.w(a1 + 0x20, m.w(a1 + 0x20) + 1);
        if ((short) (m.w(a1 + 0x20) - 3) >= 0) {
            m.w(a1 + 0x20, 0);
            m.w(a1 + 0xc, m.w(a1 + 0xc) + ((short) (m.w(a1) - m.w(target + 0x1a)) < 0 ? 2 : -2));
            m.w(a1 + 0x10, m.w(a1 + 0x10) + ((short) (m.w(a1 + 4) - m.w(target + 0x1c)) < 0 ? 2 : -2));
        }
        short d0 = m.w(a1 + 0xc), d1 = m.w(a1 + 0x10);
        if ((short) (d0 - 8) >= 0) d0 = 8;
        if ((short) (d0 + 8) < 0) d0 = -8;
        m.w(a1 + 0xc, d0);
        if ((short) (d1 - 8) >= 0) d1 = 8;
        if ((short) (d1 + 8) < 0) d1 = -8;
        m.w(a1 + 0x10, d1);
        m.w(a1, m.w(a1) + d0);
        m.w(a1 + 4, m.w(a1 + 4) + d1);
        shotSprite(a1);
        int dir = direction(m.uw(a1), m.uw(a1 + 4), m.uw(target + 0x1a), m.uw(target + 0x1c));
        dir = (short) dir;
        m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xe70c + (short) (dir * 4)));
    }

    /**
     * {@code h0_d42} : direction (0-15) de (x, y) vers (tx, ty) : quadrant, puis pente ×$c0 comparée à
     * des seuils ; renvoie d1 (mot bas significatif).
     */
    static int direction(int x, int y, int tx, int ty) {
        int d0 = x, d1 = y, d2 = tx, d3 = ty;
        int d4 = 0xf0, d5 = 0xf0;
        d4 = setw(d4, d4 - d1);
        d5 = setw(d5, d5 - d3);
        int t = d3; d3 = d5; d5 = t;
        t = d1; d1 = d4; d4 = t;
        d3 = setw(d3, (short) d3 - (short) d1);
        d2 = setw(d2, (short) d2 - (short) d0);
        if ((short) d2 == 0) {
            d1 = 0;
            if ((short) d3 < 0) d1 = (d1 & 0xffffff00) | ((d1 + 8) & 0xff);
            return d1;
        }
        int quad;
        if ((short) d3 >= 0) {
            if ((short) d2 >= 0) quad = 1;
            else { quad = 2; d2 = setw(d2, -(short) d2); }
        } else if ((short) d2 >= 0) {
            quad = 4;
            d3 = setw(d3, -(short) d3);
        } else {
            quad = 3;
            d3 = setw(d3, -(short) d3);
            d2 = setw(d2, -(short) d2);
        }
        d3 = (d3 & 0xffff) * 0xc0;
        d3 = divu(d3, d2);
        d1 = 0;
        short s = (short) d3;
        if (s < 0x3c5) { d1++; if (s < 0x11f) { d1++; if (s < 0x80) { d1++; if (s < 0x26) d1++; } } }
        switch (quad) {
            case 2 -> { if ((d1 & 0xffff) != 0) d1 = (0x10 - d1) & 0xff; }
            case 3 -> d1 = (d1 & 0xffffff00) | ((d1 + 8) & 0xff);
            case 4 -> d1 = (8 - d1) & 0xff;
            default -> { }
        }
        return d1;
    }

    /**
     * {@code h0_e8a6} / {@code h0_e982} (interruption Copper) : lasers latéraux (+$44) : deux tirs vers
     * le haut, deux vers le bas, $e pixels par trame ; repartent du vaisseau toutes les 4 trames.
     */
    void sideLasers() {
        int p = h0 + PLAYER;
        fire = m.l(h0 + 0xdae6);
        if (m.w(p + 0x44) == 0) return;
        m.l(h0 + 0xe97e, m.l(h0 + 0xe97e) - 1);
        laserUp(p, h0 + 0xd6ce);
        laserUp(p, h0 + 0xd70e);
        fire = m.l(h0 + 0xdae6);
        if (m.w(p + 0x44) == 0) return;
        m.l(h0 + 0xea5a, m.l(h0 + 0xea5a) - 1);
        laserDown(p, h0 + 0xd74e);
        laserDown(p, h0 + 0xd78e);
    }

    /** {@code h0_e8c4} : laser latéral vers le haut ; arrêté par le décor ({@link #laserScenery}). */
    private void laserUp(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) - 0xe);
        int a2 = m.l(a1 + 8);
        if ((short) (m.w(a2 + 2) - 0x10) >= 0) {
            m.w(a2 + 2, m.w(a2 + 2) - 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) - 0x284);
        } else {
            m.l(a2, 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xe97e) < 0) {
                m.l(h0 + 0xe97e, 3);
                laserStart(p, a1, -0x14);
                return;
            }
        }
        laserScenery(a1);
    }

    /** {@code h0_e9a0} : laser latéral vers le bas ; arrêté par le décor. */
    private void laserDown(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) + 0xe);
        if ((short) (m.w(a1 + 4) - 0x140) < 0) {
            int a2 = m.l(a1 + 8);
            m.w(a2 + 2, m.w(a2 + 2) + 0xe);
            m.l(a1 + 0x2c, m.l(a1 + 0x2c) + 0x284);
        } else {
            m.l(m.l(a1 + 8), 0x3500005);
            if ((short) fire != 0 && m.l(h0 + 0xea5a) < 0) {
                m.l(h0 + 0xea5a, 3);
                laserStart(p, a1, 0x16);
                return;
            }
        }
        laserScenery(a1);
    }

    /**
     * Départ d'un laser latéral ({@code h0_e8f6} / {@code h0_e9d2}) : position du vaisseau, pointeur
     * dans le décor ({@code h1_2800} + x/16 mots + y × $2e + décalage +$28), sprite du vaisseau.
     */
    private void laserStart(int p, int a1, int dy) {
        m.w(a1 + 0xc, 0);
        m.w(a1, m.w(p) + 4);
        m.w(a1 + 4, m.w(p + 4) + dy);
        int a2 = h1 + 0x2800 + ((m.uw(p) >>> 4) << 1);
        int lo = (m.uw(p + 4) * 0x2e) & 0xffff;
        int d6 = ((short) lo & 0xffff0000) | ((lo + m.w(a1 + 0x28)) & 0xffff);     // ext.l puis add.w
        m.l(a1 + 0x2c, a2 + d6);
        a2 = m.l(a1 + 8);
        m.l(a2, m.l(h0 + SHIP_SPRITE));
        m.w(a2 + 2, m.w(a2 + 2) + dy);
        m.w(a2, m.w(a2) + 4);
        fire &= 0xffff0000;
    }

    /** {@code h0_e962} : laser sur du décor : rangé hors de l'écran (x = $1fe4), sprite effacé. */
    private void laserScenery(int a1) {
        if (m.w(m.l(a1 + 0x2c)) == 0) return;
        m.w(a1, 0x1fe4);
        m.l(m.l(a1 + 8), 0x3500005);
    }

    // ------------------------------------------------------------------ barre d'améliorations

    /**
     * {@code h0_389e} (touche Espace) : active l'amélioration désignée par le curseur (+$30) : 1 SPEED,
     * 2 GUNS, 3 charge (+$40), 4 SIDE (+$44), 5 BUILD (+$48), 6 PLASMA, 7 MAGMA, 8 rayon, 9 bouclier ;
     * chacune plafonnée par la table du vaisseau ({@code h0_800}…) ; annonce, image « MAX » au plafond.
     */
    void activateUpgrade() {
        int p = h0 + PLAYER;
        int a6, d5, d6, d7, cap;
        switch (m.w(p + 0x30)) {
            case 1 -> {
                if (m.w(h0 + 0x800) == m.w(p + 0x38)) return;
                m.w(p + 0x38, m.w(p + 0x38) + 1);
                a6 = h0 + 0x638; d7 = m.uw(h0 + 0x800); d6 = 0x1b; d5 = 0x20;
                m.w(p + 0x20, m.w(p + 0x38));
                m.w(p + 0x24, m.w(p + 0x20));
                m.w(p + 0x28, 0);
                m.w(h0 + 0x1fb6, 0x20);
                m.l(h0 + 0x10274, h0 + 0x152b8);
                m.l(h0 + 0xf7e6, h0 + 0x1024a);
                m.w(p + 0x18, 0);
                d7 = upgradeEnd(p, a6, d5, d6, d7, 0x800, 0x38);
            }
            case 2 -> {
                if (m.w(h0 + 0x802) == m.w(p + 0x3c)) return;
                m.w(p + 0x3c, m.w(p + 0x3c) + 1);
                resetGuns();
                a6 = h0 + 0x63c; d7 = m.uw(h0 + 0x802); d6 = 0x27; d5 = 0x20;
                m.w(p + 0x5c, 1);
                firstLevel(p, m.w(p + 0x3c));
                weaponColours(p);
                upgradeEnd(p, a6, d5, d6, d7, 0x802, 0x3c);
            }
            case 3 -> {
                if (m.w(h0 + 0x804) == m.w(p + 0x40)) return;
                m.w(p + 0x40, m.w(p + 0x40) + 1);
                upgradeEnd(p, h0 + 0x640, 0x20, 0x29, m.uw(h0 + 0x804), 0x804, 0x40);
            }
            case 4 -> {
                if (m.w(h0 + 0x806) == m.w(p + 0x44)) return;
                m.w(h0 + 0x4778, 0x16);
                m.w(p + 0x44, m.w(p + 0x44) + 1);
                firstLevel(p, m.w(p + 0x44));
                m.l(h0 + 0xce66, h2 + 0x4e7e);
                if (m.w(p + 0x44) != 1) m.l(h0 + 0xce66, h2 + 0x526e);
                upgradeEnd(p, h0 + 0x644, 0x30, 0x28, m.uw(h0 + 0x806), 0x806, 0x44);
            }
            case 5 -> {
                if (m.w(h0 + 0x808) == m.w(p + 0x48)) return;
                m.w(p + 0x48, m.w(p + 0x48) + 1);
                firstLevel(p, m.w(p + 0x48));
                upgradeEnd(p, h0 + 0x648, 0x30, 0x23, m.uw(h0 + 0x808), 0x808, 0x48);
            }
            case 6 -> {
                if (m.w(h0 + 0x80a) == m.w(p + 0x4c)) return;
                m.w(p + 0x4c, m.w(p + 0x4c) + 1);
                resetGuns();
                firstLevel(p, m.w(p + 0x4c));
                m.w(p + 0x5c, 2);
                weaponColours(p);
                upgradeEnd(p, h0 + 0x64c, 0x24, 0x20, m.uw(h0 + 0x80a), 0x80a, 0x4c);
            }
            case 7 -> {
                if (m.w(h0 + 0x80c) == m.w(p + 0x50)) return;
                m.w(p + 0x50, m.w(p + 0x50) + 1);
                resetGuns();
                firstLevel(p, m.w(p + 0x50));
                m.w(p + 0x5c, 3);
                weaponColours(p);
                upgradeEnd(p, h0 + 0x650, 0x20, 0x21, m.uw(h0 + 0x80c), 0x80c, 0x50);
            }
            case 8 -> {
                if (m.w(h0 + 0x80e) == m.w(p + 0x52)) return;
                m.w(p + 0x52, m.w(p + 0x52) + 1);
                resetBeam();
                m.w(p + 0x5c, 4);
                firstLevel(p, m.w(p + 0x52));
                weaponColours(p);
                upgradeEnd(p, h0 + 0x652, 0x30, 0x22, m.uw(h0 + 0x80e), 0x80e, 0x52);
            }
            case 9 -> {
                if (m.w(p + 0x56) != 0) return;
                m.w(p + 0x56, m.w(p + 0x56) + 1);
                speakNow(h0 + 0x383e);
                m.w(h0 + 0x3c08, -1);
                m.w(p + 0x58, 0x4e2);
                int d1 = maxIcon(p);
                upgradeDone(p, -1, 0, 0, 0, d1);
            }
            default -> { }
        }
    }

    /** Fin commune : au plafond, image « MAX » ({@code h0_3c40}), puis {@code h0_3c0a}. */
    private int upgradeEnd(int p, int a6, int d5, int d6, int d7, int cap, int field) {
        int d1 = entryD1;
        if (m.w(h0 + cap) == m.w(p + field)) d1 = maxIcon(p);
        upgradeDone(p, d7, a6, d6, d5, d1);
        return d7;
    }

    /** {@code h0_3d80} : premier niveau d'une arme : un cran de SPEED en plus. */
    private void firstLevel(int p, int level) {
        if ((short) level != 1) return;
        m.w(p + 0x28, m.w(p + 0x28) + 1);
        m.w(p + 0x24, 1);
    }

    /** {@code h0_374a} : annonce vocale immédiate. */
    private void speakNow(int a6) {
        m.w(h0 + 0x3808, 0);
        m.l(h0 + 0x380a, 0);
        m.l(h0 + 0x37e4, a6);
        m.l(h0 + 0x37e0, 0);
    }

    /** {@code h0_3c0a} : annonce, réglages des tirs, images des tirs, curseur remis à zéro. */
    private void upgradeDone(int p, int d7, int a6, int d6, int d5, int d1) {
        upgradeAnnounce(d7, a6, d6, d5);
        shotSettings(p, d1);
        shotImages(p);
        m.w(p + 0x30, 0);
        m.w(h0 + 0x44d4, 4);
        if (m.u8(h0 + 0x188) != 0) m.w(h0 + 0x44d4, 1);
    }

    /** {@code h0_3d96} : bruit et annonce de l'amélioration (au plafond : son 1, sinon 0 ; SPEED : voix $1c). */
    private void upgradeAnnounce(int d7, int a6, int d6, int d5) {
        if (d7 == -1) return;
        if (a6 == h0 + 0x638) {
            sound(1, 1);
            sound(0x1c, 2);
            return;
        }
        int msg;
        if (m.w(a6) == 1) {
            sound(0x10, 1);
            msg = h0 + 0x3826;
        } else {
            sound((short) d7 == m.w(a6) ? 1 : 0, 1);
            msg = h0 + 0x380e;
        }
        m.l(msg, d6);
        m.l(msg + 4, d5);
        speakNow(msg);
    }

    /** {@code h0_3e36} : vitesse des tirs latéraux (+$44) et des tirs selon l'arme et son niveau ; bruit de tir. */
    private void shotSettings(int p, int d1) {
        int d0 = m.w(p + 0x44);
        if (d0 == 1) d1 = setw(d1, 8);
        if (d0 == 2) d1 = setw(d1, 0x10);
        for (int a : new int[]{0xd662, 0xd6a2, 0xd6e2, 0xd722, 0xd762, 0xd7a2}) m.w(h0 + a, d1);
        int field, table;
        switch (m.w(p + 0x5c)) {
            case 1 -> { field = 0x3c; table = h0 + 0x3f06; }
            case 2 -> { field = 0x4c; table = h0 + 0x3f22; }
            case 3 -> { field = 0x50; table = h0 + 0x3f3e; }
            case 4 -> { field = 0x52; table = h0 + 0x3f5a; }
            default -> { return; }
        }
        int idx = (short) (2 * (short) (m.w(p + field) - 1));
        d1 = m.w(table + idx);
        int d2 = m.w(table + 0xe + idx);
        m.w(h0 + 0x4608, d2);
        for (int a : new int[]{0xd4e2, 0xd522, 0xd562, 0xd5a2, 0xd7e2, 0xd822}) m.w(h0 + a, d1);
    }

    /**
     * {@code h0_3f76} : images des tirs principaux et latéraux selon l'arme et son niveau (entrées de
     * 16 octets ; le mot +10 est recopié dans les quatre canons, +$28).
     */
    private void shotImages(int p) {
        int field, table;
        switch (m.w(p + 0x5c)) {
            case 1 -> { field = 0x3c; table = h0 + 0x4008; }
            case 2 -> { field = 0x4c; table = h0 + 0x4068; }
            case 3 -> { field = 0x50; table = h0 + 0x40d8; }
            case 4 -> { field = 0x52; table = h0 + 0x4108; }
            default -> { return; }
        }
        int d0 = (m.uw(p + field) - 1) & 0xffff;
        d0 <<= 4;
        int a = table + (short) d0;
        m.l(h0 + 0xe29a, m.l(a));
        m.l(h0 + 0xe128, m.l(a + 4));
        int w = m.w(a + 10);
        for (int g : new int[]{0xd4f6, 0xd536, 0xd576, 0xd5b6}) m.w(h0 + g, w);
    }

    /** {@code h0_3c40} : image « MAX » posée au blitter sur l'icône de l'amélioration ; renvoie d1 (source). */
    private int maxIcon(int p) {
        m.custom(0x96, 0x8400);
        m.customL(0x40, 0xdfc0000);
        m.customL(0x44, -1);
        m.custom(0x62, 0);
        m.customL(0x64, 0);
        int d0 = (short) ((m.uw(p + 0x30) * 0x114) & 0xffff);
        int d1 = h2 + 0xd85e + d0;
        m.customL(0x50, d1);
        m.customL(0x4c, h3 + 0x564b2);
        m.customL(0x54, h3 + 0x564b2);
        m.custom(0x58, 0x197);
        m.custom(0x96, 0x400);
        return d1;
    }

    /** {@code h0_dc2e} : tirs principaux et latéraux rangés hors de l'écran. */
    void resetGuns() {
        for (int a : new int[]{0xd4d2, 0xd512, 0xd552, 0xd592, 0xd6d2, 0xd712, 0x10180, 0x101e6}) m.w(h0 + a, 0x190);
    }

    /** {@code h0_dbaa} : rayon remis à zéro, puis {@link #resetGuns}. */
    void resetBeam() {
        m.w(h0 + 0xe3f6, 0x32c8);
        m.w(h0 + 0xe3e2, 0x32c8);
        m.w(h0 + 0xe3e4, 0x190);
        for (int a : new int[]{0xd84e, 0xd88e, 0xd8ce, 0xd90e, 0xd94e, 0xd98e}) {
            m.w(h0 + a, m.w(h0 + a + 0x18));
            m.w(h0 + a + 4, m.w(h0 + a + 0x1a));
        }
        resetGuns();
    }

    /** {@code h0_44d6} : couleurs du panneau de l'arme (liste Copper) selon l'arme. */
    void weaponColours(int p) {
        int a0 = switch (m.w(p + 0x5c)) {
            case 1 -> h2 + 0x27c9e;
            case 2 -> h2 + 0x27c92;
            case 3 -> h2 + 0x27c96;
            case 4 -> h2 + 0x27c9a;
            default -> p;
        };
        for (int c : new int[]{0x276c2, 0x27896, 0x27bd2}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
    }

    // ------------------------------------------------------------------ fin de niveau

    /**
     * {@code h0_cd12} (appel différé de la fin de niveau) : nouvelles images décompressées
     * ({@code h0_2b22c} → {@code h3_6c22}), plan de masque refait au blitter, tir rendu possible.
     */
    void endOfLevelGraphics() {
        unpack(h0 + 0x2b22c, h3 + 0x6c22);
        buildMask();
        frameWait.accept(8);                                             // durée sur le 68000 : 8 trames
        m.w(h0 + 0x1fa, 1);
    }

    /**
     * {@code h0_16dd8} : décompression « ATN! » (Imploder) : le bloc compressé est recopié à la
     * destination ((fin / 4 + $40) mots longs), puis décompressé sur place.
     */
    void unpack(int src, int dst) {
        int longs = (m.l(src + 8) >>> 2) + 0x40;
        for (int i = 0; i < longs * 4; i += 4) m.l(dst + i, m.l(src + i));
        int end = m.l(dst + 8);
        byte[] packed = java.util.Arrays.copyOfRange(m.ram, dst, dst + end + 0x32);
        byte[] out = px.disk.Imploder.decompress(packed, 0);
        for (int i = 0; i < out.length; i++) m.b(dst + i, out[i]);
    }

    /** {@code h0_eb66} : plan {@code h3_5a2} effacé, puis OU des 5 plans de {@code h3_6c22} (masque, h0_f208). */
    private void buildMask() {
        for (int i = 0; i < 0x5000; i += 4) m.l(h3 + 0x5a2 + i, 0);
        int a0 = h3 + 0x6c22, a1 = h3 + 0x5a2;
        m.custom(0x96, 0x8400);
        m.customL(0x44, -1);
        m.customL(0x40, 0xdfc0000);
        int d1 = 0x140, d2 = 0x200;
        int d3 = ((d1 & 0xffff) >>> 3) * (d2 & 0xffff);
        d2 = (d2 << 6) & 0xffff;
        d1 = (d1 & 0xffff) >>> 4;
        d2 = (d2 + d1) & 0xffff;
        m.customL(0x62, 0);
        m.custom(0x66, 0);
        for (int plane = 0; plane < 5; plane++, a0 += d3) {
            m.customL(0x50, a0);
            m.customL(0x4c, a1);
            m.customL(0x54, a1);
            m.custom(0x58, d2);
        }
        m.custom(0x96, 0x400);
    }

    // ------------------------------------------------------------------ interruption audio

    /**
     * {@code h0_2170} (interruption audio, vecteur $70) : voix en flux : le tampon de $100 octets qui
     * vient d'être joué ({@code h3_0} / {@code h3_100(N1)}, en alternance) est rempli avec la suite de
     * l'échantillon ; en fin d'échantillon, la voie 2 est rendue silencieuse.
     */
    public void audioInterrupt() {
        if ((m.uw(0xdff01e) & 0x400) != 0) {
            int a0 = h0 + 0x24c0, a1 = h3;
            int left = m.l(a0 + 2);
            if (left < 0) {
                m.customL(0xc0, h3 + 0x200);
                m.custom(0xc4, 1);
                m.custom(0xc8, 0);
                m.custom(0x9a, 0x200);
                m.w(h0 + 0x24d6, 0);
            } else {
                m.w(a0, ~m.w(a0));
                if (m.w(a0) != 0) a1 += 0x100;
                m.customL(0xc0, a1);
                int a2 = m.l(a0 + 6);
                m.l(a0 + 6, m.l(a0 + 6) + 0x100);
                m.l(a0 + 2, m.l(a0 + 2) - 0x100);
                if (m.l(a0 + 2) >= 0) {
                    for (int i = 0; i < 0x100; i += 4) m.l(a1 + i, m.l(a2 + i));
                } else {                                                   // h0_2242 : dernier morceau
                    int d0 = (left & 0xffff) >>> 1;
                    m.custom(0xc4, d0);
                    d0 = (d0 + d0) & 0xffff;
                    for (int chunk = 0; chunk < 8; chunk++) {
                        for (int i = 0; i < 32; i += 4) m.l(a1 + chunk * 32 + i, m.l(a2 + chunk * 32 + i));
                        if (chunk == 7) break;
                        d0 = (d0 - 32) & 0xffff;
                        if ((short) d0 < 0) break;
                    }
                }
            }
            m.l(h0 + 0x20b6, 0);
        }
        m.custom(0x9c, 0x200);
    }

    /** {@code h2_23e} : interruption Copper (ligne $F0). */
    public void copperInterrupt() {
        music();
        if (m.w(h0 + 0x1c6) == 0) {
            movePlayer();
            statusSprites();
            sideLasers();
            swapScreens();
            if (m.w(h0 + 0x198) != 0) {
                scroll();
                columnStep();
            }
        }
        m.custom(0x9c, 0x10);
    }

    /** {@code h2_17e} : VBL. */
    public void verticalBlank() {
        m.w(h0 + 0x1a4, -1);
        m.w(h0 + 0x18a, ~m.w(h0 + 0x18a));
        if (m.w(h0 + 0x18a) != 0) {
            m.w(h0 + 0x18e, -1);
            m.w(h0 + 0x36a4, 1);
        }
        if (m.w(h0 + 0x19c) == 1) keyboard();
        if (m.w(h0 + 0x198) != 0) {
            steer();
            speechQueue();
            if (m.w(h0 + 0x2038) != 0) m.w(h0 + 0x2038, m.w(h0 + 0x2038) - 1);
            if (m.w(h0 + 0x1e8) != 0 || m.l(h0 + 0x1e4) != 0) throw new Untranslated("h0_1f38 (démo)");
            recoil();
            wiggle();
        }
        fadeSmooth();
        fadeOut();
        fadeStep();
        weaponPanelDelay();
        m.w(h0 + 0x19c, m.w(h0 + 0x19c) + 1);
        if ((short) (m.w(h0 + 0x19c) - 2) >= 0) {
            m.w(h0 + 0x19c, 0);
            m.w(h0 + 0x1a0, 1);
        }
        int next = m.l(h0 + 0x194);
        if (next == h0 + 0x2d20) musicNotes();
        else if (next != h0 + 0x92) throw new Untranslated(String.format("h0_%x (VBL)", next - h0));
        soundUpdate();
        speechEnd();
        m.custom(0x9c, 0x20);
    }

    /**
     * Une itération de la boucle principale ({@code h0_82c}-{@code h0_958}), quand la VBL l'a
     * libérée. Renvoie 0 pour continuer, 1 si la boucle se termine ({@code rts}), 2 pour Échap
     * ({@code jmp h0_6e}).
     */
    public int mainIteration() {
        if (m.w(h0 + 0x1ba) == 0) m.w(h0 + 0x1ba, -1);
        for (int r : new int[]{0xcdba, 0x12ae, 0x1206, 0x16b9c, 0xd9d6, 0x1322, 0x4f16, 0x4914, 0x4bcc, 0x1018,
                0xee34, 0x18a4, 0x4138, 0x4f60, 0xa50, 0xce8, 0xb7c, 0xa12}) {
            if (!system(h0 + r)) throw new Untranslated(untranslated);
        }
        if (m.l(h0 + 0x1ec) >= 0) {
            m.l(h0 + 0x1ec, m.l(h0 + 0x1ec) - 1);
            if (m.l(h0 + 0x1ec) == 0) {                                    // h0_ae4 : fin du niveau
                m.l(h0 + 0x1ec, -1);
                m.w(h0 + 0x680, 1);
                m.w(h0 + 0x1ac, 1);
                return 1;
            }
        }
        if (m.w(h0 + 0x1ac) != 0) return 1;
        if (m.l(h0 + 0x1e4) != 0) return 0;
        boolean activate = m.l(h0 + 0x1d6) - 4 >= 0;
        if (!activate) {
            switch (m.u8(h0 + 0x188)) {
                case 0x40 -> activate = true;
                case 0x45 -> {                                             // Échap : abandon
                    m.w(h0 + 0x198, 0);
                    return 2;
                }
                case 0x20 -> {                                             // A : h0_970
                    m.w(h0 + 0x1fe, 0);
                    m.w(h0 + 0x1fc, m.w(h0 + 0x1fc) != 0 ? 0 : 1);
                    m.l(h0 + 0x462a, 0x10);                               // h0_460a
                    if (m.w(h0 + 0x1fc) != 0) m.l(h0 + 0x462a, 0x4c4b400);
                    return 0;
                }
                case 0x42 -> {                                             // TAB : h0_996
                    toggleCopperPart();
                    m.w(h0 + 0x1f0, m.w(h0 + 0xe3c));
                    m.w(h0 + 0x1f2, m.w(h0 + 0x1c4));
                    return 0;
                }
                case 0x50 -> {                                             // F1 : h0_95c (triche)
                    if (m.w(h0 + 0x1cc) != 0) m.w(h0 + 0x1da, ~m.w(h0 + 0x1da));
                    return 0;
                }
                case 0x19 -> {                                             // P : h0_1d9e(N1)
                    pause();
                    return 0;
                }
                case 0x21 -> {                                             // S : h0_9ba
                    m.w(h0 + 0x1c4, ~m.w(h0 + 0x1c4));
                    copperCopy();
                    m.w(h0 + 0x1f0, m.w(h0 + 0xe3c));
                    m.w(h0 + 0x1f2, m.w(h0 + 0x1c4));
                    return 0;
                }
                case 0x59 -> {                                             // F10 : h0_9ec, hors chargeur seulement
                    if (m.w(h0 + 0xee) != 0) return 0;
                    m.w(h0 + 0x198, 0);
                    return 2;
                }
                default -> activate = (m.cia(0xbfe001) & 0x40) == 0 || (m.uw(0xdff016) & 0x400) == 0
                        || (m.uw(0xdff016) & 0x4000) == 0 || (m.uw(0xdff016) & 0x400) == 0;   // btst #6 sur l'octet haut = bit 14
            }
        }
        if (activate) {
            m.l(h0 + 0x1d6, 0);
            activateUpgrade();
        }
        return 0;
    }


    /**
     * {@code h0_1d9e(N1)} : pause : interruptions et trois voies coupées, sprites effacés, « PAUSE » posé
     * au blitter dans le panneau, puis attente du tir (manette 2) ou de la touche P.
     */
    void pause() {
        m.custom(0x9a, 0x4000);
        m.custom(0x96, 7);
        m.w(h0 + 0x198, 0);
        m.w(h0 + 0x1c6, 1);
        for (int i = 0; i < 0x5c; i++) m.l(h3 + 0x404 + 4 * i, 0);
        m.custom(0x96, 0x8400);
        m.custom(0x42, 0);
        m.custom(0x40, ((m.w(h0 + 0x1ae) & 0xf) << 12) | 0x9f0);
        m.customL(0x44, 0xffff0000);
        m.custom(0x64, 0);
        m.custom(0x66, 6);
        m.customL(0x50, h2 + 0x579e);
        m.customL(0x54, h3 + 0x436);
        m.custom(0x58, 0x214);
        m.custom(0x96, 0x400);
        m.b(h0 + 0x188, 0);
        if (!framesRun) throw new Untranslated("pause hors moteur");
        while ((m.cia(0xbfe001) & 0x80) != 0 && m.u8(h0 + 0x188) != 0x19) frameWait.accept(1);
        m.w(h0 + 0x198, 1);
        m.w(h0 + 0x1c6, 0);
        m.custom(0x9a, 0xc000);
        interruptsOn.run();
    }

    /** {@code h0_810} : début de chaque tour de la boucle principale (avant l'attente de la VBL). */
    public void mainPreamble() {
        m.custom(0x9a, 0xc000);
        m.b(h0 + 0x188, 0);
        m.w(h0 + 0x198, 1);
        m.w(h0 + 0x1a0, 0);
    }

    // ------------------------------------------------------------------ destruction du vaisseau

    /**
     * {@code h0_1322} (boucle principale) : vaisseau détruit ({@code h0_668}) : au premier tour,
     * explosion et trois éclats ; ensuite le vaisseau tombe (accélération) en laissant une traînée,
     * puis se brise en trois morceaux ({@code h0_150e}).
     */
    void death() {
        if (m.w(h0 + 0x668) == 0 || m.w(h0 + 0x66c) != 0) return;
        m.w(h0 + 0x1aa, 0);
        m.w(h0 + 0x17c6, m.w(h0 + 0x17c6) + 1);
        if (m.w(h0 + 0x17c6) == 1) { deathStart(); return; }
        m.w(h0 + 0x13da, ~m.w(h0 + 0x13da));
        if (m.w(h0 + 0x13da) != 0) m.w(h0 + 0x17ae, m.w(h0 + 0x17ae) + 1);
        m.w(h0 + 0x17b2, m.w(h0 + 0x17b2) - 1);
        if (m.w(h0 + 0x17b2) < 0) {
            m.w(h0 + 0x17b0, m.w(h0 + 0x17b0) + 1);
            m.w(h0 + 0x17b2, 6);
        }
        m.w(h0 + 0x606, m.w(h0 + 0x606) + m.w(h0 + 0x17ae));
        m.w(h0 + SHIP_SPRITE, m.w(h0 + SHIP_SPRITE) + m.w(h0 + 0x17b0));
        if ((short) (m.w(h0 + 0x606) - 0x100) < 0 && m.w(h0 + 0x668) != 2) {
            m.w(h0 + 0x17cc, m.w(h0 + 0x600));
            m.w(h0 + 0x17ce, m.w(h0 + 0x606));
            for (int a = h0 + 0x17e8, i = 0; i < 7; i++, a -= 4) m.l(a, m.l(a - 4));
            return;
        }
        m.w(h0 + 0x668, 0);                                               // h0_13dc : le vaisseau se brise
        m.w(h0 + 0x66c, 1);
        m.w(h0 + 0x4cbc, 1);
        short x = m.w(h0 + 0x600), y = m.w(h0 + 0x604);
        int o = m.l(h0 + 0x17bc);
        if (o != 0) {
            m.l(o, h0 + 0x150e);
            m.w(o + 0x12, -6); m.w(o + 0x14, 3);
            m.w(o + 0x1a, x - 4); m.w(o + 0x1c, y - 8);
            picture(o, 0x16854);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x17c4, m.w(h0 + 0x17c4) + 1);
        }
        o = m.l(h0 + 0x17b8);
        if (o != 0) {
            m.l(o, h0 + 0x150e);
            m.w(o + 0x1a, m.w(h0 + 0x600) + 8); m.w(o + 0x1c, m.w(h0 + 0x604) - 0x10);
            m.w(o + 0x12, 0); m.w(o + 0x14, -6);
            picture(o, 0x1692c);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x17c4, m.w(h0 + 0x17c4) + 1);
        }
        o = m.l(h0 + 0x17c0);
        if (o != 0) {
            m.l(o, h0 + 0x150e);
            sound(0x14, 0);
            m.w(o + 0x1a, m.w(h0 + 0x600) + 0x14); m.w(o + 0x1c, m.w(h0 + 0x604) - 8);
            m.w(o + 0x12, 6); m.w(o + 0x14, 3);
            picture(o, 0x168c8);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x17c4, m.w(h0 + 0x17c4) + 1);
        }
    }

    /** {@code h0_15e0} : début de l'explosion : bruits, panneau effacé, traînée, trois éclats ({@code h0_6eec}). */
    private void deathStart() {
        sound(0x13, 0);
        sound(0x13, 1);
        int a0 = m.l(h0 + 0x690);
        for (int i = 0; i < 0x114; i++) m.b(a0 + i, 0);
        for (int i = 0; i < 0x114; i++) m.b(h3 + 0x564b2 + i, 0);
        m.w(h0 + 0x17c4, 0);
        m.w(h0 + 0x17ae, -8);
        m.w(h0 + 0x17b0, 0);
        m.w(h0 + 0x17b2, 0);
        m.w(h0 + 0x618, 0);
        m.w(h0 + 0x61c, 0);
        m.l(h0 + 0x17b8, 0); m.l(h0 + 0x17bc, 0); m.l(h0 + 0x17c0, 0);
        m.l(h0 + 0x17b4, h0 + 0x180c);
        short x = m.w(h0 + 0x600), y = m.w(h0 + 0x606);
        for (int i = 0; i < 8; i++) { m.w(h0 + 0x17cc + 4 * i, x); m.w(h0 + 0x17ce + 4 * i, y); }
        m.custom(0x9a, 0x4000);
        m.w(h0 + 0x668, 0);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) + 3);
        if ((short) (m.w(h0 + MAX_OBJECTS) - 0x10) >= 0) m.w(h0 + MAX_OBJECTS, 0x10);
        pieces:
        while (true) {
            m.l(h0 + 0x17b8, 0); m.l(h0 + 0x17bc, 0); m.l(h0 + 0x17c0, 0);
            m.l(h0 + 0x17c8, h0 + 0x17cc);
            for (int slot : new int[]{0x17b8, 0x17bc, 0x17c0}) {
                int obj = create(m.w(h0 + 0x600), m.w(h0 + 0x604), h0 + 0x6eec, 0);
                if (obj < 0) {                                          // h0_1768 : pas de place
                    makeRoom();
                    continue pieces;
                }
                m.l(h0 + slot, obj);
            }
            break;
        }
        m.w(h0 + 0x668, 1);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) - 3);
        m.custom(0x9a, 0xc000);
    }

    /** {@code h0_1768} : place pour les éclats : les trois derniers objets (en partant de la fin des emplacements) sont retirés, limite remise à 16. */
    private void makeRoom() {
        int n = 3;
        for (int a2 = h0 + SLOTS + 0x40; a2 != h0 + SLOTS; ) {
            a2 -= 4;
            int obj = m.l(a2);
            if (obj == 0) continue;
            remove(obj);
            if (--n == 0) break;
        }
        m.w(h0 + MAX_OBJECTS, 0x10);
    }

    /** {@code h0_1818} : éclat de la traînée : image suivante, position suivante de la traînée. */
    void trailInit(int obj) {
        int a2 = m.l(h0 + 0x17b4);
        m.l(m.l(obj + 0x1e) + 0x2a, m.l(a2));
        m.l(h0 + 0x17b4, a2 + 4);
        m.w(obj + 0x46, 0x10);
        m.l(obj + 0x3e, m.l(h0 + 0x17c8));
        m.l(h0 + 0x17c8, m.l(h0 + 0x17c8) + 8);
    }

    /** {@code h0_1848} : éclat de la traînée : suit une position passée du vaisseau ; bruits au hasard. */
    void trail(int obj) {
        m.l(obj + 0x1a, m.l(m.l(obj + 0x3e) + 4));
        show(obj);
        m.l(h0 + 0x13d6, m.l(h0 + 0x13d6) - 1);
        if (m.l(h0 + 0x13d6) >= 0) return;
        m.l(h0 + 0x13d6, (short) random(0x10));
        int n = (short) (random(2) + 0x12);
        m.w(h0 + 0x18a2, ~m.w(h0 + 0x18a2));
        sound(n, m.w(h0 + 0x18a2) != 0 ? 1 : 0);
    }

    /** {@code h0_150e} : morceau du vaisseau ; quand le dernier disparaît : vie suivante ou fin de partie. */
    void shipPiece(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) {
            m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
            m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
            show(obj);
            return;
        }
        remove(obj);
        m.w(h0 + 0x17c4, m.w(h0 + 0x17c4) - 1);
        if (m.w(h0 + 0x17c4) != 0) return;
        lifeLost();
    }

    /** {@code h0_170e8} : attend la VBL suivante ({@code h0_1a4}). */
    void waitVbl() {
        if (!framesRun) throw new Untranslated("attente de la VBL hors moteur");
        while (m.w(h0 + 0x1a4) == 0) frameWait.accept(1);
        m.w(h0 + 0x1a4, 0);
    }

    /**
     * {@code h0_c348} : vie suivante (armes réduites, la boucle principale se termine et le niveau
     * reprend au dernier point de passage), ou GAME OVER : sprite « GAME OVER », attente de 250
     * trames ou du tir.
     */
    void lifeLost() {
        if (m.w(h0 + 0x678) != 0) {
            respawnWeapons();
            m.w(h0 + 0x678, m.w(h0 + 0x678) - 1);
            m.w(h0 + 0x1ac, 1);
            clearPanel();
            return;
        }
        if (m.l(h0 + 0x1e4) == 0) {
            m.w(h0 + 0x198, 0);
            waitVbl();
            m.w(h0 + 0xee60, -1);
            m.w(h0 + 0x1a8, 0);
            int a0 = h2 + 0x27cae;
            for (int c : new int[]{0x276c2, 0x27896, 0x27bd2}) {
                m.w(h2 + c + 2, m.w(a0));
                m.w(h2 + c + 6, m.w(a0 + 2));
            }
            int sprite = h0 + 0xfe4e;
            m.l(sprite + 0x2a, h0 + (m.w(h0 + 0x674) == 1 ? 0x15200 : 0x1520c));
            for (int i = 0; i < 2; i++) {
                m.w(sprite, scrollX() + 0x60);
                m.w(sprite + 2, (short) divu(m.l(h0 + 0x1c0), 0x2e) + 0x80);
                drawObjects();
            }
            for (int d1 = 0xfa; d1 != 0; d1--) {
                waitVbl();
                if (((m.cia(0xbfe001) >>> (m.l(h0 + 0x60c) & 7)) & 1) == 0) break;
            }
        }
        m.w(h0 + 0x198, 1);
        m.w(h0 + 0x1ac, 1);
        clearPanel();
        m.w(h0 + 0x678, -1);
    }

    /** {@code h0_de0} : panneau d'arme effacé ({@code h3_404}, $19e octets). */
    void clearPanel() {
        for (int i = 0; i < 0x19e; i++) m.b(h3 + 0x404 + i, 0);
    }

    /** {@code h0_c47c} : vie suivante : SPEED et armes reviennent un ou deux crans en arrière selon le vaisseau. */
    void respawnWeapons() {
        int p = h0 + PLAYER;
        m.w(p + 0x38, 1);
        m.w(p + 0x20, 2);
        int craft = m.l(p + 0x84);
        if (craft == 0) m.w(p + 0x40, 1);
        else if (craft == 1) { m.w(p + 0x38, m.w(p + 0x38) + 1); m.w(p + 0x20, m.w(p + 0x20) + 1); }
        else { m.w(p + 0x38, m.w(p + 0x38) + 2); m.w(p + 0x20, m.w(p + 0x20) + 2); }
        m.w(p + 0x24, 1);
        m.w(p + 0x38, m.w(p + 0x20));
        m.w(p + 0x30, 0);
        int d0 = entryD0, d1 = entryD1;                                   // restes de registres
        if (craft == 0) { d0 = 2; d1 = 1; }
        if (craft == 1) { d0 = 2; d1 = 1; }
        if (craft == 2) { d0 = 3; d1 = 1; }
        lowerTo(d0, 0x63c);
        lowerTo(0, 0x640);
        lowerTo(1, 0x648);
        lowerTo(1, 0x644);
        lowerTo(2, 0x64c);
        lowerTo(1, 0x650);
        lowerTo(1, 0x652);
        short w = m.w(p + 0x5c);
        if (w == 1) return;
        if (w == 4 && m.w(p + 0x52) == 0) m.w(p + 0x5c, 3);
        if (m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 0) m.w(p + 0x5c, 2);
        if (m.w(p + 0x5c) == 2 && m.w(p + 0x4c) == 0) m.w(p + 0x5c, 1);
    }

    /** {@code h0_c5c6} : un cran de moins, sans descendre sous {@code min}. */
    private void lowerTo(int min, int field) {
        m.w(h0 + field, m.w(h0 + field) - 1);
        if ((short) ((short) min - m.w(h0 + field)) < 0) return;
        m.w(h0 + field, min);
    }

    /** d0 à l'entrée de la routine système en cours (reste de registres, voir {@link #entryD1}) */
    public int entryD0;

    // ------------------------------------------------------------------ reprise du niveau


    /**
     * {@code h0_5c} : fin de la boucle principale : joueur sauvegardé ; s'il reste des vies, le niveau
     * reprend ({@code h0_b00} puis {@code h0_1e}) ; sinon (fin de partie, niveau fini) le 68000
     * continue à l'adresse renvoyée.
     */
    public int afterMainLoop() {
        savePlayer();
        if (m.w(h0 + 0x278) < 0 && m.w(h0 + 0x478) < 0) return 0x6a;   // h0_a2a : plus personne
        levelReset();
        m.w(h0 + 0x198, 0);
        int d1 = 0;
        // h0_1e
        choosePlayer();
        if (m.w(h0 + 0x680) != 0) return 0x70;                            // h0_ad2 : niveau fini
        gradientInit();
        d1 = levelRestart();
        m.w(h0 + 0x1ca, 0);
        shotSettings(h0 + PLAYER, d1);
        getReady();
        weaponColours(h0 + PLAYER);
        return RESTART;
    }

    /** {@code h0_eb9a} : panneau d'arme et structure du joueur sauvegardés. */
    void savePlayer() {
        int a1 = m.l(h0 + 0x690);
        for (int i = 0; i < 0x114; i++) m.b(a1 + i, m.u8(h3 + 0x564b2 + i));
        int dst = h0 + (m.w(h0 + PLAYER + 0x74) == 2 ? 0x400 : 0x200);
        copyLongs(h0 + PLAYER, dst, 0x80);
    }

    private void copyLongs(int src, int dst, int n) {
        for (int i = 0; i < n * 4; i += 4) m.l(dst + i, m.l(src + i));
    }

    /** {@code h0_ebda} : joueur suivant (deux joueurs : alternance, en sautant celui qui n'a plus de vies). */
    void choosePlayer() {
        m.w(h0 + 0x1f4, ~m.w(h0 + 0x1f4));
        int a0, a1;
        if (m.w(h0 + 0x1f4) != 0) { a0 = h0 + 0x200; a1 = h0 + 0x400; } else { a0 = h0 + 0x400; a1 = h0 + 0x200; }
        if ((m.w(a0 + 0x80) != 0 || m.w(a0 + 0x78) < 0) && m.w(a1 + 0x78) >= 0) a0 = a1;
        copyLongs(a0, h0 + PLAYER, 0x80);
    }

    /** {@code h0_b00} : jeu arrêté, musique coupée, objets effacés, fondu au noir. */
    void levelReset() {
        m.w(h0 + 0x1aa, 0);
        m.w(h0 + 0x1a8, 0);
        m.w(h0 + 0x198, 0);
        musicStop();
        clearObjectsDisplay();
        m.w(h0 + 0x1c4, -1);
        m.w(h0 + 0xe3c, -1);
        copperCopy();
        m.l(h2 + 0x27aee, -2);
        waitVbl();
        m.w(h0 + FADE_RATE, 1);
        fadeOutSetup(h2 + 0x276aa, 0x20);
        waitFade();
        m.customL(0x80, h2 + 0x27c7a);
        m.l(h0 + 0x178, h2 + 0x27c7a);
    }

    /** {@code h0_20de} : musique arrêtée (vecteur audio rendu, volumes à zéro). */
    void musicStop() {
        if (m.w(h0 + 0x192) == 0 || m.w(h0 + 0xf0) != 2) return;
        m.w(h0 + 0x192, 0);
        m.l(0x70, m.l(h0 + 0x24ca));
        m.custom(0x9a, 0x780);
        for (int r : new int[]{0xa8, 0xb8, 0xc8, 0xd8}) m.custom(r, 0);
        m.custom(0x96, 0xf);
    }

    /** {@code h0_2106} : musique (re)lancée. */
    void musicStart() {
        if (m.w(h0 + 0x192) != 0 || m.w(h0 + 0xf0) != 2) return;
        m.custom(0x9a, 0x4000);                                           // h0_2130
        for (int i = 0; i < 0x81 * 4; i += 4) m.l(h3 + i, 0);
        m.custom(0x9a, 0x780);
        int d0 = m.l(0x70);
        if (d0 != h0 + 0x2170) {
            m.l(0x70, h0 + 0x2170);
            m.l(h0 + 0x24ca, d0);
        }
        m.custom(0x9a, 0xc000);
        musicInit();
        m.w(h0 + 0x192, 1);
    }

    /** {@code h0_2b68} : pointeurs des 7 instruments du morceau ({@code h2_1fa0c}). */
    void musicInit() {
        m.w(h0 + 0x3808, 0);
        m.w(h0 + 0x24d6, 0);
        int a0 = h2 + 0x1fa0c, a1 = h2 + SONG;
        m.b(h0 + 0x313d, 0);
        m.b(h0 + 0x313d, m.u8(a1 + 0x1d));
        int d0 = 0x200, d2 = 1;
        int n = (m.uw(a1 + 0x1e) * 4) & 0xffff;
        for (int i = (n - 1) & 0xffff; ; i--) {
            if ((short) ((short) d2 - m.w(a1 + (short) d0)) < 0) d2 = m.w(a1 + (short) d0);
            d0 += 4;
            if (i == 0) break;
        }
        int d1 = m.uw(a1 + 0x1e) * 0x10;
        d0 = 0x200 + (d2 & 0xffff) * 0x30 + d1 + (h2 + SONG);
        m.l(h0 + 0x3142, d0);
        d0 += m.u8(h0 + 0x313d) << 6;
        a1 += 0x20;
        for (int i = 0; i < 7; i++, a0 += 4, a1 += 0x20) {
            m.l(a0, d0);
            d0 += (m.uw(a1 + 0x18) * 2);
        }
    }

    /** {@code h0_ee16} : entrées d'affichage rangées hors écran, dessinées dans les deux écrans. */
    void clearObjectsDisplay() {
        for (int pass = 0; pass < 2; pass++) {
            for (int a0 = h0 + 0xf77e; ; ) {                              // h0_edfc
                int a1 = m.l(a0);
                a0 += 4;
                m.w(a1, 0x7d00);
                m.w(a1 + 2, 0x17c);
                if (m.l(a0) == 0) break;
            }
            waitVbl();
            drawObjects();
        }
    }

    /** {@code h0_1710e} : attend la fin du fondu de couleurs. */
    void waitFade() {
        while (m.w(h0 + FADE_DONE) == 0) {
            if (!framesRun) throw new Untranslated("attente du fondu hors moteur");
            frameWait.accept(1);
        }
    }

    /** {@code h0_174ca} : fondu vers le noir (mode 3) des {@code n} couleurs de la liste Copper {@code a0}. */
    void fadeOutSetup(int a0, int n) {
        m.w(h0 + FADE_MODE, 3);
        for (int i = 0; i < 0x30 * 4; i += 4) m.l(h0 + 0x177fa + i, 0);
        int a2 = a0 + 2, a3 = h0 + 0x1773a;
        for (int i = 0; i < n; i++, a2 += 4) {
            int c = m.uw(a2);
            m.w(a3, (short) divu(c & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 4) & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 8) & 0xf00, 0xf)); a3 += 2;
        }
        a3 = h0 + 0x177fa;
        a2 = a0 + 2;
        for (int i = 0; i < n; i++, a2 += 4) {
            int c = m.uw(a2);
            m.w(a3, c & 0xf00); a3 += 2;
            m.w(a3, (c & 0xf0) << 4); a3 += 2;
            m.w(a3, (c & 0xf) << 8); a3 += 2;
        }
        m.w(h0 + FADE_COUNT, n);
        m.l(h0 + FADE_COPPER, a0 - 2);
        m.w(h0 + FADE_DONE, 0);
    }

    /** {@code h0_172fe} : fondu (mode 2) vers les couleurs {@code target} dans la liste Copper {@code a0}. */
    void fadeInSetup(int a0, int target, int n) {
        m.w(h0 + FADE_MODE, 2);
        for (int i = 0; i < 0x30 * 4; i += 4) m.l(h0 + 0x177fa + i, 0);
        int a2 = target, a3 = h0 + 0x1773a;
        for (int i = 0; i < n; i++, a2 += 2) {
            int c = m.uw(a2);
            m.w(a3, (short) divu(c & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 4) & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 8) & 0xf00, 0xf)); a3 += 2;
        }
        m.w(h0 + FADE_COUNT, n);
        m.l(h0 + FADE_COPPER, a0 - 2);
        m.l(h0 + FADE_TARGET, target - 2);
        m.w(h0 + FADE_DONE, 0);
    }

    /**
     * {@code h0_c788} : remise en état du niveau au dernier point de passage : compteurs, musique,
     * joueur, ennemis, nouvelles images, objets, panneau, défilement ({@code h0_63a4}), couleurs,
     * sprites, scores. Renvoie d1 (reste de registres que {@code h0_3e36} réutilise).
     */
    int levelRestart() {
        int p = h0 + PLAYER;
        shipAnimation(); shipAnimation(); shipAnimation();
        m.l(h0 + 0x1ce, 0); m.l(h0 + 0x1d2, 0); m.l(h0 + 0x1d6, 0);
        m.w(h0 + 0x6ea4, 0);
        m.l(h2 + 0x278a2, 0x960020);
        for (int a : new int[]{0x2024, 0x2038, 0x44d4, 0x3c08, 0x3808, 0x24d6}) m.w(h0 + a, 0);
        m.l(h0 + 0xf7e6, 0);
        m.w(h0 + 0x4e94, 0);
        m.w(h0 + 0x577e, -1);                                             // h0_6da4
        nextWave();
        m.w(h0 + 0x1fa, 1);
        m.w(h0 + 0x3134, 0);
        m.b(h0 + 0x3136, 0);
        musicStart();
        playerReset(p);
        if (m.l(h0 + 0x1e4) != 0) m.w(p + 0x78, 0);
        enemyReset();
        unpack(h0 + 0x20b76, h3 + 0x6c22);                                // h0_ccfa
        buildMask();
        frameWait.accept(UNPACK_FRAMES + unpackLate);
        unpackLate = 0;
        m.l(h0 + 0x1ec, -1);
        m.w(h0 + 0x1a8, 0); m.w(h0 + 0x17c6, 0); m.w(h0 + 0x4cbc, 0); m.w(h0 + 0x1ac, 0);
        for (int i = 0; i < 0x28; i++) m.b(h0 + 0x1917a + i, 0);
        m.w(h0 + 0x1ac, 0);
        objectsReset();
        panelGraphics();
        for (int i = 0; i < 0xc8; i++) lineWait.run();                   // h0_cca2 : $c8 trames
        int start = m.w(h0 + 0x67c);
        if (m.w(h0 + 0x1e8) != 0 || m.l(h0 + 0x1e4) != 0) start = 0;
        scrollInit(start);
        m.w(h0 + FADE_RATE, 1);
        fadeInSetup(h2 + 0x276aa, h2 + 0x27ca2, 0x20);
        shipSpriteReset();
        shotsReset();
        shotImages(p);
        m.w(h0 + 0xe3c, m.w(h0 + 0x1f0));
        m.w(h0 + 0x1c4, -1);
        panelColours();
        copperCopy();
        m.w(h0 + 0x1c4, m.w(h0 + 0x1f2));
        if (m.w(h0 + 0x1c4) == 0) {
            m.l(h2 + 0x27ae6, 0x980000); m.l(h2 + 0x27aea, 0x980000); m.l(h2 + 0x27aee, 0x980000);
        } else m.l(h2 + 0x27aee, -2);
        hiscorePanel();
        shipGraphics();
        m.customL(0x80, h2 + 0x275e6);
        m.l(h0 + 0x178, h2 + 0x275e6);
        weaponPanel();
        craftCaps();
        if (m.w(h0 + 0x644) != 0) m.w(h0 + 0x4778, 0x16);
        return scorePanels();
    }

    /** durées sur le 68000 des longues routines de la reprise (mesurées), rendues par le moteur */
    static final int UNPACK_FRAMES = 11, SCROLL_INIT_FRAMES = 1;
    /**
     * trame de plus pour le décompactage du premier démarrage : il commence alors au milieu d'une
     * trame (après {@code h0_ea60}), non au début, et finit donc une trame plus tard
     */
    private int unpackLate;

    /** {@code h0_ed38} : vaisseau au point de départ, compteurs remis à zéro. */
    void playerReset(int a0) {
        m.l(a0 + 0x8c, m.l(a0 + 0x88));
        m.w(a0 + 0x80, 0);
        m.w(a0, 0x3c);
        m.w(a0 + 6, 0xa0);
        m.l(a0 + 8, 0xdff00c);
        m.l(a0 + 0xc, 7);
        m.l(a0 + 0x10, 0);
        for (int o : new int[]{0x14, 0x18, 0x1c, 0x28, 0x2c}) m.w(a0 + o, 0);
        m.w(a0 + 0x30, 1);
        for (int o : new int[]{0x60, 0x68, 0x6c, 0x64, 0x56}) m.w(a0 + o, 0);
    }

    /** {@code h0_cd32} : variables des ennemis du niveau 2 remises à zéro, voie 0 muette, grue et boss oubliés. */
    void enemyReset() {
        m.w(h0 + 0xa90, 0);
        m.w(h0 + 0xa92, 0);
        m.l(h0 + 0x92ae, h0 + 0x92b2);
        m.w(h0 + 0xa72a, 0);
        m.w(h0 + 0x6bd6, 0);
        m.custom(0xa8, 0);
        for (int i = 0; i < 30; i += 4) {
            if (i + 4 <= 30) m.l(h0 + 0x86c0 + i, m.l(h0 + 0x8684 + i));
            else m.w(h0 + 0x86c0 + i, m.w(h0 + 0x8684 + i));
        }
        m.w(h0 + 0xcd88, 0);
    }

    /** {@code h0_4ed6} : tous les objets retirés, leurs structures effacées, affichage nettoyé. */
    void objectsReset() {
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0) remove(obj);
        }
        for (int i = 0; i < 0x580; i++) m.b(h0 + OBJECTS + i, 0);
        clearObjectsDisplay();
    }

    /** {@code h0_16cce} : panneau d'arme (images, pointeurs Copper, couleurs). */
    void panelGraphics() {
        for (int i = 0; i < 0x450; i += 4) m.l(h3 + 0x56176 + i, m.l(h0 + 0x4f4e2 + i));
        int a0 = m.l(h0 + 0x690);
        for (int i = 0; i < 0x114; i++) m.b(h3 + 0x564b2 + i, m.u8(a0 + i));
        int c = h2 + 0x27b02, d0 = h3 + 0x56174;
        for (int i = 0; i < 4; i++, c += 8, d0 += 0x114) {
            m.w(c + 6, d0);
            m.w(c + 2, d0 >>> 16);
        }
        copperColours(h2 + 0x27d62, h2 + 0x27b22, 16);
    }

    /** {@code h0_172ee} : couleurs recopiées dans une liste Copper (un mot sur deux), puis partout. */
    void copperColours(int src, int dst, int n) {
        dst += 2;
        for (int i = 0; i < (n & 0xff); i++, src += 2, dst += 4) m.w(dst, m.w(src));
        copperColours();
    }

    /** {@code h0_cd8a} : couleurs et plan du panneau d'état. */
    void panelColours() {
        copperColours(h2 + 0x27ce2, h2 + 0x273ba, 0x20);
        int a0 = h2 + 0x273ae, d0 = h3 + 0x404;
        m.w(a0 + 6, d0);
        m.w(a0 + 2, d0 >>> 16);
    }

    /** {@code h0_63a4} : défilement repris à la position {@code start} (800 pas d'avance, cases recopiées). */
    void scrollInit(int start) {
        m.l(h0 + 0x6426, 0); m.l(h0 + 0x642e, 0); m.l(h0 + 0x6432, 0); m.l(h0 + 0x643a, 0);
        m.w(h0 + 0x1b6, 0); m.w(h0 + 0x1b8, 0); m.w(h0 + 0x1ae, 0); m.w(h0 + 0x1ba, 0);
        m.w(h0 + 0x1b2, start);
        short saved = m.w(h0 + 0x1a8);
        m.w(h0 + 0x1a8, 1);
        m.l(h0 + 0x642a, h0 + 0x1917a + ((start >>> 4) << 1));
        m.l(h0 + 0x6436, 0x2c);
        for (int i = 0; i < 0x320; i++) {
            scroll();
            columnStep();
        }
        m.w(h0 + 0x1a8, saved);
        frameWait.accept(SCROLL_INIT_FRAMES);
        lineWait.run();
    }

    /** {@code h0_ed98} : sprites du vaisseau rangés à gauche, barre d'état. */
    void shipSpriteReset() {
        for (int s : new int[]{SHIP_SPRITE, SHIP_SPRITE2}) {
            m.w(h0 + s, 0xffc0);
            m.w(h0 + s + 2, 0x50);
            spriteInit(h0 + s);
        }
        m.l(h0 + SHIP_SPRITE2, m.l(h0 + SHIP_SPRITE));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        statusBlits();
        spriteControl(h0 + SHIP_SPRITE);
        spriteControl(h0 + SHIP_SPRITE2);
        statusSprites();
    }

    /** {@code h0_16980} : pointeurs d'images d'un sprite dans sa liste Copper. */
    void spriteInit(int a0) {
        if (m.l(a0 + 0x10) != 0) throw new Untranslated("h0_14c84 (sprite animé)");
        int d0 = m.l(a0 + 0xc), a1 = m.l(a0 + 8);
        m.w(a1 + 0xe, m.w(a1 + 0xe) | m.w(a0 + 6));
        m.w(a1 + 6, d0);
        m.w(a1 + 2, d0 >>> 16);
    }

    /** {@code h0_d4a2} : structure d'un tir : position (d1, d2), départ, sprite a1, d0, d7, décalage d6 (+$28). */
    private void shot(int a0, int a1, int d0, int d1, int d2, int d7, int d6) {
        m.w(a0, d1);
        m.w(a0 + 4, d2);
        m.w(a0 + 0x18, d1);
        m.w(a0 + 0x1a, d2);
        m.w(a0 + 4, 0x150);
        m.l(a0 + 8, a1);
        m.w(a0 + 0xc, 0);
        m.w(a0 + 0x10, d0);
        m.w(a0 + 0x28, d6);
        m.w(a0 + 0x14, d7);
    }

    /** {@code h0_d27a} : tous les tirs du joueur rangés, missiles et rayon remis à zéro, sprites d'option. */
    void shotsReset() {
        int[][] a = {{0xd4ce, 0xfe4e, -1, 0xbc}, {0xd50e, 0xfeb4, 0, 0xbc}, {0xd54e, 0xff1a, 1, 0xbc}, {0xd58e, 0xff80, 0, 0xbc},
                {0xd7ce, 0x100b2, -16, -0xb4}, {0xd80e, 0x10118, 0x10, 0x39c}};
        for (int[] s : a) shot(h0 + s[0], h0 + s[1], s[2], 0x3e80, 0x12c, 8, s[3]);
        for (int[] s : new int[][]{{0xd5ce, 0xffe6}, {0xd60e, 0x1004c}, {0xd64e, 0x1017e}, {0xd68e, 0x101e4}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 0x20, 0x172);
        shot(h0 + 0xd6ce, h0 + 0x16ade, 0, 0, -20, 8, -0x2de);
        shot(h0 + 0xd70e, h0 + 0x16afa, 0, 0, -20, 8, -0x2de);
        shot(h0 + 0xd74e, h0 + 0x16b16, 0, 0, 0x12c, 8, 0x50a);
        shot(h0 + 0xd78e, h0 + 0x16b32, 0, 0, 0x12c, 8, 0x50a);
        m.l(h0 + 0xd9ce, 0);
        m.w(h0 + 0xe74c, 1);
        m.w(h0 + 0xe768, 0x3e80);
        m.w(h0 + 0xe76a, 0xa0);
        m.l(h0 + 0xe774, 1);
        m.w(h0 + 0xe79c, 0);
        m.l(h0 + 0xe76c, h0 + 0xe7a6);
        for (int e : new int[]{0xffe6, 0x1004c, 0x1017e, 0x101e4}) m.w(h0 + e, 0x7d00);
        m.l(h0 + 0xe29a, h0 + 0x155e4);
        optionSprites();
        for (int[] s : new int[][]{{0xd84e, 0xfe4e}, {0xd88e, 0xfeb4}, {0xd8ce, 0xff1a}, {0xd90e, 0xff80},
                {0xd94e, 0x1017e}, {0xd98e, 0x101e4}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 8, 0xc0);
    }

    /** {@code h0_ce6a} : images des options (lasers latéraux) recopiées, sprites rangés. */
    void optionSprites() {
        int[][] c = {{0x4e7e, 4, 0x18f02}, {0x4e7e, 0x100, 0x18f82}, {0x5076, 4, 0x18f02}, {0x5076, 0x100, 0x18f82},
                {0x4e7e, 0xa0, 0x19002}, {0x4e7e, 0x19c, 0x19082}, {0x5076, 0xa0, 0x19002}, {0x5076, 0x19c, 0x19082},
                {0x526e, 4, 0x18f42}, {0x526e, 0x100, 0x18fc2}, {0x5466, 4, 0x18f42}, {0x5466, 0x100, 0x18fc2},
                {0x526e, 0xa0, 0x19042}, {0x526e, 0x19c, 0x190c2}, {0x5466, 0xa0, 0x19042}, {0x5466, 0x19c, 0x190c2}};
        for (int[] e : c) for (int i = 0; i < 0x40; i += 4) m.l(h2 + e[0] + e[1] + i, m.l(h0 + e[2] + i));
        m.l(h0 + 0xce66, h2 + 0x4e7e);
        int[][] s = {{0x16ade, 6}, {0x16afa, 6}, {0x16b16, 0x104}, {0x16b32, 0x104}};
        for (int[] e : s) {
            m.w(h0 + e[0], 0x190);
            m.w(h0 + e[0] + 2, e[1]);
            spriteInit(h0 + e[0]);
        }
    }

    /** {@code h0_e4a} : meilleur score affiché dans le panneau (7 chiffres). */
    void hiscorePanel() {
        m.l(h0 + 0xf6a, m.l(m.l(h0 + 0x17c) + 0x20));
        m.w(h0 + 0xf58, 0);
        for (int i = 0; i < 7; i++) {
            m.w(h0 + 0xf58, m.w(h0 + 0xf58) + 1);
            int step = m.w(h0 + 0xf58);
            if (step == 1) {
                m.w(h0 + 0x112a, 0);
                m.l(h0 + 0x2a0, 0);
                m.l(h0 + 0x2a4, 0);
                toDecimal(m.l(h0 + 0xf6a));
                m.l(h0 + 0x112c, 0x30303030);
                m.w(h0 + 0x1130, 0x3030);
                int src = h0 + 0x2a6, dst = h0 + 0xf60;
                for (int k = 0; k < 6; k++) {
                    int ch = m.u8(--src);
                    if (ch != 0) m.b(--dst, ch);
                }
                continue;
            }
            int digit = (short) (m.u8(h0 + 0xf5a + (short) (step - 2)) - 0x30);
            int a0 = h0 + 0x31492 + digit, a1 = h2 + 0x566f + (short) (step - 1);
            for (int k = 0; k < 8; k++) m.b(a1 + k * 0x28, m.u8(a0 + k * 0xa));
        }
    }

    /** {@code h0_48ea} : images du vaisseau du joueur (selon le vaisseau). */
    void shipGraphics() {
        int craft = m.l(h0 + PLAYER + 0x84);
        int a0 = h0 + 0x17a1c + (short) craft * 0x6e0;
        for (int i = 0; i < 0x1b8 * 4; i += 4) m.l(h2 + 0x479e + i, m.l(a0 + i));
    }

    /** {@code h0_ccbc} : plafonds des améliorations du vaisseau (table du chargeur) → {@code h0_800}. */
    void craftCaps() {
        if (m.l(h0 + 0x1e4) != 0) return;
        int a1 = m.l(m.l(h0 + 0x17c) + 0x1c);
        a1 += (short) ((m.uw(h0 + PLAYER + 0x86) * 0xa) & 0xffff);
        for (int k = 0; k < 8; k++) m.b(h0 + 0x800 + 1 + 2 * k, m.u8(a1 + k));
    }

    /**
     * {@code h0_c976} : scores des deux joueurs redessinés dans le panneau (18 pas chacun), le joueur
     * courant restauré. Renvoie d1 (vies du joueur 1 avant correction, reste de registres).
     */
    private int scorePanels() {
        int p = h0 + PLAYER;
        copyLongs(p, h0 + 0xcaa2, 0x80);
        short d3 = m.w(h0 + 0x1f4);
        m.w(h0 + 0x1f4, -1);
        short d1 = m.w(h0 + 0x478), d2 = m.w(h0 + 0x480);
        m.w(h0 + 0x480, 0);
        if (m.w(h0 + 0x478) < 0) m.w(h0 + 0x478, 0);
        copyLongs(h0 + 0x400, p, 0x80);
        for (int i = 0; i < 0x12; i++) scoreDisplay();
        m.w(h0 + 0x478, d1);
        m.w(h0 + 0x480, d2);
        d1 = m.w(h0 + 0x278);
        d2 = m.w(h0 + 0x280);
        m.w(h0 + 0x280, 0);
        if (m.w(h0 + 0x278) < 0) m.w(h0 + 0x278, 0);
        copyLongs(h0 + 0x200, p, 0x80);
        for (int i = 0; i < 0x12; i++) scoreDisplayP1();
        m.w(h0 + 0x278, d1);
        m.w(h0 + 0x280, d2);
        m.w(h0 + 0x1f4, d3);
        m.w(h0 + 0x112a, 7);
        copyLongs(h0 + 0xcaa2, p, 0x80);
        m.l(h0 + 0xce66, h2 + 0x4e7e);
        if (m.w(h0 + 0x644) == 2) m.l(h0 + 0xce66, h2 + 0x526e);
        return d1;
    }

    /** {@code h0_f6e} : comme {@link #scoreDisplay}, chiffres toujours dans le panneau du joueur 1. */
    void scoreDisplayP1() {
        scoreDisplay(false);
    }

    /**
     * {@code h0_c12c} : « GET READY » : le vaisseau entre par la gauche (48 trames), message affiché
     * après le fondu, départ au tir ; protection de départ ($96 pas, {@code h0_658} et {@code h0_1c8}).
     */
    void getReady() {
        statusBlits();
        m.w(h0 + 0x198, 1);
        m.l(h0 + 0x1c0, 0x33c);
        int s = h0 + SHIP_SPRITE;
        m.w(s, -0x20);
        m.w(s + 2, 0x70);
        m.l(h0 + SHIP_SPRITE2, m.l(s));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        m.l(h2 + 0x278a2, 0x960020);
        getReadyMessage();
        for (int i = 0; i < 0x30; i++) {
            waitVbl();
            m.w(s, m.w(s) + 3);
            m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 3);
            statusBlits();
            spriteControl(s);
            spriteControl(h0 + SHIP_SPRITE2);
            statusSprites();
            m.l(h2 + 0x278a2, 0x968020);
            m.w(h0 + 0xfe4e, scrollX() + 0x60);
            m.w(h0 + 0xfe4e + 2, 0x140);
            drawObjects();
        }
        m.w(h0 + 0x1aa, 1);
        m.w(h0 + PLAYER, scrollX() + m.w(s));
        m.w(h0 + 0x606, m.w(s + 2));
        m.w(h0 + 0x658, 0x96);
        m.w(h0 + 0x1c8, 0x96);
        m.w(h0 + 0x656, 1);
    }

    /**
     * {@code h0_c228} : pendant le fondu, la liste Copper du haut est recopiée ($120 octets) et le
     * dégradé recalé ; puis couleurs du panneau, « GET READY » et attente du tir.
     */
    private void getReadyMessage() {
        while (true) {
            m.w(h2 + 0x27714, m.w(h2 + 0x27cd6));
            gradientWaits();
            for (int i = 0; i < 0x120; i += 4) m.l(h2 + 0x27776 + i, m.l(h2 + 0x274c6 + i));
            if (m.w(h0 + FADE_DONE) != 0) break;
            if (!framesRun) throw new Untranslated("attente du fondu hors moteur");
            frameWait.accept(1);
        }
        gradientWaits();
        panelColours();
        copperCopy();
        int a0 = h2 + 0x27cae;
        for (int c : new int[]{0x276c2, 0x27896, 0x27bd2}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
        int sprite = h0 + 0xfe4e;
        int anim = h0 + (m.w(h0 + 0x674) == 1 ? 0x151e8 : 0x151f4);
        if (m.l(h0 + 0x1e4) != 0) anim = h0 + 0x15218;
        m.l(sprite + 0x2a, anim);
        for (int i = 0; i < 2; i++) {
            m.w(sprite, scrollX() + 0x60);
            m.w(sprite + 2, 0x80);
            drawObjects();
        }
        m.w(h0 + 0xc346, 0x80);
        int d1 = m.l(h0 + 0x1e4) != 0 ? 0x64 : 0x1b7740;
        while (true) {
            waitVbl();
            if (--d1 == 0) break;
            if (((m.cia(0xbfe001) >>> (m.l(h0 + 0x60c) & 7)) & 1) == 0) break;
        }
        m.w(h0 + 0x1a8, 1);
    }

    // ------------------------------------------------------------------ démarrage et sortie du niveau


    /**
     * {@code h0_0}-{@code h0_1e} : démarrage du niveau : paramètres du chargeur ({@code a0} = bloc),
     * carte, interruptions, attentes, tables d'affichage, étoiles, graine du hasard, puis la reprise
     * commune ({@code h0_1e}). Renvoie comme {@link #afterMainLoop} : {@link #RESTART} pour entrer
     * dans la boucle principale, sinon l'adresse h0 de sortie.
     */
    public int levelEntry(int block) {
        loaderParams(block);
        m.customL(0x100, 0x200);                                          // h0_179bc
        m.customL(0x180, 0);
        m.customL(0x184, 0);
        if (m.w(h0 + 0xee) == 0) throw new Untranslated("h0_15c56 (lancé hors chargeur)");
        mapBody(h0 + 0x191a2);
        m.custom(0x9a, 0x4000);                                           // h2_80 : VBL du niveau
        m.custom(0x9c, 0x7fff);
        m.l(h2 + 0xb6, m.l(0x6c));
        m.l(0x6c, h2 + 0x162);
        m.custom(0x9a, 0x8030);
        m.custom(0x9a, 0xc000);
        m.custom(0x34, 0xff01);                                           // h0_203a : POTGO
        m.custom(0x34, 0xff01);
        bobTables();                                                      // h0_ebda
        frameWait.accept(3);                                              // démarrage : 2,8 trames sur le 68000
        m.l(h0 + 0x462a, 0x10);                                           // h0_460a
        if (m.w(h0 + 0x1fc) != 0) m.l(h0 + 0x462a, 0x4c4b400);
        if (seedOverride != null) seedOverride.run();
        else {
            int v1 = m.uw(0xdff006) >>> 8, v2 = m.uw(0xdff006) >>> 8;
            int d0 = ((v1 << 2) & ~0xff) | v2;
            m.l(h0 + 0x3742, d0);
            m.l(h0 + 0x3746, d0);
        }
        tilePointers();
        m.w(h0 + 0x1f0, 0);
        m.w(h0 + 0x1f2, 0);
        m.w(h0 + 0x1f4, 0);
        // h0_1e
        unpackLate = 1;
        choosePlayer();
        if (m.w(h0 + 0x680) != 0) return 0x70;
        gradientInit();
        int d1 = levelRestart();
        m.w(h0 + 0x1ca, 0);
        shotSettings(h0 + PLAYER, d1);
        getReady();
        weaponColours(h0 + PLAYER);
        return RESTART;
    }

    /** {@code h0_b6} : couleur 0 noire, 50 attentes du faisceau, interruptions ouvertes. */
    private void waitFrames50() {
        m.custom(0x180, 0);
        for (int i = 0; i < 0x32; i++) lineWait.run();
        m.custom(0x9a, 0x8030);
        m.custom(0x9a, 0xc000);
    }

    /** {@code h0_c68a} : paramètres du bloc du chargeur, structures des deux joueurs. */
    private void loaderParams(int a0) {
        if (m.l(a0 + 0xc) != 0 || m.w(h0 + 0xee) == 0) throw new Untranslated("h0_ad24 (démo)");
        m.l(h0 + 0x17c, a0);
        m.w(h0 + 0xf0, m.l(a0 + 8));
        m.w(h0 + 0x1fc, m.l(a0 + 0x10));
        m.l(h0 + 0x1dc, m.l(a0 + 0x14));
        m.l(h0 + 0x1e4, m.l(a0 + 0xc));
        m.l(h0 + 0x1e0, m.l(a0 + 0x18));
        copyLongs(m.l(a0), h0 + 0x200, 0x80);
        copyLongs(m.l(a0 + 4), h0 + 0x400, 0x80);
        m.w(h0 + 0x27c, 0);
        m.w(h0 + 0x47c, 0);
        m.l(h0 + 0x280, 0);
        m.l(h0 + 0x480, 0);
    }

    /** {@code h0_17912} : le corps de la carte (« BODY ») ramené au début du fichier de carte. */
    private void mapBody(int a0) {
        int a1 = a0;
        for (int n = 0x800; n > 0; n--) {
            int v = m.l(a0);
            a0 += 4;
            if (v == 0x424f4459) {
                int longs = m.l(a0) >>> 2;
                a0 += 4;
                for (int i = 0; i < longs; i++, a0 += 4, a1 += 4) m.l(a1, m.l(a0));
                return;
            }
        }
        throw new Untranslated("h0_15bd0 (carte sans BODY)");
    }

    /** {@code h0_ea60} : tables des bobs (images, masques au blitter), décor, liste d'affichage. */
    private void bobTables() {
        bobDescriptors(h0 + 0x165f0, h0 + 0x16674, h2 + 0x9c5e, h2 + 0xce5e, 0x28, 0xa00);
        int list = h0 + 0x165f0;                                          // h0_f19e
        do { bobFrame(m.l(list), 0x2e); list += 8; } while (m.l(list) >= 0);
        mask(h2 + 0x9c5e, h2 + 0xce5e, 5, 0x140, 0x40);
        bobDescriptors(h0 + 0x132cc, h0 + 0x102b0, h3 + 0x6c22, h3 + 0x5a2, 0x28, 0x5000);
        bobDescriptors(h0 + 0x14ee4, h0 + 0x137f8, h2 + 0x58de, h3 + 0x55a2, 0x28, 0x1680);
        for (int i = 0; i < 0x1680; i += 4) m.l(h3 + 0x55a2 + i, 0);
        buildMask();
        mask(h2 + 0x58de, h3 + 0x55a2, 3, 0x140, 0x90);
        displayList(h0 + 0xf77a, 0x2e);
    }

    /** {@code h0_f114} : descripteurs d'images (position, taille, plans, masque) depuis une table de mots. */
    private void bobDescriptors(int a0, int a1, int a2, int a3, int d0, int d1) {
        do {
            int a5 = m.l(a0);
            m.w(a5, m.w(a1));
            m.w(a5 + 2, m.w(a1 + 2));
            m.w(a5 + 4, m.w(a1 + 4) + 0x10);
            m.w(a5 + 6, m.w(a1 + 6));
            m.w(a5 + 8, m.w(a1 + 8));
            m.w(a5 + 0xa, m.w(a1 + 0xa));
            a1 += 12;
            m.l(a5 + 0x10, a2);
            m.l(a5 + 0xc, a3);
            m.w(a5 + 0x14, d0);
            m.l(a5 + 0x16, d1);
            a0 += 8;
        } while (m.l(a0) >= 0);
    }

    /** {@code h0_f1aa} : paramètres de blit d'une image (modulos, taille, adresses image et masque). */
    private void bobFrame(int a3, int d0) {
        int d7 = m.uw(a3 + 4) >>> 3;
        int d6 = d7;
        m.w(a3 + 0x22, (short) d0 - (short) d7);
        m.w(a3 + 0x20, m.w(a3 + 0x14) - (short) d6);
        d6 = (d6 & 0xffff) >>> 1;
        m.w(a3 + 0x1a, ((m.uw(a3 + 6) << 6) + d6) & 0xffff);
        int prod = m.uw(a3 + 2) * m.uw(a3 + 0x14);
        int off = (short) (m.uw(a3) >>> 3);
        prod += off;
        m.l(a3 + 0x24, prod + m.l(a3 + 0xc));
        m.l(a3 + 0x1c, prod + m.l(a3 + 0x10));
    }

    /** {@code h0_f208} : masque : OU des {@code planes} plans au blitter. */
    private void mask(int a0, int a1, int planes, int width, int height) {
        m.custom(0x96, 0x8400);
        m.customL(0x44, -1);
        m.customL(0x40, 0xdfc0000);
        int d3 = ((width & 0xffff) >>> 3) * (height & 0xffff);
        int size = ((height << 6) + (width >>> 4)) & 0xffff;
        m.customL(0x62, 0);
        m.custom(0x66, 0);
        for (int p = 0; p < (planes & 0xff); p++, a0 += d3) {
            m.customL(0x50, a0);
            m.customL(0x4c, a1);
            m.customL(0x54, a1);
            m.custom(0x58, size);
        }
        m.custom(0x96, 0x400);
    }

    /** {@code h0_f14c} : table des lignes ($2e octets) et entrées d'affichage prêtes (doubles). */
    private void displayList(int a0, int d0) {
        int d3 = 0;
        for (int i = 0; i < 0x140; i++) {
            m.w(h0 + 0xee64 + 2 * i, d3);
            d3 = (d3 + d0) & 0xffff;
        }
        a0 += 4;
        do {
            int a1 = m.l(a0);
            m.w(a1 + 0x16, 0);
            int anim = m.l(a1 + 0xa);
            m.l(a1 + 0x18, anim);
            m.w(a1 + 0x1c, m.w(anim + 6));
            for (int i = 0; i < 0x32; i += 2) m.w(a1 + 0x32 + i, m.w(a1 + i));
            m.w(a1 + 0x1c, m.w(m.l(a1 + 0xa) + 6));
            int a2 = m.l(a1 + 0xa);
            do { bobFrame(m.l(a2), d0); a2 += 8; } while (m.l(a2) >= 0);
            a0 += 4;
        } while (m.l(a0) != 0);
    }

    /** {@code h0_14f16(N1)} : pointeurs des sprites d'étoiles dans la liste Copper. */
    private void starPointers() {
        int d0 = h2 + unmapped(2, 0x22064);
        m.w(h2 + unmapped(2, 0x23ae0), d0);
        m.w(h2 + unmapped(2, 0x23adc), d0 >>> 16);
        d0 = h2 + 0x27dc2;
        m.w(h2 + unmapped(2, 0x23af0), d0);
        m.w(h2 + unmapped(2, 0x23aec), d0 >>> 16);
    }

    /** {@code h0_14e38(N1)} : étoiles : trois sprites par bande de 2 lignes, x tirés d'une table. */
    private void starsInit() {
        int a0 = h2 + unmapped(2, 0x22064), a1 = h2 + unmapped(2, 0x23644);
        int d1 = m.uw(h0 + unmapped(0, 0x14e30)), d2 = (d1 + 0x100) & 0xffff;
        int n = ((m.l(h0 + unmapped(0, 0x14e32)) - 3) & 0xffff) + 1;
        int[] pat = {0x80000000, 0x8000, 0x80008000};
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 3; k++) {
                d1 = (d1 & 0xff00) | m.u8(a1++);
                m.w(a0, d1); m.w(a0 + 2, d2); m.l(a0 + 4, pat[k]);
                a0 += 8;
                d1 = (d1 + 0x200) & 0xffff;
                d2 = (d2 + 0x200) & 0xffff;
            }
        }
        d1 = 0x800;
        d2 = 0x900 | 0xf;
        for (int k = 0; k < 3; k++) {
            d1 = (d1 & 0xff00) | m.u8(a1++);
            m.w(a0, d1); m.w(a0 + 2, d2); m.l(a0 + 4, pat[k]);
            a0 += 8;
            if (k < 2) { d1 = (d1 + 0x800) & 0xffff; d2 = (d2 + 0x800) & 0xffff; }
        }
    }

    /** {@code h0_16d6c} : table des cases ({@code h1_0}) : 32 × 20 pointeurs dans la planche de cases. */
    private void tilePointers() {
        int a0 = h1, d2 = h0 + 0x314e2;
        for (int row = 0; row < 0x20; row++) {
            for (int col = 0; col < 0x14; col++, a0 += 4, d2 += 2) m.l(a0, d2);
            d2 += 0x258;
        }
    }

    // adresses du niveau pour le moteur (portées comme les autres)
    @Override public int vblFlag() { return h0 + 0x1a0; }
    @Override public int waitLoopStart() { return h0 + 0x824; }
    @Override public int waitLoopEnd() { return h0 + 0x82a; }
    @Override public int mainReturn() { return h0 + 0x5c; }
    @Override public int audioHandler() { return h0 + 0x2170; }

    /** h0_6a : plus personne (fin de partie) ; h0_70 : niveau fini ou Échap ; h0_5e : retour de la boucle. */
    @Override
    public int exitPc(int at) {
        return switch (at) {
            case 0x6a -> h0 + 0x68;
            case 0x70 -> h0 + 0x6e;
            case 0x5e -> h0 + 0x5c;
            default -> throw new IllegalArgumentException("sortie h0_" + Integer.toHexString(at));
        };
    }


    /**
     * Sortie du niveau ({@code h0_68} : fin de partie ; {@code h0_6e} : niveau fini ou abandon) :
     * musique coupée, VBL du chargeur rendue, joueurs rendus au chargeur. Renvoie d7 (touche).
     */
    public int levelExit(int at) {
        if (at == 0x6a) levelReset();
        musicStop();
        m.w(h0 + 0x192, 0);                                               // h0_16d98
        for (int r : new int[]{0xa8, 0xb8, 0xc8, 0xd8}) m.custom(r, 0);
        m.custom(0x96, 0xf);
        if (m.w(h0 + 0xee) == 0) throw new Untranslated("h2_c6 (hors chargeur)");
        m.custom(0x9a, 0x10);                                             // h2_136
        m.l(0x6c, m.l(h2 + 0xb6));
        int a0 = m.l(h0 + 0x17c);                                         // h0_c5e8
        copyLongs(h0 + 0x200, m.l(a0), 0x80);
        copyLongs(h0 + 0x400, m.l(a0 + 4), 0x80);
        return m.u8(h0 + 0x188);
    }

    /** dernière branche non traduite rencontrée (outils de test) */
    public String untranslated;

    /** Routine appelée par adresse ({@code jmp (a1)}, champ +$4a…). */
    void call(int routine, int obj) {
        switch (routine - h0) {
            case -0xa58c -> bossCoreFire(obj);
            case 0xcd12 -> endOfLevelGraphics();
            default -> throw new Untranslated(String.format("h0_%x (appel)", routine - h0));
        }
    }


    /** Recopie la position dans l'entrée d'affichage de l'objet ({@code move.l $1a(a0),([$1e,a0])}). */
    void show(int obj) {
        m.l(m.l(obj + 0x1e), m.l(obj + 0x1a));
    }

    /** {@code h0_b48e} : avance de (vx, vy) ; disparaît $50 pixels après le bord gauche. */
    void driftLeft(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        short d0 = (short) (scrollX() - 0x50);
        if ((short) (d0 - m.w(obj + 0x1a)) < 0) return;
        remove(obj);
    }

    /** {@code h0_8bd4(N1)} : avance de (vx, vy) ; disparaît à gauche ou sous l'écran. */
    void straight(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_9dd8(N1)} : avance en x, y donné par la table de trajectoire (+ $28). */
    void waveY(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        pathY(obj, 0x28);
        show(obj);
    }

    /** {@code h0_9e6e(N1)} : avance en x ; disparaît à gauche. */
    void flyLeft(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_999e(N1)} / {@code h0_979c(N1)} : tire, suit une trajectoire (x, y) relative à un point qui
     * avance de vx par pas (+$46, +$48) ; disparaît 32 pixels avant le bord gauche.
     */
    void pathFiring(int obj, int dy) {
        enemyFire(obj, 8, 4, 0x258, 1);
        short d1 = (short) (m.w(obj + 0x46) + scrollX());
        m.w(obj + 0x46, m.w(obj + 0x46) + m.w(obj + 0x12));
        short d2 = (short) (m.w(obj + 0x48) + dy);
        pathXY(obj, d1, d2);
        short d0 = (short) (m.w(obj + 0x1a) - scrollX());
        if ((short) (d0 + 0x20) < 0) { remove(obj); return; }          // cmpi.w #$ffe0 / bmi
        show(obj);
    }

    /** {@code h0_5c40} : y = table (+$3e, mots y aux positions impaires, $ff80 = reboucler) + d1. */
    void pathY(int obj, int d1) {
        while (true) {
            int a1 = m.l(obj + 0x3e);
            short d3 = m.w(a1 + 2);
            if (d3 == (short) 0xff80) { m.l(obj + 0x3e, m.l(obj + 0x42)); continue; }
            m.l(obj + 0x3e, a1 + 4);
            m.w(obj + 0x1c, d3 + d1);
            return;
        }
    }

    /** {@code h0_5c82} : (x, y) = table (+$3e, paires de mots, y = $ff80 pour reboucler) + (d1, d2). */
    void pathXY(int obj, int d1, int d2) {
        while (true) {
            int a1 = m.l(obj + 0x3e);
            int d3 = m.l(a1);
            if ((short) d3 == (short) 0xff80) { m.l(obj + 0x3e, m.l(obj + 0x42)); continue; }
            m.l(obj + 0x3e, a1 + 4);
            m.l(obj + 0x1a, d3);
            m.w(obj + 0x1a, m.w(obj + 0x1a) + d1);
            m.w(obj + 0x1c, m.w(obj + 0x1c) + d2);
            return;
        }
    }

    // ------------------------------------------------------------------ tirs ennemis, création

    /** {@code h0_517e} : 16 pointeurs d'objets ; {@code h0_573e} : entrées d'affichage libres */
    static final int SLOTS = 0x517e, DISPLAY_FREE = 0x573e, MAX_OBJECTS = 0x5176, OBJECTS = 0x51be;

    /**
     * {@code h0_57ea} : tir ennemi. Un compte à rebours commun ({@code h0_58a2}) espace les tirs de
     * tous les ennemis ; à zéro, il repart à {@code delay} et, s'il y a moins de 12 objets, un tir
     * part de (x + dx, y + dy) vers le vaisseau ({@code h0_58a6}), {@code speed} réglant sa vitesse.
     * En mode facile ({@code h0_1e0}), seulement un appel sur trois compte.
     */
    void enemyFire(int obj, int dx, int dy, int delay, int speed) {
        if (m.l(h0 + 0x1e0) != 0) {
            m.w(h0 + 0x589c, m.w(h0 + 0x589c) + 1);
            if ((short) (m.w(h0 + 0x589c) - 3) < 0) return;
            m.w(h0 + 0x589c, 0);
        }
        m.l(h0 + 0x58a2, m.l(h0 + 0x58a2) - 1);
        if (m.l(h0 + 0x58a2) >= 0) return;
        m.l(h0 + 0x58a2, (short) delay);
        int n = 0;
        for (int i = 0; i < 16; i++) if (m.l(h0 + SLOTS + 4 * i) != 0) n++;
        if ((short) (n - 12) >= 0) return;
        m.l(h0 + 0x589e, (short) speed);
        short maxSaved = m.w(h0 + MAX_OBJECTS), countSaved = m.w(h0 + OBJECT_COUNT);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) + 1);
        if ((short) (m.w(h0 + MAX_OBJECTS) - 0xd) >= 0) m.w(h0 + MAX_OBJECTS, 0xd);
        short x = (short) (dx + m.w(obj + 0x1a)), y = (short) (dy + m.w(obj + 0x1c));
        create(x, y, h0 + 0x58a6, 0);
        m.w(h0 + OBJECT_COUNT, countSaved);
        m.w(h0 + MAX_OBJECTS, maxSaved);
    }

    /**
     * {@code h0_4fc0} : crée un objet en (x, y) d'après la définition {@code def} et appelle sa
     * routine d'initialisation. Renvoie l'adresse de l'objet, ou −1 s'il n'y a pas de place (limite
     * {@code h0_5176}), si le vaisseau est détruit ({@code h0_668}) ou si les emplacements sont pleins.
     */
    int create(int x, int y, int def, int parent) {
        int max = m.uw(h0 + MAX_OBJECTS);
        if (max <= m.uw(h0 + OBJECT_COUNT)) return -1;                  // bls (non signé)
        if (m.w(h0 + 0x668) != 0) return -1;
        if (parent != 0) throw new Untranslated("h0_4e4e (objet rattaché)");
        int slot = -1;
        for (int i = 0; i < 16; i++) if (m.l(h0 + SLOTS + 4 * i) == 0) { slot = h0 + SLOTS + 4 * i; break; }
        if (slot < 0) return -1;
        int obj = h0 + OBJECTS;
        while (m.l(obj + 0x26) != 0) obj += 0x58;
        m.l(slot, obj);
        m.l(obj + 0x26, slot);
        int entry = h0 + DISPLAY_FREE;
        while (m.l(entry) == 0) entry += 4;
        m.l(obj + 0x22, entry);
        m.l(obj + 0x1e, m.l(entry));
        m.l(entry, 0);
        m.l(obj, m.l(def));
        m.l(obj + 0x12, m.l(def + 0x12));
        m.l(obj + 8, m.l(def + 8));
        m.l(obj + 0xc, m.l(def + 0xc));
        int life = m.uw(def + 0x10);
        if (m.l(h0 + 0x1e0) != 0) life >>>= 1;                           // facile : vie divisée par deux
        m.w(obj + 0x10, life);
        m.w(obj + 0x16, m.w(def + 0x16));
        m.w(obj + 0x18, m.w(def + 0x18));
        m.w(obj + 0x1a, x);
        m.w(obj + 0x1c, y);
        m.w(obj + 0x4e, 0);
        m.l(obj + 0x50, 0);
        m.l(obj + 0x54, m.l(h0 + 0x5178));
        init(m.l(def + 4), obj, def, x);
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) + 1);
        return obj;
    }

    /** Routine d'initialisation d'une définition (a5 = objet, a0 = définition, d0 = x demandé). */
    void init(int routine, int obj, int def, int x) {
        switch (routine - h0) {
            case 0xb764 -> { m.l(obj + 0x42, h0 + 0xbf56); m.l(obj + 0x3e, h0 + 0xbf56); m.w(obj + 0x1a, scrollX() + 0x1c8); m.w(obj + 0x12, 0x2e); picture(obj, 0x11088); m.w(obj + 0x46, 0x96); }
            case 0xb902 -> picture(obj, 0x11088);
            case 0xbdce -> bossDebrisInit(obj, 0x14, 0xa);
            case 0xbe00 -> bossDebrisInit(obj, 0xc, 6);
            case 0xbe9e -> picture(obj, 0x1118c);
            case 0x8a72 -> rampInit(obj);
            case 0x8b4e -> { picture(obj, 0x10ad4); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8bc2); m.w(obj + 0x46, m.w(obj + 0x1c) - 0x40); }
            case 0x8bf4 -> { picture(obj, 0x10b18); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8c9a); m.w(obj + 0x46, 0); m.w(obj + 0x48, 0); }
            case 0x8cbc -> { picture(obj, 0x10bf4); m.w(obj + 0x46, 0x96); m.l(obj + 0x42, h0 + 0x8bc2); m.l(obj + 0x3e, h0 + 0x8de2); m.w(obj + 0x48, random(0x19)); }
            case 0x8d98 -> { picture(obj, 0x10c00); sound(0x17, 1); }
            case 0x8e04 -> { picture(obj, 0x10ce4); m.l(obj + 0x42, h0 + 0x9248); m.l(obj + 0x3e, h0 + 0x9248); m.w(obj + 0x48, 0x24); m.w(h0 + 0x8fd8, m.w(obj + 0x1c)); }
            case 0x8e30 -> snakeHeadInit(obj);
            case 0x8e72 -> snakeRingInit(obj);
            case 0x8fda -> { picture(obj, 0x10c9c); m.l(obj + 0x42, h0 + 0x9248); m.l(obj + 0x3e, h0 + 0x9248); }
            case 0x91fe -> { picture(obj, 0x10c00); sound(0x17, 1); }
            case 0x9276 -> bomberInit(obj);
            case 0x935a -> picture(obj, 0x10d04);
            case 0x949a -> pathInit2(obj, 0x10d10, 0x9594);
            case 0x94b8 -> pathInit2(obj, 0x10d64, 0x959e);
            case 0x94d6 -> pathInit2(obj, 0x10db8, 0x95a8);
            case 0x94f4 -> pathInit2(obj, 0x10d10, 0x9654);
            case 0x9512 -> pathInit2(obj, 0x10d64, 0x965e);
            case 0x9530 -> pathInit2(obj, 0x10db8, 0x9668);
            case 0x970e -> splashInit(obj);
            case 0x97ce -> { picture(obj, 0x10e2c); m.l(obj + 0x42, h0 + 0x992c); m.l(obj + 0x3e, h0 + 0x992c); m.w(obj + 0x46, 0x1f4); m.w(obj + 0x48, 0x18); m.w(obj + 0x14, 0xa0); sound(0x31, 0); }
            case 0x987c, 0x9890, 0x98a4 -> { picture(obj, 0x10a90); m.w(obj + 0x46, 0); m.w(obj + 0x14, -(short) (random(8) + 4)); }
            case 0xa2bc -> { picture(obj, 0x10e40); m.l(obj + 0x42, h0 + 0xa2b4); m.l(obj + 0x3e, h0 + 0xa2b4); m.w(obj + 0x46, 0x1f4); m.w(obj + 0x48, 0xffa0); m.w(obj + 0x14, 0xa0); sound(0x31, 0); }
            case 0xa360 -> fishInit(obj, 0x1c);
            case 0xa36a -> fishInit(obj, 8);
            case 0xa400 -> { picture(obj, 0x10ad4); m.l(obj + 0x42, h0 + 0xa4ac); m.l(obj + 0x3e, h0 + 0xa4ac); m.w(obj + 0x46, m.w(obj + 0x1a)); }
            case 0xa824 -> { picture(obj, 0x10f54); sound(0x17, 1); }
            case 0xaa12 -> { picture(obj, 0x10f60); m.l(obj + 0x42, h0 + 0xab6c); m.l(obj + 0x3e, h0 + 0xab6c); m.w(obj + 0x46, 4); }
            case 0xaac2 -> lavaInit(obj);
            case 0xb27c -> turretInit(obj, 0xb4fa);
            case 0xb2a4 -> turretInit(obj, 0xb5b2);
            case 0xb3c0 -> aimedInit(obj);
            case 0xb66e -> { m.w(obj + 0x46, 0x32); picture(obj, 0x11018); sound(0x2e, 0); m.w(h0 + 0xa90, 1); }
            case 0xa5d4 -> { picture(obj, 0x10eec); m.l(obj + 0x42, h0 + 0xa86e); m.l(obj + 0x3e, h0 + 0xa86e); m.w(obj + 0x12, m.w(obj + 0x1a)); m.w(obj + 0x14, m.w(obj + 0x1c)); m.w(obj + 0x46, 0x32); m.w(obj + 0x48, 0x1c2); }
            case 0xa78c -> { picture(obj, 0x10f00); m.w(obj + 0x46, 0x7d00); }
            case -0x8542 -> picture(obj, 0x10d04);
            case -0x8550 -> { maybeCarrier(obj); picture(obj, unmapped(0, 0xf0ba)); randomHeight(obj); }
            case -0x8566 -> { maybeCarrier(obj); picture(obj, 0x10ac8); randomHeight(obj); }
            case -0x857c -> { picture(obj, 0x10d64); randomHeight(obj); }
            case -0x858e -> { picture(obj, 0x10db8); randomHeight(obj); }
            case -0x85a0 -> { picture(obj, 0x10d10); randomHeight(obj); }
            case -0x8a14 -> { picture(obj, unmapped(0, 0xf536)); m.w(obj + 0x12, 0); m.w(obj + 0x14, 0); }
            case -0x8b44 -> rainInit(obj);
            case -0x975c -> pathInit(obj, 0xf3a2, false);
            case -0x9954 -> pathInit(obj, 0xf5b6, true);
            case -0x9cd4 -> {
                m.w(obj + 0x46, 0);
                picture(obj, unmapped(0, 0xf4ae));
                if (m.w(h0 + 0x1ea) != 0) picture(obj, unmapped(0, 0xf4f2));
            }
            case -0x9d54 -> {
                m.l(obj + 0x3e, h0 + unmapped(0, 0x9e94));
                m.l(obj + 0x42, h0 + unmapped(0, 0x9e94));
                picture(obj, unmapped(0, 0xf1da));
                m.w(obj + 0x1c, 0x80);
            }
            case -0x9d78 -> {
                m.l(obj + 0x3e, h0 + unmapped(0, 0x9e94));
                m.l(obj + 0x42, h0 + unmapped(0, 0x9e94));
                m.w(obj + 0x1c, 0x80);
                picture(obj, unmapped(0, 0xf426));
                if (m.w(h0 + 0x1ea) != 0) {
                    picture(obj, unmapped(0, 0xf46a));
                    m.l(obj + 0x3e, m.l(obj + 0x3e) + 0xa4);
                }
            }
            case -0x9db6 -> picture(obj, unmapped(0, 0xf1da));
            case -0x9fe0 -> picture(obj, unmapped(0, 0xf21e));
            case -0xa0d4 -> bossPartInit(obj, x, unmapped(0, 0xa6de), 0x144, -0x16);
            case -0xa114 -> bossPartInit(obj, x, unmapped(0, 0xa6de), 0x138, -0x11);
            case -0xa154 -> bossPartInit(obj, x, unmapped(0, 0xa78e), 0x13c, -0xb);
            case 0x1818 -> trailInit(obj);
            case 0x5ff2 -> { picture(obj, 0x16734); m.w(obj + 0x46, 0x10); }
            case -0x8c0c -> swarmInit(obj);
            case -0x99ee -> {                                             // canonnier de fin de niveau
                m.l(h0 + unmapped(0, 0x9c66), obj);
                m.w(obj + 0x36, 8);
                m.w(obj + 0x38, 4);
                m.w(h0 + unmapped(0, 0x9c64), 0);
                picture(obj, unmapped(0, 0xf17a));
                m.w(obj + 0x46, 0);
            }
            case 0x598c -> aimShot(obj);
            case -0xa05c -> carrierPodInit(obj, def);
            case -0xa67a -> bossShotInit(obj);
            case -0x9c6e -> gunshipShotInit(obj);
            case 0x8992 -> debrisInit(obj);
            default -> throw new Untranslated(String.format("init h0_%x", routine - h0));
        }
    }

    /** {@code h0_9c6e(N1)} : obus du canonnier, part de (canonnier + ($40, $28)), son $e. */
    void gunshipShotInit(int obj) {
        int a1 = m.l(obj + 0x1e);
        m.l(a1 + 0x2a, h0 + unmapped(0, 0xf1ce));
        int parent = m.l(h0 + unmapped(0, 0x9c66));
        m.l(obj + 0x1a, m.l(parent + 0x1a));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 0x28);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 0x40);
        m.l(a1, m.l(obj + 0x1a));
        sound(0xe, 0);
    }

    /**
     * {@code h0_8992} : débris : image suivante d'une liste ({@code h0_84b8(N1)}), vitesse au hasard
     * (3..8, −3..−8), durée $a ; un débris sur cinq fait un bruit ($13-$15, voies 0-2 tour à tour).
     */
    void debrisInit(int obj) {
        int a2 = m.l(obj + 0x1e);
        int a1 = m.l(h0 + 0x8a38);
        if (m.l(a1) < 0) { a1 = h0 + 0x8a3c; m.l(h0 + 0x8a38, a1); }
        m.l(a2 + 0x2a, m.l(a1));
        m.l(h0 + 0x8a38, m.l(h0 + 0x8a38) + 4);
        short vx = (short) (random(5) + 3);
        short vy = (short) -(short) (random(5) + 3);
        m.w(obj + 0x12, vx);
        m.w(obj + 0x14, vy);
        m.w(obj + 0x46, 0xa);
        m.w(h0 + 0x8a36, m.w(h0 + 0x8a36) - 1);
        if (m.w(h0 + 0x8a36) >= 0) return;
        m.w(h0 + 0x8a36, 4);
        int d0 = (short) (random(2) + 0x13);
        m.w(h0 + 0x8a34, m.w(h0 + 0x8a34) + 1);
        if ((short) (m.w(h0 + 0x8a34) - 3) >= 0) m.w(h0 + 0x8a34, 0);
        sound(d0, m.w(h0 + 0x8a34));
    }

    // ------------------------------------------------------------------ canonnier, épave

    /**
     * {@code h0_17124} : prépare un fondu de couleurs : pour chaque couleur et composante, le sens
     * (−1, 0, +1) de {@code from} vers {@code to} ({@code h0_176d8}) ; les couleurs de départ sont
     * écrites dans la liste Copper {@code copper} (un mot sur deux).
     */
    void fadeTo(int from, int to, int copper, int count) {
        m.w(h0 + 0x176c6, 1);
        m.w(h0 + 0x176ce, count);
        m.l(h0 + 0x176d0, to);
        m.l(h0 + 0x176d4, copper);
        int dir = h0 + 0x176d8;
        int n = count & 0xff;
        int a2 = from, a1 = to;
        do {
            for (int mask : new int[]{0xf00, 0xf0, 0xf}) {
                int d1 = m.w(a2) & mask, d2 = m.w(a1) & mask;
                m.b(dir++, d2 < d1 ? 0xff : d2 > d1 ? 1 : 0);
            }
            a2 += 2;
            a1 += 2;
            n = (n - 1) & 0xff;
        } while (n != 0);
        int c = m.l(h0 + 0x176d4) + 2;
        n = m.w(h0 + 0x176ce) & 0xff;
        int src = from;
        do {
            m.w(c, m.w(src));
            src += 2;
            c += 4;
            n = (n - 1) & 0xff;
        } while (n != 0);
        m.w(h0 + 0x176cc, 0);
    }

    /** {@code h0_9cf8(N1)} : tire ; rebondit (le pas vertical double tous les $c pas) ; avance en x. */
    void bouncer(int obj) {
        enemyFire(obj, 8, 4, 0xc8, 1);
        short d0 = m.w(obj + 0x48);
        m.w(obj + 0x46, m.w(obj + 0x46) + 1);
        if ((short) (m.w(obj + 0x46) - 0xc) >= 0) {
            m.w(obj + 0x46, 0);
            if (d0 != 0) d0 += d0;
        }
        m.w(obj + 0x48, d0);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + d0);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short limit = (short) (scrollX() - 0x20);
        if ((short) (limit - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_9cac(N1)} : avance en x ; disparaît {@code margin} pixels après le bord gauche. */
    void scrollAway(int obj, int margin) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short limit = (short) (scrollX() - margin);
        if ((short) (limit - m.w(obj + 0x1a)) < 0) { show(obj); return; }
        remove(obj);
    }

    /** {@code h0_8a4c} : débris, durée +$46. */
    void debris(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        remove(obj);
    }

    /**
     * {@code h0_810a(N1)} : épave qui tombe en diagonale ; à l'image $7cfe, bruit d'explosion (et éclair
     * des couleurs, pas encore traduit) ; au-delà de l'image $1f40, lâche des débris ({@code h0_6aee(N1)})
     * aux positions d'une table ; disparaît à droite des cases posées ou en bas.
     */
    void wreck(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 1);
        int a2 = m.l(obj + 0x1e);
        m.l(a2, m.l(obj + 0x1a));
        m.w(h0 + unmapped(0, 0x8278), m.w(obj + 0x1a));
        m.w(h0 + unmapped(0, 0x8278), m.w(h0 + unmapped(0, 0x8278)) - 0x10);
        m.w(h0 + unmapped(0, 0x827a), m.w(obj + 0x1c));
        if (m.w(a2 + 0x1c) == 0x7cfe) {                                  // explosion : éclair et bruits
            m.l(h0 + 0x1ec, 0x1f4);
            m.w(h0 + 0x176c8, 1);
            fadeTo(h2 + unmapped(2, 0x23ea6), h2 + 0x27ca2, h2 + 0x276aa, 0x20);
            sound(0x12, 0);
            sound(0x13, 1);
            sound(0x14, 2);
        }
        if ((short) (m.w(a2 + 0x1c) - 0x1f40) >= 0) {
            int d = create(0, 0, h0 + 0x6f5e, 0);
            if (d >= 0) {
                int a0 = m.l(h0 + unmapped(0, 0x8234));
                if (m.w(a0) < 0) { a0 = h0 + unmapped(0, 0x8238); m.l(h0 + unmapped(0, 0x8234), a0); }
                m.w(d + 0x1a, m.w(a0) + m.w(h0 + unmapped(0, 0x8278)));
                m.w(d + 0x1c, m.w(a0 + 2) + m.w(h0 + unmapped(0, 0x827a)));
                m.l(h0 + unmapped(0, 0x8234), m.l(h0 + unmapped(0, 0x8234)) + 4);
            }
        }
        short d0 = (short) (m.w(obj + 0x1a) + 0x5c);
        if ((short) (d0 - m.w(h0 + 0x1b6)) < 0 && (short) (m.w(obj + 0x1c) - 0x110) < 0) return;
        m.l(h0 + 0x1ec, 2);
        remove(obj);
    }

    /** Images du canonnier selon son image d'affichage (+$1c du bloc d'affichage < 4). */
    private void gunshipFrames(int obj) {
        if ((short) (m.w(m.l(obj + 0x1e) + 0x1c) - 4) < 0) {
            m.l(obj + 8, h0 + unmapped(0, 0x801a));
            m.l(obj + 0xc, h0 + unmapped(0, 0x7e80));
        }
    }

    /** {@code h0_9a18(N1)} : le canonnier entre par la droite en tirant. */
    void gunshipArrive(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 2);
        short d0 = (short) (scrollX() + 0xc8);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) {
            m.l(obj, h0 + unmapped(0, 0x9a5c));
            m.l(obj + 0x3a, h0 + unmapped(0, 0x9b3e));
        }
        show(obj);
    }

    /**
     * {@code h0_9a5c(N1)} : le canonnier se recale sur la hauteur du vaisseau, tire des obus
     * ({@code h0_72f2(N1)}) à l'image $24, et charge tous les 8 recalages.
     */
    void gunship(int obj) {
        if (m.l(m.l(obj + 0x1e) + 0xa) != h0 + unmapped(0, 0xf102)) enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x46, m.w(obj + 0x46) + 1);
        if ((short) (m.w(obj + 0x46) - 8) >= 0) {
            if (m.w(m.l(obj + 0x1e) + 0x1c) == 0x24) {
                m.l(obj + 8, h0 + unmapped(0, 0x802c));
                m.l(obj + 0xc, h0 + unmapped(0, 0x7e92));
                create(0, 0, h0 + 0x7198, 0);                // position fixée par l'init (h0_9c6e(N1))
            }
            int a1 = m.l(obj + 0x1e);
            m.l(a1 + 0xa, h0 + unmapped(0, 0xf102));
            if ((short) (m.w(a1 + 0x1c) - 4) < 0 || (short) (m.w(obj + 0x46) - 0x30) < 0) { show(obj); return; }
            m.w(obj + 0x46, 0);
            m.l(a1 + 0xa, h0 + unmapped(0, 0xf17a));
        }
        m.w(h0 + unmapped(0, 0x9c64), m.w(h0 + unmapped(0, 0x9c64)) + 1);
        if ((short) (m.w(h0 + unmapped(0, 0x9c64)) - 8) >= 0) { gunshipCharge(obj); return; }
        m.w(obj + 0x34, m.w(h0 + 0x604));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        gunshipFrames(obj);
        m.l(obj, h0 + 0x5bcc);
        m.l(obj + 0x3a, h0 + unmapped(0, 0x9a5c));
        show(obj);
    }

    /** {@code h0_9b3e(N1)} : le canonnier fonce vers le vaisseau, puis revient ({@code h0_9bca(N1)}). */
    void gunshipCharge(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        gunshipFrames(obj);
        m.l(m.l(obj + 0x1e) + 0xa, h0 + unmapped(0, 0xf17a));
        m.w(h0 + unmapped(0, 0x9c64), 0);
        m.w(obj + 0x32, m.w(h0 + 0x600));
        m.w(obj + 0x34, m.w(h0 + 0x604));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        m.l(obj, h0 + 0x5ac0);
        m.l(obj + 0x3a, h0 + unmapped(0, 0x9bca));
        gunshipFrames(obj);
        show(obj);
    }

    /** {@code h0_9bca(N1)} : le canonnier revient se placer à droite ($c8 après le bord gauche). */
    void gunshipBack(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x34, m.w(h0 + 0x604));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        m.w(obj + 0x32, scrollX());
        m.w(obj + 0x32, m.w(obj + 0x32) + 0xc8);
        m.l(obj, h0 + 0x5ac0);
        m.l(obj + 0x3a, h0 + unmapped(0, 0x9a5c));
        gunshipFrames(obj);
        show(obj);
    }

    /** Image (animation) de l'objet : champ +$2a de son entrée d'affichage. */
    void picture(int obj, int anim) {
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + anim);
    }

    /** {@code h0_85b2(N1)} : au bout de 10 (compteur {@code h0_85cc(N1)}), l'objet laisse une capsule (+$16). */
    void maybeCarrier(int obj) {
        if ((short) (m.w(h0 + unmapped(0, 0x85cc)) - 0xa) < 0) return;
        m.w(h0 + unmapped(0, 0x85cc), 0);
        m.w(obj + 0x16, 1);
    }

    /** {@code h0_85ce(N1)} : hauteur au hasard ($10-$10c), et une fois sur deux une dérive vers le centre. */
    void randomHeight(int obj) {
        m.w(obj + 0x1c, (short) (random(0xfc) + 0x10));
        m.w(obj + 0x14, 0);
        if (random(1) == 0) return;
        m.w(obj + 0x14, (short) (m.w(obj + 0x1c) - 0xa0) < 0 ? 1 : -1);
    }

    /** {@code h0_8b44(N1)} : pluie de rochers : x au hasard au-dessus de l'écran (un sur $20 à gauche). */
    void rainInit(int obj) {
        m.w(obj + 0x1a, (short) (random(0x118) + scrollX() + 0x8c));
        m.w(obj + 0x1c, -0x20);
        m.w(h0 + unmapped(0, 0x8bd2), m.w(h0 + unmapped(0, 0x8bd2)) + 1);
        if ((short) (m.w(h0 + unmapped(0, 0x8bd2)) - 0x20) >= 0) {
            m.w(h0 + unmapped(0, 0x8bd2), 0);
            m.w(obj + 0x1a, (short) (scrollX() + 0x40));
        }
        m.w(obj + 0x14, (short) (random(2) + 3));
        m.w(obj + 0x12, (short) -random(3));
        picture(obj, unmapped(0, 0xf572));
    }

    /** {@code h0_975c(N1)} / {@code h0_9954(N1)} : trajectoire {@code h0_98a0(N1)}, départ $140 ; hauteur au hasard ou commune à la vague. */
    void pathInit(int obj, int anim, boolean waveHeight) {
        m.w(obj + 0x48, random(0x100));
        m.l(obj + 0x42, h0 + unmapped(0, 0x97f0));
        m.l(obj + 0x3e, h0 + unmapped(0, 0x98a0));
        m.w(obj + 0x46, 0x140);
        if (waveHeight) m.w(obj + 0x48, m.w(h0 + unmapped(0, 0x999c)));
        picture(obj, anim);
    }

    /** {@code h0_a0d4(N1)}… : partie du boss : monte depuis le bas ({@code h0_a194(N1)}). */
    void bossPartInit(int obj, int x, int path, int y, int vy) {
        picture(obj, unmapped(0, 0xf236));
        m.l(obj + 0x3a, h0 + unmapped(0, 0xa194));
        m.l(obj + 0x3e, h0 + path);
        m.l(obj + 0x42, h0 + unmapped(0, 0xa6de));
        m.w(obj + 0x46, 0x1a);
        m.w(obj + 0x1a, (short) (x - 0x40));
        m.w(obj + 0x1c, y);
        m.w(obj + 0x14, vy);
    }

    /**
     * {@code h0_a05c(N1)} : objet lâché par le porteur : vitesse x tirée au hasard (0-2), écrite dans la
     * <em>définition</em> (comme l'original), son $18.
     */
    void carrierPodInit(int obj, int def) {
        int d0 = random(3);
        m.w(def + 0x12, d0);
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0x10a90);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x46, 0);
        sound(0x18, 1);
    }

    /** {@code h0_a67a(N1)} : tir du boss, son $17. */
    void bossShotInit(int obj) {
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + unmapped(0, 0xf242));
        sound(0x17, 1);
    }

    // ------------------------------------------------------------------ hasard

    /**
     * {@code h0_36b0} : générateur du jeu, état 64 bits en {@code h0_3742} (d0 puis d1) : octet bas
     * forcé à (b &amp; $0e) | $20, puis état × $20003 ; renvoie les 32 bits hauts.
     */
    int rng() {
        int lo = m.l(h0 + 0x3742), hi = m.l(h0 + 0x3746);
        lo = (lo & ~0xff) | ((lo & 0x0e) | 0x20);
        long s = ((long) hi << 32) | Integer.toUnsignedLong(lo);
        long t = s << 1;
        s = s + t + (t << 16);
        m.l(h0 + 0x3742, (int) s);
        m.l(h0 + 0x3746, (int) (s >>> 32));
        return (int) (s >>> 32);
    }

    /**
     * {@code h0_36ec} : nombre au hasard dans [0, n] (n + 1 valeurs). En démo ({@code h0_1e4}), relu
     * dans l'enregistrement ; en enregistrement ({@code h0_1e8}), noté.
     */
    int random(int n) {
        if (m.l(h0 + 0x1e4) != 0) {
            int a = m.l(h0 + 0x373e);
            int d0 = m.w(a);
            m.l(h0 + 0x373e, a + 2);
            return d0;
        }
        int d0 = (n & 0xffff0000) | ((n + 1) & 0xffff);
        int d2 = d0 & 0xffff;
        if (d2 != 0) {
            int r = rng() >>> 16;
            d0 = (int) (Integer.toUnsignedLong(r) % d2);
        }
        if (m.w(h0 + 0x1e8) != 0) {
            int a = m.l(h0 + 0x373e);
            m.l(h0 + 0x373e, a + 2);
            m.w(a, d0);
        }
        return d0;
    }

    // ------------------------------------------------------------------ explosions, bonus

    /** {@code h0_5e68} : explosion (décompte +$46) ; à la fin, éventuellement une capsule de bonus. */
    void explosion(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) { show(obj); return; }
        explosionEnd(obj);
    }

    /** {@code h0_607c} : fin d'explosion : capsule de bonus si l'objet en porte une ou s'il termine sa vague. */
    void explosionEnd(int obj) {
        if (m.w(obj + 0x14) != 0) { remove(obj); return; }
        if (m.w(obj + 0x16) != 0) { dropPod(obj); return; }
        int wave = m.l(obj + 0x54);                                       // compteur de la vague
        if (m.w(wave) < 0) { remove(obj); return; }
        m.w(wave, m.w(wave) - 1);
        if (m.w(wave) != 0) { remove(obj); return; }
        m.w(wave, m.w(h0 + 0x577e));
        dropPod(obj);
    }

    /** {@code h0_4cbe} : l'objet devient une capsule de bonus (3 au plus à la fois, {@code h0_4e94}). */
    void dropPod(int obj) {
        if ((short) (m.w(h0 + 0x4e94) - 1) >= 0) { remove(obj); return; }
        m.l(obj + 0x3e, h0 + 0x4e36);
        m.l(obj + 0x42, h0 + 0x4e36);
        m.w(obj + 0x46, m.w(obj + 0x1c));
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0x10a84);
        m.w(obj + 0x10, 0x7d00);
        m.l(obj, h0 + 0x4d30);
        m.l(obj + 0x4a, 0);
        m.l(obj + 8, h0 + 0x4e68);
        m.l(obj + 0xc, h0 + 0x4e96);
        m.w(obj + 0x4e, 1);
        m.w(h0 + 0x4e94, m.w(h0 + 0x4e94) + 1);
        m.w(obj + 0x48, 0);
        if (m.w(h0 + OBJECT_COUNT) == 0) return;
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) - 1);
    }

    /** {@code h0_4d30} : capsule de bonus qui flotte (table +$3e, $fc00 = reboucler), voix au bout de $80 pas. */
    void pod(int obj) {
        m.w(obj + 0x48, m.w(obj + 0x48) + 1);
        if ((short) (m.w(obj + 0x48) - 0x80) >= 0) {
            m.w(obj + 0x48, 0xe000);
            if (m.w(h0 + 0x2038) == 0) {
                sound(0x27, 2);
                m.w(h0 + 0x2038, 0x190);
            }
        }
        m.l(obj + 0x3e, m.l(obj + 0x3e) + 2);
        int a2;
        while (m.w(a2 = m.l(obj + 0x3e)) == (short) 0xfc00) m.l(obj + 0x3e, m.l(obj + 0x42));
        int a1 = m.l(obj + 0x1e);
        m.w(a1, m.w(obj + 0x1a));
        short y = (short) (m.w(obj + 0x46) + m.w(a2));
        m.w(obj + 0x1c, y);
        m.w(a1 + 2, y);
        short d0 = (short) (scrollX() - 0x10);
        if ((short) (d0 - m.w(obj + 0x1a)) < 0) return;
        m.w(h0 + 0x4e94, m.w(h0 + 0x4e94) - 1);
        removeNoCount(obj);
    }

    /** {@code h0_5148} : comme {@link #remove} sans toucher au compte des objets. */
    void removeNoCount(int obj) {
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.l(obj + 0x50, 0);
        m.l(obj + 0x2e, 0);
        m.l(obj + 0x2a, 0);
        m.l(obj + 0x3a, 0);
        int slot = m.l(obj + 0x26);
        m.l(obj + 0x26, 0);
        m.l(slot, 0);
        m.l(m.l(obj + 0x22), m.l(obj + 0x1e));
    }

    // ------------------------------------------------------------------ déplacements vers un point

    /** Pas vers la cible sur un axe (comparaison des positions arrondies à 8) ; vrai si atteinte. */
    private boolean stepTo(int obj, int targetField, int posField, int speedField) {
        short d0 = (short) (m.w(obj + targetField) & 0xfff8), d1 = (short) (m.w(obj + posField) & 0xfff8);
        short diff = (short) (d0 - d1);
        if (diff < 0) m.w(obj + posField, m.w(obj + posField) - m.w(obj + speedField));
        else if (diff == 0) return true;
        else m.w(obj + posField, m.w(obj + posField) + m.w(obj + speedField));
        return false;
    }

    /** {@code h0_5ac0} : vers (+$32, +$34) à (+$36, +$38) par pas ; x atteint → {@code h0_5bcc}, y → {@code h0_5b76}. */
    void homeXThenY(int obj) {
        if (stepTo(obj, 0x32, 0x1a, 0x36)) m.l(obj, h0 + 0x5bcc);
        show(obj);
        if (m.w(h0 + 0x1a8) != 0) m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        if (stepTo(obj, 0x34, 0x1c, 0x38)) m.l(obj, h0 + 0x5b76);
        show(obj);
        chain(obj);
    }

    /** {@code h0_5b76} : vers x = +$32 ; atteint → routine +$3a. */
    void homeX(int obj) {
        if (stepTo(obj, 0x32, 0x1a, 0x36)) m.l(obj, m.l(obj + 0x3a));
        show(obj);
        chain(obj);
    }

    /** {@code h0_5bcc} : suit le défilement, vers y = +$34 ; atteint → routine +$3a. */
    void homeY(int obj) {
        if (m.w(h0 + 0x1a8) != 0) m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        if (stepTo(obj, 0x34, 0x1c, 0x38)) m.l(obj, m.l(obj + 0x3a));
        show(obj);
        chain(obj);
    }

    /** {@code h0_5c30} : routine complémentaire (+$4a), s'il y en a une. */
    void chain(int obj) {
        int r = m.l(obj + 0x4a);
        if (r != 0) call(r, obj);
    }

    // ------------------------------------------------------------------ ennemis divers

    /** {@code h0_a096(N1)} : chute (vy augmente d'un tous les 3 pas), dérive à vx + 3. */
    void fall(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) + 1);
        if ((short) (m.w(obj + 0x46) - 3) >= 0) {
            m.w(obj + 0x46, 0);
            m.w(obj + 0x14, m.w(obj + 0x14) + 1);
        }
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        m.w(obj + 0x1a, m.w(obj + 0x1a) + (short) (m.w(obj + 0x12) + 3));
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_9fee(N1)} : porteur qui longe le haut du décor (y suit le défilement vertical) et lâche un
     * objet ({@code h0_76f4(N1)}) tous les 8 pixels.
     */
    void carrier(int obj) {
        if ((m.w(obj + 0x1a) & 7) == 0)
            create((short) (m.w(obj + 0x1a) + 0x36), (short) (m.w(obj + 0x1c) + 0x26), h0 + 0x7d2c, 0);
        int d0 = divu(m.l(h0 + 0x1c0), 0x2e);
        m.w(obj + 0x1c, (short) d0 + 0x18);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short limit = (short) (scrollX() + 0x170);
        if ((short) (limit - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_8a2c(N1)} : chasseur : vise le point symétrique du vaisseau ({@code $120 − x}, {@code $130 − y}
     * à l'écran), accélère de ±1 par pas (vitesse bornée à ±8), tire.
     */
    void chaser(int obj) {
        short d0 = m.w(h0 + 0x600);
        if (m.w(h0 + unmapped(0, 0x8a2a)) != 0) d0 += 0x400;
        d0 -= scrollX();
        m.w(obj + 0x32, (short) (0x120 - d0 + scrollX()));
        m.w(obj + 0x34, (short) (0x130 - m.w(h0 + 0x604)));
        short d4 = m.w(obj + 0x12), d5 = m.w(obj + 0x14);
        d4 += (short) (m.w(obj + 0x1a) - m.w(obj + 0x32)) < 0 ? 1 : -1;
        d5 += (short) (m.w(obj + 0x1c) - m.w(obj + 0x34)) < 0 ? 1 : -1;
        if ((short) (d4 - 8) >= 0) d4 = 8; else if ((short) (d4 + 8) < 0) d4 = -8;
        if ((short) (d5 - 8) >= 0) d5 = 8; else if ((short) (d5 + 8) < 0) d5 = -8;
        m.w(obj + 0x12, d4);
        m.w(obj + 0x14, d5);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d4);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + d5);
        show(obj);
        short d1 = (short) (scrollX() - 0x50);
        if ((short) (d1 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        enemyFire(obj, 0x20, 0x20, 2, 2);
    }

    // ------------------------------------------------------------------ boss du niveau 1

    /** objets du boss : partie haute, cœur, partie basse ; cible commune ; minuteries */
    static final int BOSS_TOP = 0xa6d2 /* NIVEAU 1, sans équivalent */, BOSS_CORE = 0xa6d6 /* NIVEAU 1, sans équivalent */, BOSS_BOTTOM = 0xa6da /* NIVEAU 1, sans équivalent */, BOSS_TARGET = 0xa6c8 /* NIVEAU 1, sans équivalent */,
            BOSS_FIRE_TIMER = 0xa6ce /* NIVEAU 1, sans équivalent */, BOSS_WAIT = 0xa6cc /* NIVEAU 1, sans équivalent */, BOSS_DYING = 0xa650 /* NIVEAU 1, sans équivalent */;

    /** {@code h0_a194(N1)} : montée du boss, puis attente ({@code h0_a30e(N1)}). */
    void bossRise(int obj) {
        if ((short) (m.w(obj + 0x46) - 2) >= 0) {
            m.w(obj + 0x46, m.w(obj + 0x46) - 1);
            m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
            if (m.w(obj + 0x14) != -2) m.w(obj + 0x14, m.w(obj + 0x14) + 1);
            show(obj);
            return;
        }
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        m.l(obj, h0 + unmapped(0, 0xa30e));
    }

    /** {@code h0_a2d2(N1)} / {@code h0_a2f0(N1)} : partie collée au cœur (±$50 en y). */
    void followCore(int obj, int dy) {
        int core = m.l(h0 + unmapped(0, BOSS_CORE));
        m.l(obj + 0x1a, m.l(core + 0x1a));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        show(obj);
    }

    /** Tir double du boss (deux {@code h0_78bc(N1)}, vy = ±2) ; si le second part, la partie clignote. */
    private void bossTwinShot(int obj) {
        m.w(h0 + MAX_OBJECTS, 5);
        int def = h0 + unmapped(0, 0x78bc);
        m.w(def + 0x14, 2);
        create((short) (m.w(obj + 0x1a) + 0x28), (short) (m.w(obj + 0x1c) + 0xa), def, 0);
        m.w(def + 0x14, -2);
        if (create((short) (m.w(obj + 0x1a) + 0x28), (short) (m.w(obj + 0x1c) + 0x25), def, 0) >= 0)
            m.l(m.l(obj + 0x1e) + 0x2a, h0 + unmapped(0, 0xf236));
    }

    /** Minuterie de tir du boss : à zéro, tir double et nouvelle attente au hasard (0..max). */
    private void bossFireTimer(int obj, int max) {
        m.w(h0 + unmapped(0, BOSS_FIRE_TIMER), m.w(h0 + unmapped(0, BOSS_FIRE_TIMER)) - 1);
        if (m.w(h0 + unmapped(0, BOSS_FIRE_TIMER)) >= 0) return;
        m.w(h0 + unmapped(0, BOSS_FIRE_TIMER), random(max));
        bossTwinShot(obj);
    }

    /** {@code h0_a1dc(N1)} : partie haute / basse : tire, suit la trajectoire autour de la cible. */
    void bossPart(int obj) {
        bossFireTimer(obj, 0x60);
        short d1 = m.w(h0 + unmapped(0, BOSS_TARGET)), d2 = m.w(h0 + unmapped(0, BOSS_TARGET) + 2);
        if (m.w(h0 + unmapped(0, BOSS_DYING)) == 0) {
            pathXY(obj, d1, d2);
        } else if (pathXYOnce(obj, d1, d2) != 0) {
            m.l(m.l(h0 + unmapped(0, BOSS_TOP)), h0 + unmapped(0, 0xa2d2));
            m.l(m.l(h0 + unmapped(0, BOSS_BOTTOM)), h0 + unmapped(0, 0xa2f0));
        }
        show(obj);
    }

    /** {@code h0_5ca8} : comme {@link #pathXY}, mais s'arrête en fin de table (renvoie −1). */
    int pathXYOnce(int obj, int d1, int d2) {
        int a1 = m.l(obj + 0x3e);
        int d3 = m.l(a1);
        if ((short) d3 == (short) 0xff80) { m.l(obj + 0x3e, m.l(obj + 0x42)); return 0xffff; }
        m.l(obj + 0x3e, a1 + 4);
        m.l(obj + 0x1a, d3);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + d1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + d2);
        return 0;
    }

    /** {@code h0_a30e(N1)} : attente de $64 pas en avançant, puis le combat commence. */
    void bossWait(int obj) {
        m.w(h0 + unmapped(0, BOSS_WAIT), m.w(h0 + unmapped(0, BOSS_WAIT)) + 1);
        if ((short) (m.w(h0 + unmapped(0, BOSS_WAIT)) - 0x64) >= 0) {
            m.l(m.l(h0 + unmapped(0, BOSS_TOP)), h0 + unmapped(0, 0xa1dc));
            m.l(m.l(h0 + unmapped(0, BOSS_BOTTOM)), h0 + unmapped(0, 0xa1dc));
            int core = m.l(h0 + unmapped(0, BOSS_CORE));
            m.l(core, h0 + unmapped(0, 0xa406));
            m.l(h0 + unmapped(0, BOSS_TARGET), m.l(core + 0x1a));
            m.w(h0 + unmapped(0, BOSS_TARGET), m.w(h0 + unmapped(0, BOSS_TARGET)) - 0x50);
            m.w(h0 + unmapped(0, BOSS_TARGET) + 2, m.w(h0 + unmapped(0, BOSS_TARGET) + 2) - 0x50);
        }
        bossFireTimer(obj, 0x20);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        show(obj);
    }

    private void bossTargetFrom(int obj) {
        m.l(h0 + unmapped(0, BOSS_TARGET), m.l(obj + 0x1a));
        m.w(h0 + unmapped(0, BOSS_TARGET), m.w(h0 + unmapped(0, BOSS_TARGET)) - 0x50);
        m.w(h0 + unmapped(0, BOSS_TARGET) + 2, m.w(h0 + unmapped(0, BOSS_TARGET) + 2) - 0x50);
    }

    /** {@code h0_a406(N1)} : le cœur choisit un point au hasard (ou la sortie s'il meurt) et y va. */
    void bossCoreMove(int obj) {
        m.w(h0 + unmapped(0, 0xa6c4), (short) (random(0xf0) + 0x28 + scrollX()));
        m.w(h0 + unmapped(0, 0xa6c6), (short) (random(0xb0) + 0x28));
        if (m.w(h0 + unmapped(0, BOSS_DYING)) != 0) {
            m.w(obj + 0x32, scrollX());
            m.w(obj + 0x32, m.w(obj + 0x32) + 0x104);
            m.w(obj + 0x34, 0x80);
            m.l(obj, h0 + 0x5ac0);
            m.l(obj + 0x4a, h0 + unmapped(0, 0xa58c));
            m.l(obj + 0x3a, h0 + unmapped(0, 0xa504));
            m.w(obj + 0x36, 3);
            m.w(obj + 0x38, 3);
        } else {
            m.w(obj + 0x32, m.w(h0 + unmapped(0, 0xa6c4)));
            m.w(obj + 0x34, m.w(h0 + unmapped(0, 0xa6c6)));
            m.l(obj, h0 + 0x5ac0);
            m.l(obj + 0x4a, h0 + unmapped(0, 0xa58c));
            m.l(obj + 0x3a, h0 + unmapped(0, 0xa406));
            int first = random(2), second = random(2);
            int core = m.l(h0 + unmapped(0, BOSS_CORE));
            m.w(core + 0x36, second + 2);
            m.w(core + 0x38, first + 2);
        }
        show(obj);
        bossTargetFrom(obj);
    }

    /** {@code h0_a504(N1)} : le cœur sort ; quand les parties sont recollées, tout le boss coule. */
    void bossCoreLeave(int obj) {
        m.w(obj + 0x32, m.w(obj + 0x32) + 1);
        if (m.l(m.l(h0 + unmapped(0, BOSS_TOP))) != h0 + unmapped(0, 0xa2d2)) {
            show(obj);
            bossTargetFrom(obj);
            return;
        }
        show(obj);
        m.l(h0 + unmapped(0, BOSS_TARGET), m.l(obj + 0x1a));
        int[][] parts = {{BOSS_TOP, 3}, {BOSS_CORE, 2}, {BOSS_BOTTOM, 1}};
        for (int[] p : parts) {
            int a1 = m.l(h0 + p[0]);
            m.w(a1 + 0x14, p[1]);
            m.l(a1, h0 + unmapped(0, 0xa652));
        }
    }

    /** {@code h0_a58c(N1)} : pendant ses déplacements, le cœur fixe la cible des parties et tire. */
    void bossCoreFire(int obj) {
        bossTargetFrom(obj);
        bossFireTimer(obj, 0x20);
        if (m.w(h0 + unmapped(0, BOSS_DYING)) == 0) return;
        int core = m.l(h0 + unmapped(0, BOSS_CORE));
        m.w(core + 0x32, m.w(core + 0x32) + 1);
    }

    /** {@code h0_a652(N1)} : le boss coule. */
    void sinkBossPart(int obj) {
        m.l(m.l(h0 + unmapped(0, BOSS_CORE)) + 0x4a, 0);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_beac} : tir du boss ; disparaît au bord gauche. */
    void bossShot(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (scrollX() - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_598c} : tir ennemi visé : vitesse = écart au vaisseau (+$10, +$a) divisé par
     * $58/v en x et $50/v en y (v = {@code h0_589e}), doublée ; jamais nulle ; son $1a.
     */
    void aimShot(int obj) {
        int v = m.l(h0 + 0x589e);
        int d4 = divu(0x58, v), d5 = divu(0x50, v);
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0x10a90);
        m.w(obj + 0x4e, 2);
        int d2 = (m.uw(h0 + 0x600) + 0x10) & 0xffff, d3 = (m.uw(h0 + 0x604) + 0xa) & 0xffff;
        int d0 = m.uw(obj + 0x1a), d1 = m.uw(obj + 0x1c);
        boolean negX = false, negY = false;
        if ((short) (d2 - d0) < 0) { int t = d0; d0 = d2; d2 = t; negX = true; }
        if ((short) (d3 - d1) < 0) { int t = d1; d1 = d3; d3 = t; negY = true; }
        d2 = (d2 & 0xffff0000) | ((d2 - d0) & 0xffff);
        d2 = divu(d2, d4);
        d3 = (d3 & 0xffff0000) | ((d3 - d1) & 0xffff);
        d3 = divu(d3, d5);
        short x = (short) (d2 + d2), y = (short) (d3 + d3);
        if (x == 0 && y == 0) { x += 2; y += 2; }
        if (negX) x = (short) -x;
        if (negY) y = (short) -y;
        m.w(obj + 0x12, x);
        m.w(obj + 0x14, y);
        sound(0x1a, 1);
    }

    /** {@code divu.w} : dividende 32 bits / mot non signé → reste:quotient ; débordement = inchangé. */
    static int divu(int dividend, int divisor) {
        int d = divisor & 0xffff;
        if (d == 0) throw new ArithmeticException("divu par zéro");
        long q = Integer.toUnsignedLong(dividend) / d, r = Integer.toUnsignedLong(dividend) % d;
        if (q > 0xffff) return dividend;
        return (int) ((r << 16) | q);
    }

    // ------------------------------------------------------------------ bruitages

    /** état des 4 voies ({@code h0_28e2}, $14 octets par voie) ; table des sons ($12 octets) */
    static final int VOICES = 0x28e2, SOUNDS = 0x32de;

    /**
     * {@code h0_25a2} (via {@code h0_aa0}) : bruitage {@code n} sur la voie {@code voice} (0-3).
     * Les sons $1b-$2e sont des voix digitalisées, jouées en flux sur la voie 2 (pas encore traduit).
     */
    void sound(int n, int voice) {
        n = (short) n;
        voice = (short) voice;
        if (m.w(h0 + 0xf0) != 2) return;
        if (voice == 0 && m.w(h0 + 0xa90) != 0) voice = 1;
        if (m.w(h0 + 0x192) == 0) return;
        if (m.w(h0 + 0x24d6) != 0 && voice == 2) return;
        boolean speech = (short) (n - 0x2e) < 0 && n >= 0x1b;
        if (speech) {                                                    // h0_25ce : voix, toujours sur la voie 2
            m.w(h0 + 0x24d6, 1);
            m.b(h0 + 0x25a0, 0xff);
            voice = 2;
        } else {
            if (voice == 2 && m.l(h0 + 0x37e0) != 0) return;
            m.w(h0 + 0x25a0, 0);
        }
        play(n, voice);
    }

    /** {@code h0_25f8} : joue le son {@code n} (numéro, ou adresse d'un descripteur au-delà de $c8) sur la voie. */
    void play(int n, int voice) {
        stopVoice(voice);
        if (n > 0xc8) throw new Untranslated("h0_258a (son décrit par pointeur)");
        int a0 = h0 + SOUNDS + (n & 0xffff) * 0x12;
        m.custom(0x9a, 0x4000);                                          // h0_20ba : courte attente,
        m.custom(0x9a, 0xc000);                                          // interruptions coupées
        int s = h0 + VOICES + voice * 0x14;
        switch (voice) {
            case 0 -> {
                m.custom(0x96, 1);
                m.custom(0xa0, m.l(a0) >>> 16); m.custom(0xa2, m.l(a0));
                m.custom(0xa4, m.w(a0 + 4)); m.custom(0xa8, m.w(a0 + 6)); m.custom(0xa6, m.w(a0 + 8));
            }
            case 1 -> {
                m.custom(0x96, 2);
                m.custom(0xb0, m.l(a0) >>> 16); m.custom(0xb2, m.l(a0));
                m.custom(0xb4, m.w(a0 + 4)); m.custom(0xb8, m.w(a0 + 6)); m.custom(0xb6, m.w(a0 + 8));
            }
            case 2 -> {
                m.custom(0x96, 4);
                if (m.w(h0 + 0x25a0) != 0) startSpeech(m.l(a0), m.uw(a0 + 4) * 2);
                else { m.custom(0xc0, m.l(a0) >>> 16); m.custom(0xc2, m.l(a0)); m.custom(0xc4, m.w(a0 + 4)); }
                m.custom(0xc8, m.w(a0 + 6)); m.custom(0xc6, m.w(a0 + 8));
            }
            default -> {
                m.custom(0x96, 8);
                m.custom(0xd0, m.l(a0) >>> 16); m.custom(0xd2, m.l(a0));
                m.custom(0xd4, m.w(a0 + 4)); m.custom(0xd6, m.w(a0 + 8)); m.custom(0xd8, m.w(a0 + 6));
            }
        }
        m.b(s, 1);
        m.b(s + 1, m.w(a0 + 0xa));
        m.w(s + 0xa, m.w(a0 + 6));
        m.w(s + 8, m.w(a0 + 8));
        m.w(s + 0xc, m.w(a0 + 0xc));
        m.l(s + 2, m.l(a0 + 0xe));
        byte f = (byte) m.u8(a0 + 0xf), g = (byte) m.u8(a0 + 0x11);
        m.b(s + 7, f > 0 ? f : -f);
        m.b(s + 6, g > 0 ? g : -g);
        int k = Math.min(voice, 3);
        m.custom(0x96, 0x8200 | 1 << k);
        if (voice == 2 && m.w(h0 + 0x25a0) != 0) { m.custom(0x9c, 0x200); m.custom(0x9a, 0x8200); }
        m.w(h0 + 0x24ce + 2 * k, 1);
    }

    /**
     * {@code h0_22d2} : voix digitalisée de {@code length} octets : recopiée en mémoire son
     * ({@code h3_0}) par blocs de 32 octets ; au-delà de $200 octets, seuls les $100 premiers le sont et
     * la suite est envoyée par l'interruption audio ({@code h0_24c0}-{@code h0_24c6}).
     */
    void startSpeech(int sample, int length) {
        m.custom(0x96, 4);
        m.custom(0x9a, 0x200);
        m.custom(0x9c, 0x200);
        int dst = h3;
        if (length > 0x200) {
            m.w(h0 + 0x24c0, 0);
            m.l(h0 + 0x24c2, length - 0x100);
            m.l(h0 + 0x24c6, sample + 0x100);
            for (int i = 0; i < 0x100; i += 4) m.l(dst + i, m.l(sample + i));
            m.custom(0xc0, dst >>> 16); m.custom(0xc2, dst);
            m.custom(0xc4, 0x80);
            m.custom(0x96, 0x8004);
            m.custom(0x9c, 0x200);
            m.custom(0x9a, 0x8200);
            return;
        }
        short left = (short) length;
        for (int chunk = 0; chunk < 16; chunk++) {                       // 16 blocs déroulés au plus
            for (int i = 0; i < 32; i += 4) m.l(dst + chunk * 32 + i, m.l(sample + chunk * 32 + i));
            if (chunk == 15) break;
            left -= 32;
            if (left <= 0) break;
        }
        int words = (length & 0xffff) >>> 1;
        m.custom(0xc0, dst >>> 16); m.custom(0xc2, dst);
        m.custom(0xc4, words);
        m.custom(0x9c, 0x200);
        m.custom(0x9a, 0x8200);
        m.custom(0x96, 0x8004);
        m.l(h0 + 0x24c2, -1);
    }

    /** {@code h0_2aa6} : coupe la voie (état remis à zéro, DMA coupé). */
    void stopVoice(int voice) {
        int a0 = h0 + VOICES + (voice & 0xffff) * 0x14;
        if (m.l(a0 + 0x10) != 0) {
            int a1 = m.l(a0 + 0x10);
            while (m.w(a1) != -1) a1 += 6;
            m.w(a1 + 2, m.w(a1 + 4));
            m.l(a0 + 0x10, 0);
        }
        m.b(a0, 0);
        m.w(a0 + 0xe, 0);
        int k = voice == 0 ? 0 : (byte) voice == 1 ? 1 : (byte) voice == 2 ? 2 : 3;
        m.w(h0 + 0x24ce + 2 * k, 0);
        m.custom(0x96, 1 << k);
    }

    // ------------------------------------------------------------------ carte : colonne, apparitions

    /**
     * {@code h0_6144} (interruption Copper, une fois par trame) : tous les 32 pas, une nouvelle colonne
     * de la carte ; une case par pas (rangées 1-20) : ses 5 plans sont recopiés dans les trois écrans
     * ({@code h3_1fc22}), puis son code d'apparition (6 bits hauts) part au répartiteur.
     * Renvoie vrai si la traduction a été jusqu'au bout.
     */
    public boolean column() {
        try {
            columnStep();
            return true;
        } catch (Untranslated u) {
            untranslated = u.getMessage();
            return false;
        }
    }

    /**
     * {@code h0_6144} : une case de la colonne entrante par trame : recopiée dans les trois écrans
     * (5 plans), son plan de collision dans {@code h1_2800} ($2e octets par ligne), puis le code
     * d'apparition de la case.
     */
    private void columnStep() {
        if (m.w(h0 + 0x1a8) == 0) return;
        m.w(h0 + 0x6426, m.w(h0 + 0x6426) + 1);
        if (m.uw(h0 + 0x6426) > 0x14) {
            if (m.w(h0 + 0x6426) != 0x20) return;
            m.w(h0 + 0x6426, 0);
            m.l(h0 + 0x642e, 0);
            m.l(h0 + 0x6432, 0);
            m.l(h0 + 0x6436, m.l(h0 + 0x6436) + 2);
            return;
        }
        int a0 = m.l(h0 + 0x642a) + m.l(h0 + 0x6432) + m.l(h0 + 0x6436);
        m.w(h0 + 0x1b8, m.uw(h0 + 0x6426) << 4);
        m.w(h0 + 0x1b6, scrollX() + 0x160);
        int word = m.uw(a0);
        int tile = word & 0x3ff;
        m.l(h0 + 0x6d4c, a0);
        int d0 = m.l(h0 + 0x642e) + m.l(h0 + 0x6436);
        m.l(h0 + 0x633c, d0);
        int a1 = h3 + 0x1fc22 + d0;
        m.l(h0 + 0x642e, m.l(h0 + 0x642e) + 0x2e0);
        m.l(h0 + 0x6432, m.l(h0 + 0x6432) + 0x578);
        int src = m.l(h1 + (short) (tile * 4));
        m.l(h0 + 0x6338, src);
        m.l(h0 + 0x6d50, a1);
        for (int copy = 0; copy < 3; copy++) {                         // trois écrans
            for (int plane = 0; plane < 5; plane++) {
                for (int row = 0; row < 16; row++) m.w(a1 + row * 0x2e, m.w(src + row * 0x28));
                a1 += 0x3980;
                src += 0x5000;
            }
            src -= 0x19000;
        }
        int s2 = m.l(h0 + 0x6338) + 0x19000, c = h1 + 0x2800 + m.l(h0 + 0x633c);
        for (int row = 0; row < 16; row++) m.w(c + row * 0x2e, m.w(s2 + row * 0x28));
        if (m.w(h0 + 0x198) == 0) return;
        int code = word >>> 10;
        if (code != 0) m.l(h0 + 0x4f7e, 0);
        spawn(code);
    }

    /** {@code h0_643e} : répartiteur des codes d'apparition de la carte du niveau 2 (64 entrées). */
    void spawn(int code) {
        switch (code) {
            case 1 -> { m.w(h0 + MAX_OBJECTS, 3); m.w(h0 + 0x6540, ~m.w(h0 + 0x6540)); create(spawnX(), spawnY(), h0 + (m.w(h0 + 0x6540) != 0 ? 0x70b4 : 0x7042), 0); }
            case 2 -> column2();
            case 3 -> { m.w(h0 + MAX_OBJECTS, 0x10); create(m.w(h0 + 0x668e), 0xce, h0 + 0x7198, 0); }
            case 4 -> m.w(h0 + 0x668e, spawnX() + 0x90);
            case 5 -> { m.w(h0 + MAX_OBJECTS, 0x10); create((short) (spawnX() - 0x20), spawnY(), h0 + 0x720a, 0); }
            case 6 -> snake();
            case 7 -> { m.w(h0 + MAX_OBJECTS, 8); create((short) (spawnX() - 8), (short) (spawnY() - 6), h0 + 0x7528, 0); }
            case 8 -> { threeAt(0x760c, 0x767e, 0x76f0); m.l(h0 + 0x92ae, h0 + 0x92b2); }
            case 9 -> m.w(h0 + 0x6878, spawnX() + 0xc0);
            case 10 -> { m.w(h0 + MAX_OBJECTS, 8); create(m.w(h0 + 0x68b2), 0xe4, h0 + 0x78b8, 0); }
            case 11 -> m.w(h0 + 0x68b2, spawnX() + 0x60);
            case 12 -> { m.w(h0 + MAX_OBJECTS, 0x10); create(spawnX(), spawnY(), h0 + 0x792a, 0); }
            case 13 -> { m.w(h0 + MAX_OBJECTS, 8); create((short) (spawnX() - 0x1b0), spawnY(), h0 + 0x799c, 0); }
            case 14 -> { if (m.w(h0 + 0xa90) != 0) return; m.w(h0 + MAX_OBJECTS, 0xb); create(spawnX(), spawnY(), h0 + 0x7b64, 0); }
            case 15 -> create(spawnX(), spawnY(), h0 + 0x7bd6, 0);
            case 16 -> { m.w(h0 + 0x6a66, spawnX() + 0xa0); m.w(h0 + 0x6a68, spawnY()); }
            case 17 -> { m.w(h0 + MAX_OBJECTS, 0xd); create(m.w(h0 + 0x6a66), m.w(h0 + 0x6a68), h0 + 0x7c48, 0); }
            case 18 -> { m.w(h0 + 0x69a2, spawnX()); m.w(h0 + 0x69a4, spawnY()); m.w(h0 + 0x69a2, m.w(h0 + 0x69a2) - 4); m.w(h0 + 0x69a4, m.w(h0 + 0x69a4) - 5); }
            case 19 -> threeSparks();
            case 20 -> craneArrives();
            case 21 -> { short d0 = (short) (spawnX() - 0x32); m.w(h0 + 0x6b6c, d0); m.w(h0 + 0xa730, d0 + 0x5c); m.w(h0 + 0xa732, 0xdc); }
            case 22 -> { m.w(h0 + 0x6bd6, 0); m.w(h0 + MAX_OBJECTS, 0xd); create(spawnX(), spawnY(), h0 + 0x7fd8, 0); }
            case 23 -> { if (enemiesRemain()) return; m.w(h0 + 0x6bd6, 0); m.w(h0 + MAX_OBJECTS, 0xd); create(spawnX(), spawnY(), h0 + 0x7fd8, 0); }
            case 24 -> threeAt(0x7762, 0x77d4, 0x7846);
            case 25 -> { m.w(h0 + MAX_OBJECTS, 8); create(spawnX(), spawnY(), h0 + 0x80bc, 0); create(spawnX(), spawnY(), h0 + 0x812e, 0); }
            case 26 -> killAll();
            case 27 -> bossArrives2();
            case 28 -> { m.l(h0 + 0xbf32, m.l(h0 + 0x6d4c)); m.l(h0 + 0xbf2e, m.l(h0 + 0x6d50)); }
            case 36 -> { if (m.w(h0 + 0xa72a) != 0) return; m.w(h0 + MAX_OBJECTS, 0xb); create(spawnX(), spawnY(), h0 + 0x7b64, 0); }
            case 37 -> m.w(h0 + 0x6bd6, 1);
            case 38 -> geyser();
            case 39 -> { m.w(h0 + 0x577e, -1); nextWave(); }
            case 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> { m.w(h0 + 0x577e, code - 37); nextWave(); }
            case 54 -> sound(0x2c, 2);
            case 55 -> sound(0x28, 2);
            case 56, 58 -> m.w(h0 + 0x6ea4, 1);
            case 57 -> weaponVoice();
            case 59 -> m.w(h0 + 0x1fa, 0);
            case 60 -> { m.w(h0 + 0x67c, m.w(h0 + 0x1b2) - 0x190); m.l(h0 + 0x58a2, 0); }
            case 61 -> toggleAlt();
            case 62 -> { if (m.w(h0 + 0xa72a) != 0) m.w(h0 + 0x1a8, 0); }
            case 63 -> m.w(h0 + 0x1a8, 0);
            case 0, 29, 30, 31, 32, 33, 34, 35 -> { }                      // rts
            default -> throw new Untranslated("code d'apparition " + code + " (niveau 2)");
        }
    }

    /** {@code h0_6eca} : bascule {@code h0_2de(N1)} (variante des ennemis). */
    void toggleAlt() {
        m.w(h0 + 0x1ea, ~m.w(h0 + 0x1ea));
    }

    /** {@code h0_6542}… : définition suivante d'une liste circulaire de définitions (−1 = reboucler). */
    private void createFromList(int max, short x, short y, int cursor, int first) {
        if (max >= 0) m.w(h0 + MAX_OBJECTS, max);
        m.l(h0 + cursor, m.l(h0 + cursor) + 4);
        int a0 = m.l(h0 + cursor);
        if (m.l(a0) < 0) { a0 = h0 + first; m.l(h0 + cursor, a0); }
        create(x, y, m.l(a0), 0);
    }

    /** {@code h0_4f82} : reste-t-il un ennemi actif (état &lt; 1) dans les 15 premiers emplacements ? */
    boolean enemiesRemain() {
        for (int i = 0; i < 15; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0 && (short) (m.w(obj + 0x4e) - 1) < 0) return true;
        }
        return false;
    }

    /** {@code h0_68b4} : arrivée du boss (trois parties), une seule fois, quand l'écran est vide. */
    void bossArrives() {
        if (m.w(h0 + unmapped(0, 0x64f4)) != 0) return;
        if (enemiesRemain()) return;
        m.w(h0 + MAX_OBJECTS, 0xa);
        m.w(h0 + unmapped(0, 0x64f4), 1);
        m.w(h0 + unmapped(0, 0x64f0), m.w(h0 + 0x1b6));
        m.w(h0 + unmapped(0, 0x64f2), m.w(h0 + 0x1b8));
        for (int i = 0; i < 3; i++) {
            short x = m.w(h0 + unmapped(0, 0x64f0)), y = (short) (m.w(h0 + unmapped(0, 0x64f2)) + 0x50);
            int def = m.l(h0 + unmapped(0, BOSS_TOP)) == 0 ? 0x7766 : m.l(h0 + unmapped(0, BOSS_CORE)) == 0 ? 0x77d8 : 0x784a;
            int obj = create(x, y, h0 + def, 0);
            int slot = m.l(h0 + unmapped(0, BOSS_TOP)) == 0 ? BOSS_TOP : m.l(h0 + unmapped(0, BOSS_CORE)) == 0 ? BOSS_CORE : BOSS_BOTTOM;
            m.l(h0 + slot, obj < 0 ? m.l(h0 + slot) : obj);
            if (obj < 0) throw new Untranslated("h0_6474 (partie du boss non créée)");
        }
    }

    /**
     * {@code h0_6a40} : colonne de cinq tourelles ({@code $7b68}, {@code $7bda}, {@code $7c4c}…) espacées
     * de $30, en haut ou décalée une fois sur deux ; chacune reçoit un sens (+$48 = 2, 1, 0, −1, −2).
     */
    void column17(short x) {
        m.w(h0 + MAX_OBJECTS, 0xa);
        short y = 0x18;
        m.w(h0 + unmapped(0, 0x66a0), ~m.w(h0 + unmapped(0, 0x66a0)));
        if (m.w(h0 + unmapped(0, 0x66a0)) != 0) y += 0x30;
        int[] defs = {0x7b68, 0x7bda, 0x7c4c, 0x7bda, 0x7b68};
        int[] dirs = {2, 1, 0, -1, -2};
        for (int i = 0; i < 5; i++) {
            int obj = create(x, y, h0 + defs[i], 0);
            if (obj >= 0) m.w(obj + 0x48, dirs[i]);
            y += 0x30;
        }
    }

    /**
     * {@code h0_6c9a} / {@code h0_6b6e} : vague de cinq ennemis ; le premier n'apparaît que sur la
     * rangée 1 et avec moins de 6 objets ; décalage vertical commun au hasard (−$40..$40).
     */
    void wave(short x, short y, int def, boolean counted) {
        if (m.w(h0 + 0xa90) == 0) {
            if (m.w(h0 + 0x1b8) != 0x10) return;
            if ((short) (m.w(h0 + OBJECT_COUNT) - 6) >= 0) return;
            if (counted) nextWave();
            m.w(h0 + unmapped(0, 0x999c), (short) (random(0x80) - 0x40));
        }
        m.w(h0 + 0xa90, m.w(h0 + 0xa90) + 1);
        if ((short) (m.w(h0 + 0xa90) - 5) >= 0) m.w(h0 + 0xa90, 0);
        m.w(h0 + MAX_OBJECTS, 0xa);
        create(m.w(h0 + 0x1b6), m.w(h0 + 0x1b8), h0 + def, 0);
    }

    /** {@code h0_57c2} : nouvelle vague : compteur suivant ({@code h0_5178}), initialisé à {@code h0_577e}. */
    void nextWave() {
        m.l(h0 + 0x5178, m.l(h0 + 0x5178) + 2);
        int a0 = m.l(h0 + 0x5178);
        if (m.w(a0) == (short) 0xfffe) { a0 = h0 + 0x5780; m.l(h0 + 0x5178, a0); }
        m.w(a0, m.w(h0 + 0x577e));
    }

    /** {@code h0_419a} : annonce vocale de l'arme du joueur 1 quand elle change. */
    void weaponVoice() {
        int p = h0 + 0x600;
        int d0 = m.w(p + 0x30);
        if (d0 == 0) return;
        int idx = (short) (d0 - 1);
        int a1 = h0 + 0x800 + 2 * idx;
        int a2 = m.l(h0 + 0x41f2 + 4 * idx);
        if (m.w(a2) == m.w(a1)) return;
        int a6 = m.l(h0 + 0x4240 + 4 * idx);
        if (m.w(m.l(h0 + 0x4218 + 4 * idx)) != 0) a6 += 0x120;
        speak(a6);
    }

    /** {@code h0_3764} : met une annonce vocale en file. */
    void speak(int a6) {
        if (m.w(h0 + 0x24d6) != 0) return;
        m.w(h0 + 0x3808, 1);
        m.l(h0 + 0x380a, 0);
        m.l(h0 + 0x37e4, a6);
        m.l(h0 + 0x37e0, 0);
    }

    /** {@code h0_6bd8} : fin du niveau (quand l'écran est vide) : arrivée de l'objet de fin {@code $7364}. */
    void levelEnd(short x, short y) {
        if (enemiesRemain()) return;
        m.w(h0 + 0x3134, 3);
        m.b(h0 + 0x3136, 0);
        m.w(h0 + 0xe3c, 0);
        toggleCopperPart();
        m.l(h0 + 0x58a2, 2);
        m.l(h0 + 0x1f6, h0 + 0xcd12);
        m.w(h0 + 0x6ea4, 1);
        m.w(h0 + 0x658, 0);
        m.w(h0 + 0x656, 0);
        m.w(h0 + MAX_OBJECTS, 2);
        create((short) (m.w(h0 + 0x1b6) + 0x40), m.w(h0 + 0x1b8), h0 + 0x720a, 0);
    }

    /** {@code h0_dfa} : bascule une partie de la liste Copper ({@code h0_e3c}, {@code h0_1c4}). */
    void toggleCopperPart() {
        m.w(h0 + 0xe3c, ~m.w(h0 + 0xe3c));
        if (m.w(h0 + 0xe3c) != 0) {
            m.w(h0 + 0x1c4, -1);
            m.l(h2 + 0x27aee, -2);
        } else {
            m.w(h0 + 0x1c4, 0);
            m.l(h2 + 0x27ae6, 0x980000);
            m.l(h2 + 0x27aea, 0x980000);
            m.l(h2 + 0x27aee, 0x980000);
        }
        copperCopy();
    }

    // ------------------------------------------------------------------ objets

    /**
     * {@code h0_5918} : tir ennemi en ligne droite ; disparaît en sortant de l'écran (x hors de
     * [défilement, défilement + $160[, y hors de [0, $140[).
     */
    void enemyShot(int obj) {
        short d7 = (short) scrollX();
        short x = m.w(obj + 0x1a);
        if ((short) (d7 - x) >= 0) { removeKeepCount(obj); return; }
        d7 += 0x160;
        if ((short) (d7 - x) < 0) { removeKeepCount(obj); return; }
        short y = m.w(obj + 0x1c);
        if (y < 0 || (short) (y - 0x140) >= 0) { removeKeepCount(obj); return; }
        m.w(obj + 0x1a, x + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        m.l(m.l(obj + 0x1e), m.l(obj + 0x1a));
        if (sceneryUnder(obj)) removeKeepCount(obj);
    }

    /** {@code h0_5a64} : retire l'objet sans changer le compte des objets actifs. */
    void removeKeepCount(int obj) {
        short count = m.w(h0 + OBJECT_COUNT);
        remove(obj);
        m.w(h0 + OBJECT_COUNT, count);
    }

    /** {@code h0_5104} : retire l'objet (libère son emplacement et son entrée d'affichage). */
    void remove(int obj) {
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.l(obj + 0x50, 0);
        m.l(obj + 0x2e, 0);
        m.l(obj + 0x2a, 0);
        m.l(obj + 0x3a, 0);
        int slot = m.l(obj + 0x26);
        m.l(obj + 0x26, 0);
        m.l(slot, 0);
        int display = m.l(obj + 0x22);
        m.l(display, m.l(obj + 0x1e));
        short n = (short) (m.w(h0 + OBJECT_COUNT) - 1);
        m.w(h0 + OBJECT_COUNT, n);
        if (n < 0) m.w(h0 + OBJECT_COUNT, 0);
    }

    /**
     * Adresse du niveau 1 sans équivalent connu au niveau 2 (code propre au niveau 1, recopié par
     * l'outil de portage) : la branche n'est pas encore traduite pour ce niveau.
     */
    static int unmapped(int hunk, int address) {
        throw new Untranslated(String.format("h%d_%x du niveau 1 (sans équivalent)", hunk, address));
    }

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
}
