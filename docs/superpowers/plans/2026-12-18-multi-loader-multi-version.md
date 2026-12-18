# Multi-loader, multi-version support Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship Toggle Resource Pack for Fabric, NeoForge, and Forge (if it supports 26.x), on Minecraft 26.1, 26.2, 26.3, and 26.4, with the Fabric jar verified on Quilt.

**Architecture:** One source tree. Loader-neutral code (pack toggling, config, screen, keybind creation and polling) is shared. Thin per-loader adapters handle entry point, key registration, tick hook, config dir, and config-screen hook. Stonecutter generates one build per Minecraft version; small conditional blocks absorb API differences between 26.x versions.

**Tech Stack:** Java 25, Gradle 9.8 (wrapper already present), Fabric Loom (`net.fabricmc.fabric-loom`), NeoForge (ModDevGradle), Stonecutter, JUnit 5 for the one unit-testable class.

**Spec:** `docs/superpowers/specs/2026-12-18-multi-loader-multi-version-design.md`

## Global Constraints

- Java 25 for compile and runtime (`options.release = 25`).
- Mod id stays `toggle-resource-pack`; config file stays `toggle-resource-pack.json` in the loader's config dir, so existing users keep their bindings.
- Translation keys stay unchanged (`key.toggle-resource-pack.slot.0`..`8`, `key.toggle-resource-pack.open_gui`, category `toggle-resource-pack:keys`) so existing key assignments survive.
- 9 slots, GUI key default `U`, slot keys unbound by default.
- Supported Minecraft versions: 26.1, 26.2, 26.3, 26.4. No older versions.
- Jar name: `toggle-resource-pack-<mod_version>-<loader>-mc<version>.jar`.
- Never delete existing code comments; code, comments, docs, and commit messages in English.
- No behavior changes or new features.
- No Quilt-specific port; Fabric jar is smoke-tested on Quilt.

## Review Focus

- Existing user with an old `toggle-resource-pack.json` and key assignments upgrades: bindings and keys must still work.
- Config file missing, empty (`""`), or malformed JSON on first launch: mod must start with an empty config, not crash.
- A bound pack id no longer installed: toggle shows the "not found" notification, no exception.
- Loader without ModMenu (NeoForge, Forge): mod still loads; GUI is reachable via the GUI key and the loader's own mod-config screen entry.
- Toggling while a reload is already running (`isLoading`) must be ignored on every loader and version.

---

### Task 0: Lock loader and Minecraft versions (research)

**Files:**
- Create: `docs/superpowers/specs/2026-12-18-version-matrix.md`

**Interfaces:**
- Produces: a table of, per Minecraft version (26.1, 26.2, 26.3, 26.4): exact Fabric Loader, Fabric API, NeoForge, Forge (or "unsupported"), ModMenu versions, and the exact patch versions (for example 26.1.2). Later tasks read their version numbers from here.

- [ ] **Step 1:** Look up each value on the official sources (fabricmc.net/develop, neoforged.net, files.minecraftforge.net, Modrinth for ModMenu). Record the source URL per row.
- [ ] **Step 2:** Decide Forge: if no stable Forge build exists for a version, mark it "unsupported" and Task 6 skips that version. Record the decision in the table.
- [ ] **Step 3:** Clone or read the official Stonecutter multi-loader template (`codeberg.org/stonecutter/template-multiloader`) and record in the same document which of its files Task 2 will copy (settings, `stonecutter.gradle.kts`, per-loader `build.gradle.kts`).
- [ ] **Step 4:** Commit: `git add docs/superpowers/specs/2026-12-18-version-matrix.md && git commit -m "add loader and version matrix"`

### Task 1: Platform abstraction and config tests

Removes the only non-Fabric-API Fabric dependency from shared code (`FabricLoader.getConfigDir()` in `ModConfig`) and gives the project its first tests.

**Files:**
- Create: `src/main/java/com/toggleresourcepack/platform/Platform.java`
- Modify: `src/main/java/com/toggleresourcepack/config/ModConfig.java`
- Modify: `src/main/java/com/toggleresourcepack/ToggleResourcePackMod.java`
- Modify: `build.gradle` (add JUnit 5 test dependency and `test { useJUnitPlatform() }`)
- Test: `src/test/java/com/toggleresourcepack/config/ModConfigTest.java`

