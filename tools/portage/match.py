"""Apparie les routines exécutées du niveau 2 (etape1) à celles du niveau 1 (etape0), instruction par instruction.

Normalisation : les adresses absolues hN_x deviennent des jetons ; les cibles internes à la routine sont
exprimées en décalage depuis l'entrée. Sortie : statistiques + table des correspondances + table des
variables (adresses de données appariées).
"""
import re, sys, collections

D = sys.argv[1]
LINE = re.compile(r'^\s*[·]?\s*(h(\d)_([0-9a-f]+))\s+(\S+)\s+(.*)$')
ADDR = re.compile(r'h(\d)_([0-9a-f]+)')


def load(stage):
    code = {}      # (hunk, addr) -> (count, text)
    order = {}
    for h in '0123':
        try:
            f = open(f'{D}/etape{stage}_h{h}_complet.s', encoding='utf-8', errors='replace')
        except FileNotFoundError:
            continue
        lst = []
        for l in f:
            m = LINE.match(l)
            if not m or l.rstrip().endswith(':'):
                continue
            a = int(m.group(3), 16)
            cnt = m.group(4)
            code[(int(h), a)] = (cnt, m.group(5).strip())
            lst.append(a)
        order[int(h)] = lst
    routines = []
    for h in '0123':
        try:
            f = open(f'{D}/etape{stage}_h{h}.s', encoding='utf-8', errors='replace')
        except FileNotFoundError:
            continue
        for l in f:
            m = re.match(r'^h(\d)_([0-9a-f]+):\s*; ROUTINE', l)
            if m:
                routines.append((int(m.group(1)), int(m.group(2), 16)))
    return code, order, routines


def body(code, order, h, entry, limit=400):
    lst = order[h]
    import bisect
    i = bisect.bisect_left(lst, entry)
    out = []
    while i < len(lst) and len(out) < limit:
        a = lst[i]
        cnt, t = code[(h, a)]
        out.append((a, cnt, t))
        if t.startswith('rts') or t.startswith('rte') or t.startswith('jmp') or (t.startswith('bra') and cnt != '·'):
            # on s'arrête au premier retour ; un bra exécuté peut boucler, on continue jusqu'à rts
            if t.startswith('rts') or t.startswith('rte') or t.startswith('jmp'):
                break
        i += 1
    return out


def norm(h, entry, ins):
    end = ins[-1][0] if ins else entry
    toks = []
    refs = []
    for a, cnt, t in ins:
        def rep(m):
            hh, x = int(m.group(1)), int(m.group(2), 16)
            if hh == h and entry <= x <= end + 2:
                return f'@+{x - entry:x}'
            refs.append((hh, x))
            return f'H{hh}'
        toks.append(ADDR.sub(rep, t))
    return tuple(toks), refs


A = int(sys.argv[2]) if len(sys.argv) > 2 else 0   # étape de référence (déjà traduite)
B = int(sys.argv[3]) if len(sys.argv) > 3 else 1   # étape à porter
c0, o0, r0 = load(A)
c1, o1, r1 = load(B)
sig0 = collections.defaultdict(list)
for h, e in r0:
    if h not in o0:
        continue
    ins = body(c0, o0, h, e)
    n, refs = norm(h, e, ins)
    sig0[n].append((h, e, refs))

matched, unmatched = [], []
varmap = collections.defaultdict(collections.Counter)
total_ins = matched_ins = 0
for h, e in r1:
    if h not in o1:
        continue
    ins = body(c1, o1, h, e)
    n, refs = norm(h, e, ins)
    total_ins += len(ins)
    if n in sig0:
        h0_, e0, refs0 = sig0[n][0]
        matched.append(((h, e), (h0_, e0), len(ins)))
        matched_ins += len(ins)
        for a, b in zip(refs, refs0):
            varmap[a][b] += 1
    else:
        unmatched.append(((h, e), len(ins), ins[0][2] if ins else ''))

print(f'étape {B} contre étape {A} : {len(r1)} routines, appariées {len(matched)} ; instructions {matched_ins}/{total_ins}')
with open(f'{D}/match_e{B}_e{A}.txt' if (A, B) != (0, 1) else f'{D}/match_l2_l1.txt', 'w', encoding='utf-8') as f:
    for (h, e), (hh, ee), n in matched:
        f.write(f'h{h}_{e:x} = h{hh}_{ee:x}  ({n} instr)\n')
    f.write('\n; non appariées\n')
    for (h, e), n, first in sorted(unmatched, key=lambda x: -x[1]):
        f.write(f'h{h}_{e:x}  {n} instr  {first}\n')
    f.write('\n; variables (niveau 2 -> niveau 1)\n')
    for a in sorted(varmap):
        best = varmap[a].most_common()
        f.write(f'h{a[0]}_{a[1]:x} -> ' + ' '.join(f'h{b[0]}_{b[1]:x}x{c}' for b, c in best[:3]) + '\n')
print('écrit', f'{D}/match_e{B}_e{A}.txt' if (A, B) != (0, 1) else f'{D}/match_l2_l1.txt')
