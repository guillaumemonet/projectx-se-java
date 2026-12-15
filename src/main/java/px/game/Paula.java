package px.game;

/**
 * Puce son Paula, au niveau des registres : 4 voies DMA qui lisent leurs échantillons (8 bits signés)
 * directement dans la RAM de la machine.
 *
 * <p>Comportement reproduit :
 * <ul>
 *   <li>quand le DMA d'une voie passe de coupé à actif (DMACON bit n + bit 9), la voie charge
 *       AUDxLC/AUDxLEN dans ses compteurs internes et lève l'interruption audio (INTREQ bit 7+n) :
 *       le programme peut alors déjà écrire le tampon suivant dans LC/LEN ;</li>
 *   <li>à la fin de chaque bloc de LEN mots, elle recharge LC/LEN (éventuellement modifiés) et lève
 *       de nouveau l'interruption ;</li>
 *   <li>période (horloge PAL 3 546 895 Hz / période), volume 0..64 ;</li>
 *   <li>voies 0 et 3 à gauche, 1 et 2 à droite, tenue d'ordre zéro comme le vrai circuit ;</li>
 *   <li>filtre « LED » (CIA-A PRA bit 1 à 0) : passe-bas de Butterworth à 2 pôles, 3 275 Hz, comme
 *       sur l'A500 (le niveau 4 l'allume sous l'eau, ce qui assourdit sons et musique).</li>
 * </ul>
 */
public final class Paula {

    public static final int RATE = 44100;
    private static final double CLOCK = 3546895.0;

    private final AmigaBus bus;
    private final int[] ptr = new int[4], wordsLeft = new int[4];
    private final double[] phase = new double[4];
    private final int[] current = new int[4];      // octet en cours de lecture (signé)
    private final boolean[] on = new boolean[4];
    private final boolean[] odd = new boolean[4];  // 2e octet du mot

    /** filtres toujours alimentés, pour basculer sans claquement */
    private final LowPass filterL = new LowPass(), filterR = new LowPass();

    /** Passe-bas de Butterworth à 2 pôles (biquad), fréquence de coupure du filtre LED de l'A500. */
    private static final class LowPass {
        private static final double B0, B1, B2, A1, A2;
        static {
            double w = Math.tan(Math.PI * 3275.0 / RATE), q = Math.sqrt(2);
            double n = 1 / (1 + q * w + w * w);
            B0 = w * w * n;
            B1 = 2 * B0;
            B2 = B0;
            A1 = 2 * (w * w - 1) * n;
            A2 = (1 - q * w + w * w) * n;
        }
        private double x1, x2, y1, y2;

        double next(double x) {
            double y = B0 * x + B1 * x1 + B2 * x2 - A1 * y1 - A2 * y2;
            x2 = x1; x1 = x;
            y2 = y1; y1 = y;
            return y;
        }
    }

    Paula(AmigaBus bus) {
        this.bus = bus;
    }

    private int reg(int ch, int off) {
        return bus.custom[(0xa0 + ch * 0x10 + off) >> 1];
    }

    /** Appelé à chaque écriture de DMACON avec l'ancien et le nouveau masque. */
    void dmacon(int before, int after) {
        for (int ch = 0; ch < 4; ch++) {
            boolean was = (before & 0x200) != 0 && (before & (1 << ch)) != 0;
            boolean now = (after & 0x200) != 0 && (after & (1 << ch)) != 0;
            if (now && !was) {
                on[ch] = true;
                reload(ch);
                phase[ch] = 0;
            } else if (!now && was) {
                on[ch] = false;
            }
        }
    }

    private void reload(int ch) {
        ptr[ch] = ((reg(ch, 0) << 16) | reg(ch, 2)) & 0x1ffffe;
        int len = reg(ch, 4);
        wordsLeft[ch] = len == 0 ? 0x10000 : len;
        odd[ch] = false;
        bus.intreq |= 1 << (7 + ch);
    }

    private int nextByte(int ch) {
        int addr = ptr[ch] + (odd[ch] ? 1 : 0);
        int b = addr < AmigaBus.RAM_SIZE ? bus.ram[addr] : 0;
        if (odd[ch]) {
            odd[ch] = false;
            ptr[ch] += 2;
            if (--wordsLeft[ch] <= 0) reload(ch);
        } else {
            odd[ch] = true;
        }
        return b;
    }

    /**
     * Produit {@code frames} échantillons stéréo (L,R entrelacés) dans {@code out} à partir de
     * {@code offset} ; les rechargements de tampon lèvent les interruptions audio dans INTREQ.
     */
    public void render(short[] out, int offset, int frames) {
        for (int i = 0; i < frames; i++) {
            int l = 0, r = 0;
            for (int ch = 0; ch < 4; ch++) {
                if (!on[ch]) continue;
                int period = Math.max(124, reg(ch, 6));
                phase[ch] += CLOCK / period / RATE;
                while (phase[ch] >= 1) {
                    phase[ch] -= 1;
                    current[ch] = nextByte(ch);
                }
                int vol = Math.min(64, reg(ch, 8) & 0x7f);
                int s = current[ch] * vol;
                if (ch == 0 || ch == 3) l += s; else r += s;
            }
            double fl = filterL.next(l), fr = filterR.next(r);
            if (bus.audioFilter()) { l = (int) fl; r = (int) fr; }
            out[offset + 2 * i] = (short) Math.max(-32768, Math.min(32767, l * 2));
            out[offset + 2 * i + 1] = (short) Math.max(-32768, Math.min(32767, r * 2));
        }
    }
}
