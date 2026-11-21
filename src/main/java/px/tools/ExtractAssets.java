package px.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import px.data.ProjectXData;
import px.disk.AdfSet;
import px.disk.Bytes;
import px.disk.PackedFile;
import px.gfx.IndexedImage;

/**
 * Extrait tout ce qui est lisible des ADF vers un dossier :
 * <ul>
 *   <li>{@code files/} : chaque fichier décompressé (y compris les blocs imbriqués), nommé
 *       {@code d<disque>_<offset>[_<offset imbriqué>].bin} ;</li>
 *   <li>{@code music/} : modules ProTracker ;</li>
 *   <li>{@code maps/} : cartes Team 17 (format T7MP) ;</li>
 *   <li>{@code images/} : écrans décodés (PNG indexés, palette d'origine) ;</li>
 *   <li>{@code catalogue.txt} : la liste, avec ce qui a été reconnu.</li>
 * </ul>
 * Usage : {@code ExtractAssets <dossier des adf> <dossier de sortie>}.
 */
public final class ExtractAssets {

    public static void main(String[] args) throws IOException {
        Path adf = args.length > 0 && !args[0].isBlank() ? Path.of(args[0]) : px.disk.AdfDownload.defaultDir();
        px.disk.AdfDownload.ensure(adf, m -> System.out.println("[px] " + m));
        Path out = Path.of(args.length > 1 ? args[1] : "build/assets");
        AdfSet disks = AdfSet.load(adf);
        ProjectXData px = new ProjectXData(disks);
        for (String w : px.warnings()) System.err.println("ATTENTION : " + w);

        List<String> cat = new ArrayList<>();
        Files.createDirectories(out.resolve("files"));
        for (PackedFile f : disks.files()) {
            Files.write(out.resolve("files").resolve(f.path() + ".bin"), f.data());
            cat.add(String.format("%-22s compressé %7d  décompressé %7d  %s", f.path(), f.packed(), f.data().length, describe(px, f)));
        }

        // modules ProTracker : tout « M.K. » à +0x438 dont l'en-tête est cohérent
        Files.createDirectories(out.resolve("music"));
        for (PackedFile f : disks.files()) {
            byte[] d = f.data();
            int o = 0;
            while ((o = Bytes.indexOf(d, new byte[]{'M', '.', 'K', '.'}, o + 1)) >= 0) {
                int start = o - 0x438;
                if (start < 0 || !plausibleMod(d, start)) continue;
                int size = ProjectXData.modSize(d, start);
                String title = new String(d, start, 20, java.nio.charset.StandardCharsets.ISO_8859_1).replaceAll("[\\x00-\\x1f]+.*", "").trim();
                String name = (title.isEmpty() ? f.path() : title.replaceAll("[^A-Za-z0-9._-]", "_")) + ".mod";
                Files.write(out.resolve("music").resolve(name), java.util.Arrays.copyOfRange(d, start, start + size));
                cat.add("module  " + name + "  (" + f.path() + " @0x" + Integer.toHexString(start) + ", " + size + " o)");
            }
        }

        // cartes T7MP
        for (PackedFile f : disks.files()) {
            if (Bytes.startsWith(f.data(), "T7MP")) {
                Files.createDirectories(out.resolve("maps"));
                Files.write(out.resolve("maps").resolve(f.path() + ".t7mp"), f.data());
            }
        }

        // images reconnues
        Path img = out.resolve("images");
        save(px.team17Logo(), img.resolve("team17_logo_640x512.png"), cat);
        save(px.titlePicture(), img.resolve("title_640x256.png"), cat);
        save(px.menuFont(), img.resolve("menu_font_16x16.png"), cat);
        for (int l = 1; l <= 5; l++) {
            if (px.levelIntro[l - 1] != null) save(px.levelIntroPicture(l), img.resolve("level" + l + "_intro_320x256.png"), cat);
        }

        // niveaux : tuiles, carte, planches, bruitages
        for (int l = 1; l <= 5; l++) {
            if (px.levelExe[l - 1] == null) continue;
            px.data.LevelData lv;
            try {
                lv = px.level(l);
            } catch (RuntimeException ex) {
                System.err.println("ATTENTION : niveau " + l + " non décodé : " + ex.getMessage());
                cat.add("niveau " + l + " : non décodé (" + ex.getMessage() + ")");
                continue;
            }
            Path dir = out.resolve("level" + l);
            save(lv.tiles, dir.resolve("tiles_320x512.png"), cat);
            save(lv.renderMap(), dir.resolve("map_" + lv.mapWidth + "x" + lv.mapHeight + ".png"), cat);
            for (px.data.LevelData.Sheet s : lv.sheets) save(s.image(), dir.resolve(s.name() + ".png"), cat);
            for (px.data.LevelData.FrameSet fs : lv.frameSets) {
                // la table du tampon BSS sert aussi à la planche du boss, chargée au même endroit
                List<px.data.LevelData.Sheet> targets = new ArrayList<>();
                targets.add(fs.sheet());
                if (fs.sheet().hunk() == -1) {
                    for (px.data.LevelData.Sheet s : lv.sheets) if (s.hunk() == -1 && s != fs.sheet()) targets.add(s);
                }
                for (px.data.LevelData.Sheet sheet : targets) {
                    Path fd = dir.resolve("frames").resolve(sheet.name());
                    List<String> idx = new ArrayList<>();
                    idx.add("# n x y largeur hauteur pointchaud_x pointchaud_y");
                    for (int i = 0; i < fs.frames().size(); i++) {
                        px.data.LevelData.Frame f = fs.frames().get(i);
                        idx.add(i + " " + f.x() + " " + f.y() + " " + f.w() + " " + f.h() + " " + f.hotX() + " " + f.hotY());
                        if (f.w() > 0 && f.h() > 0) sheet.image().crop(f.x(), f.y(), f.w(), f.h()).savePng(fd.resolve(String.format("%03d.png", i)));
                    }
                    Files.write(fd.resolve("frames.txt"), idx);
                    cat.add("niveau " + l + " : " + fs.frames().size() + " images découpées dans « " + sheet.name() + " »");
                }
            }
            for (int s = 0; s < lv.playerShips.length; s++) {
                for (int f = 0; f < lv.playerShips[s].length; f++) {
                    lv.playerShips[s][f].savePng(dir.resolve("player").resolve("ship" + (s + 1) + "_" + f + ".png"));
                }
            }
            Path sfx = dir.resolve("sfx");
            Files.createDirectories(sfx);
            for (px.data.LevelData.Sound s : lv.sounds) {
                Files.write(sfx.resolve(String.format("sfx%02d_%dHz.wav", s.index(), s.sampleRate())), wav(s.data(), s.sampleRate()));
            }
            cat.add("niveau " + l + " : carte " + lv.mapWidth + "x" + lv.mapHeight + " (tuiles d'origine « " + lv.originalTileFile
                    + " »), " + lv.sheets.size() + " planches, " + lv.sounds.size() + " bruitages");
        }

        Files.write(out.resolve("catalogue.txt"), cat);
        System.out.println(disks.files().size() + " fichiers extraits vers " + out.toAbsolutePath());
    }

