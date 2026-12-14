package px.tools;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import px.data.ProjectXData;
import px.disk.AdfDownload;
import px.game.AmigaBus;
import px.game.Campaign;
import px.game.OriginalLevel;

/**
 * Couverture d'exécution d'une étape (outil de traduction) : fait tourner le code d'origine avec un
 * joueur automatique, note chaque instruction exécutée et chaque point d'entrée (cible d'un saut ou
 * d'un appel, entrée d'interruption), puis écrit un listing par hunk qui ne contient que le code
 * vivant, avec le nombre d'exécutions et les appelants de chaque routine.
 *
 * <p>Usage : {@code Coverage <index d'étape 0-8> <trames> <dossier de sortie>}.
 */
public final class Coverage {

    private OriginalLevel level;
    private final int[] count = new int[AmigaBus.RAM_SIZE];
    /** entrée → (appelant → nombre) */
    private final Map<Integer, Map<Integer, Integer>> entries = new TreeMap<>();
    private final java.util.BitSet calls = new java.util.BitSet(AmigaBus.RAM_SIZE);
    private int prev = -1;

    Coverage(OriginalLevel level) {
        follow(level);
    }

    /** Suit une autre partie de la même étape (mêmes adresses) : la couverture s'ajoute. */
    void follow(OriginalLevel level) {
        this.level = level;
        prev = -1;
        level.cpu.tracer = this::step;
    }

    /** nombre d'exécutions de l'instruction en {@code a} */
    int count(int a) {
        return count[a];
    }

    /** nombre d'instructions distinctes exécutées */
    int distinct() {
        int n = 0;
        for (int c : count) if (c > 0) n++;
        return n;
    }

    void step(int pc) {
        if (pc >= 0 && pc < count.length) count[pc]++;
        if (prev >= 0 && (pc < prev + 2 || pc > prev + 10)) {
            int op = level.bus.read16(prev);
            if (op == 0x4e75 || op == 0x4e73 || op == 0x4e77) { prev = pc; return; }   // retour : pas une entrée
            entries.computeIfAbsent(pc, k -> new TreeMap<>()).merge(prev, 1, Integer::sum);
            if ((op & 0xff00) == 0x6100 || (op & 0xffc0) == 0x4e80) calls.set(pc);   // bsr / jsr
        }
        prev = pc;
    }

    /** nom d'une adresse : hN_xxxx dans un hunk, ldr_xxxx dans la mémoire du chargeur */
    String name(int a) {
        int[] base = level.base;
        for (int i = base.length - 1; i >= 0; i--) {
            if (a >= base[i] && a < base[i] + 0x80000 && (i == base.length - 1 || a < base[i + 1]))
                return String.format("h%d_%x", i, a - base[i]);
        }
        if (a >= 0 && a < OriginalLevel.LOW_MEMORY) return String.format("ldr_%x", a);
        return null;
    }

