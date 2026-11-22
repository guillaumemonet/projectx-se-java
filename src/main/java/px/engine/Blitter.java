package px.engine;

/**
 * Blitter Amiga (OCS) sur la mémoire {@link Mem} : les routines traduites programment ses registres
 * comme l'original ; le blit s'exécute à l'écriture de BLTSIZE. Quatre canaux, décalages, masques
 * de premier/dernier mot, minterm, modulos, mode descendant, remplissage ; BZERO.
 */
public final class Blitter {

    private final Mem m;
    /** registres $040-$074 (index = numéro de registre / 2) */
    public final int[] reg = new int[0x100];
    /** BZERO (DMACONR bit 13) : toutes les sorties du dernier blit étaient nulles */
    public boolean zero = true;

    public Blitter(Mem m) {
        this.m = m;
    }

    /** Écriture d'un registre ; BLTSIZE lance le blit. */
    public void write(int r, int v) {
        r &= 0x1fe;
        if (r < 0x40 || r > 0x74) return;
        reg[r >> 1] = v & 0xffff;
        if (r == 0x58) start(v & 0xffff);
    }

    private int ptr(int r) {
        return ((reg[r >> 1] << 16) | reg[(r + 2) >> 1]) & 0x1ffffe;
    }

    private void setPtr(int r, int v) {
        reg[r >> 1] = (v >>> 16) & 0x1f;
        reg[(r + 2) >> 1] = v & 0xfffe;
    }

    private int rd(int a) {
        return a >= 0 && a < m.ram.length - 1 ? m.uw(a) : 0;
    }

    private void start(int size) {
        int con0 = reg[0x40 >> 1], con1 = reg[0x42 >> 1];
        if ((con1 & 1) != 0) throw new UnsupportedOperationException("blitter : mode ligne");
        int h = (size >> 6) & 0x3ff, w = size & 0x3f;
        if (h == 0) h = 1024;
        if (w == 0) w = 64;
        boolean useA = (con0 & 0x800) != 0, useB = (con0 & 0x400) != 0, useC = (con0 & 0x200) != 0, useD = (con0 & 0x100) != 0;
        int lf = con0 & 0xff;
        int ash = (con0 >>> 12) & 15, bsh = (con1 >>> 12) & 15;
        boolean desc = (con1 & 2) != 0;
        boolean fill = (con1 & 0x18) != 0, efe = (con1 & 0x10) != 0;
        int fwm = reg[0x44 >> 1], lwm = reg[0x46 >> 1];
        int apt = ptr(0x50), bpt = ptr(0x4c), cpt = ptr(0x48), dpt = ptr(0x54);
        int amod = (short) reg[0x64 >> 1], bmod = (short) reg[0x62 >> 1], cmod = (short) reg[0x60 >> 1], dmod = (short) reg[0x66 >> 1];
        int adat = reg[0x74 >> 1], bdat = reg[0x72 >> 1], cdat = reg[0x70 >> 1];
        int step = desc ? -2 : 2;
        if (desc) { amod = -amod; bmod = -bmod; cmod = -cmod; dmod = -dmod; }
        int prevA = 0, prevB = 0, any = 0;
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
                if (fill) {
                    int out = 0;
                    for (int bit = 0; bit < 16; bit++) {
                        int mask = 1 << bit;
                        boolean src = (d & mask) != 0;
                        if (src) fc = !fc;
                        if (efe ? (fc ^ src) : (fc || src)) out |= mask;
                    }
                    d = out;
                }
                any |= d;
                if (useD) {
                    if (dpt >= 0 && dpt < m.ram.length - 1) m.w(dpt, d);
                    dpt += step;
                }
            }
            if (useA) apt += amod;
            if (useB) bpt += bmod;
            if (useC) cpt += cmod;
            if (useD) dpt += dmod;
        }
        zero = (any & 0xffff) == 0;
        setPtr(0x50, apt);
        setPtr(0x4c, bpt);
        setPtr(0x48, cpt);
        setPtr(0x54, dpt);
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
