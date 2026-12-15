package px.reference;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.zip.CRC32;

/**
 * Trace de référence d'un scénario : ce que le programme d'origine faisait, relevé sur l'interpréteur 68000
 * que le projet embarquait jusqu'à ce que tout soit traduit en Java (dernier commit avec lui : 41efcdf).
 *
 * <p>Une trace ne contient aucune donnée du jeu : la graine du hasard, la trame et le code de sortie, et une
 * somme CRC-32 cumulée de la mémoire surveillée tous les {@value #BLOCK} trames. Le moteur Java, avec les
 * mêmes commandes, doit retrouver les mêmes sommes.
 */
final class Trace {

    static final int BLOCK = 50;

    /** trame où la graine est posée, et ses 8 octets (null : programme sans hasard) */
    int seedFrame = -1;
    byte[] seed;
    /** trames jouées ; le programme a-t-il fini, et avec quel code */
    int frames;
    boolean finished;
    int code;
    /** trames au repos (donc comparées) */
    int rested;
    final List<Integer> sums = new ArrayList<>();

    private final CRC32 crc = new CRC32();

    /** Une trame de plus : au repos ou non, et la mémoire surveillée ({début, longueur}) si elle l'est. */
    void frame(boolean rest, byte[] ram, int[][] watch, int[] chips) {
        crc.update(rest ? 1 : 0);
        if (rest) {
            rested++;
            for (int[] w : watch) crc.update(ram, w[0], w[1]);
            if (chips != null) for (int c : chips) { crc.update(c >>> 8); crc.update(c); }
        }
        if (++frames % BLOCK == 0) sums.add((int) crc.getValue());
    }

    void end(boolean finished, int code) {
        if (frames % BLOCK != 0) sums.add((int) crc.getValue());
        this.finished = finished;
        this.code = finished ? code : 0;
    }

    /** Première différence avec la référence, ou null. */
    String difference(Trace ref) {
        for (int i = 0; i < Math.min(sums.size(), ref.sums.size()); i++)
            if (!sums.get(i).equals(ref.sums.get(i)))
                return "état différent de l'original entre les trames " + i * BLOCK + " et " + (Math.min(frames, (i + 1) * BLOCK) - 1);
        if (frames != ref.frames) return frames + " trames au lieu de " + ref.frames;
        if (finished != ref.finished) return "fini : " + finished + " au lieu de " + ref.finished;
        if (code != ref.code) return "code de sortie " + code + " au lieu de " + ref.code;
        return null;
    }

    void write(Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        if (seed != null) {
            sb.append("graine.trame=").append(seedFrame).append("\ngraine=");
            for (byte b : seed) sb.append(String.format("%02x", b & 0xff));
            sb.append('\n');
        }
        sb.append("trames=").append(frames).append("\nrepos=").append(rested).append("\nfini=").append(finished)
                .append("\ncode=").append(code).append("\nsommes=");
        for (int i = 0; i < sums.size(); i++) sb.append(i % 12 == 0 ? " \\\n " : " ").append(String.format("%08x", sums.get(i)));
        Files.createDirectories(file.getParent());
        Files.writeString(file, sb.append('\n').toString(), StandardCharsets.UTF_8);
    }

    static Trace read(String name) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Trace.class.getResourceAsStream("/reference/" + name + ".properties")) {
            if (in == null) throw new IOException("trace de référence absente : " + name);
            p.load(in);
        }
        Trace t = new Trace();
        if (p.containsKey("graine")) {
            t.seedFrame = Integer.parseInt(p.getProperty("graine.trame"));
            t.seed = java.util.HexFormat.of().parseHex(p.getProperty("graine"));
        }
        t.frames = Integer.parseInt(p.getProperty("trames"));
        t.rested = Integer.parseInt(p.getProperty("repos"));
        t.finished = Boolean.parseBoolean(p.getProperty("fini"));
        t.code = Integer.parseInt(p.getProperty("code"));
        Arrays.stream(p.getProperty("sommes").trim().split("\\s+")).filter(s -> !s.isEmpty())
                .forEach(s -> t.sums.add(Integer.parseUnsignedInt(s, 16)));
        return t;
    }
}
