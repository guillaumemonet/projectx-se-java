package px.ui;

import px.data.ProjectXData;
import px.game.Campaign;

/**
 * Écran de l'étape courante d'une partie, comme l'enchaîne le chargeur d'origine : un niveau commence
 * par son intro animée (musique « pxloader ») ; le bonus démarre directement ; la fin relance la
 * musique du titre et montre l'écran « SUCCESS! » jusqu'à une touche. En fin de partie ou sur
 * abandon : meilleurs scores si un joueur y entre, puis retour à {@code title}.
 */
public final class Stages {

    private Stages() { }

    public static Screen current(Screen.Host host, ProjectXData data, Campaign campaign, Screen title) {
        int stage = campaign.stage();
        if (stage > 0) return new LevelIntroScreen(host, data, campaign, title);
        if (stage == 0) return new GameScreen(host, data, campaign, title);
        var program = campaign.startStage();
        if (program == null) return title;
        if (data.titleMod != null) Music.play(data.titleModule());
        return new ProgramScreen(host, program, null, 60 * 50, false, true, () -> hiscores(host, data, campaign, title))
                .java(px.engine.front.Ending::new);
    }

    /** Après une étape : suite de la partie, ou retour au titre. */
    public static Screen after(Screen.Host host, ProjectXData data, Campaign campaign, Campaign.Outcome outcome, Screen title) {
        if (outcome != Campaign.Outcome.CONTINUE) return hiscores(host, data, campaign, title);
        return current(host, data, campaign, title);
    }

    /**
     * Fin de partie (perdue, abandonnée ou finie) : comme le menu d'origine, saisie du nom si un des
     * joueurs entre dans la table des meilleurs scores ; sinon retour direct au titre.
     */
    public static Screen hiscores(Screen.Host host, ProjectXData data, Campaign campaign, Screen title) {
        if (data.hiscoreProgram() == null || !campaign.qualifiesForHiscores()) return title;
        return HiscoreScreen.entry(host, data, campaign, title);
    }
}
