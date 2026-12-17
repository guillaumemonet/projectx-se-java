package px.ui;

import px.data.ProjectXData;
import px.game.Campaign;

/** Premier écran du jeu, selon les options de lancement ({@code px.skipIntro}, {@code px.stage}…). */
public final class Start {

    private Start() { }

    public static Screen first(Screen.Host host, ProjectXData data) {
        String stage = System.getProperty("px.stage");
        if (stage != null && !stage.isBlank()) return direct(host, data, stage);
        if (Boolean.getBoolean("px.skipIntro")) return new MenuScreen(host, data);
        if (data.team17Exe == null) return new Team17Screen(host, data);
        // le vrai programme du logo (hires entrelacé, fondus) ; puis l'écran titre
        return new ProgramScreen(host, data.team17Exe.data(), px.engine.front.Team17Logo::new,
                30 * 50, true, () -> new MenuScreen(host, data));
    }

    /** {@code px.stage} : partie lancée directement à une étape (développement), retour au titre ensuite. */
    private static Screen direct(Screen.Host host, ProjectXData data, String stage) {
        MenuScreen title = new MenuScreen(host, data);
        int index = Campaign.stageIndex(stage);
        if (index < 0) {
            System.err.println("ATTENTION : étape « " + stage + " » inconnue (1-5, b1-b3, fin) : écran titre");
            return title;
        }
        int craft = Math.max(1, Math.min(3, Integer.getInteger("px.craft", 1))) - 1;
        int players = Integer.getInteger("px.players", 1) == 2 ? 2 : 1;
        var campaign = new Campaign(data, players, craft, craft, 1);
        campaign.skipTo(index);
        if (Boolean.getBoolean("px.plasma")) campaign.maxPlasma();
        System.out.println("[px] départ direct : étape " + stage + ", vaisseau " + (craft + 1) + ", " + players + " joueur(s)"
                + (Boolean.getBoolean("px.plasma") ? ", PLASMA au maximum" : ""));
        return Stages.current(host, data, campaign, title);
    }
}
