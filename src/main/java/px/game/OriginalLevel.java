package px.game;

import java.util.Map;
import px.cpu.M68000;
import px.disk.HunkExe;

/**
 * Fait tourner l'exécutable d'origine d'un niveau dans l'interpréteur 68000.
 *
 * <p>Les hunks sont chargés dans la RAM simulée et relogés. Le fil principal part du point d'entrée,
 * en mode utilisateur comme sous AmigaDOS. À chaque trame (1/50 s) on exécute un budget
 * d'instructions et on déclenche, comme le matériel, l'interruption Copper (bit 4 d'INTREQ, haut de
 * l'écran) puis l'interruption de trame (VBL, bit 5), toutes deux sur le vecteur de niveau 3 ($6C).
 * Rien n'est dessiné par le jeu : l'affichage relit ensuite l'état en mémoire.
 */
public final class OriginalLevel {

    /** Instructions par trame : un 68000 à 7 MHz en exécute de l'ordre de 150 000. */
    public static final int INSTR_PER_FRAME = 140_000;
    /** Lignes par trame PAL : sert à placer l'interruption Copper au bon moment de la trame. */
    public static final int PAL_LINES = 313;
    /** Adresse de retour « sentinelle » : le point d'entrée a rendu la main. */
    public static final int EXIT = 0x1ffff0;

    public final AmigaBus bus = new AmigaBus();
    public final M68000 cpu = new M68000(bus);
    public final int[] base;
    public boolean finished;
    /** historique des derniers PC (débogage), null = désactivé */
    public int[] pcRing;
    public int pcRingPos;
    public long frame;

    /** Début des programmes chargés : au-dessous, la « mémoire basse » où réside le chargeur d'origine. */
    public static final int LOW_MEMORY = 0x10000;

    public OriginalLevel(HunkExe exe) {
        this(exe, null);
    }

    /**
     * @param exe programme à charger (au-dessus de {@link #LOW_MEMORY}), ou null pour une machine nue
     * @param low contenu de la mémoire basse (image du chargeur résident et de ses données), ou null
     */
    public OriginalLevel(HunkExe exe, byte[] low) {
        bus.clock = () -> cpu.instructions;
        bus.instrPerFrame = INSTR_PER_FRAME;
        if (low != null) System.arraycopy(low, 0, bus.ram, 0, Math.min(low.length, LOW_MEMORY));
        base = new int[exe == null ? 0 : exe.sizes.length];
        int at = LOW_MEMORY;
        for (int i = 0; i < base.length; i++) {
            base[i] = at;
            at = (at + exe.sizes[i] + 0x1000) & ~0xfff;
        }
        if (at > EXIT - 0x40000) throw new IllegalStateException("exécutable trop gros pour la RAM simulée");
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
        bus.write16(EXIT, 0x4e71);
        cpu.ssp = EXIT - 0x100;
        cpu.a[7] = cpu.ssp;
        cpu.setSr(0x0000);                       // mode utilisateur, interruptions ouvertes
        cpu.a[7] = EXIT - 0x4000;
        cpu.push32(EXIT);
        cpu.pc = base.length > 0 ? base[0] : EXIT;
    }

    /** Copie de la mémoire basse (chargeur et ses données : joueurs, blocs, scores). */
    public byte[] lowMemory() {
        return java.util.Arrays.copyOf(bus.ram, LOW_MEMORY);
    }

    /** Zone libre de la RAM simulée où l'on construit ce que le menu passerait au niveau. */
    private static final int PARAMS = 0x1e0000;

    /**
     * Prépare une nouvelle partie, comme le ferait le menu. Le niveau est lancé avec, dans {@code a0},
     * l'adresse d'un bloc de paramètres (le point d'entrée le mémorise en {@code $270} du hunk 0) :
     * <pre>
     *   +$00  adresse de la structure du joueur 1 (512 octets, recopiée dans le niveau)
     *   +$04  adresse de la structure du joueur 2
     *   +$08  mode ($d0)       +$0C  démo ($2d8, 0 = partie normale)
     *   +$10  ($2f0)           +$14  ($2d0)       +$18  facile ($2d4, divise la vie des ennemis)
     *   +$20  (lu plus tard, $e26)
     * </pre>
     * Les structures des joueurs sont remplies par la routine d'initialisation du jeu lui-même
     * ({@code move.l #$118,$90(a0) / move.l #…,$88(a0) / move.l #vaisseau,$84(a0) / …}), dont on
     * remplace l'immédiat du vaisseau par le choix du menu. Les autres champs reprennent les valeurs
     * par défaut de l'exécutable.
     */
    public void newGame(int craft) {
        newGame(craft, 1, null, 0);
    }

