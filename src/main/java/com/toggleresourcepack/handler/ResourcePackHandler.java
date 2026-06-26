package com.toggleresourcepack.handler;

import com.toggleresourcepack.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResourcePackHandler {
    private static volatile boolean isLoading = false;

    public static void toggleSlot(int slotIndex) {
        Optional<String> packIdOpt = ModConfig.getInstance().findPackBySlot(slotIndex);
        if (packIdOpt.isEmpty() || packIdOpt.get().isEmpty()) {
            NotificationHandler.notify(Component.translatable("notification.toggle-resource-pack.no_pack"));
            return;
        }
        togglePack(packIdOpt.get());
    }

    public static void togglePack(String packId) {
        if (isLoading || packId == null || packId.isEmpty()) return;

        Minecraft client = Minecraft.getInstance();
        PackRepository repository = client.getResourcePackRepository();

        if (!repository.getAvailableIds().contains(packId)) {
            String displayName = getPackDisplayName(packId);
            NotificationHandler.notify(Component.translatable("notification.toggle-resource-pack.not_found", displayName));
            return;
        }

        boolean enabled = repository.getSelectedIds().contains(packId);
        List<String> profiles = new ArrayList<>(repository.getSelectedIds());

        if (enabled) {
            profiles.remove(packId);
        } else {
            profiles.add(packId);
        }

        repository.setSelected(profiles);
        isLoading = true;

        client.reloadResourcePacks().thenRun(() -> client.execute(() -> {
            isLoading = false;
            boolean nowEnabled = client.getResourcePackRepository().getSelectedIds().contains(packId);
            String displayName = getPackDisplayName(packId);
            if (nowEnabled) {
                NotificationHandler.notify(Component.translatable("notification.toggle-resource-pack.enabled", displayName));
            } else {
                NotificationHandler.notify(Component.translatable("notification.toggle-resource-pack.disabled", displayName));
            }
        }));
    }

    public static String getPackDisplayName(String packId) {
        if (packId == null || packId.isEmpty()) return "";
        PackRepository repository = Minecraft.getInstance().getResourcePackRepository();
        for (Pack pack : repository.getAvailablePacks()) {
            if (pack.getId().equals(packId)) {
                return pack.getTitle().getString();
            }
        }
        return packId;
    }

    public static boolean isLoading() {
        return isLoading;
    }
}
