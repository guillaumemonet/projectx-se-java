#!/bin/sh
# Engendre src/main/java/px/engine/l4/Level4.java depuis Level3.java (portage des adresses), puis corrections à
# la main (port_fixes_l4.py, niveau4/*.java). À lancer depuis projectx-java, après « gradle bot » (listings
# complets dans build/disasm/bot), puis :
#   python tools/portage/match.py build/disasm/bot 3 5
#   python tools/portage/align.py build/disasm/bot etape3 etape5 build/disasm/bot/align_l3_l4.tsv
cd "$(dirname "$0")/../.." || exit 1
mkdir -p src/main/java/px/engine/l4
PORT_A=3 PORT_B=5 PORT_DIR=build/disasm/bot python tools/portage/port.py src/main/java/px/engine/l3/Level3.java \
    build/disasm/bot/align_l3_l4.tsv build/disasm/bot/align_l3_l4_vars.tsv src/main/java/px/engine/l4/Level4.java \
    build/disasm/bot/port_l4_report.txt \
  && python tools/portage/port_fixes_l4.py src/main/java/px/engine/l4/Level4.java
