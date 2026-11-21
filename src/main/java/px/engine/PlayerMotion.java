package px.engine;

/**
 * Déplacement du vaisseau du joueur, traduit du code d'origine (niveau 1, hunk 0) :
 * <ul>
 *   <li>{@link #steer} = {@code h0_4500}, appelé par le VBL : la manette accélère, sinon on freine ;
 *       vitesse plafonnée ; tout cela une fois toutes les {@code reload + 1} trames ;</li>
 *   <li>{@link #move} = {@code h0_4640}, appelé par l'interruption Copper (ligne $F0) : position à
 *       l'écran, butées, position dans le monde et décalage vertical du décor (y/6).</li>
 * </ul>
 * Arithmétique 16 bits du 68000 conservée (mots signés, débordements).
 *
 * <p>Correspondance avec la structure d'origine ({@code h0_6f4}) : {@code +0} worldX, {@code +4}
 * worldY, {@code +6} y, {@code +$18} vx, {@code +$1c} vy, {@code +$20} maxSpeed, {@code +$24} accel,
 * {@code +$28} reload, {@code +$2c} tick ; {@code h0_14d88} = position du sprite (screenX, screenY).
 */
public final class PlayerMotion {

    // structure du joueur (mots)
    public short worldX, worldY, y, vx, vy, maxSpeed, accel, reload, tick;
    /** position du sprite du vaisseau (x, y) ; la 2e moitié est 16 px à droite */
    public short screenX, screenY;
    /** décalage vertical du décor, en octets de plan (y/6 × $2e) */
    public int scrollOffset;
    /** {@code h0_4b5e} : alternance du tremblement quand le vaisseau est touché */
    public short shakePhase;

    /**
     * Vaisseau touché ({@code h0_4a70}, boucle principale, quand {@code h0_754} ≠ 0) : y − 2, puis
     * + 4 une fois sur deux, d'où le tremblement de 2 pixels.
     */
    public void hitShake() {
        y -= 2;
        shakePhase = (short) ~shakePhase;
        if (shakePhase != 0) y += 4;
    }

    /**
     * VBL : lecture de la manette ({@code h0_4500}).
     *
     * @param joy        mot manette masqué $303 ({@link Joystick#code})
     * @param leftLocked {@code h0_1f24} ≠ 0 : la gauche seule est ignorée
     */
    public void steer(int joy, boolean leftLocked) {
        tick--;
        if (tick >= 0) return;                               // subq / bpl : pas encore
        tick = reload;
        short d1 = accel;
        boolean d2 = false, d3 = false;
        switch (joy) {
            case 0x100 -> { vy -= d1; d2 = true; }                         // haut
            case 0x103 -> { vy -= d1; vx += d1; }                          // haut-droite
            case 0x003 -> { vx += d1; d3 = true; }                         // droite
            case 0x002 -> { vx += d1; vy += d1; }                          // bas-droite
            case 0x001 -> { vy += d1; d2 = true; }                         // bas
            case 0x301 -> { vy += d1; vx -= d1; }                          // bas-gauche
            case 0x300 -> { if (!leftLocked) { vx -= d1; d3 = true; } }    // gauche
            case 0x200 -> { vx -= d1; vy -= d1; }                          // haut-gauche
            default -> { d2 = true; d3 = true; }                           // rien : h0_45c4 freine x puis y
        }
        // boucle d'origine h0_45f8 / h0_45c6 / h0_45da : d2 = freiner x, d3 = freiner y (une seule fois)
        while (true) {
            if (d2) {
                d2 = false;
                if (vx != 0) { if (vx > 0) vx -= d1; else vx += d1; }
                if (d3) {                                                  // h0_45da
                    if (vy != 0) { if (vy > 0) vy -= d1; else vy += d1; d3 = false; }
                    break;
                }
                continue;
            }
            if (d3) {
                if (vy != 0) { if (vy > 0) vy -= d1; else vy += d1; d3 = false; }
                break;
            }
            break;
        }
        vx = clamp(vx, maxSpeed);
        vy = clamp(vy, maxSpeed);
    }

    /** {@code h0_4600}…{@code h0_463c} : plafond |v| ≤ max, comparaisons signées 16 bits. */
    private static short clamp(short v, short max) {
        if (v < 0) {
            short neg = (short) -max;
            if ((short) (v - neg) < 0) return neg;                         // cmp d0,d1 / bpl
            return v;
        }
        if ((short) (v - max) >= 0) return max;                            // cmp d0,d1 / bmi
        return v;
    }

    /**
     * Interruption Copper : déplacement ({@code h0_4640}, partie mouvement).
     *
     * @param minY   {@code h0_463e} : plus petite ordonnée permise
     * @param scroll {@code h0_2a4} : défilement horizontal du décor
     */
    public void move(short minY, short scroll) {
        screenX += vx;
        y += vy;
        if ((short) (minY - y) >= 0) y = minY;                             // cmp 6(a1),d0 / bmi
        if ((short) (y - 0xf8) >= 0) y = 0xf8;                             // cmpi #$f8 / bmi
        int yy = y & 0xffff;
        int q = (yy / 6) & 0xffff;                                         // divu #6 / ext.l
        worldY = (short) (y + (short) q);
        scrollOffset = (short) q * 0x2e;                                   // mulu.w #$2e (sur d0.w)
        worldX = (short) (screenX + scroll);
        screenY = y;
        if (screenY < 0) screenY = 0;                                      // tst / bpl
        if ((screenY & 0xffff) > 0xf9) screenY = 0xf9;                     // cmpi #$f9 / bls (non signé)
        if (screenX < 0) screenX = 0;
        if ((screenX & 0xffff) > 0x12e) screenX = 0x12e;
    }
}
