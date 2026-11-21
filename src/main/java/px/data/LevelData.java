package px.data;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import px.disk.AdfSet;
import px.disk.Bytes;
import px.disk.HunkExe;
import px.disk.PackedFile;
import px.gfx.AmigaPalette;
import px.gfx.IndexedImage;
import px.gfx.Planar;

/**
 * Un niveau de Project X, lu dans son exécutable (relevé et vérifié sur le niveau 1).
 *
 * <ul>
 *   <li><b>Tuiles du décor</b> : planche 320×512, 5 plans consécutifs = 640 tuiles 16×16. Le code
 *       construit la table des 640 adresses par {@code move.l #base,d2 / move.l #20,d1} : on relit
 *       {@code base} dans le code.</li>
 *   <li><b>Carte</b> : bloc Team 17 « T7MP » embarqué (chunks XBLK, YBLK, PALA…, BODY). BODY = une
 *       grille de mots ; les 10 bits bas sont le numéro de tuile, les bits hauts des attributs.</li>
 *   <li><b>Palette</b> : chunk PALA (nom du fichier d'origine sur 64 octets, puis 32 couleurs OCS).
 *       Couleurs 0-7 : tirs, explosions, sprites ; 8-31 : décor.</li>
 *   <li><b>Planches de sprites</b> : blocs Imploder imbriqués de 102 400 octets, 320×512, 5 plans
 *       (ennemis, puis boss).</li>
 *   <li><b>Autres planches</b> (tirs, textes, explosions) : le code les prépare avec
 *       {@code lea src,a0 / lea masque,a1 / move.l #plans,d0 / move.l #320,d1 / move.l #hauteur,d2}.</li>
 *   <li><b>Bruitages</b> : entrées de 18 octets {@code dc.l échantillon / dc.w longueur(mots),
 *       volume, période / dc.l durée / dc.l 0}.</li>
 * </ul>
 */
public final class LevelData {

    /**
     * Une planche. {@code hunk}/{@code offset} : où le code la voit (-1 pour une planche compressée
     * à part, décompressée à l'exécution dans un tampon du BSS).
     */
    public record Sheet(String name, IndexedImage image, int hunk, int offset) { }

    /**
     * Une image d'une planche : rectangle {@code x,y,w,h} et point chaud (décalage d'affichage).
     * Lu dans les tables sources du code (6 mots par image, cf. {@link #frameSets}).
     */
    public record Frame(int x, int y, int w, int h, int hotX, int hotY) { }

    /** Les images d'une planche, dans l'ordre de la table du jeu (les animations s'y réfèrent par numéro). */
    public record FrameSet(Sheet sheet, List<Frame> frames) { }

    /** Un bruitage : échantillon 8 bits signé, joué à la période Paula donnée. */
    public record Sound(int index, byte[] data, int volume, int period) {
        public int sampleRate() {
            return (int) Math.round(3546895.0 / period);
        }
    }

    public final int number;
    public final HunkExe exe;
    public final int mapWidth, mapHeight;
    /** carte : un mot par case, ligne par ligne */
    public final int[] map;
    public final int[] palette;
    public final IndexedImage tiles;
    public final List<Sheet> sheets = new ArrayList<>();
    public final List<Sound> sounds = new ArrayList<>();
    public final String originalTileFile;
    /** offset, dans le hunk 0, des données BODY de la carte (le jeu y pointe pendant le défilement) */
    public final int mapBodyOffset;

