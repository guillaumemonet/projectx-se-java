package px.game;

/**
 * Affichage Amiga (OCS) reconstruit à partir de la mémoire de la machine, une fois par trame : la liste
 * Copper (COP1LC) est interprétée ligne par ligne pour connaître palette, BPLCON0/1, pointeurs et
 * modulos des plans, pointeurs des sprites ; puis chaque ligne visible est composée à partir des
 * plans en RAM et des sprites matériels. Rien n'est propre à un niveau : c'est l'écran que le jeu a
 * programmé.
 *
 * <p>Fenêtre montrée : 320 pixels lowres (640 hires) à partir de H = $81 (largeur PAL standard),
 * lignes {@link #FIRST_LINE} à {@link #FIRST_LINE} + {@link #LINES} − 1, chaque ligne sur deux rangées
 * de sortie (ou une seule par trame en mode entrelacé). Correspondances horizontales :
 * un pixel de plan d'indice {@code n} dans la ligne lue à partir de DDFSTRT s'affiche en
 * H = 2·DDFSTRT + $11 + n + délai (BPLCON1) ; un sprite de position HSTART s'affiche en H = HSTART + 1.
 * Plans à 6 sans HAM ni double champ = Extra Half-Brite. Sprites 0-3 devant les plans, 4-7 derrière
 * les pixels non nuls (BPLCON2 du jeu) ; sprites impairs « attachés » = 16 couleurs (16-31).
 */
public final class AmigaDisplay {

    /** sortie : 640 pixels hires × 576 demi-lignes (288 lignes PAL × 2 trames entrelacées) */
    public static final int WIDTH = 640, HEIGHT = 576, FIRST_LINE = 0x1c, LINES = 288;
    private static final int LEFT_H = 0x81;

    /** couleur RGB de chaque pixel, ligne par ligne */
    public final int[] rgb = new int[WIDTH * HEIGHT];
    /** diagnostic : BPLCON0 et pointeur du plan 1 au début de chaque ligne affichée */
    public final int[] debugBplcon0 = new int[LINES], debugPtr0 = new int[LINES];
    private boolean anyLace;

    // état des registres pendant le parcours
    private final int[] col = new int[32];
    private final int[] bplpt = new int[6];
    private final int[] sprpt = new int[8];
    private int bplcon2;
    private int bplcon0, bplcon1, bpl1mod, bpl2mod, ddfstrt, ddfstop, diwstrt, diwstop;

    // sprites : état DMA par sprite
    private final int[] sprPos = new int[8], sprCtl = new int[8];
    /** 0 = attend la lecture des mots de contrôle, 1 = attend VSTART, 2 = actif (données lues chaque ligne) */
    private final int[] sprState = new int[8];
    private final boolean[] sprShow = new boolean[8];
    /** première ligne du DMA sprite (fin du retour vertical) : lecture des mots de contrôle */
    private static final int SPRITE_DMA_LINE = 0x18;
    private final int[] sprDataA = new int[8], sprDataB = new int[8];

    // ligne en cours, par pixel lowres (320) ou hires (640) selon le mode
    private final int[] lineIdx = new int[WIDTH];   // indice de couleur playfield (0..63)
    private final int[] lineSpr = new int[WIDTH];   // sprite : voir drawSprites, 0 = aucun
    /** couleur affichée de chaque indice playfield sans sprite ; à refaire quand un registre de couleur ou de mode change */
    private final int[] lut = new int[64];
    private boolean lutStale;

