package px.tools;

import java.util.Map;

/**
 * Désassembleur 68000 pour la traduction du code d'origine (outil de développement). Travaille sur une
 * image mémoire (la RAM émulée, programmes relogés) ; {@link Namer} donne un nom aux adresses absolues
 * (hunks, registres matériels).
 */
public final class Disasm68k {

    public interface Namer {
        /** nom d'une adresse absolue, ou null */
        String name(int address);
    }

    public record Insn(int address, int length, String text) { }

    private static final String[] SZ = {".b", ".w", ".l", ".?"};
    private static final String[] CC = {"t", "f", "hi", "ls", "cc", "cs", "ne", "eq", "vc", "vs", "pl", "mi", "ge", "lt", "gt", "le"};
    static final Map<Integer, String> HW = Map.ofEntries(
            Map.entry(0x002, "DMACONR"), Map.entry(0x004, "VPOSR"), Map.entry(0x006, "VHPOSR"),
            Map.entry(0x00a, "JOY0DAT"), Map.entry(0x00c, "JOY1DAT"), Map.entry(0x016, "POTGOR"),
            Map.entry(0x01c, "INTENAR"), Map.entry(0x01e, "INTREQR"),
            Map.entry(0x040, "BLTCON0"), Map.entry(0x042, "BLTCON1"), Map.entry(0x044, "BLTAFWM"),
            Map.entry(0x046, "BLTALWM"), Map.entry(0x048, "BLTCPT"), Map.entry(0x04c, "BLTBPT"),
            Map.entry(0x050, "BLTAPT"), Map.entry(0x054, "BLTDPT"), Map.entry(0x058, "BLTSIZE"),
            Map.entry(0x060, "BLTCMOD"), Map.entry(0x062, "BLTBMOD"), Map.entry(0x064, "BLTAMOD"),
            Map.entry(0x066, "BLTDMOD"), Map.entry(0x070, "BLTCDAT"), Map.entry(0x072, "BLTBDAT"),
            Map.entry(0x074, "BLTADAT"), Map.entry(0x080, "COP1LC"), Map.entry(0x084, "COP2LC"),
            Map.entry(0x088, "COPJMP1"), Map.entry(0x08e, "DIWSTRT"), Map.entry(0x090, "DIWSTOP"),
            Map.entry(0x092, "DDFSTRT"), Map.entry(0x094, "DDFSTOP"), Map.entry(0x096, "DMACON"),
            Map.entry(0x09a, "INTENA"), Map.entry(0x09c, "INTREQ"), Map.entry(0x100, "BPLCON0"),
            Map.entry(0x102, "BPLCON1"), Map.entry(0x104, "BPLCON2"), Map.entry(0x108, "BPL1MOD"),
            Map.entry(0x10a, "BPL2MOD"), Map.entry(0x180, "COLOR00"));

    private final byte[] m;
    private final Namer namer;

    public Disasm68k(byte[] memory, Namer namer) {
        this.m = memory;
        this.namer = namer != null ? namer : a -> null;
    }

    private int w(int o) {
        return o >= 0 && o + 1 < m.length ? ((m[o] & 0xff) << 8) | (m[o + 1] & 0xff) : 0;
    }

    private int sw(int o) {
        return (short) w(o);
    }

    private int l(int o) {
        return (w(o) << 16) | w(o + 2);
    }

    public String addr(int v) {
        String n = namer.name(v);
        if (n != null) return n;
        if (v >= 0xdff000 && v < 0xdff200) return HW.getOrDefault(v - 0xdff000, String.format("$%x", v));
        if (v >= 0xbfd000 && v <= 0xbfffff) return String.format("CIA$%x", v);
        return String.format("$%x", v);
    }

    private static String hex(int v) {
        return v < 0 ? "-$" + Integer.toHexString(-v) : "$" + Integer.toHexString(v);
    }

    private int p;