    LevelData(int number, PackedFile main, PackedFile continuation, AdfSet disks) {
        this.number = number;
        this.exe = continuation == null ? new HunkExe(main.data()) : new HunkExe(main.data(), continuation.data());
        HunkExe.Hunk code = exe.hunk(0);

        // --- carte T7MP
        int t7 = code.find("T7MP".getBytes(StandardCharsets.ISO_8859_1), 0);
        if (t7 < 0) throw new IllegalStateException("niveau " + number + " : carte T7MP introuvable");
        Map<String, int[]> chunks = new LinkedHashMap<>();   // nom → {offset des données, longueur}
        int o = t7;
        while (o + 8 <= code.size) {
            String tag = new String(code.copy(o, 4), StandardCharsets.ISO_8859_1);
            int len = code.s32(o + 4);
            if (!tag.chars().allMatch(c -> c >= '0' && c <= 'Z') || len < 0) break;
            chunks.put(tag, new int[]{o + 8, len});
            o += 8 + len;
            if (tag.equals("BODY")) break;
        }
        mapWidth = code.s32(chunks.get("XBLK")[0]);
        mapHeight = code.s32(chunks.get("YBLK")[0]);
        int body = chunks.get("BODY")[0];
        mapBodyOffset = body;
        map = new int[mapWidth * mapHeight];
        for (int i = 0; i < map.length; i++) map[i] = code.u16(body + 2 * i);
        int pala = chunks.get("PALA")[0];
        originalTileFile = new String(code.copy(chunks.get("IFFP")[0], 64), StandardCharsets.ISO_8859_1).replaceAll("\u0000.*", "");
        palette = runtimePalette(code.copy(pala + 0x40, 64));

        // --- tuiles : move.l #base,d2 ; move.l #20,d1
        int base = -1;
        for (int p = 0; p + 12 <= code.size; p += 2) {
            if (code.u16(p) == 0x243C && code.u16(p + 6) == 0x223C && code.s32(p + 8) == 20 && exe.targetHunk(0, p + 2) == 0) {
                base = code.s32(p + 2);
                break;
            }
        }
        if (base < 0) throw new IllegalStateException("niveau " + number + " : table des tuiles introuvable");
        tiles = new IndexedImage(320, 512, Planar.planeSequential(code.file, code.offset + base, 320, 512, 5), palette);

        // --- planches de sprites : blocs imbriqués de 102 400 octets, dans l'ordre du fichier
        List<PackedFile> nested = new ArrayList<>();
        for (PackedFile f : disks.files()) {
            if (f.path().startsWith(main.path() + "_") && f.data().length == 320 * 512 * 5 / 8) nested.add(f);
        }
        nested.sort(Comparator.comparingInt(PackedFile::offset));
        for (int i = 0; i < nested.size(); i++) {
            sheets.add(new Sheet(i == 0 ? "sprites" : i == 1 ? "boss" : "sprites" + (i + 1),
                    new IndexedImage(320, 512, Planar.planeSequential(nested.get(i).data(), 0, 320, 512, 5), palette), -1, 0));
        }

        // --- planches préparées par le code : lea src,a0 / lea dst,a1 / #plans,d0 / #320,d1 / #h,d2
        int k = 0;
        for (int p = 0; p + 30 <= code.size; p += 2) {
            if (code.u16(p) == 0x41F9 && code.u16(p + 6) == 0x43F9 && code.u16(p + 12) == 0x203C
                    && code.u16(p + 18) == 0x223C && code.s32(p + 20) == 320 && code.u16(p + 24) == 0x243C) {
                int planes = code.s32(p + 14), h = code.s32(p + 26);
                int target = exe.targetHunk(0, p + 2);
                HunkExe.Hunk src = target < 0 ? null : exe.hunk(target);
                int at = code.s32(p + 2);
                if (src == null || src.file == null || planes < 1 || planes > 5 || h <= 0 || at + 40 * h * planes > src.size) continue;
                String name = planes == 3 ? "tirs_textes" : planes == 5 ? "explosions" : "planche" + (++k);
                sheets.add(new Sheet(name, new IndexedImage(320, h,
                        Planar.planeSequential(src.file, src.offset + at, 320, h, planes), palette), target, at));
            }
        }

        readFrameSets(code);
        readPlayerShips(code);

        // --- bruitages
        for (int p = 0; p + 14 <= code.size; p += 2) {
            int target = exe.targetHunk(0, p);
            if (target < 0) continue;
            int len = code.u16(p + 4) * 2, vol = code.u16(p + 6), period = code.u16(p + 8);
            HunkExe.Hunk h = exe.hunk(target);
            int at = code.s32(p);
            if (h == null || h.file == null || len < 64 || vol < 1 || vol > 64 || period < 113 || period > 1000 || at + len > h.size) continue;
            byte[] smp = h.copy(at, len);
            if (!looksLikeAudio(smp)) continue;
            boolean dup = false;
            for (Sound s : sounds) dup |= java.util.Arrays.equals(s.data(), smp);
            if (!dup) sounds.add(new Sound(sounds.size(), smp, vol, period));
        }
    }

