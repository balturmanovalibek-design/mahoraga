package com.mahoraga.mod.registry;

import com.mahoraga.mod.MahoragaMod;
import com.mahoraga.mod.entity.DivineSlashProjectile;
import com.mahoraga.mod.entity.ImmortalMahoragaEntity;
import com.mahoraga.mod.entity.MahoragaEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> MAHORAGA_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, MahoragaMod.id("mahoraga"));

    public static final ResourceKey<EntityType<?>> IMMORTAL_MAHORAGA_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, MahoragaMod.id("immortal_mahoraga"));

    public static final ResourceKey<EntityType<?>> DIVINE_SLASH_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, MahoragaMod.id("divine_slash"));

    public static final EntityType<MahoragaEntity> MAHORAGA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            MAHORAGA_KEY,
            EntityType.Builder.of(MahoragaEntity::new, MobCategory.MONSTER)
                    .sized(1.1f, 3.0f)
                    .clientTrackingRange(10)
                    .build(MAHORAGA_KEY)
    );

    public static final EntityType<ImmortalMahoragaEntity> IMMORTAL_MAHORAGA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            IMMORTAL_MAHORAGA_KEY,
            EntityType.Builder.of(ImmortalMahoragaEntity::new, MobCategory.MONSTER)
                    .sized(1.1f, 3.0f)
                    .clientTrackingRange(10)
                    .build(IMMORTAL_MAHORAGA_KEY)
    );

    public static final EntityType<DivineSlashProjectile> DIVINE_SLASH = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            DIVINE_SLASH_KEY,
            EntityType.Builder.<DivineSlashProjectile>of(DivineSlashProjectile::new, MobCategory.MISC)
                    .sized(1.8f, 0.7f)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build(DIVINE_SLASH_KEY)
    );

    private ModEntities() {}

    public static void register() {
        MahoragaMod.LOGGER.info("Registered entities: mahoraga, immortal_mahoraga, divine_slash");
    }
}