    /**
     * Construit l'image de la trame. {@code fade} 0..16 assombrit la palette (fondus de l'interface).
     */
    public void render(AmigaBus bus, int fade) {
        int[] c = bus.custom;
        for (int i = 0; i < 32; i++) col[i] = c[(0x180 >> 1) + i];
        for (int i = 0; i < 6; i++) bplpt[i] = 0;
        for (int i = 0; i < 8; i++) sprpt[i] = ((c[(0x120 >> 1) + 2 * i] << 16) | c[(0x122 >> 1) + 2 * i]) & 0x1ffffe;
        bplcon0 = c[0x100 >> 1];
        bplcon1 = c[0x102 >> 1];
        bplcon2 = c[0x104 >> 1];
        bpl1mod = (short) c[0x108 >> 1];
        bpl2mod = (short) c[0x10a >> 1];
        ddfstrt = c[0x092 >> 1];
        ddfstop = c[0x094 >> 1];
        diwstrt = c[0x08e >> 1];
        diwstop = c[0x090 >> 1];
        for (int i = 0; i < 8; i++) {
            sprState[i] = 0;
            sprShow[i] = false;
            sprPos[i] = sprCtl[i] = 0;
            sprDataA[i] = sprDataB[i] = 0;
        }

        // liste Copper : on la parcourt en même temps que les lignes
        int cop = ((c[0x080 >> 1] << 16) | c[0x082 >> 1]) & 0x1ffffe;
        int pc = cop;
        int waitLine = 0;            // ligne à partir de laquelle la prochaine instruction s'exécute
        int beamV = 0;               // ligne où se trouve le Copper (9 bits)
        boolean past255 = false;     // après l'attente de fin de ligne 255 ($FFDF), les attentes visent $100+v
        boolean copperDone = cop == 0;
        int guard = 0;
        int lastLine = FIRST_LINE + LINES;
        anyLace = false;
        lutStale = true;

        for (int line = 0; line < lastLine; line++) {
            // exécuter les instructions Copper qui précèdent cette ligne
            while (!copperDone && waitLine <= line && guard++ < 4000) {
                int w1 = bus.read16(pc), w2 = bus.read16(pc + 2);
                pc += 4;
                if ((w1 & 1) == 0) {
                    move(bus, w1 & 0x1fe, w2);
                    if ((w1 & 0x1fe) == 0x088) pc = ((c[0x080 >> 1] << 16) | c[0x082 >> 1]) & 0x1ffffe;
                    if ((w1 & 0x1fe) == 0x08a) pc = ((c[0x084 >> 1] << 16) | c[0x086 >> 1]) & 0x1ffffe;
                } else if ((w2 & 1) == 0) {
                    if (w1 == 0xffff && w2 == 0xfffe) { copperDone = true; break; }
                    int v = w1 >>> 8, h = w1 & 0xfe;
                    // le Copper ne compare que les 8 bits bas : une ligne déjà passée ne fait pas attendre
                    int target = Math.max(beamV, (past255 ? 0x100 : 0) | v);
                    if (v == 0xff && h >= 0xd0) past255 = true;
                    beamV = target;
                    // une attente en fin de ligne (h élevé) prend effet à la ligne suivante
                    waitLine = Math.max(waitLine, target + (h >= 0xd0 ? 1 : 0));
                }
                // SKIP ignoré
            }
            spriteDma(bus, line);
            int y = line - FIRST_LINE;
            if (y >= 0) {
                debugBplcon0[y] = bplcon0;
                debugPtr0[y] = bplpt[0];
                composeLine(bus, line, y, fade);
            }
            advancePointers(line);
        }
        bus.laceSeen = anyLace;
    }

