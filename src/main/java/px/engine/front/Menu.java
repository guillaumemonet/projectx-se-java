package px.engine.front;

import px.engine.Mem;
import px.game.OriginalLevel;

/**
 * Programme du titre et du menu (exécutable {@code menu} du jeu), traduit en Java. Appelé par le chargeur
 * avec a0 = bloc du menu (joueurs, vaisseaux, niveau, options : voir {@code MenuScreen}). Arrivée des
 * lettres « PROJECT X », attente du tir, générique (sprites décompressés), menu au curseur clignotant
 * (joueurs, niveau de départ, options : vaisseau, arcade, chargement / sauvegarde des scores, tir
 * automatique), et en l'absence de commande la table des meilleurs scores (programme embarqué, compressé,
 * décompressé et relogé à chaque fois, traduit par {@link Hiscores}). Il rend la main sur START GAME.
 *
 * <p>Le 68000 étale certaines routines (décompression, relogement) sur plusieurs trames : leur état à la
 * fin d'une trame dépend de l'instruction exacte où la trame s'arrête. La traduction compte donc les
 * instructions du 68000 une à une ({@link #t()}) : chaque trame en exécute {@link #P} après l'interruption
 * VBL, et le faisceau ({@code VHPOSR}) se déduit de ce compte, comme dans l'émulateur calé sur la VBL.
 *
 * <p>Seul le mode « appelé par le chargeur » ({@code h0_47e5a} ≠ 0) est traduit, et pas l'entrée d'un
 * score à l'appel (scores du bloc déjà dans la table, {@code h0_162}) : le jeu passe par l'écran des
 * meilleurs scores avant de revenir au menu, avec des scores nuls.
 */
public final class Menu extends BeamProgram {

    /** Les deux appels du menu au chargeur (meilleurs scores sur la disquette), {@code jsr (a1)}. */
    public interface Loader {
        /** LOAD HISCORE : remplir la table du chargeur ({@code table}) */
        void load(Mem m, int table);

        /** SAVE HISCORE : enregistrer la table du chargeur */
        void save(Mem m, int table);
    }

    /** instructions du 68000 par trame */
    static final int P = OriginalLevel.INSTR_PER_FRAME;
    private static final int LOAD_HISCORES = 0x3254, SAVE_HISCORES = 0x3294;

    private final Loader loader;
    /** registres du 68000 */
    private int d0, d1, d2, d3, d4, d5, d6, d7, a0, a1, a2, a3, a4, a5, a6;
    /** instructions depuis la VBL de la trame (le faisceau en découle), fin de la trame */
    private int clock, end = P;
    /** instructions de l'interruption VBL de la trame en cours */
    private volatile int vblCost;
    private boolean vbl;
    private int vclock;

    public Menu(Mem m, int h0, Loader loader) {
        super(m, h0);
        this.loader = loader;
    }

    /** registres d'entrée (a0 = bloc du menu) */
    public Menu registers(int[] d, int[] a) {
        d0 = d[0]; d1 = d[1]; d2 = d[2]; d3 = d[3]; d4 = d[4]; d5 = d[5]; d6 = d[6]; d7 = d[7];
        a0 = a[0]; a1 = a[1]; a2 = a[2]; a3 = a[3]; a4 = a[4]; a5 = a[5]; a6 = a[6];
        return this;
    }

    private int at(int off) {
        return h0 + off;
    }

    // ------------------------------------------------------------------ temps du 68000

    /** une instruction : si la trame a épuisé ses instructions, on passe à la suivante (après sa VBL) */
    private void t() {
        if (vbl) {
            vclock++;
            return;
        }
        if (clock == end) {
            nextFrame();
            clock = vblCost;
            end = clock + P;
        }
        clock++;
    }

    private void t(int n) {
        for (int i = 0; i < n; i++) t();
    }

    /** ligne du faisceau à l'instruction {@code c} de la trame (comptée depuis la VBL) */
    static int lineAt(int c) {
        return (int) ((long) Math.min(c, P - 1) * 313 / P);
    }

    /** octet fort de {@code VHPOSR} lu par l'instruction en cours */
    private int vpos() {
        return lineAt(vbl ? vclock : clock) & 0xff;
    }

    /** {@code cmpi.b #v,VHPOSR / bne} */
    private void waitEq(int v) {
        int x;
        do {
            t();
            x = vpos();
            t();
        } while (x != (v & 0xff));
    }

    /** {@code bsr h0_afe} est compté par l'appelant : ligne 255, puis 256, rts */
    private void afe() {
        waitEq(0xff);
        waitEq(0);
        t();
    }

    /** {@code btst #14,DMACONR / bne} : le blitter de l'émulateur n'est jamais occupé */
    private void blitWait() {
        boolean busy;
        do {
            t(); busy = (m.uw(0xdff002) & 0x4000) != 0;
            t();
        } while (busy);
    }

    private boolean fireUp() {
        return (m.cia(0xbfe001) & 0x80) != 0;
    }

    private boolean mouseUp() {
        return (m.cia(0xbfe001) & 0x40) != 0;
    }

    private int joy() {
        return m.uw(0xdff00c);
    }

    // ------------------------------------------------------------------ registres

    private static int ww(int r, int v) {
        return (r & 0xffff0000) | (v & 0xffff);
    }

    private static int wb(int r, int v) {
        return (r & 0xffffff00) | (v & 0xff);
    }

    private static int swap(int x) {
        return (x << 16) | (x >>> 16);
    }

    private static int wd(int r) {
        return r & 0xffff;
    }

    private int[] save() {
        return new int[]{d0, d1, d2, d3, d4, d5, d6, d7, a0, a1, a2, a3, a4, a5, a6};
    }

    private void restore(int[] s) {
        d0 = s[0]; d1 = s[1]; d2 = s[2]; d3 = s[3]; d4 = s[4]; d5 = s[5]; d6 = s[6]; d7 = s[7];
        a0 = s[8]; a1 = s[9]; a2 = s[10]; a3 = s[11]; a4 = s[12]; a5 = s[13]; a6 = s[14];
    }

    /** {@code clr.l d0-d7 / movea.l #0,a0-a6} (début des étapes de fondu) */
    private void clearRegs() {
        t(15);
        d0 = d1 = d2 = d3 = d4 = d5 = d6 = d7 = 0;
        a0 = a1 = a2 = a3 = a4 = a5 = a6 = 0;
    }

    private void addW(int a, int v) {
        m.w(a, m.uw(a) + v);
    }

    private void addL(int a, int v) {
        m.l(a, m.l(a) + v);
    }

    // ------------------------------------------------------------------ programme

    @Override
    protected void run() {
        t(); // h0_0 jmp h0_e2
        t();
        init();
        t(); a0 = m.l(at(6));
        t(); m.l(a0 + 0x20, 0);
        t(); a1 = m.l(a0 + 8);
        t(); d0 = m.l(a1 + 0x48);
        t(); d1 = m.l(a0 + 0x14);
        t(2);
        if (d1 - d0 >= 0) scoreEntry();
        t(); d1 = m.l(a0 + 0x18);
        t(2);
        if (d1 - d0 >= 0) scoreEntry();
        while (true) {
            t(); a0 = m.l(at(6));                                           // h0_10e
            t(); boolean z = m.l(a0 + 0x2c) == 0; t();
            if (z) {
                t(); z = m.l(a0 + 0x28) == 0; t();
                if (z) { t(); m.l(a0 + 0x28, 2); }
            }
            t(); titleAndMenu();                                            // jsr h0_b14
            t(); z = m.l(at(0x2e4c)) == 3; t();
            if (z) break;
            t(); hiscoreTable();                                            // h0_13a jsr h0_a42
            t(2);                                                           // tst.l d0 / bne h0_10e
            if (d0 == 0) t();                                               // bra h0_10e
        }
        t(); a0 = m.l(at(6));                                               // h0_150
        t(); m.l(a0 + 0x20, -1);
        t(); // bra h0_14a
        t(); // bra h0_22c
        t(2); // tst.w h0_47e5a / bne h0_268
        t(); m.l(0x6c, m.l(at(0x2b0)));
        t(); // rts
        for (int i = 0; i < 8; i++) d[i] = new int[]{d0, d1, d2, d3, d4, d5, d6, d7}[i];
        int[] as = {a0, a1, a2, a3, a4, a5, a6};
        System.arraycopy(as, 0, a, 0, 7);
    }

    /** {@code h0_162} : un score du bloc entre dans la table (musique propre, saisie) — pas dans le jeu */
    private void scoreEntry() {
        throw new UnsupportedOperationException("menu : saisie d'un meilleur score à l'appel (h0_162, musique h0_2b4) non traduite");
    }

    /** {@code h0_188} */
    private void init() {
        t();
        int[] s = save();
        t(); spritesInit();                                                 // jsr h0_4d10
        t(); restore(s);
        if (m.w(at(0x47e5a)) == 0) throw new UnsupportedOperationException("menu lancé seul (h0_47e5a = 0) : non traduit");
        t(2);
        t(); m.l(at(6), a0);
        t(2);
        t(); afe();
        t(); m.customL(0x080, at(0x4efa));
        t(); objectsInit();                                                 // bsr h0_101e
        t(); // bra h0_1ca
        t(2);
        t(); a0 = m.l(0x6c);
        t(); m.l(at(0x2b0), a0);
        t(); m.l(0x6c, at(0x27c));
        t(); // rts
    }

    /** {@code h0_4d10} */
    private void spritesInit() {
        t(); a0 = at(0x4d42); t(); spriteSet();
        t(); a0 = at(0x4d5e); t(); spriteSet();
        t(); a0 = at(0x4d42); t(); spritePos();
        t(); a0 = at(0x4d5e); t(); spritePos();
        t();
    }

    /** {@code h0_56a6} : image d'un sprite dans la liste Copper */
    private void spriteSet() {
        t(); boolean anim = m.l(a0 + 0x10) != 0; t();
        if (anim) {
            t(); a1 = m.l(a0 + 0x10);
            t(); m.l(a0 + 0x14, a1);
            t(); m.w(a0 + 0x18, m.w(a1 + 6));
            t(); d0 = m.l(a1);
            t(); // bra h0_56b0
        } else {
            t(); d0 = m.l(a0 + 0xc);
        }
        t(); a1 = m.l(a0 + 8);
        t(); d1 = ww(d1, m.uw(a0 + 6));
        t(); m.w(a1 + 0xe, m.uw(a1 + 0xe) | wd(d1));
        t(); m.w(a1 + 6, d0);
        t(); d0 = swap(d0);
        t(); m.w(a1 + 2, d0);
        t();
    }

    /** {@code h0_56dc} : position (et animation) d'un sprite */
    private void spritePos() {
        t(); a1 = m.l(a0 + 8);
        t(); boolean anim = m.l(a0 + 0x10) != 0; t();
        if (anim) {
            t(); m.w(a0 + 0x18, m.w(a0 + 0x18) - 1); t();
            if (m.w(a0 + 0x18) < 0) {
                t(); addL(a0 + 0x14, 8);
                while (true) {
                    t(); a2 = m.l(a0 + 0x14);
                    t(); d0 = m.l(a2);
                    t(2);
                    if (d0 < 0) {
                        t(); m.l(a0 + 0x14, m.l(a0 + 0x10));
                        t();
                        continue;
                    }
                    t(); m.w(a0 + 0x18, m.w(a2 + 6));
                    t(); m.w(a1 + 6, d0);
                    t(); d0 = swap(d0);
                    t(); m.w(a1 + 2, d0);
                    t(); // bra h0_56e8
                    break;
                }
            }
        }
        t(); m.w(a1 + 0xe, m.uw(a1 + 0xe) & 0x80);                          // h0_56e8
        t(); d0 = ww(d0, m.uw(a0));
        t(); d0 = ww(d0, d0 + 0x80);
        t(2);
        if ((d0 & 1) != 0) { t(); m.w(a1 + 0xe, m.uw(a1 + 0xe) | 1); }
        t(); d0 = ww(d0, wd(d0) >>> 1);
        t(); m.b(a1 + 0xb, d0);
        t(); d0 = ww(d0, m.uw(a0 + 2));
        t(); d0 = ww(d0, d0 + 0x2c);
        t(); d1 = ww(d1, d0);
        t(); d1 = ww(d1, d1 + m.uw(a0 + 4));
        t(2);
        if ((short) (wd(d1) - 0x100) >= 0) {
            t(); d1 = ww(d1, d1 - 0xff);
            t(); m.b(a1 + 0xf, m.u8(a1 + 0xf) | 2);
        }
        t(); m.b(a1 + 0xe, d1);
        t(2);
        if ((short) (wd(d0) - 0x100) >= 0) {
            t(); d0 = ww(d0, d0 - 0xff);
            t(); m.b(a1 + 0xf, m.u8(a1 + 0xf) | 4);
        }
        t(); m.b(a1 + 0xa, d0);
        t(); boolean att = m.w(a0 + 6) != 0; t();
        if (att) {
            t(); m.w(a1 + 0x1a, m.w(a1 + 0xa));
            t(); m.w(a1 + 0x1e, m.w(a1 + 0xe));
            t(); d0 = ww(d0, m.uw(a1 + 2));
            t(); d0 = swap(d0);
            t(); d0 = ww(d0, m.uw(a1 + 6));
            t(); d1 = ww(d1, m.uw(a0 + 4));
            t(); d1 = (short) d1;
            t(); d1 += d1;
            t(); d1 += d1;
            t(); d1 += 8;
            t(); d0 += d1;
            t(); m.w(a1 + 0x16, d0);
            t(); d0 = swap(d0);
            t(); m.w(a1 + 0x12, d0);
        }
        t();
    }

