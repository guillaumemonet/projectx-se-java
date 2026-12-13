package px.engine;

import px.game.OriginalLevel;

/** Une étape (niveau ou bonus) jouée par le moteur Java à la place du 68000. */
public interface StageRunner {

    /** Une trame du jeu. */
    void frame();

    /** Vrai si le programme est « au repos » (boucle principale en attente), comparable au 68000. */
    boolean atRest();

    /** Bilan (part des trames jouées en Java). */
    String summary();

    /** Étape 1-5 (niveau) ou 0 (bonus) en Java ; null si l'étape n'est pas traduite. */
    static StageRunner forStage(OriginalLevel g, int stage) {
        if (stage == 0) return new px.engine.bonus.BonusRunner(g);
        return LevelRunner.forStage(g, stage);
    }
}