**Interfaces:**
- Produces: `public interface Platform { Path configDir(); }` and `public final class Platforms { public static void set(Platform p); public static Platform get(); }` in `com.toggleresourcepack.platform`. `ModConfig` resolves its file as `Platforms.get().configDir().resolve("toggle-resource-pack.json")` lazily at load/save time (not in a static initializer).
- Produces: `ModConfig.load()` and `ModConfig.getInstance()` unchanged in signature.

- [ ] **Step 1: Write failing tests** in `ModConfigTest`, using a `@TempDir` registered through `Platforms.set(() -> tempDir)` and resetting `ModConfig`'s instance between tests via a package-private `ModConfig.resetForTests()`:
  - `missingFileCreatesEmptyConfigAndWritesFile`: after `getInstance()`, `bindings` is empty and the file exists.
  - `emptyFileYieldsEmptyConfig`: file content `""` → `bindings` empty, no exception.
  - `malformedJsonYieldsEmptyConfig`: file content `{not json` → `bindings` empty, no exception.
  - `setBindingReplacesExistingSlot`: `setBinding(2,"a")` then `setBinding(2,"b")` → `findPackBySlot(2)` is `Optional.of("b")` and exactly one binding.
  - `nextFreeSlotSkipsUsedAndReturnsMinusOneWhenFull`: with slots 0..8 bound, `nextFreeSlot()` is `-1`; with slot 0 unbound it is `0`.
  - `roundTripPersists`: `setBinding(4,"x")`, `resetForTests()`, `load()` → `findSlot("x")` is `Optional.of(4)`.
- [ ] **Step 2:** Run `./gradlew test` — expect compilation failure (Platform missing).
- [ ] **Step 3:** Implement `Platform`/`Platforms`, change `ModConfig` to use it, make malformed JSON (`JsonSyntaxException`) fall back to an empty config and log the error. In `ToggleResourcePackMod.onInitializeClient` call `Platforms.set(() -> FabricLoader.getInstance().getConfigDir())` before `ModConfig.getInstance()`.
- [ ] **Step 4:** Run `./gradlew test build` — expect all tests PASS and the jar builds.
- [ ] **Step 5:** Commit: `git add -A src build.gradle && git commit -m "abstract config dir behind Platform and add config tests"`

### Task 2: Multi-module + Stonecutter build, Fabric on 26.4

**Files:**
- Modify: `settings.gradle`, `build.gradle`, `gradle.properties`
- Create: `stonecutter.gradle.kts` (or `.gradle`, matching the template copied in Task 0), `common/build.gradle`, `fabric/build.gradle`
- Move: `src/main/java/...` shared classes into `common/src/main/java/...`; `ToggleResourcePackMod` Fabric entry point and `integration/ModMenuIntegration` into `fabric/src/main/java/...`; `fabric.mod.json` into `fabric/src/main/resources/`; `assets/` and `lang/` into `common/src/main/resources/`
- Modify: `.gitignore` if the template needs extra entries

**Interfaces:**
- Consumes: `Platform`/`Platforms` from Task 1.
- Produces: `./gradlew :fabric:build` (for the active version, 26.4) emitting `toggle-resource-pack-<mod_version>-fabric-mc26.4.jar`. Shared code lives in `common` and has no `net.fabricmc` imports except through the adapters listed in Task 3.

- [ ] **Step 1:** Use `git mv` for every move so history is kept. Copy the Stonecutter and module scaffolding noted in Task 0 step 3; set the version list to `26.4` only for now.
- [ ] **Step 2:** Move per-version values (Minecraft, Fabric Loader, Fabric API, ModMenu) out of `gradle.properties` into the per-version property files the template uses, taking the values from the Task 0 matrix.
- [ ] **Step 3:** Run `./gradlew :fabric:build` — expect BUILD SUCCESSFUL and the jar named per Global Constraints. Run `./gradlew test` — expect Task 1 tests still PASS.
- [ ] **Step 4:** Run `./gradlew :fabric:runClient`, open a world, press `U`: the manager screen opens; bind and toggle a pack; confirm the chat notification. Expected: identical to the pre-refactor behavior.
- [ ] **Step 5:** Commit: `git add -A && git commit -m "restructure into common and fabric modules with Stonecutter"`

