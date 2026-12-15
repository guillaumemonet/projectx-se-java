package px.engine.bonus;

import px.engine.LevelCode.Untranslated;
import px.engine.Mem;

/**
 * Le bonus (tunnel entre les niveaux 2-3, 3-4 et 4-5), traduit du programme d'origine (hunk 0, chargé en
 * {@code $10000}) : le vaisseau vole dans un tunnel qui défile en profondeur, ramasse des objets (6 donnent
 * une vie), accélère au tir quand il est à pleine vitesse ; le score monte de 5 tous les deux tours.
 *
 * <p>Le programme d'origine est calé sur le faisceau : chaque tour de boucle principale attend la ligne 255
 * (manette, sprites, objets, collisions), puis la ligne 304 (tunnel). La VBL ({@code h0_2de2}) joue la
 * musique, les bruitages, les fondus, lit le clavier et anime le vaisseau. Les attentes sont fournies par
 * le moteur ({@link Beam}) ; les routines très longues sur le 68000 (décompression, précalcul du tunnel)
 * laissent passer le même nombre de VBL que l'original.
 *
 * <p>Branches mortes de l'original, non traduites (données figées dans le programme) : mode autonome
 * ({@code h0_28e76} = 0 : touche P), enregistrement de démo ({@code h0_28e7c}), mode d'essai
 * ({@code h0_28e78}), fondu de type 1 ({@code h0_e216}, jamais appelé), bruitages décrits par une suite
 * ({@code h0_ebc0}).
 */
public final class Bonus {

    /** Attentes du programme, fournies par le moteur. */
    public interface Beam {
        /** jusqu'au début de la trame suivante (après la VBL) */
        void nextFrame();

        /** jusqu'à la ligne 255 ({@code VHPOSR} = $ff) : la boucle principale est alors « au repos » */
        void line255();

        /** jusqu'à la ligne 304 ({@code VHPOSR} ≥ $30) */
        void line304();
    }

    public final Mem m;
    public final int h0;
    public Beam beam;

    /**
     * Registre d5 du programme principal, lu par la musique sous interruption ({@code h0_f31e}) : 0 dès le
     * départ (chargeur) et après chaque fondu ({@code h0_e3ae}/{@code h0_e568} le remettent à zéro).
     */
    private static final int MAIN_D5 = 0;

    // variables du programme (décalages dans le hunk 0)
    static final int SHIP = 0xb858, SHIP2 = 0xb874;              // sprites du vaisseau (deux moitiés)
    static final int LEVEL_BLOCK = 0x28e60, PLAYER_BLOCK = 0x28ea4, PLAYER = 0x28e74;
    static final int NO_MUSIC = 0x28e7a, MUSIC_ON = 0x28e7e;
    static final int SPEED = 0x6a86, MAX_SPEED = 0x6a70, DEAD = 0x6a6c, END_COUNT = 0x6a68, ITEMS = 0x6a6a;
    static final int STEP = 0x6a82, KEY = 0x6074, DIRECTION = 0x2a64;

    public Bonus(Mem m, int h0) {
        this.m = m;
        this.h0 = h0;
    }

    private void nextFrame() {
        beam.nextFrame();
    }

    /** {@code h0_2d2c} : attente de la VBL suivante (indicateur {@code h0_2d3c}). */
    private void vblWait() {
        m.w(h0 + 0x2d3c, 0);
        while (m.w(h0 + 0x2d3c) == 0) nextFrame();
    }

    private boolean firePressed() {
        return (m.cia(0xbfe001) & 0x80) == 0;
    }

    private boolean demo() {
        return m.l(m.l(h0 + LEVEL_BLOCK) + 0xc) != 0;
    }

    // ------------------------------------------------------------------ programme

    /**
     * {@code h0_0} : le bonus, pour chaque joueur encore en vie (bloc du chargeur {@code a1} : score, vies,
     * vaisseau de chaque joueur, 8 octets par joueur). Renvoie d0 : 0, ou −1 si le joueur abandonne (Échap,
     * ou tir pendant la démo).
     */
    public int run(int a0, int a1) {
        if (m.w(h0 + 0x28e76) == 0 || m.w(h0 + 0x28e78) != 0 || m.w(h0 + 0x28e7c) != 0)
            throw new Untranslated("bonus : mode autonome, d'essai ou d'enregistrement");
        init(a0, a1);
        scoreLines();
        if (m.w(h0 + NO_MUSIC) == 0) {
            m.cia(0xbfe001, m.cia(0xbfe001) | 2);                        // filtre audio coupé
            musicInit();
            m.w(h0 + MUSIC_ON, 1);
        }
        sound(0x2c, 0);
        boolean aborted = false;
        do {
            sound(0x19, 2);                                                 // h0_38 : moteur
            m.w(h0 + 0x28e80, 0x238);
            m.w(h0 + 0x28ea0, 0);
            m.w(h0 + MAX_SPEED, 0xd);
            m.w(h0 + 0x28ea2, 0);
            m.l(h0 + 0x28e86, 0);
            m.l(h0 + 0x28e8a, 0);
            m.l(h0 + 0x956e, 0);
            m.l(h0 + 0x28e92, 0);
            m.w(h0 + 0x28e90, 0);
            m.w(h0 + 0x28e8e, 0);
            if (m.l(m.l(h0 + PLAYER_BLOCK) + 4) >= 0 && !play()) {
                aborted = true;
                break;
            }
            if (m.w(h0 + NO_MUSIC) != 0) break;                             // h0_234
            m.l(h0 + PLAYER_BLOCK, m.l(h0 + PLAYER_BLOCK) + 8);
            m.w(h0 + PLAYER, m.w(h0 + PLAYER) + 1);
        } while (m.w(h0 + PLAYER) != 2);
        if (aborted) m.l(h0 + 0x2a6, -1);                                   // h0_298
        if (m.w(h0 + NO_MUSIC) == 0) {                                      // h0_254
            m.w(h0 + MUSIC_ON, 0);
            m.custom(0xa8, 0);
            m.custom(0xb8, 0);
            m.custom(0xc8, 0);
            m.custom(0xd8, 0);
            m.custom(0x96, 0xf);
        }
        interruptsRestore();
        return m.l(h0 + 0x2a6);
    }

    /** {@code h0_9a} à {@code h0_230} : le tunnel d'un joueur ; faux si le joueur abandonne. */
    private boolean play() {
        loadTunnel();
        tunnelInit();
        speeds();
        tunnelStep();
        fadeIn();
        pressFire();
        shipInit();
        m.custom(0x98, 0xffc);                                              // CLXCON
        m.w(0xdff00e);                                                      // CLXDAT relu (remis à zéro)
        while (true) {
            m.w(h0 + 0x6a88, 1);                                            // h0_c4
            beam.line255();
            copyScroll();
            demoPlayback();
            joystick();
            shipSprites();
            items();
            speeds();
            depth();
            collisions();
            beam.line304();
            tunnelStep();
            boolean check = demo() || firePressed();                        // h0_10c
            if (check && m.w(h0 + MAX_SPEED) == m.w(h0 + SPEED)) {
                m.w(h0 + 0x28e90, 1);
                if (m.w(h0 + 0x28ea0) == 0) {
                    m.w(h0 + 0x28ea0, 1);
                    sound(0x35, 3);
                }
            }
            int block = m.l(h0 + PLAYER_BLOCK);                             // h0_164 : score
            if (m.w(h0 + DEAD) == 0) {
                int t = ~m.w(h0 + 0x2aa) & 0xffff;
                m.w(h0 + 0x2aa, t);
                if (t != 0) {
                    m.l(block, m.l(block) + 5);
                    if (m.w(h0 + 0x28e90) != 0) m.l(block, m.l(block) + 10);
                }
            }
            scoreLine();
            if (demo() && firePressed()) return false;
            if (m.u8(h0 + KEY) == 0x45) return false;                       // Échap
            if (m.u8(h0 + KEY) == 0x19) {                                   // P : pause
                m.b(h0 + KEY, 0);
                while (m.u8(h0 + KEY) != 0x19) nextFrame();
                m.b(h0 + KEY, 0);
            }
            if (m.w(h0 + END_COUNT) != 0) {                                 // h0_206 : fin du tunnel
                m.w(h0 + END_COUNT, m.w(h0 + END_COUNT) - 1);
                if (m.w(h0 + END_COUNT) == 1) {
                    m.w(h0 + END_COUNT, 0);
                    extraLife();
                    gameOver();
                    fadeOut();
                    return true;
                }
            }
        }
    }

    /** {@code h0_2ac} : départ : blocs du chargeur, interruptions, écran, sprites, hasard, pointeurs Copper. */
    private void init(int a0, int a1) {
        m.l(h0 + LEVEL_BLOCK, a0);
        m.l(h0 + PLAYER_BLOCK, a1);
        m.w(h0 + NO_MUSIC, m.w(m.l(h0 + LEVEL_BLOCK) + 0xe));
        interruptsInit();
        m.customL(0x80, h0 + 0x28548);
        tileTable();
        spriteInit(h0 + SHIP);
        spriteInit(h0 + SHIP2);
        int d0 = m.cia(0xbfe801);                                           // horloge du CIA (trames)
        vblWait();
        int d1 = m.cia(0xbfe801);
        d0 = (d0 & 0xffff) * (d1 & 0xffff);
        d1 += d0;                                                           // h0_434 : graine
        m.l(h0 + 0x48e, d0);
        m.l(h0 + 0x492, d1);
        random();
        copperPointers(h0 + 0x58004, h0 + 0x28748, 3, 0x170);
        copperPointers(h0 + 0x584b4, h0 + 0x28d7c, 3, 0x170);
        m.l(h0 + 0x28738, 0xfffffffe);
        m.w(h0 + 0x2867e, 0x20);
    }

