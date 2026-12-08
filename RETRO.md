## Retro 2026-12-08: Puffcap

### What happened
- You typed "go ahead", "start", "continue" or "do it" about 10 times. Claude stopped for approval between low-risk steps of a day you had already approved.
- After features were built, you had to ask "where do I test and where do I find" them. Claude didn't hand off with how to reach each one in the game.
- The first stew and cap textures looked too close to vanilla mushrooms. You had to ask "show me the new textures", and then a redo, after they were already in the game.
- Releasing: the Modrinth token looked "invalid" because Claude tested it on `GET /v2/user`, which needs a scope the token didn't have. You made 3 tokens. Already fixed in the fabric-modding skill (commit 84ad55a).
- Recording the GIF and screenshots on Day 5 took the longest:
  - forcing the game window to the front
  - typed commands breaking (`~` mangled), so a datapack was needed
  - building a flat stage for the scenes

### Toolkit changes
- [x] Run approved plans through. Once a day or plan is approved, run all its steps. Stop only for public or irreversible actions, failures, or choices only the user can make. (`~/.claude/CLAUDE.md` · S · no bump, outside the toolkit)
- [x] "Try it in game" hand-off. Every new item, block or mob ends with where to find it (creative tab, `/give`, `/summon`, biome) and how to test it. (`skills/fabric-modding/SKILL.md` · S · patch)
- [x] Texture preview sheet. Before launching the game, show new textures enlarged next to the closest vanilla texture, and make them clearly different. (`skills/fabric-modding/SKILL.md` · S · patch)
- [x] Game capture recipe. Launch the dev client straight into a world with a fixed window size, set up scenes with a datapack instead of typed commands, record the GIF with ffmpeg and take screenshots. (`skills/fabric-modding/SKILL.md` · M · patch)
- [x] Token check pitfall. Test a token on the endpoint you'll use, not `/v2/user`. (`skills/fabric-modding/SKILL.md` · done in 84ad55a)

Done in claude-dev-toolkit v0.6.0 (and the CLAUDE.md rule) on 2026-12-08.
