package px.oracle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import px.engine.Mem;
import px.game.OriginalLevel;

/**
 * Comparaison routine par routine avec le code d'origine. À chaque point d'appel surveillé
 * ({@code jsr}), on note la cible et l'argument ; pendant l'appel, toutes les écritures du processeur
 * en mémoire et dans les puces (hors pile, hors interruptions qui ne sont pas elles-mêmes surveillées) ;
 * au retour, on remet la mémoire comme avant l'appel, on exécute la traduction Java sur cette même
 * mémoire, puis on compare octet par octet ce que les deux ont écrit, et on remet l'état de l'original.
 *
 * <p>Plusieurs points d'appel peuvent être surveillés à la fois, y compris dans les interruptions :
 * les appels en cours forment une pile, chacun ne recevant que les écritures de son propre niveau.
 */
public final class RoutineOracle {

    /** traduction Java : renvoie faux si la cible n'est pas (encore) traduite */
    public interface Translation {
        boolean run(Mem mem, int target, int arg);
    }

    public static final class Stats {
        public int compared, skipped;
        public String firstMismatch;
    }

    /** un point d'appel surveillé */
    public record Site(String name, int callPc, int retPc, java.util.function.IntSupplier target,
                       java.util.function.IntSupplier arg, Translation java) { }

    private final class Call {
        final Site site;
        final int target, arg, sp, depth;
        final Map<Integer, Byte> before = new LinkedHashMap<>();
        final List<int[]> chips = new ArrayList<>();
        final java.util.ArrayDeque<int[]> ciaReads = new java.util.ArrayDeque<>();
        /** registres du blitter au moment de l'appel */
        final int[] blitRegs = g.bus.custom.clone();

        Call(Site site) {
            this.site = site;
            this.target = site.target().getAsInt();
            this.arg = site.arg().getAsInt();
            this.sp = g.cpu.a[7];
            this.depth = RoutineOracle.this.depth;
        }
    }

    private final OriginalLevel g;
    private final Mem mem;
    private final Map<Integer, Site> byCall = new HashMap<>();
    private final ArrayDeque<Call> stack = new ArrayDeque<>();
    /** nom (site ou cible) → statistiques */
    public final Map<String, Stats> stats = new TreeMap<>();
    /** vrai : statistiques par cible ({@code h0_xxxx}) ; faux : par site */
    private final boolean byTarget;
    private int depth;
    public String mismatch;
    public long frame;

    public RoutineOracle(OriginalLevel g, List<Site> sites, boolean statsByTarget) {
        this.g = g;
        this.mem = new Mem(g.bus.ram);
        mem.blitter = new px.engine.Blitter(mem);
        mem.chipRead = r -> g.bus.read16(0xdff000 | r);
        this.byTarget = statsByTarget;
        for (Site s : sites) byCall.put(s.callPc(), s);
        g.bus.ramWrite = a -> {
            Call c = stack.peek();
            if (c == null || depth != c.depth) return;
            if (a >= c.sp - 0x2000 && a < c.sp) return;                 // pile
            if (a >= OriginalLevel.EXIT - 0x6000) return;                // piles (dont celle des interruptions)
            c.before.putIfAbsent(a, g.bus.ram[a]);
        };
        g.bus.customWrite = (r, v) -> {
            Call c = stack.peek();
            if (c != null && depth == c.depth) c.chips.add(new int[]{r, v});
        };
        g.bus.ciaRead = (a, v) -> {
            Call c = stack.peek();
            if (c != null && depth == c.depth) c.ciaReads.add(new int[]{a, v});
        };
        java.util.function.IntConsumer prev = g.cpu.tracer;
        g.cpu.tracer = pc -> {
            if (prev != null) prev.accept(pc);
            step(pc);
        };
    }

    /** Un seul point d'appel (statistiques par cible). */
    public RoutineOracle(OriginalLevel g, int callPc, int retPc, java.util.function.IntUnaryOperator targetOf,
                         java.util.function.IntUnaryOperator argOf, Translation java) {
        this(g, List.of(new Site("appel", callPc, retPc, () -> targetOf.applyAsInt(0), () -> argOf.applyAsInt(0), java)), true);
    }

