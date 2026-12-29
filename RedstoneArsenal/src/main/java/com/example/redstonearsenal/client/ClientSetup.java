package com.example.redstonearsenal.client;

import com.example.redstonearsenal.registry.ModEntities;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ClientSetup {
    private static final Logger LOGGER = LogManager.getLogger();

    private ClientSetup() {}

    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientSetup::onClientSetup);
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RenderingRegistry.registerEntityRenderingHandler(
                    ModEntities.REDSTONE_GOLEM.get(), RedstoneGolemRenderer::new);
            LOGGER.info("Registered renderer for Redstone Golem");
        });
    }
}
