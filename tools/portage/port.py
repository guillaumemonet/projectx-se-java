"""Engendre Level2.java à partir de Level1.java en remplaçant les adresses du niveau 1 par celles du niveau 2.

Usage (depuis projectx-java) : port.py Level1.java align.tsv align_vars.tsv Level2.java rapport.txt
Correspondance, par ordre de confiance :
  1. routines identiques appariées (build/disasm/match_l2_l1.txt) ;
  2. code exécuté du niveau 1 : alignement des listings ;
  3. adresses référencées : vote majoritaire sur les instructions exécutées appariées ;
  4. interpolation entre deux voisins connus de même décalage.
Sans équivalent : unmapped(h, a), qui lève Untranslated à l'exécution.
"""
import bisect, collections, os, re, sys

SRC, ALIGN, VARS, DST, REPORT = sys.argv[1:6]
# étapes source (déjà traduite) et cible, dossier des listings (variables d'environnement ; défaut : 1 → 2)
A, B = int(os.environ.get('PORT_A', 0)), int(os.environ.get('PORT_B', 1))
DIR = os.environ.get('PORT_DIR', 'build/disasm')
LEVEL = {0: 1, 1: 2, 3: 3, 5: 4, 7: 5}
LA, LB = LEVEL[A], LEVEL[B]
PAIRS = f'{DIR}/match_l2_l1.txt' if (A, B) == (0, 1) else f'{DIR}/match_e{B}_e{A}.txt'

exact = {}
for l in open(VARS):
    h, a, b, n, *_ = l.rstrip('\n').split('\t')
    exact[(int(h), int(a, 16))] = int(b, 16)
code = {}
for l in open(ALIGN):
    h, a, b = l.split()
    code[(int(h), int(a, 16))] = int(b, 16)
pairs = {}
for l in open(PAIRS, encoding='utf-8'):
    m = re.match(r'h(\d)_([0-9a-f]+) = h(\d)_([0-9a-f]+)', l)
    if m:
        pairs[(int(m.group(3)), int(m.group(4), 16))] = int(m.group(2), 16)
executed = set()
for hh in (0, 2):
    for l in open(f'{DIR}/etape{A}_h{hh}_complet.s', encoding='utf-8', errors='replace'):
        m = re.match(r'^\s*h(\d)_([0-9a-f]+)\s+(\d+)\s', l)
        if m:
            executed.add((hh, int(m.group(2), 16)))

points = collections.defaultdict(list)
for (h, a), b in list(exact.items()) + list(code.items()):
    points[h].append((a, b - a))
for h in points:
    points[h].sort()
keys = {h: [p[0] for p in points[h]] for h in points}

report = collections.Counter()
unmapped = collections.Counter()


# correspondances établies à la main (désassemblage des deux niveaux)
MANUALS = {(0, 1): {
    (0, 0x3802): 0x3856,        # message vocal « bouclier » (h0_4770 / h0_48cc)
    (0, 0x137b2): 0x154d0,      # image du tir h0_e3c6 (tables d'animation décalées autrement)
    (0, 0x5d30): 0x5ff2,        # init d'un éclat (h0_5d30 / h0_5ff2 : explosion, $46 = $10)
    (0, 0x37d2): 0x3826,        # message « amélioration au maximum » (h0_3d84 / h0_3dfe)
    (0, 0x137be): 0x154dc,      # image du rayon, 2 segments (h0_cbea / h0_e4f0)
    (0, 0xe5d0): 0xff82,        # MAGMA : y du 2e tir (h0_c27a / h0_db80)
    (2, 0x23df6): 0x27c92,      # couleurs du panneau d'arme 2-4 (h0_43ca / h0_44f8…)
    (2, 0x23dfa): 0x27c96,
    (2, 0x23dfe): 0x27c9a,
},
    (1, 3): {
        (0, 0x92): 0x8c,            # rts commun (h0_92 / h0_8c)
        (0, 0x5780): 0x5936,        # début de la table des vagues (h0_57c2 / h0_5978)
    },
    (3, 5): {
        (0, 0x5936): 0x5c1c,        # début de la table des vagues (h0_5978 / h0_5c5e)
        (0, 0x8c): 0x8c,            # rts commun
    },
    (5, 7): {
        (0, 0x8c): 0x8c,            # rts commun
    },
}
MANUAL = MANUALS.get((A, B), {})


