package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/** Diagnostic : valeur de d1 à des adresses données (hunk 0), partie du vaisseau 0 avec améliorations. */
public final class TraceRegs {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new Campaign(data, 1, Integer.getInteger("px.craft", 0), Integer.getInteger("px.craft", 0), 1).startStage();
        if (!Boolean.getBoolean("px.mortal")) g.setInvincible(true);
        int frames = Integer.parseInt(args[0]);
        int[] pcs = new int[args.length - 1];
        for (int i = 1; i < args.length; i++) pcs[i - 1] = args[i].contains(":") ? g.base[Integer.parseInt(args[i].split(":")[0])] + Integer.parseInt(args[i].split(":")[1], 16) : g.base[0] + Integer.parseInt(args[i], 16);
        g.cpu.tracer = pc -> {
            for (int p : pcs) if (pc == p) System.out.printf("trame %d %x d1=%08x instr=%d%n", g.frame, pc, g.cpu.d[1], g.cpu.instructions);
        };
        Coverage.AutoPlayer pilot = new Coverage.AutoPlayer(g, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        for (int f = 0; f < frames; f++) { pilot.drive(g.bus, f); g.runFrame(); }
    }
}
