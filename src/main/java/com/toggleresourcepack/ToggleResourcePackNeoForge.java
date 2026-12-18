package com.toggleresourcepack;

//? if neoforge {
/*import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.platform.Platforms;
import com.toggleresourcepack.screen.PackManagerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

@Mod(value = "toggle_resource_pack", dist = Dist.CLIENT)
public class ToggleResourcePackNeoForge {
    public ToggleResourcePackNeoForge(IEventBus modEventBus, ModContainer container) {
        Platforms.set(FMLPaths.CONFIGDIR::get);
        ModConfig.getInstance();

        List<KeyMapping> mappings = KeybindHandler.createMappings();
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> mappings.forEach(event::register));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> KeybindHandler.onClientTick(Minecraft.getInstance()));

        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new PackManagerScreen());
    }
}
*///?}
