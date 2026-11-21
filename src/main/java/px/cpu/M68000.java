package px.cpu;

/**
 * Interpréteur 68000 (mode utilisateur + exceptions/RTE), suffisant pour exécuter la logique de jeu
 * d'origine. Pas de timing au cycle près : on compte des instructions.
 *
 * <p>Couvre : MOVE/MOVEA/MOVEQ/MOVEM/MOVEP, LEA/PEA, ADD/SUB/CMP/AND/OR/EOR (+A, +I, +Q, +X),
 * CLR/TST/NEG/NEGX/NOT/EXT/SWAP/EXG, Bcc/BRA/BSR/DBcc/Scc/JMP/JSR/RTS/RTE/RTR, MULU/MULS/DIVU/DIVS,
 * ABCD/SBCD/NBCD, décalages et rotations, BTST/BSET/BCLR/BCHG, LINK/UNLK, CHK, TAS, TRAP, CMPM,
 * MOVE vers/depuis SR/CCR/USP, ANDI/ORI/EORI vers CCR/SR.
 */
public final class M68000 {

    public final int[] d = new int[8];
    /** a[7] = pile active */
    public final int[] a = new int[8];
    public int pc;
    public boolean x, n, z, v, c;
    public boolean supervisor = true;
    public int intMask = 7;
    public int usp, ssp;
    public long instructions;
    public boolean stopped;

    private final Bus bus;
    private int opPc;

    public M68000(Bus bus) {
        this.bus = bus;
    }

    /** Exception levée quand le code fait quelque chose d'inattendu (instruction illégale…). */
    public static final class CpuException extends RuntimeException {
        public CpuException(String msg) {
            super(msg);
        }
    }

    // ------------------------------------------------------------------ SR

    public int sr() {
        return (supervisor ? 0x2000 : 0) | (intMask << 8) | ccr();
    }

    public int ccr() {
        return (x ? 16 : 0) | (n ? 8 : 0) | (z ? 4 : 0) | (v ? 2 : 0) | (c ? 1 : 0);
    }

    public void setCcr(int v8) {
        x = (v8 & 16) != 0;
        n = (v8 & 8) != 0;
        z = (v8 & 4) != 0;
        v = (v8 & 2) != 0;
        c = (v8 & 1) != 0;
    }

    public void setSr(int s) {
        boolean sup = (s & 0x2000) != 0;
        if (sup != supervisor) {
            if (supervisor) {
                ssp = a[7];
                a[7] = usp;
            } else {
                usp = a[7];
                a[7] = ssp;
            }
            supervisor = sup;
        }
        intMask = (s >> 8) & 7;
        setCcr(s);
    }

    /** Déclenche une exception/interruption : empile PC et SR, saute au vecteur. */
    public void exception(int vector, int newMask) {
        int old = sr();
        setSr((old | 0x2000) & ~0x8000);
        if (newMask >= 0) intMask = newMask;
        push32(pc);
        push16(old);
        pc = bus.read32(vector * 4);
        stopped = false;
    }

    // ------------------------------------------------------------------ pile / fetch

    private int fetch16() {
        int w = bus.read16(pc);
        pc += 2;
        return w;
    }

    private int fetch32() {
        int l = bus.read32(pc);
        pc += 4;
        return l;
    }

    public void push32(int val) {
        a[7] -= 4;
        bus.write32(a[7], val);
    }

    public void push16(int val) {
        a[7] -= 2;
        bus.write16(a[7], val);
    }

    public int pop32() {
        int r = bus.read32(a[7]);
        a[7] += 4;
        return r;
    }

    public int pop16() {
        int r = bus.read16(a[7]);
        a[7] += 2;
        return r;
    }

    // ------------------------------------------------------------------ tailles

    private static int mask(int size) {
        return size == 1 ? 0xff : size == 2 ? 0xffff : 0xffffffff;
    }

    private static int msb(int size) {
        return size == 1 ? 0x80 : size == 2 ? 0x8000 : 0x80000000;
    }

    private static int sext(int val, int size) {
        return size == 1 ? (byte) val : size == 2 ? (short) val : val;
    }

    private int read(int addr, int size) {
        return size == 1 ? bus.read8(addr) : size == 2 ? bus.read16(addr) : bus.read32(addr);
    }

