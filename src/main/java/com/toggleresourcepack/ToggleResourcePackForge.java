package com.toggleresourcepack;

//? if forge {
/*import com.toggleresourcepack.config.ModConfig;
import com.toggleresourcepack.handler.KeybindHandler;
import com.toggleresourcepack.platform.Platforms;
import com.toggleresourcepack.screen.PackManagerScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

import java.util.List;

@Mod("toggle_resource_pack")
public class ToggleResourcePackForge {
    public ToggleResourcePackForge(FMLJavaModLoadingContext context) {
        // Client-only mod: do not touch client classes on a dedicated server
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        ClientInit.init(context);
    }

    private static final class ClientInit {
        static void init(FMLJavaModLoadingContext context) {
            Platforms.set(FMLPaths.CONFIGDIR::get);
            ModConfig.getInstance();

            List<KeyMapping> mappings = KeybindHandler.createMappings();
            RegisterKeyMappingsEvent.BUS.addListener(event -> mappings.forEach(event::register));
            TickEvent.ClientTickEvent.Post.BUS.addListener(event -> KeybindHandler.onClientTick(Minecraft.getInstance()));

            context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new PackManagerScreen()));
        }
    }
}
*///?}
