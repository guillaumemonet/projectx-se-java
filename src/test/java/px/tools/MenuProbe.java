package px.tools;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.disk.HunkExe;
import px.game.AmigaDisplay;
import px.game.OriginalLevel;

/**
 * Diagnostic : exécute le menu d'origine dans l'émulateur et enregistre des images, la couverture
 * ({@code build/disasm/menu_h0.s}), un désassemblage linéaire ({@code menu_full.s}) et un désassemblage
 * par parcours du code atteignable avec le nombre d'exécutions ({@code menu_static.s}).
 *
 * <p>Usage : {@code MenuProbe dossier sessions trames imageToutesLes [entrées hexa supplémentaires]}.
 * Sessions séparées par {@code ;}, chacune {@code [bloc|]événements} : bloc = {@code off=hexa,...} (mots
 * longs du bloc du menu à poser avant de lancer), événements = {@code trame:actions[/durée],...} avec
 * u d l r F (tir) E (Échap) ou {@code #xx} (code clavier brut), tenus 4 trames par défaut.
 */
public final class MenuProbe {

    static final int BLOCK = 0x3c88, KEY = 0x1187, LOAD = 0x3254, SAVE = 0x3294, UNUSED = 0x31f4;

    public static void main(String[] args) throws Exception {
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        Path out = Path.of(args.length > 0 ? args[0] : "build/menuprobe");
        String[] sessions = (args.length > 1 ? args[1] : "").split(";", -1);
        int frames = args.length > 2 ? Integer.parseInt(args[2]) : 600;
        int every = args.length > 3 ? Integer.parseInt(args[3]) : 25;
        TreeSet<Integer> extra = new TreeSet<>();
        if (args.length > 4) for (String s : args[4].split(",")) if (!s.isBlank()) extra.add(Integer.parseInt(s.trim(), 16));
        Coverage cov = null;
        OriginalLevel g = null;
        AmigaDisplay d = new AmigaDisplay();
        for (int si = 0; si < sessions.length; si++) {
            String session = sessions[si];
            String blockPart = session.contains("|") ? session.substring(0, session.indexOf('|')) : "";
            String script = session.contains("|") ? session.substring(session.indexOf('|') + 1) : session;
            g = menu(data, blockPart);
            if (cov == null) cov = new Coverage(g); else cov.follow(g);
            OriginalLevel gg = g;
            Coverage cc = cov;
            gg.cpu.tracer = pc -> { cc.step(pc); loaderCall(gg, pc); };
            g.pcRing = new int[256];
            Path dir = out.resolve("s" + si);
            Files.createDirectories(dir);
            int f = 0;
            java.util.TreeMap<Integer, StringBuilder> ends = new java.util.TreeMap<>();
            for (; f < frames && !g.finished; f++) {
                drive(g, script, f);
                try { g.runFrame(); } catch (RuntimeException ex) {
                    System.out.println("trame " + f + " : " + ex.getMessage()); break;
                }
                StringBuilder sb = ends.computeIfAbsent(g.cpu.pc - g.base[0], k -> new StringBuilder());
                if (sb.length() < 300) sb.append(' ').append(f);
                if (f % every == 0) image(g, d, dir.resolve(String.format("f%05d.png", f)));
            }
            image(g, d, dir.resolve(String.format("f%05d_fin.png", f)));
            for (var e : ends.entrySet()) System.out.printf("  fin de trame en h0_%x :%s%n", e.getKey(), e.getValue());
            System.out.printf("session %d « %s » : fin=%s trame=%d pc=h0+%x d0=%x ; bloc :", si, session, g.finished, f,
                    g.cpu.pc - g.base[0], g.cpu.d[0]);
            for (int k = 0; k < 0x60; k += 4) System.out.printf(" %02x=%x", k, g.bus.read32(BLOCK + k));
            System.out.println();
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
        staticListing(g, cov, dis, extra);
    }

    /** Le menu tel que l'appelle le chargeur (comme l'écran du jeu), bloc éventuellement modifié. */
    static OriginalLevel menu(ProjectXData data, String blockPart) {
        byte[] low = new byte[OriginalLevel.LOW_MEMORY];
        byte[] loader = data.loaderImage();
        System.arraycopy(loader, 0, low, 0, Math.min(loader.length, low.length));
        for (int k : new int[]{0x14, 0x18, 0x20}) java.util.Arrays.fill(low, BLOCK + k, BLOCK + k + 4, (byte) 0);
        for (String s : blockPart.split(",")) {
            if (s.isBlank()) continue;
            String[] p = s.split("=");
            int off = Integer.parseInt(p[0].trim(), 16), v = (int) Long.parseLong(p[1].trim(), 16);
            for (int i = 0; i < 4; i++) low[BLOCK + off + i] = (byte) (v >>> (24 - 8 * i));
        }
        low[KEY] = 0;
        OriginalLevel g = new OriginalLevel(new HunkExe(data.menuExe.data()), low);
        g.blankDisplay();
        g.bus.write16(0x1fff00, 0x4e73);           // VBL du chargeur : simple rte
        g.bus.write32(0x6c, 0x1fff00);
        g.bus.write16(0xdff09a, 0xc020);           // le chargeur a déjà ouvert l'interruption VBL
        g.cpu.a[0] = BLOCK;
        g.bus.beamOrigin = 0;                      // faisceau calé sur la VBL (ligne 0), comme le matériel
        return g;
    }

    /** LOAD / SAVE HISCORE du chargeur : table d'origine relue, écriture ignorée ; d0 = 0, rts. */
    static void loaderCall(OriginalLevel g, int pc) {
        if (pc != LOAD && pc != SAVE && pc != UNUSED) return;
        System.out.printf("  trame %d : appel du chargeur $%x%n", g.frame, pc);
        g.cpu.d[0] = 0;
        g.cpu.pc = g.cpu.pop32();
    }

    static void drive(OriginalLevel g, String script, int f) {
        g.bus.up = g.bus.down = g.bus.left = g.bus.right = g.bus.fire = false;
        g.bus.ram[KEY] = 0;
        for (String s : script.split(",")) {
            if (s.isBlank()) continue;
            String[] p = s.split(":");
            int at = Integer.parseInt(p[0].trim());
            String act = p[1];
            int hold = 4;
            if (act.contains("/")) {
                hold = Integer.parseInt(act.substring(act.indexOf('/') + 1));
                act = act.substring(0, act.indexOf('/'));
            }
            if (f < at || f >= at + hold) continue;
            if (act.startsWith("#")) {
                g.bus.ram[KEY] = (byte) Integer.parseInt(act.substring(1), 16);
                continue;
            }
            for (char c : act.toCharArray()) switch (c) {
                case 'u' -> g.bus.up = true; case 'd' -> g.bus.down = true;
                case 'l' -> g.bus.left = true; case 'r' -> g.bus.right = true; case 'F' -> g.bus.fire = true;
                case 'E' -> g.bus.ram[KEY] = 0x45;
                default -> { }
            }
        }
    }

    static void image(OriginalLevel g, AmigaDisplay d, Path file) throws java.io.IOException {
        d.render(g.bus, 16);
        BufferedImage img = new BufferedImage(AmigaDisplay.WIDTH, AmigaDisplay.HEIGHT, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, AmigaDisplay.WIDTH, AmigaDisplay.HEIGHT, d.rgb, 0, AmigaDisplay.WIDTH);
        ImageIO.write(img, "png", file.toFile());
    }

    /** Parcours du code atteignable depuis les points d'entrée (et tout ce qui a été exécuté). */
    static void staticListing(OriginalLevel g, Coverage cov, Disasm68k dis, TreeSet<Integer> extra) throws java.io.IOException {
        int h0 = g.base[0], end = h0 + 0x5b66;
        BitSet code = new BitSet(), start = new BitSet(), label = new BitSet();
        ArrayDeque<Integer> work = new ArrayDeque<>();
        work.add(h0);
        work.add(h0 + 0x27c);
        label.set(0);
        label.set(0x27c);
        for (int e : extra) { work.add(h0 + e); label.set(e); }
        for (int a = h0; a < end; a += 2) if (cov.count(a) > 0) work.add(a);
        StringBuilder indirect = new StringBuilder();
        while (!work.isEmpty()) {
            int a = work.poll();
            while (a >= h0 && a < end && !start.get(a - h0)) {
                start.set(a - h0);
                Disasm68k.Insn in = dis.one(a);
                code.set(a - h0, a - h0 + Math.max(2, in.length()));
                for (int t : dis.targets(a)) if (t >= h0 && t < end) { work.add(t); label.set(t - h0); }
                String tx = in.text();
                boolean stop = tx.startsWith("rts") || tx.startsWith("rte") || tx.startsWith("jmp") || tx.startsWith("bra")
                        || tx.equals("???");
                if ((tx.startsWith("jmp") || tx.startsWith("jsr")) && dis.targets(a).length == 0)
                    indirect.append(String.format("  h0_%x  %s%n", a - h0, tx));
                if (stop) break;
                a += Math.max(2, in.length());
            }
        }
        int total = 0, run = 0;
        try (var w = new java.io.PrintWriter(Files.newBufferedWriter(Path.of("build/disasm/menu_static.s")))) {
            int prevEnd = -1;
            for (int o = start.nextSetBit(0); o >= 0; o = start.nextSetBit(o + 1)) {
                int a = h0 + o;
                Disasm68k.Insn in = dis.one(a);
                if (prevEnd >= 0 && o != prevEnd) w.printf("                         ; … $%x octets%n", o - prevEnd);
                if (label.get(o)) w.printf("h0_%x:%n", o);
                int c = cov.count(a);
                w.printf("  %-8s %9s  %s%n", String.format("h0_%x", o), c > 0 ? Integer.toString(c) : "·", in.text());
                total++;
                if (c > 0) run++;
                prevEnd = o + Math.max(2, in.length());
            }
            w.printf("%n; sauts indirects :%n%s", indirect);
        }
        System.out.printf("[statique] %d instructions atteignables, %d exécutées → build/disasm/menu_static.s%n", total, run);
    }
}
