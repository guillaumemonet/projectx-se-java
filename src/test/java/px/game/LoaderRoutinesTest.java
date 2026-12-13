package px.game;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.engine.Mem;

/** Routines du chargeur traduites : même mémoire basse que sur le 68000, pour tous les choix du menu. */
class LoaderRoutinesTest {

    @ParameterizedTest(name = "{0} joueur(s), vaisseaux {1}/{2}, démo {3}, tir auto {4}, arcade {5}")
    @CsvSource({
            "1, 0, 0, 0, 0, 0", "1, 1, 0, 0, 1, 0", "1, 2, 0, 0, 0, 1", "2, 0, 1, 0, 1, 1", "2, 2, 1, 0, 0, 0",
            "2, 1, 2, 0, 1, 0", "1, 0, 0, 1, 0, 0", "2, 2, 2, 1, 1, 1",
    })
    void sameAsThe68000(int players, int craft1, int craft2, int demo, int autofire, int arcade) throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        byte[] image = Hiscores.lowMemory(data);
        Mem menu = new Mem(image);
        menu.l(Campaign.MENU_BLOCK, players);
        menu.l(Campaign.MENU_BLOCK + 0x04, players == 2 ? 0 : 1);
        menu.l(Campaign.MENU_BLOCK + 0x1c, autofire);
        menu.l(Campaign.MENU_BLOCK + 0x2c, demo);
        menu.l(Campaign.MENU_BLOCK + 0x30, arcade);
        menu.l(Campaign.MENU_BLOCK + 0x38, craft1);
        menu.l(Campaign.MENU_BLOCK + 0x3c, craft2);

        OriginalLevel ref = new OriginalLevel(null, image);
        ref.call(Campaign.INIT_P1, 0);
        ref.call(Campaign.INIT_P2, 0);
        ref.call(Campaign.BUILD_LEVEL_BLOCK, 0);

        byte[] ram = java.util.Arrays.copyOf(image, OriginalLevel.LOW_MEMORY);
        Mem m = new Mem(ram);
        LoaderRoutines.initPlayer1(m);
        LoaderRoutines.initPlayer2(m);
        LoaderRoutines.buildLevelBlock(m);
        assertArrayEquals(ref.lowMemory(), ram);
    }
}
