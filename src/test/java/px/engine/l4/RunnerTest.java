package px.engine.l4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.engine.LevelRunner;
import px.game.Campaign;
import px.game.OriginalLevel;
import px.tools.Coverage;

/**
 * Le niveau 4 joué par le moteur Java ({@link LevelRunner}) à côté du 68000, mêmes commandes : à chaque
 * trame au repos, l'état du jeu (défilement, vaisseau, score, objets) doit être le même.  Vaisseau invincible : après une
 * mort, la reprise (décompactage, défilement initial, fondu) dure en Java un nombre fixe de trames, alors
 * que sur le 68000 elle finit plus ou moins tôt dans la trame selon la charge des interruptions ; le
 * défilement peut alors partir avec une trame de décalage.
 */
class RunnerTest {

    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}, invincible {1}")
    @org.junit.jupiter.params.provider.CsvSource({"0, true", "1, true", "2, true"})
    void level4PlayedInJavaMatchesTheOriginal(int craft, boolean invincible) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel ref = stage4(data, craft), jav = stage4(data, craft);
        if (invincible) {
            ref.setInvincible(true);
            jav.setInvincible(true);
        }
        LevelRunner runner = LevelRunner.forStage(jav, 4);
        int h0r = ref.base[0], h0j = jav.base[0];
        // la graine du hasard vient du faisceau (VHPOSR) : on reprend celle de l'original dès qu'il l'a tirée
        // (le Java démarre plus vite ; il ne s'en sert qu'après l'arrivée du vaisseau)
        runner.seedOverride(() -> { });
        boolean seeded = false;
        Coverage.AutoPlayer p1 = new Coverage.AutoPlayer(ref, 1, 2, 3, 4, 5, 6, 7, 8, 9).player(0x6f6);
        Coverage.AutoPlayer p2 = new Coverage.AutoPlayer(jav, 1, 2, 3, 4, 5, 6, 7, 8, 9).player(0x6f6);
        int frames = Integer.getInteger("px.parityFrames", 36000);
        // défilement, vaisseau, score, objets, emplacements
        int[][] watch = {{0x29a, 2}, {0x6f6, 8}, {0x766, 4}, {0x555a, 0x680}, {0x551a, 0x40}, {0xd91e, 0x40}};
        String first = null;
        int compared = 0;
        int f = 0;
        for (; f < frames && !ref.finished && !jav.finished; f++) {
            p1.drive(ref.bus, f);
            p2.drive(jav.bus, f);
            ref.runFrame();
            runner.frame();
            if (!seeded && ref.bus.read32(h0r + 0x3a76) != 0) {
                System.arraycopy(ref.bus.ram, h0r + 0x3a76, jav.bus.ram, h0j + 0x3a76, 8);
                seeded = true;
            }
            if (f >= Integer.getInteger("px.debugFrom", -1) && f <= Integer.getInteger("px.debugTo", -1)) {
                StringBuilder sb = new StringBuilder("[moteur n4] trame " + f + " :");
                for (int a : new int[]{0x29a, 0x2a6, 0x294, 0x284, 0x298, 0x28c})
                    sb.append(String.format(" %x=%04x/%04x", a, ref.bus.read16(h0r + a), jav.bus.read16(h0j + a)));
                sb.append(" pc=").append(Integer.toHexString(ref.cpu.pc - h0r)).append(" repos java=").append(runner.atRest());
                System.out.println(sb);
            }
            boolean refRest = ref.cpu.pc >= h0r + 0x91a && ref.cpu.pc <= h0r + 0x920 && !ref.cpu.supervisor;
            if (refRest != runner.atRest() && first == null) first = "trame " + f + " : au repos d'un côté seulement (original " + refRest + ")";
            if (first == null && refRest) {
                compared++;
                if (compared == Integer.getInteger("px.dumpAt", -1)) {
                    StringBuilder sb = new StringBuilder("[moteur n4] différences au repos n° " + compared + " (trame " + f + ") :");
                    int n = 0;
                    for (int a = 0; a < 0x60000 && n < 80; a++)
                        if (ref.bus.ram[h0r + a] != jav.bus.ram[h0j + a]) { sb.append(String.format(" %x:%02x/%02x", a, ref.bus.ram[h0r + a] & 0xff, jav.bus.ram[h0j + a] & 0xff)); n++; }
                    System.out.println(sb);
                }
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
        System.out.println("[moteur n4] " + f + " trames ; " + runner.summary());
        System.out.println("[moteur n4] trames comparées (au repos) : " + compared + " ; première différence : " + first);
        if (ref.finished || jav.finished) {
            System.out.println("[moteur n4] sortie : original " + ref.finished + " d7=" + (ref.cpu.d[7] & 0xff)
                    + ", java " + jav.finished + " d7=" + (jav.cpu.d[7] & 0xff));
            if (first == null && (ref.finished != jav.finished || (ref.cpu.d[7] & 0xff) != (jav.cpu.d[7] & 0xff)))
                first = "trame " + f + " : sortie du niveau différente";
        }
        assertTrue(runner.javaFrames > f / 2, "le moteur Java doit jouer la plupart des trames");
        assertEquals(null, first);
    }

    private static OriginalLevel stage4(ProjectXData data, int craft) {
        Campaign c = new Campaign(data, 1, craft, craft, 1, true);
        c.skipTo(5);
        return c.startStage();
    }
}
