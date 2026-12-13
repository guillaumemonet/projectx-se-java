package px.game;

import px.engine.Mem;

/**
 * Routines du chargeur résident qui préparent une partie, traduites en Java (elles s'exécutaient sur le
 * 68000) : initialisation des deux joueurs ({@code $efe}, {@code $f50}, équipement de départ {@code $fb4})
 * et bloc de paramètres du niveau ({@code $ea4}), à partir du bloc du menu ({@code $3c88}).
 */
public final class LoaderRoutines {

    private static final int MENU = Campaign.MENU_BLOCK, LEVEL = Campaign.LEVEL_BLOCK, P1 = Campaign.P1, P2 = Campaign.P2;

    private LoaderRoutines() {
    }

    /** {@code $efe} : joueur 1 */
    public static void initPlayer1(Mem m) {
        for (int i = 0; i < 0x200; i++) m.b(P1 + i, 0);
        m.l(P1 + 0x90, 0x3d26);
        m.w(P1 + 0x74, 1);
        m.l(P1 + 0x88, m.l(MENU + 0x40));
        m.l(P1 + 0x84, m.l(MENU + 0x38));
        if (m.l(MENU + 0x2c) != 0) {                                     // démo
            m.l(P1 + 0x88, 0x3f7e);
            m.l(P1 + 0x84, 2);
        }
        equip(m, P1);
    }

    /** {@code $f50} : joueur 2 (absent en partie à un joueur : vies −1) */
    public static void initPlayer2(Mem m) {
        for (int i = 0; i < 0x200; i++) m.b(P2 + i, 0);
        m.l(P2 + 0x90, 0x3e52);
        m.w(P2 + 0x74, 2);
        m.l(P2 + 0x88, m.l(MENU + 0x44));
        m.l(P2 + 0x84, m.l(MENU + 0x3c));
        equip(m, P2);
        if (m.l(MENU) != 2) m.w(0x440c, 0xffff);
    }

    /** {@code $fb4} : équipement de départ selon le vaisseau (et celui de la démo) */
    private static void equip(Mem m, int a0) {
        m.l(a0 + 0x70, 0);
        m.w(a0 + 0x78, 4);
        m.w(a0 + 0x34, 0);
        m.w(a0 + 0x3c, 1);
        m.w(a0 + 0x48, 0);
        m.w(a0 + 0x44, 0);
        m.w(a0 + 0x4c, 0);
        m.w(a0 + 0x50, 0);
        m.w(a0 + 0x52, 0);
        m.w(a0 + 0x56, 0);
        m.w(a0 + 0x38, 1);
        m.w(a0 + 0x20, 2);
        int craft = m.l(a0 + 0x84);
        if (craft == 0) m.w(a0 + 0x3c, 2);
        else if (craft == 1) {
            m.w(a0 + 0x3c, 2);
            m.w(a0 + 0x44, 1);
            m.w(a0 + 0x38, m.w(a0 + 0x38) + 1);
            m.w(a0 + 0x20, m.w(a0 + 0x20) + 1);
        } else {
            m.w(a0 + 0x38, m.w(a0 + 0x38) + 2);
            m.w(a0 + 0x3c, 3);
            m.w(a0 + 0x44, 1);
            m.w(a0 + 0x20, m.w(a0 + 0x20) + 2);
        }
        if (m.l(MENU + 0x2c) != 0) {                                     // démo : équipement fixe
            m.w(a0 + 0x3c, m.w(0xfa6) - 2);
            m.w(a0 + 0x44, m.w(0xfaa));
            m.w(a0 + 0x48, m.w(0xfac));
            m.w(a0 + 0x4c, m.w(0xfae) - 2);
            m.w(a0 + 0x50, m.w(0xfb0) - 1);
            m.w(a0 + 0x52, m.w(0xfb2) - 1);
            m.w(a0 + 0x20, 4);
        }
        m.w(a0 + 0x5c, 1);
        m.w(a0 + 0x7c, 0);
        m.l(a0 + 0x8c, m.l(a0 + 0x88));
        m.w(a0 + 0x24, 1);
        m.w(a0 + 0x38, m.w(a0 + 0x20));
        m.w(a0 + 0x80, 0);
        m.w(a0, 0x3c);
        m.w(a0 + 6, 0xa0);
        m.l(a0 + 8, 0xdff00c);
        m.l(a0 + 0xc, 7);
        m.l(a0 + 0x10, 0);
        m.w(a0 + 0x14, 0);
        m.w(a0 + 0x18, 0);
        m.w(a0 + 0x1c, 0);
        m.w(a0 + 0x28, 0);
        m.w(a0 + 0x2c, 0);
        m.w(a0 + 0x30, 1);
        m.w(a0 + 0x60, 0);
        m.w(a0 + 0x68, 0);
        m.w(a0 + 0x6c, 0);
        m.w(a0 + 0x64, 0);
        m.w(a0 + 0x56, 0);
    }

    /** {@code $ea4} : bloc de paramètres du niveau ({@code $3ce0}) */
    public static void buildLevelBlock(Mem m) {
        m.l(MENU + 0x48, 0);
        m.l(LEVEL + 8, m.l(MENU + 4) != 0 ? 1 : 2);
        m.l(LEVEL + 0xc, m.l(MENU + 0x2c));
        m.l(LEVEL + 0x10, m.l(MENU + 0x1c));
        m.l(LEVEL + 0x14, m.l(MENU + 0x48));
        m.l(LEVEL + 0x18, m.l(MENU + 0x30));
        m.l(LEVEL + 0x20, m.l(m.l(MENU + 8)));
        if (m.l(MENU + 0x2c) != 0) m.l(LEVEL + 8, 1);
    }
}