### Task 3: Loader-neutral keybind core

**Files:**
- Create: `common/src/main/java/com/toggleresourcepack/handler/SlotKeys.java`
- Modify: `common/.../handler/KeybindHandler.java` (becomes the shared part), `fabric/.../ToggleResourcePackMod.java`
- Test: `common/src/test/java/com/toggleresourcepack/handler/SlotKeysTest.java`

**Interfaces:**
- Produces in `SlotKeys`:
  - `public static List<KeyMapping> createSlotMappings(KeyMapping.Category category)` — returns 9 mappings named `key.toggle-resource-pack.slot.<i>`, type `InputConstants.Type.KEYBOARD`, key `InputConstants.UNKNOWN`.
  - `public static KeyMapping createOpenGuiMapping(KeyMapping.Category category)` — name `key.toggle-resource-pack.open_gui`, default `InputConstants.KEY_U`.
  - `public static void onClientTick(Minecraft client, List<KeyMapping> slots, KeyMapping openGui)` — if `client.player == null` return; for each slot with `consumeClick()` call `ResourcePackHandler.toggleSlot(i)`; if `openGui.consumeClick()` open `PackManagerScreen`.
  - `public static KeyMapping.Category category()` — `Category.register(Identifier.fromNamespaceAndPath("toggle-resource-pack","keys"))`, created once.
- The Fabric adapter calls these and registers via `KeyMappingHelper.registerKeyMapping` and `ClientTickEvents.END_CLIENT_TICK`.

- [ ] **Step 1: Write failing test** `slotMappingNamesAndDefaults`: `createSlotMappings(category)` has size 9, names `key.toggle-resource-pack.slot.0..8`; `createOpenGuiMapping(category).getDefaultKey()` equals `InputConstants.KEY_U`. (If constructing `KeyMapping` outside a running client is not possible in a unit test on 26.x, replace with a build-time check that the names are generated from one constant list, and cover the behavior in Step 4 manually; record which was chosen.)
- [ ] **Step 2:** Run `./gradlew :common:test` — expect FAIL (class missing).
- [ ] **Step 3:** Implement `SlotKeys`, reduce Fabric `KeybindHandler` registration to the adapter calls.
- [ ] **Step 4:** Run `./gradlew test :fabric:runClient`; verify slot keys appear in Controls under the `toggle-resource-pack` category with the same names, and `U` opens the screen.
- [ ] **Step 5:** Commit: `git add -A && git commit -m "extract loader-neutral keybind core"`

### Task 4: NeoForge module on 26.4

**Files:**
- Create: `neoforge/build.gradle`, `neoforge/src/main/java/com/toggleresourcepack/neoforge/ToggleResourcePackNeoForge.java`, `neoforge/src/main/resources/META-INF/neoforge.mods.toml`
- Modify: `settings.gradle` (include `neoforge`)

**Interfaces:**
- Consumes: `SlotKeys.createSlotMappings`, `createOpenGuiMapping`, `onClientTick`, `category()`; `Platforms.set`.
- Produces: `./gradlew :neoforge:build` emitting `toggle-resource-pack-<mod_version>-neoforge-mc26.4.jar`.

- [ ] **Step 1:** Implement `@Mod("toggle-resource-pack")` client class: set `Platforms` to `FMLPaths.CONFIGDIR.get()`, register mappings on the NeoForge key-mapping registration event, call `SlotKeys.onClientTick` from the client tick event, and register `IConfigScreenFactory` returning `new PackManagerScreen()` through `ModLoadingContext` so the mod list's config button works (replaces ModMenu).
- [ ] **Step 2:** Write `neoforge.mods.toml` with mod id, version `${mod_version}`, dependency on `minecraft` and `neoforge` ranges from the Task 0 matrix; expand it in `processResources` like `fabric.mod.json`.
- [ ] **Step 3:** Run `./gradlew :neoforge:build` — expect BUILD SUCCESSFUL.
- [ ] **Step 4:** Run `./gradlew :neoforge:runClient`: Controls shows 9 slot keys plus GUI key; `U` opens the screen; the mod list config button opens it; toggling a pack works; an old `toggle-resource-pack.json` copied into `config/` is honored.
- [ ] **Step 5:** Commit: `git add -A && git commit -m "add NeoForge module for 26.4"`