    private void write(int addr, int size, int val) {
        if (size == 1) bus.write8(addr, val);
        else if (size == 2) bus.write16(addr, val);
        else bus.write32(addr, val);
    }

    // ------------------------------------------------------------------ adressage

    /** Opérande décodé : registre de données (kind 0), d'adresse (1), mémoire (2), immédiat (3). */
    private int eaKind, eaReg, eaAddr, eaImm;

    private void decodeEa(int mode, int reg, int size) {
        switch (mode) {
            case 0 -> { eaKind = 0; eaReg = reg; }
            case 1 -> { eaKind = 1; eaReg = reg; }
            case 2 -> { eaKind = 2; eaAddr = a[reg]; }
            case 3 -> {
                eaKind = 2;
                eaAddr = a[reg];
                a[reg] += (reg == 7 && size == 1) ? 2 : size;
            }
            case 4 -> {
                eaKind = 2;
                a[reg] -= (reg == 7 && size == 1) ? 2 : size;
                eaAddr = a[reg];
            }
            case 5 -> { eaKind = 2; eaAddr = a[reg] + (short) fetch16(); }
            case 6 -> { eaKind = 2; eaAddr = indexed(a[reg]); }
            case 7 -> {
                switch (reg) {
                    case 0 -> { eaKind = 2; eaAddr = (short) fetch16(); }
                    case 1 -> { eaKind = 2; eaAddr = fetch32(); }
                    case 2 -> { int base = pc; eaKind = 2; eaAddr = base + (short) fetch16(); }
                    case 3 -> { int base = pc; eaKind = 2; eaAddr = indexed(base); }
                    case 4 -> {
                        eaKind = 3;
                        if (size == 4) eaImm = fetch32();
                        else eaImm = fetch16() & mask(size);
                    }
                    default -> throw illegal();
                }
            }
            default -> throw illegal();
        }
    }

    private int indexed(int base) {
        int ext = fetch16();
        int r = (ext >> 12) & 7;
        int idx = (ext & 0x8000) != 0 ? a[r] : d[r];
        if ((ext & 0x800) == 0) idx = (short) idx;
        return base + idx + (byte) ext;
    }

    private int readEa(int size) {
        return switch (eaKind) {
            case 0 -> d[eaReg] & mask(size);
            case 1 -> a[eaReg] & mask(size);
            case 2 -> read(eaAddr, size) & mask(size);
            default -> eaImm & mask(size);
        };
    }

    private void writeEa(int size, int val) {
        switch (eaKind) {
            case 0 -> d[eaReg] = size == 4 ? val : (d[eaReg] & ~mask(size)) | (val & mask(size));
            case 1 -> a[eaReg] = size == 2 ? (short) val : val;
            case 2 -> write(eaAddr, size, val);
            default -> throw illegal();
        }
    }

    private CpuException illegal() {
        return new CpuException(String.format("instruction non gérée %04x en $%06x", bus.read16(opPc), opPc));
    }

    // ------------------------------------------------------------------ drapeaux

    private void logic(int res, int size) {
        res &= mask(size);
        n = (res & msb(size)) != 0;
        z = res == 0;
        v = false;
        c = false;
    }

    private int add(int s, int dd, int size, boolean withX) {
        long m = mask(size) & 0xffffffffL;
        long sv = s & m, dv = dd & m;
        long r = sv + dv + (withX && x ? 1 : 0);
        int res = (int) (r & m);
        int sm = msb(size);
        c = x = (r & ~m) != 0;
        v = ((~(s ^ dd) & (s ^ res)) & sm) != 0;
        n = (res & sm) != 0;
        if (withX) { if (res != 0) z = false; } else z = res == 0;
        return res;
    }

    private int sub(int s, int dd, int size, boolean withX, boolean setX) {
        long m = mask(size) & 0xffffffffL;
        long sv = s & m, dv = dd & m;
        long r = dv - sv - (withX && x ? 1 : 0);
        int res = (int) (r & m);
        int sm = msb(size);
        c = r < 0;
        if (setX) x = c;
        v = (((s ^ dd) & (res ^ dd)) & sm) != 0;
        n = (res & sm) != 0;
        if (withX) { if (res != 0) z = false; } else z = res == 0;
        return res;
    }

