package px.game;

import px.cpu.Bus;

/**
 * Mémoire et matériel Amiga réduits au strict nécessaire pour faire tourner la logique du jeu :
 * 2 Mo de RAM, et quelques registres simulés. Le blitter ({@link Blitter}) s'exécute instantanément
 * (il est donc toujours « libre »), le faisceau vidéo avance avec le nombre d'instructions, le
 * joystick, le bouton de tir et le clavier (CIA) viennent du clavier du PC. Les écritures dans les registres sont mémorisées (son, couleurs…)
 * pour qui veut les relire.
 */
public final class AmigaBus implements Bus {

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
    /** horloge : le faisceau vidéo avance avec le nombre d'instructions exécutées */
    java.util.function.LongSupplier clock = () -> 0;
    int instrPerFrame = 140_000;

    /**
     * Instruction de la dernière VBL : le faisceau repart alors de la ligne 0, comme sur le matériel (et la
     * VBL tombe toujours au même endroit pour un programme calé sur le faisceau, le bonus). −1 : le faisceau
     * suit l'horloge seule, et la VBL dérive d'une trame à l'autre de la durée de son interruption.
     */
    public long beamOrigin = -1;

    private int beamLine() {
        long c = beamOrigin < 0 ? clock.getAsLong() % instrPerFrame : Math.min(clock.getAsLong() - beamOrigin, instrPerFrame - 1);
        return (int) (c * 313 / instrPerFrame);
    }

    private int beamTick() {
        long perLine = Math.max(1, instrPerFrame / 313);
        return (int) ((clock.getAsLong() % perLine) * 227 / perLine);
    }

    /** Signale les accès hors RAM et hors matériel connu (aide au débogage). */
    public boolean traceUnknown;
    public java.util.function.IntSupplier pcSupplier = () -> 0;
    private int traces;
    /** débogage : adresse RAM surveillée (−1 = aucune) ; chaque écriture qui la touche est signalée */
    public int watch = -1;
    /** outils de test (oracle) : appelé avant chaque écriture d'un octet de RAM par le processeur */
    public java.util.function.IntConsumer ramWrite;
    /** outils de test (oracle) : écriture d'un registre des puces (registre, valeur) */
    public java.util.function.BiConsumer<Integer, Integer> customWrite;
    /** outils de test (oracle) : lecture d'un registre CIA (adresse, valeur lue) */
    public java.util.function.BiConsumer<Integer, Integer> ciaRead;

    void watched(int addr, int len, String who) {
        if (watch >= 0 && addr <= watch && watch < addr + len)
            System.err.printf("[watch] %s écrit $%06x (pc $%06x)%n", who, addr, pcSupplier.getAsInt());
    }

    @Override
    public int read8(int addr) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE) return ram[addr] & 0xff;
        if ((addr & 0xfff000) == 0xdff000) {
            int w = readCustom(addr & 0x1fe);
            return (addr & 1) == 0 ? w >>> 8 : w & 0xff;
        }
        if ((addr & 0xff0000) == 0xbf0000) return readCia(addr);
        if (traceUnknown && traces++ < 12) System.err.printf("[bus] lecture $%06x (pc $%06x)%n", addr, pcSupplier.getAsInt());
        return 0;
    }

    @Override
    public int read16(int addr) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE - 1) return ((ram[addr] & 0xff) << 8) | (ram[addr + 1] & 0xff);
        if ((addr & 0xfff000) == 0xdff000) return readCustom(addr & 0x1fe);
        return (read8(addr) << 8) | read8(addr + 1);
    }

    @Override
    public void write8(int addr, int value) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE) { if (watch >= 0) watched(addr, 1, "cpu"); if (ramWrite != null) ramWrite.accept(addr); ram[addr] = (byte) value; return; }
        if ((addr & 0xfff000) == 0xdff000) { if (customWrite != null) customWrite.accept(addr & 0x1fe, (value & 0xff) * 0x101); writeCustom(addr & 0x1fe, (value & 0xff) * 0x101); return; }
        if (addr == 0xbfe001) { ciaPraOut = value & 0x03; return; }
        if (traceUnknown && (addr & 0xff0000) != 0xbf0000 && traces++ < 12) System.err.printf("[bus] écriture $%06x (pc $%06x)%n", addr, pcSupplier.getAsInt());
    }

    @Override
    public void write16(int addr, int value) {
        addr &= 0xffffff;
        if (addr < RAM_SIZE - 1) {
            if (watch >= 0) watched(addr, 2, "cpu");
            if (ramWrite != null) { ramWrite.accept(addr); ramWrite.accept(addr + 1); }
            ram[addr] = (byte) (value >> 8);
            ram[addr + 1] = (byte) value;
            return;
        }
        if ((addr & 0xfff000) == 0xdff000) { if (customWrite != null) customWrite.accept(addr & 0x1fe, value & 0xffff); writeCustom(addr & 0x1fe, value & 0xffff); return; }
        write8(addr, value >> 8);
        write8(addr + 1, value);
    }

    // ------------------------------------------------------------------ custom chips

    private int readCustom(int reg) {
        return switch (reg) {
            case 0x002 -> (custom[0x096 >> 1] & 0x07ff) | (blitter.zero ? 0x2000 : 0);   // DMACONR : blitter jamais occupé, BZERO
            case 0x004 -> (longFrame ? 0x8000 : 0) | ((beamLine() >> 8) & 1);   // VPOSR (bit 15 = trame longue)
            case 0x006 -> ((beamLine() & 0xff) << 8) | (beamTick() & 0xff); // VHPOSR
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
     * comme après le gestionnaire du 68000 ; sinon elle reste en attente. Vrai si elle était autorisée.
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

    /** Touche enfoncée (code clavier Amiga brut, ex. $40 = Espace, $19 = P). */
    /** Interruptions demandées et autorisées (0 si le bit maître d'INTENA est coupé). */
    public int pendingInterrupts() {
        return (intena & 0x4000) != 0 ? intreq & intena : 0;
    }

    public synchronized void keyDown(int code) {
        ciaSdr = ~(code << 1) & 0xff;
        ciaKeyPending = true;
    }

    public synchronized void keyUp(int code) {
        ciaSdr = ~((code << 1) | 1) & 0xff;
        ciaKeyPending = true;
    }

    private int readCia(int addr) {
        int v = readCia0(addr);
        if (ciaRead != null) ciaRead.accept(addr, v);
        return v;
    }

    private synchronized int readCia0(int addr) {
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
