# Soldier Wars

A Java 2D side-scrolling platform game adapted from the final episode of KaarinGaming's Platformer Tutorial, with the author's custom pink soldier artwork and additional run-and-gun controls.

## Features

- Five tutorial level maps with the original platform layout and progression.
- The menu, options, How to Play, pause, level-complete, game-over, and game-complete screens.
- Original tutorial enemies (Crabby, Pinkstar, and Shark), traps, potions, containers, cannons, water, environmental effects, and scrolling camera.
- Custom pink soldier artwork drawn in Piskel, including idle, running, jumping, aiming, prone, direct-up aiming, and a separate four-frame death sequence.
- Directional aiming and player-fired projectiles.
- Close-range rifle-bash attack and the tutorial's charged power attack.
- Audio calls are optional because the supplied Episode 28 archive is the no-sounds package.

## Requirements

- JDK 17 or newer.
- Windows: use `run.bat` to compile and launch, or `java -jar dist/SoldierWars.jar` to launch the included build.
- VS Code: install Microsoft's **Extension Pack for Java**, open this folder, then run `src/main/MainClass.java`.

## Controls

| Action | Control |
|---|---|
| Move left / right | `A` / `D` |
| Jump | `Space` |
| Aim upward | Hold `W` |
| Prone / aim down | Press `S` first to prone; hold `A` / `D` before `S` for diagonal down aim |
| Fire | Hold `Z` or `J` |
| Close-range rifle-bash melee | `X` or left mouse button |
| Charged dash attack | Right mouse button |
| Open How to Play | Select **How to Play** from the main menu |
| Pause | `Esc` |

Hold `Z` or `J` to fire once every 0.25 seconds. Each bullet uses the direction the soldier is facing/aiming at the instant it fires, including during a jump. Pressing `S` first enters prone; you can turn with `A` / `D` and keep firing horizontally while prone. For diagonal downward aiming, hold `A` / `D` first, then press `S`.

## Build and run on Windows

1. Install JDK 17 or newer and make sure `java`, `javac`, and `jar` are available in the terminal.
2. Extract the project folder.
3. Double-click `run.bat`, or open a terminal in this folder and run:

   ```powershell
   .\run.bat
   ```

To launch the included prebuilt JAR without recompiling:

```powershell
java -jar .\dist\SoldierWars.jar
```

## Run in VS Code

1. Install JDK 17 or newer.
2. Install **Extension Pack for Java** by Microsoft.
3. Open the `SoldierWars` folder in VS Code.
4. Open `src/main/MainClass.java` and choose **Run** above `main`.

The project includes Eclipse `.project` and `.classpath` metadata as well as a VS Code launch configuration.

## Project layout

```text
SoldierWars/
├── src/                  Java game source
├── res/                  Tutorial resources and custom player frames
├── artwork/              Original project sources and editable Piskel files
├── dist/                 Prebuilt runnable JAR
├── .project              Eclipse project metadata
├── .classpath            Java 17 source/resource classpath
├── build.bat             Compile the project and create the JAR
└── run.bat               Build and launch
```

## Source attribution and licensing

The platformer framework, level system, environment, enemies, UI, and much of the original gameplay structure are based on [KaarinGaming's Platformer Tutorial](https://github.com/KaarinGaming/PlatformerTutorial), specifically the final **"The Last Episode"** source revision:

<https://github.com/KaarinGaming/PlatformerTutorial/commit/0d4eeb32e81ddf44ab2670cbbf83abef5747cede>

The pink soldier artwork and its editable Piskel source files were supplied by the project author. The character is hand-drawn and inspired by the classic Contra soldier. The adaptation adds custom player animation loading, directional aiming (including straight up), player projectiles, the extending-rifle melee bash, the animated charged dash attack, and support for running from a packaged JAR without the optional audio files.

The upstream repository currently has an Unlicense notice on its default branch. However, the specific 2022 Episode 28 commit used as the source does not contain a `LICENSE` file at that ref. This project keeps the tutorial attribution; confirm the license scope with the author before publicly redistributing files from that historical snapshot.
