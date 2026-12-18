package px.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import px.disk.AdfSet;
import px.disk.Bytes;
import px.disk.PackedFile;
import px.gfx.AmigaPalette;
import px.gfx.IndexedImage;
import px.gfx.Planar;

/**
 * Assets de Project X lus directement dans les ADF.
 *
 * <p>Chaque fichier est reconnu par son <b>contenu</b> (titre du module, texte du menu, liste Copper),
 * pas par sa position sur la disquette. Les adresses internes (image, palette, police) sont celles
 * relevées dans le code 68000 des exécutables ; quand c'est possible elles sont relues dans le code
 * lui-même (opérande d'un {@code move.l #adr,d0} ou de l'adresse source du blitter), sinon prises
 * en constante et vérifiées.
 *
 * <p>Dans un exécutable à un seul hunk, l'en-tête fait 0x20 octets : adresse dans le hunk + 0x20 =
 * position dans le fichier ({@link #HUNK}).
 */
public final class ProjectXData {

    /** Taille de l'en-tête d'un exécutable à un seul hunk (HUNK_HEADER + HUNK_CODE + longueur). */
    static final int HUNK = 0x20;

    public static final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-/.*()";

    public final AdfSet disks;
    public final PackedFile loaderMod, titleMod, menuExe, team17Exe;
    public final PackedFile[] levelIntro = new PackedFile[5];
    private final List<String> warnings = new ArrayList<>();

    public ProjectXData(AdfSet disks) {
        this.disks = disks;
        PackedFile loader = null, title = null, menu = null, team17 = null;
        for (PackedFile f : disks.files()) {
            byte[] d = f.data();
            if (Bytes.startsWith(d, "pxloader")) loader = f;
            else if (Bytes.startsWith(d, "px.blads")) title = f;
            else if (f.isHunkExe() && f.find("- CHOOSE LEVEL -") >= 0) menu = f;
            else if (f.isHunkExe() && d.length > 160_000 && f.find("\u0001\u0000Â\u0004") >= 0 && Bytes.u16(d, HUNK) == 0x203C) team17 = f;
            else if (f.isHunkExe() && d.length > 139_000 && d.length < 143_000 && isLevelIntro(d)) {
                int level = (Bytes.s32(d, 0x32) - 0x21E32) / 0x40 + 1;
                if (level >= 1 && level <= 5) levelIntro[level - 1] = f;
            }
        }
        loaderMod = loader;
        titleMod = title;
        menuExe = menu;
        team17Exe = team17;
        if (loader == null) warnings.add("module du chargeur (« pxloader ») introuvable");
        if (title == null) warnings.add("module du titre (« px.bladswede remix ») introuvable");
        if (menu == null) warnings.add("exécutable du menu introuvable");
        if (team17 == null) warnings.add("écran Team 17 introuvable");
        for (int i = 0; i < 5; i++) if (levelIntro[i] == null) warnings.add("image d'intro du niveau " + (i + 1) + " introuvable");

        for (PackedFile f : disks.files()) {
            if (LevelData.looksLikeLevel(f)) {
                int n = LevelData.levelNumber(f.data());
                if (levelExe[n - 1] == null) levelExe[n - 1] = f;
            }
        }
        if (levelExe[0] == null) warnings.add("exécutable du niveau 1 introuvable");
    }

    /** Exécutables des niveaux 1-5 (premier morceau, celui qui porte l'en-tête). */
    public final PackedFile[] levelExe = new PackedFile[5];
    private final LevelData[] levels = new LevelData[5];

    /**
     * Niveau 1..5 décodé (mis en cache). Le second morceau de l'exécutable est le fichier, sur la même
     * disquette, qui commence par HUNK_DATA/HUNK_CODE de la taille du premier hunk manquant.
     */
    public synchronized LevelData level(int n) {
        if (levels[n - 1] != null) return levels[n - 1];
        PackedFile main = need(levelExe[n - 1], "exécutable du niveau " + n);
        px.disk.HunkExe head = new px.disk.HunkExe(main.data());
        PackedFile cont = null;
        if (head.hunks.size() < head.sizes.length) {
            int missing = head.sizes[head.hunks.size()];
            for (PackedFile f : disks.files()) {
                if (f.disk() == main.disk() && f != main && px.disk.HunkExe.isContinuation(f.data(), missing)) {
                    if (cont == null || Math.abs(f.offset() - main.offset()) < Math.abs(cont.offset() - main.offset())) cont = f;
                }
            }
            if (cont == null) warnings.add("niveau " + n + " : suite de l'exécutable introuvable (sons et tirs absents)");
        }
        return levels[n - 1] = new LevelData(n, main, cont, disks);
    }