    private void move(AmigaBus bus, int reg, int val) {
        if (reg >= 0x180 && reg < 0x1c0) { col[(reg - 0x180) >> 1] = val & 0xfff; lutStale = true; return; }
        if (reg >= 0x0e0 && reg < 0x0f8) {
            int i = (reg - 0x0e0) >> 2;
            if ((reg & 2) == 0) bplpt[i] = (bplpt[i] & 0xffff) | ((val & 0x1f) << 16);
            else bplpt[i] = (bplpt[i] & 0x1f0000) | (val & 0xfffe);
            return;
        }
        if (reg >= 0x120 && reg < 0x140) {
            // nouveau pointeur : le DMA continuera à lire à partir de là (contrôle ou données selon l'état)
            int i = (reg - 0x120) >> 2;
            if ((reg & 2) == 0) sprpt[i] = (sprpt[i] & 0xffff) | ((val & 0x1f) << 16);
            else sprpt[i] = (sprpt[i] & 0x1f0000) | (val & 0xfffe);
            return;
        }
        if (reg >= 0x140 && reg < 0x180) {
            // écriture directe des mots de contrôle (le bonus positionne ainsi ses sprites ; les niveaux
            // les éteignent ainsi au-dessus de la barre) : le sprite attend son VSTART, données par DMA
            int i = (reg - 0x140) >> 3;
            switch ((reg >> 1) & 3) {
                case 0 -> sprPos[i] = val;
                case 1 -> { sprCtl[i] = val; sprState[i] = 1; sprShow[i] = false; }
                case 2 -> sprDataA[i] = val;
                default -> sprDataB[i] = val;
            }
            return;
        }
        // comme sur le matériel, ces registres gardent leur valeur d'une trame à l'autre : la trame
        // suivante repart de la dernière valeur écrite par le copper (le niveau 3 écrase la ligne DDFSTRT
        // de sa liste copper pour faire trembler l'écran et compte sur cette persistance)
        if (reg == 0x08e || reg == 0x090 || reg == 0x092 || reg == 0x094 || (reg >= 0x100 && reg <= 0x10a)) bus.custom[reg >> 1] = val;
        switch (reg) {
            case 0x100 -> { bplcon0 = val; lutStale = true; }
            case 0x102 -> bplcon1 = val;
            case 0x104 -> { bplcon2 = val; lutStale = true; }
            case 0x108 -> bpl1mod = (short) val;
            case 0x10a -> bpl2mod = (short) val;
            case 0x092 -> ddfstrt = val;
            case 0x094 -> ddfstop = val;
            case 0x08e -> diwstrt = val;
            case 0x090 -> diwstop = val;
            default -> { }
        }
    }

    private int fetchBytes() {
        int words = ((ddfstop & 0xfc) - (ddfstrt & 0xfc)) / 8 + 1;
        if ((bplcon0 & 0x8000) != 0) words *= 2;                 // hires : deux fois plus de mots
        return Math.max(0, words * 2);
    }

    private boolean inWindow(int line) {
        int vstart = diwstrt >>> 8, vstop = (diwstop >>> 8) | ((diwstop & 0x8000) == 0 ? 0x100 : 0);
        return line >= vstart && line < vstop;
    }

    private void advancePointers(int line) {
        if (!inWindow(line)) return;
        int planes = (bplcon0 >>> 12) & 7;
        int bytes = fetchBytes();
        for (int i = 0; i < planes; i++) bplpt[i] += bytes + ((i & 1) == 0 ? bpl1mod : bpl2mod);
    }

