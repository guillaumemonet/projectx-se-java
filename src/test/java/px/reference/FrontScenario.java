package px.reference;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import px.data.ProjectXData;
import px.disk.HunkExe;
import px.engine.Mem;
import px.engine.front.BeamProgram;
import px.engine.front.Ending;
import px.engine.front.LevelIntro;
import px.engine.front.Menu;
import px.engine.front.ProgramRunner;
import px.engine.front.Team17Logo;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.Machine;

/**
 * Un programme du front-end (logo, intros, menu, meilleurs scores, fin) : à chaque trame, toute la mémoire
 * (sauf la pile du 68000) et tous les registres des puces sont comparés.
 */
final class FrontScenario extends Scenario {

    /** pile du 68000 (adresses de retour, registres sauvés) : hors comparaison */
    private static final int STACK_FROM = 0x1f7ff0, STACK_TO = 0x200000;
    private static final int KEY_BYTE = 0x1187, BLOCK = Campaign.MENU_BLOCK;

    interface Start {
        Machine start(ProjectXData d) throws Exception;
    }

    interface Input {
        void drive(Machine g, int f);
    }

    private final Start start;
    private final java.util.function.Function<Machine, BiFunction<Mem, Integer, BeamProgram>> program;
    private final Input input;

    private FrontScenario(String name, int maxFrames, Start start,
                          java.util.function.Function<Machine, BiFunction<Mem, Integer, BeamProgram>> program, Input input) {
        super(name, maxFrames);
        this.start = start;
        this.program = program;
        this.input = input;
    }

    static List<FrontScenario> all() {
        List<FrontScenario> l = new ArrayList<>();
        for (int at : new int[]{-1, 150, 60})
            l.add(new FrontScenario("logo-tir" + at, 2000, d -> new Machine(new HunkExe(d.team17Exe.data())), g -> Team17Logo::new, fireAt(at)));
        for (int n = 1; n <= 5; n++) {
            int level = n;
            l.add(new FrontScenario("intro" + n, 1000, d -> new Machine(new HunkExe(d.levelFiles(level).intro().data())), g -> LevelIntro::new, fireAt(-1)));
        }
        for (int at : new int[]{100, 40, 400})
            l.add(new FrontScenario("fin-tir" + at, 3000, FrontScenario::ending, g -> Ending::new, fireAt(at)));
        // affichage seul, saisie par un joueur ou deux (lettres, Retour arrière, Entrée ou tir), score hors table
        l.add(scores("scores-affichage", 0, 0, 0, 0, ""));
        l.add(scores("scores-saisie", 999999, 0, 1, 0, "PX"));
        l.add(scores("scores-retour-arriere", 123450, 0, 2, 0, "<"));
        l.add(scores("scores-hors-table", 50, 0, 0, 0, ""));
        l.add(scores("scores-deux-joueurs", 250000, 180000, 0, 2, "AB<C|DE"));
        l.add(scores("scores-joueur2", 0, 77000, 0, 1, "Z"));
        l.add(menu("menu-start", "", "200:F,600:F", 1500));
        // joueurs 1 → 2 → 1 → 2 ; niveau de départ : butée basse, 3 vers le bas dont un en butée haute, 1 vers le haut
        l.add(menu("menu-joueurs-niveau", "50=3", "200:F,500:u,530:u,560:u,600:F,660:F,720:F,780:d,820:F,880:u,920:d,960:d,1000:d,1040:d,1080:u,1120:F,1180:d,1220:d,1260:F", 2000));
        // options : tir auto ×2, SAVE annulé (Échap) puis fait, LOAD annulé puis fait, arcade ×2, sortie ; options rouvertes
        l.add(menu("menu-options", "", "200:F,500:u,540:F,620:u,660:F,720:F,780:u,820:F,880:E,940:F,1000:F,1060:u,1100:F,1160:E,1220:F,1280:F,1340:u,1380:F,1440:F,1500:d,1530:d,1560:d,1590:d,1640:F,1720:u,1760:F,1840:F,1920:F", 2600));
        // deux joueurs : vaisseau du joueur 2 (gauche et droite en butée), puis du joueur 1 (haut / bas)
        l.add(menu("menu-vaisseaux", "0=2", "200:F,500:u,540:F,620:u,650:u,680:u,710:u,740:u,780:F,860:d,900:F,1000:l,1100:r,1200:r,1300:F,1400:F,1460:d,1500:u,1540:F,1640:r,1740:F,1840:d,1870:d,1900:d,1930:d,1960:d,2000:F,2100:F", 2800));
        l.add(menu("menu-abandonne", "", "200:F,1800:F,2000:F", 2700));
        l.add(menu("menu-generique", "", "700:F,1000:F", 1700));
        // titre, générique, table des meilleurs scores, titre, générique de nouveau ; tir, START
        l.add(menu("menu-attente", "", "3400:F,3700:F", 4400));
        return l;
    }

    @Override
    Machine start(ProjectXData data) throws Exception {
        return start.start(data);
    }

    @Override
    Engine engine(Machine g, Trace ref) {
        ProgramRunner r = new ProgramRunner(g, program.apply(g));
        return new Engine() {
            @Override
            public void frame() {
                r.frame();
            }

            @Override
            public boolean atRest() {
                return true;
            }

            @Override
            public RuntimeException error() {
                return r.error();
            }
        };
    }

