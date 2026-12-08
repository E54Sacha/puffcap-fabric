# Puffcap (Minecraft mod): Requirements

> A Fabric mod for Minecraft 26.3 that adds the Puffcap, a cute walking mushroom in 16 colours living in dark forests, and the glowing blocks, lights and food you craft from its spore caps.

**Time budget:** 5 days × 6 hours/day = 30 hours total · **Written:** 2026-12-08 · **Updated:** 2026-12-08 (16 colours, carpet, lantern, bomb, 5th day)

## Goal and audience

- **Problem:** show that I can work in Java inside a big existing codebase (Minecraft + Fabric), make my own 3D model, and ship a release strangers can install.
- **For whom:** recruiters visiting my portfolio, my friends who play Minecraft, and myself as a learning project.
- **Why build it:** portfolio piece, learning goal (Java and OOP, Gradle, Blockbench, versioning and releases) and a mod my friends actually play.

## Must-have (v1)

| # | Feature | Estimate |
|---|---|---|
| 1 | A player can meet Puffcaps in dark forests, in 16 colours: they wander, flee and puff spores when hit, and drop spore caps of their own colour (collecting all 16 is the challenge). Model made in Blockbench; spawn egg in creative | 8.5 h |
| 2 | A player can craft and use the kit, in all 16 colours: Puffcap Block, Spore Lamp (glowing orb, light 15), Spore Carpet (light 6); plus Puffcap Stew (food, night vision) from caps of any colour | 4 h |
| 3 | A player can place a Spore Lantern (16 colours): a small glowing pod that hangs from a ceiling or stands on a block | 1.5 h |
| 4 | A player can throw a Spore Bomb: it bursts into a spore cloud that makes nearby mobs glow (visible through walls) | 2 h |
| 5 | Every item has a crafting recipe, a place in the Puffcap creative tab, and a name in English and French; blocks drop themselves when mined | 1.5 h |
| 6 | Automated game tests (the mod loads, every recipe gives the right item, a Puffcap spawns and drops caps of its colour) run on every push in CI | 2.5 h |
| 7 | A friend can install the mod from its Modrinth page. Version released with my own `/release` command; a `fabric-modding` skill in claude-dev-toolkit records the exact versions and how to register things | 3 h |
| | Setup, README, GIF of the Puffcaps, Blockbench renders, portfolio card (+20%) | 4.6 h |
| | Polish slot (~15%): fixes found by playing it with friends | 3.5 h |
| | **Total** | **31 h** / 30 h budget |

## Nice-to-have (v1.1+)

- Dyeing spore caps with vanilla dyes: left out on purpose, so finding every Puffcap colour stays a challenge.
- Custom Puffcap sounds (idle, hurt, puff): vanilla sounds are enough for v1.
- A walk animation more detailed than a simple waddle: only if the model is done early.
- Tame or feed the Puffcap: more AI and more testing.

## Out of scope

Things you'll be tempted to add, but won't in this version:

- New dimensions or biomes: weeks of work, and not needed to show the mob.
- Complex AI (following a leader, building, trading): the plan keeps behaviour to vanilla goals.
- Several Minecraft versions, or Forge/NeoForge: one version (26.3) on Fabric only. Stay on 26.3 even if 26.4 comes out mid-project.
- Multiplayer server plugins or config screens: the mod works in single player and on a friend's server without them.

## Tech stack

| Part | Choice | Why |
|---|---|---|
| Game | Minecraft Java Edition 26.3 | Latest stable version Fabric supports today (loader 0.20.1); already in my launcher |
| Mod loader | Fabric Loader + Fabric API 0.169.0 | Lightweight, the plan's choice, fast to start from the official template |
| Language | Java (JDK 25, installed) | What Minecraft and Fabric are written in; the learning goal |
| Build | Gradle with Fabric Loom 1.19 | Standard Fabric build; runs the game in dev with `runClient` |
| Game data | Fabric data generation (`runDatagen`) | Models, recipes, loot tables, tags and translations written in Java, so typos fail the build |
| 3D model | Blockbench 5.2 (installed) | The standard tool for Minecraft models; exports Java model code and renders for the portfolio |
| Textures | 16×16 PNGs drawn by `tools/textures.py` | One drawing per kind of item, coloured 16 ways from the dye colours; I can redraw any by hand |
| Tests | Fabric game tests | Run a headless server and check recipes, registration and spawning |
| CI | GitHub Actions | Builds the jar and runs the game tests on every push |
| Release | Modrinth, via the Minotaur Gradle plugin | Free hosting for mods, download badge for the portfolio |
| Docs | docs.fabricmc.net + the docs' reference mod (already on 26.3) | Context7 isn't signed in; every API is checked against these |

## Day-by-day plan

Each day ends on something you can demo.

