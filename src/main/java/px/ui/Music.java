package px.ui;

import px.audio.ModPlayer;

/** Une seule musique à la fois ; changer de morceau arrête le précédent. Le son est facultatif. */
public final class Music {

    private static ModPlayer current;
    private static byte[] currentData;

    private Music() { }

    public static synchronized void play(byte[] mod) {
        if (mod == currentData && current != null && current.isPlaying()) return;
        stop();
        try {
            current = new ModPlayer(mod);
            currentData = mod;
            current.start();
        } catch (Exception ex) {
            System.err.println("ATTENTION : musique impossible à jouer : " + ex.getMessage());
            current = null;
            currentData = null;
        }
    }

    public static synchronized void fadeOut(int millis) {
        if (current != null) current.fadeOut(millis);
    }

    public static synchronized void stop() {
        if (current != null) current.close();
        current = null;
        currentData = null;
    }
}
