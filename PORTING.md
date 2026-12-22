# 1.21.1 (NeoForge) port status

Source: https://github.com/AlexModGuy/Ice_and_Fire, branch `1.20` (2.1.13, LGPL-3.0).

**Work in progress: this branch does not compile yet. Nothing has been built or tested in game.**

Done (unbuilt):
- Datapack format: recipes, loot tables, advancements, tags, structures, biome modifiers, banner patterns
- NeoForge package names, registries, networking payloads, entity data attachments, item handler capabilities, dragon forge recipe codec

To do:
- Build scripts and `neoforge.mods.toml`, access transformer
- Item NBT to data components, armor materials, tiers, enchantments, attribute modifiers
- Rendering, entity dimensions/riding, world generation codecs, JEI, datagen
- Compile, then test on client and dedicated server

No feature has been removed on purpose. Anything that turns out not to be portable will be listed here.