    private boolean cond(int cc) {
        return switch (cc) {
            case 0 -> true;
            case 1 -> false;
            case 2 -> !c && !z;
            case 3 -> c || z;
            case 4 -> !c;
            case 5 -> c;
            case 6 -> !z;
            case 7 -> z;
            case 8 -> !v;
            case 9 -> v;
            case 10 -> !n;
            case 11 -> n;
            case 12 -> n == v;
            case 13 -> n != v;
            case 14 -> !z && n == v;
            default -> z || n != v;
        };
    }

    // ------------------------------------------------------------------ exécution

    /** Exécute une instruction. */
    /** outils de mise au point (couverture, traces) : appelé avec l'adresse de chaque instruction exécutée */
    public java.util.function.IntConsumer tracer;

    public void step() {
        if (stopped) return;
        if (tracer != null) tracer.accept(pc);
        opPc = pc;
        int op = fetch16();
        instructions++;
        int mode = (op >> 3) & 7, reg = op & 7;
        switch (op >>> 12) {
            case 0 -> group0(op, mode, reg);
            case 1, 2, 3 -> {
                int size = (op >>> 12) == 1 ? 1 : (op >>> 12) == 3 ? 2 : 4;
                decodeEa(mode, reg, size);
                int val = readEa(size);
                int dm = (op >> 6) & 7, dr = (op >> 9) & 7;
                if (dm == 1) {
                    a[dr] = sext(val, size);
                } else {
                    decodeEa(dm, dr, size);
                    writeEa(size, val);
                    logic(val, size);
                }
            }
            case 4 -> group4(op, mode, reg);
            case 5 -> group5(op, mode, reg);
            case 6 -> {
                int cc = (op >> 8) & 15;
                int disp = (byte) op;
                int base = pc;
                if (disp == 0) disp = (short) fetch16();
                if (cc == 1) {
                    push32(pc);
                    pc = base + disp;
                } else if (cond(cc)) pc = base + disp;
            }
            case 7 -> {
                if ((op & 0x100) != 0) throw illegal();
                int val = (byte) op;
                d[(op >> 9) & 7] = val;
                logic(val, 4);
            }
            case 8 -> group8(op, mode, reg);
            case 9, 13 -> groupAddSub(op, mode, reg, (op >>> 12) == 13);
            case 11 -> groupB(op, mode, reg);
            case 12 -> groupC(op, mode, reg);
            case 14 -> groupE(op, mode, reg);
            default -> throw illegal();
        }
    }

    private int size2(int bits) {
        return bits == 0 ? 1 : bits == 1 ? 2 : 4;
    }

    private void group0(int op, int mode, int reg) {
        if ((op & 0x138) == 0x108) {            // MOVEP
            int dr = (op >> 9) & 7;
            int addr = a[reg] + (short) fetch16();
            int opm = (op >> 6) & 7;
            switch (opm) {
                case 4 -> d[dr] = (d[dr] & 0xffff0000) | (bus.read8(addr) << 8) | bus.read8(addr + 2);
                case 5 -> d[dr] = (bus.read8(addr) << 24) | (bus.read8(addr + 2) << 16) | (bus.read8(addr + 4) << 8) | bus.read8(addr + 6);
                case 6 -> { bus.write8(addr, d[dr] >> 8); bus.write8(addr + 2, d[dr]); }
                default -> { bus.write8(addr, d[dr] >> 24); bus.write8(addr + 2, d[dr] >> 16); bus.write8(addr + 4, d[dr] >> 8); bus.write8(addr + 6, d[dr]); }
            }
            return;
        }
        if ((op & 0x100) != 0 || (op & 0xff00) == 0x0800) {   // BTST/BCHG/BCLR/BSET
            int bit = (op & 0x100) != 0 ? d[(op >> 9) & 7] : fetch16() & 0xff;
            int kind = (op >> 6) & 3;
            if (mode == 0) {
                bit &= 31;
                z = (d[reg] & (1 << bit)) == 0;
                if (kind == 1) d[reg] ^= 1 << bit;
                else if (kind == 2) d[reg] &= ~(1 << bit);
                else if (kind == 3) d[reg] |= 1 << bit;
            } else {
                bit &= 7;
                decodeEa(mode, reg, 1);
                int val = readEa(1);
                z = (val & (1 << bit)) == 0;
                if (kind != 0) {
                    if (kind == 1) val ^= 1 << bit;
                    else if (kind == 2) val &= ~(1 << bit);
                    else val |= 1 << bit;
                    writeEa(1, val);
                }
            }
            return;
        }
        int kind = (op >> 9) & 7;
        int size = size2((op >> 6) & 3);
        if (mode == 7 && reg == 4) {            // vers CCR / SR
            int imm = fetch16();
            int cur = size == 1 ? ccr() : sr();
            int res = switch (kind) {
                case 0 -> cur | imm;
                case 1 -> cur & imm;
                case 5 -> cur ^ imm;
                default -> throw illegal();
            };
            if (size == 1) setCcr(res); else setSr(res);
            return;
        }
        int imm = size == 4 ? fetch32() : fetch16() & mask(size);
        decodeEa(mode, reg, size);
        int dv = readEa(size);
        switch (kind) {
            case 0 -> { int r = dv | imm; writeEa(size, r); logic(r, size); }
            case 1 -> { int r = dv & imm; writeEa(size, r); logic(r, size); }
            case 2 -> writeEa(size, sub(imm, dv, size, false, true));
            case 3 -> writeEa(size, add(imm, dv, size, false));
            case 5 -> { int r = dv ^ imm; writeEa(size, r); logic(r, size); }
            case 6 -> sub(imm, dv, size, false, false);
            default -> throw illegal();
        }
    }

