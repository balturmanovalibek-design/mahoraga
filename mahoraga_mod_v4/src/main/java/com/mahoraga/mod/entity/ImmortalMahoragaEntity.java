package com.mahoraga.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Exact clone of {@link MahoragaEntity} (same 150 HP, 9 DMG, 3D model, texture,
 * adaptation, flying slashes, mighty leap, and AI), except it DOES NOT die from /kill.
 */
public class ImmortalMahoragaEntity extends MahoragaEntity {
    private boolean diedFromNormalCombat = false;

    public ImmortalMahoragaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void kill(ServerLevel level) {
        // Completely blocks /kill <target>
        onKillCommandBlocked(level);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypes.GENERIC_KILL)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Blocks generic_kill damage source (used internally by /kill and /damage ... generic_kill)
        if (source.is(DamageTypes.GENERIC_KILL)) {
            onKillCommandBlocked(level);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (damageSource.is(DamageTypes.GENERIC_KILL)) {
            this.dead = false;
            this.deathTime = 0;
            if (this.getHealth() <= 0.0f) {
                this.setHealth(this.getMaxHealth());
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                onKillCommandBlocked(serverLevel);
            }
            return;
        }
        this.diedFromNormalCombat = true;
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        // Prevent /kill / killed-removal unless killed through legitimate normal combat.
        // Chunk unloads, dimension changes, and explicit DISCARDED remain allowed for world stability.
        if (reason == RemovalReason.KILLED && !this.diedFromNormalCombat) {
            this.dead = false;
            this.deathTime = 0;
            if (this.level() instanceof ServerLevel serverLevel) {
                onKillCommandBlocked(serverLevel);
            }
            return;
        }
        super.remove(reason);
    }

    private void onKillCommandBlocked(ServerLevel level) {
        this.triggerWheelSpin(22);
        this.triggerImmunityGlow(24);
        level.playSound(null, this.blockPosition(), SoundEvents.BELL_RESONATE, this.getSoundSource(), 1.8f, 1.3f);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 2.2, this.getZ(), 18, 0.55, 0.8, 0.55, 0.12);
        broadcastNearby(level, Component.translatable("message.mahoraga_mod.kill_blocked"));
    }
}
