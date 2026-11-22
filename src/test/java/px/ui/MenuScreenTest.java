package px.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.Label;
import java.awt.event.KeyEvent;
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
            {700, KeyEvent.VK_CONTROL}, {900, KeyEvent.VK_UP}, {980, KeyEvent.VK_CONTROL},
            {1100, KeyEvent.VK_UP}, {1120, KeyEvent.VK_UP}, {1140, KeyEvent.VK_UP}, {1160, KeyEvent.VK_UP},
            {1180, KeyEvent.VK_UP}, {1220, KeyEvent.VK_CONTROL},
            {1400, KeyEvent.VK_RIGHT}, {1450, KeyEvent.VK_RIGHT}, {1500, KeyEvent.VK_CONTROL},
            {1700, KeyEvent.VK_DOWN}, {1720, KeyEvent.VK_DOWN}, {1740, KeyEvent.VK_DOWN}, {1760, KeyEvent.VK_DOWN},
            {1780, KeyEvent.VK_DOWN}, {1820, KeyEvent.VK_CONTROL},
            {2000, KeyEvent.VK_DOWN}, {2040, KeyEvent.VK_CONTROL},
        };
        Label src = new Label();
        for (int f = 0; f < 3000 && next[0] == null; f++) {
            for (Object[] s : script) {
                int at = (Integer) s[0], key = (Integer) s[1];
                if (f == at) menu.keyPressed(new KeyEvent(src, KeyEvent.KEY_PRESSED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
                if (f == at + 4) menu.keyReleased(new KeyEvent(src, KeyEvent.KEY_RELEASED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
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
