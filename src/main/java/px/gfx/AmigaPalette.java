package px.gfx;

import px.disk.Bytes;

/** Palettes OCS : mots 12 bits 0x0RGB, convertis en 0xRRGGBB. */
public final class AmigaPalette {

    private AmigaPalette() { }

    public static int rgb12(int w) {
        int r = (w >> 8) & 15, g = (w >> 4) & 15, b = w & 15;
        return (r * 17) << 16 | (g * 17) << 8 | b * 17;
    }

    public static int[] read(byte[] d, int off, int count) {
        int[] p = new int[count];
        for (int i = 0; i < count; i++) p[i] = rgb12(Bytes.u16(d, off + i * 2));
        return p;
    }

    /** Extra Half-Brite : les couleurs 32..63 sont les 32 premières à demi-intensité (composantes 4 bits >> 1). */
    public static int[] extraHalfBrite(int[] pal32) {
        int[] p = new int[64];
        for (int i = 0; i < 32; i++) {
            int c = i < pal32.length ? pal32[i] : 0;
            p[i] = c;
            int r = ((c >> 16) & 255) / 17 >> 1, g = ((c >> 8) & 255) / 17 >> 1, b = (c & 255) / 17 >> 1;
            p[i + 32] = (r * 17) << 16 | (g * 17) << 8 | b * 17;
        }
        return p;
    }

    /** Fondu au noir façon Amiga : chaque composante 4 bits multipliée par level/16. */
    public static int[] fade(int[] pal, int level16) {
        int l = Math.max(0, Math.min(16, level16));
        int[] out = new int[pal.length];
        for (int i = 0; i < pal.length; i++) {
            int c = pal[i];
            int r = ((c >> 16) & 255) / 17 * l / 16, g = ((c >> 8) & 255) / 17 * l / 16, b = (c & 255) / 17 * l / 16;
            out[i] = (r * 17) << 16 | (g * 17) << 8 | b * 17;
        }
        return out;
    }

    /** Vrai si les {@code count} mots en {@code off} ressemblent à une palette OCS (aucun bit au-delà de 0x0FFF). */
    public static boolean plausible(byte[] d, int off, int count) {
        if (off < 0 || off + count * 2 > d.length) return false;
        for (int i = 0; i < count; i++) if ((Bytes.u16(d, off + i * 2) & 0xF000) != 0) return false;
        return true;
    }
}
