package px.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;

/**
 * Le menu d'origine, piloté au clavier : générique passé au tir, OPTIONS, SELECT CRAFT, vaisseau
 * suivant, retour, START GAME ; la partie doit partir avec le vaisseau choisi dans le menu.
 */
class MenuScreenTest {

    @Test
    void originalMenuStartsTheGameWithTheChosenCraft() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Screen[] next = new Screen[1];
        Screen.Host host = new Screen.Host() {
            public void setScreen(Screen s) { next[0] = s; }
            public void quit() { }
        };
        MenuScreen menu = new MenuScreen(host, data);
        menu.onShow();
        // trame → touche (appui 4 trames) : tir pendant le générique, OPTIONS, SELECT CRAFT, deux fois droite,
        // tir (retour aux options), EXIT, puis START GAME
        Object[][] script = {
            {700, Key.CONTROL}, {900, Key.UP}, {980, Key.CONTROL},
            {1100, Key.UP}, {1120, Key.UP}, {1140, Key.UP}, {1160, Key.UP},
            {1180, Key.UP}, {1220, Key.CONTROL},
            {1400, Key.RIGHT}, {1450, Key.RIGHT}, {1500, Key.CONTROL},
            {1700, Key.DOWN}, {1720, Key.DOWN}, {1740, Key.DOWN}, {1760, Key.DOWN},
            {1780, Key.DOWN}, {1820, Key.CONTROL},
            {2000, Key.DOWN}, {2040, Key.CONTROL},
        };
        for (int f = 0; f < 3000 && next[0] == null; f++) {
            for (Object[] s : script) {
                int at = (Integer) s[0], key = (Integer) s[1];
                if (f == at) menu.keyPressed(key);
                if (f == at + 4) menu.keyReleased(key);
            }
            menu.update();
        }
        assertNotNull(next[0], "le menu n'a pas lancé de partie");
        var field = next[0].getClass().getDeclaredField("campaign");
        field.setAccessible(true);
        Campaign c = (Campaign) field.get(next[0]);
        System.out.println("[menu] " + next[0].getClass().getSimpleName() + " : " + c.players + " joueur(s), vaisseau " + c.craft(1));
        assertEquals(1, c.players);
        assertEquals(2, c.craft(1), "HUNTER MK 7 : deux crans à droite de CRUX II");
    }
}
