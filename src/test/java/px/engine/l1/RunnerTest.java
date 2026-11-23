package px.engine.l1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.tools.Coverage;

/**
 * Le niveau 1 joué par le moteur Java ({@link px.engine.LevelRunner}) à côté du 68000, mêmes commandes : à
 * chaque trame, l'état du jeu (défilement, vaisseau, score, objets) doit être le même.
 */
class RunnerTest {

    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}, invincible {1}, touches {2}, arcade {3}")
    @org.junit.jupiter.params.provider.CsvSource({"1, true, false, false", "1, false, false, false", "2, false, false, false",
            "1, true, true, false", "3, true, false, false", "3, true, false, true"})
    void level1PlayedInJavaMatchesTheOriginal(int craft, boolean invincible, boolean keys, boolean arcade) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel ref = new Campaign(data, 1, craft, craft, 1, true, arcade).startStage();
        OriginalLevel jav = new Campaign(data, 1, craft, craft, 1, true, arcade).startStage();
        if (invincible) {
            ref.setInvincible(true);
            jav.setInvincible(true);
        }
        px.engine.LevelRunner runner = px.engine.LevelRunner.forStage(jav, 1);
        int h0r = ref.base[0], h0j = jav.base[0];
        // la graine du hasard vient du faisceau (VHPOSR) : on reprend celle de l'original
        runner.seedOverride(() -> System.arraycopy(ref.bus.ram, h0r + 0x36ee, jav.bus.ram, h0j + 0x36ee, 8));
        Coverage.AutoPlayer p1 = new Coverage.AutoPlayer(ref, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        Coverage.AutoPlayer p2 = new Coverage.AutoPlayer(jav, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        int frames = Integer.getInteger("px.parityFrames", 32000);
        int[][] watch = {{0x2a4, 2}, {0x6f4, 8}, {0x764, 4}, {0x14d88, 4}, {0x502c, 0x580}, {0x4fec, 0x40}};
        String first = null;
        int compared = 0;
        int f = 0;
        for (; f < frames && !ref.finished && !jav.finished; f++) {
            p1.drive(ref.bus, f);
            p2.drive(jav.bus, f);
            if (keys) {
                rareKeys(ref.bus, f);
                rareKeys(jav.bus, f);
            }
            ref.runFrame();
            runner.frame();
            if (first == null && Boolean.getBoolean("px.dump") && f == Integer.getInteger("px.dumpFrame", 200)) {
                StringBuilder sb = new StringBuilder("[moteur] différences trame " + f + " (java " + runner.javaFrames + ") :");
                int n = 0;
                for (int a = 0; a < 0x60000 && n < 60; a++)
                    if (ref.bus.ram[h0r + a] != jav.bus.ram[h0j + a]) { sb.append(String.format(" %x:%02x/%02x", a, ref.bus.ram[h0r + a] & 0xff, jav.bus.ram[h0j + a] & 0xff)); n++; }
                System.out.println(sb);
            }
            if (f >= Integer.getInteger("px.debugFrom", -1) && f <= Integer.getInteger("px.debugTo", -1)) {
                StringBuilder sb = new StringBuilder("[moteur] trame " + f + " :");
                for (int a : new int[]{0x2a4, 0x2b0, 0x29c, 0x28c, 0x15962, 0x294, 0x298, 0x2a2})
                    sb.append(String.format(" %x=%04x/%04x", a, ref.bus.read16(h0r + a), jav.bus.read16(h0j + a)));
                sb.append(" pc=").append(Integer.toHexString(ref.cpu.pc - h0r));
                System.out.println(sb);
            }
            boolean refRest = ref.cpu.pc >= ref.base[0] + 0x928 && ref.cpu.pc <= ref.base[0] + 0x92e && !ref.cpu.supervisor;
            if (refRest != runner.atRest() && first == null) first = "trame " + f + " : au repos d'un côté seulement (original " + refRest + ")";
            if (first == null && refRest) {
            compared++;
                for (int[] w : watch) {
                    for (int k = 0; k < w[1]; k++) {
                        if (ref.bus.ram[h0r + w[0] + k] != jav.bus.ram[h0j + w[0] + k]) {
                            first = String.format("trame %d : h0_%x (+%d) original %02x, java %02x", f, w[0] + k, k,
                                    ref.bus.ram[h0r + w[0] + k] & 0xff, jav.bus.ram[h0j + w[0] + k] & 0xff);
                            break;
                        }
                    }
                    if (first != null) break;
                }
            }
        }
        System.out.println("[moteur] " + f + " trames ; " + runner.summary());
        System.out.println("[moteur] trames comparées (au repos) : " + compared + " ; première différence : " + first);
        if (ref.finished || jav.finished) {
            System.out.println("[moteur] sortie : original " + ref.finished + " d7=" + (ref.cpu.d[7] & 0xff)
                    + ", java " + jav.finished + " d7=" + (jav.cpu.d[7] & 0xff));
            if (first == null && (ref.finished != jav.finished || (ref.cpu.d[7] & 0xff) != (jav.cpu.d[7] & 0xff)))
                first = "trame " + f + " : sortie du niveau différente";
        }
        assertTrue(runner.javaFrames > f / 2, "le moteur Java doit jouer la plupart des trames");
        assertEquals(null, first);
    }

    /**
     * Touches rares : pause (P) relâchée par le tir après 90 trames, pause aussitôt finie (tir tenu),
     * S, TAB, A, F1, F10.
     */
    private static void rareKeys(px.game.AmigaBus b, int f) {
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
}
