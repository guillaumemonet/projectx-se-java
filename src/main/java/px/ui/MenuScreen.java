package px.ui;

import java.awt.event.KeyEvent;
import px.data.ProjectXData;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.Machine;

/**
 * Titre et menu d'origine : la traduction Java du programme du menu ({@link px.engine.front.Menu}), appelée comme le fait le chargeur
 * ({@code a0} = bloc du menu {@link Campaign#MENU_BLOCK} dans la mémoire du chargeur). Elle fait tout
 * elle-même : arrivée des lettres « PROJECT X », générique qui défile, menu au curseur clignotant,
 * options, fenêtre de choix du vaisseau (image, caractéristiques), tableau des meilleurs scores quand
 * on attend. Elle rend la main sur START GAME ; le bloc contient alors les choix :
 * <pre>
 *   +$00 joueurs (1, 2)        +$1c tir automatique (1)    +$20 −1 = partie lancée
 *   +$30 mode arcade (−1)      +$38/$3c vaisseaux           +$4c niveau de départ − 1
 * </pre>
 * Les deux routines du chargeur qui lisent / écrivent les meilleurs scores sur la disquette (LOAD /
 * SAVE HISCORE, adresses dans le bloc en {@code +$0c} / {@code +$10}) sont remplacées par le fichier
 * des meilleurs scores ({@link Hiscores}).
 *
 * <p>Commandes : flèches = manette, Ctrl / X / Espace / Entrée = tir, Échap = touche Échap de l'Amiga
 * (annule LOAD / SAVE HISCORE) ; Échap maintenu une seconde quitte le jeu.
 */
public final class MenuScreen implements Screen {

    private static final int BLOCK = Campaign.MENU_BLOCK, BLOCK_SIZE = 0x60, KEY_BYTE = 0x1187;
    /** adresse de la VBL du chargeur, que le menu remet en partant */
    private static final int LOADER_VBL = 0x1fff00;
    /** choix du dernier passage dans le menu (le chargeur garde son bloc d'une partie à l'autre) */
    private static byte[] lastBlock;

    private final Screen.Host host;
    private final ProjectXData data;
    private final AmigaDisplay display = new AmigaDisplay();
    private final Fader fader = new Fader(2);
    private Machine program;
    private px.engine.front.ProgramRunner runner;
    private boolean up, down, left, right, fire, esc;
    private int escHeld;
    private boolean leaving;

    public MenuScreen(Screen.Host host, ProjectXData data) {
        this.host = host;
        this.data = data;
    }

    @Override
    public void onShow() {
        byte[] low = Hiscores.lowMemory(data);
        if (lastBlock != null) System.arraycopy(lastBlock, 0, low, BLOCK, BLOCK_SIZE);
        for (int k : new int[]{0x14, 0x18, 0x20}) java.util.Arrays.fill(low, BLOCK + k, BLOCK + k + 4, (byte) 0);
        low[KEY_BYTE] = 0;
        program = new Machine(new HunkExe(data.menuExe.data()), low);
        program.blankDisplay();
        program.bus.write32(0x6c, LOADER_VBL);
        program.bus.write16(0xdff09a, 0xc020);        // le chargeur a déjà ouvert l'interruption VBL
        program.a[0] = BLOCK;
        Machine p = program;
        px.engine.front.Menu.Loader loader = new px.engine.front.Menu.Loader() {
            @Override
            public void load(px.engine.Mem m, int table) {
                Hiscores.get(data).writeTo(p.bus.ram, table);
            }

            @Override
            public void save(px.engine.Mem m, int table) {
                Hiscores.update(data, p.bus.ram, table);
            }
        };
        runner = new px.engine.front.ProgramRunner(program, (m, h0) -> new px.engine.front.Menu(m, h0, loader).registers(p.d, p.a));
        fader.set(16);
        if (data.titleMod != null) Music.play(data.titleModule());
    }

    @Override
    public void update() {
        fader.update();
        if (program == null) return;
        if (leaving) {
            if (fader.done()) start();
            return;
        }
        if (esc && ++escHeld >= 50) {
            leaving = true;
            fader.to(0);
            Music.fadeOut(600);
            return;
        }
        var b = program.bus;
        b.up = up;
        b.down = down;
        b.left = left;
        b.right = right;
        b.fire = fire;
        b.ram[KEY_BYTE] = (byte) (esc ? 0x45 : 0);
        try {
            runner.frame();
        } catch (RuntimeException ex) {
            System.err.println("ATTENTION : menu d'origine interrompu : " + ex.getMessage());
            program.finished = true;
        }
        if (program.finished) {
            leaving = true;
            Music.fadeOut(800);
            fader.to(0);
        }
    }

    private void start() {
        if (!program.finished) {                        // Échap maintenu
            host.quit();
            return;
        }
        byte[] low = program.lowMemory();
        lastBlock = java.util.Arrays.copyOfRange(low, BLOCK, BLOCK + BLOCK_SIZE);
        if (program.bus.read32(BLOCK + 0x20) != -1) {     // pas de partie demandée : on revient au titre
            host.setScreen(new MenuScreen(host, data));
            return;
        }
        Campaign campaign = Campaign.fromMenu(data, low);
        if (Boolean.getBoolean("px.plasma")) campaign.maxPlasma();
        host.setScreen(Stages.current(host, data, campaign, new MenuScreen(host, data)));
    }

    @Override
    public void render(int[] fb) {
        if (program == null) return;
        display.render(program.bus, fader.level());
        GameScreen.blit(display, fb);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        set(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        set(e.getKeyCode(), false);
    }

    private void set(int k, boolean on) {
        switch (k) {
            case KeyEvent.VK_UP -> up = on;
            case KeyEvent.VK_DOWN -> down = on;
            case KeyEvent.VK_LEFT -> left = on;
            case KeyEvent.VK_RIGHT -> right = on;
            case KeyEvent.VK_CONTROL, KeyEvent.VK_X, KeyEvent.VK_SPACE, KeyEvent.VK_ENTER -> fire = on;
            case KeyEvent.VK_ESCAPE -> { esc = on; if (!on) escHeld = 0; }
            default -> { }
        }
    }
}