    /** {@code h0_22c6} : {@code n} pointeurs Copper (mot fort en +2, faible en +6) vers {@code a}, {@code a + step}… */
    private void copperPointers(int a, int list, int n, int step) {
        for (int i = 0; i < n; i++, list += 8, a += step) {
            m.w(list + 6, a);
            m.w(list + 2, a >>> 16);
        }
    }

    /** {@code h0_43e} : hasard sur 64 bits (×$20003 après avoir forcé les bits bas) ; renvoie le mot long fort. */
    private int random() {
        long lo = m.l(h0 + 0x48e) & 0xffffffffL, hi = m.l(h0 + 0x492);
        lo = (lo & 0xffffff00L) | (lo & 0x0e) | 0x20;                     // andi.b #$e / ori.b #$20
        long x = (hi << 32) | lo;
        long x2 = x << 1;
        x = x + x2 + (x2 << 16);
        m.l(h0 + 0x48e, (int) x);
        m.l(h0 + 0x492, (int) (x >>> 32));
        return (int) (x >>> 32);
    }

    /** {@code h0_47a} : nombre au hasard dans [0, n] (mot) ; n = −1 : rien. */
    private int random(int n) {
        int d2 = (n + 1) & 0xffff;
        if (d2 == 0) return (n & 0xffff0000) | d2;
        int d0 = random() >>> 16;
        return (d0 % d2) & 0xffff;
    }

    /** {@code h0_69a} : lignes de score des deux joueurs. */
    private void scoreLines() {
        int save = m.w(h0 + PLAYER);
        m.w(h0 + PLAYER, 0);
        scoreLine();
        m.w(h0 + PLAYER, 1);
        m.l(h0 + PLAYER_BLOCK, m.l(h0 + PLAYER_BLOCK) + 8);
        scoreLine();
        m.l(h0 + PLAYER_BLOCK, m.l(h0 + PLAYER_BLOCK) - 8);
        m.w(h0 + PLAYER, save);
    }

    /** {@code h0_70a} : ligne du joueur courant (score, objets, vies) dessinée en haut ou en bas. */
    private void scoreLine() {
        boolean second = m.w(h0 + PLAYER) != 0;
        int block = m.l(h0 + PLAYER_BLOCK);
        digits(m.l(block));
        int a0 = h0 + 0x7ca, a1 = h0 + (second ? 0x6f4 : 0x6d8) + 6;
        for (int i = 0; i < 6; i++) {
            int c = m.u8(--a0);
            if (c != 0) m.b(a1--, c);
        }
        m.b(h0 + (second ? 0x703 : 0x6e7), m.w(h0 + ITEMS) + 0x30);
        int lives = m.l(m.l(h0 + PLAYER_BLOCK) + 4);
        if ((short) lives < 0) lives = 0;
        m.b(h0 + (second ? 0x6f2 : 0x6d6), lives + 0x30);
        if (second) text(h0 + 0x6ee, h0 + 0x584be);
        else text(h0 + 0x6d2, h0 + 0x5800e);
    }

    /** {@code h0_904} : nombre en chiffres ASCII dans {@code h0_7c4} (sans zéros de tête ; 0 : « 000000 »). */
    private void digits(int d0) {
        m.l(h0 + 0x7c4, 0);
        m.l(h0 + 0x7c8, 0);
        int a0 = h0 + 0x7c4;
        if (d0 == 0) {
            for (int i = 0; i < 6; i++) m.b(a0 + i, 0x30);
            return;
        }
        int a1 = h0 + 0x9d4;
        if (Integer.compareUnsigned(d0, 0x3b9ac9ff) > 0) {
            m.l(a0, 0x39393939);
            m.l(a0 + 4, 0x39393939);
            m.b(a0 + 8, 0x39);
            a0 += 9;
        } else {
            m.l(h0 + 0x9fc, 0);
            int d2 = 0x30;
            while (m.l(a1) != 0) {
                int d1 = m.l(a1);
                d0 -= d1;
                d2 = (d2 & ~0xff) | ((d2 + 1) & 0xff);
                if (d0 != 0) {
                    if (d0 > 0) continue;
                    d0 += d1;
                    d2 -= 1;
                }
                a1 += 4;                                                    // h0_960
                if (m.u8(h0 + 0x9fc) != 0 || (d2 & 0xff) != 0x30) {
                    m.b(a0++, d2);
                    m.b(h0 + 0x9fc, 1);
                }
                d2 = 0x30;
            }
        }
        while (m.u8(a0) != 0) m.b(a0++, 0x20);                              // h0_9a6
    }

    /** {@code h0_a00} : texte en police 8×8 ({@code h0_58964}), 3 plans de $170 octets, lignes de $2e. */
    private void text(int a0, int a1) {
        int font = h0 + 0x58964;
        while (true) {
            int c = m.u8(a0++);
            if (c == 0) return;
            if (c != 0x20 || (byte) (c - 0x3a) >= 0) {
                int d0 = (byte) (c - 0x3a) >= 0 ? (c - 0x41) & 0xff : (c - 0x16) & 0xff;
                int a5 = font + d0, a2 = a1;
                for (int plane = 0; plane < 3; plane++, a2 += 0x170, a5 += 0x140)
                    for (int row = 0; row < 8; row++) m.b(a2 + 0x2e * row, m.u8(a5 + 0x28 * row));
            }
            a1++;
        }
    }

    /** {@code h0_21dc} : grand texte (police {@code h0_58d24}) dans l'écran : 3 plans de $3e80, lignes de $32. */
    private void bigText(int a0, int a1) {
        int font = h0 + 0x58d24;
        while (true) {
            int c = m.u8(a0++);
            if (c == 0) return;
            int a5;
            if ((byte) (c - 0x3a) >= 0) a5 = font + ((c - 0x41) & 0xff);
            else if (c == 0x20) a5 = font + 0x27;
            else a5 = font + ((c - 0x16) & 0xff);
            int a2 = a1;
            for (int plane = 0; plane < 3; plane++, a2 += 0x3e80, a5 += 0x140)
                for (int row = 0; row < 8; row++) m.b(a2 + 0x32 * row, m.u8(a5 + 0x28 * row));
            a1++;
        }
    }

    /** {@code h0_adc} : « appuyez sur feu » (sauf en démo), attente du tir puis de son relâchement. */
    private void pressFire() {
        if (demo()) return;
        bigText(h0 + (m.w(h0 + PLAYER) != 0 ? 0xb54 : 0xb41), h0 + 0x482af);
        while (!firePressed()) nextFrame();
        while (firePressed()) nextFrame();
        bigText(h0 + 0xb2e, h0 + 0x482af);
    }

    /** {@code h0_36e} : sprites du vaisseau mis en place (animation montée puis neutre). */
    private void shipInit() {
        m.w(h0 + DIRECTION, -1);
        shipAnimation();
        spriteUpdate(h0 + SHIP);
        spriteUpdate(h0 + SHIP2);
        m.w(h0 + DIRECTION, 0);
        shipAnimation();
        for (int i = 0; i < 6; i++) {
            spriteUpdate(h0 + SHIP);
            spriteUpdate(h0 + SHIP2);
        }
    }

    /** {@code h0_2d3e} : un des tunnels (au hasard, sauf sans musique), recopié puis décompressé en {@code h0_342c0}. */
    private void loadTunnel() {
        if (m.l(h0 + 0x27ba) != 0) return;
        int d0 = random(3);
        int a0 = h0 + 0x2d92;
        if (m.w(h0 + NO_MUSIC) == 0) a0 += (short) d0 * 4;
        a0 = m.l(a0);
        int a1 = h0 + 0x342c0;
        for (int i = 0; i < 0x947; i++) m.l(a1 + 4 * i, m.l(a0 + 4 * i));
        unpack(h0 + 0x342c0);
        nextFrame();                                                        // durée sur le 68000 : une VBL
    }

    /** {@code h0_e946} : décompression « ATN! » (Imploder) sur place. */
    private void unpack(int at) {
        int end = m.l(at + 8);
        byte[] packed = java.util.Arrays.copyOfRange(m.ram, at, at + end + 0x32);
        byte[] out = px.disk.Imploder.decompress(packed, 0);
        for (int i = 0; i < out.length; i++) m.b(at + i, out[i]);
    }

    /** {@code h0_6a96} : table des 640 cases du tunnel ({@code h0_6ac2}) : 32 rangées de 20 cases. */
    private void tileTable() {
        int a0 = h0 + 0x6ac2, d2 = h0 + 0x28ec0;
        for (int row = 0; row < 0x20; row++, d2 += 0x258)
            for (int col = 0; col < 0x14; col++, d2 += 2, a0 += 4) m.l(a0, d2);
    }