    /**
     * @param craftTable table des vaisseaux du chargeur (3 × 10 octets, plafonds des améliorations) ;
     *                   sans elle les plafonds restent à 0 : armes bloquées, GUNS sans limite
     * @param players    1 ou 2 ; à 1 joueur, le chargeur met les vies du joueur 2 à −1 (absent)
     * @param field20    champ {@code +$20} du bloc du chargeur (50 000)
     */
    public void newGame(int craft, int players, byte[] craftTable, int field20) {
        int h0 = base[0], end = h0 + 0x20000;
        int init = -1;
        for (int p = h0; p < end; p += 2) {
            if (bus.read16(p) == 0x217c && bus.read32(p + 2) == 0 && bus.read16(p + 6) == 0x84 && bus.read16(p + 8) == 0x42a8
                    && bus.read16(p - 16) == 0x217c && bus.read16(p - 8) == 0x217c) {
                bus.write32(p + 2, Math.max(0, Math.min(2, craft)));
                init = p - 16;
                break;
            }
        }
        if (init < 0) throw new IllegalStateException("routine d'initialisation du joueur introuvable");
        int p1 = PARAMS, p2 = PARAMS + 0x200, block = PARAMS + 0x400;
        for (int n = 1; n <= 2; n++) {
            int st = n == 1 ? p1 : p2;
            for (int i = 0; i < 0x200; i += 2) bus.write16(st + i, 0);
            bus.write16(st + 0x74, n);
            call(init, st);
        }
        // comme le chargeur ($3fba) : sans second joueur, vies du joueur 2 = -1
        if (players < 2) bus.write16(p2 + 0x78, 0xffff);
        bus.write32(block, p1);
        bus.write32(block + 4, p2);
        bus.write32(block + 8, bus.read16(addr(0, 0xd0)));
        bus.write32(block + 0xc, 0);
        bus.write32(block + 0x10, bus.read16(addr(0, 0x2f0)));
        bus.write32(block + 0x14, bus.read32(addr(0, 0x2d0)));
        bus.write32(block + 0x18, 0);
        if (craftTable != null) {
            int table = PARAMS + 0x500;
            for (int i = 0; i < craftTable.length; i++) bus.write8(table + i, craftTable[i]);
            bus.write32(block + 0x1c, table);
        }
        bus.write32(block + 0x20, field20);
        cpu.a[0] = block;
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
        int cop = EXIT - 0x40;
        bus.write16(cop, 0x0180);
        bus.write16(cop + 2, 0x0000);
        bus.write16(cop + 4, 0x0100);
        bus.write16(cop + 6, 0x0200);
        bus.write16(cop + 8, 0xffff);
        bus.write16(cop + 10, 0xfffe);
        bus.custom[0x080 >> 1] = cop >>> 16;
        bus.custom[0x082 >> 1] = cop & 0xffff;
    }

    private static final int CALL_RET = EXIT - 0x10;

    /** Exécute un sous-programme ({@code a0} = argument) jusqu'à son RTS. */
    public void call(int pc, int a0) {
        int savedPc = cpu.pc, savedSp = cpu.a[7];
        int[] savedD = cpu.d.clone(), savedA = cpu.a.clone();
        bus.write16(CALL_RET, 0x4e71);
        cpu.a[0] = a0;
        cpu.push32(CALL_RET);
        cpu.pc = pc;
        long guard = cpu.instructions + 2_000_000;
        while (cpu.pc != CALL_RET && cpu.instructions < guard) cpu.step();
        if (cpu.pc != CALL_RET) throw new IllegalStateException("sous-programme $" + Integer.toHexString(pc) + " sans retour");
        System.arraycopy(savedD, 0, cpu.d, 0, 8);
        System.arraycopy(savedA, 0, cpu.a, 0, 8);
        cpu.a[7] = savedSp;
        cpu.pc = savedPc;
    }

    /** Adresse en RAM simulée d'un offset dans un hunk. */
    public int addr(int hunk, int offset) {
        return base[hunk] + offset;
    }

    public int peek16(int hunk, int offset) {
        return bus.read16(addr(hunk, offset));
    }

    public int peek32(int hunk, int offset) {
        return bus.read32(addr(hunk, offset));
    }

