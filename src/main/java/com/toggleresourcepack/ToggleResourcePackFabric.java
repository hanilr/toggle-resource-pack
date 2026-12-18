package com.toggleresourcepack;

//? if fabric {
import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.platform.Platforms;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;

public class ToggleResourcePackFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Platforms.set(() -> FabricLoader.getInstance().getConfigDir());
        ModConfig.getInstance();
        KeybindHandler.createMappings().forEach(KeyMappingHelper::registerKeyMapping);
        ClientTickEvents.END_CLIENT_TICK.register(KeybindHandler::onClientTick);
    }
}
//?}