    /** {@code h0_68f8} : tunnel au départ (précalcul de $180 pas), couleurs, sprites, listes Copper. */
    private void tunnelInit() {
        m.w(h0 + SHIP, 0x40);
        m.w(h0 + SHIP2, 0x50);
        m.w(h0 + SHIP + 2, 0x68);
        m.w(h0 + SHIP2 + 2, 0x78);
        vblWait();
        m.customL(0x80, h0 + 0x28548);
        m.l(h0 + 0x6a8a, 0x3e8);
        m.l(h0 + 0x6a8e, 0x1cc);
        m.l(h0 + 0x6a76, h0 + 0x34f34);
        m.l(h0 + 0x6a7a, h0 + 0x466b2);
        m.l(h0 + 0x6a92, h0 + 0x46684);
        m.l(h0 + 0x9572, h0 + 0x9576);
        m.w(h0 + DEAD, 0);
        m.l(h0 + 0x6a7e, 0);
        m.w(h0 + 0x6a72, 0);
        m.w(h0 + ITEMS, 0);
        m.w(h0 + 0x6a74, 0);
        m.l(h0 + STEP, 0);
        m.w(h0 + 0x6a88, 0);
        m.w(h0 + 0x6a6e, 0);
        m.w(h0 + END_COUNT, 0);
        m.w(h0 + SPEED, 1);
        for (int i = 1; i <= 0x180; i++) {
            tunnelStep();
            if (i == 141 || i == 282) nextFrame();                         // VBL sur le 68000 (pas 141 et 282)
        }
        copperColours(h0 + 0x28e00, h0 + 0x28618, 0x10);
        clearWaits();
        spriteAnimation(h0 + SHIP, h0 + 0xb890);
        spriteAnimation(h0 + SHIP2, h0 + 0xb950);
        planes();
        bands();
        m.w(h0 + SPEED, 0x10);
        for (int i = 0; i < 0x10; i++) depths();
        for (int a : new int[]{0x287ce, 0x2880a, 0x28846, 0x28882, 0x288be, 0x288fa, 0x28936, 0x28972, 0x289ae, 0x289ea,
                0x28a26, 0x28a62})
            m.w(h0 + a, 0);
        m.customL(0x80, h0 + 0x28558);
        m.w(h0 + SPEED, 1);
    }

    /** {@code h0_e3a2} : {@code n} couleurs (mots) recopiées dans une liste Copper (valeurs en +2, pas de 4). */
    private void copperColours(int src, int list, int n) {
        list += 2;
        for (int i = 0; i < (n & 0xff); i++, src += 2, list += 4) m.w(list, m.w(src));
    }

    /** {@code h0_6596} : couleurs des 24 bandes du tunnel effacées (7 mots à partir de +$22). */
    private void clearWaits() {
        for (int a : new int[]{0x287c8, 0x28804, 0x28840, 0x2887c, 0x288b8, 0x288f4, 0x28930, 0x2896c, 0x289a8, 0x289e4,
                0x28a20, 0x28a5c, 0x28d34, 0x28cf8, 0x28cb8, 0x28c78, 0x28c3c, 0x28c00, 0x28bc4, 0x28b88, 0x28b4c, 0x28b10,
                0x28ad4, 0x28a98}) {
            int p = h0 + a + 0x22;
            for (int i = 0; i < 7; i++, p += 4) m.w(p, 0);
        }
    }

    // ------------------------------------------------------------------ tunnel

    /**
     * {@code h0_496} : profondeurs des 12 bandes du tunnel ({@code h0_6516}) : pas × 2 divisé par 3, 3, 4 … 13 ;
     * la première bande vaut la deuxième plus un quart.
     */
    private void speeds() {
        int a0 = h0 + 0x6516;
        int d1 = m.l(h0 + STEP) * 2;
        m.l(a0, divs(d1, 3) * 2);
        for (int k = 3; k <= 13; k++) m.l(a0 + 4 * (k - 2), (short) divs(d1, k));
        int d0 = m.l(h0 + 0x651a);
        m.l(a0, d0);
        d0 = (d0 & 0xffff0000) | ((d0 & 0xffff) >>> 2);
        m.l(a0, m.l(a0) + d0);
    }

    /** {@code h0_61c2} : le tunnel avance de {@code SPEED} pas (bandes, plans, Copper). */
    private void tunnelStep() {
        if (m.w(h0 + SPEED) == 0) return;
        if (m.w(h0 + DEAD) != 0) return;
        background();
        planes();
        bands();
        depths();
        int n = m.w(h0 + SPEED);
        do {
            step();
            n = (n - 1) & 0xffff;
        } while (n != 0);
    }

    /** {@code h0_6076} : plans du fond (3, $3e80 octets) et décalage fin de toutes les bandes. */
    private void background() {
        int d0 = m.l(h0 + 0x6a92), d1 = m.l(h0 + STEP);
        d1 >>>= 3;
        d0 += m.l(h0 + 0x6a8a);
        d0 += d1;
        int a0 = h0 + 0x28680;
        for (int i = 0; i < 3; i++, a0 += 8, d0 += 0x3e80) {
            m.w(a0 + 6, d0);
            m.w(a0 + 2, d0 >>> 16);
        }
        int d2 = ~m.l(h0 + STEP) & 0xf;
        for (int a : new int[]{0x2867a, 0x287ce, 0x2880a, 0x28846, 0x28882, 0x288be, 0x288fa, 0x28936, 0x28972, 0x289ae,
                0x289ea, 0x28a26, 0x28a62})
            m.w(h0 + a, d2);
    }

    /** {@code h0_610e} : plans du décor ($1700 octets) pour trois listes Copper, défilement fin. */
    private void planes() {
        int d1 = m.l(h0 + STEP) >>> 1;
        int d0 = h0 + 0x53b04 + (d1 >>> 3) + m.l(h0 + 0x6a8e);
        planePointers(d0, h0 + 0x28698);
        d0 += 0x3f4;
        planePointers(d0, h0 + 0x2878c);
        d0 += 0x2c34;
        planePointers(d0, h0 + 0x28dc0);
        int d2 = ((~(m.l(h0 + STEP) >>> 1)) & 0xf) << 4;
        m.w(h0 + 0x2867a, (m.w(h0 + 0x2867a) & 0xf) | d2);
    }

    /** {@code h0_61a0} : trois pointeurs de plan ($1700 d'écart). */
    private void planePointers(int d0, int a0) {
        for (int i = 0; i < 3; i++, a0 += 8, d0 += 0x1700) {
            m.w(a0 + 6, d0);
            m.w(a0 + 2, d0 >>> 16);
        }
    }

    /** {@code h0_66e8} : lignes d'attente Copper des 12 bandes (table {@code h0_6736}), décalées par la hauteur. */
    private void bands() {
        int a0 = h0 + 0x287c8, a1 = h0 + 0x6736;
        int d3 = divs(m.l(h0 + 0x6a8e), 0x2e) << 24;
        int d1 = 0x2c01ff00 + d3;
        for (int i = 0; i < 0xc; i++) {
            m.l(a0, d1);
            a0 += 0x3c;
            d1 = 0x2c01ff00 + d3 + (m.l(a1) << 24);
            a1 += 4;
        }
    }

    /** {@code h0_61fa} : plans de chaque bande selon sa profondeur, puis listes Copper recopiées. */
    private void depths() {
        for (int k = 0; k < 12; k++) bandPlanes(h0 + 0x6516 + 4 * k, h0 + 0x287c8 + 0x3c * k);
        copperWaits();
        int a0 = h0 + 0x287c8;
        m.l(h0 + 0x28678, m.l(a0 + 4));
        for (int list : new int[]{0x28698, 0x2878c, 0x28dc0})
            for (int i = 0; i < 6; i++) m.l(h0 + list + 4 * i, m.l(a0 + 8 + 4 * i));
        copyScroll();
    }

    /** {@code h0_6546} : trois pointeurs de plan d'une bande et son décalage fin. */
    private void bandPlanes(int a0, int a1) {
        int d0 = h0 + 0x53b04 + (m.l(a0) >>> 3);
        m.w(a1 + 0xe, d0);
        m.w(a1 + 0xa, d0 >>> 16);
        d0 += 0x1700;
        m.w(a1 + 0x16, d0);
        m.w(a1 + 0x12, d0 >>> 16);
        d0 += 0x1700;
        m.w(a1 + 0x1e, d0);
        m.w(a1 + 0x1a, d0 >>> 16);
        int d2 = (~m.l(a0) & 0xf) << 4;
        m.w(a1 + 6, (m.w(a1 + 6) & 0xf) | d2);
    }

    /**
     * {@code h0_6394} : les 12 bandes recopiées au blitter dans la seconde moitié de la liste Copper (ordre
     * inverse), lignes d'attente recalculées (table {@code h0_676e}) ; attente de fin d'écran placée.
     */
    private void copperWaits() {
        int a6 = h0 + 0x676e;
        int d7 = m.l(h0 + 0x28a5c) >>> 24;
        m.customL(0x44, -1);
        m.customL(0x40, 0x9f00000);
        m.customL(0x64, 0);
        int[][] pairs = {{0x28a5c, 0x28a98}, {0x28a20, 0x28ad4}, {0x289e4, 0x28b10}, {0x289a8, 0x28b4c}, {0x2896c, 0x28b88},
                {0x28930, 0x28bc4}, {0x288f4, 0x28c00}, {0x288b8, 0x28c3c}, {0x2887c, 0x28c78}, {0x28840, 0x28cb8},
                {0x28804, 0x28cf8}, {0x287c8, 0x28d34}};
        for (int[] p : pairs) {
            int a1 = h0 + p[1];
            m.customL(0x50, h0 + p[0]);
            m.customL(0x54, a1);
            m.custom(0x58, 0x5e);
            d7 += m.l(a6);
            a6 += 4;
            m.l(a1, (d7 << 24) | 0x1ff00);
        }
        if (Integer.compareUnsigned(m.l(h0 + 0x28cb8), 0xa001ff00) < 0) {
            m.l(h0 + 0x28cb4, 0xffd7fffe);
            m.l(h0 + 0x28cf4, 0x13c0000);
        } else {
            m.l(h0 + 0x28cf4, 0xffd7fffe);
            m.l(h0 + 0x28cb4, 0x13c0000);
        }
        if (m.l(h0 + 0x28d34) - 0x2101ff00 >= 0) m.l(h0 + 0x28d34, 0x2101ff00);
    }

