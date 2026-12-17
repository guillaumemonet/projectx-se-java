package px.gfx;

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
}
