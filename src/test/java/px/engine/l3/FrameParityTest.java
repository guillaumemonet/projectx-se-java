package px.engine.l3;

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
 * Une trame du niveau 3, système par système : chaque appel de la boucle principale, de
 * l'interruption Copper et du VBL est rejoué en Java ({@link Level3}) et comparé octet par octet.
 * Le bilan donne, par routine, le nombre d'appels identiques et ceux qui restent à traduire.
 *
 * <p>{@link Level3} est engendré depuis {@code Level2} par {@code tools/portage/regen3.sh} ; tant que le
 * portage n'est pas fini, le test ne tourne qu'avec {@code -Dpx.niveau3=true}.
 */
class FrameParityTest {

    /** points d'appel (hunk, adresse du jsr/bsr, adresse suivante) */
    static final int[][] SITES = {
        // boucle principale
        {0, 0x818, 0x81e}, {0, 0x81e, 0x824}, {0, 0x824, 0x82a}, {0, 0x82a, 0x830}, {0, 0x830, 0x834}, {0, 0x834, 0x83a}, {0, 0x83a, 0x83e}, {0, 0x83e, 0x842}, {0, 0x842, 0x846}, {0, 0x846, 0x84c}, {0, 0x84c, 0x850}, {0, 0x850, 0x854}, {0, 0x854, 0x858}, {0, 0x858, 0x85e}, {0, 0x85e, 0x864}, {0, 0x864, 0x86a}, {0, 0x86a, 0x86e}, {0, 0x86e, 0x872},
        {0, 0x9c0, 0x9c4},                                            // touche Espace : amélioration
        // interruption Copper
        {2, 0x23e, 0x244}, {2, 0x24c, 0x252}, {2, 0x252, 0x258}, {2, 0x258, 0x25e}, {2, 0x25e, 0x264},
        {2, 0x26c, 0x272}, {2, 0x272, 0x278},
        // VBL
        {2, 0x1aa, 0x1b0}, {2, 0x1ba, 0x1c0}, {2, 0x1c0, 0x1c6}, {2, 0x1c6, 0x1cc}, {2, 0x1cc, 0x1d2},
        {2, 0x1d2, 0x1d8}, {2, 0x1d8, 0x1de}, {2, 0x1de, 0x1e4}, {2, 0x1e4, 0x1ea}, {2, 0x1ea, 0x1f0},
        {2, 0x1f0, 0x1f6}, {2, 0x21c, 0x21e}, {2, 0x21e, 0x224}, {2, 0x224, 0x22a},
    };

    static final int[] UPGRADES = {1, 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 5, 6, 7, 8, 4};

    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}")
    @org.junit.jupiter.params.provider.CsvSource({"0", "1", "2"})
    void level3FrameSystemsWriteExactlyWhatTheOriginalWrites(int craft) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        assumeTrue(Boolean.getBoolean("px.niveau3"), "portage du niveau 3 en cours : -Dpx.niveau3=true");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, craft, craft, 1, true);
        c.skipTo(3);
        OriginalLevel g = c.startStage();
        g.setInvincible(!Boolean.getBoolean("px.mortel"));                 // -Dpx.mortel=true : avec les morts
        Probe o = new Probe(g);
        Level3[] l3 = new Level3[1];
        int[] a5 = new int[1];                                            // a5 à l'entrée (codes d'apparition)
        java.util.Map<String, Integer> reasons = new java.util.TreeMap<>();
        List<RoutineOracle.Site> sites = new ArrayList<>();
        for (int[] s : SITES) {
            int call = o.at(s[0], s[1]);
            sites.add(new RoutineOracle.Site("", call, o.at(s[0], s[2]),
                    () -> px.engine.l1.FrameParityTest.target(g, call), () -> { a5[0] = g.cpu.a[5]; return g.cpu.d[1]; },
                    (mem, target, arg) -> {
                        if (l3[0] == null) l3[0] = new Level3(mem, g.base);
                        l3[0].entryD1 = arg;
                        l3[0].entryA5 = a5[0];
                        boolean ok = l3[0].system(target);
                        if (!ok) reasons.merge(l3[0].untranslated, 1, Integer::sum);
                        return ok;
                    }));
        }
        RoutineOracle oracle = new RoutineOracle(g, sites, true);
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer(g, UPGRADES).player(0x5de);
        int frames = Integer.getInteger("px.parityFrames", 20000);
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
        System.out.println("[parité n3] vaisseau " + craft + ", " + g.frame + " trames");
        System.out.println("[parité n3] identiques :" + done);
        System.out.println("[parité n3] à traduire :" + todo);
        System.out.println("[parité n3] branches : " + reasons);
        System.out.println("[parité n3] différence : " + oracle.mismatch);
        assertNull(oracle.mismatch);
    }
}