    private void group4(int op, int mode, int reg) {
        if (op == 0x4e75) { pc = pop32(); return; }
        if (op == 0x4e71) return;
        if (op == 0x4e73) { int s = pop16(); pc = pop32(); setSr(s); return; }
        if (op == 0x4e77) { setCcr(pop16()); pc = pop32(); return; }
        if (op == 0x4e72) { setSr(fetch16()); stopped = true; return; }
        if (op == 0x4e70) return;                // RESET
        if (op == 0x4e76) { if (v) exception(7, -1); return; }
        if ((op & 0xfff0) == 0x4e40) { exception(32 + (op & 15), -1); return; }
        if ((op & 0xfff8) == 0x4e50) { push32(a[reg]); a[reg] = a[7]; a[7] += (short) fetch16(); return; }
        if ((op & 0xfff8) == 0x4e58) { a[7] = a[reg]; a[reg] = pop32(); return; }
        if ((op & 0xfff8) == 0x4e60) { usp = a[reg]; return; }
        if ((op & 0xfff8) == 0x4e68) { a[reg] = usp; return; }
        if ((op & 0xffc0) == 0x4e80 || (op & 0xffc0) == 0x4ec0) {    // JSR / JMP
            decodeEa(mode, reg, 4);
            if ((op & 0x40) == 0) push32(pc);
            pc = eaAddr;
            return;
        }
        if ((op & 0xf1c0) == 0x41c0) { decodeEa(mode, reg, 4); a[(op >> 9) & 7] = eaAddr; return; }   // LEA
        if ((op & 0xfff8) == 0x4840) {                                                                 // SWAP
            d[reg] = (d[reg] >>> 16) | (d[reg] << 16);
            logic(d[reg], 4);
            return;
        }
        if ((op & 0xffc0) == 0x4840) { decodeEa(mode, reg, 4); push32(eaAddr); return; }               // PEA
        if ((op & 0xfff8) == 0x4880) { d[reg] = (d[reg] & 0xffff0000) | ((byte) d[reg] & 0xffff); logic(d[reg], 2); return; }
        if ((op & 0xfff8) == 0x48c0) { d[reg] = (short) d[reg]; logic(d[reg], 4); return; }
        if ((op & 0xfb80) == 0x4880) { movem(op, mode, reg); return; }
        if ((op & 0xffc0) == 0x40c0) { decodeEa(mode, reg, 2); writeEa(2, sr()); return; }            // MOVE from SR
        if ((op & 0xffc0) == 0x44c0) { decodeEa(mode, reg, 2); setCcr(readEa(2)); return; }
        if ((op & 0xffc0) == 0x46c0) { decodeEa(mode, reg, 2); setSr(readEa(2)); return; }
        if ((op & 0xffc0) == 0x4ac0) {                                                                 // TAS
            decodeEa(mode, reg, 1);
            int val = readEa(1);
            logic(val, 1);
            writeEa(1, val | 0x80);
            return;
        }
        if ((op & 0xffc0) == 0x4800) {                                                                 // NBCD
            decodeEa(mode, reg, 1);
            writeEa(1, bcdSub(readEa(1), 0));
            return;
        }
        if ((op & 0xf1c0) == 0x4180) {                                                                 // CHK
            decodeEa(mode, reg, 2);
            int bound = (short) readEa(2);
            int val = (short) d[(op >> 9) & 7];
            if (val < 0 || val > bound) { n = val < 0; exception(6, -1); }
            return;
        }
        int sizeBits = (op >> 6) & 3;
        if (sizeBits == 3) throw illegal();
        int size = size2(sizeBits);
        decodeEa(mode, reg, size);
        switch (op & 0xff00) {
            case 0x4000 -> writeEa(size, sub(readEa(size), 0, size, true, true));         // NEGX
            case 0x4200 -> { writeEa(size, 0); n = false; z = true; v = false; c = false; }
            case 0x4400 -> writeEa(size, sub(readEa(size), 0, size, false, true));        // NEG
            case 0x4600 -> { int r = ~readEa(size); writeEa(size, r); logic(r, size); }
            case 0x4a00 -> logic(readEa(size), size);
            default -> throw illegal();
        }
    }

