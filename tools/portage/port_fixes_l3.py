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
}

fixes_lib.apply(sys.argv[1], FIXES, METHODS, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'niveau3'), 'niveau 3')
