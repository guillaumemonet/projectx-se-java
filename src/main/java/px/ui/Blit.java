package px.ui;

import java.util.Arrays;
import px.gfx.IndexedImage;

/** Dessin d'images indexées dans le tampon 640×512 avec une palette donnée (fondus = palette modifiée). */
public final class Blit {

    private Blit() { }

    public static void clear(int[] fb) {
        Arrays.fill(fb, 0);
    }

    /**
     * Affiche une image plein écran : 320 de large → ×2 horizontalement, 256 de haut → ×2 verticalement.
     */
    public static void fullscreen(int[] fb, IndexedImage im, int[] pal) {
        java.util.Arrays.fill(fb, 0);
        int sx = GameWindow.WIDTH / im.width(), sy = GameWindow.BASE_HEIGHT / im.height();
        byte[] px = im.pixels();
        for (int y = 0; y < GameWindow.BASE_HEIGHT; y++) {
            int row = (y / sy) * im.width();
            int o = (y + GameWindow.Y0) * GameWindow.WIDTH;
            for (int x = 0; x < GameWindow.WIDTH; x++) fb[o + x] = pal[px[row + x / sx] & 0xff];
        }
    }

    /**
     * Dessine une zone de {@code src} (coordonnées hires 640×256) en {@code (dx,dy)} ; l'indice 0 est
     * transparent. {@code remap} (facultatif) change les couleurs, pour la ligne sélectionnée par ex.
     */
    public static void spriteHires(int[] fb, IndexedImage src, int sx, int sy, int w, int h, int dx, int dy, int[] pal) {
        for (int y = 0; y < h; y++) {
            int ty = dy + y;
            if (ty < 0 || ty >= 256) continue;
            for (int x = 0; x < w; x++) {
                int tx = dx + x;
                if (tx < 0 || tx >= 640) continue;
                int c = src.index(sx + x, sy + y);
                if (c == 0) continue;
                int rgb = pal[c];
                fb[(ty * 2 + GameWindow.Y0) * 640 + tx] = rgb;
                fb[(ty * 2 + 1 + GameWindow.Y0) * 640 + tx] = rgb;
            }
        }
    }
}