    public final List<FrameSet> frameSets = new ArrayList<>();
    /** Vaisseaux du joueur : [vaisseau][image], 32×22, indices 0 (transparent) ou 16..31. */
    public IndexedImage[][] playerShips = new IndexedImage[0][];

    /**
     * Tables d'images. Au démarrage le jeu remplit ses descripteurs par
     * <pre>
     *   lea liste,a0 / lea source,a1 / lea gfx,a2 / lea masque,a3
     *   move.l #40,d0 / move.l #taille_plan,d1 / bsr construit
     * </pre>
     * où {@code source} contient 6 mots par image (x, y, largeur, hauteur, point chaud x, y) et
     * {@code liste} une entrée de 8 octets par image, terminée par une valeur négative. Une planche
     * {@code gfx} prise dans le BSS est celle décompressée à part (planche « sprites », le boss la
     * remplace au même endroit en fin de niveau).
     */
    private void readFrameSets(HunkExe.Hunk code) {
        for (int p = 0; p + 34 <= code.size; p += 2) {
            if (code.u16(p) != 0x41F9 || code.u16(p + 6) != 0x43F9 || code.u16(p + 12) != 0x45F9 || code.u16(p + 18) != 0x47F9
                    || code.u16(p + 24) != 0x203C || code.s32(p + 26) != 40 || code.u16(p + 30) != 0x223C) continue;
            int list = code.s32(p + 2), src = code.s32(p + 8), gfx = code.s32(p + 14);
            int gfxHunk = exe.targetHunk(0, p + 14);
            Sheet sheet = null;
            for (Sheet s : sheets) {
                if (gfxHunk >= 0 && s.hunk() == gfxHunk && s.offset() == gfx) sheet = s;
            }
            if (sheet == null && gfxHunk >= 0 && exe.hunk(gfxHunk) != null && exe.hunk(gfxHunk).file == null) {
                for (Sheet s : sheets) if (s.hunk() == -1 && sheet == null) sheet = s;   // tampon BSS
            }
            if (sheet == null) continue;
            List<Frame> frames = new ArrayList<>();
            for (int e = list, s = src; e + 4 <= code.size && code.s32(e) >= 0 && s + 12 <= code.size; e += 8, s += 12) {
                frames.add(new Frame((short) code.u16(s), (short) code.u16(s + 2), (short) code.u16(s + 4),
                        (short) code.u16(s + 6), (short) code.u16(s + 8), (short) code.u16(s + 10)));
            }
            frameSets.add(new FrameSet(sheet, frames));
        }
    }

    /**
     * Vaisseaux du joueur : sprites matériels « attachés » (16 couleurs, palette 16-31), recopiés
     * selon le vaisseau choisi par {@code lea table,a0 / lea dest,a1 / move.l #$1b8,d1 / mulu #$6e0,d0}.
     * Par vaisseau, 0x6E0 octets = 5 images de 32×22 ; une image = 2 moitiés de 16 px de 0xB0 octets,
     * chacune = 22 lignes plans 0-1 puis 22 lignes plans 2-3 (2 mots par ligne).
     */
    private void readPlayerShips(HunkExe.Hunk code) {
        byte[] sig = {0x22, 0x3C, 0, 0, 0x01, (byte) 0xB8, (byte) 0xC1, (byte) 0xFC, 0x06, (byte) 0xE0};
        int p = code.find(sig, 0);
        if (p < 12 || code.u16(p - 12) != 0x41F9) return;
        int table = code.s32(p - 10);
        int ships = 3;
        if (table + ships * 0x6E0 > code.size) return;
        playerShips = new IndexedImage[ships][5];
        for (int s = 0; s < ships; s++) {
            for (int f = 0; f < 5; f++) {
                byte[] px = new byte[32 * 22];
                for (int half = 0; half < 2; half++) {
                    int o = code.offset + table + s * 0x6E0 + f * 0x160 + half * 0xB0;
                    for (int y = 0; y < 22; y++) {
                        int[] w = {Bytes.u16(code.file, o + 4 * y), Bytes.u16(code.file, o + 4 * y + 2),
                                Bytes.u16(code.file, o + 88 + 4 * y), Bytes.u16(code.file, o + 88 + 4 * y + 2)};
                        for (int x = 0; x < 16; x++) {
                            int c = 0;
                            for (int pl = 0; pl < 4; pl++) if ((w[pl] & (0x8000 >> x)) != 0) c |= 1 << pl;
                            px[y * 32 + half * 16 + x] = (byte) (c == 0 ? 0 : 16 + c);
                        }
                    }
                }
                playerShips[s][f] = new IndexedImage(32, 22, px, palette);
            }
        }
    }

