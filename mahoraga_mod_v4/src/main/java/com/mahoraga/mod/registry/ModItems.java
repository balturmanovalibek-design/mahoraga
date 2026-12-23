package com.mahoraga.mod.registry;

import com.mahoraga.mod.MahoragaMod;
import com.mahoraga.mod.item.SacredWheelItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    public static final ResourceKey<Item> MAHORAGA_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, MahoragaMod.id("mahoraga_spawn_egg"));

    public static final ResourceKey<Item> IMMORTAL_MAHORAGA_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, MahoragaMod.id("immortal_mahoraga_spawn_egg"));

    public static final ResourceKey<Item> SACRED_WHEEL_KEY =
            ResourceKey.create(Registries.ITEM, MahoragaMod.id("sacred_wheel"));

    public static final Item MAHORAGA_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            MAHORAGA_SPAWN_EGG_KEY,
            new SpawnEggItem(
                    new Item.Properties()
                            .setId(MAHORAGA_SPAWN_EGG_KEY)
                            .spawnEgg(ModEntities.MAHORAGA)
            )
    );

    public static final Item IMMORTAL_MAHORAGA_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            IMMORTAL_MAHORAGA_SPAWN_EGG_KEY,
            new SpawnEggItem(
                    new Item.Properties()
                            .setId(IMMORTAL_MAHORAGA_SPAWN_EGG_KEY)
                            .spawnEgg(ModEntities.IMMORTAL_MAHORAGA)
                            .rarity(Rarity.EPIC)
            )
    );

    public static final Item SACRED_WHEEL = Registry.register(
            BuiltInRegistries.ITEM,
            SACRED_WHEEL_KEY,
            new SacredWheelItem(
                    new Item.Properties()
                            .setId(SACRED_WHEEL_KEY)
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
            )
    );

    private ModItems() {}

    public static void register() {
        MahoragaMod.LOGGER.info("Registered items: mahoraga_spawn_egg, immortal_mahoraga_spawn_egg, sacred_wheel");
    }
}
