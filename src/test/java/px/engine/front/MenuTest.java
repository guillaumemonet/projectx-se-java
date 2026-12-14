package px.engine.front;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.engine.Mem;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Titre et menu : Java identique au 68000 à chaque trame, appelé comme par le chargeur. Script de commandes
 * « trame:actions[/durée] » séparées par des virgules (u d l r = manette, F = tir, E = Échap), tenues
 * 4 trames par défaut ; bloc du menu éventuellement modifié (« décalage=valeur » en hexadécimal, séparés
 * par des « ; »).
 */
class MenuTest {

    private static final int BLOCK = Campaign.MENU_BLOCK, KEY_BYTE = 0x1187;
    private static final int LOAD = 0x3254, SAVE = 0x3294, UNUSED = 0x31f4;

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
            // tir sur le titre, START GAME (curseur déjà dessus)
            "titre puis START | | 200:F,600:F | 1500",
            // joueurs 1 → 2 → 1 → 2 ; niveau de départ : butée basse, 3 vers le bas dont un en butée haute, 1 vers le haut
            "joueurs et niveau | 50=3 | 200:F,500:u,530:u,560:u,600:F,660:F,720:F,780:d,820:F,880:u,920:d,960:d,1000:d,1040:d,1080:u,1120:F,1180:d,1220:d,1260:F | 2000",
            // options : tir auto ×2, SAVE annulé (Échap) puis fait, LOAD annulé puis fait, arcade ×2, sortie ; options rouvertes
            "options | | 200:F,500:u,540:F,620:u,660:F,720:F,780:u,820:F,880:E,940:F,1000:F,1060:u,1100:F,1160:E,1220:F,1280:F,1340:u,1380:F,1440:F,1500:d,1530:d,1560:d,1590:d,1640:F,1720:u,1760:F,1840:F,1920:F | 2600",
            // deux joueurs : vaisseau du joueur 2 (gauche et droite en butée), puis du joueur 1 (haut / bas)
            "deux joueurs, vaisseaux | 0=2 | 200:F,500:u,540:F,620:u,650:u,680:u,710:u,740:u,780:F,860:d,900:F,1000:l,1100:r,1200:r,1300:F,1400:F,1460:d,1500:u,1540:F,1640:r,1740:F,1840:d,1870:d,1900:d,1930:d,1960:d,2000:F,2100:F | 2800",
            // menu laissé 1000 trames : retour au générique, tir, START
            "menu abandonné | | 200:F,1800:F,2000:F | 2700",
            // tir pendant le générique
            "générique interrompu | | 700:F,1000:F | 1700",
            // titre, générique, table des meilleurs scores, titre, générique de nouveau ; tir, START
            "attente longue | | 3400:F,3700:F | 4400",
    })
    void menu(String name, String block, String script, int frames) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData d = ProjectXData.load(AdfDownload.defaultDir());
        String b = block == null ? "" : block;
        OriginalLevel ref = program(d, b), jav = program(d, b);
        ref.cpu.tracer = pc -> loaderCall(ref, pc);
        Menu.Loader loader = new Menu.Loader() {
            @Override
            public void load(Mem m, int table) {
                loadTable(m, table);
            }

            @Override
            public void save(Mem m, int table) {
            }
        };
        FrontParity.Result r = FrontParity.run(ref, jav, (m, h0) -> new Menu(m, h0, loader).registers(jav.cpu.d, jav.cpu.a),
                frames, (g, f) -> drive(g, script, f));
        IntroTest.report(name, r);
    }

    /** LOAD HISCORE de test : la table relue de la « disquette » diffère de celle en mémoire (premier score) */
    private static void loadTable(Mem m, int table) {
        m.l(table, m.l(table) + 0x1000);
    }

    /** côté 68000 : appels au chargeur interceptés (d0 = 0, rts), même effet que le rappel Java */
    private static void loaderCall(OriginalLevel g, int pc) {
        if (pc != LOAD && pc != SAVE && pc != UNUSED) return;
        if (pc == UNUSED) throw new IllegalStateException("appel du chargeur $31f4 inattendu");
        if (pc == LOAD) loadTable(ProgramRunner.memory(g), g.bus.read32(BLOCK + 8));
        g.cpu.d[0] = 0;
        g.cpu.pc = g.cpu.pop32();
    }

    static OriginalLevel program(ProjectXData data, String blockPart) {
        byte[] low = new byte[OriginalLevel.LOW_MEMORY];
        byte[] loader = data.loaderImage();
        System.arraycopy(loader, 0, low, 0, Math.min(loader.length, low.length));
        for (int k : new int[]{0x14, 0x18, 0x20}) java.util.Arrays.fill(low, BLOCK + k, BLOCK + k + 4, (byte) 0);
        for (String s : blockPart.split(";")) {
            if (s.isBlank()) continue;
            String[] p = s.split("=");
            int off = Integer.parseInt(p[0].trim(), 16), v = (int) Long.parseLong(p[1].trim(), 16);
            for (int i = 0; i < 4; i++) low[BLOCK + off + i] = (byte) (v >>> (24 - 8 * i));
        }
        low[KEY_BYTE] = 0;
        OriginalLevel g = new OriginalLevel(new HunkExe(data.menuExe.data()), low);
        g.blankDisplay();
        g.bus.write16(0x1fff00, 0x4e73);           // VBL du chargeur : simple rte
        g.bus.write32(0x6c, 0x1fff00);
        g.bus.write16(0xdff09a, 0xc020);           // le chargeur a déjà ouvert l'interruption VBL
        g.cpu.a[0] = BLOCK;
        g.bus.beamOrigin = 0;                      // faisceau calé sur la VBL (ligne 0), comme le matériel
        return g;
    }

    static void drive(OriginalLevel g, String script, int f) {
        g.bus.up = g.bus.down = g.bus.left = g.bus.right = g.bus.fire = false;
        g.bus.ram[KEY_BYTE] = 0;
        for (String s : script.split(",")) {
            if (s.isBlank()) continue;
            String[] p = s.split(":");
            int at = Integer.parseInt(p[0].trim());
            String act = p[1].trim();
            int hold = 4;
            if (act.contains("/")) {
                hold = Integer.parseInt(act.substring(act.indexOf('/') + 1));
                act = act.substring(0, act.indexOf('/'));
            }
            if (f < at || f >= at + hold) continue;
            for (char c : act.toCharArray()) switch (c) {
                case 'u' -> g.bus.up = true;
                case 'd' -> g.bus.down = true;
                case 'l' -> g.bus.left = true;
                case 'r' -> g.bus.right = true;
                case 'F' -> g.bus.fire = true;
                case 'E' -> g.bus.ram[KEY_BYTE] = 0x45;
                default -> { }
            }
        }
    }
}
