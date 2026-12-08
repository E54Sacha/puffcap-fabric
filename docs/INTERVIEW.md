# Interview practice: Puffcap

10 questions an interviewer could ask about this project, from easier to harder (intern / junior level). Answer out loud first, then open the answer to check. Written 2026-12-08.

**How to use it:** read the question, answer in 30 to 60 seconds as if someone were listening, then click "Answer". If you missed it, reread the file named in the answer.

---

## 1. A Puffcap's colour (how it works)

A Puffcap comes in one of 16 colours. How does it get its colour, and how does it keep the same colour when you quit and reload the world?

<details><summary>Answer</summary>

When a Puffcap spawns (naturally, from a spawn egg or a command), `finalizeSpawn` picks one of the 16 dye colours at random, all equally likely. The colour is stored in the entity's **synced data** (`COLOUR`), so every player's game knows it. When the world saves, `addAdditionalSaveData` writes it as an int called `Colour`; when it loads, `readAdditionalSaveData` reads it back, with red as the default for old saves. The renderer then picks `textures/entity/puffcap/<colour>.png`, and the drops come from that colour's loot table.

Files: `src/main/java/.../entity/PuffcapEntity.java` (`finalizeSpawn`, `addAdditionalSaveData`, `readAdditionalSaveData`), `src/client/java/.../entity/PuffcapRenderer.java`.
</details>

## 2. Throwing a Spore Bomb (how it works)

Walk me through what happens from the moment a player right-clicks with a Spore Bomb until the mobs glow.

<details><summary>Answer</summary>

`SporeBombItem.use` plays the throw sound, and **on the server only** spawns a `SporeBombEntity`, a thrown projectile like a snowball, then uses up one bomb. The client sees the projectile through the normal entity sync. When it hits anything, `onHit` runs `burst` on the server: every living mob within 4 blocks (except the thrower) gets the vanilla Glowing effect for 30 seconds, so it's outlined through walls, plus a small push away from the burst that gets weaker with distance. Then it sends coloured particles and a sound, and removes itself. No damage, no broken blocks. Dispensers can fire it too, because the item implements `ProjectileItem`.

Files: `src/main/java/.../item/SporeBombItem.java`, `src/main/java/.../entity/SporeBombEntity.java` (`onHit`, `burst`).
</details>

## 3. 577 files you didn't write (how it works)

The mod has 16 colours of caps, blocks, lamps, carpets, lanterns and bombs. Who wrote all the JSON files (models, recipes, loot tables, translations)?

<details><summary>Answer</summary>

Data generation did. Java classes called **providers** loop over the 16 `DyeColor` values and describe each model, recipe, loot table, tag and translation in code. `./gradlew runDatagen` starts Minecraft's data generator, which writes 577 JSON files into `src/main/generated`; they're committed so the build doesn't need to regenerate them. Adding a 17th item type, or fixing a recipe for all colours, is a change in one Java file instead of 16 hand-edited JSON files. One trap: delete the folder before regenerating after a rename, or the old files stay.

Files: `src/client/java/.../datagen/` (`ModRecipeProvider`, `ModModelProvider`, `ModLanguageProvider`…).
</details>

## 4. Two source sets (why this choice)

Why is the code split into `src/main` and `src/client`? Why not put everything in one folder?

<details><summary>Answer</summary>

Because a mod can run on a **dedicated server**, which has no screen and no rendering classes. If server code touched a client-only class (a model, a renderer), the server would crash on start. With Loom's `splitEnvironmentSourceSets()`, `main` can't even compile against client classes, so the mistake is caught at build time instead of by a friend's server. `main` holds what both sides need (blocks, items, the mob's behaviour, the bomb); `client` holds models, renderers, the sway animation and data generation.

Files: `build.gradle` (`loom { splitEnvironmentSourceSets() }`), `src/main/java/.../Puffcap.java` vs `src/client/java/.../PuffcapClient.java`.
</details>

## 5. Reusing vanilla's lantern (why this choice)

Why does `SporeLanternBlock` extend vanilla's `LanternBlock` instead of `Block`? And why do only *hanging* lanterns get a block entity?

<details><summary>Answer</summary>

Vanilla's lantern already does the hard parts: hanging under a block or standing on one, popping off when that block is removed, and waterlogging. Extending it means I only change what's different: the outline that fits the pod, the drifting spores, and the sway. The sway needs a **block entity**, because only block entities can have a renderer that redraws every frame. Standing lanterns don't move, so they don't get one: block entities cost memory and time on every frame, and a player could place hundreds of lanterns. A pod can't switch between hanging and standing once placed, so deciding at placement is safe.

