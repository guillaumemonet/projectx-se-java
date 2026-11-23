package px.engine;

/**
 * Mémoire du jeu, organisée comme celle du jeu d'origine (mots big-endian, mêmes adresses) : les
 * structures (objets, tables, pointeurs) gardent leur disposition et leurs valeurs, ce qui permet de
 * traduire les routines une à une et de les comparer octet pour octet au code d'origine. Aucun
 * processeur ici : les routines sont du Java qui lit et écrit cette mémoire.
 *
 * <p>Les écritures dans les registres des puces (son, couleurs…) passent par {@link #custom}.
 */
public final class Mem {

    public final byte[] ram;

    /** écritures dans les puces : registre ($000-$1FE), valeur */
    public interface Chips {
        void write(int reg, int value);
    }

    /** suivi des écritures (outils de test) */
    public java.util.function.IntConsumer writes;
    public Chips chips = (r, v) -> { };
    /** blitter qui exécute les blits programmés (null : registres seulement notés) */
    public Blitter blitter;
    /** lecture d'un registre des puces (manette, faisceau…) */
    public java.util.function.IntUnaryOperator chipRead = r -> 0;
    /** lecture d'un registre des CIA (adresse complète $BFxxxx) */
    public java.util.function.IntUnaryOperator ciaRead = a -> 0xff;

    public Mem(byte[] ram) {
        this.ram = ram;
    }

    /** hors de la mémoire (adresse sur 24 bits comme le 68000, au-delà de la RAM : rien) */
    private boolean outside(int a, int n) {
        return a < 0 || a > ram.length - n;
    }

    /** octet lu comme le bus : adresse sur 24 bits ; 0 au-delà de la RAM */
    private int slow8(int a) {
        a &= 0xffffff;
        return a < ram.length ? ram[a] & 0xff : 0;
    }

    public int u8(int a) {
        if (outside(a, 1)) return slow8(a);
        return ram[a] & 0xff;
    }

    /** mot signé */
    public short w(int a) {
        if ((a & 0xfff000) == 0xdff000) return (short) chipRead.applyAsInt(a & 0x1fe);
        if (outside(a, 2)) return (short) ((slow8(a) << 8) | slow8(a + 1));
        return (short) (((ram[a] & 0xff) << 8) | (ram[a + 1] & 0xff));
    }

    /** mot non signé */
    public int uw(int a) {
        if ((a & 0xfff000) == 0xdff000) return chipRead.applyAsInt(a & 0x1fe) & 0xffff;
        if (outside(a, 2)) return (slow8(a) << 8) | slow8(a + 1);
        return ((ram[a] & 0xff) << 8) | (ram[a + 1] & 0xff);
    }

    public int l(int a) {
        if (outside(a, 4)) return (uw(a) << 16) | uw(a + 2);
        return ((ram[a] & 0xff) << 24) | ((ram[a + 1] & 0xff) << 16) | ((ram[a + 2] & 0xff) << 8) | (ram[a + 3] & 0xff);
    }

    public void b(int a, int v) {
        if (outside(a, 1)) {
            a &= 0xffffff;
            if (a >= ram.length) return;
        }
        if (writes != null) writes.accept(a);
        ram[a] = (byte) v;
    }

    public void w(int a, int v) {
        if (outside(a, 2)) {
            b(a, v >> 8);
            b(a + 1, v);
            return;
        }
        if (writes != null) { writes.accept(a); writes.accept(a + 1); }
        ram[a] = (byte) (v >> 8);
        ram[a + 1] = (byte) v;
    }

    public void l(int a, int v) {
        w(a, v >> 16);
        w(a + 2, v);
    }

    /** écriture d'un registre des puces ({@code $DFFxxx}) */
    public void custom(int reg, int v) {
        chips.write(reg & 0x1fe, v & 0xffff);
        if (blitter != null) blitter.write(reg, v);
    }

    /** écriture d'un octet d'un CIA (filtre audio, LED) */
    public java.util.function.IntBinaryOperator ciaWrite = (a, v) -> 0;

    public void cia(int addr, int v) {
        ciaWrite.applyAsInt(addr, v & 0xff);
    }

    /** lecture d'un octet d'un CIA (clavier, manette, port parallèle) */
    public int cia(int addr) {
        return ciaRead.applyAsInt(addr) & 0xff;
    }

    /** écriture longue dans les puces (deux mots, poids fort d'abord) */
    public void customL(int reg, int v) {
        custom(reg, v >>> 16);
        custom(reg + 2, v);
    }
}
