package com.example.redstonearsenal.registry;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.entity.RedstoneGolemEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, RedstoneArsenal.MOD_ID);

    public static final RegistryObject<EntityType<RedstoneGolemEntity>> REDSTONE_GOLEM =
            ENTITIES.register("redstone_golem", () ->
                    EntityType.Builder.<RedstoneGolemEntity>of(RedstoneGolemEntity::new, EntityClassification.CREATURE)
                            // Wider shoulders and long mechanical arms; tall enough for the antenna/head assembly.
                            .sized(1.7F, 2.7F)
                            .clientTrackingRange(10)
                            .updateInterval(3)
                            .build(RedstoneArsenal.MOD_ID + ":redstone_golem"));

    private ModEntities() {}
}
