package px.engine.l1;

import px.engine.Mem;

/**
 * Niveau 1 : routines du code d'origine traduites en Java, sur la mémoire {@link Mem} disposée comme
 * l'original. Les noms {@code hN_xxxx} des commentaires sont ceux des listings de
 * {@code gradle coverage} (hunk N, décalage xxxx) ; chaque routine est vérifiée par le test de
 * parité qui la compare, appel par appel, au code d'origine.
 *
 * <p>Objets (ennemis, tirs ennemis, explosions…) : 16 emplacements ({@code h0_4fec}, pointeurs vers
 * des structures de {@code $58} octets en {@code h0_502c}). Champs connus :
 * <pre>
 *   +$00 routine courante      +$10 vie            +$12/$14 vitesse x/y (mots)
 *   +$1a x   +$1c y            +$1e entrée d'affichage (on y recopie x,y)
 *   +$22 emplacement de l'entrée d'affichage       +$26 emplacement dans h0_4fec
 *   +$4e état (−1 = libre)
 * </pre>
 */
public final class Level1 extends px.engine.LevelCode {

    final Mem m;
    /** adresses de chargement des hunks (comme le chargeur d'origine) */
    final int h0, h1, h2, h3;

    public Level1(Mem m, int[] base) {
        this.m = m;
        this.h0 = base[0];
        this.h1 = base[1];
        this.h2 = base[2];
        this.h3 = base[3];
    }

    // ------------------------------------------------------------------ variables globales (hunk 0)

    int scrollX() { return m.w(h0 + 0x2a4); }

    /** {@code h0_4fea} : nombre d'objets actifs */
    static final int OBJECT_COUNT = 0x4fea;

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
                case 0x5786 -> enemyShot(obj);
                case 0x861e -> driftLeft(obj);
                case 0x8bd4 -> straight(obj);
                case 0x9dc4 -> { enemyFire(obj, 8, 4, 0x258, 1); waveY(obj); }
                case 0x9dd8 -> waveY(obj);
                case 0x9e5a -> { enemyFire(obj, 8, 4, 0xc8, 1); flyLeft(obj); }
                case 0x999e -> pathFiring(obj, 0);
                case 0x979c -> pathFiring(obj, -0x50);
                case 0x5c4e -> explosion(obj);
                case 0x4bd4 -> pod(obj);
                case 0x5904 -> homeXThenY(obj);
                case 0x59ba -> homeX(obj);
                case 0x5a10 -> homeY(obj);
                case 0xa096 -> fall(obj);
                case 0xa652 -> sinkBossPart(obj);
                case 0xa69a -> bossShot(obj);
                case 0x9fee -> carrier(obj);
                case 0x8a2c -> chaser(obj);
                case 0xa194 -> bossRise(obj);
                case 0xa2d2 -> followCore(obj, -0x50);
                case 0xa2f0 -> followCore(obj, 0x50);
                case 0xa1dc -> bossPart(obj);
                case 0xa30e -> bossWait(obj);
                case 0xa406 -> bossCoreMove(obj);
                case 0xa504 -> bossCoreLeave(obj);
                case 0x9cf8 -> bouncer(obj);
                case 0x9cac -> scrollAway(obj, 0x30);
                case 0x84cc -> debris(obj);
                case 0x810a -> wreck(obj);
                case 0x9a18 -> gunshipArrive(obj);
                case 0x9a5c -> gunship(obj);
                case 0x9b3e -> gunshipCharge(obj);
                case 0x5d10 -> shard(obj);
                case 0x1514 -> shipPiece(obj);
                case 0x17c0 -> trail(obj);
                case 0x8ca0 -> swarm(obj);
                case 0x8d16 -> swarmFall(obj);
                case 0x9bca -> gunshipBack(obj);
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
                case 0x4d84 -> objectLoop();
                case 0x5de6 -> scroll();
                case 0x5e82 -> columnStep();
                case 0x4500 -> steer();
                case 0x4640 -> movePlayer();
                case 0x4a70 -> statusBlits();
                case 0xafe -> {
                    int a0 = m.l(h0 + 0x2ea);
                    if (a0 != 0) { m.l(h0 + 0x2ea, 0); call(a0, 0); }
                }
                case 0x4dce -> deferred();
                case 0x94 -> { }                                          // rts (VBL : routine h0_288 vide)
                case 0x12b4 -> { if (m.w(h0 + 0x2dc) != 0) throw new Untranslated("h0_12be (enregistrement de démo)"); }
                case 0x120c -> demoInputs();
                case 0x1328 -> death();
                case 0x1f26 -> demoUpgrade();
                case 0x400a -> cheatKey();
                case 0xc1bc -> sideLasers();
                case 0xc0d0 -> weapons();
                case 0x1e78 -> wiggle();
                case 0x1f02 -> recoil();
                case 0x1f94 -> { if (m.w(h0 + 0x1fa6) != 0) m.w(h0 + 0x1fa6, m.w(h0 + 0x1fa6) - 1); }
                case 0x1fc6 -> weaponPanelDelay();
                case 0x1fde -> speechEnd();
                case 0x3620 -> swapScreens();
                case 0x3736 -> speechQueue();
                case 0x14eda -> stars();
                case 0xede -> scoreDisplay();
                case 0x47b8 -> shipAnimation();
                case 0xb4e2 -> panelBlit();
                case 0xb7d6 -> statusSprites();
                case 0x181c -> collisions();
                case 0x28a8 -> soundUpdate();
                case 0x152ac -> keyboard();
                case 0x15414 -> fadeStep();
                case 0x155e4 -> fadeSmooth();
                case 0x1582c -> fadeOut();
                case 0x2bb8 -> music();
                case 0x2c92 -> musicNotes();
                case 0xd490 -> drawObjects();
                case 0x381a -> activateUpgrade();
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

    /** {@code h0_4d84} : routine de chaque objet, puis marque les entrées d'affichage libres. */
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
     * {@code h0_5de6} : une trame sur deux, le décor avance ({@code h0_2a4}) et le réglage fin
     * (BPLCON1) change ; à chaque trame, pointeurs des 5 plans dans les deux parties de la liste Copper.
     */
    void scroll() {
        m.w(h0 + 0x2b0, ~m.w(h0 + 0x2b0));
        boolean step = m.w(h0 + 0x2b0) != 0;
        if (step && m.w(h0 + 0x29c) != 0) {
            m.w(h0 + 0x2a4, m.w(h0 + 0x2a4) + 1);
            m.w(h0 + 0x2a8, m.w(h0 + 0x2a8) + 1);
        }
        int x = m.uw(h0 + 0x2a4);
        int d0 = m.l(h0 + 0x2b2) + m.l(h0 + 0x2b6) + (x >>> 3);
        int d6 = d0;
        for (int i = 0; i < 5; i++, d0 += 0x3980) {
            m.w(h2 + 0x23aae + 8 * i + 6, d0);
            m.w(h2 + 0x23aae + 8 * i + 2, d0 >>> 16);
        }
        d6 += 0x3028;
        for (int i = 0; i < 5; i++, d6 += 0x3980) {
            m.w(h2 + 0x23dae + 8 * i + 6, d6);
            m.w(h2 + 0x23dae + 8 * i + 2, d6 >>> 16);
        }
        if (!step) return;
        int d2 = ~x & 0xf;
        d2 |= d2 << 4;
        m.w(h2 + 0x23aac, d2);
        m.w(h2 + 0x23d2c, d2);
    }

    /** structure du joueur 1 ; sprite du vaisseau (deux moitiés de 16 pixels) */
    static final int PLAYER = 0x6f4, SHIP_SPRITE = 0x14d88, SHIP_SPRITE2 = 0x14da4;

    /**
     * {@code h0_4500} (VBL) : la manette (ou la démo) accélère le vaisseau, sinon il freine ; une fois
     * toutes les reload + 1 trames ; vitesse bornée. Voir {@link px.engine.PlayerMotion#steer}.
     */
    void steer() {
        if (m.w(h0 + 0x29e) == 0) return;
        int p = h0 + PLAYER;
        int joy = m.uw(m.l(p + 8)) & 0x303;
        if (m.l(h0 + 0x2d8) != 0) joy = m.uw(h0 + 0x12ac);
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
            case 0x300 -> { if (m.w(h0 + 0x1f24) == 0) { m.w(vx, m.w(vx) - d1); d3 = true; } }
            case 0x200 -> { m.w(vx, m.w(vx) - d1); m.w(vy, m.w(vy) - d1); }
            default -> { d2 = true; d3 = true; }
        }
        // freinage : h0_45f8 / h0_45c6 / h0_45da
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

    /** {@code h0_4600} : |v| ≤ max (le mot est réécrit quand il atteint la borne). */
    private void clampSpeed(int field, short max) {
        short v = m.w(field);
        if (v < 0) {
            short neg = (short) -max;
            if ((short) (v - neg) < 0) m.w(field, neg);
        } else if ((short) (v - max) >= 0) m.w(field, max);
    }

    /**
     * {@code h0_4640} (interruption Copper) : bouclier, position du vaisseau, butées, décalage vertical
     * du décor (y/6), position dans le monde, mots de contrôle des deux sprites.
     */
    void movePlayer() {
        if (m.w(h0 + 0x75c) == 0 && m.w(h0 + 0x29e) == 0) return;
        shieldTimer();
        int p = h0 + PLAYER, s = h0 + SHIP_SPRITE;
        m.w(s, m.w(s) + m.w(p + 0x18));
        m.w(p + 6, m.w(p + 6) + m.w(p + 0x1c));
        short minY = m.w(h0 + 0x463e);
        if ((short) (minY - m.w(p + 6)) >= 0) m.w(p + 6, minY);
        if ((short) (m.w(p + 6) - 0xf8) >= 0) m.w(p + 6, 0xf8);
        int y = m.uw(p + 6);
        int q = divu(y, 6);
        short d1 = (short) (y + (short) q);
        m.w(p + 4, d1);
        m.l(h0 + 0x2b6, (q & 0xffff) * 0x2e);
        m.w(p, m.w(s));
        m.w(p, m.w(p) + m.w(h0 + 0x2a4));
        m.w(s + 2, m.w(p + 6));
        if (m.w(s + 2) < 0) m.w(s + 2, 0);
        if (m.uw(s + 2) > 0xf9) m.w(s + 2, 0xf9);
        if (m.w(s) < 0) m.w(s, 0);
        if (m.uw(s) > 0x12e) m.w(s, 0x12e);
        m.l(h0 + SHIP_SPRITE2, m.l(s));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        spriteControl(s);
        spriteControl(h0 + SHIP_SPRITE2);
    }

    /** {@code h0_4710} : décompte du bouclier (+$58) ; à 1, il s'éteint ; à $4b, annonce. */
    void shieldTimer() {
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
        if (m.w(h0 + 0x3b8e) == 0) return;
        m.w(h0 + 0x3b8e, 0);
        m.w(h0 + 0x37b4, 0);                                              // h0_36f6 : annonce
        m.l(h0 + 0x37b6, 0);
        m.l(h0 + 0x3790, h0 + 0x3802);
        m.l(h0 + 0x378c, 0);
    }

    /**
     * {@code h0_14c98} : mots de contrôle d'un sprite matériel d'après sa position (+0 x, +2 y,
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
     * {@code h0_4a70} : tremblement du vaisseau touché ({@code h0_754}) et recopie au blitter de la
     * barre d'état (4 blocs de $542 : 21 lignes × 2 mots).
     */
    void statusBlits() {
        m.custom(0x96, 0x8400);
        m.customL(0x64, 0);
        m.customL(0x40, 0x9f00000);
        m.customL(0x44, -1);
        int a0 = m.l(h0 + 0x4b5a);
        if (m.w(h0 + 0x754) != 0) {
            m.w(h0 + 0x6fa, m.w(h0 + 0x6fa) - 2);
            m.w(h0 + 0x4b5e, ~m.w(h0 + 0x4b5e));
            if (m.w(h0 + 0x4b5e) != 0) m.w(h0 + 0x6fa, m.w(h0 + 0x6fa) + 4);
            m.w(h0 + 0x754, 0);
        }
        int a1 = m.l(h0 + 0xb58e) + 0x48;
        for (int k = 0; k < 4; k++) {
            if (k > 0) { a0 += 0x58; a1 += 0xfc; }
            m.customL(0x50, a0);
            m.customL(0x54, a1);
            m.custom(0x58, 0x542);
        }
        m.custom(0x96, 0x400);
    }

    /** {@code h0_1e78} (VBL) : allers-retours rapides gauche-droite de la manette (compteur {@code h0_2c6}). */
    void wiggle() {
        m.l(h0 + 0x2be, m.l(h0 + 0x2be) - 1);
        m.l(h0 + 0x2c2, m.l(h0 + 0x2c2) - 1);
        int d0 = m.uw(m.l(h0 + 0x6fc)) & 0x303;
        if (d0 == 0x103 || d0 == 0x3 || d0 == 0x2) {
            m.l(h0 + 0x2c2, 2);
            if (m.l(h0 + 0x2be) < 0) return;
            m.l(h0 + 0x2c6, m.l(h0 + 0x2c6) + 1);
            m.l(h0 + 0x2c2, -1);
        } else if (d0 == 0x301 || d0 == 0x300 || d0 == 0x200) {
            m.l(h0 + 0x2be, 2);
            if (m.l(h0 + 0x2c2) < 0) return;
            m.l(h0 + 0x2c6, m.l(h0 + 0x2c6) + 1);
            m.l(h0 + 0x2be, -1);
        }
    }

    /** {@code h0_1f02} (VBL) : recul du vaisseau (+2 px par trame pendant {@code h0_1f24} trames). */
    void recoil() {
        if (m.w(h0 + 0x1f24) == 0) return;
        m.w(h0 + 0x1f24, m.w(h0 + 0x1f24) - 1);
        if (m.w(h0 + 0x1f24) == 0) { m.l(h0 + 0xde34, 0); return; }
        m.w(h0 + SHIP_SPRITE, m.w(h0 + SHIP_SPRITE) + 2);
    }

    /** {@code h0_1fc6} (VBL) : affichage différé de l'arme dans le panneau. */
    void weaponPanelDelay() {
        if (m.w(h0 + 0x43a6) == 0) return;
        m.w(h0 + 0x43a6, m.w(h0 + 0x43a6) - 1);
        if (m.w(h0 + 0x43a6) != 0) return;
        weaponPanel();
    }

    /** {@code h0_437a} : image de l'arme du joueur 1 (+$30) dans le panneau : pointeur de plan dans la liste Copper. */
    void weaponPanel() {
        int d0 = (short) ((m.uw(h0 + PLAYER + 0x30) * 0x114) & 0xffff);
        int d1 = h2 + 0x94aa + d0;
        m.w(h2 + 0x23c82 + 6, d1);
        m.w(h2 + 0x23c82 + 2, d1 >>> 16);
        panelD1 = (d1 << 16) | (d1 >>> 16);                              // swap d1
    }

    /** d1 laissé par {@link #weaponPanel} ({@code swap}) */
    private int panelD1;

    /** {@code h0_1fde} (VBL) : fin de voix : 4 trames après, voie 2 rendue aux bruitages. */
    void speechEnd() {
        if (m.w(h0 + 0x2448) == 0) return;
        m.l(h0 + 0x2018, m.l(h0 + 0x2018) + 1);
        if (m.l(h0 + 0x2018) - 4 < 0) return;
        m.w(h0 + 0x37b4, 0);
        m.w(h0 + 0x2448, 0);
        m.l(h0 + 0x2018, 0);
        m.custom(0x9a, 0x200);
    }

    /** {@code h0_3620} (Copper) : écran prêt : bascule du double tampon ({@code h0_2b2}). */
    void swapScreens() {
        if (m.w(h0 + 0x3650) == 0) return;
        m.w(h0 + 0x3650, 0);
        if (m.w(h0 + 0x364e) == 0) return;
        m.w(h0 + 0x364e, 0);
        m.l(h0 + 0x2b2, m.l(h0 + 0xd740));
    }

    /** {@code h0_3736} (VBL) : file des annonces vocales. */
    void speechQueue() {
        if (m.l(h0 + 0x37b6) != 0) m.l(h0 + 0x37b6, m.l(h0 + 0x37b6) - 1);
        if (m.l(h0 + 0x378c) != 0) { m.l(h0 + 0x378c, m.l(h0 + 0x378c) - 1); return; }
        int a0 = m.l(h0 + 0x3790);
        int d0 = m.l(a0);
        if (d0 == 0) { m.w(h0 + 0x37b4, 0); return; }
        m.l(h0 + 0x378c, m.l(a0 + 4));
        m.l(h0 + 0x3790, m.l(h0 + 0x3790) + 8);
        if (m.w(h0 + 0x37b4) != 0) {                                     // h0_2548 : voix forcée sur la voie 2
            m.b(h0 + 0x2512, 0xff);
            play(d0, 2);
        } else {
            sound(d0, 2);
        }
    }

    /** {@code h0_14eda} (Copper) : étoiles du fond : trois plans à vitesses 1/2, 1/2 et 2 (sprites). */
    void stars() {
        int a0 = h2 + 0x22065;
        int n = (m.l(h0 + 0x14e32) & 0xffff) + 1;
        m.w(h0 + 0x14e36, ~m.w(h0 + 0x14e36));
        boolean all = m.w(h0 + 0x14e36) != 0;
        for (int i = 0; i < n; i++, a0 += 0x18) {
            if (all) m.b(a0, m.u8(a0) - 1);
            m.b(a0 + 8, m.u8(a0 + 8) - 1);
            m.b(a0 + 0x10, m.u8(a0 + 0x10) - 2);
        }
    }

    /**
     * {@code h0_ede} : score à l'écran, un chiffre par trame de la boucle principale : pas 1-6 les
     * chiffres ({@code h0_ff2}), pas 7 les vies ({@code h0_76c}), pas 8 nouveau calcul des chiffres.
     */
    void scoreDisplay() {
        scoreDisplay(true);
    }

    /** @param playerPanel chiffres dans le panneau du joueur courant ({@code h0_768}) ; faux : celui du joueur 1 */
    void scoreDisplay(boolean playerPanel) {
        m.w(h0 + 0xff0, m.w(h0 + 0xff0) + 1);
        short step = m.w(h0 + 0xff0);
        int a0, a1;
        if (step == 8) {
            m.w(h0 + 0xff0, 0);
            m.l(h0 + 0x10cc, 0);
            m.l(h0 + 0x10d0, 0);
            int d0 = m.l(h0 + 0x764);
            if (Integer.compareUnsigned(d0, 999999) >= 0) d0 = 999999;
            toDecimal(d0);
            m.l(h0 + 0xff2, 0x30303030);
            m.w(h0 + 0xff6, 0x3030);
            int src = h0 + 0x10d2, dst = h0 + 0xff8;
            for (int i = 0; i < 6; i++) {
                int c = m.u8(--src);
                if (c != 0) m.b(--dst, c);
            }
            return;
        }
        if (step == 7) {
            a0 = h0 + 0x2943c + m.w(h0 + 0x76c);
            a1 = h2 + 0x12b1;
            if (m.w(h0 + 0x768) == 2) a1 += 0x1a;
        } else {
            int digit = (short) (m.u8(h0 + 0xff2 + (short) (step - 1)) - 0x30);
            a0 = h0 + 0x2943c + digit;
            a1 = h2 + 0x12b3;
            if (playerPanel && m.w(h0 + 0x768) == 2) a1 += 0x1a;
            a1 += (short) (step - 1);
        }
        for (int k = 0; k < 8; k++) m.b(a1 + k * 0x28, m.u8(a0 + k * 0xa));
    }

