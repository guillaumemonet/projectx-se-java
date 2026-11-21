package px.ui;

import java.awt.event.KeyEvent;

/**
 * Un écran piloté par la boucle 50 Hz de {@link GameWindow}. Toutes les méthodes sont appelées sur
 * le fil de la boucle (les touches sont mises en file par la fenêtre et livrées avant {@link #update()}).
 * Le rendu se fait dans un tampon 0xRRGGBB de {@link GameWindow#WIDTH}×{@link GameWindow#HEIGHT}
 * (640×512 : un pixel hires entrelacé ; le lowres est doublé dans les deux sens).
 */
public interface Screen {

    interface Host {
        void setScreen(Screen next);

        void quit();
    }

    default void onShow() { }

    /** Une trame PAL (1/50 s). */
    void update();

    void render(int[] fb);

    default void keyPressed(KeyEvent e) { }

    default void keyReleased(KeyEvent e) { }

    default void dispose() { }
}
