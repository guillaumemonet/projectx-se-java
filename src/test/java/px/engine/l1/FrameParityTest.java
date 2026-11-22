package px.engine.l1;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.oracle.Probe;
import px.oracle.RoutineOracle;
import px.tools.Coverage;

/**
 * Une trame du niveau 1, système par système : chaque appel de la boucle principale (25 Hz), de
 * l'interruption Copper et du VBL est rejoué en Java et comparé octet par octet. Le bilan donne, par
 * routine, le nombre d'appels identiques et ceux qui restent à traduire.
 */
public class FrameParityTest {

    /** points d'appel (hunk, adresse du jsr/bsr, adresse suivante) */
    static final int[][] SITES = {
        // boucle principale
        {0, 0x93e, 0x944}, {0, 0x944, 0x94a}, {0, 0x94a, 0x950}, {0, 0x950, 0x956}, {0, 0x956, 0x95a},
        {0, 0x95a, 0x960}, {0, 0x960, 0x964}, {0, 0x964, 0x968}, {0, 0x968, 0x96c}, {0, 0x96c, 0x972},
        {0, 0x972, 0x976}, {0, 0x976, 0x97a}, {0, 0x97a, 0x97e}, {0, 0x97e, 0x982},
        {0, 0xad0, 0xad4},                                            // touche Espace : amélioration
        // interruption Copper
        {2, 0x23e, 0x244}, {2, 0x244, 0x24a}, {2, 0x252, 0x258}, {2, 0x258, 0x25e}, {2, 0x25e, 0x264},
        {2, 0x264, 0x26a}, {2, 0x272, 0x278}, {2, 0x278, 0x27e},
        // VBL
        {2, 0x1aa, 0x1b0}, {2, 0x1ba, 0x1c0}, {2, 0x1c0, 0x1c6}, {2, 0x1c6, 0x1cc}, {2, 0x1cc, 0x1d2},
        {2, 0x1d2, 0x1d8}, {2, 0x1d8, 0x1de}, {2, 0x1de, 0x1e4}, {2, 0x1e4, 0x1ea}, {2, 0x1ea, 0x1f0},
        {2, 0x1f0, 0x1f6}, {2, 0x21c, 0x21e}, {2, 0x21e, 0x224}, {2, 0x224, 0x22a},
    };

    /** améliorations activées tour à tour par le pilote (curseur de la barre, puis Espace) */
    static final int[] UPGRADES = {1, 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 5, 6, 7, 8, 4};

    /** parties : vaisseau, améliorations activées tour à tour (vide = toutes) */
    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}, améliorations {1}")
    @org.junit.jupiter.params.provider.CsvSource({"0, ''", "1, ''", "2, ''", "0, 3 manuel", "2, 3 2 manuel", "1, 1 2 mortel"})
    void level1FrameSystemsWriteExactlyWhatTheOriginalWrites(int craft, String upgrades) throws Exception {
        boolean manual = upgrades != null && upgrades.contains("manuel");     // tir manuel : PLASMA chargé possible
        boolean mortal = upgrades != null && upgrades.contains("mortel");     // le vaisseau peut être détruit
        String list = upgrades == null ? "" : upgrades.replace("manuel", "").replace("mortel", "").trim();
        int[] cursor = list.isEmpty() ? UPGRADES : java.util.Arrays.stream(list.split(" ")).mapToInt(Integer::parseInt).toArray();
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new Campaign(data, 1, craft, craft, 1, !manual).startStage();
        if (!mortal) g.setInvincible(true);
        Probe o = new Probe(g);
        Level1[] l1 = new Level1[1];
        java.util.Map<String, Integer> reasons = new java.util.TreeMap<>();
        List<RoutineOracle.Site> sites = new ArrayList<>();
        for (int[] s : SITES) {
            int call = o.at(s[0], s[1]);
            sites.add(new RoutineOracle.Site("", call, o.at(s[0], s[2]), () -> target(g, call), () -> g.cpu.d[1],
                    (mem, target, arg) -> {
                        if (l1[0] == null) l1[0] = new Level1(mem, g.base);
                        l1[0].entryD1 = arg;
                        boolean ok = l1[0].system(target);
                        if (!ok) reasons.merge(l1[0].untranslated, 1, Integer::sum);
                        return ok;
                    }));
        }
        RoutineOracle oracle = new RoutineOracle(g, sites, true);
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer(g, cursor);
        int frames = Integer.getInteger("px.parityFrames", 32000);
        for (int f = 0; f < frames && !g.finished && oracle.mismatch == null; f++) {
            oracle.frame = f;
            pilot.drive(g.bus, f);
            g.runFrame();
        }
        StringBuilder done = new StringBuilder(), todo = new StringBuilder();
        for (var e : oracle.stats.entrySet()) {
            if (e.getValue().compared > 0) done.append(' ').append(e.getKey()).append('=').append(e.getValue().compared);
            if (e.getValue().skipped > 0) todo.append(' ').append(e.getKey()).append('=').append(e.getValue().skipped);
        }
        System.out.println("[parité] vaisseau " + craft + ", " + g.frame + " trames");
        System.out.println("[parité] trame : identiques :" + done);
        System.out.println("[parité] trame : à traduire :" + todo);
        System.out.println("[parité] trame : branches : " + reasons);
        assertNull(oracle.mismatch);
    }

    /** Cible d'un jsr/bsr au moment de l'appel. */
    public static int target(OriginalLevel g, int pc) {
        int op = g.bus.read16(pc);
        if (op == 0x4eb9) return g.bus.read32(pc + 2);
        if (op == 0x4e90) return g.cpu.a[0];
        if ((op & 0xff00) == 0x6100) {
            int d = (byte) op;
            return d == 0 ? pc + 2 + (short) g.bus.read16(pc + 2) : pc + 2 + d;
        }
        throw new IllegalStateException(String.format("appel inconnu en $%x : %04x", pc, op));
    }
}