    /** Écran d'intro de niveau : 6 plans EHB, liste Copper en 0x21CF6, palette choisie par {@code move.l #pal,…} en 0x30. */
    private static boolean isLevelIntro(byte[] d) {
        return Bytes.u16(d, 0x21CF6) == 0x0100 && Bytes.u16(d, 0x21CF8) == 0x6200 && Bytes.u16(d, 0x30) == 0x23FC;
    }

    /** Problèmes rencontrés (fichier absent…), à afficher comme des avertissements. */
    public List<String> warnings() {
        return warnings;
    }

    // ------------------------------------------------------------------ images

    /** Logo Team 17 : 640×512 entrelacé (LACE), 4 plans hires, 16 couleurs ; palette juste après les plans. */
    public IndexedImage team17Logo() {
        byte[] d = need(team17Exe, "écran Team 17").data();
        int img = Bytes.s32(d, HUNK + 2) + HUNK;          // move.l #$0b2c,d0 : 1er plan, champ pair
        int planeSize = 80 * 512;
        int pal = img + 4 * planeSize;
        check(AmigaPalette.plausible(d, pal, 16), "palette Team 17");
        return new IndexedImage(640, 512, Planar.planeSequential(d, img, 640, 512, 4), AmigaPalette.read(d, pal, 16));
    }

    /**
     * Image titre « PROJECT X » : 640×256 hires, 4 plans. Le menu la recopie au blitter
     * ({@code move.l #src,BLTAPT}) depuis l'adresse relue ici.
     */
    public IndexedImage titlePicture() {
        byte[] d = need(menuExe, "menu").data();
        int src = -1;
        for (int o = HUNK; o < 0x4000; o += 2) {
            if (Bytes.u16(d, o) == 0x23FC && Bytes.s32(d, o + 6) == 0x00DFF050) {
                src = Bytes.s32(d, o + 2) + HUNK;
                break;
            }
        }
        check(src > 0 && src + 4 * 20480 <= d.length, "adresse de l'image titre");
        return new IndexedImage(640, 256, Planar.planeSequential(d, src, 640, 256, 4), titlePalette(0));
    }

    /**
     * Palettes du menu (4 × 16 couleurs, en 0x4E1A dans le hunk) :
     * 0 = image complète, 1 = fond éteint (couleurs 0-3 noires), 2 = variante rouge, 3 = noir.
     */
    public int[] titlePalette(int n) {
        byte[] d = need(menuExe, "menu").data();
        int off = 0x4E1A + HUNK + n * 32;
        check(AmigaPalette.plausible(d, off, 16), "palette du menu");
        return AmigaPalette.read(d, off, 16);
    }

    /** Écran d'intro du niveau 1..5 : 320×256, 6 plans Extra Half-Brite (64 couleurs). */
    public IndexedImage levelIntroPicture(int level) {
        PackedFile f = need(levelIntro[level - 1], "image d'intro du niveau " + level);
        byte[] d = f.data();
        int pal = Bytes.s32(d, 0x32) + HUNK;
        check(AmigaPalette.plausible(d, pal, 32), "palette du niveau " + level);
        byte[] px = Planar.planeSequential(d, 0x12CF6, 320, 256, 6);
        return new IndexedImage(320, 256, px, AmigaPalette.extraHalfBrite(AmigaPalette.read(d, pal, 32)));
    }

    // ------------------------------------------------------------------ police et textes du menu

    /** Police du menu : 42 caractères 16×16, 4 plans ; renvoie une planche 672×16 (indices 0..15). */
    public IndexedImage menuFont() {
        byte[] d = need(menuExe, "menu").data();
        int cs = Bytes.indexOf(d, CHARSET.getBytes(StandardCharsets.ISO_8859_1), 0);
        check(cs > 12, "jeu de caractères du menu");
        int font = Bytes.s32(d, cs - 8) + HUNK;
        int planeSize = Bytes.s32(d, cs - 12);
        int bpr = planeSize / 16;
        check(bpr * 8 >= CHARSET.length() * 16, "police du menu");
        return new IndexedImage(bpr * 8, 16, Planar.planeSequential(d, font, bpr * 8, 16, 4, bpr), titlePalette(0));
    }

