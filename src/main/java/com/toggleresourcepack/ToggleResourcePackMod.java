package com.toggleresourcepack;

import net.fabricmc.api.ClientModInitializer;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ToggleResourcePackMod implements ClientModInitializer {
    public static final String MOD_ID = "toggle-resource-pack";
    public static final int SLOT_COUNT = 32;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ModConfig.getInstance();
        KeybindHandler.register();
    }
}
