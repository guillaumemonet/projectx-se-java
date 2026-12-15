package px.reference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Arrays;
import java.util.zip.CRC32;
import org.junit.jupiter.api.Test;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.engine.Mem;
import px.game.Campaign;
import px.game.LoaderRoutines;
import px.game.Machine;

/** Routines du chargeur traduites : même mémoire basse que l'original (sommes relevées sur le 68000), pour les choix du menu. */
class LoaderReferenceTest {

    /** joueurs, vaisseaux 1 et 2, démo, tir automatique, arcade */
    static final int[][] CASES = {{1, 0, 0, 0, 0, 0}, {1, 1, 0, 0, 1, 0}, {1, 2, 0, 0, 0, 1}, {2, 0, 1, 0, 1, 1},
            {2, 2, 1, 0, 0, 0}, {2, 1, 2, 0, 1, 0}, {1, 0, 0, 1, 0, 0}, {2, 2, 2, 1, 1, 1}};
    private static final int[] SUMS = {0xb30c1093, 0x1025a492, 0xc33facbe, 0x7c4c2de5, 0x971f06f6, 0x57c60726, 0xf901f4ba, 0xa8ca4d11};

    static byte[] image(ProjectXData data, int[] c) {
        byte[] image = Arrays.copyOf(data.loaderImage(), Machine.LOW_MEMORY);
        Mem menu = new Mem(image);
        menu.l(Campaign.MENU_BLOCK, c[0]);
        menu.l(Campaign.MENU_BLOCK + 0x04, c[0] == 2 ? 0 : 1);
        menu.l(Campaign.MENU_BLOCK + 0x1c, c[4]);
        menu.l(Campaign.MENU_BLOCK + 0x2c, c[3]);
        menu.l(Campaign.MENU_BLOCK + 0x30, c[5]);
        menu.l(Campaign.MENU_BLOCK + 0x38, c[1]);
        menu.l(Campaign.MENU_BLOCK + 0x3c, c[2]);
        return image;
    }

    @Test
    void sameAsTheOriginal() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        for (int i = 0; i < CASES.length; i++) {
            byte[] ram = image(data, CASES[i]);
            Mem m = new Mem(ram);
            LoaderRoutines.initPlayer1(m);
            LoaderRoutines.initPlayer2(m);
            LoaderRoutines.buildLevelBlock(m);
            CRC32 crc = new CRC32();
            crc.update(ram);
            assertEquals(SUMS[i], (int) crc.getValue(), "choix " + Arrays.toString(CASES[i]));
        }
    }
}