def mapped(h, a):
    if (h, a) in MANUAL:
        report['manuel'] += 1
        return MANUAL[(h, a)]
    if (h, a) in pairs:
        report['routine'] += 1
        return pairs[(h, a)]
    if (h, a) in executed and (h, a) in code:
        report['code'] += 1
        return code[(h, a)]
    if (h, a) in exact:
        report['exact'] += 1
        return exact[(h, a)]
    if (h, a) in code:
        report['code'] += 1
        return code[(h, a)]
    if h in keys:
        i = bisect.bisect_right(keys[h], a)
        if 0 < i < len(keys[h]):
            lo, hi = points[h][i - 1], points[h][i]
            if lo[1] == hi[1]:
                report['interpolé'] += 1
                return a + lo[1]
    report['sans équivalent'] += 1
    unmapped[(h, a)] += 1
    return None


LST = re.compile(r'^\s*[·]?\s*h0_([0-9a-f]+)\s+\S+\s+(.*)$')


def listing_index(stage):
    seq, idx = [], {}
    for l in open(f'{DIR}/etape{stage}_h0_complet.s', encoding='utf-8', errors='replace'):
        if l.rstrip().endswith(':'):
            continue
        m = LST.match(l)
        if m:
            idx[int(m.group(1), 16)] = len(seq)
            seq.append(re.sub(r'h\d_[0-9a-f]+', '@', m.group(2).strip()))
    return seq, idx


L1SEQ, L1IDX = listing_index(A)
L2SEQ, L2IDX = listing_index(B)


def same_start(a1, a2, n=8):
    """Les n premières instructions des deux routines sont identiques (adresses masquées)."""
    if a1 not in L1IDX or a2 not in L2IDX:
        return False
    i, j = L1IDX[a1], L2IDX[a2]
    return L1SEQ[i:i + n] == L2SEQ[j:j + n]


def mapped_routine(a):
    """Adresse d'une routine (étiquette de répartiteur) : seulement si la routine est la même."""
    if (0, a) in MANUAL:
        return MANUAL[(0, a)]
    if (0, a) in pairs:
        return pairs[(0, a)]
    b = mapped(0, a)
    if b is not None and same_start(a, b):
        return b
    report['routine différente'] += 1
    return None


def mapped_or_call(h, a):
    b = mapped(h, a)
    return f'0x{b:x}' if b is not None else f'unmapped({h}, 0x{a:x})'


src = open(SRC, encoding='utf-8', newline='').read()
nl = '\r\n' if '\r\n' in src else '\n'

# hunk des constantes d'adresses, d'après leur usage « hN + NOM »
const_hunk = {}
for m in re.finditer(r'\bh([0-3]) \+ ([A-Z][A-Z0-9_]*)\b', src):
    const_hunk.setdefault(m.group(2), int(m.group(1)))


def fix_const_def(line):
    def rep(m):
        name, val = m.group(1), int(m.group(2), 16)
        if name not in const_hunk:
            return m.group(0)
        b = mapped(const_hunk[name], val)
        return f'{name} = 0x{b:x}' if b is not None else f'{name} = 0x{val:x} /* NIVEAU {LA}, sans équivalent */'
    return re.sub(r'\b([A-Z][A-Z0-9_]*) = 0x([0-9a-f]+)', rep, line)


def fix_expr(line):
    def rep(m):
        h, a = int(m.group(1)), int(m.group(2), 16)
        return f'h{h} + ' + mapped_or_call(h, a)
    return re.sub(r'\bh([0-3]) \+ 0x([0-9a-f]+)\b', rep, line)


def fix_ternary(line):
    """hN + (cond ? 0x… : 0x…) : les valeurs choisies sont des adresses du hunk N."""
    out, i = '', 0
    for m in re.finditer(r'\bh([0-3]) \+ \(', line):
        if m.start() < i:
            continue
        h, j, depth = int(m.group(1)), m.end(), 1
        while j < len(line) and depth:
            depth += {'(': 1, ')': -1}.get(line[j], 0)
            j += 1
        inner = re.sub(r'([?:] )0x([0-9a-f]+)\b',
                       lambda x: x.group(1) + mapped_or_call(h, int(x.group(2), 16)), line[m.end():j])
        out += line[i:m.end()] + inner
        i = j
    return out + line[i:]


