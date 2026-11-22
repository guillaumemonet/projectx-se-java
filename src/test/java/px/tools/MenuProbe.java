package px.tools;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.Hiscores;
import px.game.OriginalLevel;

/** Diagnostic : exécute le menu d'origine dans l'émulateur et enregistre des images. */
public final class MenuProbe {
    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        OriginalLevel g = new OriginalLevel(new HunkExe(data.menuExe.data()), Hiscores.lowMemory(data));
        g.blankDisplay();
        g.bus.write16(0x1fff00, 0x4e73);           // VBL du chargeur : simple rte
        g.bus.write32(0x6c, 0x1fff00);
        g.bus.write16(0xdff09a, 0xc020);           // le chargeur a déjà ouvert l'interruption VBL
        g.cpu.a[0] = px.game.Campaign.MENU_BLOCK;     // bloc du menu dans la mémoire du chargeur
        g.pcRing = new int[256];
        Coverage cov = new Coverage(g);
        Path out = Path.of(args.length > 0 ? args[0] : "build/menuprobe");
        Files.createDirectories(out);
        String script = args.length > 1 ? args[1] : "";
        int frames = args.length > 2 ? Integer.parseInt(args[2]) : 600;
        int every = args.length > 3 ? Integer.parseInt(args[3]) : 25;
        AmigaDisplay d = new AmigaDisplay();
        for (int f = 0; f < frames && !g.finished; f++) {
            // script : "f:action,..." actions u d l r F (tir), pressées pendant 4 trames
            g.bus.up = g.bus.down = g.bus.left = g.bus.right = g.bus.fire = false;
            for (String s : script.split(",")) {
                if (s.isBlank()) continue;
                String[] p = s.split(":");
                int at = Integer.parseInt(p[0]);
                if (f >= at && f < at + 4) for (char c : p[1].toCharArray()) switch (c) {
                    case 'u' -> g.bus.up = true; case 'd' -> g.bus.down = true;
                    case 'l' -> g.bus.left = true; case 'r' -> g.bus.right = true; case 'F' -> g.bus.fire = true;
                    default -> { }
                }
            }
            if (g.bus.fire || g.bus.up || g.bus.down) System.out.println("trame " + f + " entrée");
            try { g.runFrame(); } catch (RuntimeException ex) {
                System.out.println("trame " + f + " : " + ex.getMessage()); break;
            }
            if (f % every == 0) {
                d.render(g.bus, 16);
                BufferedImage img = new BufferedImage(AmigaDisplay.WIDTH, AmigaDisplay.HEIGHT, BufferedImage.TYPE_INT_RGB);
                img.setRGB(0, 0, AmigaDisplay.WIDTH, AmigaDisplay.HEIGHT, d.rgb, 0, AmigaDisplay.WIDTH);
                ImageIO.write(img, "png", out.resolve(String.format("f%05d.png", f)).toFile());
            }
        }
        cov.write(Path.of("build/disasm"), "menu");
        Disasm68k dis = new Disasm68k(g.bus.ram, cov::name);
        try (var w = new java.io.PrintWriter(Files.newBufferedWriter(Path.of("build/disasm/menu_full.s")))) {
            for (int a = 0x3100; a < 0x3400; ) {
                Disasm68k.Insn in = dis.one(a);
                w.printf("%-10s %s%n", cov.name(a), in.text());
                a += Math.max(2, in.length());
            }
            for (int a = g.base[0]; a < g.base[0] + 0x6000; ) {
                Disasm68k.Insn in = dis.one(a);
                w.printf("%-10s %s%n", cov.name(a), in.text());
                a += Math.max(2, in.length());
            }
        }
        for (int k = 0; k < 0x60; k += 4) System.out.printf("bloc+%02x = %08x%n", k, g.bus.read32(0x3c88 + k));
        for (int a : new int[]{0x47e58, 0x47e5a})
            System.out.printf("h0_%x = %04x%n", a, g.bus.read16(g.base[0] + a));
        System.out.printf("fin : finished=%s trame=%d pc=h0+%x d0=%x d1=%x d2=%x d3=%x%n", g.finished, g.frame,
                g.cpu.pc - g.base[0], g.cpu.d[0], g.cpu.d[1], g.cpu.d[2], g.cpu.d[3]);
    }
}
