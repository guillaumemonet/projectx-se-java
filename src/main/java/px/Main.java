package px;

import java.nio.file.Path;
import javax.swing.JOptionPane;
import px.data.ProjectXData;
import px.ui.GameWindow;
import px.ui.GlWindow;
import px.ui.Team17Screen;
import px.ui.MenuScreen;

/**
 * Project X (Team 17, 1993) — remake Java. Tout est lu au démarrage dans les ADF d'origine.
 *
 * <p>Options : {@code -Dpx.adf=<dossier des .adf>} (défaut {@code ~/.projectx/adf}, rempli au premier
 * lancement par téléchargement des disquettes),
 * {@code -Dpx.skipIntro=true} pour aller directement au titre.
 */
public final class Main {

    public static void main(String[] args) throws Exception {
        Path adf = args.length > 0 ? Path.of(args[0]) : px.disk.AdfDownload.defaultDir();
        ProjectXData data;
        try {
            downloadIfMissing(adf);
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
        boolean skip = Boolean.getBoolean("px.skipIntro");
        px.ui.Screen first;
        String stage = System.getProperty("px.stage");
        if (stage != null && !stage.isBlank()) first = directStart(window, data, stage);
        else if (skip) first = new MenuScreen(window, data);
        else if (data.team17Exe != null) {
            // le vrai programme du logo (hires entrelacé, fondus) ; puis l'écran titre
            first = new px.ui.ProgramScreen(window, data.team17Exe.data(), null, 30 * 50, true, () -> new MenuScreen(window, data))
                    .java(px.engine.front.Team17Logo::new);
        } else first = new Team17Screen(window, data);
        if (gl != null) gl.start(first); else awt.start(first);
    }

    /** {@code -Dpx.stage=…} : partie lancée directement à une étape (développement), retour au titre ensuite. */
    private static px.ui.Screen directStart(px.ui.Screen.Host window, ProjectXData data, String stage) {
        MenuScreen title = new MenuScreen(window, data);
        int index = px.game.Campaign.stageIndex(stage);
        if (index < 0) {
            System.err.println("ATTENTION : étape « " + stage + " » inconnue (1-5, b1-b3, fin) : écran titre");
            return title;
        }
        int craft = Math.max(1, Math.min(3, Integer.getInteger("px.craft", 1))) - 1;
        int players = Integer.getInteger("px.players", 1) == 2 ? 2 : 1;
        var campaign = new px.game.Campaign(data, players, craft, craft, 1);
        campaign.skipTo(index);
        if (Boolean.getBoolean("px.plasma")) campaign.maxPlasma();
        System.out.println("[px] départ direct : étape " + stage + ", vaisseau " + (craft + 1) + ", " + players + " joueur(s)"
                + (Boolean.getBoolean("px.plasma") ? ", PLASMA au maximum" : ""));
        return px.ui.Stages.current(window, data, campaign, title);
    }

    /**
     * Premier lancement : si le dossier ne contient aucune ADF, télécharge les disquettes (archive
     * Dream17, vérifiée par SHA-1), avec une petite fenêtre d'avancement.
     */
    private static void downloadIfMissing(Path adf) throws java.io.IOException {
        if (px.disk.AdfDownload.hasAdfs(adf)) return;
        javax.swing.JFrame frame = null;
        javax.swing.JLabel label = null;
        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            frame = new javax.swing.JFrame("Project X — disquettes");
            label = new javax.swing.JLabel("Téléchargement des disquettes…", javax.swing.SwingConstants.CENTER);
            label.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
            frame.add(label);
            frame.setSize(520, 110);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }
        final javax.swing.JLabel l = label;
        try {
            px.disk.AdfDownload.ensure(adf, m -> {
                System.out.println("[px] " + m);
                if (l != null) javax.swing.SwingUtilities.invokeLater(() -> l.setText(m.length() > 70 ? m.substring(0, 70) + "…" : m));
            });
        } finally {
            if (frame != null) frame.dispose();
        }
    }
}
