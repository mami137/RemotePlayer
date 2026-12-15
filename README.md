# RemotePlayer

Take control of other players and mobs in real time using craftable **Control Tablets**.

Supports **Minecraft 1.20 – 26.3** on **Fabric**, **NeoForge** and **Forge** (Forge: 1.20 – 1.20.4), built from a single codebase with [Stonecutter](https://stonecutter.kikugie.dev/) and [Architectury Loom](https://github.com/architectury/architectury-loom).

- **Modrinth:** https://modrinth.com/mod/remoteplayer
- **CurseForge:** https://www.curseforge.com/minecraft/mc-mods/remoteplayer


## Features

- Full remote control: movement, mining, building, combat, eating, item use
- Mob control with special abilities (Creeper explosion, Ghast fireball, Enderman teleport…)
- Chat & commands sent as the controlled target
- Inventory access and item transfer (MK-III+)
- Protective shield around the controller's real body
- Chunk loading around the controlled target
- In-game config screen (Mod Menu / NeoForge / Forge mods list)
- English & Turkish translations

## Tablet Tiers (default values)

| Tablet | Max Targets | Control Time | Cooldown | Durability | Inventory Transfer | Shield |
|---|---|---|---|---|---|---|
| MK-I | 1 | 20s | 4m 30s | 7 | ❌ | ❌ |
| MK-II | 3 | 25s | 4m | 10 | ❌ | ❌ |
| MK-III | 5 | 30s | 3m | 15 | ✅ | 10s |
| MK-IV | Unlimited | Unlimited | None | Unbreakable | ✅ | Unlimited |

## Project Layout

```
src/main/java        Shared source (version/loader differences via //? if comments)
src/main/resources   Assets, data, loader metadata templates
versions/<target>/   Per-target gradle.properties (MC range, loader & dependency versions)
build.gradle.kts     Central build script applied to every target
settings.gradle.kts  List of Stonecutter targets
```

### Build Targets

| Target | Covers |
|---|---|
| `1.20.1-fabric`, `1.20.1-forge` | 1.20 – 1.20.1 |
| `1.20.4-fabric`, `1.20.4-forge`, `1.20.4-neoforge` | 1.20.2 – 1.20.4 |
| `1.20.6-fabric`, `1.20.6-neoforge` | 1.20.5 – 1.20.6 |
| `1.21.1-fabric`, `1.21.1-neoforge` | 1.21 – 1.21.1 |
| `1.21.4-fabric`, `1.21.4-neoforge` | 1.21.2 – 1.21.4 |
| `1.21.5-fabric`, `1.21.5-neoforge` | 1.21.5 |
| `1.21.8-fabric`, `1.21.8-neoforge` | 1.21.6 – 1.21.8 |
| `1.21.11-fabric` | 1.21.9 – 1.21.11 |
| `1.21.10-neoforge` | 1.21.9 – 1.21.10 |
| `1.21.11-neoforge` | 1.21.11 |
| `26.1.2-fabric-neoforge` | 26.1 – 26.1.2 (single JAR for Fabric + NeoForge) |
| `26.2-fabric-neoforge` | 26.2 (single JAR for Fabric + NeoForge) |
| `26.3-fabric-neoforge` | 26.3 (single JAR for Fabric + NeoForge) |

## Building

Requirements:
- **JDK 21** for targets up to 1.21.11
- **JDK 25** for 26.x targets

```bash
# Build a single target
./gradlew :1.21.11-fabric:build

# Build all pre-26.x targets (JDK 21)
./gradlew :1.20.1-fabric:build :1.20.1-forge:build :1.20.4-fabric:build ...

# Build 26.x targets (JDK 25)
./gradlew :26.1.2-fabric-neoforge:build :26.2-fabric-neoforge:build :26.3-fabric-neoforge:build
```

Output JARs are placed in `versions/<target>/build/libs/`.

The active (editable) Stonecutter version is `1.21.11-fabric`. To switch your IDE to another target use the Stonecutter tasks, e.g. `./gradlew "Set active project to 1.20.1-forge"`.

## Dependencies

- [Architectury API](https://modrinth.com/mod/architectury-api) (required)
- [Fabric API](https://modrinth.com/mod/fabric-api) (required on Fabric)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional, Fabric)

## License

[MIT](LICENSE)
