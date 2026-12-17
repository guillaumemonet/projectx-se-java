package px.tools;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import px.gfx.IndexedImage;

/** Écriture des images extraites. */
final class Png {

    private Png() { }

    /** PNG indexé (palette conservée), pour l'extraction d'assets. */
    static void save(IndexedImage im, Path file) throws IOException {
        int[] palette = im.palette();
        int width = im.width(), height = im.height();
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
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) raster.setSample(x, y, 0, im.index(x, y));
        java.nio.file.Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(img, "png", file.toFile());
    }
}
