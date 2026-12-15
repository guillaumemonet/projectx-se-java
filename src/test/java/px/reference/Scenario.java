package px.reference;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.Machine;

/** Un programme du jeu lancé d'une certaine façon, avec des commandes fixées trame par trame. */
abstract class Scenario {

    final String name;
    final int maxFrames;

    Scenario(String name, int maxFrames) {
        this.name = name;
        this.maxFrames = maxFrames;
    }

    /** Le moteur Java du programme. */
    interface Engine {
        void frame();

        boolean atRest();

        /** erreur du programme traduit, ou null */
        default RuntimeException error() { return null; }
    }

    /** Le programme chargé, prêt à partir. */
    abstract Machine start(ProjectXData data) throws Exception;

    /** Le moteur Java du programme chargé ; {@code ref} : la trace, pour la graine du hasard. */
    abstract Engine engine(Machine g, Trace ref);

    /** Commandes de la trame (un pilote par partie : il peut avoir un état). */
    abstract java.util.function.IntConsumer pilot(Machine g);

    /** Mémoire comparée au repos : {début, longueur}. */
    abstract int[][] watch(Machine g);

    /** Registres des puces comparés aussi ? */
    boolean chips() {
        return false;
    }

    /** Adresse de la graine du hasard (0 : pas de hasard). */
    int seedAddress(Machine g) {
        return 0;
    }

    abstract int exitCode(Machine g);

    /** Joue le scénario en Java, jusqu'à la trame où s'arrête la référence. */
    Trace play(ProjectXData data, Trace ref) throws Exception {
        Machine g = start(data);
        Engine e = engine(g, ref);
        var pilot = pilot(g);
        int[][] watch = watch(g);
        Trace t = new Trace();
        for (int f = 0; f < ref.frames && !g.finished; f++) {
            pilot.accept(f);
            e.frame();
            if (e.error() != null) throw e.error();
            if (f == ref.seedFrame) System.arraycopy(ref.seed, 0, g.bus.ram, seedAddress(g), 8);
            t.frame(e.atRest(), g.bus.ram, watch, chips() ? g.bus.custom : null);
        }
        t.end(g.finished, exitCode(g));
        return t;
    }

    /** Le test : mêmes sommes que l'original. */
    void check() throws Exception {
        assumeTrue(AdfDownload.hasAdfs(AdfDownload.defaultDir()), "disquettes absentes");
        Trace ref = Trace.read(name);
        Trace t = play(ProjectXData.load(AdfDownload.defaultDir()), ref);
        System.out.printf("[%s] %d trames, %d comparées%n", name, t.frames, t.rested);
        assertNull(t.difference(ref));
    }

    @Override
    public String toString() {
        return name;
    }
}
