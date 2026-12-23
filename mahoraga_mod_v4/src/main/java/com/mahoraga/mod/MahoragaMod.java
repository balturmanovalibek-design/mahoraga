package com.mahoraga.mod;

import com.mahoraga.mod.entity.MahoragaEntity;
import com.mahoraga.mod.registry.ModEntities;
import com.mahoraga.mod.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MahoragaMod implements ModInitializer {
    public static final String MOD_ID = "mahoraga_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();

        FabricDefaultAttributeRegistry.register(ModEntities.MAHORAGA, MahoragaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.IMMORTAL_MAHORAGA, MahoragaEntity.createAttributes());

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.accept(ModItems.MAHORAGA_SPAWN_EGG);
            entries.accept(ModItems.IMMORTAL_MAHORAGA_SPAWN_EGG);
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(ModItems.SACRED_WHEEL);
        });

        LOGGER.info("Mahoraga Mod v4 initialized (Mahoraga + Kill-Immune Mahoraga).");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
