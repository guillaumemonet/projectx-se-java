package px.reference;

import java.util.Random;
import px.data.ProjectXData;
import px.game.Campaign;
import px.game.Machine;

/** Commandes tirées au hasard (graine fixe) ; la graine choisit aussi vaisseaux, joueurs, invincibilité, arcade. */
final class RandomPilot implements java.util.function.IntConsumer {

    private static final int[] KEYS = {0x40, 0x40, 0x40, 0x40, 0x40, 0x19, 0x21, 0x42, 0x20, 0x59};

    private final Machine g;
    private final Random r;
    private final int player;
    private final boolean invincible;
    private int dir, dirUntil, fireUntil, key = -1, keyUntil;
    private boolean fire;

    static boolean invincible(int seed) { return seed % 4 == 0; }

    static Machine start(ProjectXData data, int level, int seed) {
        Campaign c = new Campaign(data, 1 + seed % 2, seed % 3, (seed / 3) % 3, 1, seed % 3 != 1, seed % 5 == 4);
        c.skipTo(Campaign.stageIndex("" + level));
        Machine g = c.startStage();
        g.setInvincible(invincible(seed));
        return g;
    }

    RandomPilot(Machine g, int level, int seed) {
        this.g = g;
        this.r = new Random(seed * 31L + level);
        this.player = playerOffset(g);
        this.invincible = invincible(seed);
    }

    @Override
    public void accept(int f) {
        var b = g.bus;
        if (f >= dirUntil) { dir = r.nextInt(16); dirUntil = f + 5 + r.nextInt(50); }
        b.up = (dir & 3) == 1;
        b.down = (dir & 3) == 2;
        b.left = (dir >> 2) == 1;
        b.right = (dir >> 2) == 2;
        if (f >= fireUntil) { fire = !fire; fireUntil = f + 2 + r.nextInt(r.nextInt(8) == 0 ? 120 : 8); }
        b.fire = fire;
        if (key >= 0 && f >= keyUntil) { b.keyUp(key); key = -1; }
        if (key < 0 && f > 300 && r.nextInt(250) == 0) {
            key = KEYS[r.nextInt(KEYS.length)];
            keyUntil = f + 4;
            if (key == 0x40 && player >= 0) {                         // curseur de la barre des améliorations
                int a = g.base[0] + player + 0x30;
                b.ram[a] = 0;
                b.ram[a + 1] = (byte) (1 + r.nextInt(9));
            }
            b.keyDown(key);
        }
        if (invincible && f % 400 == 0) g.setInvincible(true);
    }

    /** Vaisseau du joueur 1 dans le hunk 0 : son énergie (+$64) est visée par la routine de dégâts ({@code subi.w #$44}). */
    private static int playerOffset(Machine g) {
        int h0 = g.base[0], end = h0 + 0x20000;
        for (int p = h0; p < end; p += 2)
            if (g.bus.read16(p) == 0x4a79 && g.bus.read16(p + 6) == 0x6600
                    && g.bus.read16(p + 10) == 0x0479 && g.bus.read16(p + 12) == 0x0044)
                return g.bus.read32(p + 14) - 0x64 - h0;
        return -1;
    }
}
