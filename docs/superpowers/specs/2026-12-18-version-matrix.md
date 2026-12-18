# Loader and version matrix

Collected 2026-12-18 from official Maven/API endpoints (Fabric meta and Maven,
NeoForged Maven, Minecraft Forge Maven, Modrinth API for ModMenu).

| Minecraft (build target) | Compat range | Fabric Loader | Fabric API | NeoForge | Forge | ModMenu |
|---|---|---|---|---|---|---|
| 26.1.2 (covers 26.1, 26.1.1, 26.1.2) | `>=26.1 <26.2` | 0.20.1 | 0.155.5+26.1.2 | 26.1.2.130 | 26.1.2-64.1.7 | 18.1.0-beta.2 |
| 26.2 | `~26.2` | 0.20.1 | 0.161.2+26.2 | 26.2.0.95 | 26.2-65.1.9 | 20.0.5 |
| 26.3 | `~26.3` | 0.20.1 | 0.170.0+26.3 | 26.3.0.119 | 26.3-66.1.12 | 21.0.3 |
| 26.4 (covers 26.4, 26.4.1 on Fabric) | `~26.4` | 0.20.1 | 0.169.3+26.4 (current, known good) | 26.4.0.34-beta | 26.4-67.0.7 | 22.0.0-rc.1 |

Sources: meta.fabricmc.net, maven.fabricmc.net, maven.neoforged.net/releases,
maven.minecraftforge.net, api.modrinth.com/v2/project/modmenu/version.

## Findings

- Forge has builds for every 26.x version, so Forge is in scope (not "unsupported").
- 26.4.1 exists (Fabric API 0.170.0+26.4.1, NeoForge 26.4.1.0-beta, Forge 26.4.1-68.0.0). It is
  not a separate target; Fabric's `~26.4` range covers it.
- Official Stonecutter template (codeberg.org/stonecutter/template-multiloader) uses ONE shared
  `src/main` tree with loader conditionals (`//? if fabric`), versions declared in
  `settings.gradle.kts`, per-loader build scripts `build.fabric.gradle.kts` /
  `build.neoforge.gradle.kts`, and properties in `stonecutter.properties.toml`. It has no Forge.
- Files Task 2 copies from the template: `settings.gradle.kts`, `stonecutter.gradle.kts`,
  `stonecutter.properties.toml`, `build.fabric.gradle.kts`, `build.neoforge.gradle.kts`,
  `gradle.properties`. Plugins: `dev.kikugie.stonecutter` 0.10, `dev.kikugie.loom-back-compat`
  0.4.3, `net.neoforged.moddev` 2.0.148.
