package com.example.redstonearsenal.registry;

import com.example.redstonearsenal.RedstoneArsenal;
import com.example.redstonearsenal.item.RedstoneGunItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RedstoneArsenal.MOD_ID);

    public static final RegistryObject<Item> REDSTONE_CELL = ITEMS.register("redstone_cell",
            () -> new Item(new Item.Properties().tab(ItemGroup.TAB_MISC)));
    public static final RegistryObject<Item> REDSTONE_CORE = ITEMS.register("redstone_core",
            () -> new Item(new Item.Properties().tab(ItemGroup.TAB_MISC)));
    public static final RegistryObject<Item> PISTOL = ITEMS.register("redstone_pistol",
            () -> new RedstoneGunItem(false, new Item.Properties().stacksTo(1).durability(500).tab(ItemGroup.TAB_COMBAT)));
    public static final RegistryObject<Item> RIFLE = ITEMS.register("redstone_rifle",
            () -> new RedstoneGunItem(true, new Item.Properties().stacksTo(1).durability(900).tab(ItemGroup.TAB_COMBAT)));

    // ForgeSpawnEggItem defers resolving the EntityType until registries are ready.
    public static final RegistryObject<Item> GOLEM_SPAWN_EGG = ITEMS.register("redstone_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.REDSTONE_GOLEM, 0x641C1C, 0xF04B32,
                    new Item.Properties().tab(ItemGroup.TAB_MISC)));
}