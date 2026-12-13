package px.game;

import px.disk.Bytes;
import px.disk.HunkExe;
import px.data.ProjectXData;
import px.data.ProjectXData.StageFiles;

/**
 * Une partie, enchaînée comme le fait le chargeur résident d'origine, dont le code et les données
 * occupent la mémoire basse ({@link OriginalLevel#LOW_MEMORY}) et y persistent d'une étape à l'autre
 * (structures des joueurs, blocs de paramètres, meilleurs scores).
 *
 * <p>Séquence du chargeur : niveau 1, niveau 2, bonus, niveau 3, bonus, niveau 4, bonus, niveau 5,
 * fin. Démarrage : ses routines {@code $efe}/{@code $f50} initialisent les joueurs (équipement de
 * départ selon le vaisseau, joueur 2 absent : vies −1), {@code $ea4} construit le bloc de paramètres
 * du niveau ({@code $3ce0}) à partir du bloc du menu ({@code $3c88}). Chaque niveau est lancé par
 * {@code lea $3ce0,a0 / jsr exécutable} ; après chaque étape, le bilan ({@code $3282}) : Échap
 * ($45 dans d7) = abandon ; un joueur avec des vies ≥ 0 = on continue ; sinon fin de partie.
 */
public final class Campaign {

    // adresses dans la mémoire du chargeur (position sur la disquette 1 − $3020)
    public static final int MENU_BLOCK = 0x3c88, LEVEL_BLOCK = 0x3ce0, P1 = 0x4194, P2 = 0x4394;
    /** bloc passé au bonus dans a1 : score, vies, vaisseau de chaque joueur (chargeur $3a9c) */
    public static final int BONUS_BLOCK = 0x0b14;
    /** routines du chargeur (traduites : {@link LoaderRoutines}) */
    public static final int INIT_P1 = 0x0efe, INIT_P2 = 0x0f50, BUILD_LEVEL_BLOCK = 0x0ea4;

    /** Étapes, dans l'ordre du chargeur ; 1-5 = niveaux, 0 = bonus, -1 = fin. */
    public static final int[] STAGES = {1, 2, 0, 3, 0, 4, 0, 5, -1};

    public enum Outcome { CONTINUE, GAME_OVER, ABORTED }

    private final ProjectXData data;
    private byte[] low;
    public final int players;
    private int stageIndex;

    /**
     * @param startLevel 1, 2 ou 3 (le menu d'origine propose LEVEL1-3 ; partir plus loin donne, comme le
     *                   chargeur, +4 PLASMA, +1 MISSILE et le PLASMA comme arme active)
     */
    public Campaign(ProjectXData data, int players, int craftP1, int craftP2, int startLevel) {
        this(data, withChoices(Hiscores.lowMemory(data), players, craftP1, craftP2, startLevel));
    }

    /** Comme ci-dessus, avec le tir automatique du menu (+$1c du bloc) choisi. */
    public Campaign(ProjectXData data, int players, int craftP1, int craftP2, int startLevel, boolean autofire) {
        this(data, autofire(withChoices(Hiscores.lowMemory(data), players, craftP1, craftP2, startLevel), autofire));
    }

    /**
     * Avec aussi l'option arcade du menu (+$30 du bloc, recopiée en {@code h0_2d4} du niveau : vie des
     * ennemis divisée par deux).
     */
    public Campaign(ProjectXData data, int players, int craftP1, int craftP2, int startLevel, boolean autofire, boolean arcade) {
        this(data, arcade(autofire(withChoices(Hiscores.lowMemory(data), players, craftP1, craftP2, startLevel), autofire), arcade));
    }

    private static byte[] arcade(byte[] image, boolean on) {
        putLong(image, MENU_BLOCK + 0x30, on ? 1 : 0);
        return image;
    }

    private static byte[] autofire(byte[] image, boolean on) {
        putLong(image, MENU_BLOCK + 0x1c, on ? 1 : 0);
        return image;
    }