    void write(Path dir, String tag) throws IOException {
        Files.createDirectories(dir);
        Disasm68k dis = new Disasm68k(level.bus.ram, a -> (a >= 0 && a < AmigaBus.RAM_SIZE && a < 0xdff000) ? name(a) : null);
        int[] base = level.base;
        int routines = 0, executed = 0;
        for (int h = 0; h <= base.length; h++) {
            int from = h < base.length ? base[h] : 0, to = h < base.length ? (h + 1 < base.length ? base[h + 1] : from + 0x80000) : OriginalLevel.LOW_MEMORY;
            String file = h < base.length ? tag + "_h" + h + ".s" : tag + "_chargeur.s";
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(dir.resolve(file), StandardCharsets.UTF_8))) {
                int a = from, gap = 0, lines = 0;
                while (a < to && a < count.length) {
                    if (count[a] == 0) { a += 2; gap += 2; continue; }
                    if (gap > 0) {
                        // petit trou au milieu du code vivant : branche jamais prise, on la montre (marquée ·)
                        if (gap <= 64) {
                            for (int g = a - gap; g < a; ) {
                                Disasm68k.Insn gi = dis.one(g);
                                if (gi.length() <= 0 || g + gi.length() > a) break;
                                out.printf("· %-10s %9s  %s%n", name(g), "-", gi.text());
                                g += gi.length();
                            }
                        } else out.printf("                                   ; … %d octets non exécutés%n", gap);
                        gap = 0;
                    }
                    Map<Integer, Integer> callers = entries.get(a);
                    if (callers != null && !callers.isEmpty()) {
                        out.println();
                        StringBuilder sb = new StringBuilder();
                        int shown = 0;
                        for (var e : callers.entrySet()) {
                            if (shown++ == 6) { sb.append(" …"); break; }
                            sb.append(' ').append(name(e.getKey()) != null ? name(e.getKey()) : String.format("$%x", e.getKey()));
                        }
                        boolean sub = calls.get(a);
                        if (sub) routines++;
                        out.printf("%s:%s   ; %s%s%n", name(a), sub ? "  ; ROUTINE" : "", "depuis", sb);
                    }
                    Disasm68k.Insn in = dis.one(a);
                    out.printf("  %-10s %9d  %s%n", name(a), count[a], in.text());
                    executed++;
                    lines++;
                    a += in.length();
                }
                if (lines == 0) out.println("; rien d'exécuté");
            }
        }
        System.out.printf("[couverture] %s : %d instructions distinctes, %d routines → %s%n", tag, executed, routines, dir.toAbsolutePath());
    }

    /** Désassemblage linéaire complet de chaque hunk (y compris le code jamais exécuté). */
    void writeFull(Path dir, String tag) throws IOException {
        Disasm68k dis = new Disasm68k(level.bus.ram, a -> (a >= 0 && a < AmigaBus.RAM_SIZE && a < 0xdff000) ? name(a) : null);
        int[] base = level.base;
        for (int h = 0; h < base.length; h++) {
            int from = base[h], to = h + 1 < base.length ? base[h + 1] : from + 0x80000;
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(dir.resolve(tag + "_h" + h + "_complet.s"), StandardCharsets.UTF_8))) {
                for (int a = from; a < to && a < count.length; ) {
                    Disasm68k.Insn in = dis.one(a);
                    int len = Math.max(2, in.length());
                    boolean overlaps = false;                       // une instruction exécutée commence au milieu
                    for (int k = a + 2; k < a + len && !overlaps; k += 2) overlaps = count[k] > 0 || entries.containsKey(k);
                    if (overlaps && count[a] == 0) {
                        out.printf("%-10s %s  dc.w $%04x%n", name(a), "        ·", level.bus.read16(a));
                        a += 2;
                        continue;
                    }
                    if (entries.containsKey(a)) out.printf("%s:%n", name(a));
                    String mark = count[a] > 0 ? String.format("%9d", count[a]) : "        ·";
                    out.printf("%-10s %s  %s%n", name(a), mark, in.text());
                    a += len;
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        int stage = Integer.parseInt(args[0]);
        int frames = Integer.parseInt(args[1]);
        Path out = Path.of(args[2]);
        ProjectXData data = ProjectXData.load(AdfDownload.defaultDir());
        int craft = Integer.getInteger("px.craft", 0);
        Campaign c = new Campaign(data, 1, craft, craft, 1, !"false".equals(System.getProperty("px.autofire")));
        c.skipTo(stage);
        OriginalLevel g = c.startStage();
        if (!Boolean.getBoolean("px.mortal")) g.setInvincible(true);
        Coverage cov = new Coverage(g);
        AutoPlayer pilot = args.length > 3 && !args[3].isBlank() ? new AutoPlayer(g, java.util.Arrays.stream(args[3].split(",")).mapToInt(Integer::parseInt).toArray())
                : new AutoPlayer();
        for (int f = 0; f < frames && !g.finished; f++) {
            pilot.drive(g.bus, f);
            g.runFrame();
        }
        System.out.println("[couverture] étape " + stage + " : " + g.frame + " trames" + (g.finished ? " (étape terminée)" : ""));
        cov.write(out, "etape" + stage);
        cov.writeFull(out, "etape" + stage);
    }

    /** Joueur automatique déterministe : balayage vertical, va-et-vient, tir, activation d'améliorations. */
    public static final class AutoPlayer {
        /** curseur de la barre d'améliorations ({@code h0_6f4+$30}), posé avant chaque Espace ; 0 = laissé au jeu */
        private final int[] cursor;
        private int next;
        private OriginalLevel level;
        /** vaisseau du joueur 1 dans le hunk 0 (niveau 1 : $6f4) */
        private int player = 0x6f4;

        /** Autre emplacement du vaisseau (le niveau 2 le range en $600). */
        public AutoPlayer player(int offset) {
            this.player = offset;
            return this;
        }

        public AutoPlayer() {
            this.cursor = new int[0];
        }

        /** Joueur qui active tour à tour les améliorations données (indices du curseur, 1-9). */
        public AutoPlayer(OriginalLevel level, int... cursor) {
            this.level = level;
            this.cursor = cursor;
        }

        public void drive(AmigaBus b, int f) {
            if (cursor.length > 0 && f % 500 == 249) {
                int a = level.base[0] + player + 0x30, v = cursor[next++ % cursor.length];   // hors processeur : pas une écriture du jeu
                level.bus.ram[a] = (byte) (v >> 8);
                level.bus.ram[a + 1] = (byte) v;
            }
            int ph = f % 400;
            b.up = ph < 60;
            b.down = ph >= 200 && ph < 260;
            b.right = ph >= 100 && ph < 130;
            b.left = ph >= 300 && ph < 330;
            b.fire = (f >= 150 && f < 160) || (f > 300 && f % 6 < 3)
                    || (cursor.length > 0 && f % 1000 >= 600 && f % 1000 < 660);   // tir tenu : recharge
            if (f % 500 == 250) b.keyDown(0x40);
            if (f % 500 == 255) b.keyUp(0x40);
        }
    }
}
