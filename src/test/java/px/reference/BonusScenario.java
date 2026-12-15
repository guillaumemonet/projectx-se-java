package px.reference;

import java.util.List;
import java.util.function.IntConsumer;
import px.data.ProjectXData;
import px.engine.bonus.BonusRunner;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.Machine;

/** Le bonus : toute la mémoire du programme est comparée (code, variables, listes Copper, écrans). */
final class BonusScenario extends Scenario {

    private final int craft, players;
    private final boolean abort;
    /** objets déjà ramassés, imposés à la trame 400 (−1 : laissés) : le 6e donne une vie */
    private final int items;

    private BonusScenario(String name, int craft, int players, boolean abort, int items) {
        super(name, players == 2 ? 7000 : 3600);
        this.craft = craft;
        this.players = players;
        this.abort = abort;
        this.items = items;
    }

    static List<BonusScenario> all() {
        return List.of(new BonusScenario("bonus-vaisseau0", 0, 1, false, -1), new BonusScenario("bonus-vaisseau1", 1, 1, false, -1),
                new BonusScenario("bonus-vaisseau2", 2, 1, false, -1), new BonusScenario("bonus-deux-joueurs", 1, 2, false, -1),
                new BonusScenario("bonus-abandon", 0, 1, true, -1), new BonusScenario("bonus-vie", 2, 1, false, 5));
    }

    @Override
    Machine start(ProjectXData data) {
        Campaign c = new Campaign(data, players, craft, craft, 1, true);
        c.skipTo(2);
        return c.startStage();
    }

    @Override
    Engine engine(Machine g, Trace ref) {
        BonusRunner r = new BonusRunner(g);
        return new Engine() {
            @Override
            public void frame() {
                r.frame();
            }

            @Override
            public boolean atRest() {
                return r.atRest();
            }

            @Override
            public RuntimeException error() {
                return r.error();
            }
        };
    }

    @Override
    IntConsumer pilot(Machine g) {
        return f -> {
            drive(g, f);
            if (items >= 0 && f == 400) g.bus.write16(g.base[0] + 0x6a6a, items);
        };
    }

    @Override
    int[][] watch(Machine g) {
        return new int[][]{{g.base[0], 0x80000}};
    }

    @Override
    int exitCode(Machine g) {
        return g.d[0];
    }

    /**
     * Pilote : tir bref toutes les 150 trames (départ), vers l'objet ($37) le plus proche devant le vaisseau,
     * sinon la manette tourne dans les 8 directions ; une pause ; Échap si {@code abort}.
     */
    private void drive(Machine g, int f) {
        AmigaBus b = g.bus;
        int h0 = g.base[0];
        b.fire = f % 150 < 4 || (f % 2000 >= 1500 && f % 2000 < 1700);
        int x = (short) b.read16(h0 + 0xb858), y = (short) b.read16(h0 + 0xb85a);
        int[] item = item(g);
        if (item != null) {
            b.left = x > item[0] + 2;
            b.right = x < item[0] - 2;
            b.up = y > item[1] + 2;
            b.down = y < item[1] - 2;
        } else {
            int dir = (f / 23) % 9;
            b.up = dir == 1 || dir == 2 || dir == 8;
            b.right = dir == 2 || dir == 3 || dir == 4;
            b.down = dir == 4 || dir == 5 || dir == 6;
            b.left = dir == 6 || dir == 7 || dir == 8;
        }
        if (f == 1200) b.keyDown(0x19);
        if (f == 1204) b.keyUp(0x19);
        if (f == 1260) b.keyDown(0x19);
        if (f == 1264) b.keyUp(0x19);
        if (abort && f == 1500) b.keyDown(0x45);
        if (abort && f == 1504) b.keyUp(0x45);
    }

    /** Position (x, y du vaisseau) de l'objet $37 le plus proche dans la carte devant le vaisseau, ou null. */
    private static int[] item(Machine g) {
        int h0 = g.base[0];
        int map = g.bus.read32(h0 + 0x6a76);
        if (map == 0 || g.bus.read16(h0 + 0x6a88) == 0) return null;
        int x = (short) g.bus.read16(h0 + 0xb858);
        int[] best = null;
        int bestD = Integer.MAX_VALUE;
        for (int col = 0; col < 20; col++) {
            for (int row = 0; row < 18; row++) {
                int a = map - 0x28 + col * 2 + row * 0x7d0;
                if (a < 0 || a >= AmigaBus.RAM_SIZE - 1 || (g.bus.read16(a) >>> 10) != 0x37) continue;
                int tx = col * 16, ty = (row - 1) * 16 - 0x20 + 8;
                if (tx < x - 24 || ty < 0 || ty > 0xe8) continue;
                int d = Math.abs(tx - x) + 2 * Math.abs(ty);
                if (d < bestD) { bestD = d; best = new int[]{tx, ty}; }
            }
        }
        return best;
    }
}