    private void movem(int op, int mode, int reg) {
        int maskBits = fetch16();
        int size = (op & 0x40) != 0 ? 4 : 2;
        boolean toRegs = (op & 0x400) != 0;
        if (!toRegs && mode == 4) {                     // -(An) : ordre inversé
            int addr = a[reg];
            for (int i = 15; i >= 0; i--) {
                if ((maskBits & (1 << (15 - i))) == 0) continue;
                addr -= size;
                int val = i < 8 ? d[i] : a[i - 8];
                write(addr, size, val);
            }
            a[reg] = addr;
            return;
        }
        int addr;
        if (mode == 3) addr = a[reg];
        else { decodeEa(mode, reg, size); addr = eaAddr; }
        for (int i = 0; i < 16; i++) {
            if ((maskBits & (1 << i)) == 0) continue;
            if (toRegs) {
                int val = sext(read(addr, size), size);
                if (i < 8) d[i] = size == 4 ? val : (d[i] & 0) | val; else a[i - 8] = val;
            } else {
                write(addr, size, i < 8 ? d[i] : a[i - 8]);
            }
            addr += size;
        }
        if (mode == 3) a[reg] = addr;
    }

    private void group5(int op, int mode, int reg) {
        int sizeBits = (op >> 6) & 3;
        if (sizeBits == 3) {
            int cc = (op >> 8) & 15;
            if (mode == 1) {                         // DBcc
                int base = pc;
                int disp = (short) fetch16();
                if (!cond(cc)) {
                    int cnt = (short) d[reg] - 1;
                    d[reg] = (d[reg] & 0xffff0000) | (cnt & 0xffff);
                    if (cnt != -1) pc = base + disp;
                }
            } else {                                 // Scc
                decodeEa(mode, reg, 1);
                writeEa(1, cond(cc) ? 0xff : 0);
            }
            return;
        }
        int size = size2(sizeBits);
        int q = (op >> 9) & 7;
        if (q == 0) q = 8;
        if (mode == 1) {                             // adresse : pas de drapeaux, 32 bits
            a[reg] += (op & 0x100) != 0 ? -q : q;
            return;
        }
        decodeEa(mode, reg, size);
        int dv = readEa(size);
        writeEa(size, (op & 0x100) != 0 ? sub(q, dv, size, false, true) : add(q, dv, size, false));
    }

    private void group8(int op, int mode, int reg) {
        int dr = (op >> 9) & 7;
        int opm = (op >> 6) & 7;
        if (opm == 3 || opm == 7) {                  // DIVU / DIVS
            decodeEa(mode, reg, 2);
            int src = readEa(2);
            if (src == 0) { exception(5, -1); return; }
            if (opm == 3) {
                long dividend = d[dr] & 0xffffffffL;
                long q = dividend / src, r = dividend % src;
                if (q > 0xffff) { v = true; c = false; return; }
                d[dr] = (int) ((r << 16) | q);
                n = (q & 0x8000) != 0;
                z = q == 0;
            } else {
                int s = (short) src;
                long q = (long) d[dr] / s, r = (long) d[dr] % s;
                if (q > 32767 || q < -32768) { v = true; c = false; return; }
                d[dr] = (int) (((r & 0xffff) << 16) | (q & 0xffff));
                n = q < 0;
                z = q == 0;
            }
            v = false;
            c = false;
            return;
        }
        if ((op & 0x1f0) == 0x100) {                 // SBCD
            if (mode == 0) d[dr] = (d[dr] & ~0xff) | bcdSub(d[reg] & 0xff, d[dr] & 0xff);
            else {
                a[reg] -= 1;
                a[dr] -= 1;
                bus.write8(a[dr], bcdSub(bus.read8(a[reg]), bus.read8(a[dr])));
            }
            return;
        }
        orAnd(op, mode, reg, true);
    }

