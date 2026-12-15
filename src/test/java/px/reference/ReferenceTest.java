package px.reference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.engine.LevelRunner;
import px.game.Machine;

/**
 * Le jeu en Java contre les traces de l'original ({@link Trace}) : mêmes commandes, même état de la mémoire du
 * jeu du début à la fin de chaque scénario.
 */
class ReferenceTest {

    static Stream<? extends Scenario> front() {
        return FrontScenario.all().stream();
    }

    static Stream<? extends Scenario> bonus() {
        return BonusScenario.all().stream();
    }

    static Stream<? extends Scenario> levels() {
        return LevelScenario.all().stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("front")
    void frontEnd(Scenario s) throws Exception {
        s.check();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("bonus")
    void bonus(Scenario s) throws Exception {
        s.check();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("levels")
    void level(Scenario s) throws Exception {
        s.check();
    }

    /**
     * Parties jouées au hasard jusqu'au bout, morts et reprises comprises (au-delà des traces des niveaux 2 à 5,
     * qui s'arrêtent à la première reprise) : le moteur ne doit jamais tomber sur une branche non traduite.
     */
    @ParameterizedTest(name = "niveau {0}")
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void randomGamesNeverFail(int level) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        int finished = 0;
        for (int seed = 0; seed < 12; seed++) {
            Machine g = RandomPilot.start(data, level, seed);
            LevelRunner r = LevelRunner.forStage(g, level);
            RandomPilot p = new RandomPilot(g, level, seed);
            for (int f = 0; f < 20000 && !g.finished; f++) {
                p.accept(f);
                r.frame();
            }
            if (g.finished) finished++;
        }
        assertTrue(finished >= 6, "des parties doivent aller au bout : " + finished);
    }

    /** La démo de chaque niveau se termine toute seule, et revient au titre. */
    @ParameterizedTest(name = "niveau {0}")
    @ValueSource(ints = {1, 2, 4, 5})
    void demoEnds(int level) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        Machine g = LevelScenario.demo(ProjectXData.load(AdfDownload.defaultDir()), level);
        LevelRunner r = LevelRunner.forStage(g, level);
        for (int f = 0; f < 25000 && !g.finished; f++) r.frame();
        assertTrue(g.finished, "démo sans fin");
        assertEquals(level == 1 ? 0 : 0x45, g.d[7] & 0xff);
    }
}
