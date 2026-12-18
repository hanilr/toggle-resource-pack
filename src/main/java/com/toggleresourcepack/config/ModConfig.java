package com.toggleresourcepack.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.toggleresourcepack.ToggleResourcePackMod;
import com.google.gson.JsonSyntaxException;
import com.toggleresourcepack.platform.Platforms;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ModConfig {
    private static final String FILE_NAME = "toggle-resource-pack.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig INSTANCE;

    public List<PackBinding> bindings = new ArrayList<>();

    public static ModConfig getInstance() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }

    private static Path configPath() {
        return Platforms.get().configDir().resolve(FILE_NAME);
    }

    /** Clears the cached instance so the next access reloads from disk. */
    static void resetForTests() {
        INSTANCE = null;
    }

    public static void load() {
        Path configPath = configPath();
        if (Files.exists(configPath)) {
            try {
                String json = Files.readString(configPath);
                Type type = new TypeToken<ModConfig>() {}.getType();
                INSTANCE = GSON.fromJson(json, type);
                if (INSTANCE == null) {
                    INSTANCE = new ModConfig();
                }
            } catch (IOException | JsonSyntaxException e) {
                ToggleResourcePackMod.LOGGER.error("Failed to load config: {}", e.getMessage());
                INSTANCE = new ModConfig();
            }
        } else {
            INSTANCE = new ModConfig();
            save();
        }
    }

    public static void save() {
        try {
            Path configPath = configPath();
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            ToggleResourcePackMod.LOGGER.error("Failed to save config: {}", e.getMessage());
        }
    }

    public void setBinding(int slotIndex, String packId) {
        removeBySlot(slotIndex);
        bindings.add(new PackBinding(packId, slotIndex));
        save();
    }

    public void removeBySlot(int slotIndex) {
        bindings.removeIf(b -> b.slotIndex == slotIndex);
        save();
    }

    public void removeByPack(String packId) {
        bindings.removeIf(b -> b.packId.equals(packId));
        save();
    }

    public Optional<Integer> findSlot(String packId) {
        return bindings.stream()
                .filter(b -> b.packId.equals(packId))
                .map(b -> b.slotIndex)
                .findFirst();
    }

    public Optional<String> findPackBySlot(int slotIndex) {
        return bindings.stream()
                .filter(b -> b.slotIndex == slotIndex)
                .map(b -> b.packId)
                .findFirst();
    }

    public int nextFreeSlot() {
        for (int i = 0; i < ToggleResourcePackMod.SLOT_COUNT; i++) {
            int idx = i;
            if (bindings.stream().noneMatch(b -> b.slotIndex == idx)) {
                return i;
            }
        }
        return -1;
    }

    public static class PackBinding {
        public String packId;
        public int slotIndex;

        public PackBinding() {}

        public PackBinding(String packId, int slotIndex) {
            this.packId = packId;
            this.slotIndex = slotIndex;
        }
    }
}
