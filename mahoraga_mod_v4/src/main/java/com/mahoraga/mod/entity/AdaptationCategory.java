package com.mahoraga.mod.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public enum AdaptationCategory {
    SWORD("Sword", 4),
    AXE("Axe", 4),
    PICKAXE("Pickaxe", 4),
    SHOVEL("Shovel", 4),
    HOE("Hoe", 4),
    TRIDENT("Trident", 3),
    MACE("Mace", 3),
    BARE_HAND("Unarmed", 5),
    PROJECTILE("Projectile", 4),
    FIRE("Fire & Lava", 3),
    EXPLOSION("Explosion", 3),
    FALL("Fall Damage", 2),
    MAGIC("Magic & Potions", 3),
    WITHER("Wither", 3),
    LIGHTNING("Lightning", 2),
    DROWNING("Drowning", 2),
    FREEZING("Freezing", 2),
    ENVIRONMENT("Environment", 3),
    MOB_MELEE("Mob Attack", 4),
    GENERIC("Physical", 5);

    private final String displayName;
    private final int hitsPerStage;

    AdaptationCategory(String displayName, int hitsPerStage) {
        this.displayName = displayName;
        this.hitsPerStage = hitsPerStage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getHitsPerStage() {
        return hitsPerStage;
    }

    public static AdaptationCategory classify(DamageSource source) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return null;
        }
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.LAVA) || source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.IN_FIRE)) {
            return FIRE;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            return EXPLOSION;
        }
        if (source.is(DamageTypeTags.IS_FALL)) {
            return FALL;
        }
        if (source.is(DamageTypeTags.IS_LIGHTNING)) {
            return LIGHTNING;
        }
        if (source.is(DamageTypeTags.IS_DROWNING)) {
            return DROWNING;
        }
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            return FREEZING;
        }
        if (source.is(DamageTypes.WITHER)) {
            return WITHER;
        }
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageTypes.DRAGON_BREATH)) {
            return MAGIC;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return PROJECTILE;
        }
        if (source.is(DamageTypes.TRIDENT)) {
            return TRIDENT;
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living) {
            ItemStack weapon = living.getMainHandItem();
            if (!weapon.isEmpty()) {
                // CRITICAL FIX: check PICKAXE explicitly before AXE so pickaxes are never misclassified as axes!
                if (weapon.is(ItemTags.PICKAXES) || pathContains(weapon, "pickaxe")) {
                    return PICKAXE;
                }
                if (weapon.is(ItemTags.AXES) || (pathContains(weapon, "_axe") && !pathContains(weapon, "pickaxe"))) {
                    return AXE;
                }
                if (weapon.is(ItemTags.SWORDS) || pathContains(weapon, "sword")) {
                    return SWORD;
                }
                if (weapon.is(ItemTags.SHOVELS) || pathContains(weapon, "shovel")) {
                    return SHOVEL;
                }
                if (weapon.is(ItemTags.HOES) || pathContains(weapon, "_hoe")) {
                    return HOE;
                }
                if (pathContains(weapon, "trident")) {
                    return TRIDENT;
                }
                if (pathContains(weapon, "mace")) {
                    return MACE;
                }
                return GENERIC;
            }
            if (source.is(DamageTypes.PLAYER_ATTACK)) {
                return BARE_HAND;
            }
            return MOB_MELEE;
        }

        if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)) {
            return ENVIRONMENT;
        }
        return GENERIC;
    }

    private static boolean pathContains(ItemStack stack, String token) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        return path.contains(token);
    }
}
