# What I learned building Puffcap

## 2026-12-08

- **Concept:** Publishing from the build tool: Minotaur uploads the jar to Modrinth with one Gradle command, using this version's section of CHANGELOG.md as the changelog and the README as the page text.
- **Concept:** Data generation: Java code writes all the JSON files (models, recipes, loot tables, translations), so 16 colours × 6 items is a loop instead of hundreds of hand-written files.
- **Concept:** Game tests: a headless Minecraft server starts in CI, runs checks like "this recipe gives this item", and fails the build if one breaks.
- **Bug:** The Modrinth token looked "invalid" → the test call (`/v2/user`) needed a permission the token didn't have, so a good token got the same error as a fake one → test a token with the exact call you need.
- **Decision:** Mod textures must look clearly different from vanilla, not a recolour, because the first mushroom was too close to the vanilla one and had to be redone.
- **Decision:** Go public with clean history: I rewrote the commit authors before making the repo public, and released on GitHub too, so there was a working download while Modrinth reviews the mod.