    private void orAnd(int op, int mode, int reg, boolean isOr) {
        int dr = (op >> 9) & 7;
        int opm = (op >> 6) & 7;
        int size = size2(opm & 3);
        decodeEa(mode, reg, size);
        int src = readEa(size);
        int dv = d[dr] & mask(size);
        int res = isOr ? src | dv : src & dv;
        if (opm >= 4) writeEa(size, res);
        else d[dr] = size == 4 ? res : (d[dr] & ~mask(size)) | (res & mask(size));
        logic(res, size);
    }

    private void groupAddSub(int op, int mode, int reg, boolean isAdd) {
        int dr = (op >> 9) & 7;
        int opm = (op >> 6) & 7;
        if (opm == 3 || opm == 7) {                  // ADDA / SUBA
            int size = opm == 3 ? 2 : 4;
            decodeEa(mode, reg, size);
            int src = sext(readEa(size), size);
            a[dr] += isAdd ? src : -src;
            return;
        }
        int size = size2(opm & 3);
        if (opm >= 4 && (mode == 0 || mode == 1)) { // ADDX / SUBX
            if (mode == 0) {
                int r = isAdd ? add(d[reg], d[dr], size, true) : sub(d[reg], d[dr], size, true, true);
                d[dr] = size == 4 ? r : (d[dr] & ~mask(size)) | r;
            } else {
                a[reg] -= size;
                a[dr] -= size;
                int s = read(a[reg], size), dd = read(a[dr], size);
                write(a[dr], size, isAdd ? add(s, dd, size, true) : sub(s, dd, size, true, true));
            }
            return;
        }
        decodeEa(mode, reg, size);
        if (opm >= 4) {
            int dv = readEa(size);
            writeEa(size, isAdd ? add(d[dr], dv, size, false) : sub(d[dr], dv, size, false, true));
        } else {
            int src = readEa(size);
            int r = isAdd ? add(src, d[dr], size, false) : sub(src, d[dr], size, false, true);
            d[dr] = size == 4 ? r : (d[dr] & ~mask(size)) | r;
        }
    }

    private void groupB(int op, int mode, int reg) {
        int dr = (op >> 9) & 7;
        int opm = (op >> 6) & 7;
        if (opm == 3 || opm == 7) {                  // CMPA
            int size = opm == 3 ? 2 : 4;
            decodeEa(mode, reg, size);
            sub(sext(readEa(size), size), a[dr], 4, false, false);
            return;
        }
        int size = size2(opm & 3);
        if (opm >= 4) {
            if (mode == 1) {                         // CMPM
                int s = read(a[reg], size);
                a[reg] += (reg == 7 && size == 1) ? 2 : size;
                int dd = read(a[dr], size);
                a[dr] += (dr == 7 && size == 1) ? 2 : size;
                sub(s, dd, size, false, false);
                return;
            }
            decodeEa(mode, reg, size);                // EOR
            int r = readEa(size) ^ d[dr];
            writeEa(size, r);
            logic(r, size);
            return;
        }
        decodeEa(mode, reg, size);
        sub(readEa(size), d[dr], size, false, false);
    }

    private void groupC(int op, int mode, int reg) {
        int dr = (op >> 9) & 7;
        int opm = (op >> 6) & 7;
        if (opm == 3 || opm == 7) {                  // MULU / MULS
            decodeEa(mode, reg, 2);
            int src = readEa(2);
            int r = opm == 3 ? (src & 0xffff) * (d[dr] & 0xffff) : (short) src * (short) d[dr];
            d[dr] = r;
            logic(r, 4);
            return;
        }
        if ((op & 0x1f0) == 0x100) {                 // ABCD
            if (mode == 0) d[dr] = (d[dr] & ~0xff) | bcdAdd(d[reg] & 0xff, d[dr] & 0xff);
            else {
                a[reg] -= 1;
                a[dr] -= 1;
                bus.write8(a[dr], bcdAdd(bus.read8(a[reg]), bus.read8(a[dr])));
            }
            return;
        }
        if ((op & 0x1f8) == 0x140) { int t = d[dr]; d[dr] = d[reg]; d[reg] = t; return; }
        if ((op & 0x1f8) == 0x148) { int t = a[dr]; a[dr] = a[reg]; a[reg] = t; return; }
        if ((op & 0x1f8) == 0x188) { int t = d[dr]; d[dr] = a[reg]; a[reg] = t; return; }
        orAnd(op, mode, reg, false);
    }

