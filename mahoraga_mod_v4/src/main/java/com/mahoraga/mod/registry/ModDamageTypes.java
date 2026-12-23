package com.mahoraga.mod.registry;

import com.mahoraga.mod.MahoragaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ModDamageTypes {
    public static final ResourceKey<DamageType> DIVINE_SLASH =
            ResourceKey.create(Registries.DAMAGE_TYPE, MahoragaMod.id("divine_slash"));

    public static final TagKey<DamageType> DIVINE_SLASH_TAG =
            TagKey.create(Registries.DAMAGE_TYPE, MahoragaMod.id("divine_slash"));

    private ModDamageTypes() {}

    public static DamageSource divineSlash(Level level, Entity directSource, Entity causingSource) {
        return new DamageSource(
                level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DIVINE_SLASH),
                directSource,
                causingSource
        );
    }
}
