package px.disk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Les 3 disquettes de Project X (Special Edition '93) et tous les fichiers qu'elles contiennent.
 *
 * <p>Les disquettes ne sont pas au format AmigaDOS (le bloc racine est rempli de données) : Team 17
 * charge les fichiers par pistes avec son propre chargeur. Il n'y a pas de répertoire ; chaque fichier
 * est un bloc Imploder ({@code ATN!}) aligné sur un secteur. On les retrouve donc en cherchant les
 * en-têtes dont la somme de contrôle est juste, puis on recommence dans chaque fichier décompressé
 * (plusieurs exécutables embarquent eux-mêmes des blocs compressés : décors, cartes, sous-programmes).
 */
public final class AdfSet {

    public static final int ADF_SIZE = 901120;

    private final Path[] adfs = new Path[3];
    private final List<PackedFile> files = new ArrayList<>();
    private final byte[][] raw = new byte[3][];

    private AdfSet() { }

    /**
     * Charge les 3 ADF d'un répertoire. Le numéro de disquette est pris dans le nom
     * (« Disk 1 of 3 », « disk1 », « px1.adf »…) ; à défaut, l'ordre alphabétique.
     */
    public static AdfSet load(Path dir) throws IOException {
        List<Path> list;
        try (Stream<Path> s = Files.list(dir)) {
            list = s.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".adf")).sorted().toList();
        }
        if (list.size() < 3) {
            throw new IOException("3 fichiers .adf attendus dans " + dir.toAbsolutePath() + ", trouvé " + list.size());
        }
        return load(list);
    }

    /** Charge 3 ADF données une à une, numérotées de la même façon. */
    static AdfSet load(List<Path> list) throws IOException {
        AdfSet set = new AdfSet();
        Pattern num = Pattern.compile("(?i)(?:disk|disque|df)\\s*([123])|([123])\\s*of\\s*3|([123])\\.adf$");
        List<Path> unnumbered = new ArrayList<>();
        for (Path p : list) {
            Matcher m = num.matcher(p.getFileName().toString());
            int n = -1;
            if (m.find()) {
                for (int g = 1; g <= 3; g++) if (m.group(g) != null) n = Integer.parseInt(m.group(g));
            }
            if (n >= 1 && n <= 3 && set.adfs[n - 1] == null) set.adfs[n - 1] = p; else unnumbered.add(p);
        }
        for (int i = 0; i < 3; i++) if (set.adfs[i] == null && !unnumbered.isEmpty()) set.adfs[i] = unnumbered.remove(0);
        for (int i = 0; i < 3; i++) set.add(i, set.adfs[i].getFileName().toString(), Files.readAllBytes(set.adfs[i]));
        return set;
    }

    /** Les 3 disquettes déjà lues (fournies par le lanceur commun, par exemple), dans l'ordre. */
    public static AdfSet of(byte[] disk1, byte[] disk2, byte[] disk3) throws IOException {
        AdfSet set = new AdfSet();
        byte[][] d = {disk1, disk2, disk3};
        for (int i = 0; i < 3; i++) set.add(i, "disquette " + (i + 1), d[i]);
        return set;
    }

    private void add(int i, String name, byte[] d) throws IOException {
        if (d.length != ADF_SIZE) {
            throw new IOException(name + " : taille " + d.length + ", une ADF fait " + ADF_SIZE + " octets");
        }
        raw[i] = d;
        scan(i + 1, "d" + (i + 1), d, 0);
    }

    private void scan(int disk, String prefix, byte[] data, int depth) {
        byte[] atn = {'A', 'T', 'N', '!'};
        byte[] imp = {'I', 'M', 'P', '!'};
        for (byte[] magic : new byte[][]{atn, imp}) {
            int o = 0;
            while ((o = Bytes.indexOf(data, magic, o)) >= 0) {
                int packed = Imploder.packedSize(data, o);
                if (packed > 0) {
                    try {
                        byte[] raw = Imploder.decompress(data, o);
                        String path = prefix + "_" + String.format(depth == 0 ? "%06x" : "%x", o);
                        files.add(new PackedFile(disk, path, o, packed, raw));
                        if (depth < 3) scan(disk, path, raw, depth + 1);
                        o += packed;
                        continue;
                    } catch (RuntimeException ex) {
                        System.err.println("[px] bloc illisible " + prefix + "@" + Integer.toHexString(o) + " : " + ex.getMessage());
                    }
                }
                o++;
            }
        }
    }

    public List<PackedFile> files() {
        return files;
    }

    /** Contenu brut d'une disquette (901 120 octets). */
    public byte[] raw(int disk) {
        return raw[disk - 1];
    }

    /** Fichier d'origine de la disquette, ou null si elle a été fournie en mémoire. */
    public Path adf(int disk) {
        return adfs[disk - 1];
    }

    /** Fichier par chemin d'origine ({@code d1_0ba800}…), ou null. */
    public PackedFile byPath(String path) {
        for (PackedFile f : files) if (f.path().equals(path)) return f;
        return null;
    }
}
