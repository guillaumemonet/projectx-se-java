package px;

import java.nio.file.Path;
import javax.swing.JOptionPane;
import px.data.ProjectXData;
import px.ui.GameWindow;
import px.ui.GlWindow;

/**
 * Project X (Team 17, 1993) — remake Java. Tout est lu au démarrage dans les ADF d'origine.
 *
 * <p>Options : {@code -Dpx.adf=<dossier des .adf>} (défaut {@code ~/.projectx/adf} ; s'il est vide, l'utilisateur
 * choisit de charger ses propres disquettes ou de les télécharger),
 * {@code -Dpx.skipIntro=true} pour aller directement au titre.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        px.audio.AudioOut.install(px.audio.JavaSoundOut::new);
        Path adf = args.length > 0 ? Path.of(args[0]) : px.disk.AdfDownload.defaultDir();
        ProjectXData data;
        try {
            if (!px.ui.DiskPrompt.ensure(adf)) {
                System.out.println("[px] pas de disquettes : fin");
                System.exit(0);
                return;
            }
            long t0 = System.nanoTime();
            data = ProjectXData.load(adf);
            System.out.printf("[px] %d fichiers lus dans les ADF de %s en %d ms%n",
                    data.disks.files().size(), adf.toAbsolutePath(), (System.nanoTime() - t0) / 1_000_000);
        } catch (Exception ex) {
            String msg = "Impossible de lire les disquettes de Project X :\n" + ex.getMessage()
                    + "\n\nPlacez les 3 fichiers .adf dans un dossier et lancez avec -Dpx.adf=<dossier>.";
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
