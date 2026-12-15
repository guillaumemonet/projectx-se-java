package px.game;

import java.util.Map;
import px.disk.HunkExe;

/**
 * La machine d'un programme du jeu : sa mémoire (hunks chargés et relogés, mémoire basse du chargeur) et
 * les puces ({@link AmigaBus}). Elle n'exécute rien : le programme est sa traduction Java, que font tourner
 * {@link px.engine.LevelRunner}, {@link px.engine.bonus.BonusRunner} et {@link px.engine.front.ProgramRunner} ;
 * l'affichage ({@link AmigaDisplay}) relit ensuite l'état en mémoire.
 *
 * <p>Les programmes gardent la convention d'appel d'origine : paramètres et résultats dans les registres
 * {@link #d} et {@link #a} (par exemple a0 = bloc de paramètres du niveau, d7 = touche de sortie).
 */
public final class Machine {

    /** Lignes par trame PAL. */
    public static final int PAL_LINES = 313;
    /** Haut de la mémoire : 256 Ko réservés au-dessous (pile du programme d'origine, écran de départ). */
    private static final int TOP = 0x1ffff0;

    public final AmigaBus bus = new AmigaBus();
    /** registres de données et d'adresse, à l'entrée et à la sortie du programme */
    public final int[] d = new int[8], a = new int[8];
    /** adresse de chaque hunk du programme */
    public final int[] base;
    /** le programme a rendu la main */
    public boolean finished;
    /** trames jouées */
    public long frame;

    /** Début des programmes chargés : au-dessous, la « mémoire basse » où réside le chargeur d'origine. */
    public static final int LOW_MEMORY = 0x10000;

    public Machine(HunkExe exe) {
        this(exe, null);
    }

    /**
     * @param exe programme à charger (au-dessus de {@link #LOW_MEMORY}), ou null pour une machine nue
     * @param low contenu de la mémoire basse (image du chargeur résident et de ses données), ou null
     */
    public Machine(HunkExe exe, byte[] low) {
        if (low != null) System.arraycopy(low, 0, bus.ram, 0, Math.min(low.length, LOW_MEMORY));
        base = new int[exe == null ? 0 : exe.sizes.length];
        int at = LOW_MEMORY;
        for (int i = 0; i < base.length; i++) {
            base[i] = at;
            at = (at + exe.sizes[i] + 0x1000) & ~0xfff;
        }
        if (at > TOP - 0x40000) throw new IllegalStateException("exécutable trop gros pour la RAM simulée");
        if (exe != null) {
            for (HunkExe.Hunk h : exe.hunks) {
                if (h.file != null) System.arraycopy(h.file, h.offset, bus.ram, base[h.index], h.size);
            }
            for (HunkExe.Hunk h : exe.hunks) {
                for (Map.Entry<Integer, int[]> e : h.relocs.entrySet()) {
                    int add = base[e.getKey()];
                    for (int off : e.getValue()) {
                        int p = base[h.index] + off;
                        bus.write32(p, bus.read32(p) + add);
                    }
                }
            }
        }
    }

    /** Copie de la mémoire basse (chargeur et ses données : joueurs, blocs, scores). */
    public byte[] lowMemory() {
        return java.util.Arrays.copyOf(bus.ram, LOW_MEMORY);
    }

    /**
     * Invincibilité, avec le drapeau du jeu lui-même (sa triche F1 et la démo s'en servent) : les deux
     * chemins de dégâts du joueur commencent par {@code tst.w drapeau / bne fin}, dont celui des tirs
     * ennemis suivi de {@code subi.w #$44,énergie}. On retrouve ce motif et on met le drapeau à $FFFF.
     *
     * @return vrai si le drapeau a été trouvé
     */
    public boolean setInvincible(boolean on) {
        int h0 = base[0], end = h0 + 0x20000;
        for (int p = h0; p < end; p += 2) {
            if (bus.read16(p) == 0x4a79 && bus.read16(p + 6) == 0x6600
                    && bus.read16(p + 10) == 0x0479 && bus.read16(p + 12) == 0x0044) {
                bus.write16(bus.read32(p + 2), on ? 0xffff : 0);
                return true;
            }
        }
        return false;
    }

    /**
     * Écran noir de départ, comme celui du chargeur d'origine avant qu'un programme installe sa propre
     * liste Copper : COLOR00 = 0, puis fin de liste.
     */
    public void blankDisplay() {
        int cop = TOP - 0x40;
        bus.write16(cop, 0x0180);
        bus.write16(cop + 2, 0x0000);
        bus.write16(cop + 4, 0x0100);
        bus.write16(cop + 6, 0x0200);
        bus.write16(cop + 8, 0xffff);
        bus.write16(cop + 10, 0xfffe);
        bus.custom[0x080 >> 1] = cop >>> 16;
        bus.custom[0x082 >> 1] = cop & 0xffff;
    }

    /** Adresse en RAM simulée d'un offset dans un hunk. */
    public int addr(int hunk, int offset) {
        return base[hunk] + offset;
    }

    /** Échantillons stéréo produits par trame (44 100 / 50). */
    public static final int AUDIO_FRAMES = Paula.RATE / 50;
    /** Son de la dernière trame : {@link #AUDIO_FRAMES} échantillons L,R entrelacés. */
    public final short[] audio = new short[AUDIO_FRAMES * 2];

    /**
     * Ligne où la liste Copper courante déclenche l'interruption Copper ({@code MOVE INTREQ,#$8010}),
     * ou −1. Même logique d'attente que l'affichage : 8 bits comparés, lignes 256+ après {@code $FFDF}.
     */
    public int copperInterruptLine() {
        int pc = ((bus.custom[0x080 >> 1] << 16) | bus.custom[0x082 >> 1]) & 0x1ffffe;
        if (pc == 0) return -1;
        int line = 0;
        boolean past255 = false;
        for (int i = 0; i < 2000; i++) {
            int w1 = bus.read16(pc), w2 = bus.read16(pc + 2);
            pc += 4;
            if ((w1 & 1) == 0) {
                if ((w1 & 0x1fe) == 0x09c && (w2 & 0x8010) == 0x8010) return line;
            } else if ((w2 & 1) == 0) {
                if (w1 == 0xffff && w2 == 0xfffe) return -1;
                int v = w1 >>> 8, h = w1 & 0xfe;
                line = Math.max(line, (past255 ? 0x100 : 0) | v);
                if (v == 0xff && h >= 0xd0) past255 = true;
            }
        }
        return -1;
    }
}
