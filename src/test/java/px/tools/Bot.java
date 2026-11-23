package px.tools;

import java.nio.file.Path;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Bot de couverture : joue chaque étape jusqu'au bout, vaisseau invincible (drapeau du jeu), avec chaque
 * vaisseau, pour faire passer le code d'origine par le plus de chemins possible : toutes les hauteurs
 * de l'écran sont parcourues lentement, les neuf améliorations sont activées tour à tour, le tir est tapé
 * et tenu (charge), les touches rares (pause, S, TAB, A, F1, HELP) sont pressées. La couverture de chaque étape est cumulée sur
 * les vaisseaux et écrite comme celle de {@link Coverage} (listing du code vivant, désassemblage complet).
 *
 * <p>Usage : {@code Bot [index d'étapes, ex. 0,1,3,5,7] [vaisseaux, ex. 0,1,2] [trames max] [dossier]}.
 * Index d'étapes : 0 niveau 1, 1 niveau 2, 2 bonus 1, 3 niveau 3, 4 bonus 2, 5 niveau 4, 6 bonus 3, 7 niveau 5.
 */
public final class Bot {

    /** Cherche la structure du joueur 1 : motif des dégâts ({@code subi.w #$44,énergie}), énergie = joueur + $64. */
    static int playerOffset(OriginalLevel g) {
        int h0 = g.base[0], end = h0 + 0x20000;
        for (int p = h0; p < end; p += 2) {
            if (g.bus.read16(p) == 0x4a79 && g.bus.read16(p + 6) == 0x6600
                    && g.bus.read16(p + 10) == 0x0479 && g.bus.read16(p + 12) == 0x0044)
                return g.bus.read32(p + 14) - 0x64 - h0;
        }
        return -1;
    }

    /**
     * Cherche la liste des 16 emplacements d'objets : recherche d'une place libre au début de la création
     * ({@code move.l #$10,d7 ; lea liste(pc),a6 ; tst.l (a6)+ ; beq}).
     */
    static int slotsOffset(OriginalLevel g) {
        int h0 = g.base[0], end = h0 + 0x20000;
        for (int p = h0; p < end; p += 2) {
            if (g.bus.read32(p) == 0x2e3c0000 && g.bus.read16(p + 4) == 0x0010 && g.bus.read16(p + 6) == 0x4dfa
                    && g.bus.read16(p + 10) == 0x4a9e && (g.bus.read16(p + 12) & 0xff00) == 0x6700)
                return p + 8 + (short) g.bus.read16(p + 8) - h0;
        }
        return -1;
    }

    /** Commandes du bot pour la trame f. */
    static final class Pilot {
        private final OriginalLevel g;
        private final int player, slots;
        /** boss du niveau 4 : ne se touche qu'entre ses bras (à droite de son corps), avec SIDE et MISSILE */
        private final boolean betweenArms;
        private int nextUpgrade, bossSeen = -1;

        Pilot(OriginalLevel g, boolean betweenArms) {
            this.g = g;
            this.player = playerOffset(g);
            this.slots = slotsOffset(g);
            this.betweenArms = betweenArms;
        }

        /** L'ennemi actif (état 0) qui a le plus de vie, s'il en a au moins $100 et n'est pas indestructible ; 0 sinon. */
        int boss() {
            if (slots < 0) return 0;
            int best = 0, life = 0x100 - 1;
            for (int i = 0; i < 16; i++) {
                int o = g.bus.read32(g.base[0] + slots + 4 * i);
                if (o == 0 || g.bus.read16(o + 0x4e) != 0) continue;
                int l = g.bus.read16(o + 0x10);
                if (l > life && l < 0x7d00) { life = l; best = o; }
            }
            return best;
        }

        /** Mène le vaisseau vers (tx, ty), coordonnées du jeu, à 3 pixels près. */
        private void steer(AmigaBus b, int tx, int ty) {
            int p = g.base[0] + player;
            int x = (short) g.bus.read16(p), y = (short) g.bus.read16(p + 4);
            b.left = x > tx + 3;
            b.right = x < tx - 3;
            b.up = y > ty + 3;
            b.down = y < ty - 3;
        }

        void drive(AmigaBus b, int f) {
            // toutes les hauteurs : descente puis montée lentes (une impulsion toutes les 6 trames, cycle de
            // 1600 trames), le plus souvent à gauche ; une incursion à droite toutes les 1200 trames
            int v = f % 1600, h = f % 1200;
            b.down = v < 800 && v % 6 == 0;
            b.up = v >= 800 && v % 6 == 0;
            b.right = h >= 100 && h < 220;
            b.left = h >= 400 && h < 700;
            // boss du niveau 4 : se placer entre ses bras, à sa hauteur (première boîte de collision)
            int boss = betweenArms && player >= 0 ? boss() : 0;
            boolean behind = boss != 0;
            if (behind) {
                int box = g.bus.read32(boss + 0xc);
                int bx = (short) g.bus.read16(boss + 0x1a) + (short) g.bus.read16(box + 4);
                int by = (short) g.bus.read16(boss + 0x1c) + (short) g.bus.read16(box + 6);
                int w = (short) g.bus.read16(box), hgt = (short) g.bus.read16(box + 2);
                if (bossSeen < 0) {
                    bossSeen = f;
                    System.out.printf("[bot] trame %d : boss h0_%x, vie %d, boîte (%d, %d) %d×%d%n", f, boss - g.base[0],
                            g.bus.read16(boss + 0x10), bx, by, w, hgt);
                }
                steer(b, bx + w - 0x18, by + hgt / 2 - 8);
            }
            // tir : tapé, puis tenu 150 trames toutes les 1000 (charge du PLASMA, rafales)
            int t = f % 1000;
            b.fire = t >= 600 && t < 750 || t < 600 && f % 6 < 3;
            // améliorations : curseur posé sur la suivante (1-9), puis Espace
            if (player >= 0 && f % 300 == 149) {
                int a = g.base[0] + player + 0x30;                              // hors processeur : pas une écriture du jeu
                int k = behind ? 4 + nextUpgrade++ % 2 : 1 + nextUpgrade++ % 9;    // derrière : SIDE (4), MISSILE (5)
                g.bus.ram[a] = 0;
                g.bus.ram[a + 1] = (byte) k;
            }
            if (f % 300 == 150) b.keyDown(0x40);
            if (f % 300 == 155) b.keyUp(0x40);
            // touches rares, une fois toutes les 6000 trames (après le départ)
            int r = f % 6000;
            int[][] keys = {{2000, 0x19}, {2400, 0x21}, {2500, 0x21}, {2700, 0x42}, {2800, 0x42},
                    {3000, 0x20}, {3100, 0x20}, {3300, 0x50}, {3400, 0x50}, {3600, 0x5f}};
            for (int[] k : keys) {
                if (r == k[0]) b.keyDown(k[1]);
                if (r == k[0] + 4) b.keyUp(k[1]);
            }
            if (r >= 2000 && r < 2100) b.fire = false;               // pause : finie par le tir à 2100
            if (r >= 2100 && r < 2104) b.fire = true;
        }
    }

    public static void main(String[] args) throws Exception {
        int[] stages = list(args.length > 0 ? args[0] : "0,1,3,5,7");
        int[] crafts = list(args.length > 1 ? args[1] : "0,1,2");
        int frames = args.length > 2 ? Integer.parseInt(args[2]) : 80000;
        Path out = Path.of(args.length > 3 ? args[3] : "build/disasm/bot");
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        StringBuilder summary = new StringBuilder();
        int shots = Integer.getInteger("px.botShots", 0);                // -Dpx.botShots=N : une image toutes les N trames
        for (int stage : stages) {
            Coverage cov = null;
            for (int craft : crafts) {
                Campaign c = new Campaign(data, 1, craft, craft, 1, true);
                c.skipTo(stage);
                OriginalLevel g = c.startStage();
                if (g == null) { summary.append(String.format("étape %d : fichiers absents%n", stage)); break; }
                boolean inv = g.setInvincible(true);
                if (cov == null) cov = new Coverage(g); else cov.follow(g);
                Pilot pilot = new Pilot(g, Campaign.STAGES[stage] == 4);
                long t0 = System.nanoTime();
                int f = 0;
                for (; f < frames && !g.finished; f++) {
                    pilot.drive(g.bus, f);
                    g.runFrame();
                    if (f % 400 == 0) g.setInvincible(true);           // le jeu remet parfois le drapeau à zéro
                    if (shots > 0 && f % shots == 0) shot(g, out.resolve(String.format("images/etape%d_v%d_f%05d.png", stage, craft, f)));
                }
                String line = String.format("étape %d (%s), vaisseau %d : %d trames, %s, invincible %s, joueur h0_%x, %d instructions distinctes (cumul), %.0f s",
                        stage, name(Campaign.STAGES[stage]), craft, f, g.finished ? "terminée" : "PAS terminée", inv,
                        pilot.player, cov.distinct(), (System.nanoTime() - t0) / 1e9);
                System.out.println("[bot] " + line);
                summary.append(line).append('\n');
            }
            if (cov != null) {
                cov.write(out, "etape" + stage);
                cov.writeFull(out, "etape" + stage);
            }
        }
        System.out.println("[bot] résumé :\n" + summary);
    }

    private static final px.game.AmigaDisplay DISPLAY = new px.game.AmigaDisplay();

    /** Image de l'écran en PNG. */
    static void shot(OriginalLevel g, Path file) throws java.io.IOException {
        java.nio.file.Files.createDirectories(file.getParent());
        DISPLAY.render(g.bus, 16);
        var img = new java.awt.image.BufferedImage(px.game.AmigaDisplay.WIDTH, px.game.AmigaDisplay.HEIGHT, java.awt.image.BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, px.game.AmigaDisplay.WIDTH, px.game.AmigaDisplay.HEIGHT, DISPLAY.rgb, 0, px.game.AmigaDisplay.WIDTH);
        javax.imageio.ImageIO.write(img, "png", file.toFile());
    }

    private static String name(int s) {
        return s > 0 ? "niveau " + s : s == 0 ? "bonus" : "fin";
    }

    private static int[] list(String s) {
        return java.util.Arrays.stream(s.split(",")).map(String::trim).filter(x -> !x.isEmpty()).mapToInt(Integer::parseInt).toArray();
    }
}
