"""Compare une routine du niveau 2 à son équivalent du niveau 1 (diff des instructions, adresses masquées).

Usage (depuis projectx-java) : cmp.py adresse_h0_niveau2 [nombre] [adresse_niveau1]
"""
import difflib, os, re, sys

# étapes comparées et dossier (défaut : niveau 1 contre niveau 2 dans build/disasm)
A, B = int(os.environ.get('PORT_A', 0)), int(os.environ.get('PORT_B', 1))
DIR = os.environ.get('PORT_DIR', 'build/disasm')
ALIGN = f'{DIR}/align_l1_l2.tsv' if (A, B) == (0, 1) else f'{DIR}/align_l{ {0:1,1:2,3:3,5:4,7:5}[A]}_l{ {0:1,1:2,3:3,5:4,7:5}[B]}.tsv'

LINE = re.compile(r'^\s*[·]?\s*h(\d)_([0-9a-f]+)\s+(\S+)\s+(.*)$')
ADDR = re.compile(r'h\d_[0-9a-f]+')


def listing(stage, start, n):
    out, on = [], False
    for l in open(f'{DIR}/etape{stage}_h0_complet.s', encoding='utf-8', errors='replace'):
        if l.rstrip().endswith(':'):
            continue
        m = LINE.match(l)
        if not m:
            continue
        a = int(m.group(2), 16)
        if a == start:
            on = True
        if on:
            out.append((a, m.group(3), m.group(4).strip()))
            if len(out) >= n:
                break
    return out


a2 = int(sys.argv[1], 16)
n = int(sys.argv[2]) if len(sys.argv) > 2 else 60
if len(sys.argv) > 3:
    a1 = int(sys.argv[3], 16)
else:
    rev = {}
    for l in open(ALIGN):
        h, x, y = l.split()
        if h == '0':
            rev[int(y, 16)] = int(x, 16)
    a1 = rev.get(a2)
    if a1 is None:
        sys.exit('pas d\'équivalent connu au niveau 1 ; donner l\'adresse en 3e argument')
L1, L2 = listing(A, a1, n), listing(B, a2, n)
t1 = [ADDR.sub('@', t) for _, _, t in L1]
t2 = [ADDR.sub('@', t) for _, _, t in L2]
print(f'étape {A} h0_{a1:x}  |  étape {B} h0_{a2:x}')
for op, i1, i2, j1, j2 in difflib.SequenceMatcher(None, t1, t2, autojunk=False).get_opcodes():
    for k in range(max(i2 - i1, j2 - j1)):
        x = L1[i1 + k] if i1 + k < i2 else None
        y = L2[j1 + k] if j1 + k < j2 else None
        mark = '  ' if op == 'equal' else '!!'
        left = f'{x[0]:6x} {x[2][:34]:34}' if x else ' ' * 41
        right = f'{y[0]:6x} {y[1]:>6} {y[2][:40]}' if y else ''
        print(f'{mark} {left} | {right}')
