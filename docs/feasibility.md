# Feasibility: which features of the `content-changes` fork can live in Extras

Source: branch `content-changes` of maxgamer134's fork of Legacy Connector (MIT), compared with its `master`. Judged against the addon API of
Legacy Connector 0.5.6 (API 0.3: `LegacyApi`, `LegacyAccess`, `LegacyItems`, `LegacyBlocks`, `LegacyContentHooks`, `LegacyCapabilities`, fluids, tabs,
the three lifecycle phases). Rule used: an add-on may call legacy mods through `LegacyAccess`, use NeoForge/Minecraft 1.21.1 directly (including its own
data packs through `AddPackFindersEvent`), and nothing else. Reading the fork code decided each row; nothing was run in a game.

Why the legacy ore dictionary is the common blocker: the fork reads `OreDictionary` through the shim classes (`legacyconnector.v1_7_10...`). Those are
not API and change freely, so Extras does not touch them. API request R1 asks for a supported read-only view.

| Feature (fork classes) | Verdict | What decides it |
| --- | --- | --- |
| Tetra materials: metals, gems, stones of modern-style items (`compat/tetra/TetraMaterials`, `TetraTuning`, `TetraStatsTable`, tables) | **Moved** (`tetra_materials`) | Pure NeoForge: item registry, tool tiers, mod files, a runtime data pack. Registered as a native data pack instead of the core's `GeneratedPack`. |
| Tetra materials from legacy ore dictionary names and 1.7.10 `ToolMaterial`s (`MetalCatalog.fromOreDictionary`, `legacyToolMaterial`) | **Needs new API** R1, R2 | Reads `OreDictionary` and `Item.ToolMaterial` of the shim. |
| Tetra materials from Tinkers' materials (`MetalCatalog.fromTinkers`, `fromTinkers1122`) | **Partly possible, needs R2** | Tinkers' own registry classes are reachable by name through `LegacyApi.classOf` + `LegacyAccess` (`tconstruct.library.TConstructRegistry.toolMaterials`), but turning those item ids into modern items needs the ore dictionary/stack conversion of R1 (`LegacyContentHooks.modernItemId` exists for a single stack, the fork walks `PatternBuilder`'s item map). Candidate for a second step once R1 exists. |
| Tetra hides, scales, fibres, bones, rods (`TetraExtraMaterials`, `tetra-extra-materials.tsv`, `tetra-variant-names.tsv`) | **Possible with the API as is, not moved yet** | Registry plus data pack only, but 220 table rows to review and the fork ties them to its Tetra effect classes; kept for a later step. |
| The fork's own Tetra effects (`TetraTraits`, `EnergizedTools`, `TetraCloaks`, `SourceSpecials`, mixins `TetraMagicCapacityCloakMixin`, `TetraWorkbenchStatsCloakMixin`, `ItemStackEnergyDurabilityMixin`) | **Possible, not moved** | Mixins and Tetra classes by name: an add-on may ship mixins of its own, but this is a separate Tetra add-on in itself. Table rows that name these effects keep their other effects in Extras. |
| Tinkers' 1.7.10 materials from other mods' metals (`compat/tinkers/TinkersMetals1710`) | **Needs new API** R1, R3 | Sends Tinkers' IMC messages (`ImcHooks`, `FMLInterModComms` of the shim) at the right moment and needs the metal list from the ore dictionary. Calling `TConstructRegistry` directly at LOAD_COMPLETE is too late for IMC-time part registration; needs an IMC hook (R3). |
| Shared machine recipes: hub (`compat/machines/Crushing`, `Alloying`, `OwnItems`) | **Needs new API** R1, R3 | Uses `ImcHooks` and the ore dictionary to give each machine the recipes of the others. |
| Thermal Expansion, RotaryCraft adapters (`compat/thermalexpansion/*`, `rotarycraft/Grinder1710`) | **Needs new API** R1, R3 | The machine managers are reachable by name (`PulverizerManager`, ...), but the adapters read stacks and ore names of the shim. Straightforward once R1 and the stack conversion exist. |
| Ender IO machine merge (`compat/enderio/*`) | **Needs new API** R4 | Merges 1.7.10 recipes into 1.12.2 machines; needs version twins (R4) to map items between versions. |
| Tinkers smeltery merge 1.7.10 into 1.12.2 (`TinkersSmelteryMerge`, `SmelteryAlloys1710`) | **Needs new API** R4 | Same: item twins plus fluid mapping between versions. |
| Create alloying and crushing from other mods' machines (`compat/create/*`) | **Possible once the hub exists** | Writes Create recipes into a data pack (Extras can do that natively), but the recipes come from the machine hub above (R1, R3). |
| Same things across mods (`core/recipe/SameThings`, `SameThings1710`, `SameThings1122`, test) | **Needs new API** R5 | Shared tags are easy as data, but the fork rewrites every translated legacy recipe to accept them, in the core's recipe generation. |
| Version twins (`core/VersionTwins`, `version-twins.tsv`, hooks in `BlockBridge`, `LegacyLifecycle`) | **Needs loader/core access** | Intercepts block placement of the shim (`as1710`) and calls the core's recipe viewer bridge. No API can express "this block state reads as another"; see R4 for the data part that can. |
| Thaumcraft 4 + 6 merge (`compat/thaumcraft/Tc4*`, loader `ArcaneTableMerge`, `CrucibleInfusionMerge`, `FluxScrubberLink`, `WarpPoolMerge`, `ResearchSyncHooks`) | **Needs loader-level access** | The mechanics are spliced into Thaumcraft 6's classes by bytecode edits during jar translation. An add-on runs after translation. |
| Port fixes (`loader/.../compat/ports/*Fixes`, `compat/mods/ports/*Hooks`, ~35 mods) | **Needs loader-level access** | Each fix is an ASM edit of one method of a mod's class while the jar is translated (`PortFixes`). An add-on cannot patch jars during translation (a loader hook would be R6). |
| Pehkui and Sable patches (mixins) | **Left out** | They belong upstream (maintainer's decision). |
