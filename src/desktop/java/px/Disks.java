package px;

import fr.eloane.kit.data.DataDirs;
import fr.eloane.kit.data.DiskSet;
import fr.eloane.kit.data.PortConfig;
import fr.eloane.kit.launcher.PortLauncher;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import px.data.ProjectXData;
import px.disk.AdfDir;

/**
 * Les disquettes sur PC, par le lanceur commun (amiga-port-kit) : logo du studio pendant la
 * recherche, puis, si elles manquent, import, téléchargement depuis Dream17 ou page de
 * téléchargement (voir {@code config_adf.json}).
 */
public final class Disks {

    private Disks() { }

    /**
     * @param dir dossier des ADF donné en argument, ou null : {@code -Dpx.adf}, sinon {@code ~/.projectx/adf}.
     *            Les imports et téléchargements y sont rangés ; les dossiers habituels du kit
     *            ({@code -Dport.adf.dir}, {@code ./adf}, {@code ../adf}…) sont aussi examinés.
     */
    public static ProjectXData load(String dir) throws IOException {
        PortConfig config = PortConfig.locate(Disks.class.getClassLoader());
        Path storage = (dir != null && !dir.isBlank() ? Path.of(dir) : AdfDir.defaultDir()).toAbsolutePath().normalize();
        List<Path> search = new ArrayList<>(List.of(storage));
        for (Path p : DataDirs.desktop(config).search()) if (!search.contains(p)) search.add(p);
        DiskSet disks = PortLauncher.launch(config, PortLauncher.Options.defaults().withDirs(new DataDirs(storage, search)));
        return ProjectXData.load(disks);
    }
}