    /** Mémoire du chargeur (bloc du menu) avec les choix donnés, sans passer par le menu. */
    private static byte[] withChoices(byte[] image, int players, int craftP1, int craftP2, int startLevel) {
        putLong(image, MENU_BLOCK, players);
        putLong(image, MENU_BLOCK + 0x04, 0);
        putLong(image, MENU_BLOCK + 0x2c, 0);        // pas de démo
        putLong(image, MENU_BLOCK + 0x30, 0);        // pas de mode arcade
        putLong(image, MENU_BLOCK + 0x38, craftP1);
        putLong(image, MENU_BLOCK + 0x3c, craftP2);
        putLong(image, MENU_BLOCK + 0x4c, startLevel - 1);
        return image;
    }

    /**
     * Partie lancée par le menu d'origine : {@code low} est la mémoire du chargeur telle que le menu
     * l'a laissée (bloc {@link #MENU_BLOCK} rempli : joueurs, vaisseaux, niveau, tir automatique,
     * arcade ; meilleurs scores).
     */
    public static Campaign fromMenu(ProjectXData data, byte[] low) {
        return new Campaign(data, low.clone());
    }

    private Campaign(ProjectXData data, byte[] image) {
        this.data = data;
        this.players = Bytes.s32(image, MENU_BLOCK) == 2 ? 2 : 1;
        int startLevel = Math.max(1, Math.min(3, Bytes.s32(image, MENU_BLOCK + 0x4c) + 1));
        byte[] ram = java.util.Arrays.copyOf(image, OriginalLevel.LOW_MEMORY);
        px.engine.Mem m = new px.engine.Mem(ram);
        LoaderRoutines.initPlayer1(m);
        LoaderRoutines.initPlayer2(m);
        if (startLevel > 1) {                       // chargeur $3192 / $31c6
            for (int p : new int[]{P1, P2}) {
                m.w(p + 0x4c, m.w(p + 0x4c) + 4);
                m.w(p + 0x48, m.w(p + 0x48) + 1);
                m.w(p + 0x5c, 2);
            }
        }
        LoaderRoutines.buildLevelBlock(m);
        low = ram;
        stageIndex = startLevel == 1 ? 0 : startLevel == 2 ? 1 : 3;
    }

    /** Aller directement à une étape (index dans {@link #STAGES}), pour le développement. */
    public void skipTo(int index) {
        stageIndex = Math.max(0, Math.min(STAGES.length - 1, index));
    }

    /**
     * Index dans {@link #STAGES} d'un nom d'étape : 1-5 (niveau), b1-b3 (bonus), fin ; -1 si inconnu.
     */
    public static int stageIndex(String name) {
        String n = name.trim().toLowerCase(java.util.Locale.ROOT);
        return switch (n) {
            case "1", "l1" -> 0;
            case "2", "l2" -> 1;
            case "b1", "bonus", "bonus1" -> 2;
            case "3", "l3" -> 3;
            case "b2", "bonus2" -> 4;
            case "4", "l4" -> 5;
            case "b3", "bonus3" -> 6;
            case "5", "l5" -> 7;
            case "fin", "end", "ending" -> 8;
            default -> -1;
        };
    }

    /**
     * PLASMA au plafond du vaisseau de chaque joueur (table des vaisseaux du chargeur, 6e octet) et
     * PLASMA comme arme active, comme le bonus de départ du chargeur mais au maximum.
     */
    public void maxPlasma() {
        byte[] table = data.launchParams().craftTable();
        for (int p : new int[]{P1, P2}) {
            int craft = Bytes.s32(low, p + 0x84);
            int max = table != null && craft >= 0 && craft < 3 ? table[craft * 10 + 5] : 7;
            low[p + 0x4c] = 0;
            low[p + 0x4d] = (byte) max;
            low[p + 0x5c] = 0;
            low[p + 0x5d] = 2;
        }
    }

    /** Étape courante : 1-5 niveau, 0 bonus, -1 fin. */
    public int stage() {
        return STAGES[stageIndex];
    }

