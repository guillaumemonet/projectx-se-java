package px.engine.bonus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Le bonus joué par le moteur Java ({@link BonusRunner}) à côté du 68000, mêmes commandes : à chaque trame
 * où la boucle principale attend le faisceau, toute la mémoire du programme (code, variables, listes Copper,
 * écrans) doit être la même ; à la fin, même retour au chargeur.
 */
class RunnerTest {

    @org.junit.jupiter.params.ParameterizedTest(name = "vaisseau {0}, {1} joueur(s), abandon {2}")
    @org.junit.jupiter.params.provider.CsvSource({"0, 1, false,", "1, 1, false,", "2, 1, false,", "1, 2, false,", "0, 1, true,", "2, 1, false, 5"})
    void bonusPlayedInJavaMatchesTheOriginal(int craft, int players, boolean abort, Integer items) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel ref = bonus(data, craft, players), jav = bonus(data, craft, players);
        BonusRunner runner = new BonusRunner(jav);
        int h0 = ref.base[0];
        int frames = Integer.getInteger("px.parityFrames", players == 2 ? 7000 : 3600);
        int from = h0, to = h0 + 0x80000;
        String first = null;
        int compared = 0, f = 0;
        for (; f < frames && !(ref.finished && jav.finished); f++) {
            drive(ref, f, abort);
            drive(jav, f, abort);
            if (items != null && f == 400) {                                // objets déjà ramassés (hors processeur)
                for (OriginalLevel g : new OriginalLevel[]{ref, jav}) g.bus.write16(h0 + 0x6a6a, items);
            }
            ref.runFrame();
            runner.frame();
            if (first != null) continue;
            if (runner.error() != null) {
                first = "trame " + f + " : erreur du Java " + runner.error();
                continue;
            }
            boolean refRest = BonusRunner.cpuAtRest(ref);
            if (refRest != runner.atRest()) {
                first = "trame " + f + " : au repos d'un côté seulement (original " + refRest + ", pc h0_"
                        + Integer.toHexString(ref.cpu.pc - h0) + ")";
                continue;
            }
            if (!refRest) continue;
            compared++;
            StringBuilder sb = null;
            int n = 0;
            for (int a = from; a < to && n < 24; a++) {
                if (ref.bus.ram[a] != jav.bus.ram[a]) {
                    if (sb == null) sb = new StringBuilder("trame " + f + " (repos n° " + compared + ") : ");
                    sb.append(String.format(" h0_%x:%02x/%02x", a - h0, ref.bus.ram[a] & 0xff, jav.bus.ram[a] & 0xff));
                    n++;
                }
            }
            if (sb != null) first = sb.toString();
        }
        System.out.println("[bonus] " + f + " trames ; " + runner.summary());
        System.out.println("[bonus] trames comparées (au repos) : " + compared + " ; première différence : " + first);
        System.out.println("[bonus] objets ramassés : " + ref.bus.read16(h0 + 0x6a6a) + " ; vies joueur 1 : "
                + ref.bus.read32(Campaign.BONUS_BLOCK + 4));
        System.out.println("[bonus] fin : original " + ref.finished + " d0=" + ref.cpu.d[0] + ", java " + jav.finished
                + " d0=" + jav.cpu.d[0]);
        assertNull(first);
        assertTrue(ref.finished && jav.finished, "le bonus doit aller jusqu'au bout des deux côtés");
        assertEquals(ref.cpu.d[0], jav.cpu.d[0]);
        assertEquals(abort ? -1 : 0, ref.cpu.d[0]);
        if (items != null) assertEquals(5, ref.bus.read32(Campaign.BONUS_BLOCK + 4), "une vie de plus pour 6 objets");
        assertTrue(compared > 1000, "au moins 1000 trames comparées");
    }

    /**
     * Pilote : tir bref toutes les 150 trames (départ), vers l'objet ($37) le plus proche devant le vaisseau,
     * sinon la manette tourne dans les 8 directions ; une pause ; Échap si {@code abort}.
     */
    static void drive(OriginalLevel g, int f, boolean abort) {
        AmigaBus b = g.bus;
        int h0 = g.base[0];
        b.fire = f % 150 < 4 || (f % 2000 >= 1500 && f % 2000 < 1700);
        int x = (short) b.read16(h0 + 0xb858), y = (short) b.read16(h0 + 0xb85a);
        int[] item = item(g);
        if (item != null) {
            b.left = x > item[0] + 2;
            b.right = x < item[0] - 2;
            b.up = y > item[1] + 2;
            b.down = y < item[1] - 2;
        } else {
            int dir = (f / 23) % 9;
            b.up = dir == 1 || dir == 2 || dir == 8;
            b.right = dir == 2 || dir == 3 || dir == 4;
            b.down = dir == 4 || dir == 5 || dir == 6;
            b.left = dir == 6 || dir == 7 || dir == 8;
        }
        if (f == 1200) b.keyDown(0x19);
        if (f == 1204) b.keyUp(0x19);
        if (f == 1260) b.keyDown(0x19);
        if (f == 1264) b.keyUp(0x19);
        if (abort && f == 1500) b.keyDown(0x45);
        if (abort && f == 1504) b.keyUp(0x45);
    }

    /** Position (x, y du vaisseau) de l'objet $37 le plus proche dans la carte devant le vaisseau, ou null. */
    static int[] item(OriginalLevel g) {
        int h0 = g.base[0];
        int map = g.bus.read32(h0 + 0x6a76);
        if (map == 0 || g.bus.read16(h0 + 0x6a88) == 0) return null;
        int x = (short) g.bus.read16(h0 + 0xb858);
        int[] best = null;
        int bestD = Integer.MAX_VALUE;
        for (int col = 0; col < 20; col++) {
            for (int row = 0; row < 18; row++) {
                int a = map - 0x28 + col * 2 + row * 0x7d0;
                if (a < 0 || a >= AmigaBus.RAM_SIZE - 1 || (g.bus.read16(a) >>> 10) != 0x37) continue;
                int tx = col * 16, ty = (row - 1) * 16 - 0x20 + 8;
                if (tx < x - 24 || ty < 0 || ty > 0xe8) continue;
                int d = Math.abs(tx - x) + 2 * Math.abs(ty);
                if (d < bestD) { bestD = d; best = new int[]{tx, ty}; }
            }
        }
        return best;
    }

    private static OriginalLevel bonus(ProjectXData data, int craft, int players) {
        Campaign c = new Campaign(data, players, craft, craft, 1, true);
        c.skipTo(2);
        return c.startStage();
    }
}
