package px;

import javax.swing.JOptionPane;
import px.data.ProjectXData;
import px.ui.GameWindow;
import px.ui.GlWindow;

/**
 * Project X (Team 17, 1993) — remake Java. Tout est lu au démarrage dans les ADF d'origine.
 *
 * <p>Options : {@code -Dpx.adf=<dossier des .adf>} (défaut {@code ~/.projectx/adf} ; sans disquettes, le lanceur
 * commun propose de les importer ou de les télécharger depuis Dream17),
 * {@code -Dpx.skipIntro=true} pour aller directement au titre.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        px.audio.AudioOut.install(px.audio.JavaSoundOut::new);
        ProjectXData data;
        try {
            long t0 = System.nanoTime();
            data = Disks.load(args.length > 0 ? args[0] : null);
            System.out.printf("[px] %d fichiers lus dans les ADF en %d ms%n",
                    data.disks.files().size(), (System.nanoTime() - t0) / 1_000_000);
        } catch (Exception ex) {
            String msg = "Impossible de lire les disquettes de Project X :\n" + ex.getMessage();
            System.err.println("ERREUR : " + msg);
            if (!java.awt.GraphicsEnvironment.isHeadless()) JOptionPane.showMessageDialog(null, msg, "Project X", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        if (!data.warnings().isEmpty()) {
            for (String w : data.warnings()) System.err.println("ATTENTION : " + w);
            JOptionPane.showMessageDialog(null, String.join("\n", data.warnings()), "Project X — fichiers manquants", JOptionPane.WARNING_MESSAGE);
        }
        GlWindow gl = Boolean.getBoolean("px.java2d") ? null : GlWindow.tryCreate("Project X");
        GameWindow awt = gl == null ? new GameWindow("Project X") : null;
        px.ui.Screen.Host window = gl != null ? gl : awt;
        px.ui.Screen first = px.ui.Start.first(window, data);
        if (gl != null) gl.start(first); else awt.start(first);
    }
}
