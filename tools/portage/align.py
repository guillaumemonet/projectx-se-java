"""Aligne les listings complets de deux étapes (hunks 0 et 2).

Usage : align.py DISASM_DIR etapeA etapeB sortie.tsv
- sortie.tsv : hunk, adresseA, adresseB des instructions appariées (code) ;
- sortie_vars.tsv : adresses référencées par les instructions exécutées appariées, avec le vote
  majoritaire (hunk, adresseA, adresseB, voix, autres candidats).
"""
import collections, difflib, re, sys

D, A, B, OUT = sys.argv[1:5]
LINE = re.compile(r'^\s*[·]?\s*h(\d)_([0-9a-f]+)\s+(\S+)\s+(.*)$')
ADDR = re.compile(r'h\d_[0-9a-f]+|ldr_[0-9a-f]+')
REF = re.compile(r'h(\d)_([0-9a-f]+)')


def load(stage, h):
    seq = []
    with open(f'{D}/{stage}_h{h}_complet.s', encoding='utf-8', errors='replace') as f:
        for l in f:
            if l.rstrip().endswith(':'):
                continue
            m = LINE.match(l)
            if m:
                text = m.group(4).strip()
                seq.append((int(m.group(2), 16), ADDR.sub('@', text), text, m.group(3) != '·'))
    return seq


votes = collections.defaultdict(collections.Counter)
with open(OUT, 'w') as out:
    for h in (0, 2):
        a, b = load(A, h), load(B, h)
        sm = difflib.SequenceMatcher(None, [t[1] for t in a], [t[1] for t in b], autojunk=False)
        n = 0
        for i, j, size in sm.get_matching_blocks():
            if size < 3:
                continue
            for k in range(size):
                x, y = a[i + k], b[j + k]
                out.write(f'{h}\t{x[0]:x}\t{y[0]:x}\n')
                n += 1
                if x[3] or y[3]:
                    ra, rb = REF.findall(x[2]), REF.findall(y[2])
                    if len(ra) == len(rb):
                        for p, q in zip(ra, rb):
                            if p[0] == q[0]:
                                votes[(int(p[0]), int(p[1], 16))][int(q[1], 16)] += 1
        print(f'hunk {h} : {len(a)} / {len(b)} instructions, {n} appariées', flush=True)

amb = 0
with open(OUT.replace('.tsv', '_vars.tsv'), 'w') as out:
    for (h, x), c in sorted(votes.items()):
        best = c.most_common()
        if len(best) > 1:
            amb += 1
        others = ' '.join(f'{v:x}x{n}' for v, n in best[1:3])
        out.write(f'{h}\t{x:x}\t{best[0][0]:x}\t{best[0][1]}\t{others}\n')
print(len(votes), 'adresses référencées,', amb, 'ambiguës')