    /** {@code h0_617a} : décalage fin recopié dans les autres listes Copper. */
    private void copyScroll() {
        int d0 = m.uw(h0 + 0x2867a), d1 = d0 & 0xf;
        m.w(h0 + 0x28742, d1);
        m.w(h0 + 0x28786, d0);
        m.w(h0 + 0x28dba, d0);
        m.w(h0 + 0x28d76, d1);
    }

    /** {@code h0_679e} : un pas du tunnel ; tous les 16 pas, une rangée de cases ; couleurs tous les $160 pas. */
    private void step() {
        m.l(h0 + STEP, m.l(h0 + STEP) + 1);
        m.w(h0 + 0x6a72, m.w(h0 + 0x6a72) + 1);
        m.w(h0 + 0x6a74, m.w(h0 + 0x6a74) + 1);
        int d0 = m.l(h0 + STEP);
        if (d0 == 0x7d00 || d0 == 0x3e80) m.l(h0 + 0x6a76, h0 + 0x34f34);
        if (m.w(h0 + 0x6a74) - 0x160 >= 0) colours();
        if (m.w(h0 + 0x6a72) == 0x10) row();
    }

    /**
     * {@code h0_67f6} : la rangée suivante de la carte (20 cases, lignes de $7d0) dessinée au blitter dans les
     * 3 plans ; une fois le tunnel parti ({@code h0_6a88}), le code de chaque case (6 bits forts) est traité.
     */
    private void row() {
        m.w(h0 + 0x6a72, 0);
        int a0 = m.l(h0 + 0x6a76), a1 = m.l(h0 + 0x6a7a);
        m.customL(0x44, -1);
        m.customL(0x40, 0x9f00000);
        m.custom(0x66, 0x30);
        m.custom(0x64, 0x26);
        for (int i = 0; i < 0x14; i++, a1 += 0x320) {
            int d1 = m.uw(a0);
            a0 += 0x7d0;
            if (m.w(h0 + 0x6a88) != 0) event(d1 >>> 10);
            int a2 = m.l(h0 + 0x6ac2 + (d1 & 0x3ff) * 4), a3 = a1;
            for (int plane = 0; plane < 3; plane++, a2 += 0x3c00, a3 += 0x3e80) {
                m.customL(0x50, a2);
                m.customL(0x54, a3);
                m.custom(0x58, 0x401);
            }
        }
        m.l(h0 + 0x6a76, m.l(h0 + 0x6a76) + 2);
        m.l(h0 + 0x6a7a, m.l(h0 + 0x6a7a) + 2);
    }

    /** {@code h0_92c2} : codes des cases (table de 64 sauts). */
    private void event(int code) {
        switch (code) {
            case 32 -> {                                                    // h0_93c6
                if (m.w(h0 + 0x28e8e) - 2 >= 0) return;
                m.w(h0 + 0x28e8e, m.w(h0 + 0x28e8e) + 1);
                sound(0x2b, 1);
            }
            case 34 -> sound(0x28, 1);
            case 35 -> sound(0x29, 1);
            case 60 -> {                                                    // h0_942c : fin du tunnel
                if (m.w(h0 + 0x6a6e) == 0) return;
                m.w(h0 + END_COUNT, 0xc8);
            }
            case 61 -> m.w(h0 + 0x6a6e, 1);
            case 62 -> {                                                    // h0_944a : accélération
                if (m.w(h0 + 0x6a6e) != 0) return;
                int d0 = m.w(h0 + MAX_SPEED);
                m.w(h0 + SPEED, m.w(h0 + SPEED) + 1);
                if ((short) (d0 - m.w(h0 + SPEED)) >= 0) return;
                m.w(h0 + SPEED, d0);
                m.w(h0 + SPEED, m.w(h0 + SPEED) + 1);
            }
            case 63 -> {                                                    // h0_9478 : freinage
                if (m.w(h0 + 0x6a6e) == 0) return;
                if (m.w(h0 + 0x28ea2) == 0) m.w(h0 + 0x28ea2, 1);
                int d0 = m.uw(h0 + MAX_SPEED);
                if (d0 <= m.uw(h0 + SPEED)) {
                    m.w(h0 + 0x28e90, 0);
                    m.w(h0 + SPEED, m.w(h0 + MAX_SPEED));
                }
                if ((short) (m.w(h0 + SPEED) - 2) < 0) return;
                m.w(h0 + SPEED, m.w(h0 + SPEED) - 1);
                m.l(h0 + 0x956e, m.l(h0 + 0x956e) - 0x10);
                if (m.l(h0 + 0x956e) >= 0) return;
                m.l(h0 + 0x956e, 0);
            }
            default -> { }
        }
    }

    /** {@code h0_9500} : trois couleurs suivantes de la table {@code h0_9576} (composantes en mots). */
    private void colours() {
        if (m.w(h0 + 0x6a88) == 0) return;
        int t = ~m.w(h0 + 0x956c) & 0xffff;
        m.w(h0 + 0x956c, t);
        if (t != 0) m.l(h0 + 0x956e, m.l(h0 + 0x956e) + 4);
        m.w(h0 + 0x6a74, 0);
        int a0 = m.l(h0 + 0x9572);
        for (int dst : new int[]{0x285f2, 0x285f6, 0x285e2}) {
            int r = m.w(a0), g = m.w(a0 + 2), b = m.w(a0 + 4);
            a0 += 6;
            m.w(h0 + dst, r | ((g << 4) & 0xffff) | ((b << 8) & 0xffff));
        }
        m.l(h0 + 0x9572, m.l(h0 + 0x9572) + 0x12);
    }

    // ------------------------------------------------------------------ vaisseau

    /** {@code h0_291c} : manette : le vaisseau se déplace de {@code h0_2a66} pixels (direction dans {@code h0_2a64}). */
    private void joystick() {
        if (m.w(h0 + DEAD) != 0) return;
        if (demo()) return;
        m.w(h0 + DIRECTION, 0);
        int d0 = m.w(m.l(h0 + 0x2a68)) & 0x303;
        int d1 = m.w(h0 + 0x2a66);
        int a0 = h0 + SHIP;
        switch (d0) {
            case 0x100 -> up(a0, d1);
            case 0x103 -> { right(a0, d1); up(a0, d1); }
            case 0x003 -> right(a0, d1);
            case 0x002 -> { right(a0, d1); down(a0, d1); }
            case 0x001 -> down(a0, d1);
            case 0x301 -> { left(a0, d1); down(a0, d1); }
            case 0x300 -> left(a0, d1);
            case 0x200 -> { left(a0, d1); up(a0, d1); }
            default -> { }
        }
    }

    private void down(int a0, int d1) {
        m.w(h0 + DIRECTION, 1);
        m.w(a0 + 2, m.w(a0 + 2) + d1);
        if ((short) (m.w(a0 + 2) - 0xe8) >= 0) m.w(a0 + 2, 0xe8);
    }

    private void up(int a0, int d1) {
        m.w(h0 + DIRECTION, -1);
        m.w(a0 + 2, m.w(a0 + 2) - d1);
        if (m.w(a0 + 2) < 0) m.w(a0 + 2, 0);
    }

    private void right(int a0, int d1) {
        m.w(a0, m.w(a0) + d1);
        if ((short) (m.w(a0) - 0x120) >= 0) m.w(a0, 0x120);
    }

    private void left(int a0, int d1) {
        m.w(a0, m.w(a0) - d1);
        if (m.w(a0) < 0) m.w(a0, 0);
    }

    /** {@code h0_5fce} : sprites du vaisseau placés (la seconde moitié 16 pixels à droite). */
    private void shipSprites() {
        spriteUpdate(h0 + SHIP);
        m.l(h0 + SHIP2, m.l(h0 + SHIP));
        m.w(h0 + SHIP2, m.w(h0 + SHIP2) + 0x10);
        spriteUpdate(h0 + SHIP2);
    }

    /** {@code h0_2c2e} : hauteur du vaisseau → décalages du fond ({@code h0_6a8a}) et du décor ({@code h0_6a8e}). */
    private void depth() {
        int d0 = (short) divu(m.uw(h0 + SHIP + 2), 6);
        d0 = (d0 & 0xffff0000) | ((d0 + 3) & 0xffff);
        int d1 = d0;
        m.l(h0 + 0x6a8a, (short) d0 * 0x32);
        d1 = (d1 & 0xffff0000) | ((d1 & 0xffff) >>> 1);
        m.l(h0 + 0x6a8e, (short) d1 * 0x2e);
    }

