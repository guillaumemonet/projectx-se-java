package px.engine.l4;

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
 * Une trame du niveau 4, système par système : chaque appel de la boucle principale, de
 * l'interruption Copper et du VBL est rejoué en Java ({@link Level4}) et comparé octet par octet.
 * Le bilan donne, par routine, le nombre d'appels identiques et ceux qui restent à traduire.
 *
 * <p>{@link Level4} est engendré depuis {@code Level3} par {@code tools/portage/regen4.sh}.
 */
class FrameParityTest {

    /** points d'appel (hunk, adresse du jsr/bsr, adresse suivante) */
    static final int[][] SITES = {
        // boucle principale
        {0, 0x930, 0x936}, {0, 0x936, 0x93c}, {0, 0x93c, 0x942}, {0, 0x942, 0x948}, {0, 0x948, 0x94c}, {0, 0x94c, 0x952}, {0, 0x952, 0x956}, {0, 0x956, 0x95a}, {0, 0x95a, 0x95e}, {0, 0x95e, 0x964}, {0, 0x964, 0x968}, {0, 0x968, 0x96c}, {0, 0x96c, 0x970}, {0, 0x970, 0x976}, {0, 0x976, 0x97c}, {0, 0x97c, 0x980}, {0, 0x980, 0x984}, {0, 0x984, 0x988}, {0, 0x988, 0x98c},
        {0, 0xada, 0xade},                                            // touche Espace : amélioration
        // interruption Copper
        {2, 0x278, 0x27e}, {2, 0x286, 0x28c}, {2, 0x28c, 0x292}, {2, 0x292, 0x298}, {2, 0x298, 0x29e}, {2, 0x2a6, 0x2ac}, {2, 0x2ac, 0x2b2},
        // VBL
        {2, 0x1aa, 0x1b0}, {2, 0x1f4, 0x1fa}, {2, 0x1fa, 0x200}, {2, 0x200, 0x206}, {2, 0x206, 0x20c}, {2, 0x20c, 0x212}, {2, 0x212, 0x218}, {2, 0x218, 0x21e}, {2, 0x21e, 0x224}, {2, 0x224, 0x22a}, {2, 0x22a, 0x230}, {2, 0x256, 0x258}, {2, 0x258, 0x25e}, {2, 0x25e, 0x264},
    };

    static final int[] UPGRADES = {1, 2, 3, 4, 5, 6, 7, 8, 9, 2, 3, 5, 6, 7, 8, 4};

    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}")
    @org.junit.jupiter.params.provider.CsvSource({"0", "1", "2"})
    void level4FrameSystemsWriteExactlyWhatTheOriginalWrites(int craft) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        assumeTrue(Boolean.getBoolean("px.niveau4"), "portage du niveau 4 en cours : -Dpx.niveau4=true");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, craft, craft, 1, true);
        c.skipTo(5);
        OriginalLevel g = c.startStage();
        g.setInvincible(!Boolean.getBoolean("px.mortel"));                 // -Dpx.mortel=true : avec les morts
        Probe o = new Probe(g);
        Level4[] l4 = new Level4[1];
        int[] a5 = new int[1];                                            // a5 à l'entrée (codes d'apparition)
        java.util.Map<String, Integer> reasons = new java.util.TreeMap<>();
        List<RoutineOracle.Site> sites = new ArrayList<>();
        for (int[] s : SITES) {
            int call = o.at(s[0], s[1]);
            sites.add(new RoutineOracle.Site("", call, o.at(s[0], s[2]),
                    () -> px.engine.l1.FrameParityTest.target(g, call), () -> { a5[0] = g.cpu.a[5]; return g.cpu.d[1]; },
                    (mem, target, arg) -> {
                        if (l4[0] == null) l4[0] = new Level4(mem, g.base);
                        l4[0].entryD1 = arg;
                        l4[0].entryA5 = a5[0];
                        boolean ok = l4[0].system(target);
                        if (!ok) reasons.merge(l4[0].untranslated, 1, Integer::sum);
                        return ok;
                    }));
        }
        RoutineOracle oracle = new RoutineOracle(g, sites, true);
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer(g, UPGRADES).player(0x6f6);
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
        System.out.println("[parité n4] vaisseau " + craft + ", " + g.frame + " trames");
        System.out.println("[parité n4] identiques :" + done);
        System.out.println("[parité n4] à traduire :" + todo);
        System.out.println("[parité n4] branches : " + reasons);
        System.out.println("[parité n4] différence : " + oracle.mismatch);
        assertNull(oracle.mismatch);
    }
}
