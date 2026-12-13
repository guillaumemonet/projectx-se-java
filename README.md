# Project X — Special Edition '93, en Java

<p align="center">
  <img src="docs/screenshots/05-niveau2.png" width="640" alt="Niveau 2 : montagnes enneigées">
</p>

Le shoot'em up **Project X** (Team 17, Amiga, 1993) qui tourne en Java, **à partir des disquettes
d'origine**. Le dépôt ne contient aucune donnée du jeu : au premier lancement, les trois images de
disquettes (ADF) sont téléchargées, vérifiées, puis tout est lu et décodé au démarrage.

Le code 68000 du jeu tourne dans un émulateur écrit pour l'occasion (processeur, Copper, blitter,
sprites, son) : logo Team 17, titre et menu, intros animées, les 5 niveaux, les 3 bonus, l'écran de fin
et le tableau des meilleurs scores sont ceux de 1993. L'enchaînement de la partie, la fenêtre, la
cadence et la sauvegarde des scores sont en Java.

> **Étape suivante** : une réécriture complète en Java (logique de jeu et rendu), qui consommera les
> assets extraits en formats modernes (PNG, JSON, WAV, MOD) ; l'émulateur servira de référence pour
> comparer image par image.

---

## Sommaire

- [Captures](#captures)
- [Démarrage rapide](#démarrage-rapide)
- [Options de lancement](#options-de-lancement)
- [Commandes](#commandes)
- [Ce qui fonctionne](#ce-qui-fonctionne)
- [Affichage, cadence et carte graphique](#affichage-cadence-et-carte-graphique)
- [Meilleurs scores](#meilleurs-scores)
- [Extraction des assets](#extraction-des-assets)
- [Architecture du code](#architecture-du-code)
- [Notes techniques](#notes-techniques)
- [Données du jeu et mentions](#données-du-jeu-et-mentions)

---

## Captures

Images rendues par le programme (émulation du jeu d'origine), à la résolution Amiga doublée.

| | |
|:---:|:---:|
| ![Logo Team 17](docs/screenshots/01-team17.png) | ![Écran titre](docs/screenshots/02-titre.png) |
| Logo Team 17 (programme d'origine) | Écran titre et menu |
| ![Intro du niveau 3](docs/screenshots/03-intro-niveau3.png) | ![Niveau 1](docs/screenshots/04-niveau1.png) |
| Intro animée d'un niveau | Niveau 1 : l'espace |
| ![Niveau 2](docs/screenshots/05-niveau2.png) | ![Niveau 3, boss](docs/screenshots/06-niveau3-boss.png) |
| Niveau 2 : la planète glacée | Niveau 3 : la lave et son boss |
| ![Niveau 4](docs/screenshots/07-niveau4.png) | ![Niveau 5](docs/screenshots/08-niveau5.png) |
| Niveau 4 : sous la mer | Niveau 5 : la base biomécanique |
| ![Bonus](docs/screenshots/09-bonus.png) | ![Meilleurs scores](docs/screenshots/10-scores.png) |
| Niveau bonus | Tableau des meilleurs scores |
| ![Fin](docs/screenshots/11-fin.png) | |
| Écran de fin | |

## Démarrage rapide

### Version prête à jouer (Windows)

Télécharger `ProjectX-<version>-windows.zip` dans les
[Releases](https://github.com/guillaumemonet/projectx-se-java/releases), le décompresser et lancer
**`ProjectX.exe`**. Java est inclus, rien à installer. Les disquettes sont téléchargées au premier
lancement (connexion Internet nécessaire une fois).

Sur un portable à deux cartes graphiques, ajouter `ProjectX.exe` dans Paramètres Windows → Système →
Affichage → Graphiques → « Hautes performances » (le jeu le signale au démarrage s'il tourne sur la
puce intégrée).

### Depuis les sources

Prérequis : **Java 21** (JDK). Gradle n'est pas nécessaire, le wrapper est fourni.

```bash
git clone git@github.com:guillaumemonet/projectx-se-java.git
cd projectx-se-java
./gradlew run          # Windows : gradlew.bat run
```

Au **premier lancement**, si le dossier `~/.projectx/adf` ne contient aucune ADF, le programme
télécharge l'archive des disquettes depuis le site Dream17 (Team 17)
<https://dream17.abime.net/download.php?id=16> (2,3 Mo), vérifie chaque disquette par son empreinte
SHA-1 et l'enregistre dans ce dossier. Les lancements suivants se font sans réseau.

Vous avez déjà les ADF ? Placez les 3 fichiers dans un dossier et lancez avec `-Ppx.adf=<dossier>`.

| Disquette | SHA-1 |
|---|---|
| `…[cr Ministry](Disk 1 of 3).adf` | `c3beb92f38befc2cea5491f20e945b926f6f338b` |
| `…[cr Ministry][t +15 Anthrox](Disk 2 of 3).adf` | `da0ee50eabe19fcd06c01715face655db9ed2722` |
| `…[cr Ministry][t +15 Anthrox](Disk 3 of 3).adf` | `abb2d7db0ff43d092f45aafe0c79b07aa381b9b3` |

C'est la version diffusée par Dream17 (copie « cr Ministry »). L'intro du crack et le trainer présents
sur les disquettes sont ignorés : le jeu démarre sur le logo Team 17.

## Options de lancement

```bash
./gradlew run                      # partie normale
./gradlew run -Ppx.adf=D:/adf      # disquettes dans un autre dossier
./gradlew run -Ppx.skipIntro       # directement à l'écran titre
./gradlew run -Ppx.stage=3         # départ direct à une étape : 1-5, b1-b3 (bonus), fin
./gradlew run -Ppx.craft=2         # vaisseau (avec px.stage) : 1 CRUX II, 2 HYPERION, 3 HUNTER MK 7
./gradlew run -Ppx.players=2       # deux joueurs (avec px.stage)
./gradlew run -Ppx.plasma          # PLASMA au maximum du vaisseau, arme active
./gradlew run -Ppx.invincible      # invincibilité (le drapeau prévu par le jeu lui-même)
./gradlew run -Ppx.java=false      # niveaux et bonus joués par le 68000 émulé (par défaut : moteur Java réécrit)
./gradlew run -Ppx.sync=50         # 50 Hz stricts, sans calage sur l'écran
./gradlew run -Ppx.java2d          # fenêtre Java2D (sans OpenGL)
./gradlew extractAssets            # extraction des assets → build/assets
./gradlew release                  # application autonome (jpackage) → build/distributions/*.zip
```

Les options se combinent, par exemple :
`./gradlew run -Ppx.stage=4 -Ppx.craft=2 -Ppx.plasma -Ppx.invincible`.

Fichiers locaux : disquettes dans `~/.projectx/adf`, meilleurs scores dans `~/.projectx/hiscores.json`,
captures (F12) dans `~/.projectx/screenshots`.

## Commandes

| Touche | Menu | En jeu |
|---|---|---|
| Flèches | choisir | déplacer le vaisseau |
| Ctrl, X, Entrée, Espace | tir (valider) | — |
| Ctrl ou X | — | tir |
| Espace | — | activer l'amélioration désignée par le curseur |
| S | — | afficher / cacher la barre des améliorations |
| P | — | pause |
| Échap | annuler LOAD / SAVE HISCORE ; maintenu 1 s : quitter | abandonner (le jeu termine l'étape lui-même) |
| F11 ou Alt+Entrée | plein écran | plein écran |
| F12 | capture (`~/.projectx/screenshots`) | capture |

Saisie du nom au tableau des scores : lettres (selon la disposition du clavier, AZERTY compris),
chiffres, espace, Retour arrière ; Entrée ou Ctrl pour valider.

## Ce qui fonctionne

- **Démarrage** : logo Team 17 (le programme d'origine, hires entrelacé), puis le titre d'origine sur
  la musique « px.bladswede remix! » : arrivée des lettres « PROJECT X », générique qui défile (tir
  pour passer).
- **Menu** (le programme d'origine, appelé avec le bloc `$3c88` du chargeur) : 1 ou 2 joueurs, niveau
  de départ (1-3, avec le bonus d'armes du chargeur), options (fenêtre de choix du vaisseau avec son
  image et ses caractéristiques, mode arcade, tir automatique, LOAD / SAVE HISCORE sur le fichier des
  scores) ; tableau des scores quand on attend. Les choix sont gardés d'une partie à l'autre.
- **Partie complète**, enchaînée comme le chargeur d'origine : niveau 1, niveau 2, bonus, niveau 3,
  bonus, niveau 4, bonus, niveau 5, fin. Chaque niveau commence par son intro animée (musique
  « pxloader »). Scores, vies et armes passent d'une étape à l'autre.
- **Jeu** : le code d'origine, donc ennemis, boss, armes, plafonds d'améliorations par vaisseau,
  collisions au pixel près, son et musiques des niveaux.
- **Fin de partie** : saisie du nom avec le programme d'origine, table enregistrée.
- **Extraction** des graphismes, cartes, sons et musiques en fichiers modernes.

## Affichage, cadence et carte graphique

L'image Amiga (PAL, 50 Hz, jusqu'à 640×576 en entrelacé) est reconstruite ligne par ligne puis
affichée dans une fenêtre **OpenGL** (LWJGL 3 / GLFW) avec synchro verticale, à l'échelle entière.

**Cadence.** Le jeu tourne à 50 trames/s. Sur un écran à 60 ou 144 Hz, certaines images restent
affichées plus longtemps que d'autres et le décor qui défile semble trembler. D'où :

- écran proche d'un multiple de 50 Hz (100, 144, 150, 200 Hz…) : le jeu se cale sur la synchro
  verticale, une trame toutes les *k* images, soit **48 trames/s à 144 Hz** (4 % plus lent, défilement
  parfaitement régulier, son ajusté) ;
- 60 Hz : pas de calage possible, 50 trames/s à l'horloge ; en plein écran (F11), l'écran est passé dans
  un mode à 50/100/150 Hz de même définition s'il en propose un ;
- `-Ppx.sync=50` force les 50 Hz stricts partout.

**Carte graphique.** Au démarrage, le programme affiche la carte qui rend l'image. Sur un portable à deux
cartes, Windows donne souvent la puce **intégrée** à `java.exe` : le programme le signale par un
avertissement. Correctif : Paramètres Windows → Système → Affichage → Graphiques → ajouter `java.exe`
et `javaw.exe` du JDK utilisé → « Hautes performances ».

## Meilleurs scores

Le tableau est celui du jeu : le programme d'origine (embarqué dans l'exécutable du menu) est appelé
comme le menu le faisait, avec la table des scores du chargeur.

- En fin de partie (perdue, abandonnée ou terminée), si un joueur fait au moins le dernier score de la
  table : « PLAYER 1 ENTERED TOP-TEN TABLE. PLEASE ENTER NAME », musique « 1812sampled », puis le tableau
  animé.
- La table est enregistrée en JSON dans `~/.projectx/hiscores.json` (autre chemin :
  `-Dpx.hiscores=<fichier>`). Au premier lancement, ce sont les valeurs d'origine (ANDREAS 1000,
  RICO 900…).

## Extraction des assets

```bash
./gradlew extractAssets    # → build/assets
```

Tout ce qui est lisible sur les disquettes, en formats courants : fichiers décompressés, modules
ProTracker (`.mod`), cartes Team 17 (T7MP), écrans (PNG indexés, palette d'origine), tuiles et cartes
complètes des niveaux, planches de sprites, images découpées (`frames.txt`), vaisseaux du joueur,
bruitages (WAV), et un `catalogue.txt` de ce qui a été reconnu.

## Architecture du code

```
src/main/java/px/
├── Main.java              démarrage : disquettes (téléchargement), fenêtre, premier écran
├── disk/                  lecture des disquettes
│   ├── AdfDownload        téléchargement + vérification SHA-1 des ADF
│   ├── AdfSet             les 3 ADF, recherche des fichiers compressés (sans répertoire)
│   ├── Imploder           décompression ATN! / IMP!
│   └── HunkExe            exécutables AmigaDOS (hunks, relocations, fichiers coupés en deux)
├── data/
│   ├── ProjectXData       identification des fichiers par leur contenu, table du chargeur
│   └── LevelData          tuiles, cartes, palettes, sprites, sons d'un niveau (extraction)
├── cpu/M68000             interpréteur 68000 (modes utilisateur/superviseur, exceptions)
├── game/                  la machine émulée et la partie
│   ├── AmigaBus           RAM 2 Mo, registres des puces, CIA (clavier, tir), faisceau vidéo
│   ├── AmigaDisplay       Copper, plans (lowres/hires/entrelacé, double playfield, EHB), sprites
│   ├── Blitter            canaux A-D, décalages, masques, minterms, remplissage, BZERO
│   ├── Paula              4 voies audio DMA, interruptions audio, filtre « LED » (sous l'eau au niveau 4)
│   ├── OriginalLevel      exécution d'un programme d'origine, trame par trame
│   ├── Campaign           enchaînement des étapes avec la mémoire du chargeur
│   └── Hiscores           table des scores (mémoire du chargeur ↔ JSON)
├── audio/                 lecteur ProTracker (musiques hors émulation)
├── gfx/                   images planaires, palettes Amiga
├── ui/                    écrans (titre, intros, jeu, scores), fenêtres OpenGL et Java2D
└── tools/                 ExtractAssets, RunLevel (diagnostic sans fenêtre)
```

---

## Notes techniques

### Format des disquettes

- Pas d'AmigaDOS : bloc d'amorce DOS, mais le bloc racine contient des données. Chargeur par pistes
  Team 17, **pas de répertoire**.
- Chaque fichier est un bloc **Imploder** d'en-tête `ATN!` (variante Team 17 de `IMP!`), aligné sur un
  secteur. On les retrouve en cherchant les en-têtes dont la somme de contrôle est juste
  (`px.disk.AdfSet`), puis on recommence dans chaque fichier décompressé : 25 fichiers + 21 blocs
  imbriqués.

### Chargeur résident (disquette 1, non compressé)

Le code de `0x3020` à `0x7a0c` de la disquette 1 est chargé tel quel à l'adresse 0 (adresse = position −
`0x3020`). Il contient la **table des fichiers** (`$3496`, 6 octets par entrée : secteur, nombre de
secteurs, 0), un lecteur ProTracker, le décompresseur `ATN!` (`$308a`), la routine de chargement
(`$3520`) et l'enchaînement du jeu :

| Moment | Ce que fait le chargeur | Musique |
|---|---|---|
| démarrage | logo Team 17 chargé en `$400` et exécuté | aucune |
| menu | module et menu chargés, module lancé, menu exécuté (bloc `$3c88` en a0) | « px.bladswede remix! » |
| chargement d'un niveau | programme d'intro du niveau (image dézoomée ligne par ligne, attente du tir, fondu) | « pxloader » |
| meilleurs scores | programme embarqué dans le menu | « 1812sampled » |
| fin | écran « SUCCESS! … Ryxx lies defeated… » | titre |

### Partie complète (`Campaign`, `Stages`)

Le code du chargeur est placé en mémoire basse (0-`$FFFF`), comme sur l'Amiga ; les programmes sont
chargés au-dessus. Ses propres routines préparent la partie : `$efe`/`$f50` initialisent les joueurs
(équipement de départ selon le vaisseau ; joueur 2 absent = vies −1), `$ea4` construit le bloc du niveau
`$3ce0` à partir du bloc du menu `$3c88`. Cette mémoire persiste d'une étape à l'autre.

- Fichiers de chaque étape résolus dans la table du chargeur à partir de ses routines de préparation
  (`$32ea`, `$3394`, `$343e`, `$3516`, `$35c0`, bonus `$3a46`, fin `$366a`). Les exécutables de niveau
  sont **coupés en deux fichiers** ; le niveau 3 en a un troisième, décompressé à la suite.
- Bilan après chaque étape (comme `$3282`) : `d7 = $45` (Échap) = abandon, plus de vies = fin de
  partie. Le bonus reçoit en a1 le bloc `$b14` (score, vies, vaisseau des joueurs) et le rend à la fin.
- Plafonds des améliorations : **table des vaisseaux** du chargeur (3 × 10 octets) — CRUX II
  3/6/3/2/4/7/3/3, HYPERION 5/5/1/2/3/6/2/2, HUNTER MK 7 6/4/1/2/2/5/1/2
  (SPEED/GUNS/BUILD/SIDE/MISSILE/PLASMA/MAGMA/LAZER).
- Meilleurs scores : table du chargeur en `$47ec` (160 octets : 10 × score/vaisseau, puis 10 noms de
  8 caractères). Programme appelé avec a0 = table, a1 = octet clavier `$1187` (code brut de la touche
  enfoncée), d0/d1 = scores, d2/d3 = vaisseaux.

### Émulation (`px.cpu`, `px.game`)

- **Trame** : 140 000 instructions en 16 tranches (son et interruptions audio entre les tranches),
  interruption Copper à la ligne où la liste Copper écrit `INTREQ $8010`, puis VBL. Faisceau vidéo
  déduit du nombre d'instructions.
- **Copper** : il ne compare que les 8 bits bas de la ligne ; une attente sur une ligne passée ne bloque
  pas, et seules les attentes qui suivent `WAIT $FFDF` visent les lignes 256+. Les registres d'affichage
  gardent leur valeur d'une trame à l'autre (le niveau 3 fait trembler l'écran en écrasant une
  instruction de sa liste Copper et compte sur cette persistance).
- **Sprites** : DMA ligne par ligne (mots de contrôle lus en fin de retour vertical, écritures directes
  SPRxPOS/CTL), sprites attachés, priorités BPLCON2.
- **Blitter** : exécuté instantanément ; canaux A-D, décalages, masques, minterms, mode descendant,
  remplissage, et le drapeau **BZERO** (DMACONR bit 13), dont le jeu se sert pour les collisions au
  pixel près (le mode ligne n'est pas utilisé par le jeu).
- **Son** : 4 voies DMA lues dans la RAM émulée, rechargement LC/LEN avec interruption audio, rendu
  44,1 kHz stéréo.
- **Clavier** : codes bruts via le CIA (SDR/ICR), scrutés par le VBL du jeu.

### Niveaux (`LevelData`, pour l'extraction)

- **Tuiles** : planche 320×512, 5 plans, 640 tuiles 16×16.
- **Carte** : bloc **T7MP** embarqué (format de l'éditeur Team 17 : `XBLK`, `YBLK`, `IFFP`,
  `PALA`…`PALD`, `BODY`) ; 10 bits bas = tuile, bits hauts = déclencheurs d'apparition.
- **Sprites** : planches 320×512×5 ; tables d'images (x, y, largeur, hauteur, point chaud) remplies au
  démarrage du niveau.
- **Vaisseaux du joueur** : sprites matériels attachés (16 couleurs), 3 vaisseaux × 5 images 32×22.
- **Bruitages** : entrées de 18 octets (adresse, longueur, volume, période, durée).

## Réécriture en Java (en cours)

Objectif : remplacer le code 68000 émulé par du Java, **à l'identique** (trajectoires, cadences,
collisions, scores), étape par étape. L'émulateur ne servira plus qu'aux tests, comme **oracle**.

Méthode, pour chaque routine du jeu :

1. **Couverture** — `./gradlew coverage -Pstage=0 -Pframes=40000` fait tourner l'étape avec un joueur
   automatique et écrit dans `build/disasm/` le listing du code **réellement exécuté**, avec le nombre
   d'exécutions de chaque instruction, les appelants de chaque routine et les branches jamais prises
   (marquées `·`). Le niveau 1 entier : 6 103 instructions, 217 routines.
2. **Traduction** dans `px.engine`, avec l'arithmétique exacte du 68000 (mots 16 bits, débordements,
   divisions).
Pour les objets, la comparaison se fait **routine par routine** (`RoutineOracle`) : la mémoire du jeu
est gardée dans la même disposition que l'original (`px.engine.Mem`), chaque appel du code d'origine est
rejoué en Java sur le même état, et tout ce que les deux écrivent (mémoire et registres son) doit être
identique.

3. **Test de parité** (`./gradlew test`) : la version Java part de l'état du jeu d'origine
   (`px.oracle.Probe` lit la mémoire émulée), reçoit les mêmes commandes, et doit donner les mêmes valeurs
   à chaque trame.

Organisation d'une trame du niveau 1 : la boucle principale tourne à 25 Hz (une trame sur deux) ;
l'interruption Copper (ligne `$F0`) déplace le vaisseau, fait défiler le décor ; le VBL lit la manette.

| Système | Routines d'origine | Java | Parité |
|---|---|---|---|
| Déplacement du vaisseau (inertie, butées, défilement vertical, tremblement quand il est touché) | `h0_4500`, `h0_4640`, `h0_4a70` | `PlayerMotion` | identique sur 5 700 trames |
| Défilement du décor, lecture de la carte (une case par trame, codes d'apparition), départ du niveau | `h0_5de6`, `h0_5e82`, `h0_603e` | `Scroller` | identique sur 7 700 trames (4 810 cases, 806 codes) |
| Objets du niveau 1 : création, tirs ennemis visés, trajectoires, explosions et capsules de bonus, canonnier, épave, boss ; hasard ; bruitages | 33 routines d'objets (`h0_4e2e`, `h0_5658`, `h0_365c`, `h0_2514`…) | `l1.Level1` sur `Mem` | 76 699 appels identiques, octet pour octet (niveau complet) |
| Colonnes de carte (cases recopiées dans les écrans), répartiteur des 64 codes d'apparition, initialisation des ennemis, fin de niveau, voix digitalisées, éclair de couleurs | `h0_5e82`, `h0_60d6`, `h0_2244`, `h0_15362`… | `l1.Level1` | 30 771 appels identiques (niveau complet) |
| Trame complète : objets, défilement, manette, vaisseau, collisions, armes (canons, tirs latéraux, PLASMA chargé, rayon, missiles, lasers), améliorations, score, barre d'état, affichage des objets au blitter, musique, bruitages, voix, clavier, fondus, fin de niveau | les 39 routines de la boucle principale, du Copper et du VBL | `l1.Level1`, `Blitter` | identiques, blits compris, sur 5 parties complètes (3 vaisseaux, toutes les améliorations, tir manuel) |
| Niveau 1 entier : démarrage (paramètres du chargeur, tables des bobs, étoiles, attentes du faisceau), interruptions Copper/VBL/audio, mort et reprise, pause (interruptions masquées puis servies), touches A/S/TAB/F1/F10/HELP, fin de niveau, sortie vers le chargeur | `h0_0`…`h0_94`, `h0_904`, `h0_1d9e`, `h0_ae8a`, `h2_162`, `h0_20e2` | `l1.Level1Runner` | 100 % des trames en Java, état identique au 68000 à chaque attente de VBL (6 parties complètes : 3 vaisseaux, touches, option arcade ; 64 000 trames) |

### Niveau 2 : portage depuis le niveau 1

Le niveau 2 est un autre exécutable, mais 99 de ses 238 routines sont celles du niveau 1 aux adresses
près, et ses variables sont déplacées par blocs. `tools/portage/regen.sh` engendre donc
`px.engine.l2.Level2` à partir de `Level1` :

1. `match.py` apparie les routines identiques ; `align.py` aligne les deux listings complets et déduit,
   par vote sur les instructions exécutées, l'adresse au niveau 2 de chaque variable du niveau 1 ;
2. `port.py` réécrit les adresses de `Level1` (expressions `hN + 0x…`, constantes, tableaux, arguments
   des méthodes qui prennent une adresse, étiquettes des répartiteurs). Une adresse sans équivalent
   devient `unmapped(…)`, qui lève `Untranslated` ;
3. `port_fixes.py` applique les différences propres au niveau 2, trouvées par `cmp.py` (routine du
   niveau 2 contre celle du niveau 1) : lasers et tirs arrêtés par le décor, carte des collisions,
   effets de musique, routines de coup, une capsule à la fois, démarrage et reprise…
4. les ennemis du niveau 2 (codes d'apparition, serpent, grue, boss en trois parties…) sont traduits
   à la main dans `tools/portage/niveau2/*.java`, insérés dans la classe avec leurs cas d'aiguillage
   (`//@objet`, `//@init`, `//@coup`, `//@apparition`).

`px.engine.l2.FrameParityTest` compare chaque routine au 68000 sur tout le niveau, avec ou sans morts
(`-Dpx.mortel=true`) ; `px.engine.l2.RunnerTest` joue le niveau entier en Java à côté du 68000 (vaisseau
invincible) : identique du démarrage à la sortie, 100 % des trames en Java. En jeu :
`gradle run -Ppx.stage=2` (`px.engine.LevelRunner`, commun aux niveaux traduits).

### Niveaux 3, 4 et 5

Même méthode, chaque niveau engendré depuis le précédent (`regen3.sh`, `regen4.sh`, `regen5.sh`), avec
ses différences dans `port_fixes_l3.py`… et ses ennemis dans `tools/portage/niveau3/`… :

- niveau 3 : tremblement de l'écran, machine et ses maillons, missiles qui tombent, boss ;
- niveau 4 : l'eau (ligne de surface, vague, gerbe, montée, filtre audio et vitesse réduite sous
  l'eau, couleurs sous l'eau), missiles à tête chercheuse, boss à prendre entre ses bras ;
- niveau 5 : objets rattachés, bandes de la liste Copper, lasers latéraux propres au niveau, boss.

Pour chacun, `FrameParityTest` (routine par routine) et `RunnerTest` (niveau entier, état comparé à
chaque attente de VBL, sortie comprise) passent pour les trois vaisseaux : les cinq niveaux sont joués
par le moteur Java, sans 68000, du démarrage à la sortie.

Limite connue : après une mort, la reprise dure en Java un nombre fixe de trames ; sur le 68000 elle
finit plus ou moins tôt dans la trame selon la charge des interruptions, et le défilement peut repartir
avec une trame de décalage.

### Bonus

Le bonus (le même programme entre les niveaux 2-3, 3-4 et 4-5) est un tout autre programme, traduit à la
main dans `px.engine.bonus.Bonus` : tunnel qui défile en profondeur (12 bandes, listes Copper recopiées
au blitter), objets à ramasser (6 donnent une vie), accélération au tir, collisions matérielles
sprites/décor, musique et bruitages propres, fondus, deux joueurs l'un après l'autre.

Le programme d'origine est calé sur le faisceau (ligne 255, puis 304) et non sur la VBL. Pendant le bonus,
le faisceau de l'émulateur repart donc de la ligne 0 à chaque VBL, comme sur le matériel ; sinon la VBL
glissait d'une trame à l'autre de la durée de son interruption. `px.engine.bonus.BonusRunner` fait
tourner la traduction sur la même couche matérielle. Les routines longues sur le 68000 (décompression du
tunnel, précalcul de 384 pas) y laissent passer le même nombre de VBL.

`px.engine.bonus.RunnerTest` joue le bonus des deux côtés avec les mêmes commandes et compare **toute** la
mémoire du programme (512 Ko : variables, listes Copper, écrans) à chaque attente du faisceau :
identique pour les trois vaisseaux, à deux joueurs, avec abandon (Échap) et avec la vie gagnée. L'émulateur
ne calcule pas encore les collisions matérielles (`CLXDAT` lu à 0) : le vaisseau n'y est jamais
touché, et la branche traduite des chocs n'est donc pas comparée.

## Données du jeu et mentions

*Project X* est © 1992-1993 **Team 17 Software**. Ce dépôt ne contient **aucune** donnée du jeu
(graphismes, sons, code d'origine) : uniquement du code Java original qui lit les disquettes que
l'utilisateur fournit ou télécharge depuis Dream17, le site d'archives consacré aux jeux Team 17. Les
captures de `docs/screenshots` sont des images du jeu, montrées à titre d'illustration.

Projet personnel, sans lien avec Team 17. Le lecteur de modules ProTracker vient de banshee-java.