    /** Tranches par trame : le son avance et les interruptions audio sont servies entre deux tranches. */
    private static final int SLICES = 16;
    /** Échantillons stéréo produits par trame (44 100 / 50). */
    public static final int AUDIO_FRAMES = Paula.RATE / 50;
    /** Son de la dernière trame : {@link #AUDIO_FRAMES} échantillons L,R entrelacés. */
    public final short[] audio = new short[AUDIO_FRAMES * 2];

    /** Une trame : budget d'instructions découpé en tranches (son + interruptions audio), Copper puis VBL. */
    public void runFrame() {
        if (finished) return;
        long start = cpu.instructions;
        // interruption Copper : à la ligne où la liste Copper écrit INTREQ (bit 4), comme le matériel
        int copperLine = copperInterruptLine();
        long copperAt = copperLine < 0 ? Long.MAX_VALUE : (long) INSTR_PER_FRAME * copperLine / PAL_LINES;
        boolean copper = false;
        int produced = 0;
        for (int slice = 1; slice <= SLICES && !finished; slice++) {
            long sliceEnd = start + (long) INSTR_PER_FRAME * slice / SLICES;
            while (cpu.instructions < sliceEnd) {
                if (cpu.pc == EXIT) { finished = true; break; }
                if (!copper && cpu.instructions - start >= copperAt) {
                    copper = true;
                    interrupt(4);
                }
                if (pcRing != null) {
                    if (cpu.pc < 0x400 && cpu.pc != EXIT) {
                        StringBuilder sb = new StringBuilder("PC hors code $" + Integer.toHexString(cpu.pc) + " ; derniers PC (h0+) :");
                        for (int i = 0; i < pcRing.length; i++) {
                            sb.append(String.format(" %x", pcRing[(pcRingPos + i) & (pcRing.length - 1)] - base[0]));
                        }
                        throw new IllegalStateException(sb.toString());
                    }
                    pcRing[pcRingPos++ & (pcRing.length - 1)] = cpu.pc;
                }
                if (cpu.stopped) cpu.instructions++;      // STOP : on laisse filer le temps
                else cpu.step();
                // niveau 3 resté en attente (masqué) : servi dès que le masque le permet, comme le matériel
                if ((bus.intreq & bus.intena & 0x30) != 0 && (bus.intena & 0x4000) != 0 && cpu.intMask < 3)
                    interrupt((bus.intreq & bus.intena & 0x10) != 0 ? 4 : 5);
            }
            int upto = AUDIO_FRAMES * slice / SLICES;
            bus.paula.render(audio, produced * 2, upto - produced);
            produced = upto;
            audioInterrupt();
        }
        if (finished) return;
        // entrelacé (BPLCON0 bit 2) : le matériel alterne trames longues et courtes
        if ((bus.custom[0x100 >> 1] & 4) != 0 || bus.laceSeen) bus.longFrame = !bus.longFrame; else bus.longFrame = true;
        if (bus.beamOrigin >= 0) bus.beamOrigin = cpu.instructions;
        interrupt(5);
        frame++;
    }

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

    /** Interruptions audio (INTREQ bits 7-10) sur le vecteur de niveau 4 ($70). */
    private void audioInterrupt() {
        int pending = bus.intreq & bus.intena & 0x0780;
        if (pending == 0 || (bus.intena & 0x4000) == 0 || cpu.intMask >= 4) return;
        boolean wasSup = cpu.supervisor;
        int mask = cpu.intMask;
        cpu.exception(28, 4);
        int sp = cpu.a[7];
        long guard = cpu.instructions + INSTR_PER_FRAME;
        while (cpu.instructions < guard) {
            cpu.step();
            if (wasSup ? cpu.a[7] >= sp + 6 : !cpu.supervisor) break;
            if (wasSup && cpu.intMask == mask && cpu.a[7] >= sp + 6) break;
        }
    }

    private void interrupt(int bit) {
        bus.intreq |= 1 << bit;
        if (!bus.enabled(bit) || cpu.intMask >= 3) return;     // reste en attente dans INTREQ
        boolean wasSup = cpu.supervisor;
        cpu.exception(27, 3);
        int sp = cpu.a[7];
        long guard = cpu.instructions + INSTR_PER_FRAME * 2L;
        while (cpu.instructions < guard) {
            cpu.step();
            if (wasSup ? cpu.a[7] >= sp + 6 : !cpu.supervisor) break;
        }
        bus.intreq &= ~(1 << bit);
    }
}