    /** Un bloc de texte du menu : position (pixels hires) et lignes. */
    public record TextBlock(int x, int y, List<String> lines) { }

    /**
     * Lit un bloc de texte du menu tel que le code l'affiche : {@code dc.w x,y} puis des lignes
     * terminées par 0, le bloc par 0xFF. {@code firstLine} sert à le retrouver.
     */
    public TextBlock menuText(String firstLine) {
        byte[] d = need(menuExe, "menu").data();
        int o = Bytes.indexOf(d, firstLine.getBytes(StandardCharsets.ISO_8859_1), 0);
        check(o > 4, "texte « " + firstLine + " »");
        int x = Bytes.u16(d, o - 4), y = Bytes.u16(d, o - 2);
        List<String> lines = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (int i = o; i < d.length; i++) {
            int c = d[i] & 0xff;
            if (c == 0 || c == 0xff) {
                lines.add(sb.toString());
                sb.setLength(0);
                if (c == 0xff) break;
            } else sb.append((char) c);
        }
        return new TextBlock(x, y, lines);
    }

    /**
     * Programme du tableau animé des meilleurs scores, embarqué (compressé) dans l'exécutable du menu,
     * qui le lance après 20 s d'inactivité sur le titre. Null si absent.
     */
    public byte[] hiscoreProgram() {
        if (menuExe == null) return null;
        for (PackedFile f : disks.files()) {
            if (f.path().startsWith(menuExe.path() + "_") && f.isHunkExe()) return f.data();
        }
        return null;
    }

    // ------------------------------------------------------------------ chargeur résident

    /** Le chargeur résident est la zone non compressée de la disquette 1, placée en mémoire à partir de 0. */
    public static final int LOADER_DISK_OFFSET = 0x3020, LOADER_END = 0x7a0c;

    /**
     * Ce que le chargeur passe à un niveau (bloc de paramètres) et que le remake doit reproduire :
     * la table des vaisseaux (3 × 10 octets : plafonds SPEED, GUNS, BUILD, SIDE, MISSILE, PLASMA,
     * MAGMA, LAZER, puis 2 octets) et le champ {@code +$20} (50 000 : palier de vie bonus ?).
     */
    public record LaunchParams(byte[] craftTable, int field20) { }

    /**
     * Retrouve le bloc de paramètres dans le chargeur : il lance un niveau par
     * {@code lea bloc,a0 / movea.l tampon,a6 / jsr (a6)} ; le bloc contient en {@code +$1c} l'adresse
     * de la table des vaisseaux.
     */
    public LaunchParams launchParams() {
        byte[] d = disks.raw(1);
        for (int o = LOADER_DISK_OFFSET; o + 12 < LOADER_END; o += 2) {
            if (Bytes.u16(d, o) == 0x41f9 && Bytes.u16(d, o + 6) == 0x2c79 && Bytes.u16(d, o + 12) == 0x4e96) {
                int block = Bytes.s32(d, o + 2) + LOADER_DISK_OFFSET;
                if (block + 0x28 > LOADER_END) continue;
                int table = Bytes.s32(d, block + 0x1c) + LOADER_DISK_OFFSET;
                if (table + 30 > LOADER_END) continue;
                return new LaunchParams(Arrays.copyOfRange(d, table, table + 30), Bytes.s32(d, block + 0x20));
            }
        }
        warnings.add("bloc de paramètres du chargeur introuvable : plafonds des améliorations par défaut");
        return new LaunchParams(null, 50000);
    }

    /** Code du chargeur résident, tel qu'il est placé en mémoire à partir de l'adresse 0. */
    public byte[] loaderImage() {
        return Arrays.copyOfRange(disks.raw(1), LOADER_DISK_OFFSET, LOADER_END);
    }

    /**
     * Routines du chargeur qui préparent chaque étape (positions dans la disquette 1) : niveaux 1 à 5,
     * bonus (tunnel), fin. Chacune charge ses fichiers par {@code lea entrée,a0 / … / jsr charger} ;
     * l'image d'intro passe par {@code jsr $740}, l'exécutable va dans le tampon {@code $9d62}, sa
     * suite dans {@code $9d5e}.
     */
    private static final int[] LEVEL_PREP = {0x32ea, 0x3394, 0x343e, 0x3516, 0x35c0};
    private static final int BONUS_PREP = 0x3a46, ENDING_PREP = 0x366a;
    private static final int FILE_TABLE = 0x3496, FILE_TABLE_ENTRIES = 24;