    /** WAV mono 8 bits (non signé, d'où la conversion depuis l'échantillon Amiga signé). */
    static byte[] wav(byte[] signed, int rate) {
        java.nio.ByteBuffer b = java.nio.ByteBuffer.allocate(44 + signed.length).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + signed.length).put("WAVE".getBytes());
        b.put("fmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1).putInt(rate).putInt(rate).putShort((short) 1).putShort((short) 8);
        b.put("data".getBytes()).putInt(signed.length);
        for (byte s : signed) b.put((byte) (s + 128));
        return b.array();
    }

    private static boolean plausibleMod(byte[] d, int o) {
        if (o + 1084 > d.length) return false;
        int len = d[o + 950] & 0xff;
        if (len == 0 || len > 128) return false;
        for (int i = 0; i < 20; i++) {
            int c = d[o + i] & 0xff;
            if (c != 0 && (c < 32 || c > 126)) return false;
        }
        return true;
    }

    private static void save(IndexedImage im, Path p, List<String> cat) throws IOException {
        im.savePng(p);
        cat.add("image   " + p.getFileName());
    }

    private static String describe(ProjectXData px, PackedFile f) {
        if (f == px.loaderMod) return "module du chargeur";
        if (f == px.titleMod) return "module du titre";
        if (f == px.menuExe) return "exécutable du menu (image titre, police, textes, module 1812)";
        if (f == px.team17Exe) return "écran Team 17";
        for (int i = 0; i < 5; i++) if (f == px.levelIntro[i]) return "écran d'intro du niveau " + (i + 1);
        if (Bytes.startsWith(f.data(), "T7MP")) return "carte T7MP";
        return f.isHunkExe() ? "exécutable" : "données";
    }
}
