package px.ui;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import px.data.ProjectXData;
import px.data.ProjectXData.TextBlock;
import px.gfx.AmigaPalette;
import px.gfx.IndexedImage;

/**
 * Écran titre « PROJECT X » et menu principal.
 *
 * <p>Image, palette, police 16×16 et textes (avec leur position x,y d'origine) viennent de
 * l'exécutable du menu. Haut/Bas choisissent, Entrée/Espace valident, Échap revient en arrière
 * (ou quitte depuis le menu principal).
 *
 * <p>Reste à reprendre de l'original : le curseur exact (ici la ligne choisie est en pleine
 * intensité, les autres atténuées), le choix du vaisseau et le mode arcade.
 */
public final class TitleScreen implements Screen {

    private enum Menu { MAIN, LEVEL, OPTIONS }

    private final Screen.Host host;
    private final ProjectXData data;
    private final IndexedImage picture, font;
    private final int[] palette;
    private final TextBlock onePlayer, twoPlayer, chooseLevel, options;
    private final Fader fader = new Fader(2);

    private Menu menu = Menu.MAIN;
    private int selected;
    private boolean twoPlayers;
    private boolean autofire;
    /** vaisseau choisi 0..2 (ordre des données du jeu ; correspondance avec les noms à confirmer) */
    private int craft;
    private int startLevel = 1;
    private Runnable afterFade;
    private int blink;
    /** trames sans appui : le menu d'origine passe au tableau des scores au bout de 1 000 ($3e8) */
    private int idle;
    private static final int IDLE_FRAMES = 1000;

    public TitleScreen(Screen.Host host, ProjectXData data) {
        this.host = host;
        this.data = data;
        this.picture = data.titlePicture();
        this.palette = picture.palette();
        this.font = data.menuFont();
        this.onePlayer = data.menuText("ONE PLAYER");
        this.twoPlayer = data.menuText("TWO PLAYER");
        this.chooseLevel = data.menuText("- CHOOSE LEVEL -");
        this.options = data.menuText("SELECT CRAFT");
    }

    @Override
    public void onShow() {
        fader.set(0);
        fader.to(16);
        if (data.titleMod != null) Music.play(data.titleModule());
        selected = firstSelectable(currentBlock(), 0, 1);
    }

    private TextBlock currentBlock() {
        return switch (menu) {
            case MAIN -> twoPlayers ? twoPlayer : onePlayer;
            case LEVEL -> chooseLevel;
            case OPTIONS -> options;
        };
    }

    private List<String> lines() {
        List<String> l = new ArrayList<>(currentBlock().lines());
        if (menu == Menu.OPTIONS) {
            for (int i = 0; i < l.size(); i++) {
                if (l.get(i).startsWith("AUTOFIRE")) l.set(i, autofire ? "AUTOFIRE ON" : "AUTOFIRE OFF");
                if (l.get(i).startsWith("SELECT CRAFT")) l.set(i, "SELECT CRAFT " + (craft + 1));
            }
        }
        return l;
    }

    private static boolean selectable(String line) {
        return !line.isBlank() && !line.startsWith("-");
    }

    private int firstSelectable(TextBlock b, int from, int dir) {
        List<String> l = b.lines();
        for (int k = 0; k < l.size(); k++) {
            int i = Math.floorMod(from + k * dir, l.size());
            if (selectable(l.get(i))) return i;
        }
        return 0;
    }

    @Override
    public void update() {
        fader.update();
        blink++;
        if (afterFade == null && menu == Menu.MAIN && ++idle >= IDLE_FRAMES) {
            idle = 0;
            if (data.hiscoreProgram() != null) fadeThen(() -> host.setScreen(HiscoreScreen.show(host, data, this)));
        }
        if (afterFade != null && fader.done()) {
            Runnable r = afterFade;
            afterFade = null;
            r.run();
        }
    }

    @Override
    public void render(int[] fb) {
        int[] pal = AmigaPalette.fade(palette, fader.level());
        Blit.fullscreen(fb, picture, pal);
        int[] dim = AmigaPalette.fade(palette, fader.level() * 12 / 16);
        TextBlock b = currentBlock();
        List<String> l = lines();
        for (int i = 0; i < l.size(); i++) {
            boolean sel = i == selected;
            boolean header = l.get(i).startsWith("-");
            drawText(fb, l.get(i), b.x(), b.y() + i * 16, sel || header ? pal : dim);
        }
    }

    private void drawText(int[] fb, String s, int x, int y, int[] pal) {
        for (int i = 0; i < s.length(); i++) {
            int c = ProjectXData.CHARSET.indexOf(s.charAt(i));
            if (c >= 0) Blit.spriteHires(fb, font, c * 16, 0, 16, 16, x + i * 16, y, pal);
        }
    }

    /**
     * Comme l'appel du menu ({@code jsr} avec les registres du bloc du chargeur) : drapeau {@code $168}
     * à 1 pour que le programme prenne les registres ; scores d0/d1 = 0 (simple affichage, pas de
     * saisie) ; d2 = d3 = 1. Les noms et scores sont ceux que le programme contient lui-même.
     */

    @Override
    public void keyPressed(KeyEvent e) {
        idle = 0;
        if (afterFade != null) return;
        List<String> l = lines();
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> selected = firstSelectable(currentBlock(), selected - 1, -1);
            case KeyEvent.VK_DOWN -> selected = firstSelectable(currentBlock(), selected + 1, 1);
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE, KeyEvent.VK_CONTROL -> activate(l.get(selected).trim());
            case KeyEvent.VK_ESCAPE -> {
                if (menu == Menu.MAIN) fadeThen(host::quit);
                else switchTo(Menu.MAIN);
            }
            default -> { }
        }
    }

    private void activate(String item) {
        switch (menu) {
            case MAIN -> {
                if (item.endsWith("PLAYER")) twoPlayers = !twoPlayers;
                else if (item.equals("START LEVEL")) switchTo(Menu.LEVEL);
                else if (item.equals("OPTIONS")) switchTo(Menu.OPTIONS);
                else if (item.equals("START GAME")) {
                    Music.fadeOut(800);
                    fadeThen(() -> {
                        var campaign = new px.game.Campaign(data, twoPlayers ? 2 : 1, craft, craft, startLevel);
                        if (Boolean.getBoolean("px.plasma")) campaign.maxPlasma();
                        host.setScreen(Stages.current(host, data, campaign, this));
                    });
                }
            }
            case LEVEL -> {
                if (item.startsWith("LEVEL")) {
                    startLevel = item.charAt(item.length() - 1) - '0';
                    switchTo(Menu.MAIN);
                }
            }
            case OPTIONS -> {
                if (item.startsWith("AUTOFIRE")) autofire = !autofire;
                else if (item.startsWith("SELECT CRAFT")) craft = (craft + 1) % 3;
                else if (item.equals("EXIT")) switchTo(Menu.MAIN);
            }
        }
    }

    private void switchTo(Menu m) {
        menu = m;
        selected = firstSelectable(currentBlock(), 0, 1);
        if (m == Menu.LEVEL) {
            List<String> l = chooseLevel.lines();
            for (int i = 0; i < l.size(); i++) if (l.get(i).trim().equals("LEVEL" + startLevel)) selected = i;
        }
    }

    private void fadeThen(Runnable r) {
        fader.to(0);
        afterFade = r;
    }
}
