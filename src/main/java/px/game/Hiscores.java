package px.game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import px.data.ProjectXData;
import px.disk.Bytes;

/**
 * Table des meilleurs scores, telle que le chargeur d'origine la garde en mémoire à {@link #ADDRESS}
 * (160 octets) : 10 × (score, vaisseau) en mots longs, puis 10 noms de 8 caractères. Le programme des
 * meilleurs scores (dans l'exécutable du menu) la lit et la met à jour lui-même.
 *
 * <p>Valeurs de départ : celles du chargeur sur la disquette 1. Sauvegarde en JSON dans
 * {@code ~/.projectx/hiscores.json} (ou {@code -Dpx.hiscores=fichier}).
 */
public final class Hiscores {

    public static final int ADDRESS = 0x47ec, SIZE = 0xa0, COUNT = 10, NAME = 8;

    public record Entry(int score, int craft, String name) { }

    private static Hiscores current;

    private final List<Entry> entries = new ArrayList<>();

    private Hiscores() { }

    /** Table de la session (chargée du fichier, sinon celle du chargeur d'origine). */
    public static synchronized Hiscores get(ProjectXData data) {
        if (current == null) {
            current = fromBytes(data.loaderImage(), ADDRESS);
            Path f = file();
            if (Files.exists(f)) {
                try {
                    Hiscores loaded = parse(new String(Files.readAllBytes(f), StandardCharsets.UTF_8));
                    if (loaded.entries.size() == COUNT) current = loaded;
                    else System.err.println("ATTENTION : " + f + " incomplet, table d'origine utilisée");
                } catch (IOException | RuntimeException ex) {
                    System.err.println("ATTENTION : meilleurs scores illisibles (" + f + ") : " + ex.getMessage());
                }
            }
        }
        return current;
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }

    /** Plus petit score de la table : il faut au moins cela pour y entrer. */
    public int lowest() {
        return entries.get(COUNT - 1).score();
    }

    public static Hiscores fromBytes(byte[] mem, int at) {
        Hiscores h = new Hiscores();
        for (int i = 0; i < COUNT; i++) {
            int score = Bytes.s32(mem, at + i * 8), craft = Bytes.s32(mem, at + i * 8 + 4);
            String name = new String(mem, at + 0x50 + i * NAME, NAME, StandardCharsets.ISO_8859_1);
            h.entries.add(new Entry(score, craft, name.stripTrailing()));
        }
        return h;
    }

    public void writeTo(byte[] mem, int at) {
        for (int i = 0; i < COUNT; i++) {
            Entry e = entries.get(i);
            putLong(mem, at + i * 8, e.score());
            putLong(mem, at + i * 8 + 4, e.craft());
            String n = (e.name() + " ".repeat(NAME)).substring(0, NAME);
            byte[] b = n.getBytes(StandardCharsets.ISO_8859_1);
            System.arraycopy(b, 0, mem, at + 0x50 + i * NAME, NAME);
        }
    }

    /** Remplace la table de la session par celle que le programme a laissée en mémoire, et l'enregistre. */
    public static synchronized void update(ProjectXData data, byte[] mem, int at) {
        Hiscores h = fromBytes(mem, at);
        current = h;
        Path f = file();
        try {
            Files.createDirectories(f.getParent());
            Files.write(f, h.toJson().getBytes(StandardCharsets.UTF_8));
            System.out.println("[px] meilleurs scores enregistrés : " + f);
        } catch (IOException ex) {
            System.err.println("ATTENTION : meilleurs scores non enregistrés (" + f + ") : " + ex.getMessage());
        }
    }

    /** Mémoire basse du chargeur avec la table courante en place. */
    public static byte[] lowMemory(ProjectXData data) {
        byte[] image = new byte[Machine.LOW_MEMORY];
        byte[] loader = data.loaderImage();
        System.arraycopy(loader, 0, image, 0, Math.min(loader.length, image.length));
        get(data).writeTo(image, ADDRESS);
        return image;
    }

    static Path file() {
        String p = System.getProperty("px.hiscores");
        return p != null ? Path.of(p) : Path.of(System.getProperty("user.home"), ".projectx", "hiscores.json");
    }

    String toJson() {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            sb.append(String.format("  {\"score\": %d, \"craft\": %d, \"name\": \"%s\"}%s%n",
                    e.score(), e.craft(), e.name().replace("\\", "\\\\").replace("\"", "\\\""), i < entries.size() - 1 ? "," : ""));
        }
        return sb.append("]\n").toString();
    }

    private static final Pattern ENTRY = Pattern.compile(
            "\\{\\s*\"score\"\\s*:\\s*(-?\\d+)\\s*,\\s*\"craft\"\\s*:\\s*(-?\\d+)\\s*,\\s*\"name\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"\\s*\\}");

    static Hiscores parse(String json) {
        Hiscores h = new Hiscores();
        Matcher m = ENTRY.matcher(json);
        while (m.find() && h.entries.size() < COUNT) {
            String name = m.group(3).replace("\\\"", "\"").replace("\\\\", "\\");
            h.entries.add(new Entry(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), name));
        }
        return h;
    }

    private static void putLong(byte[] b, int o, int v) {
        b[o] = (byte) (v >> 24);
        b[o + 1] = (byte) (v >> 16);
        b[o + 2] = (byte) (v >> 8);
        b[o + 3] = (byte) v;
    }
}
