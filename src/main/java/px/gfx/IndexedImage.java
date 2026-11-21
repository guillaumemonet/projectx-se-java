package px.gfx;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Image indexée façon Amiga : un indice de couleur par pixel + sa palette (0xRRGGBB).
 * Les fondus et les changements de palette se font sur la palette, comme sur la machine d'origine.
 */
public record IndexedImage(int width, int height, byte[] pixels, int[] palette) {

    public int index(int x, int y) {
        return pixels[y * width + x] & 0xff;
    }

    public IndexedImage withPalette(int[] pal) {
        return new IndexedImage(width, height, pixels, pal);
    }

    /** Sous-image (les parties hors de l'image restent à 0). */
    public IndexedImage crop(int x, int y, int w, int h) {
        byte[] px = new byte[Math.max(1, w) * Math.max(1, h)];
        for (int yy = 0; yy < h; yy++) {
            int sy = y + yy;
            if (sy < 0 || sy >= height) continue;
            for (int xx = 0; xx < w; xx++) {
                int sx = x + xx;
                if (sx >= 0 && sx < width) px[yy * w + xx] = pixels[sy * width + sx];
            }
        }
        return new IndexedImage(Math.max(1, w), Math.max(1, h), px, palette);
    }

    /** PNG indexé (palette conservée), pour l'extraction d'assets. */
    public void savePng(Path file) throws IOException {
        int n = Math.max(2, palette.length);
        byte[] r = new byte[n], g = new byte[n], b = new byte[n];
        for (int i = 0; i < palette.length; i++) {
            r[i] = (byte) (palette[i] >> 16);
            g[i] = (byte) (palette[i] >> 8);
            b[i] = (byte) palette[i];
        }
        int bits = n <= 2 ? 1 : n <= 4 ? 2 : n <= 16 ? 4 : 8;
        IndexColorModel cm = new IndexColorModel(bits, n, r, g, b);
        BufferedImage img = new BufferedImage(width, height, bits == 8 ? BufferedImage.TYPE_BYTE_INDEXED : BufferedImage.TYPE_BYTE_BINARY, cm);
        var raster = img.getRaster();
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) raster.setSample(x, y, 0, index(x, y));
        java.nio.file.Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(img, "png", file.toFile());
    }
}