    /**
     * {@code h0_532} : objet ($37) sous le vaisseau (sa case, celle du dessus ou du dessous) : compté (9 au plus),
     * effacé de l'écran au blitter ; puis 50 trames sans ramassage.
     */
    private void items() {
        if (m.l(h0 + 0x6a7e) != 0) return;
        int a0 = m.l(h0 + 0x6a76) - 0x28 + ((m.uw(h0 + SHIP) >>> 4) << 1);
        a0 += (short) (((m.uw(h0 + SHIP + 2) + 0x20) & 0xffff) >>> 4) * 0x7d0 + 0x7d0;
        if (code(a0) != 0x37) {
            a0 -= 0x7d0;
            if (code(a0) != 0x37) {
                a0 += 0xfa0;
                if (code(a0) != 0x37) return;
            }
        }
        m.l(h0 + 0x6a7e, 0x32);                                             // h0_5c2
        if (m.w(h0 + ITEMS) != 9) m.w(h0 + ITEMS, m.w(h0 + ITEMS) + 1);
        int d7 = a0;
        m.customL(0x40, 0x1000000);
        m.custom(0x66, 0x30);
        a0 = m.l(h0 + 0x6a7a) - 0x28 + (m.uw(h0 + SHIP) >>> 3);
        d7 -= h0 + 0x34f34;
        d7 = (short) divu(d7, 0x7d0);
        d7 <<= 4;
        a0 += (short) d7 * 0x32;
        for (int plane = 0; plane < 3; plane++, a0 += 0x3e80) {
            m.customL(0x54, a0);
            m.custom(0x58, 0x401);
        }
        sound(1, 1);
    }

    private int code(int a) {
        return m.uw(a) >>> 10;
    }

    /**
     * {@code h0_2b1c} : collision matérielle sprites/décor ({@code CLXDAT} bits 1-2) : le vaisseau est repoussé
     * (8 trames) ; au 4e choc, il explose et le tunnel finit 100 trames plus tard.
     */
    private void collisions() {
        int d0 = (m.l(h0 + 0x6a8a) & 0xffff0000) | (m.uw(0xdff00e) & 6);
        if (d0 == 0) m.l(h0 + 0x28e86, 0);
        if (m.l(h0 + 0x28e86) != 0) {
            pushBack();
            return;
        }
        if (m.w(h0 + 0x2b18) != 0) return;
        if (m.w(h0 + DEAD) != 0) return;
        if ((d0 & 6) == 0) return;
        sound(0x10, 0);
        pushBack();
        m.l(h0 + 0x28e86, 8);
        m.l(h0 + 0x28e8a, m.l(h0 + 0x28e8a) + 1);
        if (m.l(h0 + 0x28e8a) - 4 < 0) return;
        copperColours(h0 + 0x28e20, h0 + 0x28618, 0x10);
        m.w(h0 + SPEED, 0);
        m.w(h0 + DEAD, 1);
        m.w(h0 + END_COUNT, 0x64);
        spriteAnimation(h0 + SHIP, h0 + 0xbd10);
        spriteAnimation(h0 + SHIP2, h0 + 0xbd98);
        sound(0x13, 0);
        sound(0x14, 1);
        sound(0x14, 3);
        m.l(h0 + 0x28e9a, 0x32);
        m.w(h0 + 0x28e80, 0x238);
    }

    /** {@code h0_2af0} : le vaisseau est repoussé verticalement hors du décor (deux fois plus s'il bougeait). */
    private void pushBack() {
        int d7 = m.w(h0 + 0x2a66);
        if (m.w(h0 + DIRECTION) != 0) d7 = (d7 & 0xffff0000) | ((d7 + d7) & 0xffff);
        int d0 = wall(d7);
        if ((short) d0 == 0) return;
        m.w(h0 + SHIP + 2, m.w(h0 + SHIP + 2) - (short) d0);
    }

    /**
     * {@code h0_2a6c} : décor (3 plans du fond, {@code h0_46684}) au niveau du vaisseau : renvoie −d7 s'il y en a
     * sur la ligne du vaisseau, d7 s'il n'y en a que 48 lignes plus bas, 0 sinon.
     */
    private int wall(int d7) {
        int d0 = m.l(h0 + STEP);
        d0 = (d0 & 0xffff0000) | ((d0 + m.w(h0 + SHIP) + 0x20) & 0xffff);
        d0 = (d0 & 0xffff0000) | ((d0 & 0xffff) >>> 3);
        int a0 = h0 + 0x46684 + d0;
        d0 = (short) ((m.uw(h0 + SHIP + 2) * 0x32) & 0xffff);
        d0 += m.l(h0 + 0x6a8a);
        a0 += d0;
        d0 = d7;
        a0 &= ~1;
        if (m.w(a0) != 0 || m.w(a0 + 0x3e80) != 0 || m.w(a0 + 0x7d00) != 0) return -(short) d0;
        a0 += 0x960;
        if (m.w(a0) != 0 || m.w(a0 + 0x3e80) != 0 || m.w(a0 + 0x7d00) != 0) return d0;
        return 0;
    }

    /** {@code h0_2f02} : démo : positions enregistrées du vaisseau ({@code h0_2f8e}, jusqu'à {@code h0_5e72}). */
    private void demoPlayback() {
        if (!demo()) return;
        int a0 = m.l(h0 + 0x2f8e);
        if (a0 - (h0 + 0x5e72) >= 0) return;
        m.l(h0 + SHIP, m.l(a0));
        m.l(h0 + 0x2f8e, m.l(h0 + 0x2f8e) + 4);
        m.w(h0 + DIRECTION, 0);
        int d0 = m.w(h0 + SHIP + 2);
        int last = m.w(h0 + 0x2f64);
        if (d0 == last) return;
        m.w(h0 + DIRECTION, (short) (d0 - last) >= 0 ? 4 : -4);
        m.w(h0 + 0x2f64, d0);
    }

    /** {@code h0_215c} : 6 objets ou plus : une vie de plus, message, 150 trames (ou tir). */
    private void extraLife() {
        if (m.w(h0 + DEAD) != 0) return;
        if ((short) (m.w(h0 + ITEMS) - 6) < 0) return;
        int block = m.l(h0 + PLAYER_BLOCK);
        m.l(block + 4, m.l(block + 4) + 1);
        scoreLine();
        int d0 = (m.l(h0 + STEP) >>> 3) + 2;
        bigText(h0 + 0x21bc, h0 + 0x482aa + d0);
        for (int n = 0x96; n != 0; n--) {
            vblWait();
            if (firePressed()) return;
        }
    }

    /** {@code h0_b68} : plus de vies : écran de fin de partie (fondu, 150 trames ou tir). */
    private void gameOver() {
        if (m.l(m.l(h0 + PLAYER_BLOCK) + 4) >= 0) return;
        fadeOut();
        int d0 = h0 + 0xd54, a0 = h0 + 0xce8;
        if (m.w(h0 + PLAYER) != 0) d0 += 0x4d8;
        m.w(a0 + 6, d0);
        m.w(a0 + 2, d0 >>> 16);
        d0 += 0xa00;
        m.w(a0 + 8 + 6, d0);
        m.w(a0 + 8 + 2, d0 >>> 16);
        m.w(h0 + 0xe754, 2);
        fadeToSetup(h0 + 0xcd8, h0 + 0x2154, 4);
        vblWait();
        m.customL(0x80, h0 + 0xc30);
        fadeWait();
        for (int n = 0x96; n != 0; n--) {
            vblWait();
            if (firePressed()) break;
        }
        m.w(h0 + 0xe754, 2);
        fadeFromSetup(h0 + 0xcd8, 4);
        fadeWait();
    }

    // ------------------------------------------------------------------ sprites

    /** {@code h0_b702} : pointeur du sprite (image fixe, ou première image de l'animation) dans la liste Copper. */
    private void spriteInit(int a0) {
        int d0;
        if (m.l(a0 + 0x10) != 0) {
            int a1 = m.l(a0 + 0x10);
            m.l(a0 + 0x14, a1);
            m.w(a0 + 0x18, m.w(a1 + 6));
            d0 = m.l(a1) + 4;
        } else d0 = m.l(a0 + 0xc) + 4;
        int a1 = m.l(a0 + 8);
        m.w(a1 + 0xe, m.w(a1 + 0xe) | m.w(a0 + 6));
        m.w(a1 + 6, d0);
        m.w(a1 + 2, d0 >>> 16);
    }

    /**
     * {@code h0_b73c} : sprite (x, y, hauteur, attaché, liste Copper, image, animation) : image suivante de
     * l'animation, mots de contrôle ; un sprite attaché suit (même position, image juste après).
     */
    private void spriteUpdate(int a0) {
        int a1 = m.l(a0 + 8);
        if (m.l(a0 + 0x10) != 0) {
            m.w(a0 + 0x18, m.w(a0 + 0x18) - 1);
            if (m.w(a0 + 0x18) < 0) {
                m.l(a0 + 0x14, m.l(a0 + 0x14) + 8);
                int a2 = m.l(a0 + 0x14);
                int d0 = m.l(a2);
                while (d0 < 0) {                                            // h0_b82a : animation rebouclée
                    m.l(a0 + 0x14, m.l(a0 + 0x10));
                    a2 = m.l(a0 + 0x14);
                    d0 = m.l(a2);
                }
                m.w(a0 + 0x18, m.w(a2 + 6));
                d0 += 4;
                if (m.w(h0 + DEAD) == 0) d0 += m.l(h0 + 0x28e82);
                m.w(a1 + 6, d0);
                m.w(a1 + 2, d0 >>> 16);
            }
        }
        m.w(a1 + 0xe, m.w(a1 + 0xe) & 0x80);                              // h0_b748
        int d0 = (m.w(a0) + 0x80) & 0xffff;
        if ((d0 & 1) != 0) m.w(a1 + 0xe, m.w(a1 + 0xe) | 1);
        d0 >>>= 1;
        m.b(a1 + 0xb, d0);
        d0 = (short) (m.w(a0 + 2) + 0x2c);
        int d1 = (short) (d0 + m.w(a0 + 4));
        if (m.w(h0 + DEAD) != 0) d1 = (short) (d1 + 0xc);
        if ((short) (d1 - 0x100) >= 0) {
            d1 -= 0xff;
            m.b(a1 + 0xf, m.u8(a1 + 0xf) | 2);
        }
        m.b(a1 + 0xe, d1);
        if ((short) (d0 - 0x100) >= 0) {
            d0 -= 0xff;
            m.b(a1 + 0xf, m.u8(a1 + 0xf) | 4);
        }
        m.b(a1 + 0xa, d0);
        if (m.w(a0 + 6) != 0) {
            m.w(a1 + 0x1a, m.w(a1 + 0xa));
            m.w(a1 + 0x1e, m.w(a1 + 0xe));
            int p = (m.uw(a1 + 2) << 16) | m.uw(a1 + 6);
            int h = m.w(h0 + DEAD) != 0 ? 0x20 : m.w(a0 + 4);
            p += h * 4 + 8;
            m.w(a1 + 0x16, p);
            m.w(a1 + 0x12, p >>> 16);
        }
    }

