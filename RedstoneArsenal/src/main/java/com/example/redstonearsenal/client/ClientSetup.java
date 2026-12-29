package com.example.redstonearsenal.client;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber(
        modid = RedstoneArsenal.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientSetup {
    private static final Logger LOGGER = LogManager.getLogger();

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Forge 1.16.5 expects renderer factories to be registered during this event.
        // Do not defer this call with enqueueWork: RenderingRegistry collects factories here.
        RenderingRegistry.registerEntityRenderingHandler(
                ModEntities.REDSTONE_GOLEM.get(),
                RedstoneGolemRenderer::new
        );

        LOGGER.info("Registered renderer for entity type {}",
                ModEntities.REDSTONE_GOLEM.get().getRegistryName());
    }
}
