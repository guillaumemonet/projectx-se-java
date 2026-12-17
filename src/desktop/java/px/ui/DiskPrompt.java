package px.ui;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import px.disk.AdfDownload;
import px.disk.AdfImport;

/**
 * Premier lancement : sans disquettes, demande à l'utilisateur s'il veut charger ses propres ADF ou
 * télécharger celles de Dream17. Rien n'est téléchargé sans son accord.
 */
public final class DiskPrompt {

    private static final String TITLE = "Project X — disquettes";

    private DiskPrompt() { }

    /**
     * Remplit le dossier des ADF s'il n'en contient aucune.
     *
     * @return false si l'utilisateur a renoncé
     */
    public static boolean ensure(Path dir) throws IOException {
        if (AdfDownload.hasAdfs(dir)) return true;
        if (GraphicsEnvironment.isHeadless())
            throw new IOException("aucune disquette dans " + dir.toAbsolutePath() + ", et pas d'écran pour poser la question."
                    + "\nCopiez-y les 3 fichiers .adf, ou prenez l'archive sur " + AdfDownload.URL);
        String[] options = {"Charger mes ADF…", "Télécharger (Dream17)", "Quitter"};
        String question = "Project X a besoin des 3 disquettes du jeu (Special Edition '93), au format ADF.\n\n"
                + "• Charger vos propres fichiers .adf\n"
                + "• Les télécharger depuis Dream17 (2,3 Mo) :\n   " + AdfDownload.URL + "\n\n"
                + "Elles seront copiées dans " + dir.toAbsolutePath() + "\net la question ne sera plus posée.";
        while (true) {
            int choice = JOptionPane.showOptionDialog(null, question, TITLE, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            try {
                if (choice == 0) {
                    if (importOwn(dir)) return true;
                } else if (choice == 1) {
                    download(dir);
                    return true;
                } else return false;
            } catch (IOException ex) {
                System.err.println("ERREUR : " + ex);
                String why = ex.getMessage() != null ? ex.getMessage() : "pas de réponse (" + ex.getClass().getSimpleName() + ")";
                JOptionPane.showMessageDialog(null, (choice == 0 ? "Disquettes refusées : " : "Échec du téléchargement : ") + why,
                        TITLE, JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Choix des fichiers (ou du dossier) ; false si l'utilisateur revient à la question. */
    private static boolean importOwn(Path dir) throws IOException {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Les 3 fichiers .adf, ou le dossier qui les contient");
        fc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new FileNameExtensionFilter("Disquettes Amiga (*.adf)", "adf"));
        if (fc.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return false;
        List<Path> chosen = Arrays.stream(fc.getSelectedFiles()).map(File::toPath).toList();
        AdfImport disks = AdfImport.read(chosen);
        if (!disks.expectedVersion) {
            int ok = JOptionPane.showConfirmDialog(null,
                    "Ces disquettes sont bien celles de Project X, mais pas exactement la version\n"
                            + "pour laquelle ce programme a été fait (celle de Dream17) : le jeu peut mal fonctionner.\n\n"
                            + "Les utiliser quand même ?",
                    TITLE, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return false;
        }
        disks.copyTo(dir);
        System.out.println("[px] disquettes copiées dans " + dir.toAbsolutePath());
        return true;
    }

    /** Téléchargement, avec une petite fenêtre d'avancement. */
    private static void download(Path dir) throws IOException {
        JFrame frame = new JFrame(TITLE);
        JLabel label = new JLabel("Téléchargement des disquettes…", SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        frame.add(label);
        frame.setSize(520, 110);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        try {
            AdfDownload.ensure(dir, m -> {
                System.out.println("[px] " + m);
                SwingUtilities.invokeLater(() -> label.setText(m.length() > 70 ? m.substring(0, 70) + "…" : m));
            });
        } finally {
            frame.dispose();
        }
    }
}