    /** {@code h0_101e} : plans du titre, objets des lettres */
    private void objectsInit() {
        t(); a0 = at(0x41b68);
        t(); a1 = at(0x459c0);
        t(); d0 = 4;
        t(); d1 = 0x230;
        t(); d2 = 0x39;
        t(); blitPlanes();
        t(); a0 = at(0x43a0);
        t(); d0 = 0x50;
        t(); d1 = 4;
        t(); objectList();
        for (int list : new int[]{0x4478, 0x4484, 0x4490, 0x449c, 0x44a8}) {
            t(); a1 = at(0x43b0);
            t(); a2 = at(list);
            t(); d0 = 0x50;
            t(); d1 = 4;
            t(); frames();
        }
        t();
    }

    /** {@code h0_4024} : copie de d0 plans au blitter */
    private void blitPlanes() {
        t(); a6 = 0xdff000;
        t(); m.custom(0x096, 0x8400);
        t(); m.customL(0x044, 0xffffffff);
        t(); m.customL(0x040, 0x0dfc0000);
        t(); d3 = d1;
        t(); d3 = ww(d3, wd(d3) >>> 3);
        t(); d3 = wd(d3) * wd(d2);
        t(); d2 = ww(d2, d2 << 6);
        t(); d1 = ww(d1, wd(d1) >>> 4);
        t(); d2 = ww(d2, d2 + d1);
        t(); m.customL(0x062, 0);
        t(); m.custom(0x066, 0);
        do {
            t(); m.customL(0x050, a0);
            t(); m.customL(0x04c, a1);
            t(); m.customL(0x054, a1);
            t(); m.custom(0x058, d2);
            blitWait();
            t(); a0 += d3;
            t(); d0 = wb(d0, d0 - 1); t();
        } while ((d0 & 0xff) != 0);
        t(); m.custom(0x096, 0x400);
        t();
    }

    /** {@code h0_3f68} : table des lignes, objets de la liste {@code a0} */
    private void objectList() {
        t(); a1 = at(0x3d16);
        t(); d3 = 0;
        t(); d2 = ww(d2, 0x100);
        do {
            t(); m.w(a1, d3); a1 += 2;
            t(); d3 = ww(d3, d3 + d0);
            t(); d2 = ww(d2, d2 - 1); t();
        } while (wd(d2) != 0);
        t(); a0 += 4;
        boolean more;
        do {
            t(); a1 = m.l(a0);
            t(); m.w(a1 + 0x14, 0);
            t(); a2 = m.l(a1 + 8);
            t(); m.l(a1 + 0x16, a2);
            t(); m.w(a1 + 0x1a, m.w(a2 + 6));
            t(); a2 = a1;
            t(); a3 = a1;
            t(); d7 = 0x2c;
            t(); a2 += d7;
            t(); a4 = a2;
            t(); d7 = ww(d7, wd(d7) >>> 1);
            do {
                t(); m.w(a2, m.w(a3)); a2 += 2; a3 += 2;
                t(); d7 = ww(d7, d7 - 1); t();
            } while (wd(d7) != 0);
            t(); a2 = m.l(a1 + 8);
            t(); m.w(a1 + 0x1a, m.w(a2 + 6));
            t(); frames();
            t(); a0 += 4;
            t(); more = m.l(a0) != 0; t();
        } while (more);
        t();
    }

    /** {@code h0_3fba} : images de la liste {@code a2} (terminée par un mot long négatif) */
    private void frames() {
        boolean more;
        do {
            t(); frame3fc6();
            t(); a2 += 8;
            t(); more = m.l(a2) >= 0; t();
        } while (more);
        t();
    }

    /** {@code h0_3fc6} : tailles et adresses de blit d'une image */
    private void frame3fc6() {
        t(); a3 = m.l(a2);
        t(); d2 = d0;
        t(); a6 = 0xdff000;
        t(); d7 = 0;
        t(); d7 = ww(d7, m.uw(a3 + 4));
        t(); d7 = ww(d7, wd(d7) >>> 3);
        t(); d6 = ww(d6, d7);
        t(); d2 = ww(d2, d2 - d7);
        t(); m.w(a3 + 0x22, d2);
        t(); d7 = ww(d7, m.uw(a3 + 0x14));
        t(); d7 = ww(d7, d7 - d6);
        t(); m.w(a3 + 0x20, d7);
        t(); d7 = ww(d7, d6);
        t(); d6 = ww(d6, wd(d6) >>> 1);
        t(); d5 = ww(d5, m.uw(a3 + 6));
        t(); d5 = ww(d5, d5 << 6);
        t(); d5 = ww(d5, d5 + d6);
        t(); m.w(a3 + 0x1a, d5);
        t(); d6 = ww(d6, m.uw(a3 + 0x14));
        t(); d7 = ww(d7, m.uw(a3 + 2));
        t(); d7 = (short) d7;
        t(); d7 = wd(d7) * wd(d6);
        t(); d6 = ww(d6, m.uw(a3));
        t(); d6 = ww(d6, wd(d6) >>> 3);
        t(); d6 = (short) d6;
        t(); d7 += d6;
        t(); d6 = d7;
        t(); d6 += m.l(a3 + 0xc);
        t(); m.l(a3 + 0x24, d6);
        t(); d7 += m.l(a3 + 0x10);
        t(); m.l(a3 + 0x1c, d7);
        t();
    }

    // ------------------------------------------------------------------ titre

    /** {@code h0_b14} : titre, générique, menu ; au retour {@code h0_2e4c} = 3 si START GAME */
    private void titleAndMenu() {
        t(); m.l(at(0x2e4c), 0);
        t(); m.l(at(0x4654), 0x8e2c81);
        t(); m.w(at(0xf82), 0);
        t(); m.w(at(0xf84), 0);
        t(); m.l(at(0xf86), 0);
        t(); m.l(at(0x11c2), 0);
        t(); m.l(at(0x11c6), 0);
        t(); m.l(at(0x11ca), 0);
        t(); m.l(at(0x11ce), 0);
        t(); a0 = at(0x4674);
        t(); d0 = 0x10;
        t(); clearColors();
        t(); a0 = at(0x4e5a);
        t(); a1 = at(0x4674);
        t(); d0 = 0x10;
        t(); copyColors();
        t(); a0 = at(0x4e5a);
        t(); a1 = at(0x485c);
        t(); d0 = 0x7c01ff00;
        t(); d1 = 0x8000000;
        t(); barsInit();
        blitWait();
        t(); m.customL(0x040, 0x01000000);
        t(); m.custom(0x066, 0);
        t(); m.customL(0x054, at(0x5b66));
        t(); m.custom(0x058, 0xffe8);
        blitWait();
        t(); m.customL(0x040, 0x01000000);
        t(); m.custom(0x066, 0);
        t(); m.customL(0x054, at(0x19b66));
        t(); m.custom(0x058, 0xffe8);
        blitWait();
        t(); a0 = at(0x5b66);
        t(); a1 = at(0x46b4);
        t(); d0 = 4;
        t(); d1 = 0x5000;
        t(); planes();
        t(); m.customL(0x080, at(0x45cc));
        t(); letters();
        t(); copyBackground(at(0x19b66));                                   // h0_cbe
        t(); scrollIn();
        t(); fadeInTitle();
        t(); d0 = 0xfa;
        t(); waitFire();
        t(2);
        boolean menu = d0 != 0;
        while (true) {
            if (menu) menuEntry();                                          // h0_1212 … bra h0_c38
            t(); boolean start = m.l(at(0x2e4c)) == 3; t();                 // h0_c38
            if (start) break;
            t(); credits();                                                 // jsr h0_4f12
            t(2);
            if (d0 == 0) break;
            menu = true;
        }
        t(); spritesReset();                                                // h0_c52 bsr h0_22dc
        t(); m.l(at(0x485c), 0xfffffffe);
        t(); m.l(at(0x4758), 0x980000);
        t(); fadeOutTitle();
        t(); m.w(at(0x3b20), 3);
        t(); a0 = at(0x4e5a);
        t(); a1 = at(0x4e9a);
        t(); a2 = at(0x4674);
        t(); d0 = 0x10;
        t(); flash();
        t(); a0 = at(0x4e9a);
        t(); a1 = at(0x4eda);
        t(); a2 = at(0x4674);
        t(); d0 = 0x10;
        t(); flash();
        t(); m.customL(0x080, at(0x4efa));
        t();
    }

    /** {@code h0_cbe} / {@code h0_d00} : fond du titre ({@code h0_2db68}) copié au blitter */
    private void copyBackground(int dst) {
        blitWait();
        t(); m.customL(0x044, 0xffffffff);
        t(); m.customL(0x040, 0x09f00000);
        t(); m.customL(0x064, 0);
        t(); m.customL(0x050, at(0x2db68));
        t(); m.customL(0x054, dst);
        t(); m.custom(0x058, 0xffe8);
        t();
    }

    private void background() {
        copyBackground(at(0x5b66));
    }

    /** {@code h0_d42} : fondu d'entrée du titre (mode 2) */
    private void fadeInTitle() {
        t(); a0 = at(0x4674);
        t(); a1 = at(0x4e1a);
        t(); d0 = 4;
        t(); fadeInInit();
        t(); m.w(at(0x3b20), 1);
        boolean done;
        do {
            t(); afe();
            t(); fadeInStep();
            copy4();
            t(); done = m.w(at(0x3b24)) != 0; t();
        } while (!done);
        t();
    }

    /** {@code h0_d9c} : fondu au noir du titre (mode 3) */
    private void fadeOutTitle() {
        t(); a0 = at(0x4674);
        t(); a1 = at(0x4e1a);
        t(); d0 = 4;
        t(); fadeOutInit();
        t(); m.w(at(0x3b20), 1);
        boolean done;
        do {
            t(); afe();
            t(); fadeOutStep();
            copy4();
            t(); done = m.w(at(0x3b24)) != 0; t();
        } while (!done);
        t();
    }

    /** 4 couleurs de la liste du titre recopiées dans la liste des barres ({@code h0_d68}) */
    private void copy4() {
        t(); a0 = at(0x4676);
        t(); a1 = at(0x4882);
        for (int i = 0; i < 4; i++) {
            t(); m.w(a1, m.w(a0));
            if (i < 3) {
                t(); a0 += 4;
                t(); a1 += 4;
            }
        }
    }

