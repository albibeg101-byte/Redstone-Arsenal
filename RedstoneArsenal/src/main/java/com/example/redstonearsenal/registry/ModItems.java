package com.example.redstonearsenal.registry;

import com.example.redstonearsenal.RedstoneArsenal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RedstoneArsenal.MOD_ID);

    public static final RegistryObject<Item> REDSTONE_CORE = ITEMS.register("redstone_core",
            () -> new Item(new Item.Properties().tab(ItemGroup.TAB_MISC)));

    public static final RegistryObject<Item> GOLEM_SPAWN_EGG = ITEMS.register("redstone_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.REDSTONE_GOLEM, 0x641C1C, 0xF04B32,
                    new Item.Properties().tab(ItemGroup.TAB_MISC)));

    private ModItems() {}
}
