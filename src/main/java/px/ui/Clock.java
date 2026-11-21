package px.ui;

/**
 * Cadence réelle du jeu, en trames par seconde : 50 (PAL) en principe ; un peu moins ou plus quand la
 * fenêtre OpenGL cale le jeu sur la synchro verticale de l'écran (48 à 144 Hz). Le son produit par
 * l'émulation (une trame = {@code Paula.RATE / 50} échantillons) est joué à la fréquence ajustée
 * d'autant, pour ne jamais prendre d'avance ni de retard sur l'image.
 */
public final class Clock {

    private static volatile double fps = 50;

    private Clock() { }

    public static double fps() {
        return fps;
    }

    static void setFps(double value) {
        fps = value;
    }

    /** Fréquence de sortie du son de l'émulation à la cadence actuelle. */
    public static float audioRate() {
        return (float) (px.game.Paula.RATE * fps / 50.0);
    }
}
