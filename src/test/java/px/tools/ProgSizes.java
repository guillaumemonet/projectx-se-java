package px.tools;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;

/** Taille des hunks des programmes du front-end (logo, menu, scores, intros, fin). */
public final class ProgSizes {
    public static void main(String[] args) throws Exception {
        ProjectXData d = ProjectXData.load(AdfDownload.defaultDir());
        show("team17", d.team17Exe.data());
        show("menu", d.menuExe.data());
        show("hiscores", d.hiscoreProgram());
        for (int l = 1; l <= 5; l++) show("intro" + l, d.levelFiles(l).intro().data());
        var e = d.endingFiles();
        show("fin.exe", e.exe().data());
        if (e.intro() != null) System.out.println("fin.intro " + e.intro().path());
        for (var o : e.others()) System.out.println("fin.autre " + o.path() + " " + o.data().length);
    }

    static void show(String n, byte[] b) {
        try {
            HunkExe h = new HunkExe(b);
            StringBuilder sb = new StringBuilder(n + " :");
            for (HunkExe.Hunk k : h.hunks) sb.append(String.format(" [%d type %x %d o]", k.index, k.type, k.size));
            System.out.println(sb);
        } catch (Exception ex) {
            System.out.println(n + " : pas un exécutable (" + b.length + " o) " + ex);
        }
    }
}
