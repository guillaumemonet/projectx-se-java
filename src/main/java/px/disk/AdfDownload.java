package px.disk;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Récupère les disquettes du jeu, à la demande de l'utilisateur ({@code px.ui.DiskPrompt}) : archive
 * {@code downloads_projectxse_ADFs.zip} du site Dream17 (Team17), décompressée dans le dossier. Chaque
 * disquette est vérifiée par son empreinte SHA-1 : celles de la version pour laquelle le code du jeu et
 * d'extraction a été établi. Un fichier de l'archive qui ne correspond pas est refusé.
 */
public final class AdfDownload {

    public static final String URL = "https://dream17.abime.net/download.php?id=16";

    /** nom de fichier → SHA-1 attendu */
    static final Map<String, String> EXPECTED = new LinkedHashMap<>();

    static {
        EXPECTED.put("Project X - Special Edition 93 (1993)(Team 17)[cr Ministry](Disk 1 of 3).adf",
                "c3beb92f38befc2cea5491f20e945b926f6f338b");
        EXPECTED.put("Project X - Special Edition 93 (1993)(Team 17)[cr Ministry][t +15 Anthrox](Disk 2 of 3).adf",
                "da0ee50eabe19fcd06c01715face655db9ed2722");
        EXPECTED.put("Project X - Special Edition 93 (1993)(Team 17)[cr Ministry][t +15 Anthrox](Disk 3 of 3).adf",
                "abb2d7db0ff43d092f45aafe0c79b07aa381b9b3");
    }

    private AdfDownload() { }

    /** Dossier des disquettes : {@code -Dpx.adf}, sinon {@code ~/.projectx/adf}. */
    public static Path defaultDir() {
        String p = System.getProperty("px.adf");
        return p != null && !p.isBlank() ? Path.of(p) : Path.of(System.getProperty("user.home"), ".projectx", "adf");
    }

    /** Le dossier contient-il déjà des ADF ? (on ne télécharge que s'il n'y en a aucune) */
    public static boolean hasAdfs(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return false;
        try (Stream<Path> s = Files.list(dir)) {
            return s.anyMatch(p -> p.getFileName().toString().toLowerCase().endsWith(".adf"));
        }
    }

    /**
     * Télécharge et décompresse les 3 disquettes dans {@code dir} si aucune ADF n'y est.
     *
     * @param progress reçoit des messages d'avancement (peut être null)
     * @return true si un téléchargement a eu lieu
     */
    public static boolean ensure(Path dir, Consumer<String> progress) throws IOException {
        if (hasAdfs(dir)) return false;
        Consumer<String> say = progress != null ? progress : m -> { };
        say.accept("Téléchargement des disquettes : " + URL);
        byte[] zip = fetch(URL, say);
        Map<String, byte[]> disks = unzipAdfs(zip);
        for (var e : EXPECTED.entrySet()) {
            byte[] d = disks.get(e.getKey());
            if (d == null) throw new IOException("archive téléchargée incomplète : « " + e.getKey() + " » absente");
            String sha = sha1(d);
            if (!sha.equals(e.getValue()))
                throw new IOException("« " + e.getKey() + " » ne correspond pas à la version attendue (SHA-1 " + sha + ")");
        }
        disks.keySet().retainAll(EXPECTED.keySet());
        AdfImport.save(disks, dir);
        say.accept("Disquettes vérifiées et enregistrées dans " + dir.toAbsolutePath());
        return true;
    }

    private static byte[] fetch(String url, Consumer<String> say) throws IOException {
        HttpURLConnection http = (HttpURLConnection) URI.create(url).toURL().openConnection();
        http.setConnectTimeout(20_000);
        http.setReadTimeout(30_000);
        http.setRequestProperty("User-Agent", "projectx-se-java");
        try {
            if (http.getResponseCode() != 200) throw new IOException("réponse HTTP " + http.getResponseCode() + " pour " + url);
            long total = http.getContentLengthLong();
            ByteArrayOutputStream out = new ByteArrayOutputStream(total > 0 ? (int) total : 1 << 21);
            try (InputStream in = http.getInputStream()) {
                byte[] buf = new byte[64 * 1024];
                int n, lastPct = -1;
                long got = 0;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    got += n;
                    if (total > 0) {
                        int pct = (int) (got * 100 / total);
                        if (pct / 10 != lastPct / 10) say.accept(pct + " % (" + got / 1024 + " / " + total / 1024 + " Kio)");
                        lastPct = pct;
                    }
                }
            }
            return out.toByteArray();
        } finally {
            http.disconnect();
        }
    }

    /** Entrées .adf de l'archive, par nom de fichier (sans dossier) ; les autres entrées sont ignorées. */
    static Map<String, byte[]> unzipAdfs(byte[] zip) throws IOException {
        Map<String, byte[]> out = new LinkedHashMap<>();
        try (ZipInputStream z = new ZipInputStream(new java.io.ByteArrayInputStream(zip))) {
            ZipEntry e;
            while ((e = z.getNextEntry()) != null) {
                String name = e.getName().replace('\\', '/');
                name = name.substring(name.lastIndexOf('/') + 1);
                if (e.isDirectory() || !name.toLowerCase().endsWith(".adf")) continue;
                byte[] d = new byte[AdfSet.ADF_SIZE];
                int size = 0;
                for (int n; size < d.length && (n = z.read(d, size, d.length - size)) > 0; ) size += n;
                if (size != d.length || z.read() >= 0) throw new IOException("« " + name + " » : taille inattendue");
                out.put(name, d);
            }
        }
        return out;
    }

    static String sha1(byte[] d) {
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-1").digest(d)) hex.append(String.format("%02x", b & 0xff));
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
