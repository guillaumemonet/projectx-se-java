#!/bin/sh
# Engendre src/main/java/px/engine/l3/Level3.java depuis Level2.java (portage des adresses), puis corrections à
# la main (port_fixes_l3.py, niveau3/*.java). À lancer depuis projectx-java, après « gradle bot » (listings
# complets dans build/disasm/bot), puis :
#   python tools/portage/match.py build/disasm/bot 1 3
#   python tools/portage/align.py build/disasm/bot etape1 etape3 build/disasm/bot/align_l2_l3.tsv
cd "$(dirname "$0")/../.." || exit 1
mkdir -p src/main/java/px/engine/l3
PORT_A=1 PORT_B=3 PORT_DIR=build/disasm/bot python tools/portage/port.py src/main/java/px/engine/l2/Level2.java \
    build/disasm/bot/align_l2_l3.tsv build/disasm/bot/align_l2_l3_vars.tsv src/main/java/px/engine/l3/Level3.java \
    build/disasm/bot/port_l3_report.txt \
  && python tools/portage/port_fixes_l3.py src/main/java/px/engine/l3/Level3.java
