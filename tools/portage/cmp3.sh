#!/bin/sh
# Compare une routine du niveau 3 à son équivalent du niveau 2 : cmp3.sh adresse_h0_niveau3 [nombre] [adresse_niveau2]
cd "$(dirname "$0")/../.." || exit 1
PORT_A=1 PORT_B=3 PORT_DIR=build/disasm/bot python tools/portage/cmp.py "$@"
