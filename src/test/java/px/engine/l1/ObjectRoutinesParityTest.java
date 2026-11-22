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
 * Routines des objets du niveau 1 (ennemis, tirs, explosions…) : chaque appel de la boucle des objets
 * ({@code h0_4da0 : jsr (a5)}, a0 = objet) est rejoué en Java sur la même mémoire et comparé octet
 * par octet. Les routines pas encore traduites sont comptées à part.
 */
class ObjectRoutinesParityTest {

    @Test
    void level1ObjectRoutinesWriteExactlyWhatTheOriginalWrites() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new Campaign(data, 1, 0, 0, 1).startStage();
        g.setInvincible(true);
        Probe o = new Probe(g);
        Level1[] l1 = new Level1[1];
        java.util.Map<String, Integer> reasons = new java.util.TreeMap<>();
        RoutineOracle oracle = new RoutineOracle(g, o.at(0, 0x4da0), o.at(0, 0x4da2),
                x -> g.cpu.a[5], x -> g.cpu.a[0],
                (mem, target, obj) -> {
                    if (l1[0] == null) l1[0] = new Level1(mem, g.base);
                    boolean ok = l1[0].runObject(target, obj);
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
        int compared = 0, skipped = 0;
        StringBuilder todo = new StringBuilder();
        for (var e : oracle.stats.entrySet()) {
            compared += e.getValue().compared;
            skipped += e.getValue().skipped;
            if (e.getValue().compared > 0) System.out.printf("[parité] %s : %d appels identiques%n", e.getKey(), e.getValue().compared);
            else todo.append(' ').append(e.getKey()).append('(').append(e.getValue().skipped).append(')');
        }
        System.out.println("[parité] objets : " + compared + " appels comparés, " + skipped + " non traduits :" + todo);
        System.out.println("[parité] branches non traduites : " + reasons);
        assertNull(oracle.mismatch);
    }
}
