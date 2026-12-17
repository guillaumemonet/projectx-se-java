package px.ui;

/** Touches comprises par les écrans. Les valeurs sont celles d'AWT ({@code KeyEvent.VK_*}) ; Android les traduit. */
public final class Key {

    public static final int UNDEFINED = 0;
    public static final int BACK_SPACE = 8, TAB = 9, ENTER = 10, SHIFT = 16, CONTROL = 17, ALT = 18, ESCAPE = 27, SPACE = 32;
    public static final int LEFT = 37, UP = 38, RIGHT = 39, DOWN = 40;
    public static final int MINUS = 45, PERIOD = 46;
    /** chiffres et lettres : codes ASCII, {@code DIGIT_0 + n} et {@code A + n} */
    public static final int DIGIT_0 = '0', DIGIT_1 = '1', DIGIT_9 = '9', A = 'A', P = 'P', S = 'S', X = 'X', Z = 'Z';
    public static final int NUMPAD0 = 96, NUMPAD1 = 97, NUMPAD9 = 105;
    public static final int F1 = 112;

    private Key() { }
}
