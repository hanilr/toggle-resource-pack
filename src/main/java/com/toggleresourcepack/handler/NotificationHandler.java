package com.toggleresourcepack.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class NotificationHandler {
    public static void notify(Component message) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendSystemMessage(message);
        }
    }
}
