package px.engine.front;

import px.engine.Mem;

/**
 * Programme du logo Team 17 (hires entrelacé) traduit en Java : deux listes Copper (une par demi-trame),
 * fondu d'entrée de la palette depuis le noir, 250 trames d'attente (le tir écourte), fondu au noir.
 * Chaque trame : attente de la ligne 255 puis de la ligne 288 ({@code h0_12c}).
 */
public final class Team17Logo extends BeamProgram {

    private final PaletteFade fade;

    public Team17Logo(Mem m, int h0) {
        super(m, h0);
        fade = new PaletteFade(m, h0 + 0x690);
    }

    @Override
    protected void run() {
        planes(h0 + 0x9a8, h0 + 0xb2c, 4);
        planes(h0 + 0xafc, h0 + 0xb7c, 4);
        pointer(h0 + 0x9cc, h0 + 0x9d8);
        pointer(h0 + 0xb20, h0 + 0x884);
        fade.inInit(h0 + 0x928, h0 + 0x28b2c, 16);
        frame();
        for (int i = 0; i < 32; i++) m.custom(0x180 + 2 * i, 0);
        m.custom(0x100, 0xc204);
        while (true) {                                                   // ligne 160 d'une trame courte
            waitLine(0xa0);
            if ((m.chipRead.applyAsInt(0x004) & 0x8000) == 0) break;
        }
        m.customL(0x080, h0 + 0x884);
        frame();
        do {
            copyList();
            frame();
            fade.inStep();
        } while (!fade.done());
        for (int n = 250; n > 0; n--) {
            if (fire()) break;
            frame();
        }
        fade.outInit(h0 + 0x928, 16);
        frame();
        do {
            copyList();
            frame();
            fade.outStep();
        } while (!fade.done());
        d[0] = 0;
    }

    /** {@code h0_12c} : ligne 255, puis ligne 288 */
    private void frame() {
        waitLine(255);
        waitLine(288);
    }

    /** {@code h0_26} : n pointeurs de plans (mot fort en +2, faible en +6), un plan tous les $a000 octets */
    private void planes(int a0, int p, int n) {
        for (int i = 0; i < n; i++, a0 += 8, p += 0xa000) pointer(a0, p);
    }

    private void pointer(int a0, int p) {
        m.w(a0 + 6, p);
        m.w(a0 + 2, p >>> 16);
    }

    /** {@code h0_142} : copie des 16 couleurs dans la liste de l'autre demi-trame */
    private void copyList() {
        for (int i = 0; i < 16; i++) m.l(h0 + 0xa7c + 4 * i, m.l(h0 + 0x928 + 4 * i));
    }
}
