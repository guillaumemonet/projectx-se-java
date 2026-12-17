package px.disk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import px.data.ProjectXData;

/**
 * Les disquettes fournies par l'utilisateur : lues dans les fichiers ou dossiers choisis, contrôlées, puis
 * copiées dans le dossier des ADF. Les originaux ne sont pas modifiés.
 */
public final class AdfImport {

    /** Les 3 disquettes retenues, par nom de fichier à donner à la copie. */
    private final Map<String, byte[]> disks;
    /** Les 3 disquettes sont-elles exactement celles de la version attendue (SHA-1) ? */
    public final boolean expectedVersion;

    private AdfImport(Map<String, byte[]> disks, boolean expectedVersion) {
        this.disks = disks;
        this.expectedVersion = expectedVersion;
    }

    /**
     * Lit les disquettes choisies. Celles de la version attendue sont reconnues par leur empreinte, quel que
     * soit leur nom et même au milieu d'autres ADF ; sinon il faut exactement 3 fichiers, où l'on doit
     * retrouver les programmes du jeu.
     *
     * @param chosen fichiers .adf, ou dossiers qui en contiennent
     */
    public static AdfImport read(Collection<Path> chosen) throws IOException {
        List<Path> files = new ArrayList<>();
        for (Path p : chosen) {
            if (Files.isDirectory(p)) {
                try (Stream<Path> s = Files.list(p)) {
                    files.addAll(s.filter(AdfImport::isAdf).sorted().toList());
                }
            } else if (isAdf(p)) files.add(p);
        }
        if (files.isEmpty()) throw new IOException("aucun fichier .adf dans la sélection");

        Map<String, byte[]> bySha = new LinkedHashMap<>();
        for (Path p : files) {
            if (Files.size(p) != AdfSet.ADF_SIZE) continue;
            byte[] d = Files.readAllBytes(p);
            bySha.put(AdfDownload.sha1(d), d);
        }
        if (bySha.keySet().containsAll(AdfDownload.EXPECTED.values())) {
            Map<String, byte[]> disks = new LinkedHashMap<>();
            AdfDownload.EXPECTED.forEach((name, sha) -> disks.put(name, bySha.get(sha)));
            return new AdfImport(disks, true);
        }

        if (files.size() != 3)
            throw new IOException("il faut les 3 disquettes du jeu ; fichiers .adf dans la sélection : " + files.size());
        ProjectXData data = new ProjectXData(AdfSet.load(files));
        List<String> missing = new ArrayList<>(data.warnings());
        // le programme du niveau 3 ne porte pas la marque des autres : il n'est pas cherché ici
        for (int i : new int[]{1, 3, 4}) if (data.levelExe[i] == null) missing.add("exécutable du niveau " + (i + 1) + " introuvable");
        if (!missing.isEmpty())
            throw new IOException("ce ne sont pas les disquettes de Project X Special Edition '93 :\n- " + String.join("\n- ", missing));
        Map<String, byte[]> disks = new LinkedHashMap<>();
        for (int n = 1; n <= 3; n++) disks.put("Project X (Disk " + n + " of 3).adf", data.disks.raw(n));
        return new AdfImport(disks, false);
    }

    /** Copie les disquettes dans le dossier des ADF. */
    public void copyTo(Path dir) throws IOException {
        save(disks, dir);
    }

    /** Écrit des disquettes dans un dossier ; un fichier n'y prend son nom qu'une fois complet. */
    static void save(Map<String, byte[]> disks, Path dir) throws IOException {
        Files.createDirectories(dir);
        for (var e : disks.entrySet()) {
            Path tmp = dir.resolve(e.getKey() + ".part");
            Files.write(tmp, e.getValue());
            Files.move(tmp, dir.resolve(e.getKey()), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static boolean isAdf(Path p) {
        return p.getFileName().toString().toLowerCase().endsWith(".adf");
    }
}