    private void composeLine(AmigaBus bus, int line, int y, int fade) {
        byte[] ram = bus.ram;
        int planes = (bplcon0 >>> 12) & 7;
        boolean hires = (bplcon0 & 0x8000) != 0;
        boolean ham = (bplcon0 & 0x800) != 0, dpf = (bplcon0 & 0x400) != 0;
        boolean lace = (bplcon0 & 4) != 0;
        if (lace) anyLace = true;
        boolean visible = inWindow(line);
        // premier pixel affiché : H = 2·DDFSTRT + $11 en lowres, + 9 en hires
        int firstH = 2 * (ddfstrt & 0xfc) + (hires ? 9 : 0x11);
        int bytes = fetchBytes();
        int d1 = bplcon1 & 15, d2 = (bplcon1 >>> 4) & 15;
        int hstart = diwstrt & 0xff, hstop = (diwstop & 0xff) | 0x100;
        // tout se calcule en pixels du mode : 1 par position H en lowres, 2 en hires
        int sh = hires ? 1 : 0, width = 320 << sh;
        // fenêtre d'affichage (DIW), en pixels de la ligne : [from, to[
        int from = visible ? Math.max(0, hstart - LEFT_H) << sh : 0, to = visible ? Math.min(320, hstop - LEFT_H) << sh : 0;
        if (to < from) to = from;
        int[] idx = lineIdx;
        java.util.Arrays.fill(idx, from, to, 0);
        for (int p = 0; p < planes; p++) {
            // le pixel x de la ligne est le pixel n = x + shift du plan
            int shift = (LEFT_H - firstH - ((p & 1) == 0 ? d1 : d2)) << sh;
            int x = Math.max(from, -shift), end = Math.min(to, bytes * 8 - shift), ptr = bplpt[p];
            while (x < end) {
                int n = x + shift, bit = 7 - (n & 7), a = ptr + (n >> 3);
                int v = a >= 0 && a < AmigaBus.RAM_SIZE ? ram[a] : 0;
                int stop = Math.min(end, x + bit + 1);
                if (v == 0) x = stop;
                else for (; x < stop; x++, bit--) idx[x] |= ((v >> bit) & 1) << p;
            }
        }
        boolean sprites = drawSprites(sh, width);

        boolean ehb = planes == 6 && !ham && !dpf && !hires;
        if (lutStale) {
            lutStale = false;
            for (int i = 0; i < 64; i++) lut[i] = toRgb(resolve(i, 0, dpf, ehb), fade);
        }
        // entrelacé : la trame longue remplit les lignes paires, la courte les impaires ; sinon les deux
        int o = (2 * y + (lace && !bus.longFrame ? 1 : 0)) * WIDTH, dup = 1 - sh;
        java.util.Arrays.fill(rgb, o, o + WIDTH, 0);                // hors fenêtre : noir
        if (hires) for (int x = from; x < to; x++) rgb[o + x] = lut[idx[x]];
        else for (int x = from, q = o + 2 * from; x < to; x++, q += 2) rgb[q] = rgb[q + 1] = lut[idx[x]];
        if (sprites) for (int x = 0; x < width; x++) {
            if (lineSpr[x] == 0) continue;
            int c = toRgb(resolve(x >= from && x < to ? idx[x] : -1, lineSpr[x], dpf, ehb), fade);
            rgb[o + (x << dup)] = c;
            rgb[o + (x << dup) + dup] = c;
        }
        if (!lace) System.arraycopy(rgb, o, rgb, o + WIDTH, WIDTH);
    }

    private int vstart(int i) {
        return (sprPos[i] >>> 8) | ((sprCtl[i] & 4) << 6);
    }

    private int vstop(int i) {
        return (sprCtl[i] >>> 8) | ((sprCtl[i] & 2) << 7);
    }

    private void fetchControl(AmigaBus bus, int i) {
        sprPos[i] = bus.read16(sprpt[i]);
        sprCtl[i] = bus.read16(sprpt[i] + 2);
        sprpt[i] += 4;
        sprState[i] = (sprPos[i] == 0 && sprCtl[i] == 0) ? 3 : 1;      // 3 = fin de liste
    }

    /** DMA sprite, ligne par ligne, comme le matériel. */
    private void spriteDma(AmigaBus bus, int line) {
        for (int i = 0; i < 8; i++) {
            sprShow[i] = false;
            // fin du retour vertical : le DMA lit les mots de contrôle, quoi que le Copper ait écrit avant
            if (line == SPRITE_DMA_LINE && sprpt[i] != 0) fetchControl(bus, i);
            else if (sprState[i] == 0) continue;
            if (sprState[i] == 1 && line == vstart(i) && vstop(i) > vstart(i)) sprState[i] = 2;
            if (sprState[i] == 2) {
                if (line >= vstop(i)) {
                    fetchControl(bus, i);                               // mots suivants = nouveau contrôle
                    if (sprState[i] == 1 && line == vstart(i) && vstop(i) > vstart(i)) sprState[i] = 2;
                    if (sprState[i] != 2) continue;
                }
                sprDataA[i] = bus.read16(sprpt[i]);
                sprDataB[i] = bus.read16(sprpt[i] + 2);
                sprpt[i] += 4;
                sprShow[i] = true;
            }
        }
    }

