"""Moteur des corrections à la main d'un niveau engendré (LevelN.java) : utilisé par port_fixes*.py.

apply(chemin, FIXES, METHODS, dossier_fragments) :
  FIXES     : remplacements de texte (chacun doit s'appliquer exactement une fois) ;
  METHODS   : méthodes remplacées en entier (repérées par leur signature, corps par appariement d'accolades) ;
  fragments : traductions écrites à la main (*.java, membres de la classe indentés de 4). Une ligne
              « //@objet 0x8acc -> rampe(obj); » (ou @init, @coup, @apparition, @appel) ajoute ce cas en tête
              de l'aiguillage correspondant (un cas de même étiquette déjà présent sur une ligne est retiré) ;
              le reste du fichier est inséré avant la fin de la classe.
"""
import glob, os, re, sys

SWITCHES = {
    'objet': 'void object(int routine, int obj)',
    'init': 'void init(int routine, int obj, int def, int x)',
    'coup': 'void hit(int routine, int obj, int shot, int a0)',
    'apparition': 'void spawn(int code)',
    'appel': 'void call(int routine, int obj)',
}


def method_span(s, sig):
    i = s.find(sig)
    if i < 0 or s.find(sig, i + 1) >= 0:
        sys.exit(f'méthode à revoir : {sig}')
    start = s.rfind('\n', 0, i) + 1
    prev = s.rfind('\n', 0, start - 1) + 1
    while s[prev:start].strip().startswith(('*', '/**')):
        start = prev
        prev = s.rfind('\n', 0, start - 1) + 1
    j = s.index('{', i)
    depth = 0
    while True:
        depth += {'{': 1, '}': -1}.get(s[j], 0)
        j += 1
        if depth == 0:
            return start, j


def labels(case):
    return {x.strip() for x in case.split('->', 1)[0].split(',')}


def dedupe(s, nl):
    """Aiguillages : un cas d'une ligne dont toutes les étiquettes sont déjà prises plus haut est retiré
    (deux routines de la source portées à la même adresse) ; les étiquettes en double d'un cas groupé aussi."""
    for sig in list(SWITCHES.values()) + ['public boolean system(int routine)']:
        if s.find(sig) < 0:
            continue
        a, b = method_span(s, sig)
        seen, out, dead = set(), [], [0]
        for line in s[a:b].split(chr(10)):
            m = re.match(r'^(\s*case )(.*?)( ->.*)$', line)
            if m:
                labs = [x.strip() for x in m.group(2).split(',')]
                fresh = [x for x in labs if x not in seen]
                seen.update(labs)
                if not fresh:
                    if line.rstrip().endswith('{'):          # cas sur plusieurs lignes : étiquette impossible
                        dead[0] += 1
                        line = m.group(1) + f'-0x7fff{dead[0]:04x}' + m.group(3)
                        out.append(line)
                    continue
                if len(fresh) < len(labs):
                    line = m.group(1) + ', '.join(fresh) + m.group(3)
            out.append(line)
        s = s[:a] + chr(10).join(out) + s[b:]
    return s


def apply(p, fixes, methods, fragdir, what='niveau', regex=()):
    s = open(p, encoding='utf-8', newline='').read()
    nl = '\r\n' if '\r\n' in s else '\n'
    for pat, rep in regex:                      # expressions régulières, toutes occurrences, avant le reste
        s, k = re.subn(pat, rep, s)
        if k == 0:
            sys.exit(f'expression à revoir (aucune occurrence) : {pat}')
    for old, new in fixes:
        old, new = old.replace('\n', nl), new.replace('\n', nl)
        n = s.count(old)
        if n != 1:
            sys.exit(f'correction à revoir ({n} occurrences) : {old[:80]}')
        s = s.replace(old, new)
    for sig, body in methods.items():
        a, b = method_span(s, sig)
        s = s[:a] + body.strip('\n').replace('\n', nl) + s[b:]
    cases = {k: [] for k in SWITCHES}
    parts = []
    for f in sorted(glob.glob(os.path.join(fragdir, '*.java'))):
        t = open(f, encoding='utf-8').read().replace('\r\n', '\n')
        for kind, case in re.findall(r'^\s*//@(\w+)\s+(.*?)\s*$', t, re.M):
            if kind not in cases:
                sys.exit(f'{f} : aiguillage inconnu @{kind}')
            cases[kind].append(case)
        # les lignes //@ restent comme commentaires
        parts.append(t.strip('\n'))
    for kind, sig in SWITCHES.items():
        if not cases[kind]:
            continue
        a, b = method_span(s, sig)
        body = s[a:b]
        k = body.index('switch (')
        k = body.index('\n', k) + 1
        new = set().union(*(labels(c) for c in cases[kind]))
        # cas d'une ligne déjà présents avec une étiquette redéfinie : retirés
        kept = []
        for line in body[k:].split('\n'):
            m = re.match(r'^\s*case (.*?)->', line)
            if m and line.rstrip().endswith((';', '}')) and labels(m.group(1) + '->') & new:
                continue
            kept.append(line)
        indent = re.match(r'\s*', body[k:]).group(0).replace(nl, '').replace('\n', '')
        body = body[:k] + ''.join(f'{indent}case {c}{nl}' for c in cases[kind]) + '\n'.join(kept)
        s = s[:a] + body + s[b:]
    s = dedupe(s, nl)
    if parts:
        end = s.rstrip().rfind('}')
        s = s[:end] + nl + (nl + nl).join(parts).replace('\n', nl) + nl + s[end:]
    open(p, 'w', encoding='utf-8', newline='').write(s)
    print(len(fixes), 'corrections,', len(methods), 'méthodes remplacées,', len(parts), f'fichiers du {what},',
          sum(map(len, cases.values())), 'cas')