    /** {@code h0_b832} : nouvelle animation du sprite (repart de sa première image). */
    private void spriteAnimation(int a0, int a1) {
        if (a1 == m.l(a0 + 0x10)) return;
        m.l(a0 + 0x10, a1);
        m.l(a0 + 0x14, a1 - 8);
        m.w(a0 + 0x18, 0);
    }

    /**
     * {@code h0_5e7c} : animation du vaisseau selon sa direction (tables {@code h0_5f18} montée,
     * {@code h0_5f40} descente, {@code h0_5f68} neutre : animation courante → suivante), images du vaisseau
     * du joueur ($6e0 octets par vaisseau).
     */
    private void shipAnimation() {
        int dir = m.w(h0 + DIRECTION);
        int a0 = h0 + (dir == 0 ? 0x5f68 : dir < 0 ? 0x5f18 : 0x5f40);
        int a6 = m.l(a0 + 4);
        boolean found = false;
        for (int a2; (a2 = m.l(a0)) != 0; a0 += 8) {
            if (a2 == m.l(h0 + SHIP + 0x10)) {
                a6 = m.l(a0 + 4);
                found = true;
                break;
            }
        }
        if (!found && m.w(h0 + DIRECTION) == 0) return;
        int a5 = m.l(h0 + PLAYER_BLOCK);
        int d0 = m.l(a5 + 0x10);
        if (m.w(h0 + PLAYER) != 0) d0 = m.l(a5 + 0xc);
        m.l(h0 + 0x28e82, (short) ((d0 & 0xffff) * 0x6e0));
        spriteAnimation(h0 + SHIP, a6);
        spriteAnimation(h0 + SHIP2, a6 + 0xc0);
    }

    // ------------------------------------------------------------------ interruptions

    /** {@code h0_b62e} : VBL du bonus installée ({@code $6c}), seule interruption ouverte. */
    private void interruptsInit() {
        if (m.w(h0 + NO_MUSIC) != 0) {
            m.l(h0 + 0xb6f6, m.l(0x6c));
            m.l(0x6c, h0 + 0x2de2);
            m.customL(0x80, h0 + 0x28548);
            return;
        }
        m.custom(0x9a, 0x4000);
        m.w(h0 + 0xb6fa, m.w(0xdff01c));
        m.custom(0x9a, 0x7fff);
        m.custom(0x9a, 0x8020);
        m.l(h0 + 0xb6fe, m.l(0x6c));
        m.l(0x6c, h0 + 0x2de2);
        m.custom(0x9a, 0xc000);
        m.customL(0x80, h0 + 0x28548);
    }

    /** {@code h0_b69c} : interruptions du chargeur rendues. */
    private void interruptsRestore() {
        if (m.w(h0 + NO_MUSIC) != 0) {
            m.l(0x6c, m.l(h0 + 0xb6f6));
            m.customL(0x80, h0 + 0x28548);
            return;
        }
        m.custom(0x9a, 0x4000);
        m.l(0x6c, m.l(h0 + 0xb6fe));
        m.custom(0x9a, m.w(h0 + 0xb6fa) | 0x8000);
        m.custom(0x9c, 0x20);
        m.custom(0x9a, 0xc000);
        m.customL(0x80, h0 + 0x28548);
    }

    /**
     * {@code h0_2de2} : VBL : couleurs, fondus, clavier, bandes de couleur, animation du vaisseau, moteur
     * (période du son selon la vitesse), bruitages, musique ; accélération au tir ; explosion.
     */
    public void verticalBlank() {
        if (m.l(h0 + 0x6a7e) != 0) m.l(h0 + 0x6a7e, m.l(h0 + 0x6a7e) - 1);
        colourCopies();
        fadeInStep();
        fadeOutStep();
        if (m.w(h0 + 0xe752) == 1) throw new Untranslated("h0_e2c8 (fondu de type 1)");
        keyboard();
        flash();
        if (m.w(h0 + DEAD) == 0) shipAnimation();
        if (m.w(h0 + NO_MUSIC) == 0) {
            m.w(h0 + 0x28e80, 0x238 - (m.w(h0 + SPEED) << 3));
            m.custom(0xc6, m.w(h0 + 0x28e80) - m.w(h0 + 0x9570));
            effects();
            music();
        }
        if (m.w(h0 + 0x28e90) != 0) {
            m.l(h0 + 0x28e92, m.l(h0 + 0x28e92) - 1);
            if (m.l(h0 + 0x28e92) < 0) {
                m.l(h0 + 0x28e92, 0x20);
                if (m.w(h0 + SPEED) != 0x10) m.w(h0 + SPEED, m.w(h0 + SPEED) + 1);
            }
        }
        if (m.l(h0 + 0x28e86) != 0) m.l(h0 + 0x28e86, m.l(h0 + 0x28e86) - 1);
        if (m.w(h0 + DEAD) != 0 && m.l(h0 + 0x28e9a) - 1 >= 0) {           // h0_2e8c : explosion
            m.l(h0 + 0x28e9a, m.l(h0 + 0x28e9a) - 1);
            m.l(h0 + 0x28e96, m.l(h0 + 0x28e96) - 1);
            if (m.l(h0 + 0x28e96) < 0) {
                m.l(h0 + 0x28e96, (short) random(8));
                m.w(h0 + 0x28e9e, m.w(h0 + 0x28e9e) - 1);
                if (m.w(h0 + 0x28e9e) < 0) m.w(h0 + 0x28e9e, 2);
                sound(0x13, m.w(h0 + 0x28e9e));
            }
        }
        m.w(h0 + 0x2d3c, 1);
        m.custom(0x9c, 0x20);
    }

    /** {@code h0_5f90} : 8 couleurs recopiées dans deux listes Copper. */
    private void colourCopies() {
        for (int i = 0; i < 8; i++) {
            int c = m.w(h0 + 0x285fa + 4 * i);
            m.w(h0 + 0x287aa + 4 * i, c);
            m.w(h0 + 0x28dde + 4 * i, c);
        }
    }

    /** {@code h0_669e} : éclair au départ ({@code h0_2cc6} trames) : couleurs des bandes recopiées. */
    private void flash() {
        int d0 = m.w(h0 + 0x2cc6);
        if (d0 == 0) return;
        m.w(h0 + 0x2cc6, d0 - 1);
        if ((short) (d0 - 0xc) >= 0) d0 = 0xc;
        int a0 = h0 + 0x287e8;
        do {
            for (int i = 0; i < 7; i++) m.l(a0 + 4 * i, m.l(h0 + 0x285fc + 4 * i));
            a0 += 0x3c;
            d0 = (d0 - 1) & 0xffff;
        } while (d0 != 0);
        copperWaits();
    }

    /** {@code h0_5fee} : une VBL sur deux, le clavier (CIA-A) : touche enfoncée en {@code h0_6074}, relâchée en {@code h0_6075}. */
    private void keyboard() {
        int t = ~m.w(h0 + 0x6072) & 0xffff;
        m.w(h0 + 0x6072, t);
        if (t == 0) return;
        m.custom(0x9a, 8);
        int d0 = ~m.cia(0xbfec01) & 0xff;
        int code = (d0 >>> 1) & 0x7f;
        if ((d0 & 1) == 0) {
            m.b(h0 + KEY, code);
            m.b(h0 + KEY + 1, 0);
        } else {
            m.b(h0 + KEY + 1, code);
            m.b(h0 + KEY, 0);
        }
        if ((m.cia(0xbfed01) & 8) != 0) {
            m.cia(0xbfec01);
            m.cia(0xbfee01, m.cia(0xbfee01) | 0x40);
            m.cia(0xbfec01, 0xff);
            m.cia(0xbfee01, m.cia(0xbfee01) & 0xbf);
        }
        m.custom(0x9c, 8);
    }

    // ------------------------------------------------------------------ fondus

    /** {@code h0_2c5a} : fondu d'entrée des couleurs du tunnel (attendu), puis de celles du décor. */
    private void fadeIn() {
        m.w(h0 + 0xe754, 2);
        fadeToSetup(h0 + 0x285d8, h0 + 0x28e40, 8);
        fadeWait();
        m.w(h0 + 0xe754, 1);
        fadeToSetup(h0 + 0x285f8, h0 + 0x28e50, 8);
        m.l(h0 + 0x28738, 0x13c0000);
        m.w(h0 + 0x2867e, 0x8020);
        m.w(h0 + 0x2cc6, 0xe);
        m.l(h0 + 0x2cc8, h0 + 0x287e8);
    }