def fix_comment(line):
    def rep(m):
        h, a = int(m.group(1)), int(m.group(2), 16)
        for table in (pairs, exact, code):
            if (h, a) in table and (table is not code or True):
                return f'h{h}_{table[(h, a)]:x}'
        return f'h{h}_{a:x}(N1)'
    return re.sub(r'\bh([0-3])_([0-9a-f]+)\b', rep, line)


def map_numbers(body, h):
    return re.sub(r'0x([0-9a-f]+)', lambda x: mapped_or_call(h, int(x.group(1), 16)), body)


# listes « for (int v : new int[]{0x…}) » dont v sert d'adresse (hN + v) juste après
def rep_list(m):
    var, body = m.group(1), m.group(2)
    u = re.search(r'\bh([0-3]) \+ ' + var + r'\b', src[m.end():m.end() + 500])
    if not u:
        return m.group(0)
    return m.group(0).replace(body, map_numbers(body, int(u.group(1))))


src = re.sub(r'for \(int (\w+) : new int\[\]\{([^}]*)\}\)', rep_list, src)


# tableaux constants « static final int[] NOM = {0x…} » parcourus par « for (int v : NOM) … hN + v »
def rep_array(m):
    name, body = m.group(1), m.group(2)
    u = re.search(r'for \(int (\w+) : ' + name + r'\).{0,200}?\bh([0-3]) \+ \1\b', src, re.S)
    if not u:
        return m.group(0)
    return m.group(0).replace(body, map_numbers(body, int(u.group(2))))


src = re.sub(r'static final int\[\] ([A-Z_]+) = \{([^}]*)\}', rep_array, src)


# tableaux à deux dimensions : colonnes utilisées comme adresses (« hN + v[k] » dans la boucle)
def map_rows(body, cols):
    def row(m):
        vals = [v.strip() for v in m.group(1).split(',')]
        for k, h in cols.items():
            if k < len(vals) and re.fullmatch(r'0x[0-9a-f]+', vals[k]):
                vals[k] = mapped_or_call(h, int(vals[k], 16))
        return '{' + ', '.join(vals) + '}'
    return re.sub(r'\{([^{}]*)\}', row, body)


def columns(var, text):
    return {int(k): int(h) for h, k in re.findall(r'\bh([0-3]) \+ ' + var + r'\[(\d)\]', text)}


def rep_2d_named(m):
    name, body = m.group(1), m.group(2)
    u = re.search(r'for \(int\[\] (\w+) : ' + name + r'\)(.{0,300})', src[m.end():], re.S)
    if not u:
        return m.group(0)
    cols = columns(u.group(1), u.group(2))
    return m.group(0).replace(body, map_rows(body, cols)) if cols else m.group(0)


def rep_2d_inline(m):
    var, body = m.group(1), m.group(2)
    cols = columns(var, src[m.end():m.end() + 300])
    return m.group(0).replace(body, map_rows(body, cols)) if cols else m.group(0)


# paramètres de méthode utilisés comme adresse (« hN + param ») : arguments littéraux des appels
addr_params = collections.defaultdict(dict)        # méthode -> {indice: hunk}
for m in re.finditer(r'\n    (?:[\w<>\[\]]+ )+(\w+)\(([^)]*)\) \{', src):
    name, params = m.group(1), [p.strip().split(' ')[-1] for p in m.group(2).split(',') if p.strip()]
    depth, j = 1, m.end()
    while depth and j < len(src):
        depth += {'{': 1, '}': -1}.get(src[j], 0)
        j += 1
    body = src[m.end():j]
    for i, p in enumerate(params):
        u = re.search(r'\bh([0-3]) \+ ' + p + r'\b(?!\[)', body)
        if u:
            addr_params[name][i] = int(u.group(1))


def split_args(s):
    args, depth, cur = [], 0, ''
    for ch in s:
        if ch in '([{':
            depth += 1
        elif ch in ')]}':
            depth -= 1
        if ch == ',' and depth == 0:
            args.append(cur)
            cur = ''
        else:
            cur += ch
    args.append(cur)
    return args


def rep_call(m):
    name, start = m.group(1), m.end()
    depth, j = 1, start
    while depth and j < len(src):
        depth += {'(': 1, ')': -1}.get(src[j], 0)
        j += 1
    args = split_args(src[start:j - 1])
    for i, h in addr_params[name].items():
        if i < len(args) and re.fullmatch(r'\s*0x[0-9a-f]+\s*', args[i]):
            lead = args[i][:len(args[i]) - len(args[i].lstrip())]
            args[i] = lead + mapped_or_call(h, int(args[i].strip(), 16))
    return name + '(' + ','.join(args) + ')', j


