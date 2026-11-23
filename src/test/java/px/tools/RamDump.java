package px.tools;

import java.nio.file.Files;
import java.nio.file.Path;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Diagnostic : mémoire d'une étape juste chargée (avant son départ) et adresses de ses hunks, pour les
 * outils de portage. Usage : RamDump étape fichier.bin (les bases vont dans fichier.bin.bases).
 */
public final class RamDump {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Campaign c = new Campaign(data, 1, 0, 0, 1);
        c.skipTo(Integer.parseInt(args[0]));
        OriginalLevel g = c.startStage();
        Files.write(Path.of(args[1]), g.bus.ram);
        StringBuilder sb = new StringBuilder();
        for (int b : g.base) sb.append(Integer.toHexString(b)).append('\n');
        Files.writeString(Path.of(args[1] + ".bases"), sb);
    }
}