    private void step(int pc) {
        // interruptions : entrée par un vecteur, sortie par rte
        if (pc == g.bus.read32(0x6c) || pc == g.bus.read32(0x70) || pc == g.bus.read32(0x68)) depth++;
        else if (depth > 0 && g.bus.read16(pc) == 0x4e73) { depth--; return; }
        Call top = stack.peek();
        if (top != null && pc == top.site.retPc() && depth == top.depth) {     // retour (qui peut être
            stack.pop();                                                         // l'appel suivant)
            compare(top);
            top = stack.peek();
        }
        Site s = byCall.get(pc);
        if (s != null && (top == null || depth != top.depth || top.site != s)) stack.push(new Call(s));
    }

    private void compare(Call c) {
        String name = byTarget ? String.format("h0_%x", c.target - g.base[0]) : c.site.name();
        Stats s = stats.computeIfAbsent(name, k -> new Stats());
        Map<Integer, Byte> after = new LinkedHashMap<>();
        for (var e : c.before.entrySet()) {
            after.put(e.getKey(), g.bus.ram[e.getKey()]);
            g.bus.ram[e.getKey()] = e.getValue();
        }
        // les écritures de cet appel comptent aussi pour l'appel qui l'englobe
        Call outer = stack.peek();
        if (outer != null && outer.depth == c.depth)
            for (var e : c.before.entrySet()) outer.before.putIfAbsent(e.getKey(), e.getValue());
        Map<Integer, Byte> javaBefore = new LinkedHashMap<>();
        List<int[]> chipsJava = new ArrayList<>();
        mem.writes = a -> javaBefore.putIfAbsent(a, g.bus.ram[a]);
        mem.chips = (r, v) -> chipsJava.add(new int[]{r, v});
        java.util.ArrayDeque<int[]> replay = new java.util.ArrayDeque<>(c.ciaReads);
        System.arraycopy(c.blitRegs, 0, mem.blitter.reg, 0, mem.blitter.reg.length);
        mem.ciaRead = a -> {
            int[] e = replay.poll();
            if (e == null || e[0] != a) throw new IllegalStateException(String.format("lecture CIA $%x inattendue", a));
            return e[1];
        };
        boolean ran = c.site.java().run(mem, c.target, c.arg);
        mem.writes = null;
        if (!ran) {                                     // traduction incomplète : on défait ce qu'elle a écrit
            s.skipped++;
            for (var e : javaBefore.entrySet()) g.bus.ram[e.getKey()] = e.getValue();
            for (var e : after.entrySet()) g.bus.ram[e.getKey()] = e.getValue();
            if (outer != null && outer.depth == c.depth) outer.chips.addAll(c.chips);
            return;
        }
        s.compared++;
        java.util.Set<Integer> all = new java.util.TreeSet<>(after.keySet());
        all.addAll(javaBefore.keySet());
        StringBuilder diff = new StringBuilder();
        int n = 0;
        for (int a : all) {
            byte emu = after.containsKey(a) ? after.get(a) : (javaBefore.containsKey(a) ? javaBefore.get(a) : g.bus.ram[a]);
            byte jv = g.bus.ram[a];
            if (emu != jv && n++ < 8) diff.append(String.format(" %s: original %02x, java %02x;", where(a), emu & 0xff, jv & 0xff));
            g.bus.ram[a] = emu;
        }
        if (c.chips.size() != chipsJava.size()) diff.append(" écritures puces : original ").append(c.chips.size()).append(", java ").append(chipsJava.size());
        else for (int i = 0; i < c.chips.size(); i++)
            if (c.chips.get(i)[0] != chipsJava.get(i)[0] || c.chips.get(i)[1] != chipsJava.get(i)[1])
                diff.append(String.format(" puce %d : original $%03x=%04x, java $%03x=%04x;", i, c.chips.get(i)[0], c.chips.get(i)[1], chipsJava.get(i)[0], chipsJava.get(i)[1]));
        if (outer != null && outer.depth == c.depth) outer.chips.addAll(c.chips);
        if (diff.length() > 0 && s.firstMismatch == null) {
            s.firstMismatch = "trame " + frame + ", argument " + where(c.arg) + " :" + diff;
            if (mismatch == null) mismatch = name + " — " + s.firstMismatch;
        }
    }

    private String where(int a) {
        for (int h = g.base.length - 1; h >= 0; h--)
            if (a >= g.base[h]) return String.format("h%d_%x", h, a - g.base[h]);
        return String.format("$%x", a);
    }
}
