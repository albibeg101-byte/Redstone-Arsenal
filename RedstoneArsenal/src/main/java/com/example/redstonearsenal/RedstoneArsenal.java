package com.example.redstonearsenal;

import com.example.redstonearsenal.client.ClientSetup;
import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import com.example.redstonearsenal.registry.ModEntities;
import com.example.redstonearsenal.registry.ModItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RedstoneArsenal.MOD_ID)
public class RedstoneArsenal {
    public static final String MOD_ID = "redstonearsenal";

    public RedstoneArsenal() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        bus.addListener(this::registerAttributes);
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientSetup::register);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.REDSTONE_GOLEM.get(), RedstoneGolemEntity.createAttributes().build());
    }
}