    /** {@code h0_1002} : nombre en chiffres ASCII ({@code h0_10cc}), sans zéros de tête. */
    void toDecimal(int d0) {
        int a0 = h0 + 0x10cc, a1 = h0 + 0x10a0;
        if (Integer.compareUnsigned(d0, 0x3b9ac9ff) > 0) {
            m.l(a0, 0x39393939);
            m.l(a0 + 4, 0x39393939);
            m.b(a0 + 8, 0x39);
            a0 += 9;
        } else {
            m.l(h0 + 0x10c8, 0);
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
                if (m.u8(h0 + 0x10c8) != 0 || (d2 & 0xff) != 0x30) {
                    m.b(a0++, d2);
                    m.b(h0 + 0x10c8, 1);
                }
                d2 = 0x30;
            }
        }
        while (m.u8(a0) != 0) m.b(a0++, 0);
    }

    /** {@code h0_47b8} : animation du vaisseau selon sa vitesse verticale (droit, montée, descente). */
    void shipAnimation() {
        shipAnimStep();
        int p = h0 + PLAYER;
        short vy = m.w(p + 0x1c);
        int a0 = h0 + (vy == 0 ? 0x48c8 : vy < 0 ? 0x4878 : 0x48a0);
        int a6 = m.l(a0 + 4);
        boolean found = false;
        for (int a2; (a2 = m.l(a0)) != 0; a0 += 8) {
            if (a2 == m.l(h0 + 0x4874)) { a6 = m.l(a0 + 4); found = true; break; }
        }
        if (!found && m.w(p + 0x1c) == 0) return;
        if (a6 == m.l(h0 + 0x4874)) return;
        m.l(h0 + 0x4874, a6);
        m.l(h0 + 0x486e, a6);
        int d0 = m.uw(a6 + 6);
        m.l(h0 + 0x4b5a, m.l(a6));
        m.w(h0 + 0x4872, d0 >>> 1);
    }

    /** {@code h0_4838} : image suivante de l'animation du vaisseau. */
    void shipAnimStep() {
        m.w(h0 + 0x4872, m.w(h0 + 0x4872) - 1);
        if (m.w(h0 + 0x4872) >= 0) return;
        m.l(h0 + 0x486e, m.l(h0 + 0x486e) + 8);
        int a0 = m.l(h0 + 0x486e);
        if (m.l(a0) < 0) { a0 = m.l(h0 + 0x4874); m.l(h0 + 0x486e, a0); }
        m.w(h0 + 0x4872, m.w(a0 + 6));
        m.l(h0 + 0x4b5a, m.l(a0));
    }

    /** {@code h0_b4e2} : recopie au blitter du panneau qui défile ({@code h2_12ac} → {@code h3_434}). */
    void panelBlit() {
        if (m.w(h0 + 0x2a2) != 0) return;
        m.custom(0x96, 0x8400);
        m.custom(0x42, 0);
        int d0 = ((m.uw(h0 + 0x2a4) & 0xf) << 12) | 0x9f0;
        m.custom(0x40, d0);
        m.customL(0x44, 0xffff0000);
        m.custom(0x64, 0xfffe);
        m.custom(0x66, 4);
        m.customL(0x50, h2 + 0x12ac);
        m.customL(0x54, h3 + 0x434);
        m.custom(0x58, 0x215);
        m.custom(0x96, 0x400);
    }

    /**
     * {@code h0_b7d6} (Copper) : sprites des options et de la barre d'état : mots de contrôle, pointeurs
     * dans la liste Copper ; effacés pendant un clignotement.
     */
    void statusSprites() {
        for (int a : new int[]{0x14dc0, 0x14ddc, 0x14df8, 0x14e14}) spriteControl(h0 + a);
        int a6 = m.l(h0 + 0xb58e);
        copySpritePos(a6, h0 + 0xb96a, 0);
        copySpritePos(a6, h0 + 0xb98a, 0x9c);
        copySpritePos(a6 + 0x1f8, h0 + 0xb97a, 0);
        copySpritePos(a6 + 0x1f8, h0 + 0xb99a, 0x9c);
        int d6 = m.w(h0 + 0x738) != 0 ? 0 : 0x44;
        statusPointers(a6, h2 + 0x239d2, h2 + 0x239ca, h2 + 0x239da, d6);
        statusPointers(a6 + 0x1f8, h2 + 0x239f2, h2 + 0x239ea, h2 + 0x239fa, d6);
        if ((m.w(h0 + 0x74c) & 1) == 0 && m.w(h0 + 0x760) == 0 && m.w(h0 + 0x4b60) == 0) return;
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

    /** liste des boîtes de collision des objets ({@code h0_1a9e} : x1, x2, y1, y2, objet ; −1 à la fin) */
    static final int BOXES = 0x1a9e;

    /**
     * {@code h0_181c} (boucle principale) : en jeu ({@code h0_2e0} &lt; 0), boîtes des objets, tirs du
     * joueur contre les ennemis (deux listes de tirs), puis vaisseau contre ennemis, tirs et capsules.
     */
    void collisions() {
        if (m.l(h0 + 0x2e0) >= 0) return;
        buildBoxes();
        shotsHit();
        sideShotsHit();
        playerHit();
    }

    /** {@code h0_19e4} : boîtes de chaque objet actif (liste +$c : largeur, hauteur, dx, dy ; mot &lt; 0 à la fin). */
    void buildBoxes() {
        int a6 = h0 + BOXES;
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj == 0 || m.w(obj + 0x4e) < 0) continue;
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
     * {@code h0_18ea} : chaque tir du joueur (structures de sprite, liste {@code h0_1a5e} ou
     * {@code h0_1a3a}) contre chaque ennemi (état &lt; 1) : routine de coup de l'ennemi (+8), puis le
     * tir repart de sa position de départ.
     */
    void shotsHit() {
        int a0 = h0 + (m.w(h0 + 0x750) == 4 ? 0x1a3a : 0x1a5e);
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
                if (m.w(h0 + 0x750) != 4 && m.l(h0 + 0x44fc) - m.l(h0 + 0x704) < 0) continue;
                hit(m.l(obj + 8), obj, a1, a0);
                m.w(a1, m.w(a1 + 0x18));
                m.w(a1 + 4, m.w(a1 + 0x1a));
            }
        } while (m.l(a0) != 0);
    }

    /** {@code h0_1986} : seconde liste de tirs ({@code h0_1a8a}, boîtes 16×16). */
    void sideShotsHit() {
        int a0 = h0 + 0x1a8a;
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
     * {@code h0_1838} : le vaisseau (boîte 16×8 décalée de (12, 8)) contre les objets : capsule
     * (état 1) ramassée, tir ennemi (état 2) qui blesse, ennemi (état &lt; 1) qui fait trembler et blesse.
     */
    void playerHit() {
        short x1 = (short) (m.w(h0 + PLAYER) + 4 + 8), y1 = (short) (m.w(h0 + PLAYER + 4) + 4 + 4);
        short x2 = (short) (x1 + 0x10), y2 = (short) (y1 + 8);
        entryD1 = setw(entryD1, x2);                                       // d1 laissé à la boucle (h0_ad0)
        for (int box = h0 + BOXES; m.w(box) >= 0; box += 12) {
            if (!overlaps(box, x1, x2, y1, y2)) continue;
            int obj = m.l(box + 8);
            if ((short) (m.w(obj + 0x4e) - 1) < 0) {
                m.w(h0 + 0x754, -1);
                if (m.w(h0 + 0x74a) != 0 || m.w(h0 + 0x2ce) != 0) return;
                m.w(h0 + 0x758, m.w(h0 + 0x758) - 1);
                if (m.w(h0 + 0x758) >= 0) return;
                m.w(h0 + 0x75c, 1);
                return;
            }
            if (m.w(obj + 0x4e) == 1) pickUp(obj, h0 + PLAYER);
            else shotHitsPlayer(obj);
        }
    }

    /** {@code h0_5874} : tir ennemi sur le vaisseau : bouclier −$44 ; le tir disparaît. */
    void shotHitsPlayer(int obj) {
        if (m.w(h0 + 0x74a) != 0 || m.w(h0 + 0x2ce) != 0) return;
        m.w(h0 + 0x758, m.w(h0 + 0x758) - 0x44);
        if (m.w(h0 + 0x758) < 0) m.w(h0 + 0x75c, 1);
        removeKeepCount(obj);
    }

    /** {@code h0_4d0c} : capsule ramassée par le vaisseau : son 1, l'arme monte d'un cran. */
    void pickUp(int obj, int by) {
        if (by != h0 + PLAYER) return;
        sound(1, 0);
        m.w(h0 + 0x4d38, m.w(h0 + 0x4d38) - 1);
        removeNoCount(obj);
        int p = h0 + PLAYER;
        if (m.w(p + 0x30) == 9) return;                                   // h0_4020
        m.w(p + 0x30, m.w(p + 0x30) + 1);
        weaponPanel();
        entryD1 = panelD1;
        demoUpgrade(p);
    }

    /**
     * {@code h0_4044} : démo ({@code h0_2d0}, posé seulement par la démo) : quand le curseur atteint le
     * cran suivant de la suite enregistrée (octets pointés par +$8c, 0 = fin), l'amélioration est prise.
     */
    void demoUpgrade(int a0) {
        if (m.l(h0 + 0x2d0) == 0) return;
        int a1 = m.l(a0 + 0x8c);
        if (m.u8(a1) == 0 || m.u8(a1) != (m.w(a0 + 0x30) & 0xff)) return;
        m.l(a0 + 0x8c, a1 + 1);
        int saved = entryD1;
        entryD1 = panelD1;                                                 // d1 de h0_437a
        activateUpgrade();
        entryD1 = saved;
    }

    /** {@code h0_400a} : triche (h0_2cc) : la touche HELP monte l'arme d'un cran. */
    void cheatKey() {
        if (m.w(h0 + 0x2cc) == 0 || m.u8(h0 + 0x27c) != 0x5f) return;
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
            case 0x94 -> { }
            case 0x7f12, 0x7f70 -> { flash(obj); int p = m.l(obj + 0x50); if (p != 0) m.w(m.l(p + 0x1e) + 4, -1); simpleHit(obj, shot); }
            case 0x7fa0 -> { flash(obj); if (debrisHit(obj, shot, 0x10, 3) != 0) { m.l(h0 + 0x4dec, h0 + 0x626c); r0 = (short) (h0 + 0x626c); } }
            case 0x7fd2 -> { flash(obj); if (debrisHit(obj, shot, 0x10, 3) != 0) { m.l(h0 + 0x4dec, h0 + 0x6714); r0 = (short) (h0 + 0x6714); } }
            case 0x8004 -> { flash(obj); simpleHit(obj, shot); }
            case 0x801a -> { r0 = 0x10; r2 = 0; sound(0x10, 0); }
            case 0x802c -> gunshipHit(obj, shot);
            case 0x827c -> { flash(obj); debrisHit(obj, shot, 0x10, 4); }
            case 0x8296 -> { flash(obj); debrisHit(obj, shot, 0, 3); }
            case 0x82b0 -> { flash(obj); debrisHit(obj, shot, 6, 2); }
            case 0x82ca -> { flash(obj); debrisHit(obj, shot, 8, 1); }
            case 0x82e4 -> bossHit(shot);
            case 0x4d0c -> pickUp(obj, shot);
            default -> throw new Untranslated(String.format("coup h0_%x", routine - h0));
        }
    }

    /** {@code h0_5b18} appelé avec d0 = d1 = 0. */
    int simpleHit(int obj, int shot) {
        r0 = 0;
        r1 = 0;
        return damage(obj, shot, 0, 0, 0, false);
    }

    /** {@code h0_5b92} appelé avec d0 = 0, d1 = dy, d2 = nombre d'éclats. */
    int debrisHit(int obj, int shot, int dy, int pieces) {
        r0 = 0;
        r1 = (short) dy;
        r2 = (short) pieces;
        return damage(obj, shot, 0, dy, pieces, true);
    }

    /** {@code h0_d760} : l'objet clignote (entrée d'affichage +4). */
    void flash(int obj) {
        m.w(m.l(obj + 0x1e) + 4, -1);
    }

    /** Dégâts d'un tir : +$14 du tir, ×4 pour le PLASMA chargé (image $c65c-$c6ec, au-delà de $3e80). */
    private int shotDamage(int shot) {
        short d3 = m.w(shot + 0x14);
        int a4 = m.l(shot + 8);
        int anim = m.l(a4 + 0xa);
        if (anim - (h0 + 0xc65c) >= 0 && Integer.compareUnsigned(anim, h0 + 0xc6ec) <= 0
                && (short) (m.w(a4 + 0x1c) - 0x3e80) >= 0) d3 = (short) (d3 * 4);
        return d3;
    }

    /**
     * {@code h0_5b18} / {@code h0_5b92} : l'objet perd la vie du tir ; touché : son +$18 ; détruit :
     * bruit d'explosion, explosion décalée de (dx, dy), +100 points ({@code h0_5c0e}) ou, avec
     * débris ({@code h0_5b92}), {@code pieces} éclats et +400 points ({@code h0_5c66}).
     * Renvoie −1 ($ffff) si l'objet est détruit, 0 sinon.
     */
    int damage(int obj, int shot, int dx, int dy, int pieces, boolean debris) {
        if (m.w(obj + 0x4e) != 0) return r0;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) {
            int voice = m.w(h0 + 0x5b90) != 0 ? 0 : 1;
            sound(m.w(obj + 0x18), voice);
            r2 = (short) voice;
            r0 = 0;
            return 0;
        }
        r0 = (short) 0xffff;
        if (debris) {
            sound(0x14, 1);
        } else {
            m.w(h0 + 0x5b8e, ~m.w(h0 + 0x5b8e));
            int n = m.w(h0 + 0x5b8e) != 0 ? 0x13 : 0x12;
            m.w(h0 + 0x5b90, ~m.w(h0 + 0x5b90));
            sound(n, m.w(h0 + 0x5b90) != 0 ? 1 : 0);
        }
        m.w(obj + 0x4e, -1);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + dx);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        m.w(obj + 0x46, 0x10);
        m.l(obj, h0 + 0x5c4e);
        picture(obj, 0x14a16);
        if (!debris) {
            m.l(h0 + 0x764, m.l(h0 + 0x764) + 0x64);
            return 0xffff;
        }
        m.w(h0 + 0x5d44, 0xfff8);
        if (pieces == 1) m.w(h0 + 0x5d44, 0);
        short x = m.w(obj + 0x1a), y = m.w(obj + 0x1c);
        m.custom(0x9a, 0x4000);
        for (int i = (short) pieces; ; ) {
            x += 0x1c;
            short saved = m.w(h0 + MAX_OBJECTS);
            m.w(h0 + MAX_OBJECTS, 0x10);                                      // h0_4e14
            int piece = create(x, y, h0 + 0x5d48, 0);
            m.w(h0 + MAX_OBJECTS, saved);
            if (piece >= 0) {
                m.w(h0 + 0x5d44, -m.w(h0 + 0x5d44));
                m.w(piece + 0x14, m.w(h0 + 0x5d44));
            }
            i = (short) (i - 1);
            if (i == 0) break;
        }
        m.custom(0x9a, 0xc000);
        m.l(h0 + 0x764, m.l(h0 + 0x764) + 0x190);
        return 0xffff;
    }

    /** {@code h0_802c} : le canonnier n'est touché que de face ; détruit : il devient une épave, +5000. */
    void gunshipHit(int obj, int shot) {
        short d0 = (short) (m.w(obj + 0x1a) + 8);
        r0 = d0;
        r1 = m.w(shot);
        if ((short) (m.w(shot) - d0) < 0) return;
        m.w(h0 + 0x8278, m.w(obj + 0x1a));
        m.w(h0 + 0x827a, m.w(obj + 0x1c));
        flash(obj);
        if (m.w(obj + 0x4e) != 0) return;
        r3 = (short) shotDamage(shot);
        m.w(obj + 0x10, m.w(obj + 0x10) - r3);
        if (m.w(obj + 0x10) >= 0) return;
        r0 = 0x12;
        r2 = 0;
        m.w(obj + 0x10, 0x7d00);
        m.l(obj + 8, h0 + 0x171a);
        m.l(obj + 0xc, h0 + 0x7e14);
        m.l(obj + 0x4a, 0);
        m.w(obj + 0x4e, 1);
        m.l(obj, h0 + 0x810a);
        m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xf13e);
        m.w(h0 + 0x2ee, 0);
        m.l(h0 + 0x764, m.l(h0 + 0x764) + 0x1388);
        m.l(h0 + 0x8234, h0 + 0x8238);
        m.w(h0 + MAX_OBJECTS, 0xf);
        m.l(h0 + 0x84b8, h0 + 0x84bc);
        m.w(h0 + 0x2ee, 0);
        sound(0x12, 0);
    }

    /** {@code h0_82e4} : cœur du boss touché : les trois parties prennent les dégâts ; une détruite, tout explose. */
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
        m.l(h0 + 0x4dec, h0 + 0x64f6);
    }

    /**
     * {@code h0_28a8} (VBL) : évolution des bruitages sur les 4 voies : durée (+$c ; à zéro la voie
     * est coupée et la routine s'arrête là), glissement de période (+2/+3/+7, pas de 4, plancher $aa),
     * glissement de volume (+4/+5/+6, entre 0 et $40).
     */
    void soundUpdate() {
        if (m.w(h0 + 0x286) == 0) return;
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
     * {@code h0_152ac} (VBL, une trame sur deux) : clavier : code de la touche lu au port série du CIA A
     * ({@code h0_27c} enfoncée, {@code h0_27d} relâchée), puis accusé de réception.
     */
    void keyboard() {
        m.custom(0x9a, 8);
        int d0 = ~m.cia(0xbfec01) & 0xff;
        boolean up = (d0 & 1) != 0;
        d0 = (d0 >>> 1) & 0x7f;
        if (up) {
            m.b(h0 + 0x27d, d0);
            m.b(h0 + 0x27c, 0);
        } else {
            m.b(h0 + 0x27c, d0);
            m.b(h0 + 0x27d, 0);
        }
        if ((m.cia(0xbfed01) & 8) != 0) m.cia(0xbfec01);             // octet reçu : poignée de main
        m.custom(0x9c, 8);
    }

    /** couleurs : liste Copper visée ({@code h0_1596a}), couleurs cibles ({@code h0_15966}), nombre */
    static final int FADE_MODE = 0x1595c, FADE_DONE = 0x15962, FADE_TICK = 0x15960, FADE_RATE = 0x1595e,
            FADE_COUNT = 0x15964, FADE_TARGET = 0x15966, FADE_COPPER = 0x1596a;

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

    /** {@code h0_15414} : fondu mode 1 : chaque composante avance d'un cran vers la cible (sens de {@link #fadeTo}). */
    void fadeStep() {
        if (!fadeDue(1)) return;
        int n = m.uw(h0 + FADE_COUNT) & 0xff;
        int a0 = m.l(h0 + FADE_COPPER) + 2, a1 = m.l(h0 + FADE_TARGET), a3 = h0 + 0x1596e;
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

    /** {@code h0_155e4} : fondu mode 2 : accumulateurs ({@code h0_15a90}) qui avancent de pas fixes ({@code h0_159d0}). */
    void fadeSmooth() {
        if (!fadeDue(2)) return;
        int a0 = m.l(h0 + FADE_COPPER), a1 = m.l(h0 + FADE_TARGET);
        int n = m.uw(h0 + FADE_COUNT);
        int total = (n & 0xffff) * 3;
        int left = total;
        int a2 = h0 + 0x159d0, a3 = h0 + 0x15a90;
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

    /** {@code h0_1582c} : fondu mode 3 : vers le noir, par les mêmes accumulateurs. */
    void fadeOut() {
        if (!fadeDue(3)) return;
        int n = m.uw(h0 + FADE_COUNT);
        int a0 = m.l(h0 + FADE_COPPER);
        int changes = 0;
        int a2 = h0 + 0x159d0, a3 = h0 + 0x15a90;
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

    /** {@code h0_15b50} : recopie des couleurs dans les autres listes Copper. */
    void copperColours() {
        for (int i = 0; i < 0x7c; i++) m.b(h2 + 0x23d32 + i, m.u8(h2 + 0x23a0e + i));
        m.l(h2 + 0x23dde, m.l(h2 + 0x23a0a));
        for (int i = 0; i < 0x80; i += 4) m.l(h2 + 0x237ae + i, m.l(h2 + 0x23a0a + i));
        copperCopy();
    }

    /** {@code h0_b566} : partie de liste Copper choisie par {@code h0_2ba}, recopiée ($118 octets). */
    void copperCopy() {
        int src = h2 + (m.w(h0 + 0x2ba) != 0 ? 0x2382e : 0x23716);
        for (int i = 0; i < 0x118; i += 4) m.l(h2 + 0x23afa + i, m.l(src + i));
    }

    // ------------------------------------------------------------------ musique

    /** état des 4 voies de la musique ({@code h0_2ff4}, $20 octets par voie) ; morceau ({@code h2_17408}) */
    static final int MUSIC = 0x2ff4, SONG = 0x17408;

    /**
     * {@code h0_2bb8} (interruption Copper) : lecteur de musique. Chaque trame : glissement de période
     * et registres son de chaque voie (sauf celles prises par un bruitage) ; tous les {@code h0_307a}
     * pas, nouvelle ligne du morceau ({@code h0_2d58}) et, à la VBL suivante, départ des notes
     * ({@code h0_2c92}). Le code d'origine garde ses registres en mémoire d'un appel à l'autre
     * ({@code h0_2b78} → {@code h0_2c52}) : ils sont reproduits ici tels quels.
     */
    void music() {
        if (m.w(h0 + 0x286) == 0) return;
        int[] d = new int[8], a = new int[7];
        for (int i = 0; i < 8; i++) d[i] = m.l(h0 + 0x2b78 + 4 * i);
        for (int i = 0; i < 7; i++) a[i] = m.l(h0 + 0x2b78 + 32 + 4 * i);
        a[0] = h0 + MUSIC;
        for (int v = 0; v < 4; v++, a[0] += 0x20) {
            if (m.w(h0 + 0x2440 + 2 * v) != 0) continue;                 // voie prise par un bruitage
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
        m.b(h0 + 0x3079, m.u8(h0 + 0x3079) - 1);
        if (m.u8(h0 + 0x3079) != 0) return;
        m.b(h0 + 0x3079, m.u8(h0 + 0x307a));
        musicRow(d, a);
        m.custom(0x96, m.uw(h0 + 0x3080));
        m.l(h0 + 0x288, h0 + 0x2c92);
        for (int i = 0; i < 8; i++) m.l(h0 + 0x2c52 + 4 * i, d[i]);
        for (int i = 0; i < 7; i++) m.l(h0 + 0x2c52 + 32 + 4 * i, a[i]);
    }

    /** {@code h0_2d58} : ligne suivante du morceau : notes, instruments, effets 1 (volume), 6, 7 (saut). */
    private void musicRow(int[] d, int[] a) {
        m.w(h0 + 0x3080, 0);
        a[0] = h2 + SONG;
        int a3 = 0xdff0a0;
        d[0] = 3;
        d[7] = (d[7] & 0xffff0000) | 1;
        a[1] = h0 + MUSIC;
        for (int v = 0; v < 4; v++) {
            if (m.w(h0 + 0x2440 + 2 * v) == 0) {
                d[1] = (m.uw(h0 + 0x3074) << 4) & 0xffff;
                d[2] = d[0] << 2;
                d[1] += d[2];
                d[1] += 0x200;
                d[2] = (d[2] & 0xffff0000) | m.uw(a[0] + (short) d[1]);
                m.b(h0 + 0x3077, m.u8(a[0] + (short) d[1] + 2));
                m.b(h0 + 0x3078, m.u8(a[0] + (short) d[1] + 3));
                d[2] = (d[2] & 0xffff0000) | ((d[2] - 1) & 0xffff);
                d[2] = (d[2] & 0xffff) * 0x30;
                d[3] = (m.uw(a[0] + 0x1e) << 4) & 0xffff;
                d[3] += d[2];
                d[4] = 0x200 | m.u8(h0 + 0x3076);
                d[4] += d[3];
                a[2] = d[4] + a[0];
                d[3] = m.u8(a[2]);
                if (d[3] != 0) {
                    d[3] = (d[3] + m.u8(h0 + 0x3078)) & 0xff;
                    d[3] = ((short) (byte) d[3]) & 0xffff;
                    a[4] = h2 + 0x1736c;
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
                    m.w(h0 + 0x3080, m.uw(h0 + 0x3080) | (d[7] & 0xffff));
                }
                d[4] &= 0xffff0000;
                d[3] = (d[3] & 0xffff0000) | (m.u8(a[2] + 1) & 0xf);
                d[4] = (d[4] & 0xffffff00) | m.u8(a[2] + 2);
                int fx = d[3] & 0xff, arg = d[4] & 0xff;
                if (fx == 1) {
                    m.custom((a3 & 0x1fe) + 8, d[4] & 0xffff);
                    m.b(a[1] + 2, arg);
                }
                if (fx == 6) m.b(a[1] + 0x1b, arg);
                if (fx == 7) {
                    m.b(h0 + 0x307f, arg);
                    m.b(h0 + 0x307e, 0xff);
                }
            }
            a3 += 0x10;
            a[1] += 0x20;
            d[7] = (d[7] & 0xffff0000) | ((d[7] << 1) & 0xffff);
            d[0] = (d[0] & 0xffff0000) | ((d[0] - 1) & 0xffff);
        }
        a[3] = a3;
        if (m.u8(h0 + 0x307e) != 0) {
            m.b(h0 + 0x307e, 0);
            m.b(h0 + 0x3076, 0);
            m.b(h0 + 0x3075, m.u8(h0 + 0x307f));
            return;
        }
        m.b(h0 + 0x3076, m.u8(h0 + 0x3076) + 3);
        if (m.u8(h0 + 0x3076) != 0x30) return;
        m.b(h0 + 0x3076, 0);
        m.w(h0 + 0x3074, m.w(h0 + 0x3074) + 1);
        a[0] = h2 + SONG;
        d[1] = (d[1] & 0xffff0000) | m.uw(a[0] + 0x1e);
        if ((short) d[1] == m.w(h0 + 0x3074)) m.w(h0 + 0x3074, 0);
    }

    /** {@code h0_2c92} (VBL après une nouvelle ligne) : départ des notes marquées (bit 15 de la période). */
    void musicNotes() {
        m.l(h0 + 0x288, h0 + 0x94);
        int a2 = h0 + MUSIC, reg = 0xa0;
        int d1 = 1;
        for (int v = 0; v < 4; v++, a2 += 0x20, reg += 0x10) {
            if ((m.u8(a2) & 0x80) != 0) d1 = startNote(a2, reg, d1);
            d1 = (d1 << 1) & 0xffff;
        }
    }

    /** {@code h0_2f5c} : échantillon de l'instrument, longueur, volume, boucle ; DMA de la voie. */
    private int startNote(int a2, int reg, int d1) {
        m.b(a2, m.u8(a2) & 0x7f);
        m.custom(reg + 6, m.w(a2));
        int instr = m.u8(a2 + 3);
        int a3 = h2 + SONG, d7 = (instr << 5) + 0x18;
        int d4 = m.l(h2 + 0x173cc + (short) (instr << 2) - 4);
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
        m.l(a2 + 4, h0 + 0x2ff2);
        d1 = (d1 + 0x8000) & 0xffff;
        m.custom(0x96, d1);
        return d1;
    }

    // ------------------------------------------------------------------ affichage des objets (bobs)

    private static int setw(int reg, int v) {
        return (reg & 0xffff0000) | (v & 0xffff);
    }

    /** {@code h0_d490} (boucle principale) : objets dessinés au blitter dans l'écran caché, puis bascule demandée. */
    void drawObjects() {
        drawBobs(h0 + 0xddc8, h3 + 0x1fc22, h3 + 0x31ba2, 0x3980);
        m.w(h0 + 0x364e, -1);
    }

    /**
     * {@code h0_d8bc} : double tampon : écrans alternés ({@code h0_d4bc}) et, pour chaque entrée
     * d'affichage, deux zones de sauvegarde ($32 octets d'écart). Passe 1 : on remet le décor sous
     * chaque objet (5 plans). Passe 2, de la dernière entrée à la première : animation, coordonnées
     * à l'écran, découpe aux quatre bords, puis dessin masqué (normal ; +4 &gt; 0 : 3 plans masqués et
     * 2 plans pleins ; +4 &lt; 0 : silhouette, une fois).
     */
    void drawBobs(int list, int screenA, int screenB, int planeSize) {
        int d0 = screenA, d1 = screenB, d2 = 0, d3 = planeSize;
        m.w(h0 + 0xd4bc, ~m.w(h0 + 0xd4bc));
        if (m.w(h0 + 0xd4bc) != 0) { int t = d0; d0 = d1; d1 = t; d2 = 0x32; }
        m.l(h0 + 0xd740, d0);
        d1 = ((m.uw(h0 + 0x2a4) & 0xfff0) >>> 3) + 2;
        d0 += d1;
        int a5 = h0 + 0xd4c0;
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
            d4 = setw(0, ((m.uw(h0 + 0x2a4) & 0xfff0) + 0x10));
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
     * le code d'origine s'en sert sans l'avoir posée ({@code h0_64fa}).
     */
    public int entryD1;


    /**
     * {@code h0_4dce} : appel différé ({@code h0_4dec}), posé par un coup fatal (vague suivante, fin
     * du boss) ; fait quand l'écran est vide d'ennemis.
     */
    void deferred() {
        if (m.l(h0 + 0x4dec) == 0) return;
        if (enemiesRemain()) return;
        int a0 = m.l(h0 + 0x4dec);
        m.l(h0 + 0x4dec, 0);
        switch (a0 - h0) {
            case 0x626c -> spawn(4);
            case 0x6714 -> spawn(20);
            case 0x64f6 -> afterBoss(entryD1);
            default -> throw new Untranslated(String.format("h0_%x (appel différé)", a0 - h0));
        }
    }

    /**
     * {@code h0_64f6} : après le boss, quand l'écran est vide : vague de 9 ennemis {@code h0_792e}
     * (leur position vient de la trajectoire ; celle de la création est un reste de registres).
     */
    void afterBoss(int d1) {
        if (enemiesRemain()) return;
        m.w(h0 + 0x8c9e, 0);
        m.w(h0 + 0x8c58, 0);
        m.l(h0 + 0x8c5a, h0 + 0x8c5e);
        nextWave();
        m.w(h0 + MAX_OBJECTS, 9);
        int d0 = 0;
        for (int i = 0; i < 9; i++) {
            int r = create((short) d0, (short) d1, h0 + 0x792e, 0);
            d0 = r < 0 ? 0xffff : 0;
        }
    }

    /** {@code h0_8c0c} : ennemi de la vague : trajectoire {@code h0_8d48} décalée de $10 à chaque fois, image suivante. */
    void swarmInit(int obj) {
        int a1 = m.l(obj + 0x1e);
        int a2 = h0 + 0x8d48;
        m.l(obj + 0x42, a2);
        a2 += m.l(h0 + 0x8c9a);
        m.l(h0 + 0x8c9a, m.l(h0 + 0x8c9a) + 0x10);
        m.l(obj + 0x3e, a2);
        m.l(a1 + 0x2a, m.l(m.l(h0 + 0x8c5a)));
        m.l(h0 + 0x8c5a, m.l(h0 + 0x8c5a) + 4);
        m.w(obj + 0x46, 0x118);
        m.w(obj + 0x48, m.w(h0 + 0x8c58));
        m.w(h0 + 0x8c58, m.w(h0 + 0x8c58) + 0xc);
    }

    /** {@code h0_8ca0} : ennemi de la vague : trajectoire ; au signal {@code h0_8c9e}, il tombe ({@code h0_8d16}). */
    void swarm(int obj) {
        if (m.w(h0 + 0x8c9e) != 0) {
            m.l(obj, h0 + 0x8d16);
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

    /** {@code h0_8d16} : chute après un délai au hasard. */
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

    /** {@code h0_5d10} : éclat d'explosion. */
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
        return anim == h0 + 0x138ea || anim == h0 + 0x138f6 || anim == h0 + 0x1390a;
    }

    /** Position d'un tir recopiée dans sa structure de sprite (+8). */
    private void shotSprite(int a1) {
        int a2 = m.l(a1 + 8);
        m.w(a2, m.w(a1));
        m.w(a2 + 2, m.w(a1 + 4));
    }

    /**
     * {@code h0_c0d0} (boucle principale) : armes du joueur 1 : cadence ({@code h0_c0c8}), bouton de
     * tir ({@code h0_4422}), PLASMA chargé, tirs latéraux, canons, missiles à tête chercheuse, rayon.
     */
    void weapons() {
        int p = h0 + PLAYER;
        fire = 0;
        m.l(h0 + 0xc0c8, m.l(h0 + 0xc0c8) - 1);
        if (m.l(h0 + 0xc0c8) < 0) {
            fire = m.l(p + 0x10);
            boolean keep = m.w(h0 + 0x2ee) != 0 && (m.w(p + 0x5c) == 4 || m.w(h0 + 0x2f0) != 0);
            if (!keep && fire != 1) fire = 0;
        }
        m.l(h0 + 0xc0cc, fire);
        m.l(h0 + 0xc1e0, m.l(h0 + 0xc0cc));
        fireButton();
        fire = m.l(h0 + 0xc0cc);
        if (m.w(p + 0x5c) != 4) {
            fire = m.l(h0 + 0xc0cc);
            if (m.l(h0 + 0x44fc) - m.l(p + 0x10) < 0) {
                chargedShot(p);
                weaponsEnd(p);
                return;
            }
            fire = m.l(h0 + 0xc0cc);
            if ((short) (m.w(p + 0x5c) - 3) < 0) {                       // h0_c6ec : tirs latéraux
                int d7 = (short) (scrollX() + 0x160);
                sideShot(p, h0 + 0xbec8, false, d7);
                sideShot(p, h0 + 0xbf08, true, d7);
            }
            fire = m.l(h0 + 0xc0cc);
        }
        if (m.w(p + 0x5c) == 4) {
            beam(p);
        } else {                                                         // h0_c82a : canons
            int d7 = (short) (scrollX() + 0x160);
            gun(p, h0 + 0xbbc8, d7);
            gun(p, h0 + 0xbc08, d7);
            if (beamFrame(m.l(h0 + 0xe572))) {
                if (!(m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 3)) {
                    gun(p, h0 + 0xbc48, d7);
                    if (!(m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 2)) gun(p, h0 + 0xbc88, d7);
                }
            } else {
                gun(p, h0 + 0xbc48, d7);
                gun(p, h0 + 0xbc88, d7);
            }
        }
        weaponsEnd(p);
    }

    /** {@code h0_c158} : missiles, recul, puis réglages selon l'arme. */
    private void weaponsEnd(int p) {
        fire = m.l(h0 + 0xc0cc);
        if (m.w(p + 0x48) != 0) homingMissiles(p);
        recoilShot(p);
        if (m.w(p + 0x5c) == 3) {                                        // h0_c1ee : MAGMA
            m.w(h0 + 0xe700, 0x3e80); m.w(h0 + 0xe702, 0x160);
            m.w(h0 + 0xe766, 0x3e80); m.w(h0 + 0xe768, 0x160);
            m.w(h0 + 0xe7cc, 0x7d00); m.w(h0 + 0xe7ce, 0x160);
            m.w(h0 + 0xe832, 0x7d00); m.w(h0 + 0xe834, 0x160);
            if (m.w(p + 0x50) == 1) return;
            if (!beamFrame(m.l(h0 + 0xe572))) return;
            if (m.w(p + 0x50) != 2) { m.w(h0 + 0xe568, 0x7d00); m.w(h0 + 0xe56a, 0x160); }
            m.w(h0 + 0xe5ce, 0x7d00); m.w(h0 + 0xe5d0, 0x160);
            m.w(h0 + 0xe700, 0x3e80); m.w(h0 + 0xe702, 0x160);
            m.w(h0 + 0xe766, 0x3e80); m.w(h0 + 0xe768, 0x160);
            return;
        }
        if ((short) (m.w(p + 0x5c) - 3) < 0) return;                     // h0_c36a
        m.w(h0 + 0xe700, 0x3e80); m.w(h0 + 0xe702, 0x160);
        m.w(h0 + 0xe766, 0x3e80); m.w(h0 + 0xe768, 0x160);
    }

    /** {@code h0_c16e} : pendant le recul ({@code h0_1f24}), la flamme suit le vaisseau. */
    private void recoilShot(int p) {
        if (m.w(h0 + 0x1f24) == 0) return;
        int a2 = h0 + 0xe898;
        short d0 = (short) (m.w(p) + 3 * m.w(p + 0x18));
        short d1 = (short) (m.w(p + 6) + 3 * m.w(p + 0x1c));
        d1 += (short) divu(m.l(h0 + 0x2b6), 0x2e);
        d0 -= 2;
        d1 += 4;
        m.w(a2, d0);
        m.w(a2 + 2, d1);
    }

    /**
     * {@code h0_4422} : bouton de tir : durée d'appui ({@code +$10}) ; relâché, remise à zéro au-delà du
     * seuil {@code h0_44fc} ; bruit de tir au premier appui, ou tous les 3 pas en tir automatique.
     */
    void fireButton() {
        int p = h0 + PLAYER;
        if (m.l(h0 + 0x2d8) != 0) m.w(h0 + 0x2ee, m.w(h0 + 0x12aa));
        if (m.w(h0 + 0x2ee) == 0) return;
        boolean pressed = false;
        if (m.w(p + 0x6c) == 0 && m.w(p + 0x68) == 0) {
            if (m.l(h0 + 0x2d8) != 0 && m.w(h0 + 0x12aa) != 0) pressed = true;
            else pressed = firePressed(p);
        }
        if (pressed) {
            m.l(p + 0x10, m.l(p + 0x10) + 1);
        } else {
            m.w(h0 + 0x2f2, 0);
            if (m.l(h0 + 0x44fc) - m.l(p + 0x10) >= 0) m.l(p + 0x10, 0);
        }
        if (m.w(h0 + 0x2f0) == 0 && m.w(p + 0x5c) != 4) {
            if (m.l(p + 0x10) != 1) return;
        } else {
            m.w(h0 + 0x2f2, m.w(h0 + 0x2f2) + 1);
            if ((short) (m.w(h0 + 0x2f2) - 3) < 0) return;
            m.w(h0 + 0x2f2, 0);
        }
        sound(m.w(h0 + 0x44da), 2);
    }

    /** les quatre tirs principaux */
    private static final int[] GUNS = {0xbbc8, 0xbc08, 0xbc48, 0xbc88};

    /**
     * {@code h0_c396} : PLASMA chargé (+$40 = niveau) : tir tenu, la charge plafonne ($18/$1a/$23),
     * les quatre tirs restent devant le vaisseau ; au lâcher, ils partent ({@code h0_c4f2}).
     */
    private void chargedShot(int p) {
        if (m.w(p + 0x40) == 0) {
            m.l(h0 + 0xc0c8, 2);
            m.l(h0 + 0xc0cc, 2);
            m.l(h0 + 0xc658, 0);
            m.l(p + 0x10, 2);
            return;
        }
        if (firePressed(p)) {
            int level = m.w(p + 0x40);
            int cap = level == 1 ? 0x18 : level == 2 ? 0x1a : level == 3 ? 0x23 : -1;
            if (cap >= 0 && m.l(p + 0x10) - cap >= 0) m.l(p + 0x10, cap);
            if (m.l(h0 + 0xc658) == 0) {
                int d5 = m.l(h0 + 0x44fc);
                d5 = setw(d5, d5 + 1);
                if (d5 == m.l(p + 0x10)) {
                    sound(2, 0);
                    for (int g : GUNS) m.l(m.l(h0 + g + 8) + 0x2a, h0 + 0x13926);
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
        m.l(h0 + 0xc658, m.l(h0 + 0xc658) + 1);
        int d7 = (short) (scrollX() + 0x160);
        int a2 = h0 + 0xc65c;
        if (m.l(h0 + 0x704) - 0x1a >= 0) {
            a2 += 0x30;
            if (m.l(h0 + 0x704) - 0x23 >= 0) a2 += 0x30;
        }
        short speed = m.w(h0 + 0xc992);
        for (int g : GUNS) m.w(h0 + g + 0xc, speed);
        for (int i = 0; i < 4; i++) m.l(m.l(h0 + GUNS[i] + 8) + 0x2a, a2 + 0xc * i);
        sound(0xe, 0);
        if ((short) (m.w(m.l(h0 + 0xbbd0) + 0x1c) - 0x3e80) < 0)
            for (int g : GUNS) m.w(m.l(h0 + g + 8) + 0x1c, 0x36b0);
        gun(p, h0 + 0xbbc8, d7);
        if (m.l(h0 + 0xc658) - 2 < 0) return;
        gun(p, h0 + 0xbc08, d7);
        if (m.l(h0 + 0xc658) - 3 < 0) return;
        gun(p, h0 + 0xbc48, d7);
        if (m.l(h0 + 0xc658) - 3 < 0) return;
        m.l(p + 0x10, 2);
        m.l(h0 + 0xc658, 0);
    }

    /**
     * {@code h0_c8ca} : un tir principal : avance (+$c ×2) ; sorti à droite, il est rangé ($3e80) et,
     * si un tir peut partir, il repart du vaisseau (+$24, +$a) ; sinon il accélère jusqu'à la vitesse
     * {@code h0_c992} (doublée pour le rayon MAGMA).
     */
    private void gun(int p, int a1, int d7) {
        m.w(a1, m.w(a1) + 2 * m.w(a1 + 0xc));
        if ((short) ((short) d7 - m.w(a1)) < 0) {
            m.w(a1, 0x3e80);
            if ((short) fire != 0) {
                m.l(h0 + 0xc0c8, m.w(h0 + 0x2f0) != 0 ? 3 : 2);
                m.w(a1 + 0xc, 0);
                m.w(a1, m.w(p));
                m.w(a1, m.w(a1) + 0x24);
                m.w(a1 + 4, m.w(p + 4));
                m.w(a1 + 4, m.w(a1 + 4) + 0xa);
                shotSprite(a1);
                m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xc994));
                fire &= 0xffff0000;
                return;
            }
        }
        short d0 = m.w(h0 + 0xc992);
        if (m.w(p + 0x5c) == 3 && beamFrame(m.l(m.l(a1 + 8) + 0xa))) d0 += d0;
        if (d0 != m.w(a1 + 0xc)) m.w(a1 + 0xc, m.w(a1 + 0xc) + 2);
        shotSprite(a1);
    }

    /**
     * {@code h0_c71c} : tir latéral (haut, puis bas) : avance de $18, dérive verticale (+$10, quartée
     * avec le LAZER) ; le premier sorti repart avec le second à la trame suivante ({@code h0_c820}).
     */
    private void sideShot(int p, int a1, boolean second, int d7) {
        m.w(a1, m.w(a1) + 0x18);
        short d5 = m.w(a1 + 0x10);
        if ((short) (m.w(p + 0x5c) - 2) >= 0) d5 = d5 < 0 ? (short) -((-d5 & 0xffff) >>> 2) : (short) ((d5 & 0xffff) >>> 2);
        m.w(a1 + 4, m.w(a1 + 4) + d5);
        if (m.w(h0 + 0xc820) != 0) {
            m.w(h0 + 0xc820, 0);
        } else {
            if (second) { shotSprite(a1); return; }
            if (Integer.compareUnsigned(d7 & 0xffff, m.uw(a1)) > 0) { shotSprite(a1); return; }
            m.w(a1, 0x3e80);
            if ((short) fire == 0) { shotSprite(a1); return; }
            m.w(h0 + 0xc820, 1);
        }
        m.l(h0 + 0xc826, 0xc);
        m.w(a1 + 0xc, 0);
        int a2 = m.l(a1 + 8);
        m.w(a1, m.w(p) + 0x16);
        short d0 = (short) (m.w(p + 4) + (second ? 0xd : -7));
        if ((short) (m.w(p + 0x5c) - 2) >= 0) d0 += second ? 4 : 1;
        m.w(a1 + 4, d0);
        m.l(a2 + 0x2a, m.l(h0 + 0xc822));
        if (second) m.l(a2 + 0x2a, m.l(a2 + 0x2a) + 0x24);
        shotSprite(a1);
        fire &= 0xffff0000;
    }

    /** {@code h0_c99c} : rayon (arme 4) : segments qui avancent, tête du rayon, extension tant que le tir est tenu. */
    private void beam(int p) {
        m.w(h0 + 0xcadc, m.w(h0 + 0xcadc) + 4);
        for (int a : new int[]{0xbf88, 0xbfc8, 0xc008, 0xc048, 0xc088}) {
            m.w(h0 + a, m.w(h0 + a) + 0x20);                             // h0_caf2 : addi.w #$20,0(a1)
            shotSprite(h0 + a);
        }
        beamSegments();
        m.l(h0 + 0xcae0, m.l(h0 + 0xcae0) - 1);
        if (!firePressed(p)) m.l(p + 0x10, 0);
        m.l(h0 + 0xcaec, m.l(h0 + 0xcaec) - 1);
        m.l(h0 + 0xcae8, m.l(h0 + 0xcae8) - 1);
        int d7 = (short) (scrollX() + 0x160);
        int a1 = h0 + 0xbf48;
        m.w(a1, m.w(a1) + m.w(a1 + 0xc));
        launch:
        if ((short) ((short) d7 - m.w(a1)) < 0) {
            m.w(a1, 0x3e80);
            if (m.l(h0 + 0xcae8) >= 0) break launch;
            m.l(h0 + 0xcae8, 0);
            if (m.l(h0 + 0xcaec) < 0) {
                if (!firePressed(p) || m.w(h0 + 0x2ee) == 0 || m.w(p + 0x6c) != 0 || m.w(p + 0x68) != 0) break launch;
                m.l(h0 + 0xcaec, 6);
            }
            m.w(a1 + 0xc, m.w(h0 + 0xcaf0));
            m.w(a1, m.w(p) + 0x1a);
            m.w(a1 + 4, m.w(p + 4) + 6);
            m.l(h0 + 0xcae0, 6);
            m.w(h0 + 0xcadc, m.w(a1));
            m.w(h0 + 0xcade, m.w(a1 + 4));
            shotSprite(a1);
            m.l(m.l(a1 + 8) + 0x2a, h0 + 0x137b2);
            m.w(h0 + 0xcaf0, 0x20);
            return;
        }
        shotSprite(a1);
        m.w(h0 + 0xcaf0, 0x20);
    }

    /** {@code h0_cb0a} : le segment du rayon dû à ce pas ({@code h0_cae0} = 6..2) prend la position de la tête. */
    private void beamSegments() {
        int a4 = m.l(h0 + 0xc994);
        m.w(h0 + 0xcae4, ~m.w(h0 + 0xcae4));
        if (m.w(h0 + 0xcae4) != 0) a4 += 0x3c;
        short d3 = m.w(h0 + 0xcadc), d4 = m.w(h0 + 0xcade);
        int n = (short) m.l(h0 + 0xcae0);
        int seg = n == 6 ? 0xbf88 : n == 5 ? 0xbfc8 : n == 4 ? 0xc008 : n == 3 ? 0xc048 : n == 2 ? 0xc088 : 0;
        if (seg == 0) return;
        int a1 = h0 + seg, a2 = m.l(a1 + 8);
        m.w(a1, d3);
        m.w(a1 + 4, d4);
        m.w(a2, d3);
        m.w(a2 + 2, d4);
        m.l(a2 + 0x2a, n == 2 ? h0 + 0x137be : a4);
    }

    /** {@code h0_cbf4} : missiles à tête chercheuse (BUILD, +$48 = nombre, 1-4). */
    private void homingMissiles(int p) {
        m.w(h0 + 0xce46, m.w(h0 + 0xce46) - 1);
        homing(p, h0 + 0xbcc8);
        if ((short) (m.w(p + 0x48) - 2) < 0) return;
        homing(p, h0 + 0xbd08);
        if ((short) (m.w(p + 0x5c) - 3) >= 0) return;
        if ((short) (m.w(p + 0x48) - 3) < 0) return;
        homing(p, h0 + 0xbd48);
        if ((short) (m.w(p + 0x48) - 4) < 0) return;
        homing(p, h0 + 0xbd88);
    }

    /** {@code h0_cc4e} : un missile : à l'écran, il vire vers sa cible ; sinon il peut repartir et choisir une cible. */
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
        } else if ((short) fire != 0 && m.w(h0 + 0xce46) < 0) {
            m.w(a1 + 4, 0x190);
            m.w(h0 + 0xce46, 4);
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

    /** {@code h0_ccb0} : cible = premier ennemi actif qui n'est pas déjà visé par un autre missile. */
    private void chooseTarget(int a1) {
        int a3 = h0 + 0xce48;
        boolean found = false;
        for (int i = 0; i < 15; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj == 0) continue;
            a3 = obj;
            if (m.w(a3 + 0x4e) != 0) continue;
            if (a3 == m.l(h0 + 0xbce4) || a3 == m.l(h0 + 0xbd24) || a3 == m.l(h0 + 0xbd64) || a3 == m.l(h0 + 0xbda4)) continue;
            found = true;
            break;
        }
        if (!found && m.w(a3 + 0x4e) != 0) a3 = h0 + 0xce48;
        m.l(a1 + 0x1c, a3);
        m.l(a1 + 0x20, 0);
    }

    /** {@code h0_cd34} : virage vers la cible tous les 3 pas (±2, vitesse bornée à ±8), image selon la direction. */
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
        m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xce06 + (short) (dir * 4)));
    }

    /**
     * {@code h0_c06} : direction (0-15) de (x, y) vers (tx, ty) : quadrant, puis pente ×$c0 comparée à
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
     * {@code h0_cfa0} / {@code h0_d032} (interruption Copper) : lasers latéraux (+$44) : deux tirs vers
     * le haut, deux vers le bas, $e pixels par trame ; repartent du vaisseau toutes les 4 trames.
     */
    void sideLasers() {
        int p = h0 + PLAYER;
        fire = m.l(h0 + 0xc1e0);
        if (m.w(p + 0x44) == 0) return;
        m.l(h0 + 0xd02e, m.l(h0 + 0xd02e) - 1);
        laserUp(p, h0 + 0xbdc8);
        laserUp(p, h0 + 0xbe08);
        fire = m.l(h0 + 0xc1e0);
        if (m.w(p + 0x44) == 0) return;
        m.l(h0 + 0xd0c0, m.l(h0 + 0xd0c0) - 1);
        laserDown(p, h0 + 0xbe48);
        laserDown(p, h0 + 0xbe88);
    }

    private void laserUp(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) - 0xe);
        int a2 = m.l(a1 + 8);
        if ((short) (m.w(a2 + 2) - 0x10) >= 0) { m.w(a2 + 2, m.w(a2 + 2) - 0xe); return; }
        m.l(a2, 0x3500005);
        if ((short) fire == 0 || m.l(h0 + 0xd02e) >= 0) return;
        m.l(h0 + 0xd02e, 3);
        m.w(a1 + 0xc, 0);
        m.w(a1, m.w(p) + 4);
        m.w(a1 + 4, m.w(p + 4) - 0x14);
        a2 = m.l(a1 + 8);
        m.l(a2, m.l(h0 + SHIP_SPRITE));
        m.w(a2 + 2, m.w(a2 + 2) - 0x14);
        m.w(a2, m.w(a2) + 4);
        fire &= 0xffff0000;
    }

    private void laserDown(int p, int a1) {
        m.w(a1 + 4, m.w(a1 + 4) + 0xe);
        if ((short) (m.w(a1 + 4) - 0x140) < 0) { int a2 = m.l(a1 + 8); m.w(a2 + 2, m.w(a2 + 2) + 0xe); return; }
        int a2 = m.l(a1 + 8);
        m.l(a2, 0x3500005);
        if ((short) fire == 0 || m.l(h0 + 0xd0c0) >= 0) return;
        m.l(h0 + 0xd0c0, 3);
        m.w(a1 + 0xc, 0);
        m.w(a1, m.w(p) + 4);
        m.w(a1 + 4, m.w(p + 4) + 0x16);
        a2 = m.l(a1 + 8);
        m.l(a2, m.l(h0 + SHIP_SPRITE));
        m.w(a2 + 2, m.w(a2 + 2) + 0x16);
        m.w(a2, m.w(a2) + 4);
        fire &= 0xffff0000;
    }

    // ------------------------------------------------------------------ barre d'améliorations

    /**
     * {@code h0_381a} (touche Espace) : active l'amélioration désignée par le curseur (+$30) : 1 SPEED,
     * 2 GUNS, 3 charge (+$40), 4 SIDE (+$44), 5 BUILD (+$48), 6 PLASMA, 7 MAGMA, 8 rayon, 9 bouclier ;
     * chacune plafonnée par la table du vaisseau ({@code h0_8f4}…) ; annonce, image « MAX » au plafond.
     */
    void activateUpgrade() {
        int p = h0 + PLAYER;
        int a6, d5, d6, d7, cap;
        switch (m.w(p + 0x30)) {
            case 1 -> {
                if (m.w(h0 + 0x8f4) == m.w(p + 0x38)) return;
                m.w(p + 0x38, m.w(p + 0x38) + 1);
                a6 = h0 + 0x72c; d7 = m.uw(h0 + 0x8f4); d6 = 0x1c; d5 = 0x20;
                m.w(p + 0x20, m.w(p + 0x38));
                m.w(p + 0x24, m.w(p + 0x20));
                m.w(p + 0x28, 0);
                m.w(h0 + 0x1f24, 0x20);
                m.l(h0 + 0xe8c2, h0 + 0x1359a);
                m.l(h0 + 0xde34, h0 + 0xe898);
                m.w(p + 0x18, 0);
                cap = 0x8f4; d7 = upgradeEnd(p, a6, d5, d6, d7, cap, 0x38);
            }
            case 2 -> {
                if (m.w(h0 + 0x8f6) == m.w(p + 0x3c)) return;
                m.w(p + 0x3c, m.w(p + 0x3c) + 1);
                resetGuns();
                a6 = h0 + 0x730; d7 = m.uw(h0 + 0x8f6); d6 = 0x2c; d5 = 0x20;
                m.w(p + 0x5c, 1);
                firstLevel(p, m.w(p + 0x3c));
                weaponColours(p);
                upgradeEnd(p, a6, d5, d6, d7, 0x8f6, 0x3c);
            }
            case 3 -> {
                if (m.w(h0 + 0x8f8) == m.w(p + 0x40)) return;
                m.w(p + 0x40, m.w(p + 0x40) + 1);
                upgradeEnd(p, h0 + 0x734, 0x20, 0x2b, m.uw(h0 + 0x8f8), 0x8f8, 0x40);
            }
            case 4 -> {
                if (m.w(h0 + 0x8fa) == m.w(p + 0x44)) return;
                m.w(h0 + 0x463e, 0x16);
                m.w(p + 0x44, m.w(p + 0x44) + 1);
                firstLevel(p, m.w(p + 0x44));
                m.l(h0 + 0xb58e, h2 + 0xacc);
                if (m.w(p + 0x44) != 1) m.l(h0 + 0xb58e, h2 + 0xebc);
                upgradeEnd(p, h0 + 0x738, 0x30, 0x2d, m.uw(h0 + 0x8fa), 0x8fa, 0x44);
            }
            case 5 -> {
                if (m.w(h0 + 0x8fc) == m.w(p + 0x48)) return;
                m.w(p + 0x48, m.w(p + 0x48) + 1);
                firstLevel(p, m.w(p + 0x48));
                upgradeEnd(p, h0 + 0x73c, 0x30, 0x24, m.uw(h0 + 0x8fc), 0x8fc, 0x48);
            }
            case 6 -> {
                if (m.w(h0 + 0x8fe) == m.w(p + 0x4c)) return;
                m.w(p + 0x4c, m.w(p + 0x4c) + 1);
                resetGuns();
                firstLevel(p, m.w(p + 0x4c));
                m.w(p + 0x5c, 2);
                weaponColours(p);
                upgradeEnd(p, h0 + 0x740, 0x24, 0x21, m.uw(h0 + 0x8fe), 0x8fe, 0x4c);
            }
            case 7 -> {
                if (m.w(h0 + 0x900) == m.w(p + 0x50)) return;
                m.w(p + 0x50, m.w(p + 0x50) + 1);
                resetGuns();
                firstLevel(p, m.w(p + 0x50));
                m.w(p + 0x5c, 3);
                weaponColours(p);
                upgradeEnd(p, h0 + 0x744, 0x20, 0x22, m.uw(h0 + 0x900), 0x900, 0x50);
            }
            case 8 -> {
                if (m.w(h0 + 0x902) == m.w(p + 0x52)) return;
                m.w(p + 0x52, m.w(p + 0x52) + 1);
                resetBeam();
                m.w(p + 0x5c, 4);
                firstLevel(p, m.w(p + 0x52));
                weaponColours(p);
                upgradeEnd(p, h0 + 0x746, 0x30, 0x23, m.uw(h0 + 0x902), 0x902, 0x52);
            }
            case 9 -> {
                if (m.w(h0 + 0x685e) != 0 || m.w(p + 0x56) != 0) return;
                m.w(p + 0x56, m.w(p + 0x56) + 1);
                speakNow(h0 + 0x37ea);
                m.w(h0 + 0x3b8e, -1);
                m.w(p + 0x58, 0x4e2);
                int d1 = maxIcon(p);
                upgradeDone(p, -1, 0, 0, 0, d1);
            }
            default -> { }
        }
    }

    /** Fin commune : au plafond, image « MAX » ({@code h0_3bc6}), puis {@code h0_3b90}. */
    private int upgradeEnd(int p, int a6, int d5, int d6, int d7, int cap, int field) {
        int d1 = entryD1;
        if (m.w(h0 + cap) == m.w(p + field)) d1 = maxIcon(p);
        upgradeDone(p, d7, a6, d6, d5, d1);
        return d7;
    }

    /** {@code h0_3d06} : premier niveau d'une arme : un cran de SPEED en plus. */
    private void firstLevel(int p, int level) {
        if ((short) level != 1) return;
        m.w(p + 0x28, m.w(p + 0x28) + 1);
        m.w(p + 0x24, 1);
    }

    /** {@code h0_36f6} : annonce vocale immédiate. */
    private void speakNow(int a6) {
        m.w(h0 + 0x37b4, 0);
        m.l(h0 + 0x37b6, 0);
        m.l(h0 + 0x3790, a6);
        m.l(h0 + 0x378c, 0);
    }

    /** {@code h0_3b90} : annonce, réglages des tirs, images des tirs, curseur remis à zéro. */
    private void upgradeDone(int p, int d7, int a6, int d6, int d5, int d1) {
        upgradeAnnounce(d7, a6, d6, d5);
        shotSettings(p, d1);
        shotImages(p);
        m.w(p + 0x30, 0);
        m.w(h0 + 0x43a6, 4);
        if (m.u8(h0 + 0x27c) != 0) m.w(h0 + 0x43a6, 1);
    }

    /** {@code h0_3d1c} : bruit et annonce de l'amélioration (au plafond : son 1, sinon 0 ; SPEED : voix $1c). */
    private void upgradeAnnounce(int d7, int a6, int d6, int d5) {
        if (d7 == -1) return;
        if (a6 == h0 + 0x72c) {
            sound(1, 1);
            sound(0x1c, 2);
            return;
        }
        int msg;
        if (m.w(a6) == 1) {
            sound(0x10, 1);
            msg = h0 + 0x37d2;
        } else {
            sound((short) d7 == m.w(a6) ? 1 : 0, 1);
            msg = h0 + 0x37ba;
        }
        m.l(msg, d6);
        m.l(msg + 4, d5);
        speakNow(msg);
    }

    /** {@code h0_3dbc} : vitesse des tirs latéraux (+$44) et des tirs selon l'arme et son niveau ; bruit de tir. */
    private void shotSettings(int p, int d1) {
        int d0 = m.w(p + 0x44);
        if (d0 == 1) d1 = setw(d1, 8);
        if (d0 == 2) d1 = setw(d1, 0x10);
        for (int a : new int[]{0xbd5c, 0xbd9c, 0xbddc, 0xbe1c, 0xbe5c, 0xbe9c}) m.w(h0 + a, d1);
        int field, table;
        switch (m.w(p + 0x5c)) {
            case 1 -> { field = 0x3c; table = 0x3e8c; }
            case 2 -> { field = 0x4c; table = 0x3ea8; }
            case 3 -> { field = 0x50; table = 0x3ec4; }
            case 4 -> { field = 0x52; table = 0x3ee0; }
            default -> { return; }
        }
        int idx = (short) (2 * (short) (m.w(p + field) - 1));
        d1 = m.w(h0 + table + idx);
        int d2 = m.w(h0 + table + 0xe + idx);
        m.w(h0 + 0x44da, d2);
        for (int a : new int[]{0xbbdc, 0xbc1c, 0xbc5c, 0xbc9c, 0xbedc, 0xbf1c}) m.w(h0 + a, d1);
    }

    /** {@code h0_3efc} : images des tirs principaux et latéraux selon l'arme et son niveau. */
    private void shotImages(int p) {
        int field, table;
        switch (m.w(p + 0x5c)) {
            case 1 -> { field = 0x3c; table = 0x3f72; }
            case 2 -> { field = 0x4c; table = 0x3fa2; }
            case 3 -> { field = 0x50; table = 0x3fda; }
            case 4 -> { field = 0x52; table = 0x3ff2; }
            default -> { return; }
        }
        int d0 = (m.uw(p + field) - 1) & 0xffff;
        d0 <<= 3;
        int a = h0 + table + (short) d0;
        m.l(h0 + 0xc994, m.l(a));
        m.l(h0 + 0xc822, m.l(a + 4));
    }

    /** {@code h0_3bc6} : image « MAX » posée au blitter sur l'icône de l'amélioration ; renvoie d1 (source). */
    private int maxIcon(int p) {
        m.custom(0x96, 0x8400);
        m.customL(0x40, 0xdfc0000);
        m.customL(0x44, -1);
        m.custom(0x62, 0);
        m.customL(0x64, 0);
        int d0 = (short) ((m.uw(p + 0x30) * 0x114) & 0xffff);
        int d1 = h2 + 0x94ac + d0;
        m.customL(0x50, d1);
        m.customL(0x4c, h3 + 0x564b2);
        m.customL(0x54, h3 + 0x564b2);
        m.custom(0x58, 0x197);
        m.custom(0x96, 0x400);
        return d1;
    }

    /** {@code h0_c328} : tirs principaux et latéraux rangés hors de l'écran. */
    void resetGuns() {
        for (int a : new int[]{0xbbcc, 0xbc0c, 0xbc4c, 0xbc8c, 0xbdcc, 0xbe0c, 0xe7ce, 0xe834}) m.w(h0 + a, 0x190);
    }

    /** {@code h0_c2a4} : rayon remis à zéro, puis {@link #resetGuns}. */
    void resetBeam() {
        m.w(h0 + 0xcaf0, 0x32c8);
        m.w(h0 + 0xcadc, 0x32c8);
        m.w(h0 + 0xcade, 0x190);
        for (int a : new int[]{0xbf48, 0xbf88, 0xbfc8, 0xc008, 0xc048, 0xc088}) {
            m.w(h0 + a, m.w(h0 + a + 0x18));
            m.w(h0 + a + 4, m.w(h0 + a + 0x1a));
        }
        resetGuns();
    }

    /** {@code h0_43a8} : couleurs du panneau de l'arme (liste Copper) selon l'arme. */
    void weaponColours(int p) {
        int a0 = switch (m.w(p + 0x5c)) {
            case 1 -> h2 + 0x23e02;
            case 2 -> h2 + 0x23df6;
            case 3 -> h2 + 0x23dfa;
            case 4 -> h2 + 0x23dfe;
            default -> p;
        };
        for (int c : new int[]{0x23a22, 0x23c12, 0x23d42}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
    }

    // ------------------------------------------------------------------ fin de niveau

    /**
     * {@code h0_b3dc} (appel différé de la fin de niveau) : nouvelles images décompressées
     * ({@code h0_22226} → {@code h3_6c22}), plan de masque refait au blitter, tir rendu possible.
     */
    void endOfLevelGraphics() {
        unpack(h0 + 0x22226, h3 + 0x6c22);
        buildMask();
        frameWait.accept(8);                                             // durée sur le 68000 : 8 trames
        m.w(h0 + 0x2ee, 1);
    }

    /**
     * {@code h0_15016} : décompression « ATN! » (Imploder) : le bloc compressé est recopié à la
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

    /** {@code h0_d1cc} : plan {@code h3_5a2} effacé, puis OU des 5 plans de {@code h3_6c22} (masque, h0_d864). */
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
     * {@code h0_20e2} (interruption audio, vecteur $70) : voix en flux : le tampon de $100 octets qui
     * vient d'être joué ({@code h3_0} / {@code h3_100}, en alternance) est rempli avec la suite de
     * l'échantillon ; en fin d'échantillon, la voie 2 est rendue silencieuse.
     */
    public void audioInterrupt() {
        if ((m.uw(0xdff01e) & 0x400) != 0) {
            int a0 = h0 + 0x2432, a1 = h3;
            int left = m.l(a0 + 2);
            if (left < 0) {
                m.customL(0xc0, h3 + 0x200);
                m.custom(0xc4, 1);
                m.custom(0xc8, 0);
                m.custom(0x9a, 0x200);
                m.w(h0 + 0x2448, 0);
            } else {
                m.w(a0, ~m.w(a0));
                if (m.w(a0) != 0) a1 += 0x100;
                m.customL(0xc0, a1);
                int a2 = m.l(a0 + 6);
                m.l(a0 + 6, m.l(a0 + 6) + 0x100);
                m.l(a0 + 2, m.l(a0 + 2) - 0x100);
                if (m.l(a0 + 2) >= 0) {
                    for (int i = 0; i < 0x100; i += 4) m.l(a1 + i, m.l(a2 + i));
                } else {                                                   // h0_21b4 : dernier morceau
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
            m.l(h0 + 0x2018, 0);
        }
        m.custom(0x9c, 0x200);
    }

    /** {@code h2_23e} : interruption Copper (ligne $F0). */
    public void copperInterrupt() {
        music();
        stars();
        if (m.w(h0 + 0x2bc) == 0) {
            movePlayer();
            statusSprites();
            sideLasers();
            swapScreens();
            if (m.w(h0 + 0x28c) != 0) {
                scroll();
                columnStep();
            }
        }
        m.custom(0x9c, 0x10);
    }

    /** {@code h2_17e} : VBL. */
    public void verticalBlank() {
        m.w(h0 + 0x298, -1);
        m.w(h0 + 0x27e, ~m.w(h0 + 0x27e));
        if (m.w(h0 + 0x27e) != 0) {
            m.w(h0 + 0x282, -1);
            m.w(h0 + 0x3650, 1);
        }
        if (m.w(h0 + 0x290) == 1) keyboard();
        if (m.w(h0 + 0x28c) != 0) {
            steer();
            speechQueue();
            if (m.w(h0 + 0x1fa6) != 0) m.w(h0 + 0x1fa6, m.w(h0 + 0x1fa6) - 1);
            demoUpgrade();
            recoil();
            wiggle();
        }
        fadeStep();
        fadeSmooth();
        fadeOut();
        weaponPanelDelay();
        m.w(h0 + 0x290, m.w(h0 + 0x290) + 1);
        if ((short) (m.w(h0 + 0x290) - 2) >= 0) {
            m.w(h0 + 0x290, 0);
            m.w(h0 + 0x294, 1);
        }
        int next = m.l(h0 + 0x288);
        if (next == h0 + 0x2c92) musicNotes();
        else if (next != h0 + 0x94) throw new Untranslated(String.format("h0_%x (VBL)", next - h0));
        soundUpdate();
        speechEnd();
        m.custom(0x9c, 0x20);
    }

    /**
     * Une itération de la boucle principale ({@code h0_930}-{@code h0_a44}), quand la VBL l'a
     * libérée. Renvoie 0 pour continuer, 1 si la boucle se termine ({@code rts}), 2 pour Échap
     * ({@code jmp h0_70}).
     */
    public int mainIteration() {
        if (m.w(h0 + 0x2b0) == 0) m.w(h0 + 0x2b0, -1);
        for (int r : new int[]{0xb4e2, 0x12b4, 0x120c, 0xc0d0, 0x1328, 0x4d84, 0x47b8, 0x4a70, 0xede, 0xd490,
                0x181c, 0x400a, 0x4dce, 0xafe}) {
            if (!system(h0 + r)) throw new Untranslated(untranslated);
        }
        if (m.l(h0 + 0x2e0) >= 0) {
            m.l(h0 + 0x2e0, m.l(h0 + 0x2e0) - 1);
            if (m.l(h0 + 0x2e0) == 0) {                                    // h0_b6e : fin du niveau
                m.l(h0 + 0x2e0, -1);
                m.w(h0 + 0x774, 1);
                m.w(h0 + 0x2a2, 1);
                return 1;
            }
        }
        if (m.w(h0 + 0x2a2) != 0) return 1;
        if (m.l(h0 + 0x2d8) != 0) return 0;
        boolean activate = m.l(h0 + 0x2c6) - 4 >= 0;
        if (!activate) {
            switch (m.u8(h0 + 0x27c)) {
                case 0x40 -> activate = true;
                case 0x45 -> {                                             // Échap : abandon
                    m.w(h0 + 0x28c, 0);
                    return 2;
                }
                case 0x20 -> {                                             // A : h0_a5c
                    m.w(h0 + 0x2f2, 0);
                    m.w(h0 + 0x2f0, m.w(h0 + 0x2f0) != 0 ? 0 : 1);
                    m.l(h0 + 0x44fc, 0x10);                               // h0_44dc
                    if (m.w(h0 + 0x2f0) != 0) m.l(h0 + 0x44fc, 0x4c4b400);
                    return 0;
                }
                case 0x42 -> {                                             // TAB : h0_a82
                    toggleCopperPart();
                    m.w(h0 + 0x2e4, m.w(h0 + 0xd00));
                    m.w(h0 + 0x2e6, m.w(h0 + 0x2ba));
                    return 0;
                }
                case 0x50 -> {                                             // F1 : h0_a48 (triche)
                    if (m.w(h0 + 0x2cc) != 0) m.w(h0 + 0x2ce, ~m.w(h0 + 0x2ce));
                    return 0;
                }
                case 0x19 -> {                                             // P : h0_1d9e
                    pause();
                    return 0;
                }
                case 0x21 -> {                                             // S : h0_aa6
                    m.w(h0 + 0x2ba, ~m.w(h0 + 0x2ba));
                    copperCopy();
                    m.w(h0 + 0x2e4, m.w(h0 + 0xd00));
                    m.w(h0 + 0x2e6, m.w(h0 + 0x2ba));
                    return 0;
                }
                case 0x59 -> {                                             // F10 : h0_ad8, hors chargeur seulement
                    if (m.w(h0 + 0xce) != 0) return 0;
                    m.w(h0 + 0x28c, 0);
                    return 2;
                }
                default -> activate = (m.cia(0xbfe001) & 0x40) == 0 || (m.uw(0xdff016) & 0x400) == 0
                        || (m.uw(0xdff016) & 0x4000) == 0 || (m.uw(0xdff016) & 0x400) == 0;   // btst #6 sur l'octet haut = bit 14
            }
        }
        if (activate) {
            m.l(h0 + 0x2c6, 0);
            activateUpgrade();
        }
        return 0;
    }


    /**
     * {@code h0_1d9e} : pause : interruptions et trois voies coupées, sprites effacés, « PAUSE » posé
     * au blitter dans le panneau, puis attente du tir (manette 2) ou de la touche P.
     */
    void pause() {
        m.custom(0x9a, 0x4000);
        m.custom(0x96, 7);
        m.w(h0 + 0x28c, 0);
        m.w(h0 + 0x2bc, 1);
        for (int i = 0; i < 0x5c; i++) m.l(h3 + 0x404 + 4 * i, 0);
        m.custom(0x96, 0x8400);
        m.custom(0x42, 0);
        m.custom(0x40, ((m.w(h0 + 0x2a4) & 0xf) << 12) | 0x9f0);
        m.customL(0x44, 0xffff0000);
        m.custom(0x64, 0);
        m.custom(0x66, 6);
        m.customL(0x50, h2 + 0x13ec);
        m.customL(0x54, h3 + 0x436);
        m.custom(0x58, 0x214);
        m.custom(0x96, 0x400);
        m.b(h0 + 0x27c, 0);
        if (!framesRun) throw new Untranslated("pause hors moteur");
        while ((m.cia(0xbfe001) & 0x80) != 0 && m.u8(h0 + 0x27c) != 0x19) frameWait.accept(1);
        m.w(h0 + 0x28c, 1);
        m.w(h0 + 0x2bc, 0);
        m.custom(0x9a, 0xc000);
        interruptsOn.run();
    }

    /** {@code h0_904} : début de chaque tour de la boucle principale (avant l'attente de la VBL). */
    public void mainPreamble() {
        m.custom(0x9a, 0xc000);
        m.b(h0 + 0x27c, 0);
        m.w(h0 + 0x28c, 1);
        m.w(h0 + 0x294, 0);
    }

    // ------------------------------------------------------------------ destruction du vaisseau

    /**
     * {@code h0_1328} (boucle principale) : vaisseau détruit ({@code h0_75c}) : au premier tour,
     * explosion et trois éclats ; ensuite le vaisseau tombe (accélération) en laissant une traînée,
     * puis se brise en trois morceaux ({@code h0_1514}).
     */
    void death() {
        if (m.w(h0 + 0x75c) == 0 || m.w(h0 + 0x760) != 0) return;
        m.w(h0 + 0x29e, 0);
        m.w(h0 + 0x173e, m.w(h0 + 0x173e) + 1);
        if (m.w(h0 + 0x173e) == 1) { deathStart(); return; }
        m.w(h0 + 0x13e0, ~m.w(h0 + 0x13e0));
        if (m.w(h0 + 0x13e0) != 0) m.w(h0 + 0x1726, m.w(h0 + 0x1726) + 1);
        m.w(h0 + 0x172a, m.w(h0 + 0x172a) - 1);
        if (m.w(h0 + 0x172a) < 0) {
            m.w(h0 + 0x1728, m.w(h0 + 0x1728) + 1);
            m.w(h0 + 0x172a, 6);
        }
        m.w(h0 + 0x6fa, m.w(h0 + 0x6fa) + m.w(h0 + 0x1726));
        m.w(h0 + SHIP_SPRITE, m.w(h0 + SHIP_SPRITE) + m.w(h0 + 0x1728));
        if ((short) (m.w(h0 + 0x6fa) - 0x100) < 0 && m.w(h0 + 0x75c) != 2) {
            m.w(h0 + 0x1744, m.w(h0 + 0x6f4));
            m.w(h0 + 0x1746, m.w(h0 + 0x6fa));
            for (int a = h0 + 0x1760, i = 0; i < 7; i++, a -= 4) m.l(a, m.l(a - 4));
            return;
        }
        m.w(h0 + 0x75c, 0);                                               // h0_13e2 : le vaisseau se brise
        m.w(h0 + 0x760, 1);
        m.w(h0 + 0x4b60, 1);
        short x = m.w(h0 + 0x6f4), y = m.w(h0 + 0x6f8);
        int o = m.l(h0 + 0x1734);
        if (o != 0) {
            m.l(o, h0 + 0x1514);
            m.w(o + 0x12, -6); m.w(o + 0x14, 3);
            m.w(o + 0x1a, x - 4); m.w(o + 0x1c, y - 8);
            picture(o, 0x14b36);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x173c, m.w(h0 + 0x173c) + 1);
        }
        o = m.l(h0 + 0x1730);
        if (o != 0) {
            m.l(o, h0 + 0x1514);
            m.w(o + 0x1a, m.w(h0 + 0x6f4) + 8); m.w(o + 0x1c, m.w(h0 + 0x6f8) - 0x10);
            m.w(o + 0x12, 0); m.w(o + 0x14, -6);
            picture(o, 0x14c0e);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x173c, m.w(h0 + 0x173c) + 1);
        }
        o = m.l(h0 + 0x1738);
        if (o != 0) {
            m.l(o, h0 + 0x1514);
            sound(0x14, 0);
            m.w(o + 0x1a, m.w(h0 + 0x6f4) + 0x14); m.w(o + 0x1c, m.w(h0 + 0x6f8) - 8);
            m.w(o + 0x12, 6); m.w(o + 0x14, 3);
            picture(o, 0x14baa);
            m.w(o + 0x46, 0x10);
            m.w(h0 + 0x173c, m.w(h0 + 0x173c) + 1);
        }
    }

    /** {@code h0_1558} : début de l'explosion : bruits, panneau effacé, traînée, trois éclats ({@code h0_6a7c}). */
    private void deathStart() {
        sound(0x13, 0);
        sound(0x13, 1);
        int a0 = m.l(h0 + 0x784);
        for (int i = 0; i < 0x114; i++) m.b(a0 + i, 0);
        for (int i = 0; i < 0x114; i++) m.b(h3 + 0x564b2 + i, 0);
        m.w(h0 + 0x173c, 0);
        m.w(h0 + 0x1726, -8);
        m.w(h0 + 0x1728, 0);
        m.w(h0 + 0x172a, 0);
        m.w(h0 + 0x70c, 0);
        m.w(h0 + 0x710, 0);
        m.l(h0 + 0x1730, 0); m.l(h0 + 0x1734, 0); m.l(h0 + 0x1738, 0);
        m.l(h0 + 0x172c, h0 + 0x1784);
        short x = m.w(h0 + 0x6f4), y = m.w(h0 + 0x6fa);
        for (int i = 0; i < 8; i++) { m.w(h0 + 0x1744 + 4 * i, x); m.w(h0 + 0x1746 + 4 * i, y); }
        m.custom(0x9a, 0x4000);
        m.w(h0 + 0x75c, 0);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) + 3);
        if ((short) (m.w(h0 + MAX_OBJECTS) - 0x10) >= 0) m.w(h0 + MAX_OBJECTS, 0x10);
        pieces:
        while (true) {
            m.l(h0 + 0x1730, 0); m.l(h0 + 0x1734, 0); m.l(h0 + 0x1738, 0);
            m.l(h0 + 0x1740, h0 + 0x1744);
            for (int slot : new int[]{0x1730, 0x1734, 0x1738}) {
                int obj = create(m.w(h0 + 0x6f4), m.w(h0 + 0x6f8), h0 + 0x6a7c, 0);
                if (obj < 0) {                                          // h0_16e0 : pas de place
                    makeRoom();
                    continue pieces;
                }
                m.l(h0 + slot, obj);
            }
            break;
        }
        m.w(h0 + 0x75c, 1);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) - 3);
        m.custom(0x9a, 0xc000);
    }

    /** {@code h0_16e0} : place pour les éclats : les trois derniers objets (en partant de la fin des emplacements) sont retirés, limite remise à 16. */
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

    /** {@code h0_1790} : éclat de la traînée : image suivante, position suivante de la traînée. */
    void trailInit(int obj) {
        int a2 = m.l(h0 + 0x172c);
        m.l(m.l(obj + 0x1e) + 0x2a, m.l(a2));
        m.l(h0 + 0x172c, a2 + 4);
        m.w(obj + 0x46, 0x10);
        m.l(obj + 0x3e, m.l(h0 + 0x1740));
        m.l(h0 + 0x1740, m.l(h0 + 0x1740) + 8);
    }

    /** {@code h0_17c0} : éclat de la traînée : suit une position passée du vaisseau ; bruits au hasard. */
    void trail(int obj) {
        m.l(obj + 0x1a, m.l(m.l(obj + 0x3e) + 4));
        show(obj);
        m.l(h0 + 0x13dc, m.l(h0 + 0x13dc) - 1);
        if (m.l(h0 + 0x13dc) >= 0) return;
        m.l(h0 + 0x13dc, (short) random(0x10));
        int n = (short) (random(2) + 0x12);
        m.w(h0 + 0x181a, ~m.w(h0 + 0x181a));
        sound(n, m.w(h0 + 0x181a) != 0 ? 1 : 0);
    }

    /** {@code h0_1514} : morceau du vaisseau ; quand le dernier disparaît : vie suivante ou fin de partie. */
    void shipPiece(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) {
            m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
            m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
            show(obj);
            return;
        }
        remove(obj);
        m.w(h0 + 0x173c, m.w(h0 + 0x173c) - 1);
        if (m.w(h0 + 0x173c) != 0) return;
        lifeLost();
    }

    /** {@code h0_15326} : attend la VBL suivante ({@code h0_298}). */
    void waitVbl() {
        if (!framesRun) throw new Untranslated("attente de la VBL hors moteur");
        while (m.w(h0 + 0x298) == 0) frameWait.accept(1);
        m.w(h0 + 0x298, 0);
    }

    /**
     * {@code h0_aa40} : vie suivante (armes réduites, la boucle principale se termine et le niveau
     * reprend au dernier point de passage), ou GAME OVER : sprite « GAME OVER », attente de 250
     * trames ou du tir.
     */
    void lifeLost() {
        if (m.w(h0 + 0x76c) != 0) {
            respawnWeapons();
            m.w(h0 + 0x76c, m.w(h0 + 0x76c) - 1);
            m.w(h0 + 0x2a2, 1);
            clearPanel();
            return;
        }
        if (m.l(h0 + 0x2d8) == 0) {
            m.w(h0 + 0x28c, 0);
            waitVbl();
            m.w(h0 + 0xd4bc, -1);
            m.w(h0 + 0x29c, 0);
            int a0 = h2 + 0x23e12;
            for (int c : new int[]{0x23a22, 0x23c12, 0x23d42}) {
                m.w(h2 + c + 2, m.w(a0));
                m.w(h2 + c + 6, m.w(a0 + 2));
            }
            int sprite = h0 + 0xe49c;
            m.l(sprite + 0x2a, h0 + (m.w(h0 + 0x768) == 1 ? 0x134e2 : 0x134ee));
            for (int i = 0; i < 2; i++) {
                m.w(sprite, scrollX() + 0x60);
                m.w(sprite + 2, (short) divu(m.l(h0 + 0x2b6), 0x2e) + 0x80);
                drawObjects();
            }
            for (int d1 = 0xfa; d1 != 0; d1--) {
                waitVbl();
                if (((m.cia(0xbfe001) >>> (m.l(h0 + 0x700) & 7)) & 1) == 0) break;
            }
        }
        m.w(h0 + 0x28c, 1);
        m.w(h0 + 0x2a2, 1);
        clearPanel();
        m.w(h0 + 0x76c, -1);
    }

    /** {@code h0_ca4} : panneau d'arme effacé ({@code h3_404}, $19e octets). */
    void clearPanel() {
        for (int i = 0; i < 0x19e; i++) m.b(h3 + 0x404 + i, 0);
    }

    /** {@code h0_ab74} : vie suivante : SPEED et armes reviennent un ou deux crans en arrière selon le vaisseau. */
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
        lowerTo(d0, 0x730);
        lowerTo(0, 0x734);
        lowerTo(1, 0x73c);
        lowerTo(1, 0x738);
        lowerTo(2, 0x740);
        lowerTo(1, 0x744);
        lowerTo(1, 0x746);
        short w = m.w(p + 0x5c);
        if (w == 1) return;
        if (w == 4 && m.w(p + 0x52) == 0) m.w(p + 0x5c, 3);
        if (m.w(p + 0x5c) == 3 && m.w(p + 0x50) == 0) m.w(p + 0x5c, 2);
        if (m.w(p + 0x5c) == 2 && m.w(p + 0x4c) == 0) m.w(p + 0x5c, 1);
    }

    /** {@code h0_acbe} : un cran de moins, sans descendre sous {@code min}. */
    private void lowerTo(int min, int field) {
        m.w(h0 + field, m.w(h0 + field) - 1);
        if ((short) ((short) min - m.w(h0 + field)) < 0) return;
        m.w(h0 + field, min);
    }

    /** d0 à l'entrée de la routine système en cours (reste de registres, voir {@link #entryD1}) */
    public int entryD0;

    // ------------------------------------------------------------------ reprise du niveau


    /**
     * {@code h0_5e} : fin de la boucle principale : joueur sauvegardé ; s'il reste des vies, le niveau
     * reprend ({@code h0_b8a} puis {@code h0_26}) ; sinon (fin de partie, niveau fini) le 68000
     * continue à l'adresse renvoyée.
     */
    public int afterMainLoop() {
        savePlayer();
        if (m.w(h0 + 0x36c) < 0 && m.w(h0 + 0x56c) < 0) return 0x6a;   // h0_b16 : plus personne
        levelReset();
        m.w(h0 + 0x28c, 0);
        int d1 = 0;
        // h0_26
        choosePlayer();
        if (m.w(h0 + 0x774) != 0) return 0x70;                            // h0_b5c : niveau fini
        d1 = levelRestart();
        m.w(h0 + 0x2ca, 0);
        shotSettings(h0 + PLAYER, d1);
        getReady();
        weaponColours(h0 + PLAYER);
        return RESTART;
    }

    /** {@code h0_d200} : panneau d'arme et structure du joueur sauvegardés. */
    void savePlayer() {
        int a1 = m.l(h0 + 0x784);
        for (int i = 0; i < 0x114; i++) m.b(a1 + i, m.u8(h3 + 0x564b2 + i));
        int dst = h0 + (m.w(h0 + PLAYER + 0x74) == 2 ? 0x4f4 : 0x2f4);
        copyLongs(h0 + PLAYER, dst, 0x80);
    }

    private void copyLongs(int src, int dst, int n) {
        for (int i = 0; i < n * 4; i += 4) m.l(dst + i, m.l(src + i));
    }

    /** {@code h0_d240} : joueur suivant (deux joueurs : alternance, en sautant celui qui n'a plus de vies). */
    void choosePlayer() {
        m.w(h0 + 0x2e8, ~m.w(h0 + 0x2e8));
        int a0, a1;
        if (m.w(h0 + 0x2e8) != 0) { a0 = h0 + 0x2f4; a1 = h0 + 0x4f4; } else { a0 = h0 + 0x4f4; a1 = h0 + 0x2f4; }
        if ((m.w(a0 + 0x80) != 0 || m.w(a0 + 0x78) < 0) && m.w(a1 + 0x78) >= 0) a0 = a1;
        copyLongs(a0, h0 + PLAYER, 0x80);
    }

    /** {@code h0_b8a} : jeu arrêté, musique coupée, objets effacés, fondu au noir. */
    void levelReset() {
        m.w(h0 + 0x29e, 0);
        m.w(h0 + 0x29c, 0);
        m.w(h0 + 0x28c, 0);
        musicStop();
        clearObjectsDisplay();
        m.w(h0 + 0x2ba, -1);
        m.w(h0 + 0xd00, -1);
        copperCopy();
        m.l(h2 + 0x23c5e, -2);
        waitVbl();
        m.w(h0 + FADE_RATE, 1);
        fadeOutSetup(h2 + 0x23a0a, 0x20);
        waitFade();
        m.customL(0x80, h2 + 0x23de6);
        m.l(h0 + 0x26c, h2 + 0x23de6);
    }

    /** {@code h0_201c} : musique arrêtée (vecteur audio rendu, volumes à zéro). */
    void musicStop() {
        if (m.w(h0 + 0x286) == 0 || m.w(h0 + 0xd0) != 2) return;
        m.w(h0 + 0x286, 0);
        m.l(0x70, m.l(h0 + 0x243c));
        m.custom(0x9a, 0x780);
        for (int r : new int[]{0xa8, 0xb8, 0xc8, 0xd8}) m.custom(r, 0);
        m.custom(0x96, 0xf);
    }

    /** {@code h0_2044} : musique (re)lancée. */
    void musicStart() {
        if (m.w(h0 + 0x286) != 0 || m.w(h0 + 0xd0) != 2) return;
        m.custom(0x9a, 0x4000);                                           // h0_2092
        for (int i = 0; i < 0x81 * 4; i += 4) m.l(h3 + i, 0);
        m.custom(0x9a, 0x780);
        int d0 = m.l(0x70);
        if (d0 != h0 + 0x20e2) {
            m.l(0x70, h0 + 0x20e2);
            m.l(h0 + 0x243c, d0);
        }
        m.custom(0x9a, 0xc000);
        musicInit();
        m.w(h0 + 0x286, 1);
    }

    /** {@code h0_2ada} : pointeurs des 7 instruments du morceau ({@code h2_173cc}). */
    void musicInit() {
        m.w(h0 + 0x37b4, 0);
        m.w(h0 + 0x2448, 0);
        int a0 = h2 + 0x173cc, a1 = h2 + SONG;
        m.b(h0 + 0x307d, 0);
        m.b(h0 + 0x307d, m.u8(a1 + 0x1d));
        int d0 = 0x200, d2 = 1;
        int n = (m.uw(a1 + 0x1e) * 4) & 0xffff;
        for (int i = (n - 1) & 0xffff; ; i--) {
            if ((short) ((short) d2 - m.w(a1 + (short) d0)) < 0) d2 = m.w(a1 + (short) d0);
            d0 += 4;
            if (i == 0) break;
        }
        int d1 = m.uw(a1 + 0x1e) * 0x10;
        d0 = 0x200 + (d2 & 0xffff) * 0x30 + d1 + (h2 + SONG);
        m.l(h0 + 0x3082, d0);
        d0 += m.u8(h0 + 0x307d) << 6;
        a1 += 0x20;
        for (int i = 0; i < 7; i++, a0 += 4, a1 += 0x20) {
            m.l(a0, d0);
            d0 += (m.uw(a1 + 0x18) * 2);
        }
    }

    /** {@code h0_d472} : entrées d'affichage rangées hors écran, dessinées dans les deux écrans. */
    void clearObjectsDisplay() {
        for (int pass = 0; pass < 2; pass++) {
            for (int a0 = h0 + 0xddcc; ; ) {                              // h0_d458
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

    /** {@code h0_1534c} : attend la fin du fondu de couleurs. */
    void waitFade() {
        while (m.w(h0 + FADE_DONE) == 0) {
            if (!framesRun) throw new Untranslated("attente du fondu hors moteur");
            frameWait.accept(1);
        }
    }

    /** {@code h0_15734} : fondu vers le noir (mode 3) des {@code n} couleurs de la liste Copper {@code a0}. */
    void fadeOutSetup(int a0, int n) {
        m.w(h0 + FADE_MODE, 3);
        for (int i = 0; i < 0x30 * 4; i += 4) m.l(h0 + 0x15a90 + i, 0);
        int a2 = a0 + 2, a3 = h0 + 0x159d0;
        for (int i = 0; i < n; i++, a2 += 4) {
            int c = m.uw(a2);
            m.w(a3, (short) divu(c & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 4) & 0xf00, 0xf)); a3 += 2;
            m.w(a3, (short) divu((c << 8) & 0xf00, 0xf)); a3 += 2;
        }
        a3 = h0 + 0x15a90;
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

    /** {@code h0_1553c} : fondu (mode 2) vers les couleurs {@code target} dans la liste Copper {@code a0}. */
    void fadeInSetup(int a0, int target, int n) {
        m.w(h0 + FADE_MODE, 2);
        for (int i = 0; i < 0x30 * 4; i += 4) m.l(h0 + 0x15a90 + i, 0);
        int a2 = target, a3 = h0 + 0x159d0;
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
     * {@code h0_ae8a} : remise en état du niveau au dernier point de passage : compteurs, musique,
     * joueur, ennemis, nouvelles images, objets, panneau, défilement ({@code h0_603e}), couleurs,
     * sprites, scores. Renvoie d1 (reste de registres que {@code h0_3dbc} réutilise).
     */
    int levelRestart() {
        int p = h0 + PLAYER;
        shipAnimation(); shipAnimation(); shipAnimation();
        m.l(h0 + 0x2be, 0); m.l(h0 + 0x2c2, 0); m.l(h0 + 0x2c6, 0);
        m.w(h0 + 0x685e, 0);
        m.l(h2 + 0x23c42, 0x960020);
        for (int a : new int[]{0x1f92, 0x1fa6, 0x43a6, 0x3b8e, 0x37b4, 0x2448}) m.w(h0 + a, 0);
        m.l(h0 + 0xde34, 0);
        m.w(h0 + 0x4d38, 0);
        m.w(h0 + 0x55ec, -1);                                             // h0_6946
        nextWave();
        m.w(h0 + 0x2ee, 1);
        m.w(h0 + 0x3074, 1);
        m.b(h0 + 0x3076, 0);
        musicStart();
        playerReset(p);
        if (m.l(h0 + 0x2d8) != 0) m.w(p + 0x78, 0);
        enemyReset();
        unpack(h0 + 0x18176, h3 + 0x6c22);                                // h0_b3c4
        buildMask();
        frameWait.accept(UNPACK_FRAMES + unpackLate);
        unpackLate = 0;
        m.l(h0 + 0x2e0, -1);
        m.w(h0 + 0x29c, 0); m.w(h0 + 0x173e, 0); m.w(h0 + 0x4b60, 0); m.w(h0 + 0x2a2, 0);
        for (int i = 0; i < 0x28; i++) m.b(h0 + 0x42504 + i, 0);
        m.w(h0 + 0x2a2, 0);
        objectsReset();
        panelGraphics();
        int start = m.w(h0 + 0x770);
        if (m.w(h0 + 0x2dc) != 0 || m.l(h0 + 0x2d8) != 0) start = 0x1b10;
        scrollInit(start);
        m.w(h0 + FADE_RATE, 1);
        fadeInSetup(h2 + 0x23a0a, h2 + 0x23e06, 0x20);
        shipSpriteReset();
        shotsReset();
        shotImages(p);
        m.w(h0 + 0xd00, m.w(h0 + 0x2e4));
        m.w(h0 + 0x2ba, m.w(h0 + 0x2e6));
        panelColours();
        copperCopy();
        if (m.w(h0 + 0x2ba) == 0) {
            m.l(h2 + 0x23c56, 0x980000); m.l(h2 + 0x23c5a, 0x980000); m.l(h2 + 0x23c5e, 0x980000);
        } else m.l(h2 + 0x23c5e, -2);
        hiscorePanel();
        shipGraphics();
        m.customL(0x80, h2 + 0x23946);
        m.l(h0 + 0x26c, h2 + 0x23946);
        weaponPanel();
        craftCaps();
        if (m.w(h0 + 0x738) != 0) m.w(h0 + 0x463e, 0x16);
        return scorePanels();
    }

    /** durées sur le 68000 des longues routines de la reprise (mesurées), rendues par le moteur */
    static final int UNPACK_FRAMES = 11, SCROLL_INIT_FRAMES = 1;
    /**
     * trame de plus pour le décompactage du premier démarrage : il commence alors au milieu d'une
     * trame (après {@code h0_d0c6}), non au début, et finit donc une trame plus tard
     */
    private int unpackLate;

    /** {@code h0_d39e} : vaisseau au point de départ, compteurs remis à zéro. */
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

    /** {@code h0_b3fc} : variables des ennemis et du boss remises à zéro. */
    void enemyReset() {
        for (int a : new int[]{0x67c2, 0x9c6a, 0x8a2a, 0x8c58}) m.w(h0 + a, 0);
        m.l(h0 + 0x8c5a, h0 + 0x8c5e);
        m.l(h0 + 0x8c9a, 0);
        m.w(h0 + 0x8c9e, 0);
        m.w(h0 + 0x9c64, 0);
        m.l(h0 + 0x9c66, 0);
        for (int a : new int[]{0xa650, 0xa6c4, 0xa6c6, 0xa6c8, 0xa6ca, 0xa6cc, 0xa6ce, 0xa6d0}) m.w(h0 + a, 0);
        m.l(h0 + 0xa6d2, 0); m.l(h0 + 0xa6d6, 0); m.l(h0 + 0xa6da, 0);
        m.w(h0 + 0x64f4, 0);
    }

    /** {@code h0_4d44} : tous les objets retirés, leurs structures effacées, affichage nettoyé. */
    void objectsReset() {
        for (int i = 0; i < 16; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0) remove(obj);
        }
        for (int i = 0; i < 0x580; i++) m.b(h0 + OBJECTS + i, 0);
        clearObjectsDisplay();
    }

    /** {@code h0_14f40} : panneau d'arme (images, pointeurs Copper, couleurs). */
    void panelGraphics() {
        for (int i = 0; i < 0x450; i += 4) m.l(h3 + 0x56176 + i, m.l(h0 + 0x49f00 + i));
        int a0 = m.l(h0 + 0x784);
        for (int i = 0; i < 0x114; i++) m.b(h3 + 0x564b2 + i, m.u8(a0 + i));
        int c = h2 + 0x23c72, d0 = h3 + 0x56174;
        for (int i = 0; i < 4; i++, c += 8, d0 += 0x114) {
            m.w(c + 6, d0);
            m.w(c + 2, d0 >>> 16);
        }
        copperColours(h2 + 0x23e86, h2 + 0x23c92, 16);
    }

    /** {@code h0_1552c} : couleurs recopiées dans une liste Copper (un mot sur deux), puis partout. */
    void copperColours(int src, int dst, int n) {
        dst += 2;
        for (int i = 0; i < (n & 0xff); i++, src += 2, dst += 4) m.w(dst, m.w(src));
        copperColours();
    }

    /** {@code h0_b4b2} : couleurs et plan du panneau d'état. */
    void panelColours() {
        copperColours(h2 + 0x23e46, h2 + 0x23726, 0x20);
        int a0 = h2 + 0x2371e, d0 = h3 + 0x404;
        m.w(a0 + 6, d0);
        m.w(a0 + 2, d0 >>> 16);
    }

    /** {@code h0_603e} : défilement repris à la position {@code start} (800 pas d'avance, cases recopiées). */
    void scrollInit(int start) {
        m.l(h0 + 0x60be, 0); m.l(h0 + 0x60c6, 0); m.l(h0 + 0x60ca, 0); m.l(h0 + 0x60d2, 0);
        m.w(h0 + 0x2ac, 0); m.w(h0 + 0x2ae, 0); m.w(h0 + 0x2a4, 0); m.w(h0 + 0x2b0, 0);
        m.w(h0 + 0x2a8, start);
        short saved = m.w(h0 + 0x29c);
        m.w(h0 + 0x29c, 1);
        m.l(h0 + 0x60c2, h0 + 0x42504 + ((start >>> 4) << 1));
        m.l(h0 + 0x60ce, 0x2c);
        for (int i = 0; i < 0x320; i++) {
            scroll();
            columnStep();
        }
        m.w(h0 + 0x29c, saved);
        frameWait.accept(SCROLL_INIT_FRAMES);
    }

    /** {@code h0_d3fe} : sprites du vaisseau rangés à gauche, barre d'état. */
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

    /** {@code h0_14c62} : pointeurs d'images d'un sprite dans sa liste Copper. */
    void spriteInit(int a0) {
        if (m.l(a0 + 0x10) != 0) throw new Untranslated("h0_14c84 (sprite animé)");
        int d0 = m.l(a0 + 0xc), a1 = m.l(a0 + 8);
        m.w(a1 + 0xe, m.w(a1 + 0xe) | m.w(a0 + 6));
        m.w(a1 + 6, d0);
        m.w(a1 + 2, d0 >>> 16);
    }

    /** {@code h0_bba0} : un tir rangé (structure, position de départ, image). */
    private void shot(int a0, int a1, int d0, int d1, int d2, int d7) {
        m.w(a0, d1);
        m.w(a0 + 4, d2);
        m.w(a0 + 0x18, d1);
        m.w(a0 + 0x1a, d2);
        m.w(a0 + 4, 0x150);
        m.l(a0 + 8, a1);
        m.w(a0 + 0xc, 0);
        m.w(a0 + 0x10, d0);
        m.w(a0 + 0x14, d7);
    }

    /** {@code h0_b9a2} : tous les tirs du joueur rangés, missiles et rayon remis à zéro, sprites d'option. */
    void shotsReset() {
        int[][] a = {{0xbbc8, 0xe49c, -1}, {0xbc08, 0xe502, 0}, {0xbc48, 0xe568, 1}, {0xbc88, 0xe5ce, 0},
                {0xbec8, 0xe700, -16}, {0xbf08, 0xe766, 0x10}};
        for (int[] s : a) shot(h0 + s[0], h0 + s[1], s[2], 0x3e80, 0x12c, 8);
        for (int[] s : new int[][]{{0xbcc8, 0xe634}, {0xbd08, 0xe69a}, {0xbd48, 0xe7cc}, {0xbd88, 0xe832}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 0x20);
        shot(h0 + 0xbdc8, h0 + 0x14dc0, 0, 0, -20, 8);
        shot(h0 + 0xbe08, h0 + 0x14ddc, 0, 0, -20, 8);
        shot(h0 + 0xbe48, h0 + 0x14df8, 0, 0, 0x12c, 8);
        shot(h0 + 0xbe88, h0 + 0x14e14, 0, 0, 0x12c, 8);
        m.l(h0 + 0xc0c8, 0);
        m.w(h0 + 0xce46, 1);
        m.w(h0 + 0xce62, 0x3e80);
        m.w(h0 + 0xce64, 0xa0);
        m.l(h0 + 0xce6e, 1);
        m.w(h0 + 0xce96, 0);
        m.l(h0 + 0xce66, h0 + 0xcea0);
        for (int e : new int[]{0xe634, 0xe69a, 0xe7cc, 0xe832}) m.w(h0 + e, 0x7d00);
        m.l(h0 + 0xc994, h0 + 0x138c6);
        optionSprites();
        for (int[] s : new int[][]{{0xbf48, 0xe49c}, {0xbf88, 0xe502}, {0xbfc8, 0xe568}, {0xc008, 0xe5ce},
                {0xc048, 0xe7cc}, {0xc088, 0xe832}})
            shot(h0 + s[0], h0 + s[1], 0, 0x3e80, 0x12c, 8);
    }

    /** {@code h0_b592} : images des options (lasers latéraux) recopiées, sprites rangés. */
    void optionSprites() {
        int[][] c = {{0xacc, 4, 0x17f76}, {0xacc, 0x100, 0x17ff6}, {0xcc4, 4, 0x17f76}, {0xcc4, 0x100, 0x17ff6},
                {0xacc, 0xa0, 0x18076}, {0xacc, 0x19c, 0x180f6}, {0xcc4, 0xa0, 0x18076}, {0xcc4, 0x19c, 0x180f6},
                {0xebc, 4, 0x17fb6}, {0xebc, 0x100, 0x18036}, {0x10b4, 4, 0x17fb6}, {0x10b4, 0x100, 0x18036},
                {0xebc, 0xa0, 0x180b6}, {0xebc, 0x19c, 0x18136}, {0x10b4, 0xa0, 0x180b6}, {0x10b4, 0x19c, 0x18136}};
        for (int[] e : c) for (int i = 0; i < 0x40; i += 4) m.l(h2 + e[0] + e[1] + i, m.l(h0 + e[2] + i));
        m.l(h0 + 0xb58e, h2 + 0xacc);
        int[][] s = {{0x14dc0, 6}, {0x14ddc, 6}, {0x14df8, 0x104}, {0x14e14, 0x104}};
        for (int[] e : s) {
            m.w(h0 + e[0], 0x190);
            m.w(h0 + e[0] + 2, e[1]);
            spriteInit(h0 + e[0]);
        }
    }

    /** {@code h0_d0e} : meilleur score affiché dans le panneau (7 chiffres). */
    void hiscorePanel() {
        m.l(h0 + 0xe26, m.l(m.l(h0 + 0x270) + 0x20));
        m.w(h0 + 0xe14, 0);
        for (int i = 0; i < 7; i++) {
            m.w(h0 + 0xe14, m.w(h0 + 0xe14) + 1);
            int step = m.w(h0 + 0xe14);
            if (step == 1) {
                m.w(h0 + 0xff0, 0);
                m.l(h0 + 0x10cc, 0);
                m.l(h0 + 0x10d0, 0);
                toDecimal(m.l(h0 + 0xe26));
                m.l(h0 + 0xff2, 0x30303030);
                m.w(h0 + 0xff6, 0x3030);
                int src = h0 + 0x10d2, dst = h0 + 0xe1c;
                for (int k = 0; k < 6; k++) {
                    int ch = m.u8(--src);
                    if (ch != 0) m.b(--dst, ch);
                }
                continue;
            }
            int digit = (short) (m.u8(h0 + 0xe16 + (short) (step - 2)) - 0x30);
            int a0 = h0 + 0x2943c + digit, a1 = h2 + 0x12bd + (short) (step - 1);
            for (int k = 0; k < 8; k++) m.b(a1 + k * 0x28, m.u8(a0 + k * 0xa));
        }
    }

    /** {@code h0_478e} : images du vaisseau du joueur (selon le vaisseau). */
    void shipGraphics() {
        int craft = m.l(h0 + PLAYER + 0x84);
        int a0 = h0 + 0x16a90 + (short) craft * 0x6e0;
        for (int i = 0; i < 0x1b8 * 4; i += 4) m.l(h2 + 0x3ec + i, m.l(a0 + i));
    }

    /** {@code h0_b386} : plafonds des améliorations du vaisseau (table du chargeur) → {@code h0_8f4}. */
    void craftCaps() {
        if (m.l(h0 + 0x2d8) != 0) return;
        int a1 = m.l(m.l(h0 + 0x270) + 0x1c);
        a1 += (short) ((m.uw(h0 + PLAYER + 0x86) * 0xa) & 0xffff);
        for (int k = 0; k < 8; k++) m.b(h0 + 0x8f4 + 1 + 2 * k, m.u8(a1 + k));
    }

    /**
     * {@code h0_b05a} : scores des deux joueurs redessinés dans le panneau (18 pas chacun), le joueur
     * courant restauré. Renvoie d1 (vies du joueur 1 avant correction, reste de registres).
     */
    private int scorePanels() {
        int p = h0 + PLAYER;
        copyLongs(p, h0 + 0xb186, 0x80);
        short d3 = m.w(h0 + 0x2e8);
        m.w(h0 + 0x2e8, -1);
        short d1 = m.w(h0 + 0x56c), d2 = m.w(h0 + 0x574);
        m.w(h0 + 0x574, 0);
        if (m.w(h0 + 0x56c) < 0) m.w(h0 + 0x56c, 0);
        copyLongs(h0 + 0x4f4, p, 0x80);
        for (int i = 0; i < 0x12; i++) scoreDisplay();
        m.w(h0 + 0x56c, d1);
        m.w(h0 + 0x574, d2);
        d1 = m.w(h0 + 0x36c);
        d2 = m.w(h0 + 0x374);
        m.w(h0 + 0x374, 0);
        if (m.w(h0 + 0x36c) < 0) m.w(h0 + 0x36c, 0);
        copyLongs(h0 + 0x2f4, p, 0x80);
        for (int i = 0; i < 0x12; i++) scoreDisplayP1();
        m.w(h0 + 0x36c, d1);
        m.w(h0 + 0x374, d2);
        m.w(h0 + 0x2e8, d3);
        m.w(h0 + 0xff0, 7);
        copyLongs(h0 + 0xb186, p, 0x80);
        m.l(h0 + 0xb58e, h2 + 0xacc);
        if (m.w(h0 + 0x738) == 2) m.l(h0 + 0xb58e, h2 + 0xebc);
        return d1;
    }

    /** {@code h0_e2a} : comme {@link #scoreDisplay}, chiffres toujours dans le panneau du joueur 1. */
    void scoreDisplayP1() {
        scoreDisplay(false);
    }

    /**
     * {@code h0_a83e} : « GET READY » : le vaisseau entre par la gauche (48 trames), message affiché
     * après le fondu, départ au tir ; protection de départ ($96 pas).
     */
    void getReady() {
        statusBlits();
        m.w(h0 + 0x28c, 1);
        m.l(h0 + 0x2b6, 0x33c);
        int s = h0 + SHIP_SPRITE;
        m.w(s, -0x20);
        m.w(s + 2, 0x70);
        m.l(h0 + SHIP_SPRITE2, m.l(s));
        m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 0x10);
        spriteControl(s);
        spriteControl(h0 + SHIP_SPRITE2);
        statusSprites();
        m.l(h2 + 0x23c42, 0x960020);
        getReadyMessage();
        for (int i = 0; i < 0x30; i++) {
            waitVbl();
            spriteControl(s);
            spriteControl(h0 + SHIP_SPRITE2);
            statusSprites();
            m.l(h2 + 0x23c42, 0x968020);
            m.w(s, m.w(s) + 3);
            m.w(h0 + SHIP_SPRITE2, m.w(h0 + SHIP_SPRITE2) + 3);
            statusBlits();
            m.w(h0 + 0xe49c, scrollX() + 0x60);
            m.w(h0 + 0xe49e, 0x140);
            drawObjects();
        }
        m.w(h0 + 0x29e, 1);
        m.w(h0 + PLAYER, scrollX() + m.w(s));
        m.w(h0 + 0x6fa, m.w(s + 2));
        m.w(h0 + 0x74c, 0x96);
        m.w(h0 + 0x74a, 1);
    }

    /** {@code h0_a956} : après le fondu, couleurs du panneau, « GET READY » et attente du tir. */
    private void getReadyMessage() {
        waitFade();
        int a0 = h2 + 0x23e12;
        for (int c : new int[]{0x23a22, 0x23c12, 0x23d42}) {
            m.w(h2 + c + 2, m.w(a0));
            m.w(h2 + c + 6, m.w(a0 + 2));
        }
        int sprite = h0 + 0xe49c;
        int anim = h0 + (m.w(h0 + 0x768) == 1 ? 0x134ca : 0x134d6);
        if (m.l(h0 + 0x2d8) != 0) anim = h0 + 0x134fa;
        m.l(sprite + 0x2a, anim);
        for (int i = 0; i < 2; i++) {
            m.w(sprite, scrollX() + 0x60);
            m.w(sprite + 2, 0x80);
            drawObjects();
        }
        m.w(h0 + 0xaa3e, 0x80);
        int d1 = m.l(h0 + 0x2d8) != 0 ? 0x64 : 0x1b7740;
        while (true) {
            waitVbl();
            if (--d1 == 0) break;
            if (((m.cia(0xbfe001) >>> (m.l(h0 + 0x700) & 7)) & 1) == 0) break;
        }
        m.w(h0 + 0x29c, 1);
    }

    // ------------------------------------------------------------------ démarrage et sortie du niveau


    /**
     * {@code h0_0}-{@code h0_20} : démarrage du niveau : paramètres du chargeur ({@code a0} = bloc),
     * carte, interruptions, attentes, tables d'affichage, étoiles, graine du hasard, puis la reprise
     * commune ({@code h0_26}). Renvoie comme {@link #afterMainLoop} : {@link #RESTART} pour entrer
     * dans la boucle principale, sinon l'adresse h0 de sortie.
     */
    public int levelEntry(int block) {
        loaderParams(block);
        m.customL(0x100, 0x200);                                          // h0_15c30
        m.customL(0x180, 0);
        m.customL(0x184, 0);
        if (m.w(h0 + 0xce) == 0) throw new Untranslated("h0_15c56 (lancé hors chargeur)");
        mapBody(h0 + 0x4252c);
        m.custom(0x9a, 0x4000);                                           // h2_80 : VBL du niveau
        m.custom(0x9c, 0x7fff);
        m.l(h2 + 0xb6, m.l(0x6c));
        m.l(0x6c, h2 + 0x162);
        m.custom(0x9a, 0x8030);
        m.custom(0x9a, 0xc000);
        waitFrames50();
        m.custom(0x34, 0xff01);                                           // h0_1fa8 : POTGO
        m.custom(0x34, 0xff01);
        waitFrames50();
        bobTables();                                                      // h0_ae22
        frameWait.accept(1);                                              // ~0,8 trame sur le 68000
        starPointers();
        starsInit();
        m.l(h0 + 0x44fc, 0x10);                                           // h0_44dc
        if (m.w(h0 + 0x2f0) != 0) m.l(h0 + 0x44fc, 0x4c4b400);
        if (seedOverride != null) seedOverride.run();
        else {
            int v1 = m.uw(0xdff006) >>> 8, v2 = m.uw(0xdff006) >>> 8;
            int d0 = ((v1 << 2) & ~0xff) | v2;
            m.l(h0 + 0x36ee, d0);
            m.l(h0 + 0x36f2, d0);
        }
        tilePointers();
        m.w(h0 + 0x2e4, 0);
        m.w(h0 + 0x2e6, 0);
        m.w(h0 + 0x2e8, 0);
        // h0_26
        unpackLate = 1;
        choosePlayer();
        if (m.w(h0 + 0x774) != 0) return 0x70;
        int d1 = levelRestart();
        m.w(h0 + 0x2ca, 0);
        shotSettings(h0 + PLAYER, d1);
        getReady();
        weaponColours(h0 + PLAYER);
        return RESTART;
    }

    /** {@code h0_96} : couleur 0 noire, 50 attentes du faisceau, interruptions ouvertes. */
    private void waitFrames50() {
        m.custom(0x180, 0);
        for (int i = 0; i < 0x32; i++) lineWait.run();
        m.custom(0x9a, 0x8030);
        m.custom(0x9a, 0xc000);
    }

    /**
     * {@code h0_1216} : démo : entrées enregistrées ({@code h0_12b0} : [?, manette | tir, durée] par mot),
     * rejouées dans {@code h0_12ac} (manette) et {@code h0_12aa} (tir, inversé). Tir ou Échap, ou fin de la
     * liste : fin de la démo (le niveau se termine deux trames plus tard).
     */
    void demoInputs() {
        if (m.l(h0 + 0x2d8) == 0) return;
        if ((m.cia(0xbfe001) & 0x80) == 0 || m.u8(h0 + 0x27c) == 0x45) { demoEnd(); return; }
        m.w(h0 + 0x12ae, m.w(h0 + 0x12ae) - 1);
        if ((short) (m.w(h0 + 0x12ae) - 1) >= 0) return;
        int a0 = m.l(h0 + 0x12b0);
        if (m.uw(a0) == 0xffff) { demoEnd(); return; }
        m.w(h0 + 0x12ae, m.w(a0 + 4));
        int d0 = m.uw(a0 + 2);
        m.l(h0 + 0x12b0, a0 + 4);
        m.w(h0 + 0x12ac, d0 & 0x303);
        m.w(h0 + 0x12aa, (d0 & 0xf000) != 0 ? 0 : 0xf000);
    }

    /** {@code h0_1292} : fin de la démo. */
    private void demoEnd() {
        m.b(h0 + 0x27c, 0);
        m.l(h0 + 0x2e0, 2);
        m.l(h0 + 0x2d8, 0);
    }

    /** {@code h0_1f26} : démo : toutes les 1200 trames, l'arme suivante de la liste {@code h0_1f82} est activée. */
    void demoUpgrade() {
        if (m.w(h0 + 0x2dc) != 0) throw new Untranslated("h0_1f38 (enregistrement de démo)");
        if (m.l(h0 + 0x2d8) == 0) return;
        m.w(h0 + 0x1f92, m.w(h0 + 0x1f92) + 1);
        if ((short) (m.w(h0 + 0x1f92) - 0x4b0) < 0) return;
        m.w(h0 + 0x1f92, 0);
        int a1 = m.l(h0 + 0x1f82);
        int d0 = (short) m.uw(a1);
        if (d0 < 0) return;
        m.l(h0 + 0x1f82, a1 + 2);
        m.w(h0 + 0x43a6, 4);
        m.w(h0 + PLAYER + 0x30, d0);
        weaponPanel();
        activateUpgrade();
    }

    /** {@code h0_ad82} : paramètres du bloc du chargeur, structures des deux joueurs. */
    private void loaderParams(int a0) {
        if (m.l(h0 + 0x2d8) != 0 || m.w(h0 + 0xce) == 0) throw new Untranslated("h0_ad24 (lancé hors chargeur)");
        m.l(h0 + 0x270, a0);
        m.w(h0 + 0xd0, m.l(a0 + 8));
        m.w(h0 + 0x2f0, m.l(a0 + 0x10));
        m.l(h0 + 0x2d0, m.l(a0 + 0x14));
        m.l(h0 + 0x2d8, m.l(a0 + 0xc));
        m.l(h0 + 0x2d4, m.l(a0 + 0x18));
        if (m.l(h0 + 0x2d8) != 0) {                                         // démo : joueur 2 absent
            m.w(h0 + 0x2ce, -1);
            m.l(h0 + 0x2d0, 0);
            m.w(h0 + 0x2f0, -1);
        }
        copyLongs(m.l(a0), h0 + 0x2f4, 0x80);
        copyLongs(m.l(a0 + 4), h0 + 0x4f4, 0x80);
        m.w(h0 + 0x370, 0);
        m.w(h0 + 0x570, 0);
        m.l(h0 + 0x374, 0);
        m.l(h0 + 0x574, 0);
    }

    /** {@code h0_15bbc} : le corps de la carte (« BODY ») ramené au début du fichier de carte. */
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

    /** {@code h0_d0c6} : tables des bobs (images, masques au blitter), décor, liste d'affichage. */
    private void bobTables() {
        bobDescriptors(h0 + 0x148d2, h0 + 0x14956, h2 + 0x58ac, h2 + 0x8aac, 0x28, 0xa00);
        int list = h0 + 0x148d2;                                          // h0_d7fa
        do { bobFrame(m.l(list), 0x2e); list += 8; } while (m.l(list) >= 0);
        mask(h2 + 0x58ac, h2 + 0x8aac, 5, 0x140, 0x40);
        bobDescriptors(h0 + 0x116ae, h0 + 0xe8fe, h3 + 0x6c22, h3 + 0x5a2, 0x28, 0x5000);
        bobDescriptors(h0 + 0x131c6, h0 + 0x11ada, h2 + 0x152c, h3 + 0x55a2, 0x28, 0x1680);
        for (int i = 0; i < 0x1680; i += 4) m.l(h3 + 0x55a2 + i, 0);
        buildMask();
        mask(h2 + 0x152c, h3 + 0x55a2, 3, 0x140, 0x90);
        displayList(h0 + 0xddc8, 0x2e);
    }

    /** {@code h0_d770} : descripteurs d'images (position, taille, plans, masque) depuis une table de mots. */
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

    /** {@code h0_d806} : paramètres de blit d'une image (modulos, taille, adresses image et masque). */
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

    /** {@code h0_d864} : masque : OU des {@code planes} plans au blitter. */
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

    /** {@code h0_d7a8} : table des lignes ($2e octets) et entrées d'affichage prêtes (doubles). */
    private void displayList(int a0, int d0) {
        int d3 = 0;
        for (int i = 0; i < 0x140; i++) {
            m.w(h0 + 0xd4c0 + 2 * i, d3);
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

    /** {@code h0_14f16} : pointeurs des sprites d'étoiles dans la liste Copper. */
    private void starPointers() {
        int d0 = h2 + 0x22064;
        m.w(h2 + 0x23ae0, d0);
        m.w(h2 + 0x23adc, d0 >>> 16);
        d0 = h2 + 0x22044;
        m.w(h2 + 0x23af0, d0);
        m.w(h2 + 0x23aec, d0 >>> 16);
    }

    /** {@code h0_14e38} : étoiles : trois sprites par bande de 2 lignes, x tirés d'une table. */
    private void starsInit() {
        int a0 = h2 + 0x22064, a1 = h2 + 0x23644;
        int d1 = m.uw(h0 + 0x14e30), d2 = (d1 + 0x100) & 0xffff;
        int n = ((m.l(h0 + 0x14e32) - 3) & 0xffff) + 1;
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

    /** {@code h0_14faa} : table des cases ({@code h1_0}) : 32 × 20 pointeurs dans la planche de cases. */
    private void tilePointers() {
        int a0 = h1, d2 = h0 + 0x2948c;
        for (int row = 0; row < 0x20; row++) {
            for (int col = 0; col < 0x14; col++, a0 += 4, d2 += 2) m.l(a0, d2);
            d2 += 0x258;
        }
    }

    // adresses du niveau pour le moteur (portées comme les autres)
    @Override public int vblFlag() { return h0 + 0x294; }
    @Override public int waitLoopStart() { return h0 + 0x928; }
    @Override public int waitLoopEnd() { return h0 + 0x92e; }
    @Override public int mainReturn() { return h0 + 0x5e; }
    @Override public int audioHandler() { return h0 + 0x20e2; }

    /** h0_6a : plus personne (fin de partie) ; h0_70 : niveau fini ou Échap ; h0_5e : retour de la boucle. */
    @Override
    public int exitPc(int at) {
        return switch (at) {
            case 0x6a -> h0 + 0x6a;
            case 0x70 -> h0 + 0x70;
            case 0x5e -> h0 + 0x5e;
            default -> throw new IllegalArgumentException("sortie h0_" + Integer.toHexString(at));
        };
    }


    /**
     * Sortie du niveau ({@code h0_6a} : fin de partie ; {@code h0_70} : niveau fini ou abandon) :
     * musique coupée, VBL du chargeur rendue, joueurs rendus au chargeur. Renvoie d7 (touche).
     */
    public int levelExit(int at) {
        if (at == 0x6a) levelReset();
        musicStop();
        m.w(h0 + 0x286, 0);                                               // h0_14fd6
        for (int r : new int[]{0xa8, 0xb8, 0xc8, 0xd8}) m.custom(r, 0);
        m.custom(0x96, 0xf);
        if (m.w(h0 + 0xce) == 0) throw new Untranslated("h2_c6 (hors chargeur)");
        m.custom(0x9a, 0x10);                                             // h2_136
        m.l(0x6c, m.l(h2 + 0xb6));
        int a0 = m.l(h0 + 0x270);                                         // h0_ace0
        copyLongs(h0 + 0x2f4, m.l(a0), 0x80);
        copyLongs(h0 + 0x4f4, m.l(a0 + 4), 0x80);
        return m.u8(h0 + 0x27c);
    }

    /** dernière branche non traduite rencontrée (outils de test) */
    public String untranslated;

    /** Routine appelée par adresse ({@code jmp (a1)}, champ +$4a…). */
    void call(int routine, int obj) {
        switch (routine - h0) {
            case 0xa58c -> bossCoreFire(obj);
            case 0xb3dc -> endOfLevelGraphics();
            default -> throw new Untranslated(String.format("h0_%x (appel)", routine - h0));
        }
    }


    /** Recopie la position dans l'entrée d'affichage de l'objet ({@code move.l $1a(a0),([$1e,a0])}). */
    void show(int obj) {
        m.l(m.l(obj + 0x1e), m.l(obj + 0x1a));
    }

    /** {@code h0_861e} : avance de (vx, vy) ; disparaît $50 pixels après le bord gauche. */
    void driftLeft(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        short d0 = (short) (scrollX() - 0x50);
        if ((short) (d0 - m.w(obj + 0x1a)) < 0) return;
        remove(obj);
    }

    /** {@code h0_8bd4} : avance de (vx, vy) ; disparaît à gauche ou sous l'écran. */
    void straight(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_9dd8} : avance en x, y donné par la table de trajectoire (+ $28). */
    void waveY(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        pathY(obj, 0x28);
        show(obj);
    }

    /** {@code h0_9e6e} : avance en x ; disparaît à gauche. */
    void flyLeft(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short d0 = (short) (scrollX() - 0x20);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_999e} / {@code h0_979c} : tire, suit une trajectoire (x, y) relative à un point qui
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

    /** {@code h0_5a84} : y = table (+$3e, mots y aux positions impaires, $ff80 = reboucler) + d1. */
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

    /** {@code h0_5ac6} : (x, y) = table (+$3e, paires de mots, y = $ff80 pour reboucler) + (d1, d2). */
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

    /** {@code h0_4fec} : 16 pointeurs d'objets ; {@code h0_55ac} : entrées d'affichage libres */
    static final int SLOTS = 0x4fec, DISPLAY_FREE = 0x55ac, MAX_OBJECTS = 0x4fe4, OBJECTS = 0x502c;

    /**
     * {@code h0_5658} : tir ennemi. Un compte à rebours commun ({@code h0_5710}) espace les tirs de
     * tous les ennemis ; à zéro, il repart à {@code delay} et, s'il y a moins de 12 objets, un tir
     * part de (x + dx, y + dy) vers le vaisseau ({@code h0_5714}), {@code speed} réglant sa vitesse.
     * En mode facile ({@code h0_2d4}), seulement un appel sur trois compte.
     */
    void enemyFire(int obj, int dx, int dy, int delay, int speed) {
        if (m.l(h0 + 0x2d4) != 0) {
            m.w(h0 + 0x570a, m.w(h0 + 0x570a) + 1);
            if ((short) (m.w(h0 + 0x570a) - 3) < 0) return;
            m.w(h0 + 0x570a, 0);
        }
        m.l(h0 + 0x5710, m.l(h0 + 0x5710) - 1);
        if (m.l(h0 + 0x5710) >= 0) return;
        m.l(h0 + 0x5710, (short) delay);
        int n = 0;
        for (int i = 0; i < 16; i++) if (m.l(h0 + SLOTS + 4 * i) != 0) n++;
        if ((short) (n - 12) >= 0) return;
        m.l(h0 + 0x570c, (short) speed);
        short maxSaved = m.w(h0 + MAX_OBJECTS), countSaved = m.w(h0 + OBJECT_COUNT);
        m.w(h0 + MAX_OBJECTS, m.w(h0 + MAX_OBJECTS) + 1);
        if ((short) (m.w(h0 + MAX_OBJECTS) - 0xd) >= 0) m.w(h0 + MAX_OBJECTS, 0xd);
        short x = (short) (dx + m.w(obj + 0x1a)), y = (short) (dy + m.w(obj + 0x1c));
        create(x, y, h0 + 0x5714, 0);
        m.w(h0 + OBJECT_COUNT, countSaved);
        m.w(h0 + MAX_OBJECTS, maxSaved);
    }

    /**
     * {@code h0_4e2e} : crée un objet en (x, y) d'après la définition {@code def} et appelle sa
     * routine d'initialisation. Renvoie l'adresse de l'objet, ou −1 s'il n'y a pas de place (limite
     * {@code h0_4fe4}), si le vaisseau est détruit ({@code h0_75c}) ou si les emplacements sont pleins.
     */
    int create(int x, int y, int def, int parent) {
        int max = m.uw(h0 + MAX_OBJECTS);
        if (max <= m.uw(h0 + OBJECT_COUNT)) return -1;                  // bls (non signé)
        if (m.w(h0 + 0x75c) != 0) return -1;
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
        if (m.l(h0 + 0x2d4) != 0) life >>>= 1;                           // facile : vie divisée par deux
        m.w(obj + 0x10, life);
        m.w(obj + 0x16, m.w(def + 0x16));
        m.w(obj + 0x18, m.w(def + 0x18));
        m.w(obj + 0x1a, x);
        m.w(obj + 0x1c, y);
        m.w(obj + 0x4e, 0);
        m.l(obj + 0x50, 0);
        m.l(obj + 0x54, m.l(h0 + 0x4fe6));
        init(m.l(def + 4), obj, def, x);
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) + 1);
        return obj;
    }

    /** Routine d'initialisation d'une définition (a5 = objet, a0 = définition, d0 = x demandé). */
    void init(int routine, int obj, int def, int x) {
        switch (routine - h0) {
            case 0x8542 -> picture(obj, 0xf0f6);
            case 0x8550 -> { maybeCarrier(obj); picture(obj, 0xf0ba); randomHeight(obj); }
            case 0x8566 -> { maybeCarrier(obj); picture(obj, 0xf0c6); randomHeight(obj); }
            case 0x857c -> { picture(obj, 0xf0d2); randomHeight(obj); }
            case 0x858e -> { picture(obj, 0xf0de); randomHeight(obj); }
            case 0x85a0 -> { picture(obj, 0xf0ea); randomHeight(obj); }
            case 0x8a14 -> { picture(obj, 0xf536); m.w(obj + 0x12, 0); m.w(obj + 0x14, 0); }
            case 0x8b44 -> rainInit(obj);
            case 0x975c -> pathInit(obj, 0xf3a2, false);
            case 0x9954 -> pathInit(obj, 0xf5b6, true);
            case 0x9cd4 -> {
                m.w(obj + 0x46, 0);
                picture(obj, 0xf4ae);
                if (m.w(h0 + 0x2de) != 0) picture(obj, 0xf4f2);
            }
            case 0x9d54 -> {
                m.l(obj + 0x3e, h0 + 0x9e94);
                m.l(obj + 0x42, h0 + 0x9e94);
                picture(obj, 0xf1da);
                m.w(obj + 0x1c, 0x80);
            }
            case 0x9d78 -> {
                m.l(obj + 0x3e, h0 + 0x9e94);
                m.l(obj + 0x42, h0 + 0x9e94);
                m.w(obj + 0x1c, 0x80);
                picture(obj, 0xf426);
                if (m.w(h0 + 0x2de) != 0) {
                    picture(obj, 0xf46a);
                    m.l(obj + 0x3e, m.l(obj + 0x3e) + 0xa4);
                }
            }
            case 0x9db6 -> picture(obj, 0xf1da);
            case 0x9fe0 -> picture(obj, 0xf21e);
            case 0xa0d4 -> bossPartInit(obj, x, 0xa6de, 0x144, -0x16);
            case 0xa114 -> bossPartInit(obj, x, 0xa6de, 0x138, -0x11);
            case 0xa154 -> bossPartInit(obj, x, 0xa78e, 0x13c, -0xb);
            case 0x1790 -> trailInit(obj);
            case 0x5d30 -> { picture(obj, 0x14a16); m.w(obj + 0x46, 0x10); }
            case 0x8c0c -> swarmInit(obj);
            case 0x99ee -> {                                             // canonnier de fin de niveau
                m.l(h0 + 0x9c66, obj);
                m.w(obj + 0x36, 8);
                m.w(obj + 0x38, 4);
                m.w(h0 + 0x9c64, 0);
                picture(obj, 0xf17a);
                m.w(obj + 0x46, 0);
            }
            case 0x57d0 -> aimShot(obj);
            case 0xa05c -> carrierPodInit(obj, def);
            case 0xa67a -> bossShotInit(obj);
            case 0x9c6e -> gunshipShotInit(obj);
            case 0x8412 -> debrisInit(obj);
            default -> throw new Untranslated(String.format("init h0_%x", routine - h0));
        }
    }

    /** {@code h0_9c6e} : obus du canonnier, part de (canonnier + ($40, $28)), son $e. */
    void gunshipShotInit(int obj) {
        int a1 = m.l(obj + 0x1e);
        m.l(a1 + 0x2a, h0 + 0xf1ce);
        int parent = m.l(h0 + 0x9c66);
        m.l(obj + 0x1a, m.l(parent + 0x1a));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 0x28);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 0x40);
        m.l(a1, m.l(obj + 0x1a));
        sound(0xe, 0);
    }

    /**
     * {@code h0_8412} : débris : image suivante d'une liste ({@code h0_84b8}), vitesse au hasard
     * (3..8, −3..−8), durée $a ; un débris sur cinq fait un bruit ($13-$15, voies 0-2 tour à tour).
     */
    void debrisInit(int obj) {
        int a2 = m.l(obj + 0x1e);
        int a1 = m.l(h0 + 0x84b8);
        if (m.l(a1) < 0) { a1 = h0 + 0x84bc; m.l(h0 + 0x84b8, a1); }
        m.l(a2 + 0x2a, m.l(a1));
        m.l(h0 + 0x84b8, m.l(h0 + 0x84b8) + 4);
        short vx = (short) (random(5) + 3);
        short vy = (short) -(short) (random(5) + 3);
        m.w(obj + 0x12, vx);
        m.w(obj + 0x14, vy);
        m.w(obj + 0x46, 0xa);
        m.w(h0 + 0x84b6, m.w(h0 + 0x84b6) - 1);
        if (m.w(h0 + 0x84b6) >= 0) return;
        m.w(h0 + 0x84b6, 4);
        int d0 = (short) (random(2) + 0x13);
        m.w(h0 + 0x84b4, m.w(h0 + 0x84b4) + 1);
        if ((short) (m.w(h0 + 0x84b4) - 3) >= 0) m.w(h0 + 0x84b4, 0);
        sound(d0, m.w(h0 + 0x84b4));
    }

    // ------------------------------------------------------------------ canonnier, épave

    /**
     * {@code h0_15362} : prépare un fondu de couleurs : pour chaque couleur et composante, le sens
     * (−1, 0, +1) de {@code from} vers {@code to} ({@code h0_1596e}) ; les couleurs de départ sont
     * écrites dans la liste Copper {@code copper} (un mot sur deux).
     */
    void fadeTo(int from, int to, int copper, int count) {
        m.w(h0 + 0x1595c, 1);
        m.w(h0 + 0x15964, count);
        m.l(h0 + 0x15966, to);
        m.l(h0 + 0x1596a, copper);
        int dir = h0 + 0x1596e;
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
        int c = m.l(h0 + 0x1596a) + 2;
        n = m.w(h0 + 0x15964) & 0xff;
        int src = from;
        do {
            m.w(c, m.w(src));
            src += 2;
            c += 4;
            n = (n - 1) & 0xff;
        } while (n != 0);
        m.w(h0 + 0x15962, 0);
    }

    /** {@code h0_9cf8} : tire ; rebondit (le pas vertical double tous les $c pas) ; avance en x. */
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

    /** {@code h0_9cac} : avance en x ; disparaît {@code margin} pixels après le bord gauche. */
    void scrollAway(int obj, int margin) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short limit = (short) (scrollX() - margin);
        if ((short) (limit - m.w(obj + 0x1a)) < 0) { show(obj); return; }
        remove(obj);
    }

    /** {@code h0_84cc} : débris, durée +$46. */
    void debris(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        show(obj);
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) return;
        remove(obj);
    }

    /**
     * {@code h0_810a} : épave qui tombe en diagonale ; à l'image $7cfe, bruit d'explosion (et éclair
     * des couleurs, pas encore traduit) ; au-delà de l'image $1f40, lâche des débris ({@code h0_6aee})
     * aux positions d'une table ; disparaît à droite des cases posées ou en bas.
     */
    void wreck(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 1);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + 1);
        int a2 = m.l(obj + 0x1e);
        m.l(a2, m.l(obj + 0x1a));
        m.w(h0 + 0x8278, m.w(obj + 0x1a));
        m.w(h0 + 0x8278, m.w(h0 + 0x8278) - 0x10);
        m.w(h0 + 0x827a, m.w(obj + 0x1c));
        if (m.w(a2 + 0x1c) == 0x7cfe) {                                  // explosion : éclair et bruits
            m.l(h0 + 0x2e0, 0x1f4);
            m.w(h0 + 0x1595e, 1);
            fadeTo(h2 + 0x23ea6, h2 + 0x23e06, h2 + 0x23a0a, 0x20);
            sound(0x12, 0);
            sound(0x13, 1);
            sound(0x14, 2);
        }
        if ((short) (m.w(a2 + 0x1c) - 0x1f40) >= 0) {
            int d = create(0, 0, h0 + 0x6aee, 0);
            if (d >= 0) {
                int a0 = m.l(h0 + 0x8234);
                if (m.w(a0) < 0) { a0 = h0 + 0x8238; m.l(h0 + 0x8234, a0); }
                m.w(d + 0x1a, m.w(a0) + m.w(h0 + 0x8278));
                m.w(d + 0x1c, m.w(a0 + 2) + m.w(h0 + 0x827a));
                m.l(h0 + 0x8234, m.l(h0 + 0x8234) + 4);
            }
        }
        short d0 = (short) (m.w(obj + 0x1a) + 0x5c);
        if ((short) (d0 - m.w(h0 + 0x2ac)) < 0 && (short) (m.w(obj + 0x1c) - 0x110) < 0) return;
        m.l(h0 + 0x2e0, 2);
        remove(obj);
    }

    /** Images du canonnier selon son image d'affichage (+$1c du bloc d'affichage < 4). */
    private void gunshipFrames(int obj) {
        if ((short) (m.w(m.l(obj + 0x1e) + 0x1c) - 4) < 0) {
            m.l(obj + 8, h0 + 0x801a);
            m.l(obj + 0xc, h0 + 0x7e80);
        }
    }

    /** {@code h0_9a18} : le canonnier entre par la droite en tirant. */
    void gunshipArrive(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x1a, m.w(obj + 0x1a) - 2);
        short d0 = (short) (scrollX() + 0xc8);
        if ((short) (d0 - m.w(obj + 0x1a)) >= 0) {
            m.l(obj, h0 + 0x9a5c);
            m.l(obj + 0x3a, h0 + 0x9b3e);
        }
        show(obj);
    }

    /**
     * {@code h0_9a5c} : le canonnier se recale sur la hauteur du vaisseau, tire des obus
     * ({@code h0_72f2}) à l'image $24, et charge tous les 8 recalages.
     */
    void gunship(int obj) {
        if (m.l(m.l(obj + 0x1e) + 0xa) != h0 + 0xf102) enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x46, m.w(obj + 0x46) + 1);
        if ((short) (m.w(obj + 0x46) - 8) >= 0) {
            if (m.w(m.l(obj + 0x1e) + 0x1c) == 0x24) {
                m.l(obj + 8, h0 + 0x802c);
                m.l(obj + 0xc, h0 + 0x7e92);
                create(0, 0, h0 + 0x72f2, 0);                // position fixée par l'init (h0_9c6e)
            }
            int a1 = m.l(obj + 0x1e);
            m.l(a1 + 0xa, h0 + 0xf102);
            if ((short) (m.w(a1 + 0x1c) - 4) < 0 || (short) (m.w(obj + 0x46) - 0x30) < 0) { show(obj); return; }
            m.w(obj + 0x46, 0);
            m.l(a1 + 0xa, h0 + 0xf17a);
        }
        m.w(h0 + 0x9c64, m.w(h0 + 0x9c64) + 1);
        if ((short) (m.w(h0 + 0x9c64) - 8) >= 0) { gunshipCharge(obj); return; }
        m.w(obj + 0x34, m.w(h0 + 0x6f8));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        gunshipFrames(obj);
        m.l(obj, h0 + 0x5a10);
        m.l(obj + 0x3a, h0 + 0x9a5c);
        show(obj);
    }

    /** {@code h0_9b3e} : le canonnier fonce vers le vaisseau, puis revient ({@code h0_9bca}). */
    void gunshipCharge(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        gunshipFrames(obj);
        m.l(m.l(obj + 0x1e) + 0xa, h0 + 0xf17a);
        m.w(h0 + 0x9c64, 0);
        m.w(obj + 0x32, m.w(h0 + 0x6f4));
        m.w(obj + 0x34, m.w(h0 + 0x6f8));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        m.l(obj, h0 + 0x5904);
        m.l(obj + 0x3a, h0 + 0x9bca);
        gunshipFrames(obj);
        show(obj);
    }

    /** {@code h0_9bca} : le canonnier revient se placer à droite ($c8 après le bord gauche). */
    void gunshipBack(int obj) {
        enemyFire(obj, 0x48, 0x30, 3, 2);
        m.w(obj + 0x34, m.w(h0 + 0x6f8));
        m.w(obj + 0x34, m.w(obj + 0x34) - 0x22);
        m.w(obj + 0x32, scrollX());
        m.w(obj + 0x32, m.w(obj + 0x32) + 0xc8);
        m.l(obj, h0 + 0x5904);
        m.l(obj + 0x3a, h0 + 0x9a5c);
        gunshipFrames(obj);
        show(obj);
    }

    /** Image (animation) de l'objet : champ +$2a de son entrée d'affichage. */
    void picture(int obj, int anim) {
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + anim);
    }

    /** {@code h0_85b2} : au bout de 10 (compteur {@code h0_85cc}), l'objet laisse une capsule (+$16). */
    void maybeCarrier(int obj) {
        if ((short) (m.w(h0 + 0x85cc) - 0xa) < 0) return;
        m.w(h0 + 0x85cc, 0);
        m.w(obj + 0x16, 1);
    }

    /** {@code h0_85ce} : hauteur au hasard ($10-$10c), et une fois sur deux une dérive vers le centre. */
    void randomHeight(int obj) {
        m.w(obj + 0x1c, (short) (random(0xfc) + 0x10));
        m.w(obj + 0x14, 0);
        if (random(1) == 0) return;
        m.w(obj + 0x14, (short) (m.w(obj + 0x1c) - 0xa0) < 0 ? 1 : -1);
    }

    /** {@code h0_8b44} : pluie de rochers : x au hasard au-dessus de l'écran (un sur $20 à gauche). */
    void rainInit(int obj) {
        m.w(obj + 0x1a, (short) (random(0x118) + scrollX() + 0x8c));
        m.w(obj + 0x1c, -0x20);
        m.w(h0 + 0x8bd2, m.w(h0 + 0x8bd2) + 1);
        if ((short) (m.w(h0 + 0x8bd2) - 0x20) >= 0) {
            m.w(h0 + 0x8bd2, 0);
            m.w(obj + 0x1a, (short) (scrollX() + 0x40));
        }
        m.w(obj + 0x14, (short) (random(2) + 3));
        m.w(obj + 0x12, (short) -random(3));
        picture(obj, 0xf572);
    }

    /** {@code h0_975c} / {@code h0_9954} : trajectoire {@code h0_98a0}, départ $140 ; hauteur au hasard ou commune à la vague. */
    void pathInit(int obj, int anim, boolean waveHeight) {
        m.w(obj + 0x48, random(0x100));
        m.l(obj + 0x42, h0 + 0x97f0);
        m.l(obj + 0x3e, h0 + 0x98a0);
        m.w(obj + 0x46, 0x140);
        if (waveHeight) m.w(obj + 0x48, m.w(h0 + 0x999c));
        picture(obj, anim);
    }

    /** {@code h0_a0d4}… : partie du boss : monte depuis le bas ({@code h0_a194}). */
    void bossPartInit(int obj, int x, int path, int y, int vy) {
        picture(obj, 0xf236);
        m.l(obj + 0x3a, h0 + 0xa194);
        m.l(obj + 0x3e, h0 + path);
        m.l(obj + 0x42, h0 + 0xa6de);
        m.w(obj + 0x46, 0x1a);
        m.w(obj + 0x1a, (short) (x - 0x40));
        m.w(obj + 0x1c, y);
        m.w(obj + 0x14, vy);
    }

    /**
     * {@code h0_a05c} : objet lâché par le porteur : vitesse x tirée au hasard (0-2), écrite dans la
     * <em>définition</em> (comme l'original), son $18.
     */
    void carrierPodInit(int obj, int def) {
        int d0 = random(3);
        m.w(def + 0x12, d0);
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0xf096);
        m.w(obj + 0x14, 0);
        m.w(obj + 0x46, 0);
        sound(0x18, 1);
    }

    /** {@code h0_a67a} : tir du boss, son $17. */
    void bossShotInit(int obj) {
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0xf242);
        sound(0x17, 1);
    }

    // ------------------------------------------------------------------ hasard

    /**
     * {@code h0_365c} : générateur du jeu, état 64 bits en {@code h0_36ee} (d0 puis d1) : octet bas
     * forcé à (b &amp; $0e) | $20, puis état × $20003 ; renvoie les 32 bits hauts.
     */
    int rng() {
        int lo = m.l(h0 + 0x36ee), hi = m.l(h0 + 0x36f2);
        lo = (lo & ~0xff) | ((lo & 0x0e) | 0x20);
        long s = ((long) hi << 32) | Integer.toUnsignedLong(lo);
        long t = s << 1;
        s = s + t + (t << 16);
        m.l(h0 + 0x36ee, (int) s);
        m.l(h0 + 0x36f2, (int) (s >>> 32));
        return (int) (s >>> 32);
    }

    /**
     * {@code h0_3698} : nombre au hasard dans [0, n] (n + 1 valeurs). En démo ({@code h0_2d8}), relu
     * dans l'enregistrement ; en enregistrement ({@code h0_2dc}), noté.
     */
    int random(int n) {
        if (m.l(h0 + 0x2d8) != 0) {
            int a = m.l(h0 + 0x36ea);
            int d0 = m.w(a);
            m.l(h0 + 0x36ea, a + 2);
            return d0;
        }
        int d0 = (n & 0xffff0000) | ((n + 1) & 0xffff);
        int d2 = d0 & 0xffff;
        if (d2 != 0) {
            int r = rng() >>> 16;
            d0 = (int) (Integer.toUnsignedLong(r) % d2);
        }
        if (m.w(h0 + 0x2dc) != 0) {
            int a = m.l(h0 + 0x36ea);
            m.l(h0 + 0x36ea, a + 2);
            m.w(a, d0);
        }
        return d0;
    }

    // ------------------------------------------------------------------ explosions, bonus

    /** {@code h0_5c4e} : explosion (décompte +$46) ; à la fin, éventuellement une capsule de bonus. */
    void explosion(int obj) {
        m.w(obj + 0x46, m.w(obj + 0x46) - 1);
        if (m.w(obj + 0x46) >= 0) { show(obj); return; }
        explosionEnd(obj);
    }

    /** {@code h0_5dba} : fin d'explosion : capsule de bonus si l'objet en porte une ou s'il termine sa vague. */
    void explosionEnd(int obj) {
        if (m.w(obj + 0x14) != 0) { remove(obj); return; }
        if (m.w(obj + 0x16) != 0) { dropPod(obj); return; }
        int wave = m.l(obj + 0x54);                                       // compteur de la vague
        if (m.w(wave) < 0) { remove(obj); return; }
        m.w(wave, m.w(wave) - 1);
        if (m.w(wave) != 0) { remove(obj); return; }
        m.w(wave, m.w(h0 + 0x55ec));
        dropPod(obj);
    }

    /** {@code h0_4b62} : l'objet devient une capsule de bonus (3 au plus à la fois, {@code h0_4d38}). */
    void dropPod(int obj) {
        if ((short) (m.w(h0 + 0x4d38) - 3) >= 0) { remove(obj); return; }
        m.l(obj + 0x3e, h0 + 0x4cda);
        m.l(obj + 0x42, h0 + 0x4cda);
        m.w(obj + 0x46, m.w(obj + 0x1c));
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0xf08a);
        m.w(obj + 0x10, 0x7d00);
        m.l(obj, h0 + 0x4bd4);
        m.l(obj + 0x4a, 0);
        m.l(obj + 8, h0 + 0x4d0c);
        m.l(obj + 0xc, h0 + 0x4d3a);
        m.w(obj + 0x4e, 1);
        m.w(h0 + 0x4d38, m.w(h0 + 0x4d38) + 1);
        m.w(obj + 0x48, 0);
        if (m.w(h0 + OBJECT_COUNT) == 0) return;
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) - 1);
    }

    /** {@code h0_4bd4} : capsule de bonus qui flotte (table +$3e, $fc00 = reboucler), voix au bout de $80 pas. */
    void pod(int obj) {
        m.w(obj + 0x48, m.w(obj + 0x48) + 1);
        if ((short) (m.w(obj + 0x48) - 0x80) >= 0) {
            m.w(obj + 0x48, 0xe000);
            if (m.w(h0 + 0x1fa6) == 0) {
                sound(0x27, 2);
                m.w(h0 + 0x1fa6, 0x190);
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
        m.w(h0 + 0x4d38, m.w(h0 + 0x4d38) - 1);
        removeNoCount(obj);
    }

    /** {@code h0_4fb6} : comme {@link #remove} sans toucher au compte des objets. */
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

    /** {@code h0_5904} : vers (+$32, +$34) à (+$36, +$38) par pas ; x atteint → {@code h0_5a10}, y → {@code h0_59ba}. */
    void homeXThenY(int obj) {
        if (stepTo(obj, 0x32, 0x1a, 0x36)) m.l(obj, h0 + 0x5a10);
        show(obj);
        if (m.w(h0 + 0x29c) != 0) m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        if (stepTo(obj, 0x34, 0x1c, 0x38)) m.l(obj, h0 + 0x59ba);
        show(obj);
        chain(obj);
    }

    /** {@code h0_59ba} : vers x = +$32 ; atteint → routine +$3a. */
    void homeX(int obj) {
        if (stepTo(obj, 0x32, 0x1a, 0x36)) m.l(obj, m.l(obj + 0x3a));
        show(obj);
        chain(obj);
    }

    /** {@code h0_5a10} : suit le défilement, vers y = +$34 ; atteint → routine +$3a. */
    void homeY(int obj) {
        if (m.w(h0 + 0x29c) != 0) m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        if (stepTo(obj, 0x34, 0x1c, 0x38)) m.l(obj, m.l(obj + 0x3a));
        show(obj);
        chain(obj);
    }

    /** {@code h0_5a74} : routine complémentaire (+$4a), s'il y en a une. */
    void chain(int obj) {
        int r = m.l(obj + 0x4a);
        if (r != 0) call(r, obj);
    }

    // ------------------------------------------------------------------ ennemis divers

    /** {@code h0_a096} : chute (vy augmente d'un tous les 3 pas), dérive à vx + 3. */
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
     * {@code h0_9fee} : porteur qui longe le haut du décor (y suit le défilement vertical) et lâche un
     * objet ({@code h0_76f4}) tous les 8 pixels.
     */
    void carrier(int obj) {
        if ((m.w(obj + 0x1a) & 7) == 0)
            create((short) (m.w(obj + 0x1a) + 0x36), (short) (m.w(obj + 0x1c) + 0x26), h0 + 0x76f4, 0);
        int d0 = divu(m.l(h0 + 0x2b6), 0x2e);
        m.w(obj + 0x1c, (short) d0 + 0x18);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        short limit = (short) (scrollX() + 0x170);
        if ((short) (limit - m.w(obj + 0x1a)) < 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_8a2c} : chasseur : vise le point symétrique du vaisseau ({@code $120 − x}, {@code $130 − y}
     * à l'écran), accélère de ±1 par pas (vitesse bornée à ±8), tire.
     */
    void chaser(int obj) {
        short d0 = m.w(h0 + 0x6f4);
        if (m.w(h0 + 0x8a2a) != 0) d0 += 0x400;
        d0 -= scrollX();
        m.w(obj + 0x32, (short) (0x120 - d0 + scrollX()));
        m.w(obj + 0x34, (short) (0x130 - m.w(h0 + 0x6f8)));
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
    static final int BOSS_TOP = 0xa6d2, BOSS_CORE = 0xa6d6, BOSS_BOTTOM = 0xa6da, BOSS_TARGET = 0xa6c8,
            BOSS_FIRE_TIMER = 0xa6ce, BOSS_WAIT = 0xa6cc, BOSS_DYING = 0xa650;

    /** {@code h0_a194} : montée du boss, puis attente ({@code h0_a30e}). */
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
        m.l(obj, h0 + 0xa30e);
    }

    /** {@code h0_a2d2} / {@code h0_a2f0} : partie collée au cœur (±$50 en y). */
    void followCore(int obj, int dy) {
        int core = m.l(h0 + BOSS_CORE);
        m.l(obj + 0x1a, m.l(core + 0x1a));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + dy);
        show(obj);
    }

    /** Tir double du boss (deux {@code h0_78bc}, vy = ±2) ; si le second part, la partie clignote. */
    private void bossTwinShot(int obj) {
        m.w(h0 + MAX_OBJECTS, 5);
        int def = h0 + 0x78bc;
        m.w(def + 0x14, 2);
        create((short) (m.w(obj + 0x1a) + 0x28), (short) (m.w(obj + 0x1c) + 0xa), def, 0);
        m.w(def + 0x14, -2);
        if (create((short) (m.w(obj + 0x1a) + 0x28), (short) (m.w(obj + 0x1c) + 0x25), def, 0) >= 0)
            m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0xf236);
    }

    /** Minuterie de tir du boss : à zéro, tir double et nouvelle attente au hasard (0..max). */
    private void bossFireTimer(int obj, int max) {
        m.w(h0 + BOSS_FIRE_TIMER, m.w(h0 + BOSS_FIRE_TIMER) - 1);
        if (m.w(h0 + BOSS_FIRE_TIMER) >= 0) return;
        m.w(h0 + BOSS_FIRE_TIMER, random(max));
        bossTwinShot(obj);
    }

    /** {@code h0_a1dc} : partie haute / basse : tire, suit la trajectoire autour de la cible. */
    void bossPart(int obj) {
        bossFireTimer(obj, 0x60);
        short d1 = m.w(h0 + BOSS_TARGET), d2 = m.w(h0 + BOSS_TARGET + 2);
        if (m.w(h0 + BOSS_DYING) == 0) {
            pathXY(obj, d1, d2);
        } else if (pathXYOnce(obj, d1, d2) != 0) {
            m.l(m.l(h0 + BOSS_TOP), h0 + 0xa2d2);
            m.l(m.l(h0 + BOSS_BOTTOM), h0 + 0xa2f0);
        }
        show(obj);
    }

    /** {@code h0_5aec} : comme {@link #pathXY}, mais s'arrête en fin de table (renvoie −1). */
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

    /** {@code h0_a30e} : attente de $64 pas en avançant, puis le combat commence. */
    void bossWait(int obj) {
        m.w(h0 + BOSS_WAIT, m.w(h0 + BOSS_WAIT) + 1);
        if ((short) (m.w(h0 + BOSS_WAIT) - 0x64) >= 0) {
            m.l(m.l(h0 + BOSS_TOP), h0 + 0xa1dc);
            m.l(m.l(h0 + BOSS_BOTTOM), h0 + 0xa1dc);
            int core = m.l(h0 + BOSS_CORE);
            m.l(core, h0 + 0xa406);
            m.l(h0 + BOSS_TARGET, m.l(core + 0x1a));
            m.w(h0 + BOSS_TARGET, m.w(h0 + BOSS_TARGET) - 0x50);
            m.w(h0 + BOSS_TARGET + 2, m.w(h0 + BOSS_TARGET + 2) - 0x50);
        }
        bossFireTimer(obj, 0x20);
        m.w(obj + 0x1a, m.w(obj + 0x1a) + 1);
        show(obj);
    }

    private void bossTargetFrom(int obj) {
        m.l(h0 + BOSS_TARGET, m.l(obj + 0x1a));
        m.w(h0 + BOSS_TARGET, m.w(h0 + BOSS_TARGET) - 0x50);
        m.w(h0 + BOSS_TARGET + 2, m.w(h0 + BOSS_TARGET + 2) - 0x50);
    }

    /** {@code h0_a406} : le cœur choisit un point au hasard (ou la sortie s'il meurt) et y va. */
    void bossCoreMove(int obj) {
        m.w(h0 + 0xa6c4, (short) (random(0xf0) + 0x28 + scrollX()));
        m.w(h0 + 0xa6c6, (short) (random(0xb0) + 0x28));
        if (m.w(h0 + BOSS_DYING) != 0) {
            m.w(obj + 0x32, scrollX());
            m.w(obj + 0x32, m.w(obj + 0x32) + 0x104);
            m.w(obj + 0x34, 0x80);
            m.l(obj, h0 + 0x5904);
            m.l(obj + 0x4a, h0 + 0xa58c);
            m.l(obj + 0x3a, h0 + 0xa504);
            m.w(obj + 0x36, 3);
            m.w(obj + 0x38, 3);
        } else {
            m.w(obj + 0x32, m.w(h0 + 0xa6c4));
            m.w(obj + 0x34, m.w(h0 + 0xa6c6));
            m.l(obj, h0 + 0x5904);
            m.l(obj + 0x4a, h0 + 0xa58c);
            m.l(obj + 0x3a, h0 + 0xa406);
            int first = random(2), second = random(2);
            int core = m.l(h0 + BOSS_CORE);
            m.w(core + 0x36, second + 2);
            m.w(core + 0x38, first + 2);
        }
        show(obj);
        bossTargetFrom(obj);
    }

    /** {@code h0_a504} : le cœur sort ; quand les parties sont recollées, tout le boss coule. */
    void bossCoreLeave(int obj) {
        m.w(obj + 0x32, m.w(obj + 0x32) + 1);
        if (m.l(m.l(h0 + BOSS_TOP)) != h0 + 0xa2d2) {
            show(obj);
            bossTargetFrom(obj);
            return;
        }
        show(obj);
        m.l(h0 + BOSS_TARGET, m.l(obj + 0x1a));
        int[][] parts = {{BOSS_TOP, 3}, {BOSS_CORE, 2}, {BOSS_BOTTOM, 1}};
        for (int[] p : parts) {
            int a1 = m.l(h0 + p[0]);
            m.w(a1 + 0x14, p[1]);
            m.l(a1, h0 + 0xa652);
        }
    }

    /** {@code h0_a58c} : pendant ses déplacements, le cœur fixe la cible des parties et tire. */
    void bossCoreFire(int obj) {
        bossTargetFrom(obj);
        bossFireTimer(obj, 0x20);
        if (m.w(h0 + BOSS_DYING) == 0) return;
        int core = m.l(h0 + BOSS_CORE);
        m.w(core + 0x32, m.w(core + 0x32) + 1);
    }

    /** {@code h0_a652} : le boss coule. */
    void sinkBossPart(int obj) {
        m.l(m.l(h0 + BOSS_CORE) + 0x4a, 0);
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (m.w(obj + 0x1c) - 0x140) >= 0) { remove(obj); return; }
        show(obj);
    }

    /** {@code h0_a69a} : tir du boss ; disparaît au bord gauche. */
    void bossShot(int obj) {
        m.w(obj + 0x1a, m.w(obj + 0x1a) + m.w(obj + 0x12));
        m.w(obj + 0x1c, m.w(obj + 0x1c) + m.w(obj + 0x14));
        if ((short) (scrollX() - m.w(obj + 0x1a)) >= 0) { remove(obj); return; }
        show(obj);
    }

    /**
     * {@code h0_57d0} : tir ennemi visé : vitesse = écart au vaisseau (+$10, +$a) divisé par
     * $58/v en x et $50/v en y (v = {@code h0_570c}), doublée ; jamais nulle ; son $1a.
     */
    void aimShot(int obj) {
        int v = m.l(h0 + 0x570c);
        int d4 = divu(0x58, v), d5 = divu(0x50, v);
        m.l(m.l(obj + 0x1e) + 0x2a, h0 + 0xf096);
        m.w(obj + 0x4e, 2);
        int d2 = (m.uw(h0 + 0x6f4) + 0x10) & 0xffff, d3 = (m.uw(h0 + 0x6f8) + 0xa) & 0xffff;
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

    /** état des 4 voies ({@code h0_2854}, $14 octets par voie) ; table des sons ($12 octets) */
    static final int VOICES = 0x2854, SOUNDS = 0x321e;

    /**
     * {@code h0_2514} (via {@code h0_b48}) : bruitage {@code n} sur la voie {@code voice} (0-3).
     * Les sons $1b-$2e sont des voix digitalisées, jouées en flux sur la voie 2 (pas encore traduit).
     */
    void sound(int n, int voice) {
        n = (short) n;
        voice = (short) voice;
        if (m.w(h0 + 0x286) == 0) return;
        if (m.w(h0 + 0x2448) != 0 && voice == 2) return;
        boolean speech = (short) (n - 0x2f) < 0 && n >= 0x1b;
        if (speech) {                                                    // h0_2540 : voix, toujours sur la voie 2
            m.w(h0 + 0x2448, 1);
            m.b(h0 + 0x2512, 0xff);
            voice = 2;
        } else {
            if (voice == 2 && m.l(h0 + 0x378c) != 0) return;
            m.w(h0 + 0x2512, 0);
        }
        play(n, voice);
    }

    /** {@code h0_256a} : joue le son {@code n} (numéro, ou adresse d'un descripteur au-delà de $c8) sur la voie. */
    void play(int n, int voice) {
        stopVoice(voice);
        if (n > 0xc8) throw new Untranslated("h0_258a (son décrit par pointeur)");
        int a0 = h0 + SOUNDS + (n & 0xffff) * 0x12;
        m.custom(0x9a, 0x4000);                                          // h0_206e : courte attente,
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
                if (m.w(h0 + 0x2512) != 0) startSpeech(m.l(a0), m.uw(a0 + 4) * 2);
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
        if (voice == 2 && m.w(h0 + 0x2512) != 0) { m.custom(0x9c, 0x200); m.custom(0x9a, 0x8200); }
        m.w(h0 + 0x2440 + 2 * k, 1);
    }

    /**
     * {@code h0_2244} : voix digitalisée de {@code length} octets : recopiée en mémoire son
     * ({@code h3_0}) par blocs de 32 octets ; au-delà de $200 octets, seuls les $100 premiers le sont et
     * la suite est envoyée par l'interruption audio ({@code h0_2432}-{@code h0_2438}).
     */
    void startSpeech(int sample, int length) {
        m.custom(0x96, 4);
        m.custom(0x9a, 0x200);
        m.custom(0x9c, 0x200);
        int dst = h3;
        if (length > 0x200) {
            m.w(h0 + 0x2432, 0);
            m.l(h0 + 0x2434, length - 0x100);
            m.l(h0 + 0x2438, sample + 0x100);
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
        m.l(h0 + 0x2434, -1);
    }

    /** {@code h0_2a18} : coupe la voie (état remis à zéro, DMA coupé). */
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
        m.w(h0 + 0x2440 + 2 * k, 0);
        m.custom(0x96, 1 << k);
    }

    // ------------------------------------------------------------------ carte : colonne, apparitions

    /**
     * {@code h0_5e82} (interruption Copper, une fois par trame) : tous les 32 pas, une nouvelle colonne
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

    private void columnStep() {
        if (m.w(h0 + 0x29c) == 0) return;
        m.w(h0 + 0x60be, m.w(h0 + 0x60be) + 1);
        if (m.uw(h0 + 0x60be) > 0x14) {
            if (m.w(h0 + 0x60be) != 0x20) return;
            m.w(h0 + 0x60be, 0);
            m.l(h0 + 0x60c6, 0);
            m.l(h0 + 0x60ca, 0);
            m.l(h0 + 0x60ce, m.l(h0 + 0x60ce) + 2);
            return;
        }
        int a0 = m.l(h0 + 0x60c2) + m.l(h0 + 0x60ca) + m.l(h0 + 0x60ce);
        m.w(h0 + 0x2ae, m.uw(h0 + 0x60be) << 4);
        m.w(h0 + 0x2ac, scrollX() + 0x160);
        int word = m.uw(a0);
        int tile = word & 0x3ff;
        int a1 = h3 + 0x1fc22 + m.l(h0 + 0x60c6) + m.l(h0 + 0x60ce);
        m.l(h0 + 0x60c6, m.l(h0 + 0x60c6) + 0x2e0);
        m.l(h0 + 0x60ca, m.l(h0 + 0x60ca) + 0x578);
        int src = m.l(h1 + (short) (tile * 4));
        for (int copy = 0; copy < 3; copy++) {                         // trois écrans
            for (int plane = 0; plane < 5; plane++) {
                for (int row = 0; row < 16; row++) m.w(a1 + row * 0x2e, m.w(src + row * 0x28));
                a1 += 0x3980;
                src += 0x5000;
            }
            src -= 0x19000;
        }
        if (m.w(h0 + 0x28c) == 0) return;
        int code = word >>> 10;
        if (code != 0) m.l(h0 + 0x4dec, 0);
        spawn(code);
    }

    /** {@code h0_60d6} : répartiteur des codes d'apparition de la carte (64 entrées). */
    void spawn(int code) {
        short x = m.w(h0 + 0x2ac), y = m.w(h0 + 0x2ae);
        switch (code) {
            case 0, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 56, 58, 62 -> { }
            case 1 -> createFromList(8, x, y, 0x851a, 0x851e);
            case 2 -> createFromList(8, x, y, 0x852e, 0x8532);
            case 3 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x6bd2, 0); }
            case 4 -> {
                if (m.w(h0 + 0x8a2a) != 0) return;
                m.l(h0 + 0x5710, 0);
                m.w(h0 + MAX_OBJECTS, 0xf);
                create(x, y, h0 + 0x719c, 0);
            }
            case 5 -> { m.w(h0 + 0x8a2a, 1); m.l(h0 + 0x5710, 2); }
            case 6 -> {
                if (m.w(h0 + 0x29c) == 0 || m.w(h0 + 0x28c) == 0) return;
                m.w(h0 + MAX_OBJECTS, 0xa);
                create(x, y, h0 + 0x73d6, 0);
            }
            case 7 -> {
                m.w(h0 + MAX_OBJECTS, 8);
                toggleAlt();
                int first = create(x, y, h0 + 0x7448, 0);
                if (first < 0) return;
                toggleAlt();
                int second = create(m.w(h0 + 0x2ac), m.w(h0 + 0x2ae), h0 + 0x74ba, 0);
                if (second < 0) return;
                m.l(second + 0x2e, first);
            }
            case 8 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x752c, 0); }
            case 9 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x759e, 0); }
            case 10 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x7610, 0); }
            case 11 -> { m.w(h0 + MAX_OBJECTS, 0xa); create((short) (scrollX() - 0x80), 0x30, h0 + 0x7682, 0); }
            case 12 -> bossArrives();
            case 13 -> m.w(h0 + BOSS_DYING, 1);
            case 14 -> afterBoss(0);                                     // d1 = 0 après la copie des cases
            case 15 -> m.w(h0 + 0x8c9e, 1);
            case 16 -> { m.w(h0 + MAX_OBJECTS, 9); create(x, y, h0 + 0x7a12, 0); }
            case 17 -> column17(x);
            case 18 -> {
                m.w(h0 + MAX_OBJECTS, 0xa);
                create((short) (x + 0x20), 0x94, h0 + 0x7cbe, 0);
                create((short) (m.w(h0 + 0x2ac) + 0x20), 0x94, h0 + 0x7d30, 0);
            }
            case 19 -> throw new Untranslated("h0_66e8 (objet rattaché)");
            case 20 -> {
                if (m.w(h0 + 0x8a2a) != 0) return;
                if (enemiesRemain()) return;
                m.w(h0 + MAX_OBJECTS, 0xf);
                create(x, y, h0 + 0x720e, 0);
            }
            case 21 -> m.w(h0 + 0x8a2a, 1);
            case 22 -> wave(x, y, 0x7a84, false);
            case 23 -> { m.w(h0 + MAX_OBJECTS, 8); create(x, y, h0 + 0x79a0, 0); }
            case 24 -> levelEnd(x, y);
            case 25 -> createFromList(9, x, y, 0x84f2, 0x84f6);
            case 26 -> throw new Untranslated("h0_6860");
            case 27 -> wave(x, y, 0x7af6, true);
            case 39 -> { m.w(h0 + 0x55ec, -1); nextWave(); }
            case 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53 -> {
                m.w(h0 + 0x55ec, code - 37);                               // h0_6954… : 3 à $10
                nextWave();
            }
            case 54 -> sound(0x26, 2);
            case 55 -> sound(0x28, 2);
            case 57 -> weaponVoice();
            case 59 -> m.w(h0 + 0x2ee, 0);
            case 60 -> {
                m.w(h0 + 0x770, m.w(h0 + 0x2a8) - 0x190);
                m.l(h0 + 0x5710, 0);
            }
            case 61 -> toggleAlt();
            case 63 -> { m.w(h0 + 0x29c, 0); m.w(h0 + 0x2a0, 1); }
            default -> throw new Untranslated("code d'apparition " + code);
        }
    }

    /** {@code h0_6a62} : bascule {@code h0_2de} (variante des ennemis). */
    void toggleAlt() {
        m.w(h0 + 0x2de, ~m.w(h0 + 0x2de));
    }

    /** {@code h0_620c}… : définition suivante d'une liste circulaire de définitions (−1 = reboucler). */
    private void createFromList(int max, short x, short y, int cursor, int first) {
        if (max >= 0) m.w(h0 + MAX_OBJECTS, max);
        m.l(h0 + cursor, m.l(h0 + cursor) + 4);
        int a0 = m.l(h0 + cursor);
        if (m.l(a0) < 0) { a0 = h0 + first; m.l(h0 + cursor, a0); }
        create(x, y, m.l(a0), 0);
    }

    /** {@code h0_4df0} : reste-t-il un ennemi actif (état &lt; 1) dans les 15 premiers emplacements ? */
    boolean enemiesRemain() {
        for (int i = 0; i < 15; i++) {
            int obj = m.l(h0 + SLOTS + 4 * i);
            if (obj != 0 && (short) (m.w(obj + 0x4e) - 1) < 0) return true;
        }
        return false;
    }

    /** {@code h0_63de} : arrivée du boss (trois parties), une seule fois, quand l'écran est vide. */
    void bossArrives() {
        if (m.w(h0 + 0x64f4) != 0) return;
        if (enemiesRemain()) return;
        m.w(h0 + MAX_OBJECTS, 0xa);
        m.w(h0 + 0x64f4, 1);
        m.w(h0 + 0x64f0, m.w(h0 + 0x2ac));
        m.w(h0 + 0x64f2, m.w(h0 + 0x2ae));
        for (int i = 0; i < 3; i++) {
            short x = m.w(h0 + 0x64f0), y = (short) (m.w(h0 + 0x64f2) + 0x50);
            int def = m.l(h0 + BOSS_TOP) == 0 ? 0x7766 : m.l(h0 + BOSS_CORE) == 0 ? 0x77d8 : 0x784a;
            int obj = create(x, y, h0 + def, 0);
            int slot = m.l(h0 + BOSS_TOP) == 0 ? BOSS_TOP : m.l(h0 + BOSS_CORE) == 0 ? BOSS_CORE : BOSS_BOTTOM;
            m.l(h0 + slot, obj < 0 ? m.l(h0 + slot) : obj);
            if (obj < 0) throw new Untranslated("h0_6474 (partie du boss non créée)");
        }
    }

    /**
     * {@code h0_65dc} : colonne de cinq tourelles ({@code $7b68}, {@code $7bda}, {@code $7c4c}…) espacées
     * de $30, en haut ou décalée une fois sur deux ; chacune reçoit un sens (+$48 = 2, 1, 0, −1, −2).
     */
    void column17(short x) {
        m.w(h0 + MAX_OBJECTS, 0xa);
        short y = 0x18;
        m.w(h0 + 0x66a0, ~m.w(h0 + 0x66a0));
        if (m.w(h0 + 0x66a0) != 0) y += 0x30;
        int[] defs = {0x7b68, 0x7bda, 0x7c4c, 0x7bda, 0x7b68};
        int[] dirs = {2, 1, 0, -1, -2};
        for (int i = 0; i < 5; i++) {
            int obj = create(x, y, h0 + defs[i], 0);
            if (obj >= 0) m.w(obj + 0x48, dirs[i]);
            y += 0x30;
        }
    }

    /**
     * {@code h0_68cc} / {@code h0_6750} : vague de cinq ennemis ; le premier n'apparaît que sur la
     * rangée 1 et avec moins de 6 objets ; décalage vertical commun au hasard (−$40..$40).
     */
    void wave(short x, short y, int def, boolean counted) {
        if (m.w(h0 + 0x67c2) == 0) {
            if (m.w(h0 + 0x2ae) != 0x10) return;
            if ((short) (m.w(h0 + OBJECT_COUNT) - 6) >= 0) return;
            if (counted) nextWave();
            m.w(h0 + 0x999c, (short) (random(0x80) - 0x40));
        }
        m.w(h0 + 0x67c2, m.w(h0 + 0x67c2) + 1);
        if ((short) (m.w(h0 + 0x67c2) - 5) >= 0) m.w(h0 + 0x67c2, 0);
        m.w(h0 + MAX_OBJECTS, 0xa);
        create(m.w(h0 + 0x2ac), m.w(h0 + 0x2ae), h0 + def, 0);
    }

    /** {@code h0_5630} : nouvelle vague : compteur suivant ({@code h0_4fe6}), initialisé à {@code h0_55ec}. */
    void nextWave() {
        m.l(h0 + 0x4fe6, m.l(h0 + 0x4fe6) + 2);
        int a0 = m.l(h0 + 0x4fe6);
        if (m.w(a0) == (short) 0xfffe) { a0 = h0 + 0x55ee; m.l(h0 + 0x4fe6, a0); }
        m.w(a0, m.w(h0 + 0x55ec));
    }

    /** {@code h0_406c} : annonce vocale de l'arme du joueur 1 quand elle change. */
    void weaponVoice() {
        int p = h0 + 0x6f4;
        int d0 = m.w(p + 0x30);
        if (d0 == 0) return;
        int idx = (short) (d0 - 1);
        int a1 = h0 + 0x8f4 + 2 * idx;
        int a2 = m.l(h0 + 0x40c4 + 4 * idx);
        if (m.w(a2) == m.w(a1)) return;
        int a6 = m.l(h0 + 0x4112 + 4 * idx);
        if (m.w(m.l(h0 + 0x40ea + 4 * idx)) != 0) a6 += 0x120;
        speak(a6);
    }

    /** {@code h0_3710} : met une annonce vocale en file. */
    void speak(int a6) {
        if (m.w(h0 + 0x2448) != 0) return;
        m.w(h0 + 0x37b4, 1);
        m.l(h0 + 0x37b6, 0);
        m.l(h0 + 0x3790, a6);
        m.l(h0 + 0x378c, 0);
    }

    /** {@code h0_67ea} : fin du niveau (quand l'écran est vide) : arrivée de l'objet de fin {@code $7364}. */
    void levelEnd(short x, short y) {
        if (enemiesRemain()) return;
        m.w(h0 + 0x3074, 3);
        m.b(h0 + 0x3076, 0);
        m.w(h0 + 0xd00, 0);
        toggleCopperPart();
        m.l(h0 + 0x5710, 2);
        m.l(h0 + 0x2ea, h0 + 0xb3dc);
        m.w(h0 + 0x685e, 1);
        m.w(h0 + 0x74c, 0);
        m.w(h0 + 0x74a, 0);
        m.w(h0 + MAX_OBJECTS, 2);
        create((short) (m.w(h0 + 0x2ac) + 0x40), m.w(h0 + 0x2ae), h0 + 0x7364, 0);
    }

    /** {@code h0_cbe} : bascule une partie de la liste Copper ({@code h0_d00}, {@code h0_2ba}). */
    void toggleCopperPart() {
        m.w(h0 + 0xd00, ~m.w(h0 + 0xd00));
        if (m.w(h0 + 0xd00) != 0) {
            m.w(h0 + 0x2ba, -1);
            m.l(h2 + 0x23c5e, -2);
        } else {
            m.w(h0 + 0x2ba, 0);
            m.l(h2 + 0x23c56, 0x980000);
            m.l(h2 + 0x23c5a, 0x980000);
            m.l(h2 + 0x23c5e, 0x980000);
        }
        copperCopy();
    }

    // ------------------------------------------------------------------ objets

    /**
     * {@code h0_5786} : tir ennemi en ligne droite ; disparaît en sortant de l'écran (x hors de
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
    }

    /** {@code h0_58a8} : retire l'objet sans changer le compte des objets actifs. */
    void removeKeepCount(int obj) {
        short count = m.w(h0 + OBJECT_COUNT);
        remove(obj);
        m.w(h0 + OBJECT_COUNT, count);
    }

    /** {@code h0_4f72} : retire l'objet (libère son emplacement et son entrée d'affichage). */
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
}
