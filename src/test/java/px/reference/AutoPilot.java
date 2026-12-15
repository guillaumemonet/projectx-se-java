package px.reference;

import px.game.AmigaBus;
import px.game.Machine;

/**
 * Joueur automatique déterministe : balayage vertical, va-et-vient, tir (parfois tenu : recharge), et les
 * améliorations activées tour à tour.
 */
final class AutoPilot {

    private final Machine g;
    /** vaisseau du joueur 1 dans le hunk 0 */
    private final int player;
    private int next;

    AutoPilot(Machine g, int player) {
        this.g = g;
        this.player = player;
    }

    void drive(int f) {
        AmigaBus b = g.bus;
        if (f % 500 == 249) {                                            // curseur de la barre des améliorations
            int a = g.base[0] + player + 0x30;
            b.ram[a] = 0;
            b.ram[a + 1] = (byte) (1 + next++ % 9);
        }
        int ph = f % 400;
        b.up = ph < 60;
        b.down = ph >= 200 && ph < 260;
        b.right = ph >= 100 && ph < 130;
        b.left = ph >= 300 && ph < 330;
        b.fire = (f >= 150 && f < 160) || (f > 300 && f % 6 < 3) || (f % 1000 >= 600 && f % 1000 < 660);
        if (f % 500 == 250) b.keyDown(0x40);
        if (f % 500 == 255) b.keyUp(0x40);
    }
}
