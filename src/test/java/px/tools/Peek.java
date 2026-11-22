package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/** Diagnostic : mots de la mémoire du niveau 1 après N trames. Usage : Peek trames h0off[:nmots] … */
public final class Peek {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new Campaign(data, 1, 0, 0, 1).startStage();
        int frames = Integer.parseInt(args[0]);
        for (int f = 0; f < frames; f++) g.runFrame();
        for (int i = 1; i < args.length; i++) {
            String[] p = args[i].split(":");
            int off = Integer.parseInt(p[0], 16), n = p.length > 1 ? Integer.parseInt(p[1]) : 16;
            StringBuilder sb = new StringBuilder(String.format("h0_%x :", off));
            for (int k = 0; k < n; k++) {
                int v = g.bus.read16(g.base[0] + off + 2 * k);
                sb.append(String.format(" %04x", v));
            }
            System.out.println(sb);
        }
    }
}