    @Override
    IntConsumer pilot(Machine g) {
        return f -> input.drive(g, f);
    }

    @Override
    int[][] watch(Machine g) {
        return new int[][]{{0, STACK_FROM}, {STACK_TO, AmigaBus.RAM_SIZE - STACK_TO}};
    }

    @Override
    boolean chips() {
        return true;
    }

    @Override
    int exitCode(Machine g) {
        return 0;
    }

    private static Input fireAt(int at) {
        return (g, f) -> g.bus.fire = at >= 0 && f >= at && f < at + 3;
    }

    private static Machine ending(ProjectXData d) {
        Campaign c = new Campaign(d, 1, 0, 0, 1, true);
        c.skipTo(8);
        return c.startStage();
    }

    // ------------------------------------------------------------------ meilleurs scores

    private static FrontScenario scores(String name, int s1, int s2, int c1, int c2, String typed) {
        return new FrontScenario(name, 8000, d -> {
            byte[] low = px.game.Hiscores.lowMemory(d);
            low[KEY_BYTE] = 0;
            Machine p = new Machine(new HunkExe(d.hiscoreProgram()), low);
            p.blankDisplay();
            p.bus.write16(p.addr(0, 0x168), 1);
            p.d[0] = s1;
            p.d[1] = s2;
            p.d[2] = c1;
            p.d[3] = c2;
            p.a[0] = px.game.Hiscores.ADDRESS;
            p.a[1] = KEY_BYTE;
            return p;
        }, g -> (m, h0) -> new px.engine.front.Hiscores(m, h0).registers(g.d, g.a), (g, f) -> keys(g, f, typed));
    }

    /** une touche toutes les 40 trames à partir de la trame 300 ; '<' = Retour arrière, '|' = Entrée ; tir à la fin */
    private static void keys(Machine g, int f, String typed) {
        int k = (f - 300) / 40;
        int code = 0;
        if (f >= 300 && (f - 300) % 40 == 0 && k < typed.length()) {
            char c = typed.charAt(k);
            code = c == '<' ? 0x41 : c == '|' ? 0x44 : 0x10 + "QWERTYUIOP".indexOf(c);
            if (c >= 'A' && c <= 'Z' && "QWERTYUIOP".indexOf(c) < 0) {
                int i;
                if ((i = "ASDFGHJKL".indexOf(c)) >= 0) code = 0x20 + i;
                else code = 0x31 + "ZXCVBNM".indexOf(c);
            }
        }
        g.bus.ram[KEY_BYTE] = (byte) code;
        int end = 300 + 40 * typed.length() + 60;
        g.bus.fire = !typed.isEmpty() && f >= end && f < end + 3;
    }

    // ------------------------------------------------------------------ menu

    /**
     * Menu appelé comme par le chargeur. Script « trame:actions » séparées par des virgules (u d l r =
     * manette, F = tir, E = Échap), tenues 4 trames ; {@code block} : mot long du bloc du menu modifié
     * (« décalage=valeur » en hexadécimal).
     */
    private static FrontScenario menu(String name, String block, String script, int frames) {
        Menu.Loader loader = new Menu.Loader() {
            @Override
            public void load(Mem m, int table) {
                loadTable(m, table);
            }

            @Override
            public void save(Mem m, int table) {
            }
        };
        return new FrontScenario(name, frames, d -> menuProgram(d, block),
                g -> (m, h0) -> new Menu(m, h0, loader).registers(g.d, g.a), (g, f) -> drive(g, script, f));
    }

    /** LOAD HISCORE de test : la table relue de la « disquette » diffère de celle en mémoire (premier score) */
    static void loadTable(Mem m, int table) {
        m.l(table, m.l(table) + 0x1000);
    }

    private static Machine menuProgram(ProjectXData data, String block) {
        byte[] low = new byte[Machine.LOW_MEMORY];
        byte[] loader = data.loaderImage();
        System.arraycopy(loader, 0, low, 0, Math.min(loader.length, low.length));
        Mem m = new Mem(low);
        for (int k : new int[]{0x14, 0x18, 0x20}) m.l(BLOCK + k, 0);
        if (!block.isEmpty()) {
            String[] p = block.split("=");
            m.l(BLOCK + Integer.parseInt(p[0], 16), (int) Long.parseLong(p[1], 16));
        }
        low[KEY_BYTE] = 0;
        Machine g = new Machine(new HunkExe(data.menuExe.data()), low);
        g.blankDisplay();
        g.bus.write32(0x6c, 0x1fff00);             // VBL du chargeur
        g.bus.write16(0xdff09a, 0xc020);           // le chargeur a déjà ouvert l'interruption VBL
        g.a[0] = BLOCK;
        return g;
    }

    private static void drive(Machine g, String script, int f) {
        AmigaBus b = g.bus;
        b.up = b.down = b.left = b.right = b.fire = false;
        b.ram[KEY_BYTE] = 0;
        for (String s : script.split(",")) {
            String[] p = s.split(":");
            int at = Integer.parseInt(p[0]);
            if (f < at || f >= at + 4) continue;
            switch (p[1]) {
                case "u" -> b.up = true;
                case "d" -> b.down = true;
                case "l" -> b.left = true;
                case "r" -> b.right = true;
                case "F" -> b.fire = true;
                case "E" -> b.ram[KEY_BYTE] = 0x45;
                default -> throw new IllegalArgumentException(s);
            }
        }
    }
}