    /** Programme de l'étape, prêt à tourner avec la mémoire du chargeur ; null si fichiers absents. */
    public OriginalLevel startStage() {
        int s = stage();
        StageFiles f = s > 0 ? data.levelFiles(s) : s == 0 ? data.bonusFiles() : data.endingFiles();
        if (f.exe() == null) return null;
        byte[] main = f.exe().data();
        // niveau 3 : la fin du code est dans un fichier à part, décompressé à la suite
        if (s > 0) for (var extra : f.others()) main = concat(main, extra.data());
        HunkExe exe = f.cont() != null ? new HunkExe(main, f.cont().data()) : new HunkExe(main);
        if (s == 0) {                               // bonus : bloc $b14 rempli comme le chargeur
            int[][] map = {{P1, 0x0, 0x4, 0x10}, {P2, 0x8, 0xc, 0x14}};
            for (int[] m : map) {
                System.arraycopy(low, m[0] + 0x70, low, BONUS_BLOCK + m[1], 4);
                putLong(low, BONUS_BLOCK + m[2], (short) Bytes.u16(low, m[0] + 0x78));
                System.arraycopy(low, m[0] + 0x84, low, BONUS_BLOCK + m[3], 4);
            }
        }
        OriginalLevel g = new OriginalLevel(exe, low);
        g.cpu.a[0] = LEVEL_BLOCK;
        if (s == 0) {
            g.cpu.a[1] = BONUS_BLOCK;
            g.bus.beamOrigin = g.cpu.instructions;          // bonus calé sur le faisceau : VBL en ligne 0
        }
        return g;
    }

    public StageFiles stageFiles() {
        int s = stage();
        return s > 0 ? data.levelFiles(s) : s == 0 ? data.bonusFiles() : data.endingFiles();
    }

    /** Fin d'une étape : on récupère la mémoire du chargeur et on applique le bilan d'origine. */
    public Outcome finishStage(OriginalLevel g) {
        low = g.lowMemory();
        int d7 = g.cpu.d[7] & 0xff;
        if (stage() == 0) {                         // retour du bonus : d0 ≠ 0 = abandon, sinon on recopie
            if ((g.cpu.d[0] & 0xffff) != 0) return Outcome.ABORTED;
            int[][] map = {{P1, 0x0, 0x6}, {P2, 0x8, 0xe}};
            for (int[] m : map) {
                System.arraycopy(low, BONUS_BLOCK + m[1], low, m[0] + 0x70, 4);
                System.arraycopy(low, BONUS_BLOCK + m[2], low, m[0] + 0x78, 2);
            }
        } else if (d7 == 0x45) return Outcome.ABORTED;
        if ((short) Bytes.u16(low, P1 + 0x78) < 0 && (short) Bytes.u16(low, P2 + 0x78) < 0) return Outcome.GAME_OVER;
        stageIndex = Math.min(stageIndex + 1, STAGES.length - 1);
        return Outcome.CONTINUE;
    }

    /** Vaisseau d'un joueur (1 ou 2) : 0 CRUX II, 1 HYPERION, 2 HUNTER MK 7. */
    public int craft(int player) {
        return Bytes.s32(low, (player == 1 ? P1 : P2) + 0x84);
    }

    /** Copie de la mémoire du chargeur, dans son état actuel. */
    public byte[] lowMemory() {
        return low.clone();
    }

    /** Un des joueurs a-t-il un score qui entre dans la table (test du menu d'origine) ? */
    public boolean qualifiesForHiscores() {
        int lowest = Hiscores.get(data).lowest();
        return score(1) >= lowest || (players == 2 && score(2) >= lowest);
    }

    /** Score d'un joueur (1 ou 2), tel que le chargeur le conserve. */
    public int score(int player) {
        return Bytes.s32(low, (player == 1 ? P1 : P2) + 0x70);
    }

    private static void putLong(byte[] b, int o, int v) {
        b[o] = (byte) (v >> 24);
        b[o + 1] = (byte) (v >> 16);
        b[o + 2] = (byte) (v >> 8);
        b[o + 3] = (byte) v;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] r = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
}
