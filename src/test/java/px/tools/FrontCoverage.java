package px.tools;

import java.nio.file.Path;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.game.Hiscores;
import px.game.OriginalLevel;

/** Couverture des programmes du front-end : logo, intro du niveau 1, scores (affichage, saisie). */
public final class FrontCoverage {
    public static void main(String[] args) throws Exception {
        ProjectXData d = ProjectXData.load(AdfDownload.defaultDir());
        Path out = Path.of(args.length > 0 ? args[0] : "build/disasm/front");
        run("team17", new OriginalLevel(new HunkExe(d.team17Exe.data())), 1500, out);
        for (int l = 1; l <= 5; l++) run("intro" + l, new OriginalLevel(new HunkExe(d.levelFiles(l).intro().data())), 600, out);
        for (int entry = 0; entry < 2; entry++) {
            byte[] low = Hiscores.lowMemory(d);
            low[0x1187] = 0;
            OriginalLevel p = new OriginalLevel(new HunkExe(d.hiscoreProgram()), low);
            p.bus.write16(p.addr(0, 0x168), 1);
            p.cpu.d[0] = entry == 1 ? 999999 : 0;
            p.cpu.a[0] = Hiscores.ADDRESS;
            p.cpu.a[1] = 0x1187;
            run(entry == 1 ? "scores_saisie" : "scores", p, 3000, out);
        }
    }

    static void run(String tag, OriginalLevel g, int frames, Path out) throws Exception {
        Coverage c = new Coverage(g);
        int f = 0;
        for (; f < frames && !g.finished; f++) {
            if (tag.startsWith("scores_saisie")) {                 // quelques lettres, retour arrière, Entrée
                int[] keys = {0x20, 0x35, 0x41, 0x12, 0x44};
                int k = (f - 300) / 40;
                g.bus.ram[0x1187] = (byte) (f >= 300 && k < keys.length && (f - 300) % 40 < 3 ? keys[k] : 0);
            }
            g.runFrame();
        }
        System.out.println("[front] " + tag + " : " + f + " trames" + (g.finished ? " (fini)" : ""));
        c.write(out, tag);
        c.writeFull(out, tag);
    }
}
