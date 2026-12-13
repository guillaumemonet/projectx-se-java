package px.ui;

import java.awt.event.KeyEvent;
import px.data.ProjectXData;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.Campaign;
import px.game.Hiscores;
import px.game.OriginalLevel;

/**
 * Meilleurs scores avec le programme d'origine (dans l'exécutable du menu), appelé comme le fait le
 * menu : a0 = table du chargeur ({@link Hiscores#ADDRESS}), a1 = octet clavier du chargeur ($1187,
 * code brut de la touche enfoncée, 0 au relâchement), d0/d1 = scores des joueurs 1/2, d2/d3 = leurs
 * vaisseaux. Avec des scores nuls, il ne fait qu'afficher la table (attente du menu).
 *
 * <p>Saisie du nom : lettres, chiffres, espace, Retour arrière ; Entrée ou le tir (Ctrl) pour valider. La
 * table que le programme laisse en mémoire est reprise et enregistrée. Musique : « 1812sampled ».
 */
public final class HiscoreScreen implements Screen {

    /** octet où l'interruption clavier du chargeur dépose le code de la touche enfoncée */
    private static final int KEY_BYTE = 0x1187;

    private final Screen.Host host;
    private final ProjectXData data;
    private final Screen next;
    private final OriginalLevel program;
    /** traduction Java du programme (null : le 68000) */
    private final px.engine.front.ProgramRunner runner;
    private final AmigaDisplay display = new AmigaDisplay();
    private final Fader fader = new Fader(2);
    private final boolean entry;
    private final int maxFrames;
    private boolean leaving;
    private final java.util.ArrayDeque<Integer> typed = new java.util.ArrayDeque<>();

    /** Fin de partie : saisie du nom pour les joueurs qui entrent dans la table. */
    public static HiscoreScreen entry(Screen.Host host, ProjectXData data, Campaign campaign, Screen next) {
        int s2 = campaign.players == 2 ? campaign.score(2) : 0;
        return new HiscoreScreen(host, data, campaign.lowMemory(), campaign.score(1), s2,
                campaign.craft(1), campaign.players == 2 ? campaign.craft(2) : 0, true, next);
    }

    /** Attente du menu : simple affichage de la table. */
    public static HiscoreScreen show(Screen.Host host, ProjectXData data, Screen next) {
        return new HiscoreScreen(host, data, Hiscores.lowMemory(data), 0, 0, 0, 0, false, next);
    }

    private HiscoreScreen(Screen.Host host, ProjectXData data, byte[] low, int score1, int score2,
                          int craft1, int craft2, boolean entry, Screen next) {
        this.host = host;
        this.data = data;
        this.next = next;
        this.entry = entry;
        this.maxFrames = entry ? 5 * 60 * 50 : 60 * 50;
        Hiscores.get(data).writeTo(low, Hiscores.ADDRESS);    // table courante, même si la partie est ancienne
        low[KEY_BYTE] = 0;
        program = new OriginalLevel(new HunkExe(data.hiscoreProgram()), low);
        program.blankDisplay();
        program.bus.write16(program.addr(0, 0x168), 1);         // appelé par le menu : paramètres dans les registres
        program.cpu.d[0] = score1;
        program.cpu.d[1] = score2;
        program.cpu.d[2] = craft1;
        program.cpu.d[3] = craft2;
        program.cpu.a[0] = Hiscores.ADDRESS;
        program.cpu.a[1] = KEY_BYTE;
        runner = "false".equals(System.getProperty("px.java")) ? null
                : new px.engine.front.ProgramRunner(program, (m, h0) -> new px.engine.front.Hiscores(m, h0).registers(program.cpu.d, program.cpu.a));
    }

    @Override
    public void onShow() {
        fader.set(16);
        if (entry) {
            try {
                Music.play(data.menuModule1812());
            } catch (RuntimeException ex) {
                System.err.println("ATTENTION : musique des meilleurs scores absente : " + ex.getMessage());
            }
        }
    }

    @Override
    public void update() {
        fader.update();
        if (!leaving) {
            if (!program.finished && program.frame < maxFrames) {
                try {
                    // une frappe = le code de la touche pendant une seule trame (le programme lit l'octet à
                    // chaque trame tant qu'il n'est pas nul : maintenir la touche répéterait la lettre)
                    if (!typed.isEmpty()) program.bus.ram[KEY_BYTE] = (byte) (int) typed.poll();
                    if (runner != null) runner.frame(); else program.runFrame();
                    program.bus.ram[KEY_BYTE] = 0;
                } catch (RuntimeException ex) {
                    System.err.println("ATTENTION : programme des meilleurs scores interrompu : " + ex.getMessage());
                    program.finished = true;
                }
            }
            if (program.finished || program.frame >= maxFrames) leave(program.finished && entry);
        }
        if (leaving && fader.done()) host.setScreen(next);
    }

    private void leave(boolean save) {
        if (leaving) return;
        leaving = true;
        if (save) Hiscores.update(data, program.bus.ram, Hiscores.ADDRESS);
        if (entry) Music.fadeOut(600);
        fader.to(0);
    }

    @Override
    public void render(int[] fb) {
        display.render(program.bus, fader.level());
        GameScreen.blit(display, fb);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (leaving) return;
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_ESCAPE) {
            leave(false);
            return;
        }
        if (!entry) {                                 // simple affichage : une touche ramène au menu
            leave(false);
            return;
        }
        if (k == KeyEvent.VK_CONTROL) {
            program.bus.fire = true;
            return;
        }
        int code = amigaKey(k);
        if (code > 0 && typed.size() < 16) typed.add(code);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_CONTROL) program.bus.fire = false;
    }

    /** Code brut Amiga (clavier QWERTY) de la touche, ou 0. */
    static int amigaKey(int vk) {
        String row1 = "QWERTYUIOP", row2 = "ASDFGHJKL", row3 = "ZXCVBNM";
        if (vk >= KeyEvent.VK_A && vk <= KeyEvent.VK_Z) {
            char c = (char) ('A' + (vk - KeyEvent.VK_A));
            int i;
            if ((i = row1.indexOf(c)) >= 0) return 0x10 + i;
            if ((i = row2.indexOf(c)) >= 0) return 0x20 + i;
            if ((i = row3.indexOf(c)) >= 0) return 0x31 + i;
        }
        if (vk >= KeyEvent.VK_1 && vk <= KeyEvent.VK_9) return 0x01 + (vk - KeyEvent.VK_1);
        if (vk >= KeyEvent.VK_NUMPAD1 && vk <= KeyEvent.VK_NUMPAD9) return 0x01 + (vk - KeyEvent.VK_NUMPAD1);
        return switch (vk) {
            case KeyEvent.VK_0, KeyEvent.VK_NUMPAD0 -> 0x0a;
            case KeyEvent.VK_SPACE -> 0x40;
            case KeyEvent.VK_BACK_SPACE -> 0x41;
            case KeyEvent.VK_ENTER -> 0x44;
            case KeyEvent.VK_PERIOD -> 0x39;
            case KeyEvent.VK_MINUS -> 0x0b;
            default -> 0;
        };
    }
}
