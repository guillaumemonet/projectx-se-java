package px.game;

/**
 * Mémoire et matériel Amiga réduits au strict nécessaire pour les programmes du jeu : 2 Mo de RAM
 * (grand-boutiste), les registres des puces, et les CIA (joystick, tir et clavier, qui viennent du clavier du
 * PC). Le blitter ({@link Blitter}) s'exécute instantanément : il est toujours « libre ». Les écritures dans
 * les registres sont mémorisées (son, couleurs…) pour qui veut les relire.
 */
public final class AmigaBus {

    public static final int RAM_SIZE = 0x200000;
    public final byte[] ram = new byte[RAM_SIZE];
    /** dernière valeur écrite dans chaque registre custom ($DFF000-$DFF1FE) */
    public final int[] custom = new int[0x100];
    /** puce son, alimentée par les écritures dans les registres AUDx et DMACON */
    public final Paula paula = new Paula(this);
    public final Blitter blitter = new Blitter(this);

    // entrées
    public volatile boolean up, down, left, right, fire;

    // état matériel simulé
    int intena, intreq;
    /**
     * CIA-A PRA, sorties : bit 0 OVL, bit 1 LED d'alimentation. LED allumée (bit à 0) = filtre audio
     * passe-bas de l'Amiga en service (le niveau 4 l'allume sous l'eau).
     */
    int ciaPraOut = 0x03;

    /** Filtre audio « LED » en service. */
    public boolean audioFilter() {
        return (ciaPraOut & 2) == 0;
    }
    /** trame longue (LOF) : alterne à chaque trame quand l'affichage est entrelacé */
    public boolean longFrame = true;
    /** vrai si la dernière image affichée était entrelacée (BPLCON0 bit 2 programmé par le Copper) */
    public boolean laceSeen;
    public int read8(int addr) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE) return ram[addr] & 0xff;
        if ((addr & 0xfff000) == 0xdff000) {
            int w = readCustom(addr & 0x1fe);
            return (addr & 1) == 0 ? w >>> 8 : w & 0xff;
        }
        if ((addr & 0xff0000) == 0xbf0000) return readCia(addr);
        return 0;
    }

    public int read16(int addr) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE - 1) return ((ram[addr] & 0xff) << 8) | (ram[addr + 1] & 0xff);
        if ((addr & 0xfff000) == 0xdff000) return readCustom(addr & 0x1fe);
        return (read8(addr) << 8) | read8(addr + 1);
    }

    public void write8(int addr, int value) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE) { ram[addr] = (byte) value; return; }
        if ((addr & 0xfff000) == 0xdff000) { writeCustom(addr & 0x1fe, (value & 0xff) * 0x101); return; }
        if (addr == 0xbfe001) { ciaPraOut = value & 0x03; return; }
    }

    public void write16(int addr, int value) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE - 1) {
            ram[addr] = (byte) (value >> 8);
            ram[addr + 1] = (byte) value;
            return;
        }
        if ((addr & 0xfff000) == 0xdff000) { writeCustom(addr & 0x1fe, value & 0xffff); return; }
        write8(addr, value >> 8);
        write8(addr + 1, value);
    }

    public int read32(int addr) {
        return (read16(addr) << 16) | read16(addr + 2);
    }

    public void write32(int addr, int value) {
        write16(addr, value >>> 16);
        write16(addr + 2, value);
    }

    // ------------------------------------------------------------------ registres des puces

    private int readCustom(int reg) {
        return switch (reg) {
            case 0x002 -> (custom[0x096 >> 1] & 0x07ff) | (blitter.zero ? 0x2000 : 0);   // DMACONR : blitter jamais occupé, BZERO
            case 0x004 -> longFrame ? 0x8000 : 0;                // VPOSR (bit 15 = trame longue)
            case 0x006 -> 0;                                     // VHPOSR : les attentes du faisceau passent par les moteurs
            case 0x00a -> 0;                                     // JOY0DAT (souris)
            case 0x00c -> joy1dat();                             // JOY1DAT (manette port 2)
            case 0x016 -> 0xff00;                                // POTGOR : 2e bouton relâché
            case 0x01c -> intena;
            case 0x01e -> intreq;
            default -> 0;
        };
    }

    private int joy1dat() {
        int r = right ? 1 : 0, l = left ? 1 : 0, dn = down ? 1 : 0, u = up ? 1 : 0;
        int b1 = r, b9 = l;
        int b0 = dn ^ b1, b8 = u ^ b9;
        return (b9 << 9) | (b8 << 8) | (b1 << 1) | b0;
    }

    private void writeCustom(int reg, int val) {
        switch (reg) {
            case 0x09a -> intena = setClr(intena, val);
            case 0x09c -> intreq = setClr(intreq, val);
            case 0x058 -> {
                custom[reg >> 1] = val;
                blitter.start(val);
            }
            case 0x096 -> {
                int before = custom[reg >> 1];
                custom[reg >> 1] = setClr(before, val);
                paula.dmacon(before, custom[reg >> 1]);
            }
            default -> custom[reg >> 1] = val;
        }
    }

    private static int setClr(int cur, int val) {
        return (val & 0x8000) != 0 ? cur | (val & 0x7fff) : cur & ~val;
    }

    /** Vrai si l'interruption {@code bit} d'INTENA est autorisée (bit maître 14 compris). */
    boolean enabled(int bit) {
        return (intena & 0x4000) != 0 && (intena & (1 << bit)) != 0;
    }

    /** Demande de l'interruption {@code bit} (INTREQ), sans l'exécuter : pour les programmes traduits en Java. */
    public void requestInterrupt(int bit) {
        intreq |= 1 << bit;
    }

    /**
     * Fin de l'interruption {@code bit} prise par un programme traduit : INTREQ effacé si elle est autorisée,
     * comme après le gestionnaire d'origine ; sinon elle reste en attente. Vrai si elle était autorisée.
     */
    public boolean acknowledgeInterrupt(int bit) {
        if (!enabled(bit)) return false;
        intreq &= ~(1 << bit);
        return true;
    }

    // ------------------------------------------------------------------ CIA

    /** registre série du CIA-A : dernier octet reçu du clavier (code brut inversé, bit 0 = relâchée) */
    private int ciaSdr = 0xff;
    private boolean ciaKeyPending;

    /** Interruptions demandées et autorisées (0 si le bit maître d'INTENA est coupé). */
    public int pendingInterrupts() {
        return (intena & 0x4000) != 0 ? intreq & intena : 0;
    }

    /** Touche enfoncée (code clavier Amiga brut, ex. $40 = Espace, $19 = P). */
    public synchronized void keyDown(int code) {
        ciaSdr = ~(code << 1) & 0xff;
        ciaKeyPending = true;
    }

    public synchronized void keyUp(int code) {
        ciaSdr = ~((code << 1) | 1) & 0xff;
        ciaKeyPending = true;
    }

    private synchronized int readCia(int addr) {
        if (addr == 0xbfec01) return ciaSdr;    // SDR : le jeu le relit à chaque scrutation
        if (addr == 0xbfed01) {                 // ICR : bit 3 = octet série reçu (lu = acquitté)
            int r = ciaKeyPending ? 0x88 : 0;
            ciaKeyPending = false;
            return r;
        }
        if (addr == 0xbfe001) {                  // PRA : bit 7 = tir manette 2, bit 6 = bouton souris (0 = appuyé)
            return (fire ? 0 : 0x80) | 0x40 | 0x3c | ciaPraOut;
        }
        return 0xff;
    }
}