    /** {@code h0_2ccc} : fondu de sortie (décor, puis tunnel). */
    private void fadeOut() {
        m.w(h0 + 0xe754, 1);
        fadeFromSetup(h0 + 0x285f8, 8);
        fadeWait();
        m.l(h0 + 0x28738, 0xfffffffe);
        m.w(h0 + 0x2867e, 0x20);
        m.w(h0 + 0xe754, 2);
        fadeFromSetup(h0 + 0x285d8, 8);
        fadeWait();
    }

    /** {@code h0_e200} : attente de la fin du fondu (posée par la VBL). */
    private void fadeWait() {
        while (m.w(h0 + 0xe758) == 0) nextFrame();
    }

    /** composante (déjà en position $f00) / 15, pas du fondu en 8.8 */
    private static int fadeStep(int c) {
        return (c & 0xf00) / 15;
    }

    /** {@code h0_e3ae} : fondu (type 2) des couleurs de la liste Copper {@code list} vers la palette {@code target}. */
    private void fadeToSetup(int list, int target, int n) {
        m.w(h0 + 0xe752, 2);
        for (int i = 0; i < 0x30; i++) m.l(h0 + 0xe886 + 4 * i, 0);
        int a2 = target, a3 = h0 + 0xe7c6;
        for (int i = 0; i < n; i++, a2 += 2) {
            int c = m.uw(a2);
            m.w(a3, fadeStep(c));
            m.w(a3 + 2, fadeStep(c << 4));
            m.w(a3 + 4, fadeStep(c << 8));
            a3 += 6;
        }
        m.w(h0 + 0xe75a, n);
        m.l(h0 + 0xe760, list - 2);
        m.l(h0 + 0xe75c, target - 2);
        m.w(h0 + 0xe758, 0);
    }

    /** {@code h0_e568} : fondu (type 3) des couleurs de la liste Copper {@code list} vers le noir. */
    private void fadeFromSetup(int list, int n) {
        m.w(h0 + 0xe752, 3);
        for (int i = 0; i < 0x30; i++) m.l(h0 + 0xe886 + 4 * i, 0);
        int a2 = list + 2, a3 = h0 + 0xe7c6;
        for (int i = 0; i < n; i++, a2 += 4) {
            int c = m.uw(a2);
            m.w(a3, fadeStep(c));
            m.w(a3 + 2, fadeStep(c << 4));
            m.w(a3 + 4, fadeStep(c << 8));
            a3 += 6;
        }
        a3 = h0 + 0xe886;
        a2 = list + 2;
        for (int i = 0; i < n; i++, a2 += 4) {
            int c = m.uw(a2);
            m.w(a3, c & 0xf00);
            m.w(a3 + 2, (c & 0xf0) << 4);
            m.w(a3 + 4, (c & 0xf) << 8);
            a3 += 6;
        }
        m.w(h0 + 0xe75a, n);
        m.l(h0 + 0xe760, list - 2);
        m.w(h0 + 0xe758, 0);
    }

