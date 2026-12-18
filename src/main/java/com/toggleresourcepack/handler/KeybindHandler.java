package com.toggleresourcepack.handler;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the mod's key mappings. Loader entry points call {@link #createMappings()},
 * register every returned mapping with their loader, and forward client ticks to
 * {@link #onClientTick(Minecraft)}.
 */
public class KeybindHandler {
    private static final List<KeyMapping> slotBindings = new ArrayList<>();
    private static KeyMapping openGuiBinding;

    public static List<KeyMapping> getSlotBindings() {
        return slotBindings;
    }

    /** Creates the slot and GUI mappings once and returns all of them for loader registration. */
    public static List<KeyMapping> createMappings() {
        slotBindings.clear();
        slotBindings.addAll(SlotKeys.createSlotMappings(SlotKeys.category()));
        openGuiBinding = SlotKeys.createOpenGuiMapping(SlotKeys.category());

        List<KeyMapping> all = new ArrayList<>(slotBindings);
        all.add(openGuiBinding);
        return all;
    }

    public static void onClientTick(Minecraft client) {
        SlotKeys.onClientTick(client, slotBindings, openGuiBinding);
    }
}
