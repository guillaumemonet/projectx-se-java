package px.ui;

/**
 * Un écran piloté par la boucle 50 Hz de la fenêtre. Toutes les méthodes sont appelées sur
 * le fil de la boucle (les touches sont mises en file par la fenêtre et livrées avant {@link #update()}).
 * Le rendu se fait dans un tampon 0xRRGGBB de {@link #WIDTH}×{@link #HEIGHT}
 * (640×512 : un pixel hires entrelacé ; le lowres est doublé dans les deux sens).
 */
public interface Screen {

    int WIDTH = 640;
    int HEIGHT = 576;
    /** hauteur des écrans fixes (512 = 256 lignes doublées) ; ils sont centrés verticalement */
    int BASE_HEIGHT = 512;
    int Y0 = (HEIGHT - BASE_HEIGHT) / 2;
    int FPS = 50;

    interface Host {
        void setScreen(Screen next);

        void quit();
    }

    default void onShow() { }

    /** Une trame PAL (1/50 s). */
    void update();

    void render(int[] fb);

    /** @param key une constante de {@link Key} */
    default void keyPressed(int key) { }

    default void keyReleased(int key) { }

    /** L'écran attend-il du texte ? (Android affiche alors un clavier) */
    default boolean wantsText() {
        return false;
    }

    default void dispose() { }
}