out_src, pos = '', 0
call = re.compile(r'(?<![\w.])(' + '|'.join(addr_params) + r')\(') if addr_params else None
while call:
    m = call.search(src, pos)
    if not m:
        break
    line_start = src.rfind('\n', 0, m.start()) + 1
    if re.match(r'\s*(?:[\w<>\[\]]+ )+' + m.group(1) + r'\(', src[line_start:m.end()]):   # déclaration
        out_src += src[pos:m.end()]
        pos = m.end()
        continue
    new, end = rep_call(m)
    out_src += src[pos:m.start()] + new
    pos = end
src = out_src + src[pos:]

src = re.sub(r'int\[\]\[\] (\w+) = \{(.*?)\};', rep_2d_named, src, flags=re.S)
src = re.sub(r'for \(int\[\] (\w+) : new int\[\]\[\]\{(.*?)\}\)', rep_2d_inline, src, flags=re.S)

out = []
depth = None          # profondeur d'accolades d'un switch sur une adresse h0
in_const = False      # suite d'une définition « static final int … » sur plusieurs lignes
for line in src.split(nl):
    if re.search(r'switch \((\w+ - h0|r)\)', line):
        depth = 0
    if depth is not None:
        def rep_case(m):
            new = []
            for a in re.findall(r'0x([0-9a-f]+)', m.group(1)):
                b = mapped_routine(int(a, 16))
                new.append(f'0x{b:x}' if b is not None else f'-0x{a}')
            return 'case ' + ', '.join(new) + ' ->'
        line = re.sub(r'case (0x[0-9a-f]+(?:, 0x[0-9a-f]+)*) ->', rep_case, line)
        depth += line.count('{') - line.count('}')
        if depth <= 0 and '}' in line:
            depth = None
    if ('static final int ' in line and '=' in line) or in_const:
        line = fix_const_def(line)
        in_const = not line.rstrip().endswith(';')
    line = fix_ternary(line)
    line = fix_expr(line)
    if '//' in line or line.lstrip().startswith('*') or '{@code' in line:
        line = fix_comment(line)
    out.append(line)

text = nl.join(out)
for n in re.findall(r'\b([A-Z][A-Z0-9_]*) = 0x[0-9a-f]+ /\* NIVEAU ' + str(LA) + r', sans équivalent \*/', text):
    text = re.sub(r'\bh0 \+ ' + n + r'\b', f'h0 + unmapped(0, {n})', text)
text = text.replace(f'package px.engine.l{LA};', f'package px.engine.l{LB};')
text = re.sub(rf'\bLevel{LA}\b', f'Level{LB}', text)
helper = nl.join([
    '    /**',
    '     * Adresse du niveau 1 sans équivalent connu au niveau 2 (code propre au niveau 1, recopié par',
    "     * l'outil de portage) : la branche n'est pas encore traduite pour ce niveau.",
    '     */',
    '    static int unmapped(int hunk, int address) {',
    '        throw new Untranslated(String.format("h%d_%x du niveau 1 (sans équivalent)", hunk, address));',
    '    }', '', ''])
# avant la fin de la classe (une seule fois : la source peut déjà être un niveau engendré)
if 'static int unmapped(int hunk, int address)' not in text:
    end = text.rstrip().rfind('}')
    text = text[:end] + nl + helper.rstrip() + nl + text[end:]
open(DST, 'w', encoding='utf-8', newline='').write(text)

with open(REPORT, 'w', encoding='utf-8') as r:
    r.write(f'{dict(report)}\n\n; adresses du niveau {LA} sans équivalent au niveau {LB}\n')
    for (h, a), n in sorted(unmapped.items()):
        r.write(f'h{h}_{a:x} x{n}\n')
    r.write('\n; listes de nombres restées telles quelles (à vérifier)\n')
    for i, l in enumerate(text.split(nl)):
        if re.search(r'new int\[\]\{\s*0x', l) or re.search(r'int\[\] [A-Z_]+ = \{\s*0x', l):
            r.write(f'{i + 1}: {l.strip()}\n')
print(dict(report), len(unmapped), 'adresses sans équivalent')