    /** Fichiers d'une étape : image d'intro, exécutable, sa suite, autres fichiers chargés. */
    public record StageFiles(PackedFile intro, PackedFile exe, PackedFile cont, List<PackedFile> others) { }

    public StageFiles levelFiles(int level) {
        return stageFiles(LEVEL_PREP[level - 1]);
    }

    public StageFiles bonusFiles() {
        return stageFiles(BONUS_PREP);
    }

    public StageFiles endingFiles() {
        return stageFiles(ENDING_PREP);
    }

    private StageFiles stageFiles(int prep) {
        byte[] d = disks.raw(1);
        PackedFile intro = null, exe = null, cont = null;
        List<PackedFile> others = new ArrayList<>();
        for (int o = prep; o < prep + 0x90; o += 2) {
            int w = Bytes.u16(d, o);
            if (w == 0x4e75) break;
            if (w != 0x41f9) continue;
            int entry = Bytes.s32(d, o + 2);
            if (entry < FILE_TABLE || entry >= FILE_TABLE + 6 * FILE_TABLE_ENTRIES) continue;
            PackedFile f = fileForEntry(entry);
            if (f == null) continue;
            int next1 = Bytes.u16(d, o + 6), next2 = Bytes.s32(d, o + 8);
            if (next1 == 0x4eb9 && next2 == 0x740) intro = f;
            else if (next1 == 0x2279 && next2 == 0x9d62) exe = f;
            else if (next1 == 0x2279 && next2 == 0x9d5e) { if (exe == null) exe = f; else cont = f; }
            else others.add(f);
        }
        return new StageFiles(intro, exe, cont, others);
    }

    /** Entrée de la table du chargeur (secteur, nombre de secteurs) → fichier compressé correspondant. */
    private PackedFile fileForEntry(int entry) {
        byte[] d = disks.raw(1);
        int sector = Bytes.u16(d, entry + LOADER_DISK_OFFSET), count = Bytes.u16(d, entry + LOADER_DISK_OFFSET + 2);
        int off = sector * 512;
        for (PackedFile f : disks.files()) {
            if (f.offset() == off && f.path().indexOf('_') == f.path().lastIndexOf('_')
                    && f.packed() <= count * 512 && f.packed() > (count - 1) * 512) return f;
        }
        return null;
    }

    // ------------------------------------------------------------------ musique

    public byte[] loaderModule() {
        return need(loaderMod, "module du chargeur").data();
    }

    public byte[] titleModule() {
        return need(titleMod, "module du titre").data();
    }

    /** « 1812sampled », module embarqué dans l'exécutable du menu. */
    public byte[] menuModule1812() {
        byte[] d = need(menuExe, "menu").data();
        int o = Bytes.indexOf(d, "1812sampled".getBytes(StandardCharsets.ISO_8859_1), 0);
        check(o >= 0, "module 1812");
        return Arrays.copyOfRange(d, o, o + modSize(d, o));
    }

    /** Taille d'un module ProTracker « M.K. » : en-tête + motifs + échantillons. */
    public static int modSize(byte[] d, int o) {
        int samples = 0;
        for (int i = 0; i < 31; i++) samples += Bytes.u16(d, o + 20 + 30 * i + 22) * 2;
        int pat = 0;
        for (int i = 0; i < 128; i++) pat = Math.max(pat, d[o + 952 + i] & 0xff);
        return Math.min(d.length - o, 1084 + (pat + 1) * 1024 + samples);
    }

    // ------------------------------------------------------------------

    private static PackedFile need(PackedFile f, String what) {
        if (f == null) throw new IllegalStateException("Fichier manquant dans les ADF : " + what);
        return f;
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new IllegalStateException("Donnée inattendue (" + what + ") : ces ADF ne sont pas la version attendue de Project X SE'93 ?");
    }

    public static ProjectXData load(java.nio.file.Path adfDir) throws IOException {
        return new ProjectXData(AdfSet.load(adfDir));
    }

    /** Les disquettes trouvées par le lanceur commun (config_adf.json : disk1, disk2, disk3). */
    public static ProjectXData load(fr.eloane.kit.data.DiskSet disks) throws IOException {
        byte[][] d = new byte[3][];
        for (int i = 0; i < 3; i++) {
            String id = "disk" + (i + 1);
            d[i] = disks.disk(id).orElseThrow(() -> new IOException(id + " absente")).image();
        }
        return new ProjectXData(AdfSet.of(d[0], d[1], d[2]));
    }
}
