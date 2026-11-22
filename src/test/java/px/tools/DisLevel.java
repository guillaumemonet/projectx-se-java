package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/** Diagnostic : désassemble le code d'une étape à partir d'une adresse. Usage : DisLevel étape hunk adresse nombre */
public final class DisLevel {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, 0, 0, 1);
        c.skipTo(Integer.parseInt(args[0]));
        OriginalLevel g = c.startStage();
        int[] base = g.base;
        Disasm68k d = new Disasm68k(g.bus.ram, a -> {
            for (int h = base.length - 1; h >= 0; h--)
                if (a >= base[h] && a < base[h] + 0x80000) return String.format("h%d_%x", h, a - base[h]);
            return null;
        });
        int hunk = Integer.parseInt(args[1]);
        int pc = base[hunk] + Integer.parseInt(args[2], 16), n = Integer.parseInt(args[3]);
        for (int i = 0; i < n; i++) {
            Disasm68k.Insn in = d.one(pc);
            System.out.printf("h%d_%-6x %s%n", hunk, pc - base[hunk], in.text());
            pc += in.length();
        }
    }
}