    /** {@code h0_e456} : un pas du fondu d'entrée (tous les {@code h0_e754} VBL). */
    private void fadeInStep() {
        if (m.w(h0 + 0xe752) != 2 || m.w(h0 + 0xe758) != 0) return;
        m.w(h0 + 0xe756, m.w(h0 + 0xe756) + 1);
        if ((short) (m.w(h0 + 0xe756) - m.w(h0 + 0xe754)) < 0) return;
        m.w(h0 + 0xe756, 0);
        int a0 = m.l(h0 + 0xe760), a1 = m.l(h0 + 0xe75c);
        int n = m.uw(h0 + 0xe75a);
        int d6 = n * 3, d7 = d6;
        int a2 = h0 + 0xe7c6, a3 = h0 + 0xe886;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            a1 += 2;
            for (int k = 0; k < 3; k++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * k);
                if ((m.w(a0) & mask) != (m.w(a1) & mask)) {
                    m.w(a3, m.w(a3) + m.w(a2));
                    int d3 = (m.w(a3) & 0xf00) >> (4 * k);
                    m.w(a0, (m.w(a0) & ~mask) + d3);
                    d7 = (d7 & 0xffff0000) | ((d7 - 1) & 0xffff);
                }
            }
        }
        if (d7 == d6) {
            m.w(h0 + 0xe758, 1);
            m.w(h0 + 0xe752, 0);
        }
    }

    /** {@code h0_e660} : un pas du fondu de sortie. */
    private void fadeOutStep() {
        if (m.w(h0 + 0xe752) != 3 || m.w(h0 + 0xe758) != 0) return;
        m.w(h0 + 0xe756, m.w(h0 + 0xe756) + 1);
        if ((short) (m.w(h0 + 0xe756) - m.w(h0 + 0xe754)) < 0) return;
        m.w(h0 + 0xe756, 0);
        int n = m.uw(h0 + 0xe75a);
        int a0 = m.l(h0 + 0xe760);
        int d7 = 0;
        int a2 = h0 + 0xe7c6, a3 = h0 + 0xe886;
        for (int i = 0; i < n; i++) {
            a0 += 4;
            for (int k = 0; k < 3; k++, a2 += 2, a3 += 2) {
                int mask = 0xf00 >> (4 * k);
                if ((m.w(a0) & mask) != 0) {
                    m.w(a3, m.w(a3) - m.w(a2));
                    // bleu : lsr.l #8 sur d3 dont le mot fort vaut 0 (fondus mis en place par h0_e568)
                    int d3 = (m.w(a3) & 0xf00) >> (4 * k);
                    m.w(a0, (m.w(a0) & ~mask) + d3);
                    d7++;
                }
            }
        }
        if (d7 == 0) {
            m.w(h0 + 0xe758, 1);
            m.w(h0 + 0xe752, 0);
        }
    }

    // ------------------------------------------------------------------ bruitages

    /** état des 4 voies ($14 octets) ; table des sons ($12 octets) ; voies occupées par un bruitage */
    static final int VOICES = 0xee58, SOUNDS = 0xf732;
    private static final int[] BUSY = {0xeac6, 0xeac8, 0xeaca, 0xeacc};

    /** {@code h0_eb96} : bruitage {@code n} sur la voie {@code voice} (0-3). */
    private void sound(int n, int voice) {
        if (m.w(h0 + NO_MUSIC) != 0) return;
        if (!stopVoice(voice)) return;
        if (n > 0xc8) throw new Untranslated("h0_ebc0 (bruitage décrit par une suite)");
        int a0 = h0 + SOUNDS + (short) ((n & 0xffff) * 0x12);
        int s = h0 + VOICES + voice * 0x14;
        int[] regs = {0xa0, 0xb0, 0xc0, 0xd0};
        int v = voice == 0 ? 0 : voice == 1 ? 1 : voice == 2 ? 2 : 3;
        int r = regs[v];
        m.custom(0x96, 1 << v);
        m.customL(r, m.l(a0));
        m.custom(r + 4, m.w(a0 + 4));
        if (v == 3) {
            m.custom(r + 6, m.w(a0 + 8));
            m.custom(r + 8, m.w(a0 + 6));
        } else {
            m.custom(r + 8, m.w(a0 + 6));
            m.custom(r + 6, m.w(a0 + 8));
        }
        if (v == 3) {
            m.b(s, 1);
            m.b(s + 1, m.w(a0 + 0xa));
            m.w(s + 0xc, m.w(a0 + 0xc));
            m.w(s + 0xa, m.w(a0 + 6));
            m.w(s + 8, m.w(a0 + 8));
        } else {
            m.b(s, 1);
            m.b(s + 1, m.w(a0 + 0xa));
            m.w(s + 0xa, m.w(a0 + 6));
            m.w(s + 8, m.w(a0 + 8));
            m.w(s + 0xc, m.w(a0 + 0xc));
        }
        m.l(s + 2, m.l(a0 + 0xe));
        byte f = (byte) m.u8(a0 + 0xf), g = (byte) m.u8(a0 + 0x11);
        m.b(s + 7, f > 0 ? f : -f);
        m.b(s + 6, g > 0 ? g : -g);
        m.custom(0x96, 0x8200 | 1 << v);
        m.w(h0 + BUSY[v], 1);
    }

    /** {@code h0_f012} : la voie est coupée (bruitage en cours oublié, DMA coupé) ; faux si elle finissait une suite. */
    private boolean stopVoice(int voice) {
        int a0 = h0 + VOICES + (voice & 0xffff) * 0x14;
        if (m.l(a0 + 0x10) != 0) throw new Untranslated("h0_f02a (suite de bruitages)");
        m.b(a0, 0);
        m.w(a0 + 0xe, 0);
        int v = (voice & 0xffff) == 0 ? 0 : (byte) voice == 1 ? 1 : (byte) voice == 2 ? 2 : 3;
        m.w(h0 + BUSY[v], 0);
        m.custom(0x96, 1 << v);
        return true;
    }

    /**
     * {@code h0_eeac} (VBL) : durée des bruitages (une voie qui finit arrête le tour), vibrato de la période,
     * montée ou descente du volume.
     */
    private void effects() {
        int a0 = h0 + VOICES;
        for (int v = 0; v < 4; v++, a0 += 0x14) {
            int per = 0xa6 + 0x10 * v, vol = 0xa8 + 0x10 * v;
            if (m.u8(a0) == 0) continue;
            if (m.u8(a0 + 1) == 0) {
                if (m.w(a0 + 0xc) == -1) m.custom(per - 2, 2);
                else {
                    m.w(a0 + 0xc, m.w(a0 + 0xc) - 1);
                    if (m.w(a0 + 0xc) == 0) {
                        stopVoice(v);
                        return;                                             // h0_f04a : fin du tour
                    }
                }
            }
            if (m.u8(a0 + 2) != 0) {                                        // h0_ef88 : vibrato
                if (m.u8(a0 + 7) == 0) {
                    m.b(a0 + 7, m.u8(a0 + 3));
                    if ((byte) m.u8(a0 + 3) < 0) {
                        m.b(a0 + 7, -m.u8(a0 + 7));
                        if ((short) (m.w(a0 + 8) - 0xaa) > 0) m.w(a0 + 8, m.w(a0 + 8) - 4);
                    } else m.w(a0 + 8, m.w(a0 + 8) + 4);
                    m.custom(per, m.w(a0 + 8));
                }
                m.b(a0 + 7, m.u8(a0 + 7) - 1);
            }
            if (m.u8(a0 + 4) == 0) continue;                                // h0_efc0 : volume
            if (m.w(a0 + 0xa) <= 0 || (short) (m.w(a0 + 0xa) - 0x40) >= 0) continue;
            if (m.u8(a0 + 6) == 0) {
                m.b(a0 + 6, m.u8(a0 + 5));
                if ((byte) m.u8(a0 + 6) < 0) {
                    m.b(a0 + 6, -m.u8(a0 + 6));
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

    // ------------------------------------------------------------------ musique

    /** voies de la musique ($20 octets) ; module ; échantillons ; périodes */
    static final int CHANNELS = 0xf508, SONG = 0x238a4, SAMPLES = 0x23868, PERIODS = 0x23808;

    /** {@code h0_f0aa} : adresses des 7 échantillons après les motifs (le plus grand numéro de motif utilisé). */
    private void musicInit() {
        int a0 = h0 + SAMPLES, a1 = h0 + SONG;
        m.b(h0 + 0xf591, 0);
        m.b(h0 + 0xf591, m.u8(a1 + 0x1d));
        int count = (m.uw(a1 + 0x1e) * 4) & 0xffff;
        int d2 = 1, d0 = 0x200;
        for (int i = 0; i <= ((count - 1) & 0xffff); i++, d0 += 4) {
            int w = m.w(a1 + (short) d0);
            if ((short) d2 < w) d2 = w;
        }
        int d1 = m.uw(a1 + 0x1e) * 0x10;
        d0 = 0x200 + (d2 & 0xffff) * 0x30 + d1 + h0 + SONG;
        m.l(h0 + 0xf596, d0);
        d0 += m.u8(h0 + 0xf591) << 6;
        a1 += 0x20;
        for (int i = 0; i < 7; i++, a1 += 0x20) {
            m.l(a0, d0);
            a0 += 4;
            d0 += m.uw(a1 + 0x18) * 2;
        }
    }

    /**
     * {@code h0_f13e} (VBL) : voies libres (sans bruitage) : glissement de période, boucle de l'échantillon ;
     * tous les {@code h0_f58e} VBL, la ligne suivante du module, puis les notes nouvelles lancées.
     */
    private void music() {
        if (m.w(h0 + MUSIC_ON) == 0) return;
        int a0 = h0 + CHANNELS;
        for (int v = 0; v < 4; v++, a0 += 0x20) {
            if (m.w(h0 + BUSY[v]) != 0) continue;
            int r = 0xa0 + 0x10 * v;
            m.w(a0, m.w(a0) + (byte) m.u8(a0 + 0xc));
            m.custom(r + 6, m.w(a0));
            m.customL(r, m.l(a0 + 4));
            m.custom(r + 4, m.w(a0 + 8));
        }
        int t = (m.u8(h0 + 0xf58d) - 1) & 0xff;
        m.b(h0 + 0xf58d, t);
        if (t != 0) return;
        m.b(h0 + 0xf58d, m.u8(h0 + 0xf58e));
        musicRow();
        m.custom(0x96, m.w(h0 + 0xf594));
        int a2 = h0 + CHANNELS, d1 = 1;
        for (int v = 0; v < 4; v++, a2 += 0x20, d1 = (d1 << 1) & 0xffff)
            if ((m.u8(a2) & 0x80) != 0) startNote(0xa0 + 0x10 * v, a2, d1);
    }

    /** {@code h0_f274} : ligne du module pour les voies libres : note (période, instrument), volume, saut. */
    private void musicRow() {
        m.w(h0 + 0xf594, 0);
        int a0 = h0 + SONG, a1 = h0 + CHANNELS, a3 = 0xa0;
        int d7 = 1;
        for (int d0 = 3; d0 >= 0; d0--, a3 += 0x10, a1 += 0x20, d7 = (d7 << 1) & 0xffff) {
            if (m.w(h0 + BUSY[(a3 - 0xa0) >> 4]) != 0) continue;
            int d1 = ((m.uw(h0 + 0xf588) << 4) & 0xffff) + (d0 << 2) + 0x200;
            int d2 = m.w(a0 + (short) d1);
            m.b(h0 + 0xf58b, m.u8(a0 + (short) d1 + 2));
            m.b(h0 + 0xf58c, m.u8(a0 + (short) d1 + 3));
            d2 = ((d2 - 1) & 0xffff) * 0x30;
            int d3 = ((m.uw(a0 + 0x1e) << 4) & 0xffff) + d2;
            int d4 = 0x200 + m.u8(h0 + 0xf58a) + d3;
            int a2 = a0 + d4;
            int note = m.u8(a2);
            if (note != 0) {
                int n = (byte) (note + m.u8(h0 + 0xf58c));
                m.w(a1, m.w(h0 + PERIODS + (short) (n << 1) - 2));
                if ((byte) MAIN_D5 < 0xe) {
                    m.b(a1, m.u8(a1) | 0x80);
                    m.b(a1 + 2, 0xff);
                }
                int ins = (m.u8(a2 + 1) >>> 4) & 0xf;
                if (ins == 0) ins = m.u8(a1 + 3);
                m.b(a1 + 3, ins);
                m.w(h0 + 0xf594, m.w(h0 + 0xf594) | d7);
            }
            int fx = m.u8(a2 + 1) & 0xf, arg = m.u8(a2 + 2);               // h0_f35c
            if (fx == 1) {
                m.custom(a3 + 8, arg);
                m.b(a1 + 2, arg);
            }
            if (fx == 6) m.b(a1 + 0x1b, arg);
            if (fx == 7) {
                m.b(h0 + 0xf593, arg);
                m.b(h0 + 0xf592, 0xff);
            }
        }
        if (m.u8(h0 + 0xf592) != 0) {                                       // h0_f3ac : saut
            m.b(h0 + 0xf592, 0);
            m.b(h0 + 0xf58a, 0);
            m.b(h0 + 0xf589, m.u8(h0 + 0xf593));
            return;
        }
        m.b(h0 + 0xf58a, m.u8(h0 + 0xf58a) + 3);
        if (m.u8(h0 + 0xf58a) != 0x30) return;
        m.b(h0 + 0xf58a, 0);
        m.w(h0 + 0xf588, m.w(h0 + 0xf588) + 1);
        if (m.w(h0 + SONG + 0x1e) == m.w(h0 + 0xf588)) m.w(h0 + 0xf588, 0);
    }

    /** {@code h0_f472} : note lancée sur la voie (registres {@code r}) : échantillon, volume, boucle, DMA. */
    private void startNote(int r, int a2, int d1) {
        m.b(a2, m.u8(a2) & 0x7f);
        m.custom(r + 6, m.w(a2));
        int ins = m.u8(a2 + 3);
        int d7 = (ins << 5) + 0x18, d6 = ins << 2;
        int a3 = h0 + SONG;
        int d4 = m.l(h0 + SAMPLES + (short) d6 - 4);
        if (d4 == 0) {
            m.l(a2 + 4, h0 + 0xf506);
        } else {
            m.customL(r, d4);
            m.custom(r + 4, m.w(a3 + (short) d7));
            m.custom(r + 8, m.u8(a2 + 2) * 0x101);                          // move.b : octet bas de AUDxVOL
            if (m.u8(a2 + 2) == 0xff) m.custom(r + 8, m.w(a3 + (short) d7 + 6));
            m.w(a2 + 8, m.w(a3 + (short) d7 + 4));
            int len = m.uw(a3 + (short) d7 + 2);
            d4 += len;
            len = (len >>> 1) & 0xffff;
            m.l(a2 + 4, d4);
            if (m.w(a2 + 8) == 1) m.l(a2 + 4, h0 + 0xf506);
            else if (len != 0) m.custom(r + 4, (len + m.w(a2 + 8)) & 0xffff);
            else {
                m.custom(r + 4, m.w(a2 + 8));
                m.customL(r, m.l(a2 + 4));
            }
        }
        m.custom(0x96, (d1 + 0x8000) & 0xffff);
    }

    // ------------------------------------------------------------------ arithmétique (mots de 16 bits)

    /** {@code divu.w} : reste:quotient ; débordement : dividende inchangé. */
    static int divu(int dividend, int divisor) {
        int d = divisor & 0xffff;
        long q = Integer.toUnsignedLong(dividend) / d, r = Integer.toUnsignedLong(dividend) % d;
        if (q > 0xffff) return dividend;
        return (int) ((r << 16) | q);
    }

    /** {@code divs.w} : reste:quotient signés ; débordement : dividende inchangé. */
    static int divs(int dividend, int divisor) {
        int d = (short) divisor;
        int q = dividend / d, r = dividend % d;
        if (q < -0x8000 || q > 0x7fff) return dividend;
        return (r << 16) | (q & 0xffff);
    }
}