    /**
     * La palette PALA est celle de l'éditeur de cartes. Le jeu en garde une copie dans ses données
     * (niveau 1 : identique sauf la couleur 7, {@code 0222} au lieu de {@code 03F0}) : on prend
     * cette copie si on la trouve, en la reconnaissant à ses couleurs 0-6 et 8-31.
     */
    private int[] runtimePalette(byte[] pala) {
        for (HunkExe.Hunk h : exe.hunks) {
            if (h.file == null || h.index == 0) continue;
            int p = h.find(java.util.Arrays.copyOf(pala, 14), 0);
            while (p >= 0) {
                if (p + 64 <= h.size && java.util.Arrays.equals(h.copy(p + 16, 48), java.util.Arrays.copyOfRange(pala, 16, 64))) {
                    return AmigaPalette.read(h.file, h.offset + p, 32);
                }
                p = h.find(java.util.Arrays.copyOf(pala, 14), p + 2);
            }
        }
        return AmigaPalette.read(pala, 0, 32);
    }

    /**
     * Un son échantillonné varie peu d'un échantillon au suivant. Pour du bruit blanc, l'écart moyen
     * entre voisins vaut ~1,33 fois l'amplitude moyenne ; du code ou des graphismes donnent ~1,5.
     * Au-delà de 1,35, l'entrée de table trouvée par le balayage n'est pas un son.
     */
    static boolean looksLikeAudio(byte[] s) {
        long amp = 0, diff = 0;
        for (int i = 0; i < s.length; i++) {
            amp += Math.abs(s[i]);
            if (i > 0) diff += Math.abs(s[i] - s[i - 1]);
        }
        return amp > 0 && diff <= 1.35 * amp;
    }

    /** Numéro de tuile (0..639) de la case (x,y). */
    public int tileAt(int x, int y) {
        return map[y * mapWidth + x] & 0x3FF;
    }

    /** Attributs (bits hauts) de la case (x,y) — signification encore inconnue (collisions ?). */
    public int attrAt(int x, int y) {
        return map[y * mapWidth + x] >>> 10;
    }

    /** Toute la carte en une image (mapWidth×16 par mapHeight×16). */
    public IndexedImage renderMap() {
        int w = mapWidth * 16, h = mapHeight * 16;
        byte[] px = new byte[w * h];
        byte[] t = tiles.pixels();
        for (int my = 0; my < mapHeight; my++) {
            for (int mx = 0; mx < mapWidth; mx++) {
                int tile = tileAt(mx, my);
                if (tile >= 640) continue;
                int sx = (tile % 20) * 16, sy = (tile / 20) * 16;
                for (int y = 0; y < 16; y++) System.arraycopy(t, (sy + y) * 320 + sx, px, (my * 16 + y) * w + mx * 16, 16);
            }
        }
        return new IndexedImage(w, h, px, palette);
    }

    /** Cherche le numéro de niveau dans le nom d'origine des tuiles (« L1BM-IFF », « l3bm-iff »). */
    static int levelNumber(byte[] exeData) {
        String s = new String(exeData, StandardCharsets.ISO_8859_1);
        var m = java.util.regex.Pattern.compile("(?i)[/:]l([1-5])bm-iff").matcher(s);
        return m.find() ? m.group(1).charAt(0) - '0' : -1;
    }

    static boolean looksLikeLevel(PackedFile f) {
        return f.isHunkExe() && Bytes.indexOf(f.data(), "T7MP".getBytes(StandardCharsets.ISO_8859_1), 0) >= 0
                && levelNumber(f.data()) > 0;
    }
}