### Day 1: Setup and the kit
- [x] Install Blockbench
- [x] Mod project from the official Fabric template for 26.3: Gradle, Loom, mod id `puffcap`, CI building the jar; repo renamed `puffcap-fabric`
- [x] 16 colours of spore caps (puffball), Puffcap Blocks, Spore Lamps (spore orb, framed recipe) and Spore Carpets; Puffcap Stew on vanilla's bowl
- [x] Recipes, loot tables, item tag, creative tab, English and French names, all generated
- [x] Try it in the real game (`runClient`)
- [x] `fabric-modding` skill in claude-dev-toolkit: exact versions, how to register items, blocks and entities in 26.3, the Gradle commands
- [x] Commit and push
- **Demo at the end of the day:** in Minecraft, the Puffcap tab shows 65 items; lamps and carpets light a dark room in every colour and the stew can be eaten.

### Day 2: The Puffcap
- [x] Create a Modrinth account (needed on Day 5)
- [x] Puffcap model (written by Claude as `models/puffcap.bbmodel`, open it in Blockbench) and its texture; `tools/textures.py` makes the 16 colours
- [x] Entity, renderer and model; hops on its stem, cap squashes when hit, sleepy face with blush
- [x] Each Puffcap spawns with one of 16 colours (saved with the world) and drops caps of that colour
- [x] Behaviour with vanilla goals: wander, look around, flee when hit; spore particles when hurt
- [x] Spawns in dark forests; spawn egg
- **Demo at the end of the day:** in a new world, walk into a dark forest, find Puffcaps of different colours, hit one and watch it puff spores and flee, then craft its caps into that colour's kit.

### Day 3: Lantern, bomb and tests
- [x] Spore Lantern in 16 colours: glowing pod that hangs from a ceiling (sways in the wind, spores drift off) or stands on a block
- [x] Spore Bomb in 16 colours: thrown item, bursts into a spore cloud that makes nearby mobs glow and pushes them back a little
- [x] Game tests (8): every recipe in every colour, light levels, hanging lanterns, Puffcap drops and saved colour, bomb glow; `./gradlew build` runs them, so CI does too
- **Demo at the end of the day:** lanterns hanging in a cave; a bomb thrown into a group of mobs outlines them through walls; CI green.

### Day 4: Polish
- [ ] Play it with friends (LAN or a friend's server) and list what to fix
- [ ] Fixes and upgrades found by playing it for real, added here as you find them
- **Demo at the end of the day:** the same mod, nicer to play.

### Day 5: Ship
- [x] `/release` command in claude-dev-toolkit: bump the version, write the changelog, build the jar, publish through Minotaur
- [x] Modrinth page (description, icon, screenshots) and release 1.0.0 uploaded; GitHub release v1.0.0 with the jar. Left: pick the environment and submit for review
- [x] GIF of the Puffcaps in game and Blockbench renders
- [x] README with the GIF, the renders, how to install and how to build; licence
- [x] Portfolio card (add-project-to-portfolio), downloading from the GitHub release; switch to the Modrinth badge once approved
- [x] Make the repo public (personal email removed from the first commit)
- **Demo at the end of the day:** a friend installs Puffcap from Modrinth and finds one in a dark forest.

## Definition of done

Every item must be testable by someone else.

- [ ] A player can install the mod from its Modrinth page with Fabric Loader and Fabric API on Minecraft 26.3
- [x] Puffcaps spawn in dark forests in 16 colours, wander, flee and puff spores when hit, and drop caps of their own colour
- [x] In every colour, the Puffcap Block, Spore Lamp, Spore Carpet and Spore Lantern can be crafted and placed; lamps, carpets and lanterns give light
- [x] Puffcap Stew can be crafted from any caps and eaten; a Spore Bomb makes mobs glow
- [x] Names show in English and French
- [x] The game tests pass in CI on every push
- [ ] Version 1.0.0 was released with the `/release` command, and the `fabric-modding` skill is in claude-dev-toolkit
- [x] README with a GIF of the Puffcaps, Blockbench renders, how to install and how to build
- [ ] Portfolio card with the Modrinth download badge
- [x] The repo is public

## Risks

| Risk | What to do if it happens |
|---|---|
| The Blockbench model takes much longer than planned (first time) | Ship a simple cube model; details and animation go to v1.1 |
| Claude's Fabric knowledge doesn't match 26.3 (APIs changed, Minecraft no longer obfuscated) | Check every API against docs.fabricmc.net and the docs' reference mod; record fixes in the `fabric-modding` skill |
| Colour variants of the mob are fiddly (saving the colour, syncing it to the client) | Follow how vanilla does it for sheep and axolotls; fall back to one texture tinted by colour |
| The Spore Bomb (a thrown entity) takes longer than 2 h | Ship v1 without it; it becomes the 1.1 update |
| Fabric game tests are hard to set up | Keep one test (the mod loads and recipes work) and a CI build; the rest goes to v1.1 |
| Minecraft 26.4 comes out mid-project | Stay on 26.3; a 26.4 build is a later release |
| Modrinth review takes time before the page is public | Publish on Day 5 morning; link the GitHub release meanwhile |