    /** Sprites de la ligne → lineSpr : couleur (16..31) | paire << 8 | 0x1000 (présent) ; false s'il n'y en a aucun. */
    private boolean drawSprites(int sh, int width) {
        boolean any = false;
        for (int i = 0; i < 8; i++) any |= sprShow[i];
        if (!any) return false;
        java.util.Arrays.fill(lineSpr, 0, width, 0);
        for (int pair = 3; pair >= 0; pair--) {
            int e = pair * 2, od = e + 1;
            boolean attached = (sprCtl[od] & 0x80) != 0;
            for (int s = od; s >= e; s--) {
                if (!sprShow[s]) continue;
                if (attached && s == od) continue;                     // l'impair attaché est lu avec le pair
                int hstart = ((sprPos[s] & 0xff) << 1) | (sprCtl[s] & 1);
                for (int b = 0; b < 16; b++) {
                    int lx = hstart + 1 + b - LEFT_H;
                    if (lx < 0 || 2 * lx + 1 >= WIDTH) continue;
                    int x = lx << sh;
                    int m = 0x8000 >> b;
                    int v;
                    if (attached && sprShow[od]) {
                        v = ((sprDataA[e] & m) != 0 ? 1 : 0) | ((sprDataB[e] & m) != 0 ? 2 : 0)
                                | ((sprDataA[od] & m) != 0 ? 4 : 0) | ((sprDataB[od] & m) != 0 ? 8 : 0);
                        if (v != 0) lineSpr[x] = lineSpr[x + sh] = (16 + v) | (pair << 8) | 0x1000;
                    } else {
                        v = ((sprDataA[s] & m) != 0 ? 1 : 0) | ((sprDataB[s] & m) != 0 ? 2 : 0);
                        if (v != 0) lineSpr[x] = lineSpr[x + sh] = (16 + pair * 4 + v) | (pair << 8) | 0x1000;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Priorités BPLCON2 : une paire de sprites p passe devant un décor de code PFxP si p < PFxP ;
     * en double playfield, PF2PRI met le décor 2 devant le décor 1. Renvoie la couleur 12 bits.
     */
    private int resolve(int idx, int spr, boolean dpf, boolean ehb) {
        boolean sp = (spr & 0x1000) != 0;
        int pair = (spr >> 8) & 7;
        int pf1p = bplcon2 & 7, pf2p = (bplcon2 >> 3) & 7;
        if (idx < 0) return sp ? col[spr & 31] : 0;               // hors fenêtre : sprites seuls
        if (!dpf) {
            boolean pfOpaque = idx != 0;
            if (sp && (!pfOpaque || pair < pf2p)) return col[spr & 31];
            if (ehb && idx >= 32) return (col[idx & 31] >> 1) & 0x777;
            return col[idx & 31];
        }
        int v1 = (idx & 1) | ((idx >> 1) & 2) | ((idx >> 2) & 4);
        int v2 = ((idx >> 1) & 1) | ((idx >> 2) & 2) | ((idx >> 3) & 4);
        boolean pf2First = (bplcon2 & 0x40) != 0;
        // profondeur : plus petit = devant ; un sprite de paire p est à p + 0,5
        double best = Double.MAX_VALUE;
        int colour = col[0];
        double z1 = pf1p + (pf2First ? 0.25 : 0.0), z2 = pf2p + (pf2First ? 0.0 : 0.25);
        if (v1 != 0 && z1 < best) { best = z1; colour = col[v1]; }
        if (v2 != 0 && z2 < best) { best = z2; colour = col[8 + v2]; }
        if (sp && pair + 0.5 < best) colour = col[spr & 31];
        return colour;
    }

    private static int toRgb(int c12, int fade) {
        int r = (c12 >> 8) & 15, g = (c12 >> 4) & 15, b = c12 & 15;
        if (fade < 16) { r = r * fade / 16; g = g * fade / 16; b = b * fade / 16; }
        return (r * 17) << 16 | (g * 17) << 8 | b * 17;
    }
}
