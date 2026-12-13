package px.ui;

import java.awt.event.KeyEvent;
import px.data.ProjectXData;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Transition vers un niveau, comme le chargeur d'origine :
 * <ol>
 *   <li>le programme d'intro du niveau (un exécutable, pas une simple image) tourne dans l'émulateur :
 *       il décompresse son image <b>à l'écran</b>, qui se déroule pendant la décompression, puis
 *       installe sa liste Copper et rend la main ;</li>
 *   <li>l'image reste affichée pendant le « chargement », avec la musique « pxloader » ;</li>
 *   <li>un appui sur tir (ou une touche) lance le fondu au noir de la palette (routine du chargeur
 *       {@code $4804/$48fc}, reproduite par le fondu de l'affichage), puis le niveau démarre.</li>
 * </ol>
 */
public final class LevelIntroScreen implements Screen {

    private final Screen.Host host;
    private final ProjectXData data;
    private final Campaign campaign;
    private final Screen back;
    private final OriginalLevel program;
    /** traduction Java du programme d'intro (null : le 68000) */
    private final px.engine.front.ProgramRunner runner;
    private final AmigaDisplay display = new AmigaDisplay();
    private final Fader fader = new Fader(2);
    private boolean leaving;

    public LevelIntroScreen(Screen.Host host, ProjectXData data, Campaign campaign, Screen back) {
        this.host = host;
        this.data = data;
        this.campaign = campaign;
        this.back = back;
        var intro = campaign.stageFiles().intro();
        if (intro == null) throw new IllegalStateException("programme d'intro du niveau " + campaign.stage() + " absent");
        this.program = new OriginalLevel(new HunkExe(intro.data()));
        program.blankDisplay();
        runner = "false".equals(System.getProperty("px.java")) ? null : new px.engine.front.ProgramRunner(program, px.engine.front.LevelIntro::new);
    }

    @Override
    public void onShow() {
        fader.set(16);
        // pendant le chargement d'un niveau, le chargeur joue « pxloader » (puis le coupe avant le niveau)
        if (data.loaderMod != null) Music.play(data.loaderModule());
    }

    @Override
    public void update() {
        if (!program.finished) {
            try {
                if (runner != null) runner.frame(); else program.runFrame();
            } catch (RuntimeException ex) {
                System.err.println("ATTENTION : intro du niveau " + campaign.stage() + " interrompue : " + ex.getMessage());
                program.finished = true;
            }
        }
        fader.update();
        if (leaving && fader.done()) host.setScreen(next());
    }

    private Screen next() {
        return new GameScreen(host, data, campaign, back);
    }

    @Override
    public void render(int[] fb) {
        display.render(program.bus, fader.level());
        GameScreen.blit(display, fb);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        // comme l'original : on n'attend le tir qu'une fois l'image entièrement décompressée
        if (program.finished && !leaving) {
            leaving = true;
            fader.to(0);
            Music.fadeOut(600);
        }
    }
}
