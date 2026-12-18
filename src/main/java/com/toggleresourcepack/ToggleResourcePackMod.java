package com.toggleresourcepack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.platform.Platforms;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ToggleResourcePackMod implements ClientModInitializer {
    public static final String MOD_ID = "toggle-resource-pack";
    public static final int SLOT_COUNT = 9;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        Platforms.set(() -> FabricLoader.getInstance().getConfigDir());
        ModConfig.getInstance();
        KeybindHandler.register();
    }
}
