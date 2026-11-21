# Project X (Team 17, 1993) — remake Java

Tout est lu **au démarrage dans les 3 ADF d'origine** (Special Edition '93) : aucun asset du jeu n'est
dans ce dépôt.

**Premier lancement :** si le dossier des disquettes (`~/.projectx/adf`) ne contient aucune ADF, le
programme télécharge l'archive des disquettes depuis Dream17
(<https://dream17.abime.net/download.php?id=16>), vérifie chaque disquette par son empreinte SHA-1 et
l'enregistre dans ce dossier. Les lancements suivants se font sans réseau.

```
gradle run                      # ADF lues dans ~/.projectx/adf (téléchargées si absentes)
gradle run -Ppx.adf=D:/adf      # autre dossier
gradle run -Ppx.skipIntro       # directement à l'écran titre
gradle run -Ppx.invincible      # joueur invincible (drapeau d'invincibilité du jeu lui-même)
gradle run -Ppx.stage=3         # départ direct à une étape : 1-5, b1-b3 (bonus), fin
gradle run -Ppx.plasma          # PLASMA au maximum du vaisseau, arme active (aussi depuis le menu)
gradle run -Ppx.stage=4 -Ppx.craft=2 -Ppx.players=2 -Ppx.plasma -Ppx.invincible
gradle run -Ppx.sync=50         # 50 Hz stricts, sans calage sur le rafraîchissement de l'écran
gradle run -Ppx.java2d          # ancienne fenêtre Java2D (sans OpenGL)
gradle extractAssets            # tout ce qui est lisible → build/assets (PNG, .mod, cartes, fichiers bruts)
```

(`./gradlew` à la place de `gradle` si Gradle n'est pas installé.)

Java 21 ; LWJGL 3 (GLFW + OpenGL) pour la fenêtre, téléchargé par Gradle. Le lecteur MOD vient de
banshee-java.

## Commandes en jeu

| Touche | Action |
|---|---|
| Flèches | déplacer le vaisseau |
| Ctrl ou X | tir |
| Espace | activer l'amélioration sélectionnée |
| S | afficher / cacher la barre des améliorations |
| P | pause |
| Échap | abandonner l'étape |
| F11 / Alt+Entrée | plein écran |
| F12 | capture dans `screenshots/` |

## Format des disquettes

- Pas d'AmigaDOS : bloc d'amorce DOS, mais le bloc racine contient des données. Chargeur par pistes Team 17,
  **pas de répertoire**.
- Chaque fichier est un bloc **Imploder** d'en-tête `ATN!` (variante Team 17 de `IMP!`), aligné sur un secteur.
  On les retrouve en cherchant les en-têtes dont la somme de contrôle est juste (`px.disk.AdfSet`),
  puis on recommence dans chaque fichier décompressé : 25 fichiers + 21 blocs imbriqués.
- Les exécutables ont un seul hunk : adresse dans le hunk + `0x20` = position dans le fichier.

## Chargeur résident (disquette 1, non compressé)

Le code de `0x3020` à `0x7a0c` de la disquette 1 est chargé tel quel à l'adresse 0 (adresse = position − `0x3020`).
Il contient la **table des fichiers** (`0x64b6`, 6 octets par entrée : secteur, nombre de secteurs, 0 ; 23 entrées
pour les 3 disquettes), un lecteur ProTracker, le décompresseur `ATN!` (`$308a`) et l'enchaînement du jeu :

| Moment | Ce que fait le chargeur | Musique |
|---|---|---|
| démarrage | entrée 9 (logo Team 17) chargée en `$400` et exécutée | **aucune** |
| avant le menu | entrées 2 (module) et 1 (menu) chargées, module lancé, menu exécuté | « px.bladswede remix! » |
| chargement d'un niveau | module embarqué en `$49ec` (= `0x7a0c`) joué ; le **programme** d'intro du niveau décompresse son image à l'écran avec un zoom vertical animé (liste Copper ligne par ligne) ; après le chargement, attente du tir puis fondu de palette (`$4804/$48fc`) | « pxloader » |
| meilleur score (dans le menu) | `mt_init` du menu sur son module embarqué | « 1812sampled » |

L'entrée 3 (`0x43000`, 126 secteurs) est une copie **non compressée** de « 1812sampled ».

Autres programmes animés, exécutés tels quels dans l'émulateur par le remake (`ProgramScreen`) :
le **logo Team 17** (`d1_0ba800`, hires entrelacé, fondus) au démarrage ; `d1_00de00_4976c` (embarqué dans le
menu) = **tableau animé des meilleurs scores** en double playfield (paysage de montagnes, lignes qui tombent,
éclairs), lancé par le menu après 1 000 trames (20 s) d'inactivité, avec les registres du bloc du chargeur
(`$168` = 1 pour les prendre en compte ; d0/d1 = score à inscrire, 0 = simple affichage) ; `d1_0b7c00` est l'écran de **fin** (« SUCCESS! … Ryxx lies defeated… »).
Le remake fait tourner le programme d'intro de niveau dans l'émulateur (`LevelIntroScreen`).

## Fichiers identifiés

| Fichier | Contenu |
|---|---|
| `d1_007a0c` | module « pxloader » (chargeur) |
| `d1_00de00` | menu : image titre 640×256×4 (source blitter `$2db68`), palettes `$4e1a` (4×16), police 16×16 (42 car., 4 plans, 84 o/ligne), textes `dc.w x,y` + lignes, module « 1812sampled » |
| `d1_00de00_4976c` | exécutable imbriqué (écran double playfield 6 plans — choix du vaisseau ?) |
| `d1_02ba00` | module du titre « px.bladswede remix! » |
| `d1_0ba800` | logo Team 17 : 640×512 entrelacé, 4 plans hires, palette juste après les plans |
| `d1_052c00`, `d1_0b0800`, `d2_064c00`, `d3_02ac00`, `d3_087000` | écrans d'intro des niveaux 1-5 : 320×256, 6 plans EHB en `0x12cf6`, palette pointée par le `move.l` en `0x30` (table commune de 5 palettes) |
| `d1_058400` + `d1_099000`, `d2_003000` + `d2_047a00`, … | exécutables des niveaux, **coupés en deux fichiers** (hunks 0-1 puis hunks 2-3, le second commence par `HUNK_DATA`). Voir « Niveaux » ci-dessous |
| `d2_08f200` | tuiles du niveau 3 (chemin d'origine `sdiff:l3bm-iff`) + échantillons |
| `d3_003000` | niveau bonus (tunnel) ; 4 cartes **T7MP** imbriquées (1000×20 tuiles, chunks `XBLK YBLK IFFP PALA… BODY`) |
| `d1_00b672`, `d1_00c358`, `d1_0b7c00` | petits exécutables (chargement, changement de disquette « INSERT … », écran 4 plans) |

## Niveaux (`px.data.LevelData`, vérifié sur le niveau 1 ; 2 et 4 se décodent aussi)

- **Tuiles** : planche 320×512, 5 plans consécutifs, 640 tuiles 16×16. Base relue dans le code :
  `move.l #base,d2 / move.l #20,d1` (table de 640 adresses `base + 2·col + 640·rangée`). Niveau 1 : `0x294b8`.
- **Carte** : bloc **T7MP** embarqué (format de l'éditeur Team 17) : `XBLK`=700, `YBLK`=20, `IFFP` (fichier
  d'origine `DH0:SD/IFF/L1BM-IFF`), `PALA`…`PALD`, `BODY` = 700×20 mots. 10 bits bas = tuile, bits hauts =
  attributs (collisions ? à confirmer).
- **Palette** : `PALA` = 64 octets de nom puis 32 couleurs ; le jeu en garde une copie (couleur 7 différente),
  prise en priorité. Couleurs 0-7 : tirs/sprites, 8-31 : décor.
- **Sprites** : 2 blocs Imploder imbriqués de 102 400 o = 320×512×5 plans (ennemis ; boss).
- **Tirs + textes** (« GET READY », « GAME OVER »…) 320×144×3 plans et **explosions** 320×64×5 plans, dans le
  hunk 2 : `lea src,a0 / lea masque,a1 / move.l #plans,d0 / move.l #320,d1 / move.l #hauteur,d2`.
- **Bruitages** : entrées de 18 octets `dc.l sample / dc.w longueur(mots), volume, période / dc.l durée / dc.l 0` ;
  les faux positifs du balayage sont écartés par un test « est-ce du son » (39 sons au niveau 1).
- **Tables d'images** (`LevelData.frameSets`) : au démarrage le jeu remplit ses descripteurs (50 o, vides dans le
  fichier) par `lea liste,a0 / lea source,a1 / lea gfx,a2 / lea masque,a3 / move.l #40,d0 / move.l #taille_plan,d1 / bsr`.
  `source` = 6 mots par image : **x, y, largeur, hauteur, point chaud x, point chaud y** ; `liste` = 8 o par image,
  terminée par une valeur négative. Niveau 1 : 133 images (sprites et boss, même tampon BSS `$6c22`), 96 (tirs/textes),
  16 (explosions).
- **Animations** : listes de 8 o `dc.l descripteur / dc.w ? / dc.w durée`, valeur négative = reboucle ; un objet
  pointe sa liste en `$2a(a0)` et son compteur de trames en `$1c`.
- **Vaisseaux du joueur** : **sprites matériels attachés** (16 couleurs = palette 16-31), `lea table,a0 / … /
  move.l #$1b8,d1 / mulu #$6e0,d0`. 3 vaisseaux × 5 images 32×22 ; une image = 2 moitiés de 16 px de `$b0` o
  (22 lignes plans 0-1, puis 22 lignes plans 2-3). Image 0 à plat, 1-2 et 3-4 inclinaisons.
- Hunk 0 `$17f76…$18162` : 8 blocs de 64 o d'autres sprites matériels (à identifier).

## Partie complète (`px.game.Campaign`, `px.ui.Stages`)

Le **code du chargeur résident** est placé en mémoire basse (0-$FFFF), comme sur l'Amiga ; les programmes sont
chargés au-dessus. Ses propres routines préparent la partie : `$efe`/`$f50` initialisent les joueurs (équipement
de départ selon le vaisseau ; joueur 2 absent = vies −1), `$ea4` construit le bloc du niveau `$3ce0` à partir du
bloc du menu `$3c88` (joueurs, vaisseaux, niveau de départ). Cette mémoire persiste d'une étape à l'autre
(scores, vies, armes). Les fichiers de chaque étape sont résolus dans la **table du chargeur** (routines de
préparation `$32ea`, `$3394`, `$343e`, `$3516`, `$35c0`, bonus `$3a46`, fin `$366a`) ; le niveau 3 a un 4e fichier
(`d2_08f200`) décompressé à la suite de son exécutable. Séquence : niveaux 1, 2, bonus, 3, bonus, 4, bonus, 5,
fin ; bilan après chaque étape comme `$3282` (Échap = abandon, plus de vies = fin de partie). Le bonus (tunnel)
reçoit en a1 le bloc `$b14` (score, vies, vaisseau des joueurs) et le rend à la fin.

Le crack (intro « Ministry », trainer « Anthrox ») présent sur les disquettes est ignoré.

## Logique de jeu : le code d'origine, émulé (`px.cpu`, `px.game`)

Les ennemis ont chacun leur comportement écrit en 68000 : plutôt que de les réécrire, le niveau tourne
dans un **interpréteur 68000** (`M68000`) sur une RAM simulée (`AmigaBus` : 2 Mo, faisceau vidéo
compté en instructions, blitter toujours libre, joystick port 2 et tir depuis le clavier). Chaque trame :
140 000 instructions du fil principal, interruption Copper (bit 4) puis VBL (bit 5) sur le vecteur $6C.
Le **blitter** est émulé (`Blitter` : canaux A-D, décalages, masques, minterms, mode descendant, remplissage ;
pas le mode ligne), donc le jeu dessine lui-même ses bobs et son HUD. L'**écran** est reconstruit comme sur
l'Amiga (`AmigaDisplay`) : la liste Copper est interprétée ligne par ligne (palette, BPLCON0/1, pointeurs et
modulos des plans, sprites matériels, y compris les écritures directes SPRxPOS/CTL) sur 320×281 lignes PAL.
Attention au Copper : il ne compare que les 8 bits bas de la ligne ; une attente sur une ligne passée ne
bloque pas, et seules les attentes qui suivent `WAIT $FFDF` visent les lignes 256+.

Écran du niveau 1 : décor 5 plans ; bande de score en haut (lignes $29-$32, 6e plan en Extra Half-Brite,
texte composé par le processeur en `h2+$12ac` puis copié au blitter) ; barre des améliorations en bas
(lignes $123-$128, 4 plans) ; les sprites sont éteints au-dessus de la barre.

- **Lancement** (`OriginalLevel.newGame`) : le menu lance un niveau avec `a0` = bloc de paramètres
  (`+0`/`+4` structures joueur 1/2 de 512 o, `+8` mode, `+$C` démo, `+$18` facile, …), mémorisé en `$270`.
  On remplit les structures avec la routine d'initialisation du jeu (dont l'immédiat `move.l #0,$84(a0)`
  = vaisseau) et on construit le bloc. Le mot `$ce` doit rester à 1 (sinon appel d'`exec.library`).
- **Apparitions** : la carte les déclenche. Quand une colonne entre (une case par trame), `mot >> 10`
  indexe une table de `bra` (`$60d6`) ; chaque gestionnaire appelle `lea définition,a0 / move.w x,d0 /
  move.w y,d1 / bsr créer` (`$4e2e`), avec un plafond d'ennemis actifs (`$4fe4`), des vagues et des listes
  tournantes. Définition ($72 o) : routine par trame, routine d'init (pose l'animation en `$2a` du bob),
  deux routines (touché/détruit), vie (divisée par 2 en facile), vitesse 16.16, score.
- **Défilement** : 0,5 px/trame (`$2a4`), une colonne de tuiles toutes les 32 trames (`$60ce`, `$60be`).
- **Commandes** (lues par le jeu) : manette port 2 ; **Espace** (touche $40, via la scrutation du CIA par
  le VBL) ou 2e bouton ou secouer la manette gauche-droite (4 allers-retours, `$1e9c`) = activer
  l'amélioration désignée par le curseur (`$30` du joueur, 1-9) ; **P** ($19) = pause.
- **Son** (`Paula`) : 4 voies DMA lues dans la RAM émulée à partir des registres AUDxLC/LEN/PER/VOL et
  DMACON ; rechargement LC/LEN en fin de bloc avec interruption audio (INTREQ 7-10, vecteur $70, servie
  16 fois par trame). 882 échantillons stéréo 44,1 kHz par trame, envoyés sans bloquer. `RunLevel`
  enregistre le son dans `build/run_audio.wav`.
- **Plafonds des améliorations** : lus au début du niveau dans la **table des vaisseaux** du bloc du chargeur
  (`+$1c`, 3 × 10 octets, retrouvée dans le chargeur : bloc `$3ce0`, table `$3d08`) :
  CRUX II 3/6/3/2/4/7/3/3, HYPERION 5/5/1/2/3/6/2/2, HUNTER MK 7 6/4/1/2/2/5/1/2
  (SPEED/GUNS/BUILD/SIDE/MISSILE/PLASMA/MAGMA/LAZER). Sans elle tout est à 0 (armes bloquées).
- **Joueur** : `$6f4` structure active (`+8` registre joystick, `+$18/$1c` vitesses, `+$24` accélération,
  `+$84` vaisseau), `$14d88` position écran du sprite, défilement vertical = y/6.
- `gradle run`… puis menu → START GAME → intro → **appuyer sur tir** (« GET READY »). Diagnostic sans
  fenêtre : `px.tools.RunLevel <adf> <trames>`.

## Reste à faire

- Quelles images de la table BSS sont au boss plutôt qu'aux ennemis (exportées dans les deux planches).
- Sens exact des inclinaisons, vitesse de chaque vaisseau, correspondance vaisseau ↔ nom (CRUX II, HYPERION, HUNTER MK 7).
- Niveaux 2-5 : l'affichage est générique ; seul `OriginalLevel.newGame` dépend de motifs du code à vérifier.
- Niveaux 3 et 5 : la carte n'est pas trouvée par le même motif.
- Menu : curseur d'origine, choix du vaisseau, mode arcade, options.

## Affichage et cadence

La fenêtre est en OpenGL (LWJGL/GLFW) avec synchro verticale. Au démarrage, la carte graphique utilisée
est affichée ; si c'est une puce intégrée, un avertissement donne le correctif (Paramètres Windows →
Système → Affichage → Graphiques → `java.exe` et `javaw.exe` → « Hautes performances »).

