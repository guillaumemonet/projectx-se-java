#!/bin/sh
# Engendre src/main/java/px/engine/l2/Level2.java depuis Level1.java : portage automatique des adresses,
# puis corrections à la main (port_fixes.py). À lancer depuis projectx-java, après :
#   gradle coverage -Pstage=0 -Pframes=8000   et   gradle coverage -Pstage=1 -Pframes=20000
#   python tools/portage/match.py build/disasm
#   python tools/portage/align.py build/disasm etape0 etape1 build/disasm/align_l1_l2.tsv
cd "$(dirname "$0")/../.." || exit 1
python tools/portage/port.py src/main/java/px/engine/l1/Level1.java build/disasm/align_l1_l2.tsv \
    build/disasm/align_l1_l2_vars.tsv src/main/java/px/engine/l2/Level2.java build/disasm/port_report.txt \
  && python tools/portage/port_fixes.py src/main/java/px/engine/l2/Level2.java
