# Project X — Special Edition '93, en Java

*[English version](README.md)*

<p align="center">
  <img src="docs/screenshots/05-niveau2.png" width="640" alt="Niveau 2 : montagnes enneigées">
</p>

Le shoot'em up **Project X** (Team 17, Amiga, 1993) en Java, pour **PC et Android**, **à partir des disquettes
d'origine**. Le dépôt ne contient aucune donnée du jeu : au premier lancement, le programme demande
les **images des disquettes d'origine (ADF)** ou propose de **les télécharger depuis
[Dream17](https://dream17.abime.net/)**, qui diffuse les jeux Amiga de Team17 avec leur accord, puis tout est lu et décodé au démarrage.

Tout le jeu est en Java, sans émulateur de processeur : logo Team 17, titre et menu, intros animées, les
5 niveaux, les 3 bonus, l'écran de fin et le tableau des meilleurs scores sont la traduction, routine par
routine, des programmes de 1993, vérifiée contre l'original. Le Copper, le blitter, les sprites et la puce
son de l'Amiga, que ces programmes pilotent, sont reproduits en Java eux aussi.

> **Étape suivante** : remplacer aussi cette couche graphique et sonore par un rendu moderne, qui
> consommera les assets extraits (PNG, JSON, WAV, MOD).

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
- [Traduction en Java](#traduction-en-java)
- [Mentions légales et données du jeu](#mentions-légales-et-données-du-jeu)

---

## Captures

Images rendues par le programme, à la résolution Amiga doublée.

| | |
|:---:|:---:|
| ![Logo Team 17](docs/screenshots/01-team17.png) | ![Écran titre](docs/screenshots/02-titre.png) |
| Logo Team 17 | Écran titre et menu |
| ![Intro du niveau 3](docs/screenshots/03-intro-niveau3.png) | ![Niveau 1](docs/screenshots/04-niveau1.png) |
| Intro animée d'un niveau | Niveau 1 : l'espace |
| ![Niveau 2](docs/screenshots/05-niveau2.png) | ![Niveau 3, boss](docs/screenshots/06-niveau3-boss.png) |
| Niveau 2 : la planète glacée | Niveau 3 : la lave et son boss |
| ![Niveau 4](docs/screenshots/07-niveau4.png) | ![Niveau 5](docs/screenshots/08-niveau5.png) |
| Niveau 4 : sous la mer | Niveau 5 : la base biomécanique |
| ![Bonus](docs/screenshots/09-bonus.png) | ![Meilleurs scores](docs/screenshots/10-scores.png) |
| Niveau bonus | Tableau des meilleurs scores |
| ![Fin](docs/screenshots/11-fin.png) | ![Android](docs/screenshots/12-android.png) |
| Écran de fin | Version Android, commandes tactiles |

## Démarrage rapide

### Windows

Télécharger `ProjectX-<version>-windows.zip` dans les
[Releases](https://github.com/guillaumemonet/projectx-se-java/releases), le décompresser et lancer
**`ProjectX.exe`**. Java est inclus, rien à installer.

Sur un portable à deux cartes graphiques, ajouter `ProjectX.exe` dans Paramètres Windows → Système →
Affichage → Graphiques → « Hautes performances » (le jeu le signale au démarrage s'il tourne sur la
puce intégrée).

### Android

Télécharger `ProjectX-<version>-android.apk` dans les
[Releases](https://github.com/guillaumemonet/projectx-se-java/releases) et l'ouvrir sur le téléphone (Android 8
ou plus récent ; autoriser l'installation depuis cette source). Voir
[Commandes sur Android](#commandes-sur-android).

### Depuis les sources (PC)

Prérequis : **Java 21** (JDK). Gradle n'est pas nécessaire, le wrapper est fourni.

```bash
git clone https://github.com/guillaumemonet/projectx-se-java.git
cd projectx-se-java
./gradlew run          # Windows : gradlew.bat run
```

### Les disquettes

Au lancement, le logo d'Eloane Studio s'affiche pendant la recherche des disquettes (écran de démarrage commun
d'[amiga-port-kit](https://github.com/guillaumemonet/amiga-port-kit)). Si elles manquent, un écran propose :

- **Télécharger** : l'archive <https://dream17.abime.net/download.php?id=16> (2,3 Mo) de Dream17, qui diffuse
  le catalogue Amiga de Team17 avec l'accord de Martyn Brown, cofondateur de Team17, pour un usage non
  commercial. Rien n'est téléchargé sans votre clic ;
- **Importer des fichiers…** : choisir les 3 fichiers `.adf` (ou `.adz`, `.zip`), ou les déposer sur la
  fenêtre. Ils sont copiés dans `~/.projectx/adf` ;
- **Ouvrir le dossier**, **Réessayer**, **Quitter**.

Les disquettes sont reconnues par leur empreinte SHA-256, quel que soit leur nom (voir `config_adf.json`).
Les lancements suivants se font sans question ni réseau. On peut aussi garder les ADF ailleurs et lancer avec
`-Ppx.adf=<dossier>`.

| Disquette | SHA-256 |
|---|---|
| `…[cr Ministry](Disk 1 of 3).adf` | `7b9ba53335d5c816e5aa9a7ce3443e579b5008817c004dafe84dcc3e96dbabc8` |
| `…[cr Ministry][t +15 Anthrox](Disk 2 of 3).adf` | `5e7953181e23c0a49c398a6cca6f176d5116a6204e6d041e03f510ac9a4b854b` |
| `…[cr Ministry][t +15 Anthrox](Disk 3 of 3).adf` | `c1801bb1e4ef4d857b1fbfdc45a69e61af0d22f6a1b6092dba9e0af7d828a433` |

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

### Commandes sur Android

- **Manette** à gauche : poser le pouce n'importe où dans la moitié gauche ; 8 directions.
- **TIR** ; **ACTIVER** (l'amélioration désignée) ; **BARRE**, **PAUSE**, **ÉCHAP** comme au clavier.
- **Retour** : abandonne la partie ; au menu, quitte le jeu.
- Saisie du nom : des touches de lettres et de chiffres remplacent la manette.
- Manette de jeu ou clavier branchés : croix ou stick, A = tir, B ou X = activer, Y = barre, Start = pause,
  Select = Échap.

Le jeu se met en pause quand on quitte l'application. Scores et disquettes restent dans les données de
l'application : la désinstaller les efface.

## Ce qui fonctionne

- **Démarrage** : logo Team 17 (hires entrelacé), puis le titre d'origine sur
  la musique « px.bladswede remix! » : arrivée des lettres « PROJECT X », générique qui défile (tir
  pour passer).
- **Menu** (appelé comme l'original, avec le bloc `$3c88` du chargeur) : 1 ou 2 joueurs, niveau
  de départ (1-3, avec le bonus d'armes du chargeur), options (fenêtre de choix du vaisseau avec son
  image et ses caractéristiques, mode arcade, tir automatique, LOAD / SAVE HISCORE sur le fichier des
  scores) ; tableau des scores quand on attend. Les choix sont gardés d'une partie à l'autre.
- **Partie complète**, enchaînée comme le chargeur d'origine : niveau 1, niveau 2, bonus, niveau 3,
  bonus, niveau 4, bonus, niveau 5, fin. Chaque niveau commence par son intro animée (musique
  « pxloader »). Scores, vies et armes passent d'une étape à l'autre.
- **Jeu** : celui de 1993, traduit à l'identique : ennemis, boss, armes, plafonds d'améliorations par vaisseau,
  collisions au pixel près, son et musiques des niveaux.
- **Fin de partie** : saisie du nom comme dans l'original, table enregistrée.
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

**Android.** Même image, affichée par OpenGL ES en plein écran, à 50 trames/s à l'horloge.

## Meilleurs scores

Le tableau est celui du jeu : la traduction du programme d'origine (embarqué dans l'exécutable du menu),
appelée comme le menu le faisait, avec la table des scores du chargeur.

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

Trois dossiers de sources :

- `src/main/java` : le jeu, sans rien de propre à une plateforme, partagé tel quel ;
- `src/desktop/java` : le PC (`Main`, fenêtres OpenGL et Java2D, son JavaSound, démarrage par le lanceur commun, extraction) ;
- `android/` : l'application Android, un projet Gradle à part qui compile `src/main/java` avec sa fenêtre
  (`GameView`), son son (`TrackOut`), ses commandes (`TouchControls`) et son activité de jeu (`MainActivity`, lancée par `PortLauncherActivity` du kit).

```
src/main/java/px/
├── disk/                  lecture des disquettes
│   ├── AdfDir             dossier des disquettes par défaut (~/.projectx/adf)
│   ├── AdfSet             les 3 ADF, recherche des fichiers compressés (sans répertoire)
│   ├── Imploder           décompression ATN! / IMP!
│   └── HunkExe            exécutables AmigaDOS (hunks, relocations, fichiers coupés en deux)
├── data/
│   ├── ProjectXData       identification des fichiers par leur contenu, table du chargeur
│   └── LevelData          tuiles, cartes, palettes, sprites, sons d'un niveau (extraction)
├── engine/                le jeu, traduit des programmes d'origine
│   ├── l1 … l5/LevelN     les niveaux ; LevelRunner les fait tourner (trames, interruptions)
│   ├── bonus/             le bonus et son moteur
│   ├── front/             logo, menu, intros, meilleurs scores, fin, et leur moteur
│   └── Mem                la mémoire du jeu, disposée comme l'original
├── game/                  la machine et la partie
│   ├── Machine            un programme chargé : mémoire, puces, paramètres et résultats
│   ├── AmigaBus           RAM 2 Mo, registres des puces, CIA (clavier, tir)
│   ├── AmigaDisplay       Copper, plans (lowres/hires/entrelacé, double playfield, EHB), sprites
│   ├── Blitter            canaux A-D, décalages, masques, minterms, remplissage, BZERO
│   ├── Paula              4 voies audio DMA, interruptions audio, filtre « LED » (sous l'eau au niveau 4)
│   ├── Campaign           enchaînement des étapes avec la mémoire du chargeur
│   ├── LoaderRoutines     routines du chargeur : joueurs, équipement, bloc du niveau
│   └── Hiscores           table des scores (mémoire du chargeur ↔ JSON)
├── audio/                 lecteur ProTracker (musiques des écrans), sortie son à fournir par la plateforme
├── gfx/                   images planaires, palettes Amiga
└── ui/                    écrans (logo, menu, intros, jeu, scores), touches, cadence
```

---

### Compiler la version Android

Il faut le SDK Android (plateforme 36), indiqué par `ANDROID_HOME` ou par `sdk.dir` dans
`android/local.properties`.

```bash
./gradlew -p android assembleDebug      # → android/build/outputs/apk/debug
./gradlew -p android assembleRelease    # → android/build/outputs/apk/release
```

La version publiée est signée : `android/keystore.properties` (`storeFile`, `storePassword`, `keyAlias`,
`keyPassword`), jamais dans le dépôt. Sans ce fichier, l'APK de version n'est pas signé.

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

### Puces de l'Amiga (`px.game`)

- **Trame** : 16 tranches (son et interruptions audio entre les tranches), interruption Copper à la ligne
  où la liste Copper écrit `INTREQ $8010`, puis VBL. Les attentes du faisceau rendent la main au moteur, qui
  reprend le programme à la ligne voulue.
- **Copper** : il ne compare que les 8 bits bas de la ligne ; une attente sur une ligne passée ne bloque
  pas, et seules les attentes qui suivent `WAIT $FFDF` visent les lignes 256+. Les registres d'affichage
  gardent leur valeur d'une trame à l'autre (le niveau 3 fait trembler l'écran en écrasant une
  instruction de sa liste Copper et compte sur cette persistance).
- **Sprites** : DMA ligne par ligne (mots de contrôle lus en fin de retour vertical, écritures directes
  SPRxPOS/CTL), sprites attachés, priorités BPLCON2.
- **Blitter** : exécuté instantanément ; canaux A-D, décalages, masques, minterms, mode descendant,
  remplissage, et le drapeau **BZERO** (DMACONR bit 13), dont le jeu se sert pour les collisions au
  pixel près (le mode ligne n'est pas utilisé par le jeu).
- **Son** : 4 voies DMA lues dans la RAM, rechargement LC/LEN avec interruption audio, rendu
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

## Traduction en Java

Chaque programme du jeu a été traduit du 68000 vers Java **à l'identique** (trajectoires, cadences,
collisions, scores), avec l'arithmétique d'origine (mots de 16 bits, débordements, divisions). La mémoire
garde la disposition de l'original (`px.engine.Mem`) ; les noms `hN_xxxx` des commentaires sont les adresses
d'origine (hunk N, décalage xxxx). Les exécutables des disquettes sont toujours chargés en mémoire, mais
pour leurs données (tables, graphismes, sons) : leur code n'est pas exécuté.

Organisation d'une trame d'un niveau : la boucle principale tourne à 25 Hz (une trame sur deux) ;
l'interruption Copper (ligne `$F0`) déplace le vaisseau et fait défiler le décor ; le VBL lit la manette.

- **Niveau 1** : traduit à la main.
- **Niveaux 2 à 5** : chacun engendré depuis le précédent (les routines communes, aux adresses près), puis
  complété : ennemis, boss, eau du niveau 4, objets rattachés du niveau 5…
- **Bonus** : un tout autre programme, calé sur le faisceau (lignes 255 et 304) et non sur la VBL : tunnel
  qui défile en profondeur, objets à ramasser (6 donnent une vie), deux joueurs l'un après l'autre.
- **Logo, intros, menu, meilleurs scores, fin** : calés sur le faisceau eux aussi.

### Tests de référence

Le projet a longtemps embarqué un interpréteur 68000 qui faisait tourner les programmes d'origine à côté de
leur traduction. Il a été retiré une fois tout traduit (dernier commit avec lui : `41efcdf`). Avant cela, il a
servi à relever les **traces de référence** de `src/test/resources/reference` : pour chaque scénario
(commandes fixées trame par trame), la graine du hasard, la trame de sortie et des sommes de contrôle de la
mémoire du jeu toutes les 50 trames ; aucune donnée du jeu.

`./gradlew test` rejoue ces scénarios (`px.reference`) et doit retrouver les mêmes sommes :

| Programme | Scénarios | Comparé |
|---|---|---|
| Niveaux 1 à 5 | partie complète avec 3 vaisseaux, touches, arcade, jeu au hasard, démo | défilement, vaisseau, score, objets, à chaque attente de VBL |
| Bonus | 3 vaisseaux, deux joueurs, abandon, vie gagnée | toute la mémoire du programme (512 Ko) |
| Logo, intros, menu, scores, fin | 24 scripts de commandes | toute la mémoire et les registres des puces, à chaque trame |
| Routines du chargeur | 8 choix du menu | toute la mémoire basse |

Des parties jouées au hasard jusqu'au bout vérifient aussi que le moteur ne tombe jamais sur une branche
non traduite. Ces tests ont besoin des disquettes ; sans elles, ils sont ignorés.

### Différences connues avec l'original

- Niveaux 2 à 5 : après une mort, la reprise dure un nombre fixe de trames ; sur l'Amiga elle finit plus ou
  moins tôt selon la charge, et le défilement peut repartir avec une trame de décalage. Les traces de ces
  niveaux s'arrêtent donc à la première reprise.
- Démos des niveaux 2, 4 et 5 : l'original se perd dans le chargeur (niveaux 2 et 4) ou attend sans fin au « GET
  READY » (niveau 5) ; ici la démo continue ou revient au titre.
- Bonus : les collisions matérielles sprites/décor (`CLXDAT`) ne sont pas calculées ; le vaisseau n'y est
  jamais touché.

## Mentions légales et données du jeu

### Implémentation indépendante du moteur

Ce projet est une réimplémentation indépendante du moteur de *Project X*, conçue pour reproduire le comportement du jeu d'origine sur les plateformes modernes.

Le moteur a été développé par analyse technique, rétro-ingénierie (désassemblage des programmes 68000 d'origine, traduits en Java routine par routine) et tests de compatibilité. Il n'inclut ni ne redistribue le code source propriétaire ni les exécutables du jeu d'origine.

### Fichiers du jeu d'origine

Ce projet nécessite des fichiers du jeu d'origine, les trois images de disquettes Amiga (ADF), pour fonctionner.

**Les fichiers du jeu d'origine ne sont pas inclus dans ce projet.**

Chaque utilisateur doit se procurer et fournir ses propres fichiers de jeu auprès d'une source légalement autorisée. Avant de télécharger ou d'utiliser ce moteur, l'utilisateur doit confirmer qu'il possède une copie du jeu d'origine obtenue légalement.

Au premier lancement, le jeu demande à l'utilisateur ses propres images de disquettes, ou propose de les télécharger depuis [Dream17](https://dream17.abime.net/), qui diffuse les jeux Amiga classiques de Team17 à des fins de préservation non commerciale avec l'accord de Team17 ; rien n'est téléchargé sans son accord. Ni le dépôt, ni le paquet PC, ni l'APK ne contiennent de données du jeu. Les captures d'écran de ce README servent seulement à illustrer le projet.

Eloane Studio n'héberge, ne distribue ni ne fournit de copies non autorisées de données de jeu protégées par le droit d'auteur.

### Droits d'auteur et marques

Les noms, marques, graphismes, musiques et autres éléments propriétaires de *Project X* restent la propriété de leurs titulaires respectifs (Team17).

Ce projet est une implémentation indépendante et non officielle ; il n'est ni affilié, ni approuvé, ni soutenu par les développeurs ou les éditeurs du jeu d'origine.

Ce projet est strictement non commercial. Si un ayant droit souhaite son retrait, il suffit d'ouvrir une *issue* ou de contacter l'auteur.

### Préservation

Ce projet a pour but de préserver le comportement technique et l'expérience de jeu des jeux vidéo classiques, tout en les rendant accessibles sur les systèmes modernes.

Le moteur est fourni à des fins de compatibilité, de préservation et d'éducation.

### Crédits

Jeu d'origine : **Team17** (1992-1993). Version Java : **Guillaume Monet** (guillaume.monet@free.fr), [Eloane Studio](https://studio.eloane.fr/). Écran de démarrage, lecture et téléchargement des disquettes : [amiga-port-kit](https://github.com/guillaumemonet/amiga-port-kit). Le lecteur de modules ProTracker vient de banshee-java, du même auteur.

### Soutenir le studio

Ce portage est gratuit et ne sera jamais monétisé. Pour soutenir le studio, de façon entièrement facultative : [studio.eloane.fr](https://studio.eloane.fr/).
