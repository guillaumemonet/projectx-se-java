package px.oracle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import px.engine.Mem;
import px.game.OriginalLevel;

/**
 * Comparaison routine par routine avec le code d'origine. À un point d'appel ({@code jsr}), on note
 * la cible et l'argument ; pendant l'appel, toutes les écritures du processeur en mémoire et dans les
 * puces (hors pile et hors interruptions) ; au retour, on remet la mémoire comme avant l'appel, on
 * exécute la traduction Java sur cette même mémoire, puis on compare octet par octet ce que les deux
 * ont écrit, et on remet l'état de l'original pour la suite.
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

    private final OriginalLevel g;
    private final Probe o;
    private final Mem mem;
    private final Translation java;
    private final int callPc, retPc;
    private final java.util.function.IntUnaryOperator targetOf, argOf;
    /** cible → statistiques */
    public final Map<String, Stats> stats = new TreeMap<>();

    private boolean logging;
    private int depth;
    private int target, arg, sp;
    private final Map<Integer, Byte> before = new LinkedHashMap<>();
    private final List<int[]> chipsEmu = new ArrayList<>();
    public String mismatch;
    public long frame;

    /**
     * @param callPc   adresse de l'instruction d'appel (le {@code jsr}) ; la cible et l'argument sont
     *                 lus à cet instant dans les registres
     * @param retPc    adresse de l'instruction qui suit l'appel
     */
    public RoutineOracle(OriginalLevel g, int callPc, int retPc, java.util.function.IntUnaryOperator targetOf,
                         java.util.function.IntUnaryOperator argOf, Translation java) {
        this.g = g;
        this.o = new Probe(g);
        this.mem = new Mem(g.bus.ram);
        this.java = java;
        this.callPc = callPc;
        this.retPc = retPc;
        this.targetOf = targetOf;
        this.argOf = argOf;
        g.bus.ramWrite = a -> {
            if (!logging || depth > 0) return;
            if (a >= sp - 0x2000 && a < sp) return;                 // pile
            before.putIfAbsent(a, g.bus.ram[a]);
        };
        g.bus.customWrite = (r, v) -> { if (logging && depth == 0) chipsEmu.add(new int[]{r, v}); };
        java.util.function.IntConsumer prev = g.cpu.tracer;
        g.cpu.tracer = pc -> {
            if (prev != null) prev.accept(pc);
            step(pc);
        };
    }

    private void step(int pc) {
        if (logging) {
            // interruptions pendant l'appel : leurs écritures ne sont pas celles de la routine
            if (pc == g.bus.read32(0x6c) || pc == g.bus.read32(0x70) || pc == g.bus.read32(0x68)) depth++;
            else if (depth > 0 && g.bus.read16(pc) == 0x4e73) depth--;
        }
        if (pc == callPc && !logging) {
            target = targetOf.applyAsInt(0);
            arg = argOf.applyAsInt(0);
            sp = g.cpu.a[7];
            before.clear();
            chipsEmu.clear();
            depth = 0;
            logging = true;
        } else if (pc == retPc && logging && depth == 0) {
            logging = false;
            compare();
        }
    }

    private void compare() {
        String name = String.format("h0_%x", target - g.base[0]);
        Stats s = stats.computeIfAbsent(name, k -> new Stats());
        // état de l'original après l'appel, puis retour à l'état d'avant
        Map<Integer, Byte> after = new LinkedHashMap<>();
        for (var e : before.entrySet()) {
            after.put(e.getKey(), g.bus.ram[e.getKey()]);
            g.bus.ram[e.getKey()] = e.getValue();
        }
        Map<Integer, Byte> javaBefore = new LinkedHashMap<>();
        List<int[]> chipsJava = new ArrayList<>();
        mem.writes = a -> javaBefore.putIfAbsent(a, g.bus.ram[a]);
        mem.chips = (r, v) -> chipsJava.add(new int[]{r, v});
        boolean ran = java.run(mem, target, arg);
        mem.writes = null;
        if (!ran) {                                     // traduction incomplète : on défait ce qu'elle a écrit
            s.skipped++;
            for (var e : javaBefore.entrySet()) g.bus.ram[e.getKey()] = e.getValue();
            for (var e : after.entrySet()) g.bus.ram[e.getKey()] = e.getValue();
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
        if (chipsEmu.size() != chipsJava.size()) diff.append(" écritures puces : original ").append(chipsEmu.size()).append(", java ").append(chipsJava.size());
        else for (int i = 0; i < chipsEmu.size(); i++)
            if (chipsEmu.get(i)[0] != chipsJava.get(i)[0] || chipsEmu.get(i)[1] != chipsJava.get(i)[1])
                diff.append(String.format(" puce %d : original $%03x=%04x, java $%03x=%04x;", i, chipsEmu.get(i)[0], chipsEmu.get(i)[1], chipsJava.get(i)[0], chipsJava.get(i)[1]));
        if (diff.length() > 0 && s.firstMismatch == null) {
            s.firstMismatch = "trame " + frame + ", objet " + where(arg) + " :" + diff;
            if (mismatch == null) mismatch = name + " — " + s.firstMismatch;
        }
    }

    private String where(int a) {
        for (int h = g.base.length - 1; h >= 0; h--)
            if (a >= g.base[h]) return String.format("h%d_%x", h, a - g.base[h]);
        return String.format("$%x", a);
    }
}