    /** {@code h0_df6} : barres de la liste Copper, le titre glisse (modulos négatifs) ligne à ligne */
    private void scrollIn() {
        t(); a0 = at(0x485c);
        t(); m.l(a0, 0x7c01ff00); a0 += 4;
        for (int i = 0; i < 8; i++) { t(); m.l(a0, 0x980000); a0 += 4; }
        t(); a2 = at(0x4e7a);
        t(); a1 = at(0x11d2);
        t(); d0 = 0x10;
        do {
            t(); m.w(a0, m.w(a1)); a0 += 2; a1 += 2;
            t(); m.w(a0, m.w(a2)); a0 += 2; a2 += 2;
            t(); a1 += 2;
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t(); m.l(a0, 0xfffffffe); a0 += 4;
        t(); d0 = 0x7c;
        do {
            waitEq(d0);                                                     // cmp.b VHPOSR,d0 / bne
            t(); m.custom(0x108, 0xffb0);
            t(); m.custom(0x10a, 0xffb0);
            t(); afe();
            t(); d0 = wb(d0, d0 + 2);
            t(2);
        } while ((byte) ((d0 & 0xff) - 0xf0) < 0);
        t();
    }

    /** {@code h0_e8c} : arrivée des lettres (8 objets, 15 trames chacune, double tampon) */
    private void letters() {
        t(); m.w(at(0xf82), 0);
        t(); m.w(at(0xf84), 0x400);
        t(); m.l(at(0xf86), at(0xf8a));
        t(); m.w(at(0x43cc), 0xfffa);
        t(); m.w(at(0x4424), 0xfffa);
        t(); // bra h0_f38
        while (true) {
            t(); a0 = m.l(at(0xf86));                                       // h0_f38
            t(); boolean last = m.l(a0) < 0; t();
            if (last) { t(); return; }
            t(); addL(at(0xf86), 0xc);
            t(); a1 = m.l(a0);
            t(); m.l(a1 + 0x10, 0);
            t(); m.l(a1 + 0x3c, 0);
            t(); m.w(a1 + 0x1c, 0x10);
            t(); m.w(a1 + 2, 0x102);
            t(); m.w(a1, m.w(a0 + 6));
            t(); m.l(a1 + 0x28, m.l(a0 + 8));
            t(); m.w(at(0xf84), 0);
            t(); // bra h0_eb8
            boolean more;
            do {
                t(); afe();                                                 // h0_eb8
                t(); a0 = at(0x43a0);
                t(); a1 = at(0x46b4);
                t(); d0 = at(0x5b66);
                t(); d1 = at(0x19b66);
                t(); d3 = 0x5000;
                t(); drawObjects();
                t(); slow();
                for (int o : new int[]{0x43b0, 0x4408}) {
                    t(); a0 = at(o);
                    t(); d0 = ww(d0, m.uw(a0 + 0x1c));
                    t(); m.w(a0 + 2, m.uw(a0 + 2) - wd(d0));
                }
                for (int o : new int[]{0x43b0, 0x4408}) {
                    t(); a0 = at(o);
                    t(); boolean high = (short) (m.w(a0 + 2) - 0x17) < 0; t();
                    if (high) { t(); m.w(a0 + 2, 0x17); }
                }
                t(); addW(at(0xf84), 1);
                t(); more = (short) (m.w(at(0xf84)) - 0xf) < 0; t();
            } while (more);
        }
    }

    /** {@code h0_fee} : une trame sur deux, la vitesse des deux objets des barres diminue */
    private void slow() {
        t(); m.w(at(0xf82), ~m.w(at(0xf82)));
        t();
        if (m.w(at(0xf82)) == 0) { t(); return; }
        for (int o : new int[]{0x43b0, 0x4408}) {
            t(); a0 = at(o);
            t(); boolean one = m.w(a0 + 0x1c) == 1; t();
            if (!one) { t(); m.w(a0 + 0x1c, m.w(a0 + 0x1c) - 1); }
        }
        t();
    }

    /** {@code h0_407c} : efface et redessine les objets de la liste {@code a0} au blitter (double tampon) */
    private void drawObjects() {
        t(); d2 = 0;
        t(); m.w(at(0x3d12), ~m.w(at(0x3d12)));
        t();
        if (m.w(at(0x3d12)) != 0) {
            t(); int x = d0; d0 = d1; d1 = x;
            t(); d2 = 0x2c;
        }
        for (int k = 0; k < 4; k++) {
            t(); m.w(a1 + 6, d1);
            t(); d1 = swap(d1);
            t(); m.w(a1 + 2, d1);
            if (k < 3) {
                t(); d1 = swap(d1);
                t(); a1 += 8;
                t(); d1 += d3;
            }
        }
        blitWait();
        t(); a5 = at(0x3d16);
        t(); a6 = 0xdff000;
        t(); m.custom(0x096, 0x8400);
        t(); m.customL(0x040, 0x01000000);
        t(); a0 += 4;
        boolean more;
        do {
            t(); a2 = m.l(a0); a0 += 4;                                     // h0_40ee
            t(); a2 += d2;
            t(); d6 = m.l(a2 + 0x10); t();
            if (d6 != 0) {
                t(); d5 = ww(d5, m.uw(a2 + 0x1e));
                t(); m.custom(0x066, m.uw(a2 + 0x26));
                for (int k = 0; k < 4; k++) {
                    t(); m.customL(0x054, d6);
                    t(); m.custom(0x058, d5);
                    t(); d6 += d3;
                    blitWait();
                }
            }
            t(); more = m.l(a0) != 0; t();
        } while (more);
        do {
            t(); d6 = 0;                                                    // h0_414e
            t(); a0 -= 4; a2 = m.l(a0);
            t(); m.l(a2 + 0x2c, m.l(a2));
            t(); boolean next = m.l(a2 + 0x28) != 0; t();
            if (next) {
                t(); d4 = m.l(a2 + 0x28);
                t(); m.l(a2 + 0x28, 0);
                t(); m.l(a2 + 8, d4);
                t(); d4 -= 8;
                t(); m.l(a2 + 0x16, d4);
                t(); m.w(a2 + 0x1a, 0);
            }
            t(); m.w(a2 + 0x1a, m.w(a2 + 0x1a) - 1); t();
            if (m.w(a2 + 0x1a) < 0) {
                t(); addL(a2 + 0x16, 8);
                t(); a3 = m.l(a2 + 0x16);
                t(); boolean end = m.l(a3) < 0; t();
                if (end) {
                    t(); a3 = m.l(a2 + 8);
                    t(); m.l(a2 + 0x16, a3);
                }
                t(); m.w(a2 + 0x1a, m.w(a3 + 6));
            }
            t(); m.l(a2 + 0x42, m.l(a2 + 0x16));                            // h0_4196
            t(); a2 += d2;
            t(); a3 = m.l(a2 + 0x16);
            t(); a3 = m.l(a3);
            t(); a1 = d0;
            t(); m.l(a2 + 0x1e, m.l(a3 + 0x1a));
            t(); m.l(a2 + 0x22, m.l(a3 + 0x1e));
            t(); m.w(a2 + 0x26, m.w(a3 + 0x22));
            t(); d7 = ww(d7, m.uw(a2));
            t(); d7 = ww(d7, d7 + m.uw(a3 + 8));
            t(); a4 = m.l(a3 + 0x24);
            t(); m.l(a2 + 0x10, 0);
            t(); d6 = ww(d6, d7);
            t(); d6 = ww(d6, d6 + m.uw(a3 + 4));
            t(); d6 = ww(d6, d6 - 0x2a0); t();
            boolean draw = true;
            if ((short) d6 >= 0) {
                t(); boolean out = (short) (wd(d7) - 0x290) >= 0; t();
                if (out) draw = false;
                else throw new UnsupportedOperationException("menu : objet coupé à droite (h0_41dc) non traduit");
            }
            if (draw) {
                t(); d5 = ww(d5, 0);                                        // h0_4204
                t(); d6 = ww(d6, d7); t();
                if ((short) d7 < 0) throw new UnsupportedOperationException("menu : objet coupé à gauche (h0_420a) non traduit");
                t(); d7 = ww(d7, wd(d7) >>> 3);                             // h0_424c
                t(); a1 += d7;
                t(); d7 = ww(d7, m.uw(a2 + 2));
                t(); d7 = ww(d7, d7 + m.uw(a3 + 0xa));
                t(); d6 = ww(d6, d7);
                t(); d6 = ww(d6, d6 + m.uw(a3 + 6));
                t(); d6 = ww(d6, d6 - 0x100); t();
                if ((short) d6 >= 0) {
                    t(); boolean out = (short) (wd(d6) - m.uw(a3 + 6)) >= 0; t();
                    if (out) draw = false;
                    else {
                        t(); d1 = ww(d1, m.uw(a2 + 0x1e));
                        t(); m.w(a2 + 0x1e, m.uw(a2 + 0x1e) & 0x3f);
                        t(); d1 = ww(d1, wd(d1) >>> 6);
                        t(); d1 = ww(d1, d1 - d6);
                        t(); d1 = ww(d1, d1 << 6);
                        t(); m.w(a2 + 0x1e, m.uw(a2 + 0x1e) | wd(d1));
                    }
                }
            }
            if (draw) {
                t(2);                                                       // h0_4280 tst.w d7 / bpl
                if ((short) d7 < 0) throw new UnsupportedOperationException("menu : objet coupé en haut (h0_4284) non traduit");
                t(); d7 = (short) d7;                                       // h0_42b8
                t(); d7 = ww(d7, d7 + d7);
                t(); d7 = ww(d7, d7 - d5);
                t(); d7 = ww(d7, m.uw(a5 + (short) d7));
                t(); a1 += d7;
                t(); m.l(a2 + 0x10, a1);                                    // h0_42c4
                t(); d5 = ww(d5, m.uw(a2 + 0x1e));
                t(); d6 = ww(d6, m.uw(a2));
                t(); d6 = ww(d6, d6 + m.uw(a3 + 8));
                t(); d6 = swap(d6);
                t(); d6 >>>= 4;
                t(); m.custom(0x042, d6);
                t(); d6 = ww(d6, d6 | 0xfca);
                t(); m.custom(0x040, d6);
                t(); m.customL(0x044, 0xffff0000);
                t(); m.custom(0x060, m.uw(a2 + 0x26));
                t(); m.custom(0x066, m.uw(a2 + 0x26));
                t(); m.custom(0x062, m.uw(a2 + 0x24));
                t(); m.custom(0x064, m.uw(a2 + 0x24));
                t(); d1 = m.l(a2 + 0x20);
                t(); d4 = m.l(a3 + 0x16);
                for (int k = 0; k < 4; k++) {
                    t(); m.customL(0x048, a1);
                    t(); m.customL(0x054, a1);
                    t(); m.customL(0x04c, d1);
                    t(); m.customL(0x050, a4);
                    t(); m.custom(0x058, d5);
                    blitWait();
                    if (k < 3) {
                        t(); a1 += d3;
                        t(); d1 += d4;
                    }
                }
            }
            t(); more = m.l(a0 - 4) != 0; t();                              // h0_4390
        } while (more);
        t(); m.custom(0x096, 0x400);
        t();
    }

    /** {@code h0_34c0} : d0 trames d'attente ; d0 = 1 si tir ou bouton de la souris */
    private void waitFire() {
        while (true) {
            t(); afe();
            t(); d0 -= 1; t();
            if (d0 == 0) { t(); return; }
            t(); boolean up = mouseUp(); t();
            if (up) {
                t(); up = fireUp(); t();
                if (up) continue;
            }
            break;
        }
        t(); boolean z = m.w(at(0x47e58)) == 0; t();                        // h0_34de
        if (!z) {
            t(); d0 = 0;
            t();
            return;
        }
        t(); d0 = 1;
        t();
    }

    /** {@code h0_34f4} : {@code h0_351a} = 1 si tir ou bouton de la souris */
    private void buttons() {
        t(); m.w(at(0x351a), 0);
        t(); boolean up = mouseUp(); t();
        if (up) {
            t(); up = fireUp(); t();
            if (up) { t(); return; }
        }
        t(); m.w(at(0x351a), 1);
        t();
    }

    /** {@code h0_351c} : d0 pointeurs de plans (mot fort en +2, faible en +6), d1 octets entre deux plans */
    private void planes() {
        t(); d2 = a0;
        do {
            t(); m.w(a1 + 6, d2);
            t(); d2 = swap(d2);
            t(); m.w(a1 + 2, d2);
            t(); d2 = swap(d2);
            t(); a1 += 8;
            t(); d2 += d1;
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t();
    }

    /** {@code h0_10fa} : liste Copper des barres (une couleur par ligne, 16 lignes), fondues au noir */
    private void barsInit() {
        t(); m.l(at(0x11ca), a0);
        t(); m.l(at(0x11ce), a1);
        t(); m.l(at(0x11c2), d1);
        t(); m.l(at(0x11c6), d0);
        t(); m.w(at(0x3b20), 1);
        t(); m.w(at(0x3b24), 1);
        t(); a0 = m.l(at(0x11ca));
        t(); a1 = at(0x11d2);
        t(); d0 = 0x10;
        do {
            t(); m.w(a1 + 2, m.w(a0)); a0 += 2;
            t(); a1 += 4;
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t(); a0 = at(0x11d2);
        t(); a1 = m.l(at(0x11ca));
        t(); d0 = 0x10;
        t(); fadeOutInit();
        t(); d0 = 0x10;
        do {
            t(); int s = wd(d0);
            t(); barsLine();
            t(); fadeOutStep();
            t(); d0 = ww(d0, s);
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t();
    }

    /** {@code h0_116c} */
    private void barsLine() {
        t(); a0 = at(0x11d2);
        t(); a1 = m.l(at(0x11ce));
        t(); d0 = m.l(at(0x11c6));
        t(); d0 &= 0xff000000;
        t(2);
        if (d0 - 0x50000000 < 0) {
            t(); m.l(a1, 0xffe1fffe); a1 += 4;
            t(); addL(at(0x11ce), 4);
        }
        t(); m.l(a1, m.l(at(0x11c6))); a1 += 4;
        t(); d6 = m.l(at(0x11c2));
        t(); addL(at(0x11c6), d6);
        t(); d1 = 0x10;
        do {
            t(); m.l(a1, m.l(a0)); a0 += 4; a1 += 4;
            t(); d1 = ww(d1, d1 - 1); t();
        } while (wd(d1) != 0);
        t(); addL(at(0x11ce), 0x44);
        t();
    }

    // ------------------------------------------------------------------ fondus

    /** {@code h0_3580} : d0 couleurs de la liste Copper {@code a0} au noir */
    private void clearColors() {
        do {
            t(); m.w(a0 + 2, 0);
            t(); a0 += 4;
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t();
    }

    /** {@code h0_3752} : d0 couleurs de la palette {@code a0} dans la liste {@code a1} */
    private void copyColors() {
        t(); a1 += 2;
        do {
            t(); m.w(a1, m.w(a0)); a0 += 2;
            t(); a1 += 4;
            t(); d0 = wb(d0, d0 - 1); t();
        } while ((d0 & 0xff) != 0);
        t();
    }

    /** {@code h0_3560} : éclair (mode 1) de la palette {@code a0} vers {@code a1}, liste {@code a2} */
    private void flash() {
        t(); flashInit();
        boolean done;
        do {
            t(); afe();
            t(); flashStep();
            t(); done = m.w(at(0x3b24)) != 0; t();
        } while (!done);
        t();
    }

    /** sens d'une composante ({@code h0_35b8}) : −1, 0 ou 1 */
    private void direction(int mask, boolean last) {
        t(); d1 = ww(d1, m.uw(a2));
        t(); d2 = ww(d2, m.uw(a1));
        if (last) { a2 += 2; a1 += 2; }
        t(); d1 = ww(d1, d1 & mask);
        t(); d2 = ww(d2, d2 & mask);
        t();
        int r = (short) (wd(d2) - wd(d1));
        t();
        if (r < 0) {
            t(); m.b(a3++, 0xff);
            t();
            return;
        }
        t();
        if (wd(d2) > wd(d1)) {
            t(); m.b(a3++, 1);
            return;
        }
        t(); m.b(a3++, 0);
        t();
    }

    /** {@code h0_358c} */
    private void flashInit() {
        t(); int[] s = save();
        t(); m.w(at(0x3b1e), 1);
        t(); m.w(at(0x3b26), d0);
        t(); m.l(at(0x3b28), a1);
        t(); m.l(at(0x3b2c), a2);
        t(); a2 = a0;
        t(); a3 = at(0x3b30);
        t(); d0 = ww(d0, m.uw(at(0x3b26)));
        do {
            direction(0xf00, false);
            direction(0xf0, false);
            direction(0xf, true);
            t(); d0 = wb(d0, d0 - 1); t();
        } while ((d0 & 0xff) != 0);
        t(); a2 = m.l(at(0x3b2c));
        t(); d0 = ww(d0, m.uw(at(0x3b26)));
        t(); a2 += 2;
        do {
            t(); m.w(a2, m.w(a0)); a0 += 2;
            t(); a2 += 4;
            t(); d0 = wb(d0, d0 - 1); t();
        } while ((d0 & 0xff) != 0);
        t(); m.w(at(0x3b24), 0);
        t(); restore(s);
        t();
    }

    /** début commun des étapes : compteur de délai ; faux si rien à faire cette fois */
    private boolean stepStart(int mode, boolean clearD7) {
        t(); boolean other = m.w(at(0x3b1e)) != mode; t();
        if (other) { t(); return false; }
        t(); boolean done = m.w(at(0x3b24)) != 0; t();
        if (done) { t(); return false; }
        clearRegs();
        if (clearD7) { t(); d7 = 0; }
        t(); addW(at(0x3b22), 1);
        t(); d0 = ww(d0, m.uw(at(0x3b22)));
        t(); boolean wait = (short) (wd(d0) - m.uw(at(0x3b20))) < 0; t();
        if (wait) { t(); return false; }
        t(); m.w(at(0x3b22), 0);
        return true;
    }

    /** {@code h0_363e} : étape de l'éclair */
    private void flashStep() {
        if (!stepStart(1, true)) return;
        t(); d0 = ww(d0, m.uw(at(0x3b26)));
        t(); a0 = m.l(at(0x3b2c));
        t(); a1 = m.l(at(0x3b28));
        t(); a3 = at(0x3b30);
        t(); a0 += 2;
        do {
            for (int c = 0; c < 3; c++) {
                int mask = 0xf00 >> (4 * c), sh = 8 - 4 * c;
                t(); d1 = ww(d1, m.uw(a0));
                t(); d2 = ww(d2, m.uw(a1));
                if (c == 2) a1 += 2;
                t(); d1 = ww(d1, d1 & mask);
                t(); d2 = ww(d2, d2 & mask);
                t();
                boolean eq = wd(d1) == wd(d2);
                t();
                if (eq) {
                    t(); d7 = wb(d7, d7 + 1);
                    t(); a3++;
                    t();
                } else {
                    t(); d3 = wb(d3, m.u8(a3)); a3++;
                    if (sh > 0) { t(); d1 = ww(d1, wd(d1) >>> sh); }
                    t(); d1 = wb(d1, d1 + d3);
                    if (sh > 0) { t(); d1 = ww(d1, d1 << sh); }
                    t(); m.w(a0, m.uw(a0) & (0xfff & ~mask));
                    t(); m.w(a0, m.uw(a0) | wd(d1));
                }
            }
            t(); a0 += 4;
            t(); d0 = wb(d0, d0 - 1); t();
        } while ((d0 & 0xff) != 0);
        t(); d7 = divu(d7, 3);
        t(); boolean done = wd(d7) == m.uw(at(0x3b26)); t();
        if (done) {
            t(); m.w(at(0x3b24), 1);
            t(); m.w(at(0x3b1e), 0);
        }
        t();
    }

    /** pas d'une composante : (valeur & $f00) / 15 */
    private void stepOf(int shift) {
        t(); d6 = ww(d6, m.uw(a2));
        if (shift > 0) { t(); d6 = ww(d6, d6 << shift); }
        t(); d6 = ww(d6, d6 & 0xf00);
        t(); d6 = divu(d6, 0xf);
        t(); d6 = (short) d6;
        t(); m.w(a3, d6); a3 += 2;
    }

    /** {@code h0_375e} : fondu vers la palette {@code a1} (mode 2), liste {@code a0} */
    private void fadeInInit() {
        t(); m.w(at(0x3b1e), 2);
        t(); a4 = at(0x3c52);
        t(); d2 = 0x30;
        do {
            t(); m.l(a4, 0); a4 += 4;
            t(); d2 -= 1; t();
        } while (d2 != 0);
        t(); d7 = d0;
        t(); a2 = a1;
        t(); d6 = 0;
        t(); a3 = at(0x3b92);
        do {
            stepOf(0);
            stepOf(4);
            t(); d6 = ww(d6, m.uw(a2)); a2 += 2;                           // move.w (a2)+,d6
            t(); d6 = ww(d6, d6 << 8);
            t(); d6 = ww(d6, d6 & 0xf00);
            t(); d6 = divu(d6, 0xf);
            t(); d6 = (short) d6;
            t(); m.w(a3, d6); a3 += 2;
            t(); d7 = ww(d7, d7 - 1); t();
        } while (wd(d7) != 0);
        t(); d4 = d1;
        t(); a0 -= 2;
        t(); a1 -= 2;
        t(); m.w(at(0x3b26), d0);
        t(); m.l(at(0x3b2c), a0);
        t(); m.l(at(0x3b28), a1);
        t(); m.w(at(0x3b24), 0);
        t();
    }

    /** {@code h0_37da} : étape du fondu d'entrée */
    private void fadeInStep() {
        if (!stepStart(2, false)) return;
        t(); a0 = m.l(at(0x3b2c));
        t(); a1 = m.l(at(0x3b28));
        t(); d0 = 0;
        t(); d0 = ww(d0, m.uw(at(0x3b26)));
        t(); d6 = d0;
        t(); d6 = wd(d6) * 3;
        t(); a2 = at(0x3b92);
        t(); a3 = at(0x3c52);
        t(); d7 = d6;
        t(); d1 = d0;
        do {
            t(); a0 += 4;
            t(); a1 += 2;
            for (int c = 0; c < 3; c++) {
                int mask = 0xf00 >> (4 * c), sh = 4 * c;
                t(); d2 = ww(d2, m.uw(a0));
                t(); d3 = ww(d3, m.uw(a1));
                t(); d2 = ww(d2, d2 & mask);
                t(); d3 = ww(d3, d3 & mask);
                t();
                boolean eq = wd(d2) == wd(d3);
                t();
                if (!eq) {
                    t(); d3 = ww(d3, m.uw(a2));
                    t(); addW(a3, wd(d3));
                    t(); d3 = ww(d3, m.uw(a3));
                    t(); d3 = ww(d3, d3 & 0xf00);
                    if (sh > 0) { t(); d3 = ww(d3, wd(d3) >>> sh); }
                    t(); m.w(a0, m.uw(a0) & ~mask);
                    t(); addW(a0, wd(d3));
                    t(); d7 = ww(d7, d7 - 1);
                }
                t(); a2 += 2;
                t(); a3 += 2;
            }
            t(); d1 = ww(d1, d1 - 1); t();
        } while (wd(d1) != 0);
        t(); boolean done = d6 == d7; t();
        if (done) {
            t(); m.w(at(0x3b24), 1);
            t(); m.w(at(0x3b1e), 0);
        }
        t();
    }

    /** {@code h0_3926} : fondu au noir (mode 3) de la liste {@code a0} */
    private void fadeOutInit() {
        t(); m.w(at(0x3b1e), 3);
        t(); a4 = at(0x3c52);
        t(); d2 = 0x30;
        do {
            t(); m.l(a4, 0); a4 += 4;
            t(); d2 -= 1; t();
        } while (d2 != 0);
        t(); d7 = d0;
        t(); a2 = a0;
        t(); a2 += 2;
        t(); d6 = 0;
        t(); a3 = at(0x3b92);
        do {
            stepOf(0);
            stepOf(4);
            t(); d6 = ww(d6, m.uw(a2));
            t(); a2 += 4;
            t(); d6 = ww(d6, d6 << 8);
            t(); d6 = ww(d6, d6 & 0xf00);
            t(); d6 = divu(d6, 0xf);
            t(); d6 = (short) d6;
            t(); m.w(a3, d6); a3 += 2;
            t(); d7 = ww(d7, d7 - 1); t();
        } while (wd(d7) != 0);
        t(); a3 = at(0x3c52);
        t(); a2 = a0;
        t(); a2 += 2;
        t(); d4 = d0;
        do {
            t(); d7 = ww(d7, m.uw(a2));
            t(); d7 = ww(d7, d7 & 0xf00);
            t(); m.w(a3, d7); a3 += 2;
            t(); d7 = ww(d7, m.uw(a2));
            t(); d7 = ww(d7, d7 & 0xf0);
            t(); d7 = ww(d7, d7 << 4);
            t(); m.w(a3, d7); a3 += 2;
            t(); d7 = ww(d7, m.uw(a2));
            t(); d7 = ww(d7, d7 & 0xf);
            t(); d7 = ww(d7, d7 << 8);
            t(); m.w(a3, d7); a3 += 2;
            t(); a2 += 4;
            t(); d4 -= 1; t();
        } while (d4 != 0);
        t(); a2 = at(0x3b92);
        t(); a3 = at(0x3c52);
        t(); d4 = d1;
        t(); a0 -= 2;
        t(); m.w(at(0x3b26), d0);
        t(); m.l(at(0x3b2c), a0);
        t(); m.w(at(0x3b24), 0);
        t();
    }

    /** {@code h0_39f2} : étape du fondu au noir */
    private void fadeOutStep() {
        if (!stepStart(3, false)) return;
        t(); d0 = 0;
        t(); d0 = ww(d0, m.uw(at(0x3b26)));
        t(); a0 = m.l(at(0x3b2c));
        t(); d1 = d0;
        t(); d7 = 0;
        t(); a2 = at(0x3b92);
        t(); a3 = at(0x3c52);
        do {
            t(); a0 += 4;
            for (int c = 0; c < 3; c++) {
                int mask = 0xf00 >> (4 * c), sh = 4 * c;
                t(); d2 = ww(d2, m.uw(a0));
                t(); d2 = ww(d2, d2 & mask);
                t();
                boolean zero = wd(d2) == 0;
                t();
                if (!zero) {
                    t(); d3 = ww(d3, m.uw(a2));
                    t(); m.w(a3, m.uw(a3) - wd(d3));
                    t(); d3 = ww(d3, m.uw(a3));
                    t(); d3 = ww(d3, d3 & 0xf00);
                    if (sh == 4) { t(); d3 = ww(d3, wd(d3) >>> 4); }
                    if (sh == 8) { t(); d3 >>>= 8; }
                    t(); m.w(a0, m.uw(a0) & ~mask);
                    t(); addW(a0, wd(d3));
                    t(); d7 = ww(d7, d7 + 1);
                }
                t(); a2 += 2;
                t(); a3 += 2;
            }
            t(); d1 = ww(d1, d1 - 1); t();
        } while (wd(d1) != 0);
        t(); boolean done = d7 == 0; t();
        if (done) {
            t(); m.w(at(0x3b24), 1);
            t(); m.w(at(0x3b1e), 0);
        }
        t();
    }

    // ------------------------------------------------------------------ menu

    /** {@code h0_1212} : écran du menu, puis retour au titre ({@code bra h0_c38}) */
    private void menuEntry() {
        blitWait();
        t(); m.customL(0x050, at(0x19b66));
        t(); m.customL(0x054, at(0x5b66));
        t(); m.customL(0x044, 0xffffffff);
        t(); m.customL(0x040, 0x09f00000);
        t(); m.customL(0x064, 0);
        t(); m.custom(0x058, 0xffe8);
        t(); m.l(at(0x485c), 0xfffffffe);
        t(); a0 = at(0x4e1a);
        t(); a1 = at(0x4eba);
        t(); a2 = at(0x4674);
        t(); d0 = ww(d0, m.uw(a2 + 2));
        t(); boolean same = wd(d0) == m.uw(a1); t();
        if (!same) {
            t(); d0 = 0x10;
            t(); m.w(at(0x3b20), 2);
            t(); flash();
        }
        t(); a0 = at(0x5b66);
        t(); a1 = at(0x46b4);
        t(); d0 = 4;
        t(); d1 = 0x5000;
        t(); planes();
        t(); release();
        t(); menu();
        t(); background();
        t(); a0 = at(0x19b66);
        t(); a1 = at(0x46b4);
        t(); d0 = 4;
        t(); d1 = 0x5000;
        t(); planes();
        t(); // bra h0_c38
    }

    /** {@code h0_12d0} : le menu ; au retour {@code h0_2e4c} = 3 (START GAME) ou bloc +$2c = −1 (attente) */
    private void menu() {
        while (true) {
            t(); m.l(at(0x1f7c), 3);                                        // h0_12d0
            t(); background();
            t(); menuText();
            t(); m.l(at(0x47e5c), 0x3e8);
            while (true) {
                t(); afe();                                                 // h0_12ec
                t(); cursorBar();
                t(); cursorMove();
                t(); addL(at(0x47e5c), -1); t();
                if (m.l(at(0x47e5c)) == 0) {
                    t(); a0 = m.l(at(6));
                    t(); m.l(a0 + 0x2c, -1);
                    t(); m.l(at(0x2e4c), 0);
                    t();
                    return;
                }
                t(); boolean up = fireUp(); t();
                if (up) continue;
                t(); m.l(at(0x47e5c), 0x3e8);
                int cursor;
                t(); cursor = m.l(at(0x1f7c)); t();
                if (cursor == 2) {
                    t(); background();
                    t(); release();
                    t(); options();
                    t(); background();
                    t(); release();
                    t(); // bra h0_12d0
                    break;
                }
                t(); cursor = m.l(at(0x1f7c)); t();
                if (cursor == 1) {
                    t(); background();
                    t(); release();
                    t(); startLevel();
                    t(); background();
                    t(); release();
                    t(); // bra h0_12d0
                    break;
                }
                t(); cursor = m.l(at(0x1f7c)); t();
                if (cursor == 3) {
                    t(); m.l(at(0x2e4c), 3);
                    t(); a0 = m.l(at(6));
                    t(); m.l(a0 + 0x2c, 0);
                    t();
                    return;
                }
                players();
            }
        }
    }

    /** {@code h0_1394} : ONE PLAYER / TWO PLAYERS (le texte vient de l'image des options) */
    private void players() {
        t(); a0 = m.l(at(6));
        t(); boolean one = m.l(a0) == 1; t();
        if (one) {
            t(); m.l(a0, 2);
        } else {
            t(); m.l(a0, 1);
            t();
        }
        waitEq(0x8c);
        blitWait();
        t(); m.customL(0x044, 0xffffffff);
        t(); m.customL(0x040, 0x09f00000);
        t(); a0 = at(0x2f47c);
        t(); a1 = at(0x747a);
        t(); m.custom(0x064, 0x28);
        t(); m.custom(0x066, 0x28);
        t(); d0 = 4;
        t(); d7 = ww(d7, 0x814);
        t(); boolean zero = m.l(at(0x1f7c)) == 0; t();
        if (zero) { t(); d7 = ww(d7, 0x414); }
        do {
            t(); m.customL(0x050, a0);
            t(); m.customL(0x054, a1);
            t(); m.custom(0x058, d7);
            t(); a0 += 0x5000;
            t(); a1 += 0x5000;
            blitWait();
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t(); menuText();
        t(); release();
        t(); // bra h0_12ec
    }

    /** {@code h0_1446} : le curseur monte ou descend */
    private void cursorMove() {
        t(); d0 = ww(d0, joy());
        t(); d0 = ww(d0, d0 & 0x303);
        t(2);
        if (wd(d0) == 0x100) {
            t(); boolean top = m.l(at(0x1f7c)) == 0; t();
            if (!top) {
                t(); addL(at(0x1f7c), -1);
                t(); release();
            }
        }
        t(2);
        if (wd(d0) == 1) {
            t(); boolean bottom = m.l(at(0x1f7c)) == 3; t();
            if (!bottom) {
                t(); addL(at(0x1f7c), 1);
                t(); release();
            }
        }
        t();
    }

    /** {@code h0_1486} : attend que manette et tir soient relâchés (le curseur clignote) */
    private void release() {
        while (true) {
            t(); afe();
            t(); cursorBar();
            t(); d0 = ww(d0, joy());
            t(); d0 = ww(d0, d0 & 0x303);
            t(2);
            if (wd(d0) != 0) continue;
            t(); boolean up = fireUp(); t();
            if (up) break;
        }
        t(); m.l(at(0x47e5c), 0x3e8);
        t();
    }

    /** couleur suivante du curseur ({@code h0_2e52}, table {@code h0_2e56} terminée par un mot négatif) */
    private void nextCursorColor(boolean toD7) {
        t(); a0 = m.l(at(0x2e52));
        t(); boolean end = m.w(a0) < 0; t();
        if (end) {
            t(); a0 = at(0x2e56);
            t(); m.l(at(0x2e52), a0);
        }
        t();
        if (toD7) d7 = ww(d7, m.uw(a0));
        else m.w(at(0x4862), m.w(a0));
        t(); m.w(at(0x2e50), ~m.w(at(0x2e50)));
        t();
        if (m.w(at(0x2e50)) != 0) { t(); addL(at(0x2e52), 2); }
    }

    /** {@code h0_14b2} : barre du curseur dans la liste Copper */
    private void cursorBar() {
        t(); int[] s = save();
        nextCursorColor(true);
        t(); a0 = at(0x485c);
        t(); m.l(a0, 0x980000); a0 += 4;
        t(); d0 = 0x7c01ff00;
        t(); d1 = m.l(at(0x1f7c));
        t(2);
        if (d1 == 3) { t(); d1++; }
        t(); d1 <<= 4;
        t(); d1 <<= 8;
        t(); d1 <<= 8;
        t(); d1 <<= 8;
        t(); d0 += d1;
        t(); m.l(a0, d0); a0 += 4;
        t(); m.w(a0, 0x19e); a0 += 2;
        t(); m.w(a0, d7); a0 += 2;
        t(); d0 += 0x10000000;
        t(); m.l(a0, d0); a0 += 4;
        t(); m.w(a0, 0x19e); a0 += 2;
        t(); m.w(a0, 0xddd); a0 += 2;
        t(); m.l(a0, 0xfffffffe); a0 += 4;
        t(); restore(s);
        t();
    }

    /** {@code h0_152a} : texte du menu (un ou deux joueurs) */
    private void menuText() {
        t(); int[] s = save();
        t(); a0 = at(0x2f38);
        t(); a2 = m.l(at(6));
        t(); d0 = m.l(a2);
        t(); d0 -= 1;
        t(); d0 = wd(d0) * 0x54;
        t(); d0 = (short) d0;
        t(); a0 += d0;
        t(); a1 = at(0x334c);
        t(); text();
        t(); restore(s);
        t();
    }

    /** {@code h0_1556} : choix du niveau de départ (bloc +$4c, jusqu'au bloc +$50) */
    private void startLevel() {
        t(); a0 = at(0x1642);
        t(); a1 = at(0x334c);
        t(); text();
        boolean pressed;
        do {
            t(); pressed = !fireUp(); t();
        } while (pressed);
        t(); a0 = m.l(at(6));
        t(); d6 = m.l(a0 + 0x4c);
        t(); d7 = m.l(a0 + 0x50);
        t(); a2 = at(0x167e);
        while (true) {
            waitEq(0xff);                                                   // h0_1584
            waitEq(0);
            t(); d0 = ww(d0, joy());
            t(); d0 = ww(d0, d0 & 0x303);
            t(2);
            if (wd(d0) == 0x100) {
                t(2);
                if (d6 != 0) {
                    t(); d6 -= 1;
                    t(); release();
                }
            }
            t(2);
            if (wd(d0) == 1) {
                t(2);
                if (d7 != d6) {
                    t(); d6 += 1;
                    t(); release();
                }
            }
            t(); a2 += 2;
            t(); boolean wrap = m.uw(a2) == 0xffff; t();
            if (wrap) { t(); a2 = at(0x167e); }
            t(); m.l(at(0x485c), 0x9c01ff00);
            t(); d3 = 0x19e0000;
            t(); d3 = ww(d3, d3 | m.uw(a2));
            t(); m.l(at(0x4860), d3);
            t(); d0 = 0x9c01ff00;
            t(); m.l(at(0x4864), d0);
            t(); m.l(at(0x4868), 0x19e0ddd);
            t(); m.l(at(0x486c), 0xfffffffe);
            t(); d2 = 0x9c01ff00;
            t(); d1 = d6;
            t(); d1 <<= 4;
            t(); d1 = swap(d1);
            t(); d1 <<= 8;
            t(); d2 += d1;
            t(); m.l(at(0x485c), d2);
            t(); d2 += 0x10000000;
            t(); m.l(at(0x4864), d2);
            t(); boolean up = fireUp(); t();
            if (!up) break;
        }
        t(); a0 = m.l(at(6));
        t(); m.l(a0 + 0x4c, d6);
        t();
    }

    /** {@code h0_16e0} : les options (curseur {@code h0_2e4c} 0 à 5 : vaisseau, arcade, LOAD, SAVE, tir auto, sortie) */
    private void options() {
        t(); optionsPanel();
        t(); a1 = at(0x334c);
        t(); text();
        t(); m.l(at(0x485c), 0x6401ff00);
        t(); m.l(at(0x4860), 0x19e0000);
        t(); d0 = 0x6401ff00;
        t(); boolean last = m.l(at(0x2e4c)) == 5; t();
        if (last) { t(); d0 += 0x10000000; }
        t(); d0 += 0x10000000;
        t(); m.l(at(0x4864), d0);
        t(); m.l(at(0x4868), 0x19e0ddd);
        t(); m.l(at(0x486c), 0xfffffffe);
        t(); d0 = 5;
        t(); m.l(at(0x2e52), at(0x2e56));
        t(); d7 = 0;
        while (true) {
            t(); d1 = d0;                                                   // h0_174c
            t(); d2 = 0x6401ff00;
            t(2);
            if (d0 == 5) { t(); d2 += 0x10000000; }
            t(); d1 <<= 4;
            t(); d1 = swap(d1);
            t(); d1 <<= 8;
            t(); d2 += d1;
            t(); m.l(at(0x485c), d2);
            t(); d2 += 0x10000000;
            t(); m.l(at(0x4864), d2);
            boolean held;
            do {
                t(); buttons();
                t(); held = m.w(at(0x351a)) != 0; t();
            } while (held);
            boolean pressed;
            do {
                t(); afe();                                                 // h0_1788
                nextCursorColor(false);
                t(); d1 = ww(d1, joy());
                t(); d1 = ww(d1, d1 & 0x303);
                t(2);
                if (wd(d1) == 0) { t(); d7 = 0; }
                t(2);
                if (wd(d7) != 0) { pressed = false; continue; }
                t(); d7 = ww(d7, 0);
                t(); d1 = ww(d1, joy());
                t(); d1 = ww(d1, d1 & 0x303);
                t(2);
                if (wd(d1) == 0x100) {
                    t(2);
                    if (wd(d0) != 0) {
                        t(); d0 = ww(d0, d0 - 1);
                        t(); d7 = ww(d7, 1);
                    }
                }
                t(2);
                if (wd(d1) == 1) {
                    t(2);
                    if (wd(d0) != 5) {
                        t(); d0 = ww(d0, d0 + 1);
                        t(); d7 = ww(d7, 1);
                    }
                }
                t(); buttons();
                t(); pressed = m.w(at(0x351a)) != 0; t();
                if (!pressed) break;
            } while (!pressed);
            if (!pressed) continue;                                         // beq h0_174c
            t(); m.l(at(0x2e4c), d0);                                       // h0_1804
            t(); a6 = m.l(at(6));
            t(); boolean arcade = m.l(at(0x2e4c)) == 1; t();
            if (arcade) {
                t(); boolean on = m.l(a6 + 0x30) == -1; t();
                if (!on) {
                    t(); m.l(a6 + 0x30, -1);
                } else {
                    t(); m.l(a6 + 0x30, 0);
                }
                t(); // bra h0_191a
                redrawOptions();
                continue;
            }
            t(); boolean auto = m.l(at(0x2e4c)) == 4; t();
            if (auto) {
                t(); boolean on = m.l(a6 + 0x1c) == 1; t();
                if (!on) {
                    t(); m.l(a6 + 0x1c, 1);
                } else {
                    t(); m.l(a6 + 0x1c, 0);
                }
                t();
                redrawOptions();
                continue;
            }
            t(2);
            if (wd(d0) == 0) {
                t(); int[] s = save();
                t(); a0 = at(0x4d9a);
                t(); a1 = at(0x481c);
                for (int i = 0; i < 16; i++) { t(); m.l(a1, m.l(a0)); a0 += 4; a1 += 4; }
                t(); craftSelection();
                t(); optionsPanel();
                t(); a1 = at(0x334c);
                t(); text();
                optionsBars();
                t(); restore(s);
                t(); // bra h0_174c
                continue;
            }
            t(); // bra h0_18fc
            t(2);
            if (d0 == 2) {
                hiscoreDisk(0xc, true);
                continue;
            }
            t(2);
            if (d0 == 3) {
                hiscoreDisk(0x10, false);
                continue;
            }
            t(); m.l(at(0x485c), 0xfffffffe);
            t();
            return;
        }
    }

    /** {@code h0_191a} : options redessinées, puis {@code bra h0_174c} */
    private void redrawOptions() {
        t(); int[] s = save();
        t(); optionsPanel();
        t(); a1 = at(0x334c);
        t(); text();
        t(); restore(s);
        t(); // bra h0_174c
    }

    /** barres du curseur des options en position initiale ({@code h0_18b6}, {@code h0_1a3a}) */
    private void optionsBars() {
        t(); m.l(at(0x485c), 0x6401ff00);
        t(); m.l(at(0x4860), 0x19e0000);
        t(); d0 = 0x6401ff00;
        t(); d0 += 0x10000000;
        t(); m.l(at(0x4864), d0);
        t(); m.l(at(0x4868), 0x19e0ddd);
        t(); m.l(at(0x486c), 0xfffffffe);
    }

    /** {@code h0_1964} / {@code h0_19c8} : LOAD / SAVE HISCORE (tir pour confirmer, Échap pour annuler) */
    private void hiscoreDisk(int call, boolean load) {
        boolean pressed;
        do {
            t(); pressed = !fireUp(); t();
        } while (pressed);
        t(); int[] s = save();
        t(); m.l(at(0x485c), 0xfffffffe);
        t(); background();
        t(); a0 = at(0x1a7c);
        t(); a1 = at(0x334c);
        t(); text();
        t(); a0 = m.l(at(6));
        t(); a0 = m.l(a0 + 0x24);
        while (true) {
            t(); boolean esc = m.u8(a0) == 0x45; t();
            if (esc) break;
            t(); boolean up = fireUp(); t();
            if (up) continue;
            t(); a0 = m.l(at(6));
            t(); a1 = m.l(a0 + call);
            t(); a0 = at(0x4d32a);
            t();                                                            // jsr (a1)
            int table = m.l(m.l(at(6)) + 8);
            if (a1 == LOAD_HISCORES) loader.load(m, table);
            else if (a1 == SAVE_HISCORES) loader.save(m, table);
            else throw new UnsupportedOperationException(String.format("menu : routine du chargeur $%x inconnue", a1));
            d0 = 0;
            break;
        }
        t(); background();
        t(); restore(s);
        if (load) t();                                                     // bra h0_1a28
        t(); s = save();                                                    // h0_1a28
        t(); optionsPanel();
        t(); a1 = at(0x334c);
        t(); text();
        optionsBars();
        t(); restore(s);
        t(); // bra h0_174c
    }

    /** {@code h0_2e88} : panneau des options (selon arcade / tir auto) ; a0 = texte des options */
    private void optionsPanel() {
        t(); a0 = at(0x2fe0);
        t(); a1 = m.l(at(6));
        t(); boolean on = m.l(a1 + 0x30) != 0; t();
        if (on) { t(); a0 += 0x7c; }
        t(); on = m.l(a1 + 0x1c) != 0; t();
        if (on) { t(); a0 += 0xf8; }
        t(); a2 = at(0x6cfa);
        t(); a1 = at(0x2ecfc);
        t(); d7 = m.l(at(0x2e4c));
        t(); d7 = wd(d7) * 0x500;
        t(); d7 = (short) d7;
        t(); a1 += d7;
        t(); a2 += d7;
        waitEq(0xd0);
        blitWait();
        t(); m.customL(0x044, 0xffffffff);
        t(); m.customL(0x040, 0x09f00000);
        t(); m.custom(0x064, 0x28);
        t(); m.custom(0x066, 0x28);
        t(); d0 = 4;
        t(); d7 = ww(d7, 0x414);
        do {
            t(); m.customL(0x050, a1);
            t(); m.customL(0x054, a2);
            t(); m.custom(0x058, d7);
            t(); a1 += 0x5000;
            t(); a2 += 0x5000;
            blitWait();
            t(); d0 = ww(d0, d0 - 1); t();
        } while (wd(d0) != 0);
        t();
    }

    // ------------------------------------------------------------------ choix du vaisseau

    /** {@code h0_234a} : fenêtre du vaisseau (image en sprites, texte des caractéristiques), gauche / droite */
    private void craftSelection() {
        t(); spritesReset();
        t(); whichPlayer();
        t(); m.w(at(0x2502), d0);
        t(); m.l(at(0x4758), 0xa001ff00);
        t(); m.l(at(0x29b0), 0);
        t(); m.w(at(0x2e14), 0x15e);
        t(); m.w(at(0x2e30), 0x15e);
        craftSprites();
        while (true) {
            t(); m.l(at(0x485c), 0xfffffffe);                               // h0_23a0
            t(); craftOut();
            t(); spritesReset();
            t(); d0 = m.l(at(0x29b0));
            t(2);
            if (wd(d0) == 0) {
                t(); a0 = at(0x25cc);
                t(); a1 = at(0x29b4);
                t();
            } else {
                t(2);
                if (wd(d0) == 1) {
                    t(); a0 = at(0x2718);
                    t(); a1 = at(0x2b14);
                    t();
                } else {
                    t(2);
                    if (wd(d0) == 2) {
                        t(); a0 = at(0x2864);
                        t(); a1 = at(0x2c74);
                    }
                }
            }
            t(); int text = a0;                                             // h0_23f2 move.l a0,-(a7)
            t(); a6 = at(0x2e14);
            t(); m.l(a6 + 0xc, a1);
            t(); a1 += 0xb0;
            t(); a6 = at(0x2e30);
            t(); m.l(a6 + 0xc, a1);
            craftSprites();
            t(); background();
            t(); a0 = text;
            t(); a1 = at(0x334c);
            t(); m.l(at(0x485c), 0xfffffffe);
            t(); text();
            t(); craftIn();
            t(); m.l(at(0x485c), 0xfffffffe);
            boolean change = false;
            while (true) {
                t(); m.l(at(0x485c), 0xfffffffe);                           // h0_245e
                t(); boolean up = fireUp(); t();
                if (!up) break;
                t(); d0 = ww(d0, joy());
                t(); d0 = ww(d0, d0 & 0x101);
                t(2);
                if (wd(d0) == 1) {
                    t(); addL(at(0x29b0), 1);
                    t(); boolean in = m.l(at(0x29b0)) - 3 < 0; t();
                    if (!in) {
                        t(); m.l(at(0x29b0), 0);
                        t();
                    }
                    change = true;
                    break;
                }
                t(2);
                if (wd(d0) == 0x100) {
                    t(); addL(at(0x29b0), -1);
                    t(); boolean in = m.l(at(0x29b0)) >= 0; t();
                    if (!in) {
                        t(); m.l(at(0x29b0), 2);
                        t();
                    }
                    change = true;
                    break;
                }
                t(); // bra h0_245e
            }
            if (change) continue;
            break;
        }
        t(); a0 = m.l(at(6));                                               // h0_24d0
        t(); a0 += 0x38;
        t(); d0 = m.l(at(0x29b0));
        t(); boolean second = m.w(at(0x2502)) != 0; t();
        if (second) { t(); a0 += 4; }
        t(); m.l(a0, d0);
        t(); craftOut();
        t(); background();
        t(); m.l(at(0x4758), 0x980000);
        t();
    }

    /** les deux sprites du vaisseau ({@code h0_2e14}, {@code h0_2e30}) mis à jour */
    private void craftSprites() {
        t(); a0 = at(0x2e14); t(); spriteSet();
        t(); a0 = at(0x2e14); t(); spritePos();
        t(); a0 = at(0x2e30); t(); spriteSet();
        t(); a0 = at(0x2e30); t(); spritePos();
    }

    /** {@code h0_2132} : à deux joueurs, choix du joueur dont on change le vaisseau ; d0 = 0 ou 1 */
    private void whichPlayer() {
        t(); int[] s = save();
        t(); m.l(at(0x22d8), m.l(at(0x4758)));
        t(); m.l(at(0x4758), 0x980000);
        t(); m.l(at(0x2e52), at(0x2e56));
        t(); a0 = m.l(at(6));
        t(); boolean one = m.l(a0) == 1; t();
        boolean second = false;
        if (!one) {
            t(); background();
            t(); a0 = at(0x22a4);
            t(); a1 = at(0x334c);
            t(); text();
            t(); m.l(at(0x485c), 0x9c01ff00);
            t(); m.w(at(0x4860), 0x19e);
            t(); m.w(at(0x4862), 0);
            t(); m.l(at(0x4864), 0xac01ff00);
            t(); m.w(at(0x4868), 0x19e);
            t(); m.w(at(0x486a), 0xddd);
            boolean pressed;
            do {
                t(); pressed = !fireUp(); t();
            } while (pressed);
            t(); d0 = 0;
            while (true) {
                t(); afe();                                                 // h0_21b8
                nextCursorColor(true);
                t(); d6 = ww(d6, joy());
                t(); d6 = ww(d6, d6 & 0x303);
                t(2);
                if (wd(d6) == 0x100) {
                    t(); d0 = 0;
                    t(); m.l(at(0x485c), 0x9c01ff00);
                    t(); m.w(at(0x4860), 0x19e);
                    t(); m.l(at(0x4864), 0xac01ff00);
                    t(); m.w(at(0x4868), 0x19e);
                    t(); m.w(at(0x486a), 0xddd);
                }
                t(2);
                if (wd(d6) == 1) {
                    t(); d0 = -1;
                    t(); m.l(at(0x485c), 0xac01ff00);
                    t(); m.w(at(0x4860), 0x19e);
                    t(); m.l(at(0x4864), 0xbc01ff00);
                    t(); m.w(at(0x4868), 0x19e);
                    t(); m.w(at(0x486a), 0xddd);
                }
                t(); m.w(at(0x4862), d7);
                t(); boolean up = fireUp(); t();
                if (!up) break;
            }
            t(2);
            second = d0 != 0;
        }
        t(); background();
        t(); restore(s);
        t(); m.l(at(0x4758), m.l(at(0x22d8)));
        t(); d0 = second ? 1 : 0;
        t();
    }

    /** {@code h0_2504} : les deux sprites du vaisseau arrivent de la gauche en ralentissant */
    private void craftIn() {
        t(); m.l(at(0x485c), 0xfffffffe);
        t(); a0 = at(0x2e14);
        t(); m.w(a0, 0xffe0);
        t(); m.w(a0 + 2, 0x30);
        t(); spritePos();
        t(); a0 = at(0x2e30);
        t(); m.w(a0, 0xfff0);
        t(); m.w(a0 + 2, 0x30);
        t(); spritePos();
        t(); d0 = ww(d0, 0x13);
        while (true) {
            t(); m.l(at(0x485c), 0xfffffffe);                               // h0_253a
            t(); afe();
            t(); a0 = at(0x2e14);
            t(); boolean one = wd(d0) == 1; t();
            if (!one) { t(); d0 = ww(d0, d0 - 1); }
            t(); m.w(a0, m.uw(a0) + wd(d0));
            t(); boolean there = (short) (m.w(a0) - 0x8c) >= 0; t();
            if (there) {
                t(); m.w(a0, 0x8c);
                t(); d0 = ww(d0, 0);
                t();
                t();
                return;
            }
            t(); int s = wd(d0);
            t(); spritePos();
            t(); a0 = at(0x2e30);
            t(); m.l(a0, m.l(at(0x2e14)));
            t(); m.w(a0, m.uw(a0) + 0x10);
            t(); spritePos();
            t(); d0 = ww(d0, s);
            t(); // bra h0_253a
        }
    }

    /** {@code h0_2588} : les deux sprites du vaisseau repartent à droite en accélérant */
    private void craftOut() {
        t(); d0 = ww(d0, 0);
        boolean more;
        do {
            t(); m.l(at(0x485c), 0xfffffffe);
            t(); afe();
            t(); d0 = ww(d0, d0 + 1);
            t(); m.w(at(0x2e14), m.uw(at(0x2e14)) + wd(d0));
            t(); m.w(at(0x2e30), m.uw(at(0x2e30)) + wd(d0));
            t(); int s = wd(d0);
            t(); a0 = at(0x2e14);
            t(); spritePos();
            t(); a0 = at(0x2e30);
            t(); spritePos();
            t(); d0 = ww(d0, s);
            t(); more = (short) (m.w(at(0x2e14)) - 0x150) < 0; t();
        } while (more);
        t();
    }

    // ------------------------------------------------------------------ texte

    /**
     * {@code h0_31d0} : texte au blitter ({@code a0} : x, y puis les lettres ; 0 = ligne suivante, négatif =
     * fin), police {@code a1} : pour chaque lettre un masque (OU de ses plans), puis chaque plan posé à
     * travers le masque, décalé au pixel près.
     */
    private void text() {
        blitWait();
        t(); a6 = 0xdff000;
        t(); d0 = 0;
        t(); d1 = 0;
        t(); d0 = ww(d0, m.uw(a0)); a0 += 2;
        t(); d1 = ww(d1, m.uw(a0)); a0 += 2;
        t(); d7 = d0;
        while (true) {
            t(); a2 = m.l(a1);                                              // h0_31ea
            t(); d2 = d0;
            t(); d3 = d2;
            t(); d3 = ww(d3, d3 & 0xf);
            t(); d3 = swap(d3);
            t(); d3 >>>= 4;
            t(); d3 = ww(d3, d3 & 0xf000);
            t(); d2 >>>= 3;
            t(); a2 += d2;
            t(); d2 = m.l(a1 + 0xc);
            t(); d2 += 4;
            t(); d2 = wd(d2) * wd(d1);
            t(); a2 += d2;
            t(); d4 = 0;
            t(); d2 = wb(d2, m.u8(a0)); a0++;
            t(2);
            if ((d2 & 0xff) != 0x20) {
                t(); a3 = m.l(a1 + 0x24);
                while (true) {
                    t(); boolean eq = m.u8(a3) == (d2 & 0xff); a3++; t();
                    if (eq) break;
                    t(); d4 += 2;
                    t(); boolean more = m.u8(a3) != 0; t();
                    if (!more) {
                        t(); // bra h0_334a
                        t();
                        return;
                    }
                }
                t(); a3 = m.l(a1 + 0x20);                                   // h0_322a
                t(); a3 += d4;
                blitWait();
                t(); m.customL(0x040, 0x01000000);
                t(); m.customL(0x054, at(0x33a0));
                t(); m.custom(0x066, 2);
                t(); m.custom(0x058, 0x401);
                blitWait();
                t(); d2 = m.l(a1 + 8);
                t(); d5 = m.l(a1 + 0x1c);
                t(); d4 = at(0x33a0);
                t(); m.customL(0x044, 0xffffffff);
                t(); m.customL(0x040, 0x0dfc0000);
                t(); d6 = m.l(a1 + 0x18);
                t(); d6 = ww(d6, d6 + 2);
                t(); m.custom(0x064, d6);
                t(); m.custom(0x066, 2);
                t(); m.custom(0x062, 2);
                t(); d6 = a3;
                do {
                    blitWait();
                    t(); m.customL(0x050, d6);
                    t(); m.customL(0x04c, d4);
                    t(); m.customL(0x054, d4);
                    t(); m.custom(0x058, 0x401);
                    t(); d6 += d5;
                    t(); d2 = ww(d2, d2 - 1); t();
                } while (wd(d2) != 0);
                blitWait();
                t(); m.customL(0x044, 0xffff0000);
                t(); m.custom(0x042, d3);
                t(); d3 = ww(d3, d3 | 0xfe2);
                t(); m.custom(0x040, d3);
                t(); m.custom(0x062, 0);
                t(); m.custom(0x064, m.uw(a1 + 0x1a));
                t(); m.custom(0x066, m.uw(a1 + 0xe));
                t(); m.custom(0x060, m.uw(a1 + 0xe));
                t(); d5 = m.l(a1 + 8);
                t(); d2 = m.l(a1 + 4);
                t(); d3 = m.l(a1 + 0x1c);
                t(); d4 = at(0x33a0);
                t(); d6 = ww(d6, m.uw(a1 + 0x16));
                t(); d6 = ww(d6, d6 << 6);
                t(); d6 = ww(d6, d6 + 2);
                do {
                    blitWait();
                    t(); m.customL(0x04c, d4);
                    t(); m.customL(0x050, a3);
                    t(); m.customL(0x048, a2);
                    t(); m.customL(0x054, a2);
                    t(); m.custom(0x058, d6);
                    t(); a2 += d2;
                    t(); a3 += d3;
                    t(); d5 = wb(d5, d5 - 1); t();
                } while ((d5 & 0xff) != 0);
            }
            t(); d0 += m.l(a1 + 0x10);                                      // h0_3330
            t(); byte c = (byte) m.u8(a0); t();
            if (c < 0) { t(); return; }
            t();
            if (c != 0) continue;
            t(); a0++;
            t(); d0 = d7;
            t(); d1 += m.l(a1 + 0x14);
            t(); // bra h0_31ea
        }
    }

    // ------------------------------------------------------------------ générique

    /** {@code h0_4f12} : générique en sprites qui défile (décompressé de {@code h0_47e60}) ; d0 = 1 si tir */
    private void credits() {
        t(); m.l(at(0x485c), 0xfffffffe);
        t(); d0 = ww(d0, m.uw(at(0x4676)));
        t(); boolean same = wd(d0) == m.uw(at(0x4eba)); t();
        if (!same) {
            t(); a0 = at(0x4e1a);
            t(); a1 = at(0x4eba);
            t(); a2 = at(0x4674);
            t(); d0 = 0x10;
            t(); m.w(at(0x3b20), 2);
            t(); flash();
        }
        t(); d0 = 0x32;
        do {
            t(); afe();
            t(); d0 -= 1; t();
        } while (d0 != 0);
        clearRegs();
        t(); a0 = at(0x47e60);
        t(); a1 = at(0x5b66);
        t(); d0 = 0x7d0;
        t(); copyLongs();
        t(); a0 = at(0x5b66);
        t(); a1 = at(0x5b66);
        t(); decrunch();
        t(); creditsInit();
        t(); creditsRun();
        t(); m.w(at(0x5068), 0);
        t(); m.w(at(0x5074), 0);
        t(); background();
        t(); d0 = m.l(at(0x515c));
        t();
    }

    /** {@code h0_4f0a} : d0 mots longs de {@code a0} vers {@code a1} */
    private void copyLongs() {
        do {
            t(); m.l(a1, m.l(a0)); a0 += 4; a1 += 4;
            t(); d0 -= 1; t();
        } while (d0 != 0);
        t();
    }

    /** sprites du générique en place, colonnes de 16 pixels ({@code h0_4fe0} / {@code h0_22dc}) */
    private void creditSprites() {
        t(); a0 = at(0x560e);
        t(); a1 = at(0x55b2);
        t(); d0 = 0x26;
        t(); copyLongs();
        for (int i = 0; i < 8; i++) { t(); m.w(at(0x57c2 + 0x1c * i), 0x10 * i); }
        t(); m.l(at(0x506c), 0x22);
    }

    /** {@code h0_4fe0} */
    private void creditsInit() {
        creditSprites();
        t(); m.l(at(0x515c), 0);
        t();
    }

    /** {@code h0_22dc} : sprites du générique remis à leur place */
    private void spritesReset() {
        t(); int[] s = save();
        creditSprites();
        t(); creditsScroll();
        t(); restore(s);
        t();
    }

    /** {@code h0_5160} : ligne 255, puis 288 */
    private void wait5160() {
        waitEq(0xff);
        waitEq(0x20);
        t();
    }

    /** {@code h0_5176} : le générique défile (VBL) jusqu'au bout ou jusqu'au tir */
    private void creditsRun() {
        t(); wait5160();
        t(); m.l(at(0x4758), 0x980000);
        t(); d0 = 0x64;
        t(); creditsMove();
        t(); wait5160();
        t(); a0 = at(0x4dda);
        t(); a1 = at(0x481c);
        for (int i = 0; i < 16; i++) { t(); m.l(a1, m.l(a0)); a0 += 4; a1 += 4; }
        t(); m.w(at(0x506a), 1);
        t(); m.w(at(0x5068), 1);
        t(); m.w(at(0x506a), 0);
        t(); wait5160();
        t(); m.custom(0x096, 0x8020);
        t(); wait5160();
        boolean running;
        do {
            t(); running = m.w(at(0x5068)) != 0; t();
        } while (running);
        t(); m.custom(0x096, 0x20);
        t(); d0 = ww(d0, 0x8888);
        for (int i = 0; i < 8; i++) {
            t(); a0 = at(0x47a6 + 0x10 * i);
            t(); m.w(a0, d1);
            t(); m.w(a0 + 4, d1);
        }
        t(); a0 = at(0x4d9a);
        t(); a1 = at(0x481c);
        for (int i = 0; i < 16; i++) { t(); m.l(a1, m.l(a0)); a0 += 4; a1 += 4; }
        t();
    }

    /** {@code h0_52fc} : les 8 sprites décalés de d0 */
    private void creditsMove() {
        for (int i = 0; i < 8; i++) {
            t(); a0 = at(0x57c2 + 0x1c * i);
            t(); m.w(a0, m.uw(a0) + wd(d0));
        }
        for (int i = 0; i < 8; i++) {
            t(); a0 = at(0x57c2 + 0x1c * i); t(); spriteSet();
            t(); a0 = at(0x57c2 + 0x1c * i); t(); spritePos();
        }
        t();
    }

    /** {@code h0_5288} : pointeurs des 8 sprites = image + 4 × d1 (défilement) */
    private void creditsScroll() {
        t(); int[] s = save();
        t(); d1 += d1;
        t(); d1 += d1;
        for (int i = 0; i < 8; i++) {
            t(); a0 = at(0x57c2 + 0x1c * i);
            t();                                                            // bsr h0_52e6
            t(); a1 = m.l(a0 + 8);                                          // h0_52e6
            t(); d2 = m.l(a0 + 0xc);
            t(); d2 += d1;
            t(); m.w(a1 + 6, d2);
            t(); d2 = swap(d2);
            t(); m.w(a1 + 2, d2);
            t();
        }
        t(); restore(s);
        t();
    }

    // ------------------------------------------------------------------ meilleurs scores

    /** {@code h0_a42} : programme des meilleurs scores, décompressé, relogé et appelé */
    private void hiscoreTable() {
        t(); a0 = at(0x4974c);
        t(); a1 = at(0x5b66);
        t(); d0 = 0xfa0;
        t(); copyLongs();
        t(); a0 = at(0x5b66);
        t(); a1 = at(0x5b66);
        t(); decrunch();
        t(); a0 = at(0x5b66);
        t(); a1 = at(0x5b66);
        t(); relocate();
        t(); a0 = m.l(at(6));
        t(); d2 = m.l(a0 + 0x38);
        t(); d3 = m.l(a0 + 0x3c);
        t(); d0 = m.l(a0 + 0x14);
        t(); d1 = m.l(a0 + 0x18);
        t(); m.l(a0 + 0x14, 0);
        t(); m.l(a0 + 0x18, 0);
        t(); a1 = m.l(a0 + 0x24);
        t(); a0 = m.l(a0 + 8);
        t();                                                                // jsr h0_5b66
        runHiscores();
        t(); afe();
        t(); m.customL(0x080, at(0x4efa));
        t(); boolean music = m.w(at(0x186)) != 0; t();
        if (music) throw new UnsupportedOperationException("menu : fin de la musique des scores (h0_abe) non traduite");
        t();
    }

    /** le programme embarqué, en Java ; le compte des instructions repart de la ligne où il rend la main */
    private void runHiscores() {
        int line = lineAt(clock);
        if (line > beam.line()) beam.waitLine(line);
        Hiscores hs = new Hiscores(m, at(0x5b66)).registers(new int[]{d0, d1, d2, d3, d4, d5, d6, d7},
                new int[]{a0, a1, a2, a3, a4, a5, a6, 0});
        hs.beam = beam;
        hs.run();
        d0 = hs.d[0];
        clock = (int) (((long) beam.line() * P + 312) / 313) + HISCORES_RETURN;
        end = vblCost + P;
    }

    /** instructions du 68000 entre la dernière attente du programme des scores (ligne 256) et l'entrée dans h0_afe (mesuré) */
    private static final int HISCORES_RETURN = 320;

    /** {@code h0_590a} : exécutable AmigaDOS en {@code a0} relogé en {@code a1} (hunks code, data, bss, reloc32) */
    private void relocate() {
        t(); int[] s = save();
        t(); a4 = a1;
        t(); a3 = a1;
        t(); d0 = m.l(a0); a0 += 4;
        t(2);
        if (d0 != 0x3f3) throw new UnsupportedOperationException("menu : programme des scores sans en-tête de hunks");
        while (true) {
            t(); d0 = m.l(a0); a0 += 4;
            t(); if (d0 == 0) break;
            t(); d0 += d0;
            t(); d0 += d0;
            t(); a0 += d0;
            t();
        }
        t(); d7 = m.l(a0); a0 += 4;
        t(); d6 = d7;
        t(); d7 <<= 3;
        int[] table = new int[(d7 >>> 2) + 2];                              // pile : (taille, adresse) par hunk
        t();
        t(); a0 += 8;
        t(); int t1 = 0;
        t(); int t5 = 0;
        do {
            t(); d0 = m.l(a0); a0 += 4;
            t(); d0 += d0;
            t(); d0 += d0;
            t(); table[t1++] = d0;
            t(); table[t1++] = a3;
            t(); a3 += d0;
            t(); d6 -= 1; t();
        } while (d6 != 0);
        t(); d6 = d7;
        boolean more;
        do {
            t(); d0 = m.l(a0); a0 += 4;                                     // h0_594a
            t(); d1 = d0;
            t(); d1 -= 0x3e7;
            t(); d1 += d1;
            t(); d1 += d1;
            t();                                                            // jsr h0_5962(pc,d1.w)
            int type = (short) d1 >> 2;
            if (type < 0 || type > 11) throw new UnsupportedOperationException(String.format("menu : hunk $%x inconnu", d0));
            t();                                                            // bra
            switch (type) {
                case 0, 1 -> {                                              // h0_5992 : sauté
                    t(); d0 = m.l(a0); a0 += 4;
                    t(); d0 += d0;
                    t(); d0 += d0;
                    t(); a0 += d0;
                    t(); d0 = 1;
                    t();
                    more = true;
                }
                case 2, 3 -> {                                              // h0_59a2 : code, data
                    t(); d0 = m.l(a0); a0 += 4;
                    t(); d1 = table[t5];
                    t(); a6 = table[t5 + 1];
                    do {
                        t(); m.l(a6, m.l(a0)); a6 += 4; a0 += 4;
                        t(); d1 -= 4;
                        t(); d0 -= 1; t();
                    } while (d0 != 0);
                    t(); boolean z = d1 == 0; t();
                    if (!z) {
                        do {
                            t(); m.l(a6, 0); a6 += 4;
                            t(); d1 -= 4; t();
                        } while (d1 != 0);
                    }
                    t(); d0 = 1;
                    t();
                    more = true;
                }
                case 4 -> {                                                 // h0_59c0 : bss
                    t(); d0 = m.l(a0); a0 += 4;
                    t(); a6 = table[t5 + 1];
                    do {
                        t(); m.l(a6, 0); a6 += 4;
                        t(); d0 -= 1; t();
                    } while (d0 != 0);
                    t(); d0 = 1;
                    t();
                    more = true;
                }
                case 5 -> {                                                 // h0_59d0 : reloc32
                    while (true) {
                        t(); d0 = m.l(a0); a0 += 4;
                        t();
                        if (d0 == 0) break;
                        t(); d1 = m.l(a0); a0 += 4;
                        t(); d1 <<= 3;
                        t(); d3 = table[(d1 >> 2) + 1];
                        t(); a6 = table[t5 + 1];
                        do {
                            t(); d2 = m.l(a0); a0 += 4;
                            t(); m.l(a6 + d2, m.l(a6 + d2) + d3);
                            t(); d0 -= 1; t();
                        } while (d0 != 0);
                        t(); // bra h0_59d0
                    }
                    t(); d0 = 1;
                    t();
                    more = true;
                }
                case 11 -> {                                                // h0_59f0 : fin du hunk
                    t(); t5 += 2;
                    t(); d6 -= 8;
                    t();
                    more = d6 != 0;
                }
                default -> {                                                // h0_599e
                    t(); d0 = 0;
                    t();
                    more = false;
                }
            }
            t(); // bne h0_594a
        } while (more);
        t(); // bra h0_59f6
        t(); // adda.l d7,a7
        t(); d0 = 0;
        t(); // bra h0_59fe
        t(); restore(s);
        t();
    }

    // ------------------------------------------------------------------ décompression (Imploder)

    private int x, c;

    /** {@code add.b d3,d3 / bne / move.b -(a3),d3 / addx.b d3,d3} : un bit du flux (C), X idem */
    private int bit() {
        t();
        int r = (d3 & 0xff) << 1;
        c = (r >> 8) & 1;
        x = c;
        d3 = wb(d3, r);
        t();
        if ((r & 0xff) == 0) {
            t(); a3--; d3 = wb(d3, m.u8(a3));
            t();
            r = ((d3 & 0xff) << 1) + x;
            c = (r >> 8) & 1;
            x = c;
            d3 = wb(d3, r);
        }
        return c;
    }

    /**
     * {@code h0_5a04} : décompression « ATN! » (Imploder) de {@code a0} vers {@code a1}, à rebours, en place.
     * Table de 7 mots longs recopiée dans la pile.
     */
    private void decrunch() {
        t();
        int s2 = d2, s3 = d3, s4 = d4, s5 = d5, sa2 = a2, sa3 = a3, sa4 = a4;
        t(); a3 = a0;
        t(); a4 = a1;
        t(); a5 = a1;
        t(); boolean id = m.l(a0) == 0x41544e21; a0 += 4;
        t();
        if (id) {
            t(); a4 += m.l(a0); a0 += 4;
            t(); a3 += m.l(a0); a0 += 4;
            t(); a2 = a3;
            t(); a0 -= 4; m.l(a0, m.l(a2)); a2 += 4;
            t(); a0 -= 4; m.l(a0, m.l(a2)); a2 += 4;
            t(); a0 -= 4; m.l(a0, m.l(a2)); a2 += 4;
            t(); d2 = m.l(a2); a2 += 4;
            t(); d3 = ww(d3, m.uw(a2)); a2 += 2;
            t();
            if ((short) d3 >= 0) { t(); a3 -= 1; }
            t();
            byte[] tab = new byte[0x1c];
            t();
            t(); d0 = 6;
            for (int i = 0; i < 7; i++) {
                t(); int v = m.l(a2); a2 += 4;
                tab[4 * i] = (byte) (v >>> 24);
                tab[4 * i + 1] = (byte) (v >>> 16);
                tab[4 * i + 2] = (byte) (v >>> 8);
                tab[4 * i + 3] = (byte) v;
                t(); d0 = ww(d0, d0 - 1);
            }
            t();
            t(); d4 = 0;
            while (true) {
                t();                                                        // h0_5a3e tst.l d2
                t();
                if (d2 != 0) {
                    do {
                        t(); a3--; a4--; m.b(a4, m.u8(a3));
                        t(); d2 -= 1; t();
                    } while (d2 != 0);
                }
                t();                                                        // cmpa.l a4,a5
                t();
                if (Integer.compareUnsigned(a5, a4) >= 0) break;
                // h0_5a60 : longueur de la copie (d4) et taille de l'index (d0)
                int b = bit(); t();
                if (b == 0) { t(); d4 = 2; t(); d0 = 0; }
                else {
                    b = bit(); t();
                    if (b == 0) { t(); d4 = 3; t(); d0 = 1; t(); }
                    else {
                        b = bit(); t();
                        if (b == 0) { t(); d4 = 4; t(); d0 = 2; t(); }
                        else {
                            b = bit(); t();
                            if (b == 0) { t(); d4 = 5; t(); d0 = 3; t(); }
                            else {
                                b = bit(); t();
                                if (b != 0) {
                                    t(); a3--; d4 = wb(d4, m.u8(a3));
                                    t(); d0 = 3;
                                    t();
                                } else {                                    // h0_5a98 : 3 bits + 6
                                    bit(); t(); addx4();
                                    bit(); t(); addx4();
                                    bit(); t(); addx4();
                                    t(); d4 = wb(d4, d4 + 6);
                                    t(); d0 = 3;
                                    t();
                                }
                            }
                        }
                    }
                }
                t(); d5 = 0;                                                // h0_5ad2
                t(); d1 = ww(d1, d0);
                b = bit(); t();
                if (b != 0) {
                    b = bit(); t();
                    if (b != 0) {
                        t(); d5 = wb(d5, m.u8(at(0x5b56) + (short) d0));
                        t(); d0 = wb(d0, d0 + 8);
                        t();
                    } else {
                        t(); d5 = 2;
                        t(); d0 = wb(d0, d0 + 4);
                    }
                }
                t(); d0 = wb(d0, m.u8(at(0x5b5a) + (short) d0));            // h0_5af6
                do {
                    bit();
                    t(); int r = (d2 & 0xffff) * 2 + x; c = x = (r >> 16) & 1; d2 = ww(d2, r);
                    t(); d0 = wb(d0, d0 - 1); t();
                } while ((d0 & 0xff) != 0);
                t(); d2 = ww(d2, d2 + d5);
                t(); d5 = 0;
                t(); a2 = d5;
                t(); d0 = ww(d0, d1);
                b = bit(); t();
                if (b != 0) {
                    t(); d1 = ww(d1, d1 + d1);
                    b = bit(); t();
                    if (b != 0) {
                        t(); a2 = (short) (((tab[8 + (short) d1] & 0xff) << 8) | (tab[9 + (short) d1] & 0xff));
                        t(); d0 = wb(d0, d0 + 8);
                        t();
                    } else {
                        t(); a2 = (short) (((tab[(short) d1] & 0xff) << 8) | (tab[1 + (short) d1] & 0xff));
                        t(); d0 = wb(d0, d0 + 4);
                    }
                }
                t(); d0 = wb(d0, tab[16 + (short) d0]);                     // h0_5b34
                do {
                    bit();
                    t(); long r = (Integer.toUnsignedLong(d5) << 1) + x; c = x = (int) (r >>> 32) & 1; d5 = (int) r;
                    t(); d0 = wb(d0, d0 - 1); t();
                } while ((d0 & 0xff) != 0);
                t(); a2 += 1;
                t(); a2 += d5;
                t(); a2 += a4;
                do {
                    t(); a2--; a4--; m.b(a4, m.u8(a2));
                    t(); d4 = wb(d4, d4 - 1); t();
                } while ((d4 & 0xff) != 0);
                t(); // bra h0_5a3e
            }
            t();
            t(); d0 = -1;
            t();
            t();
            if (a3 != a0) { t(); d0 = 0; }
        } else {
            t(); d0 = 0;
        }
        t();
        d2 = s2; d3 = s3; d4 = s4; d5 = s5; a2 = sa2; a3 = sa3; a4 = sa4;
        t();
        t();
    }

    /** {@code addx.b d4,d4} */
    private void addx4() {
        int r = ((d4 & 0xff) << 1) + x;
        c = x = (r >> 8) & 1;
        d4 = wb(d4, r);
    }

    // ------------------------------------------------------------------ VBL

    /** {@code h0_27c} (si le menu l'a installée) puis la VBL du chargeur ({@code rte}) */
    @Override
    protected void verticalBlank() {
        if ((m.uw(0xdff01c) & 0x4020) != 0x4020) {
            vblCost = 0;
            return;
        }
        int vector = m.l(0x6c);
        int[] s = save();
        vbl = true;
        vclock = 0;
        try {
            if (vector == at(0x27c)) {
                t();                                                        // movem
                t(); boolean req = (m.uw(0xdff01e) & 0x20) != 0; t();
                if (req) {
                    t(); vbl5076();
                    t(2);
                }
                t();                                                        // movem
                t(2);
                t();                                                        // jmp (h0_2b0)
                vector = m.l(at(0x2b0));
            }
            if (m.uw(vector) != 0x4e73) throw new UnsupportedOperationException(String.format("menu : VBL du chargeur en $%x non traduite", vector));
            t();                                                            // rte
        } finally {
            vbl = false;
        }
        restore(s);
        vblCost = vclock;
    }

    /** {@code h0_5076} : défilement du générique, tir qui l'interrompt, volume */
    private void vbl5076() {
        int v;
        do {
            t();
            v = vpos();
            t();
        } while (v < 6);
        t();                                                                // movem
        t(); m.w(at(0x5072), ~m.w(at(0x5072)));
        t();
        if (m.w(at(0x5072)) != 0) { t(); m.w(at(0x5070), 0xffff); }
        t(); m.w(at(0x5074), 1);
        t(); boolean on = m.w(at(0x5068)) != 0; t();
        if (on) {
            t(); addW(at(0x514c), 1);
            t(); boolean slow = (short) (m.w(at(0x514c)) - 2) < 0; t();
            if (!slow) {
                t(); m.w(at(0x514c), 0);
                t(); addL(at(0x506c), 1);
            }
        }
        t(); d1 = m.l(at(0x506c));
        t(); creditsScroll();
        boolean button = false;
        t(); boolean skip = m.w(at(0x506a)) != 0; t();
        if (!skip) {
            t(); skip = m.w(at(0x47e58)) != 0; t();
            if (!skip) {
                t(); button = !fireUp(); t();
                if (!button) { t(); button = !mouseUp(); t(); }
            }
        }
        if (button) {
            t(); m.l(at(0x515c), 1);
            t();
            t(); m.w(at(0x5068), 0);
        } else {
            t(); boolean before = m.l(at(0x506c)) - 0x318 < 0; t();
            if (!before) { t(); m.w(at(0x5068), 0); }
        }
        t(); d0 = ww(d0, m.uw(at(0xafa)));                                  // h0_5106
        t(); addW(at(0xafc), wd(d0));
        t(); boolean music = m.w(at(0x186)) != 0; t();
        if (music) throw new UnsupportedOperationException("menu : musique des scores (h0_370) non traduite");
        t();                                                                // movem
        t();
    }
}
