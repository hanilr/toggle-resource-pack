package com.toggleresourcepack.config;

import com.toggleresourcepack.platform.Platforms;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModConfigTest {
    private Path configFile;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        Platforms.set(() -> tempDir);
        ModConfig.resetForTests();
        configFile = tempDir.resolve("toggle-resource-pack.json");
    }

    @Test
    void missingFileCreatesEmptyConfigAndWritesFile() {
        ModConfig config = ModConfig.getInstance();

        assertTrue(config.bindings.isEmpty());
        assertTrue(Files.exists(configFile));
    }

    @Test
    void emptyFileYieldsEmptyConfig() throws IOException {
        Files.writeString(configFile, "");

        assertTrue(ModConfig.getInstance().bindings.isEmpty());
    }

    @Test
    void malformedJsonYieldsEmptyConfig() throws IOException {
        Files.writeString(configFile, "{not json");

        assertTrue(ModConfig.getInstance().bindings.isEmpty());
    }

    @Test
    void setBindingReplacesExistingSlot() {
        ModConfig config = ModConfig.getInstance();

        config.setBinding(2, "a");
        config.setBinding(2, "b");

        assertEquals(Optional.of("b"), config.findPackBySlot(2));
        assertEquals(1, config.bindings.size());
    }

    @Test
    void nextFreeSlotSkipsUsedAndReturnsMinusOneWhenFull() {
        ModConfig config = ModConfig.getInstance();
        for (int i = 0; i < 9; i++) {
            config.setBinding(i, "pack" + i);
        }
        assertEquals(-1, config.nextFreeSlot());

        config.removeBySlot(0);
        assertEquals(0, config.nextFreeSlot());
    }

    @Test
    void roundTripPersists() {
        ModConfig.getInstance().setBinding(4, "x");

        ModConfig.resetForTests();
        ModConfig.load();

        assertEquals(Optional.of(4), ModConfig.getInstance().findSlot("x"));
    }
}
