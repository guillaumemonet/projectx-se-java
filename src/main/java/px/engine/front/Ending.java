package px.engine.front;

import px.engine.Mem;

/**
 * Programme de fin (écran « SUCCESS! »), traduit en Java : fondu d'entrée de l'image, attente du tir ou du
 * bouton de la souris, fondu au noir. Quatre fondus sont servis à chaque trame (un seul est utilisé).
 */
public final class Ending extends BeamProgram {

    private static final int[] FADES = {0x6e2, 0x8d4, 0xac6, 0xcb8};
    private final PaletteFade[] fades = new PaletteFade[FADES.length];

    public Ending(Mem m, int h0) {
        super(m, h0);
        for (int i = 0; i < FADES.length; i++) fades[i] = new PaletteFade(m, h0 + FADES[i], 0x72);
    }

    @Override
    protected void run() {
        int flag = h0 + 0xafd2;
        if (m.w(flag) == 0) m.custom(0x09a, 0x4000);
        for (int k = 0, a = h0 + 0xf8e, p = h0 + 0xfb2; k < 4; k++, a += 8, p += 0x2800) {
            m.w(a + 6, p);
            m.w(a + 2, p >>> 16);
        }
        frame();
        m.customL(0x080, h0 + 0xeaa);
        fades[0].inInit(h0 + 0xf4e, h0 + 0xafb2, 16);
        do {
            for (PaletteFade f : fades) f.inStep();
            frame();
        } while (!fades[0].done());
        while ((m.cia(0xbfe001) & 0x40) != 0 && !fire()) nextFrame();
        fades[0].outInit(h0 + 0xf4e, 16);
        do {
            for (PaletteFade f : fades) f.outStep();
            frame();
        } while (!fades[0].done());
        if (m.w(flag) == 0) m.custom(0x09a, 0xc000);
        d[0] = 0;
    }

    /** {@code h0_b0} : ligne 255, puis 256 */
    private void frame() {
        waitLine(255);
        waitLine(256);
    }
}
