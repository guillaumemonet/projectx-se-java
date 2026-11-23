"""Corrections à la main de Level3.java engendré par port.py depuis Level2.java (différences du niveau 3).

Usage : port_fixes_l3.py Level3.java — voir fixes_lib.py.
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fixes_lib  # noqa: E402

FIXES = [
    # h0_4428 : le niveau 3 charge h2_23dd4 mais n'y écrit pas (deux listes Copper seulement)
    ("""        };
        for (int c : new int[]{0x23ab0, 0x23c84, 0x23dd4}) {""", """        };
        for (int c : new int[]{0x23ab0, 0x23c84}) {"""),
]

METHODS = {
    # h0_c7de : au niveau 3 les missiles tombent : vy +2 seulement vers le bas, +1 de gravité, x fixe, image fixe
    'private void steerMissile(int a1, int target)': '''
    /**
     * {@code h0_c7de} : tous les 3 pas, vx ±2 vers la cible et vy +2 si elle est plus bas (bornées à ±8) ;
     * puis vy + 1 (gravité), y avance de l'ancien vy, x ne bouge pas ; image fixe ({@code h0_c8ae} + $20).
     */
    private void steerMissile(int a1, int target) {
        m.w(a1 + 0x20, m.w(a1 + 0x20) + 1);
        if ((short) (m.w(a1 + 0x20) - 3) >= 0) {
            m.w(a1 + 0x20, 0);
            m.w(a1 + 0xc, m.w(a1 + 0xc) + ((short) (m.w(a1) - m.w(target + 0x1a)) < 0 ? 2 : -2));
            if ((short) (m.w(a1 + 4) - m.w(target + 0x1c)) < 0) m.w(a1 + 0x10, m.w(a1 + 0x10) + 2);
        }
        short d0 = m.w(a1 + 0xc), d1 = m.w(a1 + 0x10);
        if ((short) (d0 - 8) >= 0) d0 = 8;
        if ((short) (d0 + 8) < 0) d0 = -8;
        m.w(a1 + 0xc, d0);
        if ((short) (d1 - 8) >= 0) d1 = 8;
        if ((short) (d1 + 8) < 0) d1 = -8;
        m.w(a1 + 0x10, d1);
        m.w(a1 + 0x10, m.w(a1 + 0x10) + 1);
        m.w(a1 + 4, m.w(a1 + 4) + d1);
        shotSprite(a1);
        m.l(m.l(a1 + 8) + 0x2a, m.l(h0 + 0xc8ae + 0x20));
    }''',
}

fixes_lib.apply(sys.argv[1], FIXES, METHODS, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau3'), 'niveau 3')
