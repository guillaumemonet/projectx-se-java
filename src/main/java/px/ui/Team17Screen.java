package px.ui;

import java.awt.event.KeyEvent;
import px.data.ProjectXData;
import px.gfx.AmigaPalette;
import px.gfx.IndexedImage;

/**
 * Logo Team 17 (640×512 entrelacé) : fondu d'entrée, pause, fondu de sortie, puis l'écran titre.
 * Sans musique : le chargeur d'origine l'exécute avant de lancer le moindre module.
 */
public final class Team17Screen implements Screen {

    private static final int HOLD_FRAMES = 4 * GameWindow.FPS;

    private final Screen.Host host;
    private final ProjectXData data;
    private final IndexedImage logo;
    private final Fader fader = new Fader(3);
    private int hold;
    private boolean leaving;

    public Team17Screen(Screen.Host host, ProjectXData data) {
        this.host = host;
        this.data = data;
        this.logo = data.team17Logo();
    }

    @Override
    public void onShow() {
        fader.set(0);
        fader.to(16);
        Music.stop();                 // le logo Team 17 est muet : aucune musique n'est lancée avant lui
    }

    @Override
    public void update() {
        fader.update();
        if (!leaving && fader.done() && ++hold >= HOLD_FRAMES) leave();
        if (leaving && fader.done()) host.setScreen(new TitleScreen(host, data));
    }

    private void leave() {
        leaving = true;
        fader.to(0);
    }

    @Override
    public void render(int[] fb) {
        Blit.fullscreen(fb, logo, AmigaPalette.fade(logo.palette(), fader.level()));
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) host.quit();
        else if (!leaving) leave();
    }
}
