package px.engine;

/**
 * Manette du port 2 telle que le jeu la lit : le mot JOY1DAT masqué par {@code $303}. Les combinaisons
 * que le code d'origine compare : $100 haut, $103 haut-droite, $003 droite, $002 bas-droite, $001 bas,
 * $301 bas-gauche, $300 gauche, $200 haut-gauche, 0 rien.
 */
public final class Joystick {

    private Joystick() { }

    /** Codage matériel (quadrature des deux axes), comme le circuit Denise. */
    public static int code(boolean up, boolean down, boolean left, boolean right) {
        int b1 = right ? 1 : 0, b9 = left ? 1 : 0;
        int b0 = (down ? 1 : 0) ^ b1, b8 = (up ? 1 : 0) ^ b9;
        return (b9 << 9) | (b8 << 8) | (b1 << 1) | b0;
    }
}