Le jeu d'origine tourne à 50 Hz. Sur un écran dont la fréquence est proche d'un multiple de 50 Hz
(100, 144, 150, 200 Hz), le jeu est calé sur la synchro verticale : une trame toutes les k images,
48 trames/s à 144 Hz (4 % plus lent, défilement parfaitement régulier, son ajusté). À 60 Hz, aucun
calage n'est possible : 50 trames/s à l'horloge, et le défilement « tremble » légèrement ; en plein
écran (F11), l'écran est passé dans un mode à 50/100/150 Hz de même définition s'il en propose un.

## Meilleurs scores

Programme d'origine (embarqué dans l'exécutable du menu), appelé comme le menu le fait : a0 = table du
chargeur (`$47ec`, 160 octets : 10 × score/vaisseau puis 10 noms de 8 caractères), a1 = octet clavier
du chargeur (`$1187`, code brut de la touche enfoncée), d0/d1 = scores des joueurs, d2/d3 = vaisseaux.

- En fin de partie (perdue, abandonnée avec Échap ou terminée), si un joueur fait au moins le dernier
  score de la table : saisie du nom (lettres, chiffres, espace, Retour arrière ; Entrée ou Ctrl pour
  valider), musique « 1812sampled ».
- Au menu, après un moment sans toucher à rien : affichage de la table.
- Table enregistrée en JSON dans `~/.projectx/hiscores.json` (`-Dpx.hiscores=fichier` pour un autre
  chemin) ; au premier lancement, valeurs d'origine du chargeur (ANDREAS 1000, RICO 900…).

En jeu, Échap est transmis au jeu comme la touche Amiga Esc (`$45`) : il termine l'étape lui-même,
comme sur la machine d'origine. S affiche ou cache la barre des améliorations, P met en pause.
