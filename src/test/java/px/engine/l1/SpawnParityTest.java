package px.engine.l1;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.oracle.Probe;
import px.oracle.RoutineOracle;
import px.tools.Coverage;

/**
 * Colonne de carte et apparitions (niveau 1) : chaque appel de {@code h0_5e82} par l'interruption
 * Copper ({@code h2_278}) — cases recopiées dans les écrans, répartiteur, création des ennemis avec
 * leurs routines d'initialisation — est rejoué en Java et comparé octet par octet.
 */
class SpawnParityTest {

    @Test
    void level1MapColumnsAndSpawnsWriteExactlyWhatTheOriginalWrites() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new Campaign(data, 1, 0, 0, 1).startStage();
        g.setInvincible(true);
        Probe o = new Probe(g);
        Level1[] l1 = new Level1[1];
        java.util.Map<String, Integer> reasons = new java.util.TreeMap<>();
        RoutineOracle oracle = new RoutineOracle(g, o.at(2, 0x278), o.at(2, 0x27e), x -> o.at(0, 0x5e82), x -> 0,
                (mem, target, arg) -> {
                    if (l1[0] == null) l1[0] = new Level1(mem, g.base);
                    boolean ok = l1[0].column();
                    if (!ok) reasons.merge(l1[0].untranslated, 1, Integer::sum);
                    return ok;
                });
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer();
        int frames = Integer.getInteger("px.parityFrames", 32000);
        for (int f = 0; f < frames && !g.finished && oracle.mismatch == null; f++) {
            oracle.frame = f;
            pilot.drive(g.bus, f);
            g.runFrame();
        }
        var s = oracle.stats.values().iterator().next();
        System.out.println("[parité] colonnes et apparitions : " + s.compared + " appels identiques, " + s.skipped
                + " non traduits : " + reasons);
        assertNull(oracle.mismatch);
    }
}
