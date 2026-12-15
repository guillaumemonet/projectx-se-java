package px.disk;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Récupère les disquettes du jeu quand le dossier des ADF n'en contient pas : archive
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
        Files.createDirectories(dir);
        for (var e : EXPECTED.entrySet()) {
            Path tmp = dir.resolve(e.getKey() + ".part");
            Files.write(tmp, disks.get(e.getKey()));
            Files.move(tmp, dir.resolve(e.getKey()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        say.accept("Disquettes vérifiées et enregistrées dans " + dir.toAbsolutePath());
        return true;
    }

    private static byte[] fetch(String url, Consumer<String> say) throws IOException {
        HttpClient http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofMinutes(2))
                .header("User-Agent", "projectx-se-java")
                .GET().build();
        try {
            HttpResponse<InputStream> r = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
            if (r.statusCode() != 200) throw new IOException("réponse HTTP " + r.statusCode() + " pour " + url);
            long total = r.headers().firstValueAsLong("Content-Length").orElse(-1);
            ByteArrayOutputStream out = new ByteArrayOutputStream(total > 0 ? (int) total : 1 << 21);
            try (InputStream in = r.body()) {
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
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("téléchargement interrompu", ex);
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
                byte[] d = z.readNBytes(AdfSet.ADF_SIZE + 1);
                if (d.length != AdfSet.ADF_SIZE) throw new IOException("« " + name + " » : taille inattendue");
                out.put(name, d);
            }
        }
        return out;
    }

    static String sha1(byte[] d) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(d));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
