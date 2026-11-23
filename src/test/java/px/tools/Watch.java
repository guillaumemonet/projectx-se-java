package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Diagnostic : qui écrit à une adresse du hunk 0 pendant les N premières trames d'une étape (code d'origine).
 * Usage : Watch index_étape trames h0off
 */
public final class Watch {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, 1, 1, 1, true);
        c.skipTo(Integer.parseInt(args[0]));
        OriginalLevel g = c.startStage();
        g.bus.watch = g.base[0] + Integer.parseInt(args[2], 16);
        g.bus.pcSupplier = () -> g.cpu.pc - g.base[0];
        System.err.printf("[watch] h0 = $%06x, adresse $%06x%n", g.base[0], g.bus.watch);
        int frames = Integer.parseInt(args[1]);
        for (int f = 0; f < frames && !g.finished; f++) g.runFrame();
    }
}
