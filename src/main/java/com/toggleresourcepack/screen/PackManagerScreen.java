package com.toggleresourcepack.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.handler.ResourcePackHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;

import java.util.ArrayList;
import java.util.List;

public class PackManagerScreen extends Screen {
    private static final int ENTRY_HEIGHT = 26;
    private static final int BUTTON_HEIGHT = 16;
    private static final int TOGGLE_WIDTH = 36;
    private static final int ACTION_WIDTH = 54;

    private PackListWidget packList;
    private int listeningSlot = -1;
    private boolean pendingRefresh = false;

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
                Component.translatable("screen.toggle-resource-pack.done"),
                btn -> onClose()
        ).bounds(listX, height - 38, listWidth, 20).build());
    }

    private void refreshPackList() {
        pendingRefresh = false;
        packList.clearEntriesPublic();
        List<Pack> available = new ArrayList<>(minecraft.getResourcePackRepository().getAvailablePacks());

        for (Pack pack : available) {
            if (pack.isRequired()) continue;
            packList.addEntryPublic(new PackEntry(pack));
        }
    }

    @Override
    public void tick() {
        if (pendingRefresh) {
            refreshPackList();
        }
    }

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor extractor) {
    //?} else {
    /*public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
    *///?}
        extractMenuBackground(extractor);
        //? if >=26.4
        super.extractRenderState(extractor);
        //? if <26.4
        //super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
        if (listeningSlot >= 0) {
            extractor.centeredText(font, Component.translatable("screen.toggle-resource-pack.press_key"),
                    width / 2, 28, 0xFFFFCC55);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listeningSlot >= 0) {
            int slot = listeningSlot;
            listeningSlot = -1;

            if (event.key() != InputConstants.KEY_ESCAPE) {
                InputConstants.Key key = InputConstants.getKey(event);
                KeyMapping mapping = KeybindHandler.getSlotBindings().get(slot);
                if (minecraft != null && minecraft.options != null) {
                    for (KeyMapping other : minecraft.options.keyMappings) {
                        //? if >=26.2
                        if (other != mapping && other.matches(key)) {
                        //? if <26.2
                        //if (other != mapping && other.matches(event)) {
                            other.setKey(InputConstants.UNKNOWN);
                        }
                    }
                    mapping.setKey(key);
                    KeyMapping.resetMapping();
                    minecraft.options.save();
                }
            }
            pendingRefresh = true;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean capture) {
        if (event.button() == 1 && packList != null) {
            for (PackEntry entry : packList.children()) {
                if (entry.isMouseOver(event.x(), event.y()) && entry.clickAt(event.x(), event.y())) {
                    return true;
                }
            }
        }
        return super.mouseClicked(event, capture);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(null);
    }

    class PackEntry extends ObjectSelectionList.Entry<PackEntry> {
        private final Pack pack;

        PackEntry(Pack pack) {
            this.pack = pack;
        }

        @Override
        public int getWidth() {
            return packList.getRowWidth();
        }

        @Override
        public int getHeight() {
            return ENTRY_HEIGHT;
        }

        private int buttonY() {
            return getY() + (getHeight() - BUTTON_HEIGHT) / 2;
        }

        private int toggleX() {
            return getX() + getWidth() - 4 - TOGGLE_WIDTH;
        }

        private int actionX() {
            return toggleX() - 4 - ACTION_WIDTH;
        }

        private boolean in(double mouseX, double mouseY, int x, int y, int w, int h) {
            return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor extractor, boolean hovered) {
            int mouseX = extractor.mouseX();
            int mouseY = extractor.mouseY();
        //?} else {
        /*public void extractContent(GuiGraphicsExtractor extractor, int mouseX, int mouseY, boolean hovered, float delta) {
        *///?}
            int entryX = getX();
            int textY = getY() + (getHeight() - 8) / 2;
            int buttonY = buttonY();

            extractor.text(font, pack.getTitle(), entryX + 6, textY, 0xFFFFFFFF);

            boolean isOn = minecraft.getResourcePackRepository().getSelectedIds().contains(pack.getId());
            int toggleX = toggleX();
            boolean toggleHover = hovered && in(mouseX, mouseY, toggleX, buttonY, TOGGLE_WIDTH, BUTTON_HEIGHT);
            extractor.fill(toggleX, buttonY, toggleX + TOGGLE_WIDTH, buttonY + BUTTON_HEIGHT,
                    isOn ? (toggleHover ? 0xAA338833 : 0x88338833) : (toggleHover ? 0xAA883333 : 0x88883333));
            extractor.centeredText(font, Component.translatable(isOn
                            ? "screen.toggle-resource-pack.on"
                            : "screen.toggle-resource-pack.off"),
                    toggleX + TOGGLE_WIDTH / 2, textY, isOn ? 0xFF55FF55 : 0xFFFF6666);

            int slot = ModConfig.getInstance().findSlot(pack.getId()).orElse(-1);
            int actionX = actionX();
            boolean actionHover = hovered && in(mouseX, mouseY, actionX, buttonY, ACTION_WIDTH, BUTTON_HEIGHT);

            if (slot >= 0) {
                boolean listening = slot == listeningSlot;
                String slotText;
                if (listening) {
                    slotText = Component.translatable("screen.toggle-resource-pack.press_key").getString();
                } else {
                    String keyName = KeybindHandler.getSlotBindings().get(slot).getTranslatedKeyMessage().getString();
                    slotText = Component.translatable("screen.toggle-resource-pack.slot_key", slot + 1, keyName).getString();
                }
                extractor.text(font, slotText, actionX - 8 - font.width(slotText), textY, 0xFF9A9A9A);

                extractor.fill(actionX, buttonY, actionX + ACTION_WIDTH, buttonY + BUTTON_HEIGHT,
                        actionHover ? 0xAACC4444 : 0x88AA3333);
                extractor.centeredText(font, Component.translatable("screen.toggle-resource-pack.unbind"),
                        actionX + ACTION_WIDTH / 2, textY, 0xFFFFFFFF);
            } else {
                extractor.fill(actionX, buttonY, actionX + ACTION_WIDTH, buttonY + BUTTON_HEIGHT,
                        actionHover ? 0xAA4A90D9 : 0x884A7FB0);
                extractor.centeredText(font, Component.translatable("screen.toggle-resource-pack.bind"),
                        actionX + ACTION_WIDTH / 2, textY, 0xFFFFFFFF);
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean capture) {
            if (event.button() == 1 && clickAt(event.x(), event.y())) {
                return true;
            }
            return super.mouseClicked(event, capture);
        }

        boolean clickAt(double mouseX, double mouseY) {
            int buttonY = buttonY();

            if (in(mouseX, mouseY, toggleX(), buttonY, TOGGLE_WIDTH, BUTTON_HEIGHT)) {
                ResourcePackHandler.togglePack(pack.getId());
                return true;
            }

            if (in(mouseX, mouseY, actionX(), buttonY, ACTION_WIDTH, BUTTON_HEIGHT)) {
                int slot = ModConfig.getInstance().findSlot(pack.getId()).orElse(-1);
                if (slot >= 0) {
                    if (listeningSlot == slot) {
                        listeningSlot = -1;
                    }
                    ModConfig.getInstance().removeByPack(pack.getId());
                } else {
                    int freeSlot = ModConfig.getInstance().nextFreeSlot();
                    if (freeSlot >= 0) {
                        ModConfig.getInstance().setBinding(freeSlot, pack.getId());
                        listeningSlot = freeSlot;
                    }
                }
                pendingRefresh = true;
                return true;
            }

            return false;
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
