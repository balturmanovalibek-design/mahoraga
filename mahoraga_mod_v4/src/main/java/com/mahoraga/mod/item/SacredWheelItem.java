package com.mahoraga.mod.item;

import com.mahoraga.mod.entity.MahoragaEntity;
import com.mahoraga.mod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SacredWheelItem extends Item {
    public SacredWheelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Vec3 spawnPos = Vec3.atBottomCenterOf(pos);

        boolean summonImmortal = player != null && player.isShiftKeyDown();
        MahoragaEntity mahoraga = summonImmortal
                ? ModEntities.IMMORTAL_MAHORAGA.create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE)
                : ModEntities.MAHORAGA.create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);

        if (mahoraga == null) {
            return InteractionResult.FAIL;
        }

        mahoraga.snapTo(spawnPos.x, spawnPos.y, spawnPos.z, player != null ? player.getYRot() + 180.0f : 0.0f, 0.0f);
        mahoraga.triggerWheelSpin(22);
        serverLevel.addFreshEntity(mahoraga);

        serverLevel.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2.0f, summonImmortal ? 0.65f : 0.9f);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, spawnPos.x, spawnPos.y + 1.0, spawnPos.z, 1, 0, 0, 0, 0);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, spawnPos.x, spawnPos.y + 1.5, spawnPos.z, 24, 0.8, 1.2, 0.8, 0.08);

        if (player != null) {
            player.getCooldowns().addCooldown(context.getItemInHand(), 60);
            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }

        return InteractionResult.CONSUME;
    }
}
