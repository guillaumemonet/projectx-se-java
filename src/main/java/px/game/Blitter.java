package px.game;

/**
 * Blitter Amiga (OCS), exécuté instantanément à l'écriture de BLTSIZE : le jeu dessine ainsi lui-même
 * ses bobs, restaure les fonds et recopie son HUD dans la mémoire émulée.
 *
 * <p>Gère : 4 canaux A/B/C/D, décalages ASH/BSH (avec le mot précédent conservé d'une ligne à l'autre,
 * comme le circuit), masques premier/dernier mot sur A, minterm, modulos, mode descendant, et le
 * remplissage (inclusif/exclusif). Le mode ligne n'est pas géré (signalé une fois).
 */
public final class Blitter {

    private final AmigaBus bus;
    private boolean warnedLine;
    long blits;
    /** BZERO (DMACONR bit 13) : toutes les sorties D du dernier blit étaient nulles, même si D n'est pas
     *  écrit ; les jeux s'en servent pour les collisions au pixel près (ET entre le vaisseau et le décor) */
    boolean zero = true;
    /** diagnostic : nombre de blits par combinaison (BLTCON0 & 0x0fff, BLTCON1 & 0x1f) */
    public final java.util.Map<String, Integer> stats = new java.util.TreeMap<>();
    public boolean collectStats;

    Blitter(AmigaBus bus) {
        this.bus = bus;
    }

    private int reg(int r) {
        return bus.custom[r >> 1];
    }

    private int ptr(int r) {
        return ((reg(r) << 16) | reg(r + 2)) & 0x1ffffe;
    }

    private void setPtr(int r, int v) {
        bus.custom[r >> 1] = (v >>> 16) & 0x1f;
        bus.custom[(r + 2) >> 1] = v & 0xfffe;
    }

    private int rd(int a) {
        return a >= 0 && a < AmigaBus.RAM_SIZE - 1 ? ((bus.ram[a] & 0xff) << 8) | (bus.ram[a + 1] & 0xff) : 0;
    }

    private void wr(int a, int v) {
        if (a >= 0 && a < AmigaBus.RAM_SIZE - 1) {
            if (bus.watch >= 0) bus.watched(a, 2, "blitter");
            if (bus.ramWrite != null) { bus.ramWrite.accept(a); bus.ramWrite.accept(a + 1); }
            bus.ram[a] = (byte) (v >> 8);
            bus.ram[a + 1] = (byte) v;
        }
    }

    void start(int size) {
        int con0 = reg(0x040), con1 = reg(0x042);
        if ((con1 & 1) != 0) {
            if (!warnedLine) System.err.println("[blitter] mode ligne non géré");
            warnedLine = true;
            return;
        }
        blits++;
        if (collectStats) stats.merge(String.format("con0=%04x con1=%04x desc=%b", con0 & 0x0fff, con1 & 0x1f, (con1 & 2) != 0), 1, Integer::sum);
        int h = (size >> 6) & 0x3ff, w = size & 0x3f;
        if (h == 0) h = 1024;
        if (w == 0) w = 64;
        boolean useA = (con0 & 0x800) != 0, useB = (con0 & 0x400) != 0, useC = (con0 & 0x200) != 0, useD = (con0 & 0x100) != 0;
        int lf = con0 & 0xff;
        int ash = (con0 >>> 12) & 15, bsh = (con1 >>> 12) & 15;
        boolean desc = (con1 & 2) != 0;
        boolean fill = (con1 & 0x18) != 0, efe = (con1 & 0x10) != 0;
        int fwm = reg(0x044), lwm = reg(0x046);
        int apt = ptr(0x050), bpt = ptr(0x04c), cpt = ptr(0x048), dpt = ptr(0x054);
        int amod = (short) reg(0x064), bmod = (short) reg(0x062), cmod = (short) reg(0x060), dmod = (short) reg(0x066);
        int adat = reg(0x074), bdat = reg(0x072), cdat = reg(0x070);
        int step = desc ? -2 : 2;
        if (desc) { amod = -amod; bmod = -bmod; cmod = -cmod; dmod = -dmod; }
        int prevA = 0, prevB = 0;
        int any = 0;
        for (int y = 0; y < h; y++) {
            boolean fc = (con1 & 4) != 0;
            for (int x = 0; x < w; x++) {
                int a = useA ? rd(apt) : adat;
                if (useA) apt += step;
                if (x == 0) a &= fwm;
                if (x == w - 1) a &= lwm;
                int b = useB ? rd(bpt) : bdat;
                if (useB) bpt += step;
                int c = useC ? rd(cpt) : cdat;
                if (useC) cpt += step;
                int as, bs;
                if (!desc) {
                    as = (((prevA << 16) | a) >>> ash) & 0xffff;
                    bs = (((prevB << 16) | b) >>> bsh) & 0xffff;
                } else {
                    as = (((a << 16) | prevA) >>> (16 - ash)) & 0xffff;
                    bs = (((b << 16) | prevB) >>> (16 - bsh)) & 0xffff;
                }
                prevA = a;
                prevB = b;
                int d = minterm(lf, as, bs, c);
                if (fill) {                          // remplissage, de droite à gauche (mode descendant)
                    int out = 0;
                    for (int bit = 0; bit < 16; bit++) {
                        int m = 1 << bit;
                        boolean src = (d & m) != 0;
                        if (src) fc = !fc;
                        boolean o = efe ? (fc ^ src) : (fc || src);
                        if (o) out |= m;
                    }
                    d = out;
                }
                any |= d;
                if (useD) {
                    wr(dpt, d);
                    dpt += step;
                }
            }
            if (useA) apt += amod;
            if (useB) bpt += bmod;
            if (useC) cpt += cmod;
            if (useD) dpt += dmod;
        }
        zero = (any & 0xffff) == 0;
        setPtr(0x050, apt);
        setPtr(0x04c, bpt);
        setPtr(0x048, cpt);
        setPtr(0x054, dpt);
    }

    private static int minterm(int lf, int a, int b, int c) {
        int d = 0;
        if ((lf & 0x80) != 0) d |= a & b & c;
        if ((lf & 0x40) != 0) d |= a & b & ~c;
        if ((lf & 0x20) != 0) d |= a & ~b & c;
        if ((lf & 0x10) != 0) d |= a & ~b & ~c;
        if ((lf & 0x08) != 0) d |= ~a & b & c;
        if ((lf & 0x04) != 0) d |= ~a & b & ~c;
        if ((lf & 0x02) != 0) d |= ~a & ~b & c;
        if ((lf & 0x01) != 0) d |= ~a & ~b & ~c;
        return d & 0xffff;
    }
}
