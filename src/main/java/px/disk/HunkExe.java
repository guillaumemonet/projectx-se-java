package px.disk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exécutable AmigaDOS (format « hunk ») : segments CODE/DATA/BSS et leurs relocations.
 *
 * <p>Sur les disquettes de Project X, l'exécutable d'un niveau est coupé en deux fichiers :
 * le premier contient l'en-tête et les hunks 0-1, le second (qui commence directement par
 * {@code HUNK_DATA}) les hunks 2-3. On peut donc enchaîner plusieurs morceaux.
 *
 * <p>Les adresses vues dans le code sont des offsets dans un hunk ; {@link #targetHunk} dit vers
 * quel hunk pointe un mot long relogé.
 */
public final class HunkExe {

    public static final int HUNK_HEADER = 0x3F3, HUNK_CODE = 0x3E9, HUNK_DATA = 0x3EA, HUNK_BSS = 0x3EB,
            HUNK_RELOC32 = 0x3EC, HUNK_END = 0x3F2;

    /** Un segment : contenu dans {@code file} à partir de {@code offset} (null pour un BSS). */
    public static final class Hunk {
        public final int index, type, size;
        public final byte[] file;
        public final int offset;
        /** hunk cible → offsets (dans ce hunk) des mots longs à reloger */
        public final Map<Integer, int[]> relocs = new HashMap<>();

        Hunk(int index, int type, int size, byte[] file, int offset) {
            this.index = index;
            this.type = type;
            this.size = size;
            this.file = file;
            this.offset = offset;
        }

        public int u16(int at) {
            return Bytes.u16(file, offset + at);
        }

        public int s32(int at) {
            return Bytes.s32(file, offset + at);
        }

        public byte[] copy(int at, int len) {
            return java.util.Arrays.copyOfRange(file, offset + at, offset + at + len);
        }

        /** Cherche une suite d'octets dans le hunk, renvoie l'offset dans le hunk ou -1. */
        public int find(byte[] needle, int from) {
            int o = Bytes.indexOf(file, needle, offset + from);
            return o >= 0 && o + needle.length <= offset + size ? o - offset : -1;
        }
    }

    public final int[] sizes;
    public final List<Hunk> hunks = new ArrayList<>();
    private final Map<Integer, Map<Integer, Integer>> relocIndex = new HashMap<>();

    /**
     * @param parts le fichier qui commence par HUNK_HEADER, puis les fichiers de suite éventuels
     */
    public HunkExe(byte[]... parts) {
        byte[] f = parts[0];
        if (Bytes.s32(f, 0) != HUNK_HEADER) throw new IllegalArgumentException("pas un exécutable AmigaDOS");
        if (Bytes.s32(f, 4) != 0) throw new IllegalArgumentException("noms de bibliothèques résidentes non gérés");
        int first = Bytes.s32(f, 12), last = Bytes.s32(f, 16);
        int n = last - first + 1;
        sizes = new int[n];
        for (int i = 0; i < n; i++) sizes[i] = (Bytes.s32(f, 20 + 4 * i) & 0x3FFFFFFF) * 4;
        int pos = 20 + 4 * n;
        int part = 0;
        int index = 0;
        while (index < n) {
            if (pos >= f.length) {
                if (++part >= parts.length) break;          // suite absente
                f = parts[part];
                pos = 0;
            }
            int type = Bytes.s32(f, pos) & 0x3FFFFFFF;
            pos += 4;
            switch (type) {
                case HUNK_CODE, HUNK_DATA -> {
                    int len = Bytes.s32(f, pos) * 4;
                    pos += 4;
                    hunks.add(new Hunk(index, type, len, f, pos));
                    pos += len;
                }
                case HUNK_BSS -> {
                    hunks.add(new Hunk(index, type, Bytes.s32(f, pos) * 4, null, 0));
                    pos += 4;
                }
                case HUNK_RELOC32 -> {
                    Hunk h = hunks.get(hunks.size() - 1);
                    while (true) {
                        int count = Bytes.s32(f, pos);
                        pos += 4;
                        if (count == 0) break;
                        int target = Bytes.s32(f, pos);
                        pos += 4;
                        int[] offs = new int[count];
                        for (int k = 0; k < count; k++) offs[k] = Bytes.s32(f, pos + 4 * k);
                        pos += 4 * count;
                        h.relocs.put(target, offs);
                        Map<Integer, Integer> idx = relocIndex.computeIfAbsent(h.index, k -> new HashMap<>());
                        for (int o : offs) idx.put(o, target);
                    }
                }
                case HUNK_END -> index++;
                default -> throw new IllegalArgumentException("hunk inconnu 0x" + Integer.toHexString(type));
            }
        }
    }

    public Hunk hunk(int i) {
        for (Hunk h : hunks) if (h.index == i) return h;
        return null;
    }

    /** Hunk visé par le mot long relogé situé en {@code offset} du hunk {@code from}, ou -1 s'il n'est pas relogé. */
    public int targetHunk(int from, int offset) {
        Map<Integer, Integer> m = relocIndex.get(from);
        Integer t = m == null ? null : m.get(offset);
        return t == null ? -1 : t;
    }

    /** Vrai si {@code data} est la suite d'un exécutable : commence par HUNK_DATA/HUNK_CODE de la taille {@code size}. */
    public static boolean isContinuation(byte[] data, int size) {
        if (data.length < 8) return false;
        int t = Bytes.s32(data, 0);
        return (t == HUNK_DATA || t == HUNK_CODE) && Bytes.s32(data, 4) * 4 == size;
    }
}
