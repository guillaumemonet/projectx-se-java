package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Hiscores;

/** Diagnostic : désassemble la mémoire basse du chargeur. Usage : DisLoader adresse nombre */
public final class DisLoader {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        byte[] low = Hiscores.lowMemory(data);
        byte[] mem = java.util.Arrays.copyOf(low, 0x200000);
        Disasm68k d = new Disasm68k(mem, a -> null);
        int pc = Integer.parseInt(args[0], 16), n = Integer.parseInt(args[1]);
        for (int i = 0; i < n; i++) {
            Disasm68k.Insn in = d.one(pc);
            System.out.printf("%05x  %s%n", pc, in.text());
            pc += in.length();
        }
    }
}
