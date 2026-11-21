package px.ui;

/** Fondu par paliers de palette (0..16), un palier toutes les {@code framesPerStep} trames, comme les routines Team 17. */
public final class Fader {

    private final int framesPerStep;
    private int level, target, tick;

    public Fader(int framesPerStep) {
        this.framesPerStep = Math.max(1, framesPerStep);
    }

    public void to(int target16) {
        target = target16;
    }

    public void set(int level16) {
        level = target = level16;
    }

    public void update() {
        if (level == target) return;
        if (++tick >= framesPerStep) {
            tick = 0;
            level += Integer.signum(target - level);
        }
    }

    public int level() {
        return level;
    }

    public boolean done() {
        return level == target;
    }
}