### Task 5: Add 26.1, 26.2, and 26.3

**Files:**
- Modify: Stonecutter version list and per-version property files (values from the Task 0 matrix)
- Modify: shared and adapter sources only where a version fails to compile, using Stonecutter conditionals

**Interfaces:**
- Consumes: everything above. Produces: `./gradlew build` (all versions, Fabric and NeoForge) emitting 8 jars.

- [ ] **Step 1:** Add 26.3 first (smallest known delta: `InputConstants.Type.KEYBOARD` already used). Run `./gradlew "Set active project to 26.3"` per the Stonecutter docs, then `:fabric:build :neoforge:build`.
- [ ] **Step 2:** For each compile error, wrap only the differing lines in a Stonecutter version conditional. Known difference to expect: `PackManagerScreen.extractRenderState` and `extractContent` signatures changed between 26.3 and 26.4 (commit `57b542f`); the `<=26.3` branch keeps `(extractor, mouseX, mouseY, delta)` and `(extractor, mouseX, mouseY, hovered, delta)`.
- [ ] **Step 3:** Repeat Steps 1-2 for 26.2, then 26.1.
- [ ] **Step 4:** Run `./gradlew build`; expect BUILD SUCCESSFUL and 8 jars named per Global Constraints. Run `:fabric:runClient` and `:neoforge:runClient` on each version for the manual check from Task 4 Step 4 (at minimum: launch, open screen, toggle one pack).
- [ ] **Step 5:** Commit per version: `git add -A && git commit -m "support 26.3"` (and 26.2, 26.1).

### Task 6: Forge module (only where Task 0 says supported)

**Files:**
- Create: `forge/build.gradle`, `forge/src/main/java/com/toggleresourcepack/forge/ToggleResourcePackForge.java`, `forge/src/main/resources/META-INF/mods.toml`
- Modify: `settings.gradle`, Stonecutter version/loader mapping

**Interfaces:**
- Consumes: the same `SlotKeys` and `Platforms` API as Task 4. Produces: `toggle-resource-pack-<mod_version>-forge-mc<version>.jar` for each supported version.

- [ ] **Step 1:** If Task 0 marked Forge unsupported for every 26.x version, stop here, document it in the README support table, and skip the rest of this task.
- [ ] **Step 2:** Implement the Forge entry point mirroring Task 4 using Forge's key-mapping, client-tick, and config-screen-factory APIs.
- [ ] **Step 3:** Run `./gradlew :forge:build` and the manual check from Task 4 Step 4 on each supported version.
- [ ] **Step 4:** Commit: `git add -A && git commit -m "add Forge module"`

### Task 7: Quilt smoke test, docs, and release hygiene

**Files:**
- Modify: `README.md`, `fabric/src/main/resources/fabric.mod.json` (only if Quilt needs a dependency tweak)

**Interfaces:**
- Produces: README with a loader/version support table, build instructions per loader, and the jar naming scheme.

- [ ] **Step 1:** Install Quilt Loader and Quilt Fabric API (QFAPI) for 26.4 in a throwaway profile, drop in the Fabric 26.4 jar, launch, and check keys, the GUI, and a pack toggle. Record the result (works, or the exact failure) in the README support table.
- [ ] **Step 2:** Update `README.md`: supported loaders and Minecraft versions table, installation per loader, build command (`./gradlew build`, jars in each module's `build/libs`), mention the config file location per loader. Keep the Localization and License sections.
- [ ] **Step 3:** Run `./gradlew clean build` — expect BUILD SUCCESSFUL and the full jar set.
- [ ] **Step 4:** Commit: `git add README.md fabric && git commit -m "document multi-loader support and Quilt compatibility"`
