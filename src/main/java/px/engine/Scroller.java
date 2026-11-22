package px.engine;

/**
 * Défilement horizontal du décor et lecture de la carte, traduits du code d'origine (niveau 1,
 * hunk 0), appelés par l'interruption Copper après le déplacement du vaisseau :
 * <ul>
 *   <li>{@link #scroll} = {@code h0_5de6} : une trame sur deux, le décor avance d'un pixel
 *       ({@code h0_2a4}) ; réglage fin du défilement (BPLCON1) ;</li>
 *   <li>{@link #column} = {@code h0_5e82} : tous les 32 pas, une nouvelle colonne de la carte entre
 *       par la droite, une case de 16×16 par trame (20 rangées) ; chaque mot de carte porte la case
 *       (10 bits bas) et un code d'apparition (6 bits hauts) pour le répartiteur {@code h0_60d6} ;</li>
 *   <li>{@link #init} = {@code h0_603e} : départ (ou reprise) à une position de la carte, avec 800
 *       pas d'avance pour remplir l'écran.</li>
 * </ul>
 * Correspondance : {@code h0_2b0} phase, {@code h0_2a4} scrollX, {@code h0_2a8} scrollAlt,
 * {@code h0_60be} tick, {@code h0_60ce}/2 column, {@code (h0_60c2 − carte)}/2 mapStart,
 * {@code h0_2ac}/{@code h0_2ae} position de la dernière case posée.
 */
public final class Scroller {

    /** colonnes d'avance au départ ({@code $2c} octets) et pas d'avance de {@link #init} */
    public static final int FIRST_COLUMN = 0x16, INIT_STEPS = 800, ROWS = 20, TICKS_PER_COLUMN = 0x20;

    /**
     * Le code lit la carte à partir d'une adresse placée 40 octets ({@code $28}) avant le corps du
     * fichier de carte, et met ces 40 octets à zéro ({@code h0_15b8c}) : 20 mots nuls en tête.
     */
    public static final int MAP_LEAD = 0x28 / 2;

    private final int[] map;
    private final int mapWidth;

    public short phase, scrollX, scrollAlt, tick, drawX, drawY;
    /** colonne de carte en cours d'écriture, relative à {@link #mapStart} */
    public int column;
    /** premier mot de la rangée 0 (index dans la carte) */
    public int mapStart;
    /** BPLCON1 : décalage fin des deux champs de jeu */
    public short fine;

    /** dernière case posée par {@link #column} : rangée, case, code d'apparition ; −1 si aucune */
    public int lastRow = -1, lastTile = -1, lastSpawn = -1;

    public Scroller(int[] map, int mapWidth) {
        this.map = map;
        this.mapWidth = mapWidth;
    }

    /** {@code h0_603e} : {@code start} = position de départ dans la carte (16 unités par colonne). */
    public void init(int start, java.util.function.IntConsumer spawns) {
        tick = 0;
        drawX = drawY = 0;
        scrollX = 0;
        phase = 0;
        scrollAlt = (short) start;
        mapStart = start >>> 4;
        column = FIRST_COLUMN;
        for (int i = 0; i < INIT_STEPS; i++) {
            scroll(true);
            column(true);
            if (lastSpawn >= 0 && spawns != null) spawns.accept(lastSpawn);
        }
    }

    /** Mot de carte tel que le code le lit ({@link #MAP_LEAD} mots nuls en tête). */
    int word(int index) {
        int i = index - MAP_LEAD;
        return i < 0 || i >= map.length ? 0 : map[i] & 0xffff;
    }

    /** {@code h0_5de6}. @param enabled {@code h0_29c} : le décor avance */
    public void scroll(boolean enabled) {
        phase = (short) ~phase;
        if (phase == 0) return;                       // h0_5fda : pointeurs seulement
        if (enabled) {
            scrollX++;
            scrollAlt++;
        }
        int d2 = ~scrollX & 0xf;
        fine = (short) (d2 | d2 << 4);
    }

    /** Décalage en octets du début de ligne affiché, dû au défilement ({@code h0_2a4 / 8}). */
    public int byteOffset() {
        return (scrollX & 0xffff) >>> 3;
    }

    /** {@code h0_5e82}. @param enabled {@code h0_29c} */
    public void column(boolean enabled) {
        lastRow = lastTile = lastSpawn = -1;
        if (!enabled) return;
        tick++;
        if ((tick & 0xffff) <= ROWS) {                // cmpi.w #$14 / bls
            int row = tick - 1;
            drawY = (short) (tick << 4);
            drawX = (short) (scrollX + 0x160);
            int word = word(mapStart + row * mapWidth + column);
            lastRow = row;
            lastTile = word & 0x3ff;
            lastSpawn = word >>> 10;                  // répartiteur h0_60d6 (code 0 compris)
        } else if (tick == TICKS_PER_COLUMN) {
            tick = 0;
            column++;
        }
    }
}
