# Toggle Resource Pack

A client-side mod that lets you toggle resource packs on/off with keybinds.  
No more digging through the vanilla resource pack menu every time you want to switch packs!

## Supported versions

| Minecraft | Fabric | NeoForge | Forge |
|-----------|:------:|:--------:|:-----:|
| 26.1.2 | ✅ | ✅ | ✅ |
| 26.2 | ✅ | ✅ | ✅ |
| 26.3 | ✅ | ✅ | ✅ |
| 26.4 (Fabric also 26.4.1) | ✅ | ✅ | ✅ |

Only the exact versions above are built and declared compatible. 26.1 and 26.1.1 are not supported.

**Quilt:** not supported. Quilt has no Quilted Fabric API for 26.x yet, and this mod needs Fabric API on Fabric.

Every jar is built for exactly one loader and one Minecraft version. Pick the file named
`toggle-resource-pack-<mod version>-<loader>-mc<minecraft version>.jar`.

## Features

- **9 assignable slots** — bind a resource pack to any slot and toggle it with a key press
- **In-game GUI** — manage all bindings, see which packs are ON/OFF, which slot they occupy
- **Keybind-driven** — toggle any bound pack without opening the GUI
- **Persistent configuration** — bindings survive restarts (JSON)
- **Mod list config button** — opens the same GUI (ModMenu on Fabric, the built-in mod list on NeoForge and Forge)
- **Localization** — English & Turkish included

## Installation

1. Install the loader for your Minecraft version:
   - **Fabric:** Fabric Loader 0.20.1+ and the matching Fabric API
   - **NeoForge:** the NeoForge build for your Minecraft version
   - **Forge:** the Forge build for your Minecraft version
2. Place the matching jar in your `mods/` folder
3. Launch the game

ModMenu is optional and only used on Fabric.

## Usage

1. Press **U** (default) to open the GUI — rebindable in Controls menu
2. In the GUI:
   - Click **Bind** on an unbound pack to assign it to the first free slot
   - Click **ON/OFF** to toggle the pack
   - Click **✕** (red) to unbind the pack from its slot
3. Press the key assigned to a slot to toggle that pack without opening the GUI

Alternatively, open the mod's config screen from the mod list.

## Keybinds

Slot keybinds appear in Controls as `key.toggle-resource-pack.slot.X` (X = 0–8).  
None are bound by default — you must assign keys yourself.  
The GUI key defaults to **U**.

## Configuration

Bindings are stored in `toggle-resource-pack.json` inside the loader's `config/` folder.
The file format is the same on every loader.

## Build

Requires Java 25. The project uses [Stonecutter](https://stonecutter.kikugie.dev/): one source tree, one
Gradle subproject per Minecraft version and loader, named `<minecraft version>-<loader>`.

```bash
JAVA_HOME=/path/to/java25 ./gradlew :26.4-fabric:build     # one target
JAVA_HOME=/path/to/java25 ./gradlew :26.4-neoforge:build
JAVA_HOME=/path/to/java25 ./gradlew :26.4-forge:build
```

Output: `versions/<minecraft version>-<loader>/build/libs/toggle-resource-pack-<mod version>-<loader>-mc<minecraft version>.jar`

Build targets: `26.1.2`, `26.2`, `26.3`, `26.4`, each with `fabric`, `neoforge`, and `forge`.
Versions, loader versions, and compatibility ranges live in `stonecutter.properties.toml`.
Code that differs between loaders or Minecraft versions uses Stonecutter comments (`//? if fabric {`, `//? if >=26.4 {`).
The first build of each Forge and NeoForge target downloads and prepares Minecraft, which can take several minutes.

## Localization

- English (`en_us`) — default
- Turkish (`tr_tr`)

Add new languages by placing a JSON file in `src/main/resources/assets/toggle-resource-pack/lang/`.

## License

MIT — see [LICENSE](LICENSE).
