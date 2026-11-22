package px.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import px.data.LevelData;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.oracle.Probe;
import px.tools.Coverage;

/**
 * Parité du défilement et de la lecture de la carte (niveau 1) : {@link Scroller} part de l'état du
 * jeu d'origine et doit donner, à chaque trame, le même défilement, les mêmes cases posées et les
 * mêmes codes d'apparition.
 */
class ScrollerParityTest {

    static final int MAP = 0x42504;

    @Test
    void level1ScrollsAndReadsTheMapExactlyLikeTheOriginal() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        LevelData level = data.level(1);
        Campaign c = new Campaign(data, 1, 0, 0, 1);
        OriginalLevel g = c.startStage();
        g.setInvincible(true);
        Probe o = new Probe(g);

        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer();
        int f = 0;
        for (; f < 300; f++) { pilot.drive(g.bus, f); g.runFrame(); }

        // la carte décodée par LevelData est bien celle que lit le code ($578 octets par rangée,
        // 20 mots nuls en tête)
        assertEquals(0x578, level.mapWidth * 2, "largeur de la carte");
        Scroller probe = new Scroller(level.map, level.mapWidth);
        for (int i = 0; i < level.map.length + Scroller.MAP_LEAD; i++)
            assertEquals(probe.word(i), g.bus.read16(o.at(0, MAP) + 2 * i), "mot de carte " + i);

        // ce que fait le code d'origine pendant la trame : cases posées, codes d'apparition
        int tilePc = o.at(0, 0x5f2a), spawnPc = o.at(0, 0x5fd6);
        List<Integer> tiles = new ArrayList<>(), spawns = new ArrayList<>();
        g.cpu.tracer = pc -> {
            if (pc == tilePc) tiles.add(g.cpu.d[1] & 0xffff);
            else if (pc == spawnPc) spawns.add((g.cpu.d[7] >> 2) & 0xffff);
        };
        Scroller j = new Scroller(level.map, level.mapWidth);
        sync(j, o);
        int checked = 0, drawn = 0, spawned = 0;
        for (; f < 8000 && !g.finished; f++) {
            pilot.drive(g.bus, f);
            boolean gate = o.h0(0x2bc) == 0 && o.h0(0x28c) != 0;   // interruption Copper, h2_24a / h2_26a
            boolean enabled = o.h0(0x29c) != 0;
            tiles.clear();
            spawns.clear();
            g.runFrame();
            String at = "trame " + f;
            if (gate) {
                j.scroll(enabled);
                j.column(enabled);
                assertEquals(j.lastTile < 0 ? List.of() : List.of(j.lastTile), tiles, at + " case posée");
                assertEquals(j.lastSpawn < 0 ? List.of() : List.of(j.lastSpawn), spawns, at + " code d'apparition");
                if (j.lastTile >= 0) drawn++;
                if (j.lastSpawn > 0) spawned++;
            } else {
                assertEquals(List.of(), tiles, at + " case posée hors défilement");
            }
            assertEquals(o.h0(0x2b0), j.phase, at + " phase");
            assertEquals(o.h0(0x2a4), j.scrollX, at + " défilement");
            assertEquals(o.h0(0x2a8), j.scrollAlt, at + " défilement bis");
            assertEquals(o.h0(0x60be), j.tick, at + " pas de colonne");
            assertEquals(o.l(0, 0x60ce), j.column * 2, at + " colonne");
            assertEquals(o.h0(0x2ac), j.drawX, at + " x de la case");
            assertEquals(o.h0(0x2ae), j.drawY, at + " y de la case");
            assertEquals(o.w(2, 0x23aac), j.fine, at + " BPLCON1");
            int t = Math.min(j.tick, Scroller.ROWS);
            if (j.tick < Scroller.TICKS_PER_COLUMN) {
                assertEquals(t * 0x578, o.l(0, 0x60ca), at + " rangée lue");
                assertEquals(t * 0x2e0, o.l(0, 0x60c6), at + " rangée écrite");
            }
            checked++;
        }
        System.out.println("[parité] défilement identique sur " + checked + " trames, " + drawn
                + " cases posées, " + spawned + " codes d'apparition");
    }

    /** Départ du niveau : {@code h0_603e} (800 pas d'avance) depuis la position {@code h0_770}. */
    @Test
    void level1StartFillsTheScreenLikeTheOriginal() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        LevelData level = data.level(1);
        OriginalLevel g = new Campaign(data, 1, 0, 0, 1).startStage();
        Probe o = new Probe(g);
        int entry = o.at(0, 0x603e), after = o.at(0, 0xaf9c);
        int[] start = {-1};
        short[] snap = new short[6];
        int[] col = new int[2];
        List<Integer> spawns = new ArrayList<>();
        int spawnPc = o.at(0, 0x5fd6);
        g.cpu.tracer = pc -> {
            if (pc == entry) start[0] = g.cpu.d[0];
            else if (pc == spawnPc && start[0] >= 0 && col[0] == 0) spawns.add((g.cpu.d[7] >> 2) & 0xffff);
            else if (pc == after && start[0] >= 0 && col[0] == 0) {
                snap[0] = o.h0(0x2b0); snap[1] = o.h0(0x2a4); snap[2] = o.h0(0x2a8);
                snap[3] = o.h0(0x60be); snap[4] = o.h0(0x2ac); snap[5] = o.h0(0x2ae);
                col[0] = o.l(0, 0x60ce) / 2;
                col[1] = (o.l(0, 0x60c2) - o.at(0, MAP)) / 2;
            }
        };
        for (int f = 0; f < 3000 && col[0] == 0; f++) g.runFrame();
        assertEquals(true, start[0] >= 0, "h0_603e jamais appelé");
        Scroller j = new Scroller(level.map, level.mapWidth);
        List<Integer> js = new ArrayList<>();
        boolean spawning = !spawns.isEmpty();
        j.init(start[0], spawning ? js::add : null);
        assertEquals(snap[0], j.phase, "phase");
        assertEquals(snap[1], j.scrollX, "défilement");
        assertEquals(snap[2], j.scrollAlt, "défilement bis");
        assertEquals(snap[3], j.tick, "pas de colonne");
        assertEquals(snap[4], j.drawX, "x de la case");
        assertEquals(snap[5], j.drawY, "y de la case");
        assertEquals(col[0], j.column, "colonne");
        assertEquals(col[1], j.mapStart, "début de carte");
        assertEquals(spawns, js, "codes d'apparition du départ");
        System.out.println("[parité] départ du niveau identique (position " + start[0] + ", " + spawns.size() + " codes)");
    }

    static void sync(Scroller j, Probe o) {
        j.phase = o.h0(0x2b0);
        j.scrollX = o.h0(0x2a4);
        j.scrollAlt = o.h0(0x2a8);
        j.tick = o.h0(0x60be);
        j.column = o.l(0, 0x60ce) / 2;
        j.mapStart = (o.l(0, 0x60c2) - o.at(0, MAP)) / 2;
        j.drawX = o.h0(0x2ac);
        j.drawY = o.h0(0x2ae);
        j.fine = o.w(2, 0x23aac);
    }
}
