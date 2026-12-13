package px.engine.front;

import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import px.engine.Mem;
import px.game.AmigaBus;
import px.game.OriginalLevel;

/**
 * Banc de comparaison commun aux programmes du front-end : le même programme sur le 68000 et en Java,
 * mêmes commandes ; à la fin de chaque trame, toute la mémoire (sauf la pile du 68000) et les registres
 * des puces doivent être identiques ; les deux doivent finir à la même trame.
 */
final class FrontParity {

    record Result(int frames, String firstDifference, boolean refFinished, boolean javaFinished, RuntimeException error) { }

    /** pile du 68000 (adresses de retour, registres sauvés) : propre à l'émulateur */
    private static final int STACK_FROM = OriginalLevel.EXIT - 0x8000, STACK_TO = OriginalLevel.EXIT + 0x10;

    static Result run(OriginalLevel ref, OriginalLevel jav, BiFunction<Mem, Integer, BeamProgram> factory,
                      int maxFrames, InputScript input) {
        ProgramRunner runner = new ProgramRunner(jav, factory);
        String first = null;
        int f = 0;
        for (; f < maxFrames && !(ref.finished && jav.finished); f++) {
            input.drive(ref, f);
            input.drive(jav, f);
            ref.runFrame();
            runner.frame();
            if (first != null) continue;
            if (runner.error() != null) {
                first = "trame " + f + " : erreur du Java " + runner.error();
                continue;
            }
            if (ref.finished != jav.finished) {
                first = "trame " + f + " : fini d'un côté seulement (original " + ref.finished + ", pc h0_"
                        + Integer.toHexString(ref.cpu.pc - ref.base[0]) + ")";
                continue;
            }
            first = diff(ref, jav, f);
        }
        return new Result(f, first, ref.finished, jav.finished, runner.error());
    }

    static String diff(OriginalLevel ref, OriginalLevel jav, int f) {
        StringBuilder sb = null;
        int n = 0;
        byte[] r = ref.bus.ram, j = jav.bus.ram;
        int h0 = ref.base[0];
        for (int a = 0; a < AmigaBus.RAM_SIZE && n < 24; a++) {
            if (a == STACK_FROM) a = STACK_TO;
            if (a >= AmigaBus.RAM_SIZE) break;
            if (r[a] != j[a]) {
                if (sb == null) sb = new StringBuilder("trame " + f + " :");
                sb.append(a >= h0 ? String.format(" h0_%x:%02x/%02x", a - h0, r[a] & 0xff, j[a] & 0xff)
                        : String.format(" $%x:%02x/%02x", a, r[a] & 0xff, j[a] & 0xff));
                n++;
            }
        }
        for (int k = 0; k < ref.bus.custom.length && n < 24; k++) {
            if (ref.bus.custom[k] != jav.bus.custom[k]) {
                if (sb == null) sb = new StringBuilder("trame " + f + " :");
                sb.append(String.format(" DFF%03X:%04x/%04x", 2 * k, ref.bus.custom[k], jav.bus.custom[k]));
                n++;
            }
        }
        return sb == null ? null : sb.toString();
    }

    interface InputScript {
        void drive(OriginalLevel g, int frame);
    }

    static InputScript none() {
        return (g, f) -> { };
    }

    static InputScript fireAt(int from, int to) {
        return (g, f) -> g.bus.fire = f >= from && f < to;
    }

    static IntConsumer unused() {
        return x -> { };
    }
}
