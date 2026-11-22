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
public final class Level1 {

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
                case 0x9bca -> gunshipBack(obj);
                default -> { untranslated = String.format("h0_%x", routine - h0); return false; }
            }
            return true;
        } catch (Untranslated u) {
            untranslated = u.getMessage();
            return false;
        }
    }

    /** dernière branche non traduite rencontrée (outils de test) */
    public String untranslated;

    /** Routine appelée par adresse ({@code jmp (a1)}, champ +$4a…). */
    void call(int routine, int obj) {
        switch (routine - h0) {
            case 0xa58c -> bossCoreFire(obj);
            default -> throw new Untranslated(String.format("h0_%x (appel)", routine - h0));
        }
    }

    /** Branche du code d'origine pas encore traduite (l'appel est alors laissé au code d'origine). */
    static final class Untranslated extends RuntimeException {
        Untranslated(String where) {
            super(where, null, false, false);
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
        init(m.l(def + 4), obj, def);
        m.w(h0 + OBJECT_COUNT, m.w(h0 + OBJECT_COUNT) + 1);
        return obj;
    }

    /** Routine d'initialisation d'une définition (a5 = objet, a0 = définition). */
    void init(int routine, int obj, int def) {
        switch (routine - h0) {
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
        if (m.w(a2 + 0x1c) == 0x7cfe) throw new Untranslated("h0_813c (éclair de l'épave)");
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
        if ((short) (n - 0x2f) < 0 && n >= 0x1b) throw new Untranslated("h0_2540 (voix)");
        if (voice == 2 && m.l(h0 + 0x378c) != 0) return;
        m.w(h0 + 0x2512, 0);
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
                if (m.w(h0 + 0x2512) != 0) throw new Untranslated("h0_27a4 (voix)");
                m.custom(0xc0, m.l(a0) >>> 16); m.custom(0xc2, m.l(a0));
                m.custom(0xc4, m.w(a0 + 4)); m.custom(0xc8, m.w(a0 + 6)); m.custom(0xc6, m.w(a0 + 8));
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
