package px.reference;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import px.data.ProjectXData;
import px.engine.LevelRunner;
import px.engine.Mem;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.Machine;

/** Un niveau joué par un pilote automatique, au hasard, ou en démo. */
final class LevelScenario extends Scenario {

    enum Kind { AUTO, KEYS, RANDOM, DEMO }

    /** étape, attente de la VBL (début, fin), graine, vaisseau ; puis mémoire comparée : défilement, vaisseau, score, objets, emplacements, image « GET READY » */
    record Addresses(int stage, int rest1, int rest2, int seed, int player, int[][] watch) { }

    private static final Addresses[] LEVELS = {
            null,
            new Addresses(0, 0x928, 0x92e, 0x36ee, 0x6f4, new int[][]{{0x2a4, 2}, {0x6f4, 8}, {0x764, 4}, {0x14d88, 4}, {0x502c, 0x580}, {0x4fec, 0x40}}),
            new Addresses(1, 0x824, 0x82a, 0x3742, 0x600, new int[][]{{0x1ae, 2}, {0x600, 8}, {0x670, 4}, {0x51be, 0x580}, {0x517e, 0x40}}),
            new Addresses(3, 0x802, 0x808, 0x3696, 0x5de, new int[][]{{0x186, 2}, {0x5de, 8}, {0x64e, 4}, {0x50f4, 0x800}, {0x50b4, 0x40}, {0xe018, 0x40}}),
            new Addresses(5, 0x91a, 0x920, 0x3a76, 0x6f6, new int[][]{{0x29a, 2}, {0x6f6, 8}, {0x766, 4}, {0x555a, 0x680}, {0x551a, 0x40}, {0xd91e, 0x40}}),
            new Addresses(7, 0x910, 0x916, 0x3920, 0x6ec, new int[][]{{0x29a, 2}, {0x6ec, 8}, {0x75c, 4}, {0x538e, 0x680}, {0x534e, 0x40}, {0xda98, 0x40}}),
    };

    final int level;
    final Kind kind;
    /** vaisseau (AUTO, KEYS), graine du pilote (RANDOM), trame du tir (DEMO, −1 : aucun) */
    final int param;
    final boolean invincible, arcade;

    private LevelScenario(String name, int level, Kind kind, int param, boolean invincible, boolean arcade, int maxFrames) {
        super(name, maxFrames);
        this.level = level;
        this.kind = kind;
        this.param = param;
        this.invincible = invincible;
        this.arcade = arcade;
    }

    static List<LevelScenario> all() {
        List<LevelScenario> l = new ArrayList<>();
        l.add(new LevelScenario("niveau1-vaisseau1-invincible", 1, Kind.AUTO, 1, true, false, 32000));
        l.add(new LevelScenario("niveau1-vaisseau1", 1, Kind.AUTO, 1, false, false, 32000));
        l.add(new LevelScenario("niveau1-vaisseau2", 1, Kind.AUTO, 2, false, false, 32000));
        l.add(new LevelScenario("niveau1-touches", 1, Kind.KEYS, 1, true, false, 32000));
        l.add(new LevelScenario("niveau1-vaisseau3-invincible", 1, Kind.AUTO, 3, true, false, 32000));
        l.add(new LevelScenario("niveau1-vaisseau3-arcade", 1, Kind.AUTO, 3, true, true, 32000));
        for (int n = 2; n <= 5; n++)
            for (int craft = 0; craft < 3; craft++)
                l.add(new LevelScenario("niveau" + n + "-vaisseau" + craft + "-invincible", n, Kind.AUTO, craft, true, false, n == 4 ? 36000 : n == 5 ? 17000 : 32000));
        for (int n = 1; n <= 5; n++) {
            for (int seed = 0; seed < 6; seed++)
                l.add(new LevelScenario("niveau" + n + "-hasard" + seed, n, Kind.RANDOM, seed, false, false, 12000));
            // démo du niveau 5 : l'original attend sans fin au « GET READY », rien à comparer
            if (n < 5) l.add(new LevelScenario("niveau" + n + "-demo", n, Kind.DEMO, -1, false, false, 25000));
        }
        l.add(new LevelScenario("niveau1-demo-tir", 1, Kind.DEMO, 700, false, false, 25000));
        l.add(new LevelScenario("niveau3-demo-tir", 3, Kind.DEMO, 2500, false, false, 25000));
        return l;
    }

