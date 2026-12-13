package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Sonde du bonus (outil de traduction) : base du programme, puis pour chaque trame l'endroit où le 68000
 * se trouve en fin de trame (avant la VBL) et le nombre de tours de boucle principale ({@code h0_c4}).
 *
 * <p>Usage : {@code BonusProbe <trames> [trame du tir]}.
 */
public final class BonusProbe {

    public static void main(String[] args) throws Exception {
        int frames = args.length > 0 ? Integer.parseInt(args[0]) : 200;
        int fireAt = args.length > 1 ? Integer.parseInt(args[1]) : 30;
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, 0, 0, 1, true);
        c.skipTo(2);
        OriginalLevel g = c.startStage();
        int h0 = g.base[0];
        System.out.printf("h0 = %x ; opérande h0_650e = %08x ; h0_558 = %08x%n", h0, g.bus.read32(h0 + 0x650e), g.bus.read32(h0 + 0x558));
        int[] loops = new int[1];
        int[] loop69a6 = new int[1];
        g.cpu.tracer = pc -> {
            if (pc == h0 + 0xc4) loops[0]++;
            if (pc == h0 + 0x69a8) loop69a6[0]++;
        };
        int last = 0;
        System.out.printf("d5 au départ = %08x, f58d=%d f58e=%d%n", g.cpu.d[5], g.bus.read8(h0 + 0xf58d), g.bus.read8(h0 + 0xf58e));
        for (int f = 0; f < frames && !g.finished; f++) {
            g.bus.fire = f >= fireAt && f < fireAt + 5;
            g.runFrame();
            int n = loops[0] - last;
            last = loops[0];
            if (f < 60 || n != 1) {
                StringBuilder st = new StringBuilder();
                for (int k = 0; k < 12; k++) {
                    int v = g.bus.read32(g.cpu.a[7] + 2 * k);
                    if (v >= h0 && v < h0 + 0x10000) st.append(String.format(" +%d:h0_%x", 2 * k, v - h0));
                }
                System.out.printf("trame %d : pc h0_%x, tours %d, pile%s, 69a6 n=%d, 6a86=%d, d5=%08x, f58d=%d%n", f, g.cpu.pc - h0, n, st,
                        loop69a6[0], g.bus.read16(h0 + 0x6a86), g.cpu.d[5], g.bus.read8(h0 + 0xf58d));
            }
        }
        System.out.println("tours de boucle : " + loops[0]);
    }
}
