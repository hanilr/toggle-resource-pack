package com.toggleresourcepack.handler;

import com.mojang.blaze3d.platform.InputConstants;
import com.toggleresourcepack.ToggleResourcePackMod;
import com.toggleresourcepack.screen.PackManagerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Loader-neutral creation and polling of the mod's key mappings. */
public final class SlotKeys {
    public static final String OPEN_GUI_KEY_NAME = "key.toggle-resource-pack.open_gui";

    private static Category category;

    private SlotKeys() {}

    public static String slotKeyName(int slot) {
        return "key.toggle-resource-pack.slot." + slot;
    }

    /** The shared Controls category; registered once because registering twice fails. */
    public static synchronized Category category() {
        if (category == null) {
            category = Category.register(Identifier.fromNamespaceAndPath(ToggleResourcePackMod.MOD_ID, "keys"));
        }
        return category;
    }

    public static List<KeyMapping> createSlotMappings(Category category) {
        List<KeyMapping> mappings = new ArrayList<>(ToggleResourcePackMod.SLOT_COUNT);
        for (int i = 0; i < ToggleResourcePackMod.SLOT_COUNT; i++) {
            mappings.add(new KeyMapping(
                    slotKeyName(i),
                    //? if >=26.3
                    InputConstants.Type.KEYBOARD,
                    //? if <26.3
                    //InputConstants.Type.KEYSYM,
                    InputConstants.UNKNOWN.getValue(),
                    category
            ));
        }
        return mappings;
    }

    public static KeyMapping createOpenGuiMapping(Category category) {
        return new KeyMapping(
                OPEN_GUI_KEY_NAME,
                //? if >=26.3
                InputConstants.Type.KEYBOARD,
                //? if <26.3
                //InputConstants.Type.KEYSYM,
                InputConstants.KEY_U,
                category
        );
    }

    public static void onClientTick(Minecraft client, List<KeyMapping> slots, KeyMapping openGui) {
        if (client.player == null) return;

        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).consumeClick()) {
                ResourcePackHandler.toggleSlot(i);
            }
        }

        if (openGui.consumeClick()) {
            client.setScreenAndShow(new PackManagerScreen());
        }
    }
}
