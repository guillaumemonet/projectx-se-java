#!/bin/sh
# Engendre src/main/java/px/engine/l5/Level5.java depuis Level4.java (portage des adresses), puis corrections à
# la main (port_fixes_l5.py, niveau5/*.java). À lancer depuis projectx-java, après « gradle bot » (listings
# complets dans build/disasm/bot), puis :
#   python tools/portage/match.py build/disasm/bot 5 7
#   python tools/portage/align.py build/disasm/bot etape5 etape7 build/disasm/bot/align_l4_l5.tsv
cd "$(dirname "$0")/../.." || exit 1
mkdir -p src/main/java/px/engine/l5
PORT_A=5 PORT_B=7 PORT_DIR=build/disasm/bot python tools/portage/port.py src/main/java/px/engine/l4/Level4.java \
    build/disasm/bot/align_l4_l5.tsv build/disasm/bot/align_l4_l5_vars.tsv src/main/java/px/engine/l5/Level5.java \
    build/disasm/bot/port_l5_report.txt \
  && python tools/portage/port_fixes_l5.py src/main/java/px/engine/l5/Level5.java
