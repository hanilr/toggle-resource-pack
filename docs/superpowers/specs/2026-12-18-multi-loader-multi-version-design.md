# Multi-loader, multi-version support — design

Date: 2026-12-18
Status: approved by the project owner (approach and design)

## Intent and why

Toggle Resource Pack currently ships as a Fabric-only mod for a single Minecraft
version (26.4). Each Minecraft release has been handled as a manual port of the
whole project (see the `v26.3 support` and `v26.4 support` commits). The owner
wants the mod to be available on every mod loader and on every 26.x Minecraft
version, so that more players can use it and so that new versions stop costing a
full manual port.

## Goals

- Ship the mod for Fabric, NeoForge, and Forge (if Forge supports 26.x), and
  verify that the Fabric jar also runs on Quilt.
- Ship a jar for each of 26.1, 26.2, 26.3, and 26.4.
- Keep one source tree; loader-specific and version-specific code stays small.
- Keep all current features: 9 slot keybinds, GUI key (default U), JSON config,
  English and Turkish localization, optional ModMenu integration (Fabric/Quilt).

## Non-goals

- No new features and no behavior changes.
- No support for Minecraft versions older than 26.1.
- No dedicated Quilt port (Fabric jar is tested on Quilt instead).

## Anti-goals

- Duplicating the pack-toggling logic per loader or per version.
- A build that only works on one machine or needs manual steps per jar.

## Constraints

- Java 25 (Minecraft 26.x requirement).
- Today the code uses Fabric API for key registration and the client tick event,
  and ModMenu for the config screen entry.
- API differences between 26.x versions exist (26.3 changed `KeybindHandler` and
  `PackManagerScreen`).

## Approaches considered

1. **Multi-module split + Stonecutter (chosen).** `common`, `fabric`, `neoforge`,
   `forge` modules; Stonecutter generates one build per Minecraft version from a
   single source tree. Trade-off: more build setup up front, least duplication.
2. **Architectury-style abstraction layer.** Fewer hand-written loader modules,
   but adds a dependency whose 26.x support is uncertain and hides API changes.
3. **Separate branch per version/loader.** Simple to start, but every fix must be
   copied N times; this is the current pain, multiplied.

## Design

- `common`: pack toggling (`ResourcePackHandler`), config (`ModConfig`),
  notifications, and the manager screen. Only vanilla Minecraft APIs.
- Loader modules (`fabric`, `neoforge`, `forge`): entry point, keybind
  registration, client tick hook, and the config-screen hook. Thin adapters
  calling into `common`.
- Version differences are handled with small Stonecutter conditional blocks.
- Output jar naming: `toggle-resource-pack-<mod_version>-<loader>-mc<version>.jar`.
- README gets a supported loader/version table.
- Rollout order: (1) split the structure and get Fabric + NeoForge working on
  26.4, (2) add 26.1-26.3, (3) evaluate Forge, (4) test the Fabric jar on Quilt.

## Left to the builder / open items

- Confirm which loaders actually have stable 26.x releases (especially Forge) and
  the exact loader/API versions per Minecraft version.
- Choose NeoForge/Forge keybind and tick-event APIs per version.
- Decide whether CI/publishing is in scope (the publish workflow was removed
  earlier, so assume it is not).