    private String ea(int mode, int reg, int size) {
        switch (mode) {
            case 0: return "d" + reg;
            case 1: return "a" + reg;
            case 2: return "(a" + reg + ")";
            case 3: return "(a" + reg + ")+";
            case 4: return "-(a" + reg + ")";
            case 5: { int d = sw(p); p += 2; return hex(d) + "(a" + reg + ")"; }
            case 6: { int ext = w(p); p += 2; return index((byte) ext, "a" + reg, ext); }
            default:
                switch (reg) {
                    case 0: { int v = sw(p); p += 2; return addr(v) + ".w"; }
                    case 1: { int v = l(p); p += 4; return addr(v); }
                    case 2: { int at = p; int d = sw(p); p += 2; return addr(at + d) + "(pc)"; }
                    case 3: {
                        int at = p; int ext = w(p); p += 2;
                        String xr = ((ext & 0x8000) != 0 ? "a" : "d") + ((ext >> 12) & 7) + ((ext & 0x800) != 0 ? ".l" : ".w");
                        return addr(at + (byte) ext) + "(pc," + xr + ")";
                    }
                    case 4:
                        if (size == 2) { int v = l(p); p += 4; String n = v >= 0x10000 ? namer.name(v) : null; return "#" + (n != null ? n : String.format("$%x", v)); }
                        if (size == 1) { int v = w(p); p += 2; return String.format("#$%x", v); }
                        { int v = w(p) & 0xff; p += 2; return String.format("#$%x", v); }
                    default: return "?";
                }
        }
    }

    private static String index(int disp, String base, int ext) {
        String xr = ((ext & 0x8000) != 0 ? "a" : "d") + ((ext >> 12) & 7) + ((ext & 0x800) != 0 ? ".l" : ".w");
        return disp + "(" + base + "," + xr + ")";
    }

    /** Désassemble l'instruction à {@code o}. */
    public Insn one(int o) {
        p = o + 2;
        String t;
        try {
            t = decode(o, w(o));
        } catch (RuntimeException ex) {
            t = "???";
        }
        return new Insn(o, p - o, t);
    }

    /** Cibles de branchement/appel d'une instruction (pour le graphe), ou tableau vide. */
    public int[] targets(int o) {
        int op = w(o);
        if ((op >>> 12) == 6) {
            int disp = op & 0xff;
            if (disp == 0) disp = sw(o + 2); else disp = (byte) disp;
            return new int[]{o + 2 + disp};
        }
        if ((op & 0xf0f8) == 0x50c8) return new int[]{o + 2 + sw(o + 2)};          // dbcc
        if ((op & 0xffbf) == 0x4eb9) return new int[]{l(o + 2)};                   // jsr/jmp abs.l
        if ((op & 0xffbf) == 0x4eba) return new int[]{o + 2 + sw(o + 2)};          // jsr/jmp d16(pc)
        return new int[0];
    }

