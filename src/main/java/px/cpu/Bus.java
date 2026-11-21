package px.cpu;

/** Accès mémoire du 68000 (big-endian). Les adresses sont sur 24 bits. */
public interface Bus {

    int read8(int addr);

    int read16(int addr);

    void write8(int addr, int value);

    void write16(int addr, int value);

    default int read32(int addr) {
        return (read16(addr) << 16) | read16(addr + 2);
    }

    default void write32(int addr, int value) {
        write16(addr, value >>> 16);
        write16(addr + 2, value);
    }
}
