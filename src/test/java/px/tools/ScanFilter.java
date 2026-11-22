package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/** Diagnostic : instructions bset/bclr/bchg #1,$bfe001 (filtre audio) dans le code de chaque étape. */
public final class ScanFilter {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        if (args.length > 0) {                       // ScanFilter étape trames : bascules du filtre en jeu
            Campaign c = new Campaign(data, 1, 0, 0, 1);
            c.skipTo(Integer.parseInt(args[0]));
            OriginalLevel g = c.startStage();
            g.setInvincible(true);
            Coverage.AutoPlayer p = new Coverage.AutoPlayer();
            boolean was = g.bus.audioFilter();
            for (int f = 0; f < Integer.parseInt(args[1]) && !g.finished; f++) {
                p.drive(g.bus, f);
                g.runFrame();
                if (g.bus.audioFilter() != was) {
                    was = !was;
                    System.out.println("trame " + f + " : filtre " + (was ? "en service" : "coupé"));
                }
            }
            return;
        }
        for (int st = 0; st < Campaign.STAGES.length - 1; st++) {
            Campaign c = new Campaign(data, 1, 0, 0, 1);
            c.skipTo(st);
            OriginalLevel g = c.startStage();
            byte[] r = g.bus.ram;
            StringBuilder sb = new StringBuilder("étape " + st + " :");
            for (int a = 0x400; a < r.length - 8; a += 2) {
                int op = ((r[a] & 0xff) << 8) | (r[a + 1] & 0xff);
                if ((op == 0x0879 || op == 0x08b9 || op == 0x08f9) && r[a + 2] == 0 && r[a + 3] == 1
                        && (r[a + 4] & 0xff) == 0 && (r[a + 5] & 0xff) == 0xbf && (r[a + 6] & 0xff) == 0xe0 && r[a + 7] == 1) {
                    int h = 0;
                    for (int i = 0; i < g.base.length; i++) if (g.base[i] <= a) h = i;
                    sb.append(String.format(" %s h%d_%x", op == 0x0879 ? "bchg" : op == 0x08b9 ? "bclr" : "bset", h, a - g.base[h]));
                }
            }
            System.out.println(sb);
        }
    }
}
