package px.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.OriginalLevel;

/**
 * Démo (bloc du menu +$2c = −1, posé par le menu après 1000 trames d'attente) : chaque niveau rejoue ses
 * entrées enregistrées ; le moteur Java doit suivre le 68000 trame à trame jusqu'à la fin de la démo (fin
 * de l'enregistrement, ou tir).
 */
class DemoTest {

    /** index d'étape, repos (début, fin), graine, défilement, joueur, objets, emplacements, vaisseau « GET READY » */
    private static final int[][] LEVELS = {
            {},
            {0, 0x928, 0x92e, 0x36ee, 0x2a4, 0x6f4, 0x502c, 0x580, 0x4fec, 0xe49c},
            {1, 0x824, 0x82a, 0x3742, 0x1ae, 0x600, 0x51be, 0x580, 0x517e, 0xfe4e},
            {3, 0x802, 0x808, 0x3696, 0x186, 0x5de, 0x50f4, 0x800, 0x50b4, 0xe018},
            {5, 0x91a, 0x920, 0x3a76, 0x29a, 0x6f6, 0x555a, 0x680, 0x551a, 0xd91e},
            {7, 0x910, 0x916, 0x3920, 0x29a, 0x6ec, 0x538e, 0x680, 0x534e, 0xda98},
    };

    /** entrée du chargeur que l'original atteint par le vecteur audio non posé ({@code $70}) */
    private static final int STRAY = 0x32ee;

    @ParameterizedTest(name = "niveau {0}, tir à la trame {1}")
    @CsvSource({"1, -1", "2, -1", "3, -1", "4, -1", "5, -1", "1, 700", "3, 2500"})
    void demoPlayedInJavaMatchesTheOriginal(int level, int fireAt) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        int[] t = LEVELS[level];
        OriginalLevel ref = demo(data, t[0]), jav = demo(data, t[0]);
        LevelRunner runner = LevelRunner.forStage(jav, level);
        int h0r = ref.base[0], h0j = jav.base[0];
        int seed = t[3];
        if (level == 1) runner.seedOverride(() -> System.arraycopy(ref.bus.ram, h0r + seed, jav.bus.ram, h0j + seed, 8));
        else runner.seedOverride(() -> { });
        boolean seeded = level == 1;
        int[][] watch = {{t[4], 2}, {t[5], 0x100}, {t[6], t[7]}, {t[8], 0x40}, {t[9], 0x40}};
        boolean[] stray = {false};
        ref.cpu.tracer = pc -> { if (pc == STRAY) stray[0] = true; };
        int strayFrame = -1;
        String first = null;
        int compared = 0, f = 0;
        for (; f < 25000 && !ref.finished && !jav.finished; f++) {
            boolean fire = fireAt >= 0 && f >= fireAt && f < fireAt + 4;
            ref.bus.fire = fire;
            jav.bus.fire = fire;
            try {
                ref.runFrame();
            } catch (RuntimeException e) {
                if (!stray[0]) throw e;                // le 68000 s'égare après être parti dans le chargeur
            }
            runner.frame();
            if (stray[0]) { strayFrame = f; f++; break; }
            if (!seeded && ref.bus.read32(h0r + seed) != 0) {
                System.arraycopy(ref.bus.ram, h0r + seed, jav.bus.ram, h0j + seed, 8);
                seeded = true;
            }
            boolean refRest = ref.cpu.pc >= h0r + t[1] && ref.cpu.pc <= h0r + t[2] && !ref.cpu.supervisor;
            if (refRest != runner.atRest() && first == null) first = "trame " + f + " : au repos d'un côté seulement (original " + refRest + ")";
            if (first == null && refRest) {
                compared++;
                for (int[] w : watch) {
                    for (int k = 0; k < w[1] && first == null; k++) {
                        if (ref.bus.ram[h0r + w[0] + k] != jav.bus.ram[h0j + w[0] + k])
                            first = String.format("trame %d : h0_%x (+%d) original %02x, java %02x", f, w[0] + k, k,
                                    ref.bus.ram[h0r + w[0] + k] & 0xff, jav.bus.ram[h0j + w[0] + k] & 0xff);
                    }
                }
            }
        }
        System.out.printf("[démo n%d] %d trames ; %s ; comparées %d ; première différence : %s%n", level, f, runner.summary(), compared, first);
        if (strayFrame >= 0) {                         // la démo s'arrête là, comme un abandon
            System.out.printf("[démo n%d] l'original part en $%x à la trame %d%n", level, STRAY, strayFrame);
            if (first == null && (!jav.finished || (jav.cpu.d[7] & 0xff) != 0x45))
                first = "trame " + strayFrame + " : le Java doit arrêter la démo (Échap) où l'original part dans le chargeur";
        } else if (first == null && (ref.finished != jav.finished || (ref.cpu.d[7] & 0xff) != (jav.cpu.d[7] & 0xff)))
            first = "trame " + f + " : sortie du niveau différente";
        if (first == null && !runner.summary().endsWith("{}"))
            first = "trames rendues au 68000 : " + runner.summary();
        assertEquals(null, first);
    }

    /** L'étape {@code index} lancée en mode démo, comme par le menu. */
    private static OriginalLevel demo(ProjectXData data, int index) {
        byte[] low = Hiscores.lowMemory(data);
        Mem m = new Mem(low);
        m.l(Campaign.MENU_BLOCK, 1);
        m.l(Campaign.MENU_BLOCK + 4, 1);
        m.l(Campaign.MENU_BLOCK + 0x2c, -1);
        Campaign c = Campaign.fromMenu(data, low);
        c.skipTo(index);
        return c.startStage();
    }
}
