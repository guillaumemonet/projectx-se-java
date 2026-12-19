package px.disk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Dossier des disquettes sur PC : {@code -Dpx.adf}, sinon {@code ~/.projectx/adf}. C'est là que le
 * lanceur commun (amiga-port-kit) range les disquettes importées ou téléchargées, et que les tests
 * vont les lire.
 */
public final class AdfDir {

    private AdfDir() { }

    public static Path defaultDir() {
        String p = System.getProperty("px.adf");
        return p != null && !p.isBlank() ? Path.of(p) : Path.of(System.getProperty("user.home"), ".projectx", "adf");
    }

    /** Le dossier contient-il des ADF ? */
    public static boolean hasAdfs(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return false;
        try (Stream<Path> s = Files.list(dir)) {
            return s.anyMatch(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".adf"));
        }
    }
}