    /** La démo d'un niveau, lancée comme par le menu après 1000 trames d'attente. */
    static Machine demo(ProjectXData data, int level) {
        byte[] low = Hiscores.lowMemory(data);
        Mem m = new Mem(low);
        m.l(Campaign.MENU_BLOCK, 1);
        m.l(Campaign.MENU_BLOCK + 4, 1);
        m.l(Campaign.MENU_BLOCK + 0x2c, -1);
        Campaign c = Campaign.fromMenu(data, low);
        c.skipTo(LEVELS[level].stage);
        return c.startStage();
    }

    Addresses addresses() {
        return LEVELS[level];
    }

    @Override
    Machine start(ProjectXData data) {
        if (kind == Kind.RANDOM) return RandomPilot.start(data, level, param);
        if (kind == Kind.DEMO) return demo(data, level);
        Campaign c = new Campaign(data, 1, param, param, 1, true, arcade);
        c.skipTo(addresses().stage);
        Machine g = c.startStage();
        if (invincible) g.setInvincible(true);
        return g;
    }

    @Override
    Engine engine(Machine g, Trace ref) {
        LevelRunner r = LevelRunner.forStage(g, level);
        // niveau 1 : graine posée au démarrage ; les autres : à la trame où l'original l'avait tirée
        r.seedOverride(level == 1 && ref.seed != null ? () -> System.arraycopy(ref.seed, 0, g.bus.ram, seedAddress(g), 8) : () -> { });
        return new Engine() {
            @Override
            public void frame() {
                r.frame();
            }

            @Override
            public boolean atRest() {
                return r.atRest();
            }
        };
    }

    @Override
    IntConsumer pilot(Machine g) {
        AmigaBus b = g.bus;
        return switch (kind) {
            case DEMO -> f -> b.fire = param >= 0 && f >= param && f < param + 4;
            case RANDOM -> new RandomPilot(g, level, param);
            default -> {
                AutoPilot p = new AutoPilot(g, addresses().player);
                yield f -> {
                    p.drive(f);
                    if (kind == Kind.KEYS) rareKeys(b, f);
                };
            }
        };
    }

    /**
     * Touches rares : pause (P) relâchée par le tir après 90 trames, pause aussitôt finie (tir tenu),
     * S, TAB, A, F1, F10.
     */
    private static void rareKeys(AmigaBus b, int f) {
        int[][] keys = {{1010, 0x19}, {1500, 0x19}, {2000, 0x21}, {2300, 0x21}, {2600, 0x42}, {2900, 0x42},
                {3200, 0x20}, {3500, 0x20}, {3800, 0x50}, {4100, 0x59}};
        for (int[] k : keys) {
            if (f == k[0]) b.keyDown(k[1]);
            if (f == k[0] + 4) b.keyUp(k[1]);
        }
        if (f >= 1008 && f < 1100) b.fire = false;
        if (f >= 1100 && f < 1104) b.fire = true;
        if (f >= 1496 && f < 1530) b.fire = true;
    }

    @Override
    int[][] watch(Machine g) {
        int[][] w = addresses().watch;
        int[][] r = new int[w.length][];
        for (int i = 0; i < w.length; i++) r[i] = new int[]{g.base[0] + w[i][0], w[i][1]};
        return r;
    }

    @Override
    int seedAddress(Machine g) {
        return g.base[0] + addresses().seed;
    }

    @Override
    int exitCode(Machine g) {
        return g.d[7] & 0xff;
    }
}
