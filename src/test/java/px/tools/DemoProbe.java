package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.Bytes;
import px.engine.Mem;
import px.engine.StageRunner;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.OriginalLevel;

/**
 * Diagnostic : une démo (bloc du menu +$2c = −1, comme le menu) jouée étape par étape.
 * Usage : DemoProbe [tirÀ (−1 = jamais)] [java]
 */
public final class DemoProbe {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        int fireAt = args.length > 0 ? Integer.parseInt(args[0]) : -1;
        boolean java = args.length > 1;
        byte[] low = Hiscores.lowMemory(data);
        Mem m = new Mem(low);
        m.l(Campaign.MENU_BLOCK, 1);
        m.l(Campaign.MENU_BLOCK + 4, 1);
        m.l(Campaign.MENU_BLOCK + 0x2c, -1);
        Campaign c = Campaign.fromMenu(data, low);
        for (int s = 0; s < 12; s++) {
            OriginalLevel g = c.startStage();
            if (g == null) break;
            StageRunner r = java ? StageRunner.forStage(g, c.stage()) : null;
            g.pcRing = new int[256];
            int f = 0;
            try {
                for (; f < 60000 && !g.finished; f++) {
                    g.bus.fire = fireAt >= 0 && f >= fireAt && f < fireAt + 3;
                    if (r != null) r.frame(); else g.runFrame();
                }
            } catch (RuntimeException ex) {
                System.out.printf("étape %d (%d) : trame %d : %s (pc=$%x, h0=$%x)%n", s, c.stage(), f, ex, g.cpu.pc, g.base[0]);
                return;
            }
            System.out.printf("étape %d (%d) : %d trames, fini=%s d0=%x d7=%x%n", s, c.stage(), f, g.finished, g.cpu.d[0], g.cpu.d[7]);
            Campaign.Outcome o = c.finishStage(g);
            byte[] lo = c.lowMemory();
            System.out.printf("  bilan %s%s ; vies %d %d, démo %x%n", o, r != null ? " ; " + r.summary() : "",
                    (short) Bytes.u16(lo, Campaign.P1 + 0x78), (short) Bytes.u16(lo, Campaign.P2 + 0x78), Bytes.s32(lo, 0x3cb4));
            if (o != Campaign.Outcome.CONTINUE) break;
        }
    }
}
