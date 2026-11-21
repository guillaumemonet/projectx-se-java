package px.gfx;

/**
 * Conversion des plans de bits Amiga en pixels « chunky ».
 *
 * <p>Deux organisations courantes : plans consécutifs (tout le plan 0, puis tout le plan 1…, ce que
 * Project X utilise pour ses écrans fixes) et entrelacé par ligne (ligne 0 plan 0, ligne 0 plan 1…).
 */
public final class Planar {

    private Planar() { }

    /** Plans consécutifs de {@code bytesPerRow * height} octets chacun. */
    public static byte[] planeSequential(byte[] src, int off, int width, int height, int planes, int bytesPerRow) {
        int planeSize = bytesPerRow * height;
        byte[] out = new byte[width * height];
        for (int p = 0; p < planes; p++) {
            int bit = 1 << p;
            int base = off + p * planeSize;
            for (int y = 0; y < height; y++) {
                int row = base + y * bytesPerRow;
                int dst = y * width;
                for (int x = 0; x < width; x++) {
                    if ((src[row + (x >> 3)] & (0x80 >> (x & 7))) != 0) out[dst + x] |= (byte) bit;
                }
            }
        }
        return out;
    }

    public static byte[] planeSequential(byte[] src, int off, int width, int height, int planes) {
        return planeSequential(src, off, width, height, planes, width / 8);
    }

    /** Entrelacé par ligne : chaque ligne contient successivement ses {@code planes} plans. */
    public static byte[] lineInterleaved(byte[] src, int off, int width, int height, int planes) {
        int bpr = width / 8;
        byte[] out = new byte[width * height];
        for (int y = 0; y < height; y++) {
            for (int p = 0; p < planes; p++) {
                int row = off + (y * planes + p) * bpr;
                int bit = 1 << p;
                for (int x = 0; x < width; x++) {
                    if ((src[row + (x >> 3)] & (0x80 >> (x & 7))) != 0) out[y * width + x] |= (byte) bit;
                }
            }
        }
        return out;
    }
}
