package com.toggleresourcepack.handler;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlotKeysTest {
    @Test
    void slotKeyNamesMatchTranslationKeys() {
        assertEquals("key.toggle-resource-pack.slot.0", SlotKeys.slotKeyName(0));
        assertEquals("key.toggle-resource-pack.slot.8", SlotKeys.slotKeyName(8));
        assertEquals("key.toggle-resource-pack.open_gui", SlotKeys.OPEN_GUI_KEY_NAME);
    }

    @Test
    void slotMappingsAreNineUnboundKeyboardKeys() {
        List<KeyMapping> slots = SlotKeys.createSlotMappings(SlotKeys.category());

        assertEquals(9, slots.size());
        for (int i = 0; i < 9; i++) {
            assertEquals(SlotKeys.slotKeyName(i), slots.get(i).getName());
            assertEquals(InputConstants.UNKNOWN, slots.get(i).getDefaultKey());
        }
    }

    @Test
    void openGuiMappingDefaultsToU() {
        KeyMapping openGui = SlotKeys.createOpenGuiMapping(SlotKeys.category());

        assertEquals(SlotKeys.OPEN_GUI_KEY_NAME, openGui.getName());
        assertEquals(InputConstants.KEY_U, openGui.getDefaultKey().getValue());
    }
}
