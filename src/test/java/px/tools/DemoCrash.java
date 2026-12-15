package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.engine.Mem;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.OriginalLevel;

/**
 * Diagnostic : démo d'une étape (index) sur le 68000 seul ; signale le premier passage du programme
 * dans le chargeur (hors routines de retour) avec les derniers PC. Usage : DemoCrash index
 */
public final class DemoCrash {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        byte[] low = Hiscores.lowMemory(data);
        Mem m = new Mem(low);
        m.l(Campaign.MENU_BLOCK, 1);
        m.l(Campaign.MENU_BLOCK + 4, 1);
        m.l(Campaign.MENU_BLOCK + 0x2c, -1);
        Campaign c = Campaign.fromMenu(data, low);
        c.skipTo(Integer.parseInt(args[0]));
        OriginalLevel g = c.startStage();
        int[] ring = new int[64];
        int[] pos = {0};
        boolean[] done = {false};
        g.cpu.tracer = pc -> {
            if (!done[0] && pc >= 0x3200 && pc < 0x3500) {
                done[0] = true;
                StringBuilder r = new StringBuilder("entrée dans le chargeur $" + Integer.toHexString(pc) + " ; avant :");
                for (int i = 0; i < 64; i++) {
                    int v = ring[(pos[0] + i) & 63];
                    r.append(v >= g.base[0] ? String.format(" h0_%x", v - g.base[0]) : String.format(" $%x", v));
                }
                System.out.println(r);
                StringBuilder v = new StringBuilder("vecteurs :");
                for (int a = 0x60; a <= 0x7c; a += 4) v.append(String.format(" $%x=%x", a, g.bus.read32(a)));
                v.append(String.format(" sr=%x intena=%x intreq=%x", g.cpu.sr(), g.bus.read16(0xdff01c), g.bus.read16(0xdff01e)));
                System.out.println(v);
            }
            ring[pos[0]++ & 63] = pc;
        };
        int f = 0;
        try {
            for (; f < 40000 && !g.finished; f++) g.runFrame();
        } catch (RuntimeException ex) {
            System.out.println("trame " + f + " : " + ex);
        }
        System.out.println("fin trame " + f);
    }
}
