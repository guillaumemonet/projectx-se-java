package px.ui;

import java.awt.event.KeyEvent;
import px.game.AmigaBus;
import px.game.AmigaDisplay;
import px.game.OriginalLevel;

/**
 * Le niveau tel que le jeu d'origine le fait tourner : sa logique (apparitions, trajectoires, tirs,
 * collisions, armes, HUD) s'exécute dans l'interpréteur 68000 ({@link OriginalLevel}), son blitter
 * dessine dans la mémoire émulée, et l'écran est reconstruit comme le ferait l'Amiga à partir de la
 * liste Copper, des plans et des sprites ({@link AmigaDisplay}) : 320×281 lignes PAL, HUD compris.
 *
 * <p>Contrôles (ceux du jeu) : flèches = manette, Ctrl ou X = tir (appuyer pour lancer le niveau au
 * « GET READY »), Espace = activer l'amélioration désignée par le curseur de la barre du bas (le
 * curseur avance en ramassant les capsules ; secouer la manette gauche-droite marche aussi),
 * P = pause, Échap = retour au titre.
 */
public final class GameScreen implements Screen {

    private final Screen.Host host;
    private final Screen back;
    private final px.data.ProjectXData data;
    private final px.game.Campaign campaign;
    private final OriginalLevel game;
    /** niveaux 1 à 5 joués par le moteur Java (par défaut ; {@code -Dpx.java=false} : le 68000 émulé) */
    private final px.engine.LevelRunner runner;
    private final AmigaDisplay display = new AmigaDisplay();
    private final Fader fader = new Fader(2);
    private boolean up, down, left, right, fire, leaving;
    private int escFrames;
    private String error;
    private javax.sound.sampled.SourceDataLine line;
    private final byte[] pcm = new byte[OriginalLevel.AUDIO_FRAMES * 4];

    public GameScreen(Screen.Host host, px.data.ProjectXData data, px.game.Campaign campaign, Screen back) {
        this.host = host;
        this.back = back;
        this.data = data;
        this.campaign = campaign;
        this.game = campaign.startStage();
        if (game == null) throw new IllegalStateException("fichiers de l'étape " + campaign.stage() + " absents");
        runner = !"false".equals(System.getProperty("px.java")) ? px.engine.LevelRunner.forStage(game, campaign.stage()) : null;
        if (runner != null) System.out.println("[px] étape " + campaign.stage() + " : moteur Java");
        if (Boolean.getBoolean("px.invincible")) {
            boolean ok = game.setInvincible(true);
            System.out.println(ok ? "[px] mode invincible" : "ATTENTION : invincibilité introuvable dans cette étape");
        }
    }

    @Override
    public void onShow() {
        fader.set(0);
        fader.to(16);
        Music.stop();
        openAudio();
    }

    private float lineRate;

    /** Sortie son à la fréquence de la cadence actuelle ({@link Clock}) ; rouverte si la cadence change. */
    private void openAudio() {
        dispose();
        lineRate = Clock.audioRate();
        try {
            var fmt = new javax.sound.sampled.AudioFormat(lineRate, 16, 2, true, false);
            line = javax.sound.sampled.AudioSystem.getSourceDataLine(fmt);
            line.open(fmt, pcm.length * 6);
            line.start();
        } catch (Exception ex) {
            System.err.println("ATTENTION : pas de sortie son : " + ex.getMessage());
            line = null;
        }
    }

    /** Envoie le son de la trame sans jamais bloquer la boucle de jeu (un excédent est perdu). */
    private void pushAudio() {
        if (line != null && Clock.audioRate() != lineRate) openAudio();
        if (line == null) return;
        short[] a = game.audio;
        int vol = fader.level();
        for (int i = 0; i < a.length; i++) {
            int v = a[i] * vol / 16;
            pcm[2 * i] = (byte) v;
            pcm[2 * i + 1] = (byte) (v >> 8);
        }
        int n = Math.min(pcm.length, line.available() & ~3);
        if (n > 0) line.write(pcm, 0, n);
    }

    @Override
    public void dispose() {
        if (line != null) {
            line.stop();
            line.close();
            line = null;
        }
    }

    @Override
    public void update() {
        fader.update();
        AmigaBus bus = game.bus;
        bus.up = up;
        bus.down = down;
        bus.left = left;
        bus.right = right;
        bus.fire = fire;
        if (error == null && !game.finished) {
            try {
                if (runner != null) runner.frame(); else game.runFrame();
                pushAudio();
            } catch (RuntimeException ex) {
                error = ex.getMessage();
                System.err.println("ATTENTION : le code d'origine s'est arrêté : " + error);
            }
        }
        // Échap transmis au jeu ; s'il ne rend pas la main (écran figé, programme bloqué…), on part quand même
        if (escFrames > 0 && !game.finished && !leaving && ++escFrames > 3 * 50) {
            leaving = true;
            fader.to(0);
        }
        if (game.finished && !leaving) {
            leaving = true;
            fader.to(0);
        }
        if (leaving && fader.done()) {
            if (runner != null) System.out.println("[px] " + runner.summary());
            if (game.finished) {
                var outcome = campaign.finishStage(game);
                host.setScreen(Stages.after(host, data, campaign, outcome, back));
            } else host.setScreen(back);                  // Échap : abandon
        }
    }

    @Override
    public void render(int[] fb) {
        display.render(game.bus, fader.level());
        blit(display, fb);
    }

    /** Recopie l'écran Amiga (640×576, déjà à la résolution de la fenêtre). */
    static void blit(AmigaDisplay display, int[] fb) {
        int n = Math.min(fb.length, display.rgb.length);
        System.arraycopy(display.rgb, 0, fb, 0, n);
    }

    /** Code clavier Amiga brut transmis au jeu (lu par sa scrutation du CIA). */
    private static int amigaKey(int vk) {
        return switch (vk) {
            case KeyEvent.VK_SPACE -> 0x40;     // activer l'amélioration
            case KeyEvent.VK_P -> 0x19;         // pause
            case KeyEvent.VK_S -> 0x21;         // afficher / cacher la barre des améliorations
            case KeyEvent.VK_TAB -> 0x42;
            case KeyEvent.VK_ESCAPE -> 0x45;    // abandon : le jeu termine l'étape lui-même (d7 = $45)
            default -> -1;
        };
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = amigaKey(e.getKeyCode());
        if (k >= 0) game.bus.keyDown(k);
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> up = true;
            case KeyEvent.VK_DOWN -> down = true;
            case KeyEvent.VK_LEFT -> left = true;
            case KeyEvent.VK_RIGHT -> right = true;
            case KeyEvent.VK_CONTROL, KeyEvent.VK_X -> fire = true;
            case KeyEvent.VK_ESCAPE -> { if (escFrames == 0) escFrames = 1; }
            default -> { }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = amigaKey(e.getKeyCode());
        if (k >= 0) game.bus.keyUp(k);
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> up = false;
            case KeyEvent.VK_DOWN -> down = false;
            case KeyEvent.VK_LEFT -> left = false;
            case KeyEvent.VK_RIGHT -> right = false;
            case KeyEvent.VK_CONTROL, KeyEvent.VK_X -> fire = false;
            default -> { }
        }
    }
}
