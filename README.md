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

Only metal and gem materials of modern-style items are available so far; the rest is planned (see below). Every feature has its own switch
and is checked against this table by a unit test.

<!-- features:start -->
| Config key | What it changes | Needs mods | Default |
| --- | --- | --- | --- |
| `tetra_materials` | Adds Tetra materials (with hand-tuned stats, tint and names) for other mods' metals and gems, found as items named `x_ingot` / `x_gem`. Metals Tetra already has are left alone. Needs a game restart. | Tetra | on |
<!-- features:end -->

**Status:** early. `tetra_materials` compiles and its unit tests pass, but it has not been tested in a game yet.

Not available yet, and why: [docs/feasibility.md](docs/feasibility.md) says which features can live here, and [docs/api-requests.md](docs/api-requests.md) lists what Legacy Connector's addon API still has to offer.

- Tetra materials and Tinkers' Construct 1.7.10 materials for metals that old mods only list in the legacy ore dictionary
- Shared machine recipes (alloying and crushing across Thermal Expansion, RotaryCraft, Ender IO, Tinkers' smeltery and Create)
- Thaumcraft 4 and 6 shared content, one mod in two versions (needs loader-level access, see [docs/feasibility.md](docs/feasibility.md))

The tuning of the Tetra materials is explained in [docs/Tetra-Material-Tuning.md](docs/Tetra-Material-Tuning.md).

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

The Tetra materials feature, its stats table and the tuning guide are carried over from work by [maxgamer134](https://github.com/maxgamer134) (MIT), credited in the file headers.
Legacy Connector by KyleBeep. Extras is MIT licensed, see `LICENSE`.
