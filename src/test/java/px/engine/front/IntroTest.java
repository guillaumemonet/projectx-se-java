package px.engine.front;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.game.OriginalLevel;

/** Logo Team 17 et intros des 5 niveaux : Java identique au 68000 à chaque trame, du début à la fin. */
class IntroTest {

    private static ProjectXData data() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        return ProjectXData.load(AdfDownload.defaultDir());
    }

    @ParameterizedTest(name = "logo, tir à la trame {0}")
    @CsvSource({"-1", "150", "60"})
    void team17Logo(int fireAt) throws Exception {
        ProjectXData d = data();
        FrontParity.Result r = FrontParity.run(new OriginalLevel(new HunkExe(d.team17Exe.data())),
                new OriginalLevel(new HunkExe(d.team17Exe.data())), Team17Logo::new, 2000,
                fireAt < 0 ? FrontParity.none() : FrontParity.fireAt(fireAt, fireAt + 3));
        report("logo", r);
    }

    @ParameterizedTest(name = "intro du niveau {0}")
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void levelIntro(int level) throws Exception {
        ProjectXData d = data();
        byte[] exe = d.levelFiles(level).intro().data();
        FrontParity.Result r = FrontParity.run(new OriginalLevel(new HunkExe(exe)), new OriginalLevel(new HunkExe(exe)),
                LevelIntro::new, 1000, FrontParity.none());
        report("intro " + level, r);
    }

    @ParameterizedTest(name = "fin, tir à la trame {0}")
    @CsvSource({"100", "40", "400"})
    void ending(int fireAt) throws Exception {
        ProjectXData d = data();
        FrontParity.Result r = FrontParity.run(ending(d), ending(d), Ending::new, 3000, FrontParity.fireAt(fireAt, fireAt + 3));
        report("fin", r);
    }

    private static OriginalLevel ending(ProjectXData d) {
        px.game.Campaign c = new px.game.Campaign(d, 1, 0, 0, 1, true);
        c.skipTo(8);
        return c.startStage();
    }

    static void report(String what, FrontParity.Result r) {
        System.out.println("[" + what + "] " + r.frames() + " trames ; fin : original " + r.refFinished() + ", java "
                + r.javaFinished() + " ; première différence : " + r.firstDifference());
        assertNull(r.firstDifference());
        assertTrue(r.refFinished() && r.javaFinished(), "le programme doit aller jusqu'au bout des deux côtés");
    }
}
