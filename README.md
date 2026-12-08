# Puffcap

> A Fabric mod for Minecraft 26.3 that adds the Puffcap: a small walking mushroom that lives in dark forests in 16 colours. Its spore caps craft into glowing blocks, lights, a stew and a bomb that makes mobs glow.

![Puffcaps hopping in a dark forest; one is hit and puffs spores](https://raw.githubusercontent.com/E54Sacha/puffcap-fabric/main/docs/puffcaps.gif)

![Java](https://img.shields.io/badge/Java_25-ED8B00?logo=openjdk&logoColor=white)
![Minecraft](https://img.shields.io/badge/Minecraft_26.3-62B47A?logo=minecraft&logoColor=white)
![Fabric](https://img.shields.io/badge/Fabric-DBD0B4?logoColor=black)
![Gradle](https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white)
![Blockbench](https://img.shields.io/badge/Blockbench-1E93D9?logoColor=white)

## Features

- **Find Puffcaps in dark forests.** They come in 16 colours, which are saved with the world. They hop around, and when hit they puff spores and run away. Each one drops spore caps of its own colour, so collecting all 16 takes some exploring.
- **Build with glowing blocks in every colour:**
  - the Puffcap Block
  - the Spore Lamp (light 15)
  - the Spore Carpet (light 6)
  - the Spore Lantern (light 13), which stands on a block or hangs from a ceiling. Hanging lanterns sway slowly in the wind and give off spores.
- **Throw a Spore Bomb.** It bursts into a spore cloud. Mobs within 4 blocks glow for 30 seconds, visible through walls, and get pushed back a little. Dispensers can fire it too.
- **Eat Puffcap Stew** for 30 seconds of night vision. It takes caps of any colour.
- **Find everything in the Puffcap creative tab**, with names in English and French.

| Lanterns, lamps and carpets at night | A Spore Bomb outlines mobs behind a wall |
|---|---|
| ![Spore Lanterns hanging under a wooden roof at night](https://raw.githubusercontent.com/E54Sacha/puffcap-fabric/main/docs/lanterns.png) | ![Mobs glowing through a cobblestone wall](https://raw.githubusercontent.com/E54Sacha/puffcap-fabric/main/docs/spore-bomb.png) |

### Recipes

| Item | Recipe |
|---|---|
| Puffcap Block | 4 caps of one colour in a 2×2 square (and back into 4 caps) |
| Spore Lamp | a cap in the middle, glass on the 4 sides, iron nuggets in the 4 corners |
| Spore Carpet ×3 | 2 Puffcap Blocks side by side |
| Spore Lantern ×2 | iron nugget, cap, iron nugget, stacked in a column |
| Spore Bomb ×2 | cap, gunpowder, cap in a row |
| Puffcap Stew | 2 caps of any colour and a bowl |

## Install (players)

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for Minecraft 26.3.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the Puffcap jar from [Modrinth](https://modrinth.com/mod/puffcap) in your `mods` folder.
3. Start the game with the Fabric profile, then go to a dark forest.

It also works on a server: put both jars in the server's `mods` folder and in every player's `mods` folder too.

## The model

I made the Puffcap in Blockbench (`models/puffcap.bbmodel`). A Python script (`tools/textures.py`) paints the 16 textures from the dye colours.

![The Puffcap model rendered in Blockbench](https://raw.githubusercontent.com/E54Sacha/puffcap-fabric/main/docs/render-puffcap.png)

![Eight Puffcap colours rendered in Blockbench](https://raw.githubusercontent.com/E54Sacha/puffcap-fabric/main/docs/render-colours.png)

## Architecture

```mermaid
flowchart LR
  Reg["Registries<br/>(blocks, items, entities)"] --> Game["Minecraft + Fabric API"]
  Ent["PuffcapEntity<br/>SporeBombEntity"] --> Game
  Client["Client: models,<br/>renderers, lantern sway"] --> Game
  Datagen["Data generation<br/>(Java)"] -->|"runDatagen"| Json["Recipes, loot, models,<br/>EN/FR names (JSON)"]
  Json --> Game
  Py["tools/textures.py"] --> Png["147 textures"]
  Png --> Game
  Tests["Game tests<br/>(headless server)"] -->|"./gradlew build"| CI["GitHub Actions"]
```

There are three source sets:
- `src/main`: game logic, which runs on both the server and the client.
- `src/client`: rendering and data generation.
- `src/gametest`: the automated tests.

The game data (recipes, loot tables, models and translations) is generated from Java code rather than written by hand. With 16 colours of every item, that gives 577 files where a typo makes the build fail instead of breaking silently in game.

## Run it locally

**Requirements:** JDK 25. Gradle downloads Minecraft and Fabric on the first run.

```bash
git clone https://github.com/E54Sacha/puffcap-fabric.git
cd puffcap-fabric
./gradlew runClient      # starts Minecraft with the mod
./gradlew build          # builds build/libs/puffcap-<version>.jar and runs the game tests
```

Other tasks:

- `./gradlew runDatagen` regenerates recipes, loot, models and translations into `src/main/generated`.
- `python tools/textures.py` redraws the textures.
- `./gradlew runGameTest` runs only the 8 game tests on a headless server. They check every recipe in every colour, light levels, hanging lanterns, Puffcap drops and saved colours, and the bomb's glow. CI runs them on every push.

## Project structure

```
src/main/java/.../puffcap/   registries, Puffcap and Spore Bomb entities, lantern block
src/client/java/.../client/  models, renderers, data generation providers
src/gametest/java/           game tests (run by ./gradlew build)
src/main/generated/          generated JSON (don't edit by hand)
models/puffcap.bbmodel       Blockbench model of the Puffcap
tools/textures.py            draws all 147 textures
docs/                        GIF and screenshots for this README
```

## What I learned

- **Reading a huge codebase I didn't write.** Minecraft 26.3 ships with Mojang's own class names. Most of the work was finding the right vanilla class with `javap` and copying how vanilla does it, for example sheep colours and lantern hanging.
- **Data generation beats hand-written JSON.** 16 colours × 6 items is a lot of files. Generating them from Java made renaming or adding a colour a one-line change.
- **Game tests on a headless server** catch broken recipes in CI, before a friend finds them in game.
- **Making my own 3D model.** I built the Puffcap in Blockbench from cubes, painted one texture per colour (16 of them), then brought it into the game as an entity model and made it hop in Java.
- **Publishing a release.** Version number, changelog, a GitHub release with the jar, and a Modrinth page uploaded from Gradle, with the access token kept out of the code and chat.

## What I'd do differently

- Add custom sounds and a fuller walk animation. Version 1 uses vanilla sounds and a simple hop.
- Support more Minecraft versions. Version 1 targets 26.3 only.

## License

MIT, see [LICENSE](LICENSE).
