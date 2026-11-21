package px.oracle;

import px.game.OriginalLevel;

/**
 * Lecture de l'état du jeu d'origine dans la mémoire émulée, par adresses relatives aux hunks
 * (noms {@code hN_xxxx} des listings de {@code gradle coverage}).
 */
public final class Probe {

    private final OriginalLevel g;

    public Probe(OriginalLevel g) {
        this.g = g;
    }

    public int at(int hunk, int offset) {
        return g.base[hunk] + offset;
    }

    public short w(int hunk, int offset) {
        return (short) g.bus.read16(at(hunk, offset));
    }

    public int l(int hunk, int offset) {
        return g.bus.read32(at(hunk, offset));
    }

    /** mot du hunk 0 */
    public short h0(int offset) {
        return w(0, offset);
    }
}
