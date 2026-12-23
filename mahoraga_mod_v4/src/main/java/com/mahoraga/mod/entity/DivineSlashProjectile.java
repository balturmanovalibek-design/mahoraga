package com.mahoraga.mod.entity;

import com.mahoraga.mod.registry.ModDamageTypes;
import com.mahoraga.mod.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DivineSlashProjectile extends Projectile {
    private static final EntityDataAccessor<Boolean> DATA_ARMOR_PIERCING =
            SynchedEntityData.defineId(DivineSlashProjectile.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks = 0;
    private float damage = 9.0f;
    private boolean canBreakWallOnce = false;

    public DivineSlashProjectile(EntityType<? extends DivineSlashProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public DivineSlashProjectile(Level level, LivingEntity owner, Vec3 direction, float damage, boolean armorPiercing) {
        this(ModEntities.DIVINE_SLASH, level);
        this.setOwner(owner);
        this.damage = damage;
        this.entityData.set(DATA_ARMOR_PIERCING, armorPiercing);
        this.canBreakWallOnce = armorPiercing;

        Vec3 norm = direction.normalize();
        this.setDeltaMovement(norm.scale(1.45));
        this.setPos(owner.getX(), owner.getEyeY() - 0.5, owner.getZ());
        this.setYRot((float) (Math.atan2(norm.x, norm.z) * (180.0 / Math.PI)));
        this.setXRot((float) (Math.atan2(norm.y, norm.horizontalDistance()) * (180.0 / Math.PI)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ARMOR_PIERCING, false);
    }

    public boolean isArmorPiercing() {
        return this.entityData.get(DATA_ARMOR_PIERCING);
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;
        if (this.lifeTicks > 45) {
            this.discard();
            return;
        }

        Vec3 start = this.position();
        Vec3 velocity = this.getDeltaMovement();
        Vec3 end = start.add(velocity);

        // Swept block collision so slashes never clip unevenly through walls
        BlockHitResult blockHit = this.level().clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
        ));

        Vec3 entityCheckEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : end;
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                this.level(), this, start, entityCheckEnd,
                this.getBoundingBox().expandTowards(velocity).inflate(0.6),
                this::canHitEntity
        );

        if (entityHit != null) {
            this.onHitEntity(entityHit);
            if (!this.isAlive()) return;
        } else if (blockHit.getType() != HitResult.Type.MISS) {
            this.onHitBlock(blockHit);
            if (!this.isAlive()) return;
        }

        this.setPos(end);

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    this.isArmorPiercing() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SWEEP_ATTACK,
                    this.getX(), this.getY(), this.getZ(),
                    this.isArmorPiercing() ? 3 : 1,
                    0.25, 0.1, 0.25, 0.01
            );
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) return false;
        Entity owner = this.getOwner();
        if (owner != null && (target == owner || target.getType() == owner.getType())) {
            return false;
        }
        return target instanceof LivingEntity;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel serverLevel && result.getEntity() instanceof LivingEntity living) {
            Entity owner = this.getOwner();
            DamageSource src = this.isArmorPiercing()
                    ? ModDamageTypes.divineSlash(this.level(), this, owner)
                    : (owner instanceof LivingEntity l ? this.damageSources().mobAttack(l) : this.damageSources().generic());

            living.hurtServer(serverLevel, src, this.damage);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, this.getSoundSource(), 1.2f, 0.7f);
            serverLevel.sendParticles(ParticleTypes.CRIT, living.getX(), living.getY() + 1.0, living.getZ(), 10, 0.3, 0.4, 0.3, 0.15);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.canBreakWallOnce) {
                this.canBreakWallOnce = false;
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
                // Armor-piercing divine slash carves slightly past a thin barrier before expiring on the next hit
                return;
            }
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 6, 0.15, 0.15, 0.15, 0.02);
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("LifeTicks", this.lifeTicks);
        output.putFloat("Damage", this.damage);
        output.putBoolean("ArmorPiercing", this.isArmorPiercing());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.lifeTicks = input.getIntOr("LifeTicks", 0);
        this.damage = input.getFloatOr("Damage", 9.0f);
        this.entityData.set(DATA_ARMOR_PIERCING, input.getBooleanOr("ArmorPiercing", false));
    }
}
