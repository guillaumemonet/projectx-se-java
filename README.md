# Project X — Special Edition '93, in Java

*[Version française](README_fr.md)*

<p align="center">
  <img src="docs/screenshots/05-niveau2.png" width="640" alt="Level 2: snowy mountains">
</p>

The shoot'em up **Project X** (Team 17, Amiga, 1993) in Java, for **PC and Android**, running **from the original
floppy disks**. The repository contains no game data: on first launch, the program asks whether you want to
**provide the original disk images (ADF)** or **download them from
[Dream17](https://dream17.abime.net/)**, which distributes Team17's Amiga games with Team17's permission, then
reads and decodes everything at startup.

The whole game is in Java, with no processor emulator: the Team 17 logo, title and menu, animated intros, the 5
levels, the 3 bonus stages, the ending and the high score table are a routine-by-routine translation of the 1993
programs, checked against the original. The Amiga's Copper, blitter, sprites and sound chip, which those programs
drive, are reproduced in Java as well.

> **Next step**: replace that graphics and sound layer too, with a modern renderer using the extracted assets
> (PNG, JSON, WAV, MOD).

---

## Contents

- [Screenshots](#screenshots)
- [Quick start](#quick-start)
- [Launch options](#launch-options)
- [Controls](#controls)
- [What works](#what-works)
- [Display, timing and graphics card](#display-timing-and-graphics-card)
- [High scores](#high-scores)
- [Asset extraction](#asset-extraction)
- [Code architecture](#code-architecture)
- [Technical notes](#technical-notes)
- [Java translation](#java-translation)
- [Legal Notice & Game Assets](#legal-notice--game-assets)

---

## Screenshots

Images rendered by the program, at twice the Amiga resolution.

| | |
|:---:|:---:|
| ![Team 17 logo](docs/screenshots/01-team17.png) | ![Title screen](docs/screenshots/02-titre.png) |
| Team 17 logo | Title screen and menu |
| ![Level 3 intro](docs/screenshots/03-intro-niveau3.png) | ![Level 1](docs/screenshots/04-niveau1.png) |
| A level's animated intro | Level 1: space |
| ![Level 2](docs/screenshots/05-niveau2.png) | ![Level 3, boss](docs/screenshots/06-niveau3-boss.png) |
| Level 2: the ice planet | Level 3: lava, and its boss |
| ![Level 4](docs/screenshots/07-niveau4.png) | ![Level 5](docs/screenshots/08-niveau5.png) |
| Level 4: under the sea | Level 5: the biomechanical base |
| ![Bonus](docs/screenshots/09-bonus.png) | ![High scores](docs/screenshots/10-scores.png) |
| Bonus stage | High score table |
| ![Ending](docs/screenshots/11-fin.png) | ![Android](docs/screenshots/12-android.png) |
| Ending | Android version, touch controls |

## Quick start

### Windows

Download `ProjectX-<version>-windows.zip` from the
[Releases](https://github.com/guillaumemonet/projectx-se-java/releases), unzip it and run **`ProjectX.exe`**. Java
is included, there is nothing to install.

On a laptop with two graphics cards, add `ProjectX.exe` in Windows Settings → System → Display → Graphics →
"High performance" (the game warns you at startup if it is running on the integrated chip).

### Android

Download `ProjectX-<version>-android.apk` from the
[Releases](https://github.com/guillaumemonet/projectx-se-java/releases) and open it on the phone (Android 8 or
later; allow installation from that source). See [Android controls](#android-controls).

### From source (PC)

Requirement: **Java 21** (JDK). Gradle itself is not needed, the wrapper is provided.

```bash
git clone https://github.com/guillaumemonet/projectx-se-java.git
cd projectx-se-java
./gradlew run          # Windows: gradlew.bat run
```

### The disks

The program's own windows and messages are in French; the game itself is in English, as in 1993.

On launch, the Eloane Studio logo is shown while the disks are looked for (common start-up screen of
[amiga-port-kit](https://github.com/guillaumemonet/amiga-port-kit)). If they are missing, a screen offers to:

- **Download**: the archive <https://dream17.abime.net/download.php?id=16> (2.3 MB) from Dream17, which hosts
  Team17's Amiga back catalogue with the permission of Team17 co-founder Martyn Brown, for non-commercial use.
  Nothing is downloaded without your click;
- **Import files…**: pick the 3 `.adf` files (or `.adz`, `.zip`), or drop them on the window. They are copied
  to `~/.projectx/adf`;
- **Open folder**, **Retry**, **Quit**.

The disks are recognised by their SHA-256 hash, whatever their names (see `config_adf.json`). Later launches
ask nothing and need no network. You can also keep the ADFs elsewhere and launch with `-Ppx.adf=<folder>`.

| Disk | SHA-256 |
|---|---|
| `…[cr Ministry](Disk 1 of 3).adf` | `7b9ba53335d5c816e5aa9a7ce3443e579b5008817c004dafe84dcc3e96dbabc8` |
| `…[cr Ministry][t +15 Anthrox](Disk 2 of 3).adf` | `5e7953181e23c0a49c398a6cca6f176d5116a6204e6d041e03f510ac9a4b854b` |
| `…[cr Ministry][t +15 Anthrox](Disk 3 of 3).adf` | `c1801bb1e4ef4d857b1fbfdc45a69e61af0d22f6a1b6092dba9e0af7d828a433` |

This is the version distributed by Dream17 ("cr Ministry" copy). The crack intro and the trainer on those disks are
ignored: the game starts on the Team 17 logo.

## Launch options

```bash
./gradlew run                      # normal game
./gradlew run -Ppx.adf=D:/adf      # disks in another folder
./gradlew run -Ppx.skipIntro       # straight to the title screen
./gradlew run -Ppx.stage=3         # start at a given stage: 1-5, b1-b3 (bonus), fin (ending)
./gradlew run -Ppx.craft=2         # ship (with px.stage): 1 CRUX II, 2 HYPERION, 3 HUNTER MK 7
./gradlew run -Ppx.players=2       # two players (with px.stage)
./gradlew run -Ppx.plasma          # PLASMA at the ship's maximum, weapon active
./gradlew run -Ppx.invincible      # invincibility (the flag provided by the game itself)
./gradlew run -Ppx.sync=50         # strict 50 Hz, not locked to the display
./gradlew run -Ppx.java2d          # Java2D window (no OpenGL)
./gradlew extractAssets            # asset extraction → build/assets
./gradlew release                  # standalone application (jpackage) → build/distributions/*.zip
```

Options can be combined, for example:
`./gradlew run -Ppx.stage=4 -Ppx.craft=2 -Ppx.plasma -Ppx.invincible`.

Local files: disks in `~/.projectx/adf`, high scores in `~/.projectx/hiscores.json`, screenshots (F12) in
`~/.projectx/screenshots`.

## Controls

| Key | Menu | In game |
|---|---|---|
| Arrows | choose | move the ship |
| Ctrl, X, Enter, Space | fire (confirm) | — |
| Ctrl or X | — | fire |
| Space | — | activate the upgrade under the cursor |
| S | — | show / hide the upgrade bar |
| P | — | pause |
| Esc | cancel LOAD / SAVE HISCORE; held for 1 s: quit | give up (the game ends the stage itself) |
| F11 or Alt+Enter | full screen | full screen |
| F12 | screenshot (`~/.projectx/screenshots`) | screenshot |

Entering your name in the high score table: letters (following your keyboard layout), digits, space, Backspace;
Enter or Ctrl to confirm.

### Android controls

- **Stick** on the left: put your thumb anywhere in the left half; 8 directions.
- **TIR** (fire); **ACTIVER** (activate the selected upgrade); **BARRE** (upgrade bar), **PAUSE** and **ÉCHAP**
  (Esc) as on the keyboard.
- **Back**: gives up the current game; in the menu, quits.
- Name entry: letter and digit keys replace the stick.
- Gamepad or keyboard: D-pad or stick, A = fire, B or X = activate, Y = upgrade bar, Start = pause, Select = Esc.

The game pauses when you leave the application. Scores and disks are kept in the application's data: uninstalling
it deletes them.

## What works

- **Startup**: Team 17 logo (interlaced hires), then the original title screen with the "px.bladswede remix!" music:
  the "PROJECT X" letters fly in, the credits scroll (fire to skip).
- **Menu** (called as the original did, with the loader's `$3c88` block): 1 or 2 players, starting level (1-3, with
  the loader's weapon bonus), options (ship selection window with picture and characteristics, arcade mode,
  autofire, LOAD / SAVE HISCORE on the score file); the score table appears after a while. Choices are kept from
  one game to the next.
- **Complete game**, chained like the original loader: level 1, level 2, bonus, level 3, bonus, level 4, bonus,
  level 5, ending. Each level starts with its animated intro ("pxloader" music). Scores, lives and weapons carry
  over from stage to stage.
- **Gameplay**: that of 1993, translated identically: enemies, bosses, weapons, per-ship upgrade limits,
  pixel-perfect collisions, level sounds and music.
- **Game over**: name entry as in the original, table saved.
- **Extraction** of graphics, maps, sounds and music to modern files.

## Display, timing and graphics card

The Amiga picture (PAL, 50 Hz, up to 640×576 interlaced) is rebuilt line by line, then shown in an **OpenGL** window
(LWJGL 3 / GLFW) with vertical sync, at an integer scale.

**Timing.** The game runs at 50 frames/s. On a 60 or 144 Hz display, some frames stay on screen longer than others
and the scrolling background seems to shake. Hence:

- display close to a multiple of 50 Hz (100, 144, 150, 200 Hz…): the game locks to vertical sync, one game frame
  every *k* refreshes, i.e. **48 frames/s at 144 Hz** (4% slower, perfectly even scrolling, sound adjusted);
- 60 Hz: no lock possible, 50 frames/s by the clock; in full screen (F11), the display is switched to a
  50/100/150 Hz mode of the same size if it has one;
- `-Ppx.sync=50` forces strict 50 Hz everywhere.

**Graphics card.** At startup, the program prints which card renders the picture. On a laptop with two cards,
Windows often gives `java.exe` the **integrated** chip: the program warns about it. Fix: Windows Settings → System →
Display → Graphics → add the `java.exe` and `javaw.exe` of the JDK in use → "High performance".

**Android.** Same picture, shown full screen through OpenGL ES, at 50 frames/s by the clock.

## High scores

The table is the game's own: the translation of the original program (embedded in the menu executable), called as
the menu did, with the loader's score table.

- At the end of a game (lost, given up or completed), if a player at least matches the lowest score in the table:
  "PLAYER 1 ENTERED TOP-TEN TABLE. PLEASE ENTER NAME", "1812sampled" music, then the animated table.
- The table is saved as JSON in `~/.projectx/hiscores.json` (another path: `-Dpx.hiscores=<file>`). On first launch
  it holds the original values (ANDREAS 1000, RICO 900…).

## Asset extraction

```bash
./gradlew extractAssets    # → build/assets
```

Everything readable on the disks, in common formats: decompressed files, ProTracker modules (`.mod`), Team 17 maps
(T7MP), screens (indexed PNG, original palette), tiles and complete level maps, sprite sheets, individual images
(`frames.txt`), player ships, sound effects (WAV), and a `catalogue.txt` of what was recognised.

## Code architecture

Three source folders:

- `src/main/java`: the game, with nothing platform-specific, shared as is;
- `src/desktop/java`: the PC side (`Main`, OpenGL and Java2D windows, JavaSound output, start-up through the common launcher, extraction);
- `android/`: the Android application, a separate Gradle project that compiles `src/main/java` with its own window
  (`GameView`), sound (`TrackOut`), controls (`TouchControls`) and game activity (`MainActivity`, started by the common `PortLauncherActivity`).

```
src/main/java/px/
├── disk/                  reading the disks
│   ├── AdfDir             default disk folder (~/.projectx/adf)
│   ├── AdfSet             the 3 ADFs, search for compressed files (no directory)
│   ├── Imploder           ATN! / IMP! decompression
│   └── HunkExe            AmigaDOS executables (hunks, relocations, files split in two)
├── data/
│   ├── ProjectXData       identifies files by their content, loader table
│   └── LevelData          a level's tiles, maps, palettes, sprites, sounds (extraction)
├── engine/                the game, translated from the original programs
│   ├── l1 … l5/LevelN     the levels; LevelRunner runs them (frames, interrupts)
│   ├── bonus/             the bonus stage and its engine
│   ├── front/             logo, menu, intros, high scores, ending, and their engine
│   └── Mem                the game's memory, laid out as in the original
├── game/                  the machine and the game session
│   ├── Machine            a loaded program: memory, chips, parameters and results
│   ├── AmigaBus           2 MB RAM, chip registers, CIA (keyboard, fire)
│   ├── AmigaDisplay       Copper, bitplanes (lowres/hires/interlaced, dual playfield, EHB), sprites
│   ├── Blitter            channels A-D, shifts, masks, minterms, fill, BZERO
│   ├── Paula              4 DMA audio channels, audio interrupts, "LED" filter (underwater in level 4)
│   ├── Campaign           chains the stages using the loader's memory
│   ├── LoaderRoutines     loader routines: players, equipment, level block
│   └── Hiscores           score table (loader memory ↔ JSON)
├── audio/                 ProTracker player (screen music), sound output supplied by the platform
├── gfx/                   planar images, Amiga palettes
└── ui/                    screens (logo, menu, intros, game, scores), keys, timing
```

### Building the Android version

You need the Android SDK (platform 36), given by `ANDROID_HOME` or by `sdk.dir` in `android/local.properties`.

```bash
./gradlew -p android assembleDebug      # → android/build/outputs/apk/debug
./gradlew -p android assembleRelease    # → android/build/outputs/apk/release
```

The published version is signed: `android/keystore.properties` (`storeFile`, `storePassword`, `keyAlias`,
`keyPassword`), never in the repository. Without that file, the release APK is not signed.

---

## Technical notes

### Disk format

- No AmigaDOS: there is a DOS boot block, but the root block holds data. Team 17 track loader, **no directory**.
- Each file is an **Imploder** block with an `ATN!` header (Team 17's variant of `IMP!`), aligned on a sector. They
  are found by looking for headers whose checksum is right (`px.disk.AdfSet`), then searching again inside each
  decompressed file: 25 files + 21 nested blocks.

### Resident loader (disk 1, uncompressed)

The code from `0x3020` to `0x7a0c` on disk 1 is loaded as is at address 0 (address = position − `0x3020`). It
contains the **file table** (`$3496`, 6 bytes per entry: sector, number of sectors, 0), a ProTracker player, the
`ATN!` decompressor (`$308a`), the loading routine (`$3520`) and the sequence of the game:

| When | What the loader does | Music |
|---|---|---|
| startup | Team 17 logo loaded at `$400` and run | none |
| menu | module and menu loaded, module started, menu run (`$3c88` block in a0) | "px.bladswede remix!" |
| loading a level | the level's intro program (picture unzoomed line by line, wait for fire, fade) | "pxloader" |
| high scores | program embedded in the menu | "1812sampled" |
| ending | "SUCCESS! … Ryxx lies defeated…" screen | title |

### Complete game (`Campaign`, `Stages`)

The loader's code sits in low memory (0-`$FFFF`), as on the Amiga; programs are loaded above it. Its own routines
prepare the game: `$efe`/`$f50` set up the players (starting equipment depending on the ship; absent player 2 =
lives −1), `$ea4` builds the level block `$3ce0` from the menu block `$3c88`. That memory persists from one stage to
the next.

- Each stage's files are resolved in the loader's table from its preparation routines (`$32ea`, `$3394`, `$343e`,
  `$3516`, `$35c0`, bonus `$3a46`, ending `$366a`). Level executables are **split into two files**; level 3 has a
  third one, decompressed right after.
- Outcome after each stage (as in `$3282`): `d7 = $45` (Esc) = given up, no lives left = game over. The bonus stage
  receives the `$b14` block (the players' score, lives, ship) in a1 and hands it back at the end.
- Upgrade limits: the loader's **ship table** (3 × 10 bytes) — CRUX II 3/6/3/2/4/7/3/3, HYPERION 5/5/1/2/3/6/2/2,
  HUNTER MK 7 6/4/1/2/2/5/1/2 (SPEED/GUNS/BUILD/SIDE/MISSILE/PLASMA/MAGMA/LAZER).
- High scores: loader table at `$47ec` (160 bytes: 10 × score/ship, then 10 names of 8 characters). The program is
  called with a0 = table, a1 = keyboard byte `$1187` (raw code of the pressed key), d0/d1 = scores, d2/d3 = ships.

### Amiga chips (`px.game`)

- **Frame**: 16 slices (sound and audio interrupts between slices), Copper interrupt on the line where the Copper
  list writes `INTREQ $8010`, then VBL. Beam waits return control to the engine, which resumes the program at the
  requested line.
- **Copper**: it compares only the low 8 bits of the line; waiting for a line already passed does not block, and
  only waits following `WAIT $FFDF` target lines 256+. Display registers keep their value from frame to frame
  (level 3 shakes the screen by overwriting an instruction of its Copper list, and relies on that persistence).
- **Sprites**: line-by-line DMA (control words read at the end of vertical blank, direct SPRxPOS/CTL writes),
  attached sprites, BPLCON2 priorities.
- **Blitter**: executed instantly; channels A-D, shifts, masks, minterms, descending mode, fill, and the **BZERO**
  flag (DMACONR bit 13), which the game uses for pixel-perfect collisions (line mode is not used by the game).
- **Sound**: 4 DMA channels read from RAM, LC/LEN reload with audio interrupt, 44.1 kHz stereo output.
- **Keyboard**: raw codes through the CIA (SDR/ICR), polled by the game's VBL.

### Levels (`LevelData`, for extraction)

- **Tiles**: 320×512 sheet, 5 bitplanes, 640 tiles of 16×16.
- **Map**: embedded **T7MP** block (Team 17 editor format: `XBLK`, `YBLK`, `IFFP`, `PALA`…`PALD`, `BODY`); low 10
  bits = tile, high bits = spawn triggers.
- **Sprites**: 320×512×5 sheets; image tables (x, y, width, height, hot spot) filled in when the level starts.
- **Player ships**: attached hardware sprites (16 colours), 3 ships × 5 images of 32×22.
- **Sound effects**: 18-byte entries (address, length, volume, period, duration).

## Java translation

Every program of the game was translated from 68000 to Java **identically** (trajectories, timings, collisions,
scores), with the original arithmetic (16-bit words, overflows, divisions). Memory keeps the original layout
(`px.engine.Mem`); the `hN_xxxx` names in the comments are original addresses (hunk N, offset xxxx). The executables
on the disks are still loaded into memory, but for their data (tables, graphics, sounds): their code is not run.

How a level frame is organised: the main loop runs at 25 Hz (every other frame); the Copper interrupt (line `$F0`)
moves the ship and scrolls the background; the VBL reads the joystick.

- **Level 1**: translated by hand.
- **Levels 2 to 5**: each generated from the previous one (the shared routines, apart from addresses), then
  completed: enemies, bosses, level 4's water, level 5's attached objects…
- **Bonus**: an entirely different program, timed on the beam (lines 255 and 304) rather than the VBL: a tunnel
  scrolling in depth, objects to collect (6 give a life), two players one after the other.
- **Logo, intros, menu, high scores, ending**: timed on the beam too.

### Reference tests

The project long embedded a 68000 interpreter that ran the original programs alongside their translation. It was
removed once everything was translated (last commit with it: `41efcdf`). Before that, it was used to record the
**reference traces** in `src/test/resources/reference`: for each scenario (inputs fixed frame by frame), the random
seed, the exit frame and checksums of the game's memory every 50 frames; no game data.

`./gradlew test` replays these scenarios (`px.reference`) and must find the same checksums:

| Program | Scenarios | Compared |
|---|---|---|
| Levels 1 to 5 | complete run with 3 ships, keys, arcade, random play, demo | scrolling, ship, score, objects, at each VBL wait |
| Bonus | 3 ships, two players, giving up, life won | all of the program's memory (512 KB) |
| Logo, intros, menu, scores, ending | 24 input scripts | all memory and chip registers, every frame |
| Loader routines | 8 menu choices | all of low memory |

Random games played to the end also check that the engine never reaches an untranslated branch. These tests need
the disks; without them, they are skipped.

### Known differences from the original

- Levels 2 to 5: after a death, the restart takes a fixed number of frames; on the Amiga it ends sooner or later
  depending on the load, and scrolling may resume one frame off. The traces for these levels therefore stop at the
  first restart.
- Demos of levels 2, 4 and 5: the original gets lost in the loader (levels 2 and 4) or waits forever at "GET READY"
  (level 5); here the demo continues or returns to the title.
- Bonus: hardware sprite/background collisions (`CLXDAT`) are not computed; the ship is never hit there.

## Legal Notice & Game Assets

### Independent Engine Implementation

This project is an independent reimplementation of the *Project X* engine, designed to reproduce the original game's behavior on modern platforms.

The engine has been developed through technical analysis, reverse engineering (disassembly of the original 68000 programs, translated to Java routine by routine), and compatibility testing. It does not include or redistribute the original game's proprietary source code or executables.

### Original Game Files

This project requires original game files, the three Amiga ADF disk images, to run.

**Original game files are not included in this project.**

Users must obtain and provide their own game files from a legally authorized source. Before downloading or using this engine, users are required to confirm that they possess a legally obtained copy of the original game.

On first launch the game asks the user for their own disk images, or offers to download them from [Dream17](https://dream17.abime.net/), which distributes Team17's classic Amiga games for non-commercial preservation with Team17's permission; nothing is downloaded without the user's consent. Neither the repository, the PC package nor the APK contains the game data. The screenshots in this README only illustrate the project.

Eloane Studio does not host, distribute, or provide unauthorized copies of copyrighted game assets.

### Copyright & Trademarks

All original game names, trademarks, graphics, music, and other proprietary assets of *Project X* remain the property of their respective copyright holders (Team17).

This project is an independent, unofficial implementation and is not affiliated with, endorsed by, or sponsored by the original game's developers or publishers.

This project is strictly non-commercial; if a rights holder wishes it to be taken down, just open an issue or contact the author.

### Preservation

The purpose of this project is to preserve the technical behavior and gameplay experience of classic video games while making them accessible on modern systems.

The engine is provided for compatibility, preservation, and educational purposes.

### Credits

Original game: **Team17** (1992-1993). Java version: **Guillaume Monet** (guillaume.monet@free.fr), [Eloane Studio](https://studio.eloane.fr/en/). Start-up screen, disk reading and download: [amiga-port-kit](https://github.com/guillaumemonet/amiga-port-kit). The ProTracker module player comes from banshee-java, by the same author.

### Support

This port is free and will never be monetized. If you would like to support the studio, you can do so, entirely optionally, on [studio.eloane.fr](https://studio.eloane.fr/en/).