Files: `src/main/java/.../block/SporeLanternBlock.java` (`newBlockEntity`), `src/client/java/.../block/SporeLanternRenderer.java`.
</details>

## 6. The squash when it's hit (why this choice)

When a Puffcap is hit, its cap squashes for a moment. The damage happens on the server, but the animation is drawn on each player's game. How does the server tell the players' games to squash it, and why not just sync a "squashed" value?

<details><summary>Answer</summary>

In `hurtServer`, the server calls `level.broadcastEntityEvent(this, SQUASH_EVENT)`, which sends a one-byte event (60) to every player near it. On each player's game, `handleEntityEvent` receives it and starts a countdown, `squashTicks = 8`, and the model squashes the cap while it counts down. An event fits because the squash is a short, one-off effect only for drawing: the server doesn't need to know it, save it or keep sending it. The renderer also smooths between game ticks (`partialTick`) so the squash doesn't stutter at high frame rates.

Files: `src/main/java/.../entity/PuffcapEntity.java` (`hurtServer`, `handleEntityEvent`, `tick`), `src/client/java/.../entity/PuffcapRenderer.java` (`extractRenderState`).
</details>

## 7. Forgetting to sync the colour (what would break)

What would happen if the colour were a plain Java field on `PuffcapEntity` (still saved with the world) instead of synced data?

<details><summary>Answer</summary>

The server would know each Puffcap's real colour: saving, loading and drops would still work, since all of that happens on the server. But each player's game has its own copy of the entity, and a plain field is never sent over the network. So every Puffcap would be drawn with the default colour (red) for everyone, even though a blue one drops blue caps. In single player it's the same, because the game runs an internal server and a client separately. Synced data (`SynchedEntityData`) is what sends the value to clients when the entity appears and every time it changes.

Files: `src/main/java/.../entity/PuffcapEntity.java` (`COLOUR`, `defineSynchedData`).
</details>

## 8. A broken recipe (what would break)

Imagine a change breaks the lime Spore Lamp recipe. How would you find out before a player does?

<details><summary>Answer</summary>

The **game tests** would catch it. `KitGameTest.everyRecipeGivesTheRightItem` puts the ingredients in a crafting grid the way a player would, for all 16 colours, and checks the result and the count for every recipe. It also checks that wrong inputs give nothing, like a cap of another colour or a lone cap. Other tests check the light levels, the bomb's glow and the Puffcap's colours and drops. `./gradlew build` starts a headless Minecraft server, runs the 8 tests and fails if one does. GitHub Actions runs that build on every push, so the commit goes red and I'd fix it before releasing.

Files: `src/gametest/java/.../KitGameTest.java`, `SporeBombGameTest.java`, `PuffcapGameTest.java`, `.github/workflows/build.yml`.
</details>

## 9. More Minecraft versions (how would you improve it)

Version 1 only runs on Minecraft 26.3. How would you support 26.4 and an older version like 1.21?

<details><summary>Answer</summary>

Start with the cheap case: a newer 26.x often only needs updated versions in `gradle.properties` (Minecraft, Fabric Loader, Fabric API), a rebuild, and fixes where Mojang renamed or moved classes. The game tests tell me quickly what still works. Older versions are harder: before 26.x, Minecraft was obfuscated and used different mappings, and APIs like render states changed, so the code itself differs. I'd keep one branch per version family, or use a multi-version tool like Stonecutter that keeps one codebase with small per-version differences. CI would build and test each version, and each release would upload one jar per version, with the right `gameVersions` in Minotaur.

Files: `gradle.properties`, `build.gradle` (`modrinth { gameVersions … }`), `.github/workflows/build.yml`.
</details>

## 10. Releasing from CI (how would you improve it)

Today a release runs on my computer with the `/release` skill. How would you make GitHub Actions publish a release when I push a tag?

<details><summary>Answer</summary>

Add a workflow that runs `on: push: tags: ['v*']`. It checks out the code, sets up Java 25, runs `./gradlew build` (so the tests must pass), then `./gradlew modrinth` and `gh release create` with the jar. The Modrinth token would be a **repository secret** (`MODRINTH_TOKEN`), passed as an environment variable to that step only, so it's never in the code or the logs. Minotaur already reads the changelog from `CHANGELOG.md` and the page from the README, so nothing else changes. Releasing becomes: bump the version, update the changelog, push the tag.

Files: `build.gradle` (the `modrinth { … }` block), `.github/workflows/build.yml`, `CHANGELOG.md`.
</details>
