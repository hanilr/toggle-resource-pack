package com.toggleresourcepack.handler;

import com.mojang.blaze3d.platform.InputConstants;
import com.toggleresourcepack.ToggleResourcePackMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class KeybindHandler {
    private static final Identifier CATEGORY_ID = Identifier.fromNamespaceAndPath(ToggleResourcePackMod.MOD_ID, "keys");
    private static final Category CATEGORY = Category.register(CATEGORY_ID);
    private static final int SLOT_COUNT = ToggleResourcePackMod.SLOT_COUNT;
    private static final List<KeyMapping> slotBindings = new ArrayList<>(SLOT_COUNT);
    private static KeyMapping openGuiBinding;

    public static List<KeyMapping> getSlotBindings() {
        return slotBindings;
    }

    public static void register() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            String keyName = "key.toggle-resource-pack.slot." + i;
            KeyMapping mapping = new KeyMapping(
                    keyName,
                    InputConstants.Type.KEYSYM,
                    InputConstants.UNKNOWN.getValue(),
                    CATEGORY
            );
            KeyMappingHelper.registerKeyMapping(mapping);
            slotBindings.add(mapping);
        }

        openGuiBinding = new KeyMapping(
                "key.toggle-resource-pack.open_gui",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        );
        KeyMappingHelper.registerKeyMapping(openGuiBinding);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            for (int i = 0; i < SLOT_COUNT; i++) {
                if (slotBindings.get(i).consumeClick()) {
                    ResourcePackHandler.toggleSlot(i);
                }
            }

            if (openGuiBinding.consumeClick()) {
                client.setScreenAndShow(new com.toggleresourcepack.screen.PackManagerScreen());
            }
        });
    }
}
