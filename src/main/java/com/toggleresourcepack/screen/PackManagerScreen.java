package com.toggleresourcepack.screen;

import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.handler.ResourcePackHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;

import java.util.ArrayList;
import java.util.List;

public class PackManagerScreen extends Screen {
    private PackListWidget packList;

    public PackManagerScreen() {
        super(Component.translatable("screen.toggle-resource-pack.title"));
    }

    @Override
    protected void init() {
        int listWidth = Math.min(360, width - 40);
        int listHeight = height - 90;
        int listX = (width - listWidth) / 2;

        packList = new PackListWidget(minecraft, listWidth, listHeight, 40, height - 45);
        packList.setX(listX);
        refreshPackList();
        addRenderableWidget(packList);

        addRenderableWidget(Button.builder(
                Component.translatable("screen.toggle-resource-pack.add_binding"),
                btn -> addNewBinding()
        ).bounds(listX, height - 38, listWidth / 2 - 4, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Done"),
                btn -> onClose()
        ).bounds(listX + listWidth / 2 + 4, height - 38, listWidth / 2 - 4, 20).build());
    }

    private void refreshPackList() {
        packList.clearEntriesPublic();
        List<Pack> available = new ArrayList<>(minecraft.getResourcePackRepository().getAvailablePacks());

        for (Pack pack : available) {
            if (pack.isRequired()) continue;
            packList.addEntryPublic(new PackEntry(pack));
        }
    }

    private void addNewBinding() {
        List<Pack> available = new ArrayList<>(minecraft.getResourcePackRepository().getAvailablePacks());
        available.removeIf(p -> p.isRequired());

        int freeSlot = ModConfig.getInstance().nextFreeSlot();
        if (freeSlot < 0) {
            minecraft.player.sendSystemMessage(Component.literal("All 32 slots are in use! Remove some bindings first."));
            return;
        }
        if (available.isEmpty()) {
            minecraft.player.sendSystemMessage(Component.literal("No resource packs available."));
            return;
        }

        for (Pack pack : available) {
            if (ModConfig.getInstance().findSlot(pack.getId()).isEmpty()) {
                ModConfig.getInstance().setBinding(freeSlot, pack.getId());
                refreshPackList();
                return;
            }
        }

        minecraft.player.sendSystemMessage(Component.literal("All packs are already bound."));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        extractMenuBackground(extractor);
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(null);
    }

    class PackEntry extends ObjectSelectionList.Entry<PackEntry> {
        private static final int ENTRY_HEIGHT = 26;
        private final Pack pack;
        private final boolean bound;

        PackEntry(Pack pack) {
            this.pack = pack;
            this.bound = ModConfig.getInstance().findSlot(pack.getId()).isPresent();
        }

        @Override
        public int getWidth() {
            return packList.getRowWidth();
        }

        @Override
        public int getHeight() {
            return ENTRY_HEIGHT;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor extractor, int mouseX, int mouseY, boolean hovered, float delta) {
            int entryX = getX();
            int entryY = getY();
            int baseY = entryY + 5;
            int rightEdge = entryX + getWidth() - 5;

            extractor.text(font, pack.getTitle(), entryX + 5, baseY, 0xFFFFFFFF);

            boolean isOn = minecraft.getResourcePackRepository().getSelectedIds().contains(pack.getId());
            String toggleText = isOn ? "ON" : "OFF";
            int toggleColor = isOn ? 0xFF55FF55 : 0xFFFF5555;
            extractor.text(font, toggleText, rightEdge - 88, baseY, toggleColor);

            if (bound) {
                ModConfig config = ModConfig.getInstance();
                config.findSlot(pack.getId()).ifPresent(slot -> {
                    String keyName = KeybindHandler.getSlotBindings().get(slot).getTranslatedKeyMessage().getString();
                    String slotText = "Slot " + (slot + 1) + " [" + keyName + "]";
                    extractor.text(font, slotText, entryX + 120, baseY, 0xFF808080);

                    extractor.fill(entryX + getWidth() - 22, entryY + 1, entryX + getWidth() - 2, entryY + getHeight() - 1, 0x44FF4444);
                    extractor.text(font, "\u2715", entryX + getWidth() - 16, baseY, 0xFFFF6666);
                });
            } else {
                extractor.fill(entryX + getWidth() - 62, entryY + 1, entryX + getWidth() - 2, entryY + getHeight() - 1, 0x44444444);
                extractor.text(font, "Bind", entryX + getWidth() - 50, baseY, 0xFFAAAAAA);
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean capture) {
            int entryX = getX();
            int entryWidth = getWidth();
            int rightEdge = entryX + entryWidth - 5;
            double mouseX = event.x();
            double mouseY = event.y();

            if (event.button() == 0) {
                if (bound) {
                    if (mouseX >= rightEdge - 22 && mouseX <= rightEdge - 2) {
                        ModConfig.getInstance().removeByPack(pack.getId());
                        refreshPackList();
                        return true;
                    }
                } else {
                    if (mouseX >= rightEdge - 62 && mouseX <= rightEdge - 2) {
                        int freeSlot = ModConfig.getInstance().nextFreeSlot();
                        if (freeSlot >= 0) {
                            ModConfig.getInstance().setBinding(freeSlot, pack.getId());
                            refreshPackList();
                        }
                        return true;
                    }
                }

                if (mouseX >= entryX + entryWidth - 90 && mouseX <= entryX + entryWidth - 64) {
                    ResourcePackHandler.togglePack(pack.getId());
                    return true;
                }
            }
            return super.mouseClicked(event, capture);
        }

        @Override
        public Component getNarration() {
            return pack.getTitle();
        }
    }

    static class PackListWidget extends ObjectSelectionList<PackEntry> {
        PackListWidget(Minecraft client, int width, int height, int top, int bottom) {
            super(client, width, height, top, bottom);
        }

        public void clearEntriesPublic() {
            clearEntries();
        }

        public void addEntryPublic(PackEntry entry) {
            addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return width;
        }

        @Override
        protected int scrollBarX() {
            return getX() + width - 6;
        }
    }
}
