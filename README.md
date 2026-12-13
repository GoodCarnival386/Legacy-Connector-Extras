# Legacy Connector Extras

Optional extras for [Legacy Connector](https://github.com/KyleBeep/Legacy-Connector), the mod that runs old Forge mods on NeoForge 1.21.1.
Extras holds things that are a bit too much for the main mod and better as an optional download: you install it only if you want them.

**Extras is optional.** Legacy Connector works fully without it. With Extras installed, every feature has its own switch and is off unless the mods
it is for are in your pack; with the master switch off the game is exactly as without Extras.

## Requirements

- Minecraft 1.21.1 with NeoForge 21.1 or newer
- [Legacy Connector](https://github.com/KyleBeep/Legacy-Connector) 0.5.6 or newer (required; Extras loads after it)

## Install

Put the Extras jar into the `mods` folder next to the Legacy Connector jar and start the game. Remove it again at any time; nothing in your worlds
depends on it unless a feature below says so.

## Features

No features are included yet; the first ones are being moved over from work by maxgamer134. Planned (not available yet, not in the table):

- Tetra materials for other mods' metals, gems and stones
- Tinkers' Construct 1.7.10 materials from other mods' metals
- Shared machine recipes (alloying and crushing across Thermal Expansion, RotaryCraft, Ender IO, Tinkers' smeltery and Create)
- Thaumcraft 4 and 6 shared content, one mod in two versions

Each feature will get a row here: what it changes, its config key and its default. The table is checked against the code by a unit test.

<!-- features:start -->
| Config key | What it changes | Needs mods | Default |
| --- | --- | --- | --- |
<!-- features:end -->

## Turning features on and off

The config file is `config/legacyconnector_extras-common.toml` (created on first start). It has a master switch, `enabled` (`false`: Extras does
nothing), and one switch per feature under `[features]`. In game you can also use Mods > Legacy Connector Extras > Config.
Changes apply on the next game start: features register their content while the game loads, so the config comment of each says if a restart is needed.

## Compatibility

Extras uses only the public Legacy Connector addon API (`org.kylepitcock.legacyconnector.api`), so it follows Legacy Connector's API promise:
it does not touch the internals of the main mod. Features whose target mods are missing do nothing.

## Reporting problems

Open an issue at <https://github.com/KyleBeep/Legacy-Connector-Extras/issues> with your `latest.log` and the list of mods. Say whether it
also happens with Extras' master switch off (then it is a Legacy Connector issue).

## Building from source

Needs JDK 21 and the Legacy Connector addon API jar:

1. In a Legacy Connector checkout run `./gradlew apiJar`; it writes `build/dist/legacyconnector-api-<version>.jar`.
2. In this repository run `./gradlew build -PlegacyApiJar=/path/to/legacyconnector-api-<version>.jar` (or copy the jar into `libs/`, which is gitignored).

The API jar is only compiled against, never bundled. `./gradlew test` runs the checks that keep the feature registry, the config keys and this README in step.

## Credits and license

Carried-over features come from work by [maxgamer134](https://github.com/maxgamer134) (MIT), credited per feature above and in the file headers.
Legacy Connector by KyleBeep. Extras is MIT licensed, see `LICENSE`.