    private int bcdAdd(int s, int dd) {
        int lo = (s & 15) + (dd & 15) + (x ? 1 : 0);
        int hi = (s >> 4) + (dd >> 4);
        if (lo > 9) { lo -= 10; hi++; }
        c = x = hi > 9;
        if (hi > 9) hi -= 10;
        int r = ((hi << 4) | lo) & 0xff;
        if (r != 0) z = false;
        return r;
    }

    private int bcdSub(int s, int dd) {
        int lo = (dd & 15) - (s & 15) - (x ? 1 : 0);
        int hi = (dd >> 4) - (s >> 4);
        if (lo < 0) { lo += 10; hi--; }
        c = x = hi < 0;
        if (hi < 0) hi += 10;
        int r = ((hi << 4) | lo) & 0xff;
        if (r != 0) z = false;
        return r;
    }

    private void groupE(int op, int mode, int reg) {
        int sizeBits = (op >> 6) & 3;
        boolean left = (op & 0x100) != 0;
        if (sizeBits == 3) {                         // décalage mémoire d'un bit
            int type = (op >> 9) & 3;
            decodeEa(mode, reg, 2);
            writeEa(2, shift(type, left, readEa(2), 1, 2));
            return;
        }
        int size = size2(sizeBits);
        int type = (op >> 3) & 3;
        int cnt = (op >> 9) & 7;
        if ((op & 0x20) != 0) cnt = d[cnt] & 63;
        else if (cnt == 0) cnt = 8;
        int r = shift(type, left, d[reg] & mask(size), cnt, size);
        d[reg] = size == 4 ? r : (d[reg] & ~mask(size)) | (r & mask(size));
    }

    private int shift(int type, boolean left, int val, int cnt, int size) {
        int bits = size * 8;
        long m = mask(size) & 0xffffffffL;
        long u = val & m;
        int sm = msb(size);
        v = false;
        if (cnt == 0) {
            c = type == 2 && x;
            n = (u & sm) != 0;
            z = u == 0;
            return (int) u;
        }
        switch (type) {
            case 0 -> {                              // ASL / ASR
                if (left) {
                    boolean ov = false;
                    for (int i = 0; i < cnt; i++) {
                        c = (u & sm) != 0;
                        u = (u << 1) & m;
                        if (((u & sm) != 0) != c) ov = true;
                    }
                    v = ov;
                } else {
                    long s = sext((int) u, size);
                    for (int i = 0; i < cnt; i++) {
                        c = (s & 1) != 0;
                        s >>= 1;
                    }
                    u = s & m;
                }
                x = c;
            }
            case 1 -> {                              // LSL / LSR
                for (int i = 0; i < cnt; i++) {
                    if (left) { c = (u & sm) != 0; u = (u << 1) & m; } else { c = (u & 1) != 0; u >>>= 1; }
                }
                x = c;
            }
            case 2 -> {                              // ROXL / ROXR
                for (int i = 0; i < cnt; i++) {
                    if (left) { boolean out = (u & sm) != 0; u = ((u << 1) | (x ? 1 : 0)) & m; x = out; }
                    else { boolean out = (u & 1) != 0; u = (u >>> 1) | (x ? (sm & 0xffffffffL) : 0); x = out; }
                }
                c = x;
            }
            default -> {                             // ROL / ROR
                for (int i = 0; i < cnt; i++) {
                    if (left) { c = (u & sm) != 0; u = ((u << 1) | (c ? 1 : 0)) & m; }
                    else { c = (u & 1) != 0; u = (u >>> 1) | (c ? (sm & 0xffffffffL) : 0); }
                }
            }
        }
        n = (u & sm) != 0;
        z = (u & m) == 0;
        return (int) u;
    }
}
