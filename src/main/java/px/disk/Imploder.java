package px.disk;

/**
 * Décompresseur « File Imploder » (en-têtes {@code IMP!} et sa variante Team 17 {@code ATN!}).
 *
 * <p>Format : en-tête de 12 octets (magic, taille décompressée, offset de fin), flux compressé lu
 * <b>à l'envers</b>, puis une table de 0x32 octets (bits d'ancrage, littéral initial, tables de
 * distances) et une somme de contrôle. Algorithme porté de {@code ancient/IMPDecompressor}
 * (Teemu Suutari), validé sur les 3 disquettes de Project X SE'93 : tous les fichiers sortent avec
 * leur taille exacte.
 */
public final class Imploder {

    private Imploder() { }

    /** Taille du bloc compressé complet (en-tête + données + table), ou -1 si pas d'en-tête valide. */
    public static int packedSize(byte[] buf, int off) {
        if (off < 0 || off + 0x32 > buf.length) return -1;
        int addition;
        int magic = be32(buf, off);
        if (magic == 0x41544E21 /* ATN! */ || magic == 0x494D5021 /* IMP! */
                || magic == 0x4544414D /* EDAM */ || magic == 0x4D2E482E /* M.H. */) {
            addition = 7;
        } else {
            return -1;
        }
        long raw = be32(buf, off + 4) & 0xffffffffL;
        long end = be32(buf, off + 8) & 0xffffffffL;
        if ((end & 1) != 0 || end < 0xc || raw == 0 || raw > 0x1000000 || off + end + 0x32 > buf.length) return -1;
        int e = (int) end;
        int sum = addition;
        for (int i = 0; i < e + 0x2e; i += 2) sum += be16(buf, off + i);
        if (sum != be32(buf, off + e + 0x2e)) return -1;
        return e + 0x32;
    }

    /** Taille décompressée annoncée par l'en-tête en {@code off}. */
    public static int rawSize(byte[] buf, int off) {
        return be32(buf, off + 4);
    }

    /** Décompresse le bloc qui commence en {@code off}. */
    public static byte[] decompress(byte[] buf, int off) {
        if (packedSize(buf, off) < 0) throw new IllegalArgumentException("en-tête Imploder invalide en 0x" + Integer.toHexString(off));
        return new Decoder(buf, off).run();
    }

    private static final int[] LIT_LEN = {6, 10, 10, 18};
    private static final int[][] LIT_BITS = {{1, 1, 1, 1}, {2, 3, 3, 4}, {4, 5, 7, 14}};

    private static final class Decoder {
        final byte[] p;
        final int base, end, ref;
        int cur;
        int bitBuf, bitCount;

        Decoder(byte[] buf, int off) {
            p = buf;
            base = off;
            end = be32(buf, off + 8);
            ref = end;
            cur = end;
            if ((u8(end + 16) & 0x80) == 0) cur--;
            int half = u8(end + 17);
            for (int i = 0; i < 7; i++) {
                if ((half & (1 << i)) != 0) {
                    bitBuf = half >>> (i + 1);
                    bitCount = 7 - i;
                    break;
                }
            }
        }

        int u8(int rel) {
            return p[base + rel] & 0xff;
        }

        /** Les 12 premiers octets du flux sont stockés dans la table de fin (ordre « amusant »). */
        int readByte() {
            if (cur <= 0) throw new IllegalStateException("flux Imploder épuisé");
            int i = --cur;
            int src;
            if (i >= 12) src = i;
            else if (i < 4) src = ref + i + 8;
            else if (i < 8) src = ref + i;
            else src = ref + i - 8;
            return u8(src);
        }

        int bits(int n) {
            if (n == 0) return 0;
            while (bitCount < n) {
                bitBuf = (bitBuf << 8) | readByte();
                bitCount += 8;
            }
            bitCount -= n;
            return (bitBuf >>> bitCount) & ((1 << n) - 1);
        }

        /** 0→0, 10→1, 110→2, 1110→3, 11110→4, 11111→5. */
        int lld() {
            int v = 0;
            while (v < 4 && bits(1) == 1) v++;
            if (v == 4) return 4 + bits(1);
            return v;
        }

        int lld2() {
            return bits(1) == 0 ? 0 : 1 + bits(1);
        }

        byte[] run() {
            int rawSize = be32(p, base + 4);
            int[][] dv = new int[2][4];
            for (int i = 0; i < 8; i++) dv[i >> 2][i & 3] = be16(p, base + end + 18 + i * 2);
            int[][] db = new int[3][4];
            for (int i = 0; i < 12; i++) db[i >> 2][i & 3] = u8(end + 34 + i);

            byte[] out = new byte[rawSize];
            int o = rawSize;
            int lit = be32(p, base + end + 12);
            while (true) {
                if (lit < 0 || lit > o) throw new IllegalStateException("littéral hors limites");
                for (int k = 0; k < lit; k++) out[--o] = (byte) readByte();
                if (o == 0) break;
                int i0 = lld();
                int sel = Math.min(i0, 3);
                int count = i0 + 2;
                if (count == 6) count += bits(3);
                else if (count == 7) {
                    count = readByte();
                    if (count == 0) throw new IllegalStateException("longueur nulle");
                }
                int i1 = lld2();
                lit = i1 == 2 ? LIT_LEN[sel] : i1 * 2;
                lit += bits(LIT_BITS[i1][sel]);
                int i2 = lld2();
                int dist = 1 + (i2 != 0 ? dv[i2 - 1][sel] : 0) + bits(db[i2][sel]);
                if (count > o || o - 1 + dist >= rawSize) {
                    throw new IllegalStateException("copie hors limites");
                }
                for (int k = 0; k < count; k++) {
                    o--;
                    out[o] = out[o + dist];
                }
            }
            return out;
        }
    }

    static int be32(byte[] b, int o) {
        return ((b[o] & 0xff) << 24) | ((b[o + 1] & 0xff) << 16) | ((b[o + 2] & 0xff) << 8) | (b[o + 3] & 0xff);
    }

    static int be16(byte[] b, int o) {
        return ((b[o] & 0xff) << 8) | (b[o + 1] & 0xff);
    }
}
