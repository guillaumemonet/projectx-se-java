package px.engine;

import px.game.Machine;

/** Une étape (niveau ou bonus) jouée par le moteur Java. */
public interface StageRunner {

    /** Une trame du jeu. */
    void frame();

    /** Vrai si le programme est « au repos » (boucle principale en attente). */
    boolean atRest();

    /** Étape 1-5 (niveau) ou 0 (bonus) en Java ; null si l'étape n'est pas traduite. */
    static StageRunner forStage(Machine g, int stage) {
        if (stage == 0) return new px.engine.bonus.BonusRunner(g);
        return LevelRunner.forStage(g, stage);
    }
}