    private String decode(int o, int op) {
        int hi = op >>> 12, m = (op >> 3) & 7, r = op & 7;
        switch (op) {
            case 0x4e75: return "rts";
            case 0x4e71: return "nop";
            case 0x4e73: return "rte";
            case 0x4e77: return "rtr";
            case 0x4e70: return "reset";
            case 0x4e72: { int v = w(p); p += 2; return String.format("stop #$%x", v); }
            default:
        }
        if (hi == 1 || hi == 2 || hi == 3) {
            int size = hi == 1 ? 0 : hi == 3 ? 1 : 2;
            String src = ea(m, r, size);
            int dm = (op >> 6) & 7, dr = (op >> 9) & 7;
            String dst = ea(dm, dr, size);
            return (dm == 1 ? "movea" : "move") + SZ[size] + " " + src + "," + dst;
        }
        if (hi == 7 && (op & 0x100) == 0) return "moveq #" + (byte) op + ",d" + ((op >> 9) & 7);
        if (hi == 6) {
            int c = (op >> 8) & 15, disp = op & 0xff;
            if (disp == 0) { disp = sw(p); p += 2; } else disp = (byte) disp;
            String name = c == 0 ? "bra" : c == 1 ? "bsr" : "b" + CC[c];
            return name + " " + addr(o + 2 + disp);
        }
        if (hi == 5) {
            if (((op >> 6) & 3) == 3) {
                int c = (op >> 8) & 15;
                if (m == 1) { int d = sw(p); p += 2; return "db" + CC[c] + " d" + r + "," + addr(o + 2 + d); }
                return "s" + CC[c] + " " + ea(m, r, 0);
            }
            int size = (op >> 6) & 3, q = (op >> 9) & 7;
            if (q == 0) q = 8;
            return ((op & 0x100) != 0 ? "subq" : "addq") + SZ[size] + " #" + q + "," + ea(m, r, size);
        }
        if (hi == 4) {
            if ((op & 0xfff8) == 0x4840) return "swap d" + r;
            if ((op & 0xffc0) == 0x4ec0) return "jmp " + ea(m, r, 2);
            if ((op & 0xffc0) == 0x4e80) return "jsr " + ea(m, r, 2);
            if ((op & 0xfff8) == 0x4e50) { int d = sw(p); p += 2; return "link a" + r + ",#" + d; }
            if ((op & 0xfff8) == 0x4e58) return "unlk a" + r;
            if ((op & 0xfff8) == 0x4e60) return "move a" + r + ",usp";
            if ((op & 0xfff8) == 0x4e68) return "move usp,a" + r;
            if ((op & 0xf1c0) == 0x41c0) return "lea " + ea(m, r, 2) + ",a" + ((op >> 9) & 7);
            if ((op & 0xffc0) == 0x4840) return "pea " + ea(m, r, 2);
            if ((op & 0xfeb8) == 0x4880) return "ext" + ((op & 0x40) != 0 ? ".l" : ".w") + " d" + r;
            if ((op & 0xfb80) == 0x4880) {
                int mask = w(p); p += 2;
                String sz = (op & 0x40) != 0 ? ".l" : ".w";
                String e = ea(m, r, 1);
                return (op & 0x400) != 0 ? String.format("movem%s %s,#%04x", sz, e, mask) : String.format("movem%s #%04x,%s", sz, mask, e);
            }
            int g = op & 0xff00;
            if ((g == 0x4000 || g == 0x4200 || g == 0x4400 || g == 0x4600 || g == 0x4a00) && ((op >> 6) & 3) != 3) {
                String nm = switch (g) { case 0x4000 -> "negx"; case 0x4200 -> "clr"; case 0x4400 -> "neg"; case 0x4600 -> "not"; default -> "tst"; };
                int size = (op >> 6) & 3;
                return nm + SZ[size] + " " + ea(m, r, size);
            }
            if ((op & 0xffc0) == 0x40c0) return "move sr," + ea(m, r, 1);
            if ((op & 0xffc0) == 0x46c0) return "move " + ea(m, r, 1) + ",sr";
            if ((op & 0xffc0) == 0x44c0) return "move " + ea(m, r, 1) + ",ccr";
            if ((op & 0xf1c0) == 0x4180) return "chk " + ea(m, r, 1) + ",d" + ((op >> 9) & 7);
            if ((op & 0xfff0) == 0x4e40) return "trap #" + (op & 15);
            if ((op & 0xffc0) == 0x4ac0) return "tas " + ea(m, r, 0);
            if ((op & 0xffc0) == 0x4800) return "nbcd " + ea(m, r, 0);
        }
        if (hi == 0) {
            if ((op & 0x138) == 0x108) { int d = sw(p); p += 2; return "movep " + d; }
            if ((op & 0x100) != 0) {
                String nm = new String[]{"btst", "bchg", "bclr", "bset"}[(op >> 6) & 3];
                return nm + " d" + ((op >> 9) & 7) + "," + ea(m, r, 0);
            }
            if ((op & 0xff00) == 0x0800) {
                String nm = new String[]{"btst", "bchg", "bclr", "bset"}[(op >> 6) & 3];
                int b = w(p) & 0xff; p += 2;
                return nm + " #" + b + "," + ea(m, r, 0);
            }
            String nm = switch ((op >> 8) & 15) { case 0 -> "ori"; case 2 -> "andi"; case 4 -> "subi"; case 6 -> "addi"; case 0xa -> "eori"; case 0xc -> "cmpi"; default -> null; };
            if (nm != null) {
                int size = (op >> 6) & 3;
                String imm = ea(7, 4, size);
                if (m == 7 && r == 4) return nm + SZ[size] + " " + imm + "," + (size == 0 ? "ccr" : "sr");
                return nm + SZ[size] + " " + imm + "," + ea(m, r, size);
            }
        }
        if (hi == 8 || hi == 9 || hi == 0xb || hi == 0xc || hi == 0xd) {
            int reg = (op >> 9) & 7, opm = (op >> 6) & 7;
            String base = switch (hi) { case 8 -> "or"; case 9 -> "sub"; case 0xb -> "cmp"; case 0xc -> "and"; default -> "add"; };
            if ((hi == 9 || hi == 0xd || hi == 0xb) && (opm == 3 || opm == 7)) {
                int size = opm == 3 ? 1 : 2;
                return base + "a" + SZ[size] + " " + ea(m, r, size) + ",a" + reg;
            }
            if ((hi == 8 || hi == 0xc) && (opm == 3 || opm == 7))
                return (hi == 8 ? "div" : "mul") + (opm == 7 ? "s" : "u") + ".w " + ea(m, r, 1) + ",d" + reg;
            if (hi == 0xc && (op & 0x1f0) == 0x100 && (m == 0 || m == 1)) return "abcd";
            if (hi == 8 && (op & 0x1f0) == 0x100 && (m == 0 || m == 1)) return "sbcd";
            if (hi == 0xc && (op & 0x130) == 0x100 && (opm >= 5)) {
                int mode = (op >> 3) & 0x1f;
                if (mode == 0x08) return "exg d" + reg + ",d" + r;
                if (mode == 0x09) return "exg a" + reg + ",a" + r;
                if (mode == 0x11) return "exg d" + reg + ",a" + r;
            }
            if ((hi == 9 || hi == 0xd) && opm >= 4 && (m == 0 || m == 1)) return base + "x" + SZ[opm & 3] + (m == 0 ? " d" + r + ",d" + reg : " -(a" + r + "),-(a" + reg + ")");
            int size = opm & 3;
            if (hi == 0xb && opm >= 4) {
                if (m == 1) return "cmpm" + SZ[size] + " (a" + r + ")+,(a" + reg + ")+";
                return "eor" + SZ[size] + " d" + reg + "," + ea(m, r, size);
            }
            if (opm >= 4) return base + SZ[size] + " d" + reg + "," + ea(m, r, size);
            return base + SZ[size] + " " + ea(m, r, size) + ",d" + reg;
        }
        if (hi == 0xe) {
            int size = (op >> 6) & 3;
            if (size == 3) {
                String t = new String[]{"as", "ls", "rox", "ro"}[(op >> 9) & 3];
                return t + ((op & 0x100) != 0 ? "l" : "r") + " " + ea(m, r, 1);
            }
            String t = new String[]{"as", "ls", "rox", "ro"}[(op >> 3) & 3];
            int cnt = (op >> 9) & 7;
            String src = (op & 0x20) != 0 ? "d" + cnt : "#" + (cnt == 0 ? 8 : cnt);
            return t + ((op & 0x100) != 0 ? "l" : "r") + SZ[size] + " " + src + ",d" + r;
        }
        return String.format("dc.w $%04x", op);
    }
}
