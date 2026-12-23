package com.mahoraga.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animatable.processing.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumMap;
import java.util.Map;

public class MahoragaEntity extends Monster implements GeoEntity {
    public static final double MAX_HEALTH_VALUE = 150.0;
    public static final double ATTACK_DAMAGE_VALUE = 9.0;
    public static final double FOLLOW_RANGE_VALUE = 64.0;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.mahoraga.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.mahoraga.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.mahoraga.attack");
    private static final RawAnimation ANIM_SLASH = RawAnimation.begin().thenPlay("animation.mahoraga.slash");
    private static final RawAnimation ANIM_LEAP = RawAnimation.begin().thenPlay("animation.mahoraga.leap");
    private static final RawAnimation ANIM_WHEEL_SPIN = RawAnimation.begin().thenPlay("animation.mahoraga.wheel_spin");

    private static final EntityDataAccessor<Integer> DATA_WHEEL_SPIN_TICKS =
            SynchedEntityData.defineId(MahoragaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_IMMUNITY_GLOW_TICKS =
            SynchedEntityData.defineId(MahoragaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_TOTAL_SPINS =
            SynchedEntityData.defineId(MahoragaEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private final Map<AdaptationCategory, Integer> adaptationProgress = new EnumMap<>(AdaptationCategory.class);
    private final Map<AdaptationCategory, Integer> adaptationStage = new EnumMap<>(AdaptationCategory.class);
    private final Map<AdaptationCategory, Long> lastHitGameTime = new EnumMap<>(AdaptationCategory.class);

    private int leapCooldown = 0;
    private int slashCooldown = 0;
    private int leapFallImmunityTicks = 0;

    public MahoragaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH_VALUE)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_VALUE)
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE_VALUE)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.STEP_HEIGHT, 1.25);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WHEEL_SPIN_TICKS, 0);
        builder.define(DATA_IMMUNITY_GLOW_TICKS, 0);
        builder.define(DATA_TOTAL_SPINS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (entity, level) -> !(entity instanceof MahoragaEntity)));
    }

    public int getWheelSpinTicks() {
        return this.entityData.get(DATA_WHEEL_SPIN_TICKS);
    }

    public int getImmunityGlowTicks() {
        return this.entityData.get(DATA_IMMUNITY_GLOW_TICKS);
    }

    public int getTotalWheelSpins() {
        return this.entityData.get(DATA_TOTAL_SPINS);
    }

    public void triggerWheelSpin(int ticks) {
        this.entityData.set(DATA_WHEEL_SPIN_TICKS, ticks);
        this.triggerAnim("wheel_controller", "wheel_spin");
    }

    protected void triggerImmunityGlow(int ticks) {
        this.entityData.set(DATA_IMMUNITY_GLOW_TICKS, ticks);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            int spin = this.getWheelSpinTicks();
            if (spin > 0) this.entityData.set(DATA_WHEEL_SPIN_TICKS, spin - 1);

            int glow = this.getImmunityGlowTicks();
            if (glow > 0) {
                this.entityData.set(DATA_IMMUNITY_GLOW_TICKS, glow - 1);
                if (this.level() instanceof ServerLevel serverLevel && glow % 3 == 0) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 3.0, this.getZ(), 2, 0.45, 0.15, 0.45, 0.02);
                }
            }

            if (this.leapCooldown > 0) this.leapCooldown--;
            if (this.slashCooldown > 0) this.slashCooldown--;
            if (this.leapFallImmunityTicks > 0) this.leapFallImmunityTicks--;

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double distSq = this.distanceToSqr(target);
                double heightDiff = target.getY() - this.getY();

                // Mighty Leap against airborne or elevated targets
                if (this.leapCooldown <= 0 && this.onGround() && (heightDiff > 2.5 || (distSq > 64.0 && distSq < 900.0 && !target.onGround()))) {
                    performMightyLeap(target);
                }
                // Ranged Divine Slash
                else if (this.slashCooldown <= 0 && distSq > 20.0 && distSq < 1296.0 && this.hasLineOfSight(target)) {
                    performFlyingSlash(target);
                }
            }
        }
    }

    protected void performMightyLeap(LivingEntity target) {
        Vec3 diff = target.position().subtract(this.position());
        double horizDist = Math.max(1.0, Math.hypot(diff.x, diff.z));
        double vx = (diff.x / horizDist) * Math.min(1.65, 0.45 + horizDist * 0.07);
        double vz = (diff.z / horizDist) * Math.min(1.65, 0.45 + horizDist * 0.07);
        double vy = Math.min(1.25, 0.65 + Math.max(0.0, diff.y) * 0.09);

        this.setDeltaMovement(vx, vy, vz);
        this.leapCooldown = 90;
        this.leapFallImmunityTicks = 70;
        this.triggerAnim("action_controller", "leap");

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, this.getSoundSource(), 1.3f, 0.85f);
            serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 14, 0.6, 0.1, 0.6, 0.1);
        }
    }

    protected void performFlyingSlash(LivingEntity target) {
        boolean armorPiercing = this.getTotalWheelSpins() >= 2;
        Vec3 dir = target.getEyePosition().subtract(this.getX(), this.getEyeY() - 0.5, this.getZ());
        DivineSlashProjectile slash = new DivineSlashProjectile(
                this.level(), this, dir, (float) ATTACK_DAMAGE_VALUE, armorPiercing
        );
        this.level().addFreshEntity(slash);
        this.slashCooldown = armorPiercing ? 42 : 55;
        this.triggerAnim("action_controller", "slash");

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, this.getSoundSource(), 1.5f, armorPiercing ? 0.55f : 0.85f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.leapFallImmunityTicks > 0 && source.is(DamageTypeTags.IS_FALL)) {
            return false;
        }

        AdaptationCategory category = AdaptationCategory.classify(source);
        if (category == null) {
            return super.hurtServer(level, source, amount);
        }

        int currentStage = this.adaptationStage.getOrDefault(category, 0);

        // Stage 2: FULL IMMUNITY — checked BEFORE taking any damage!
        if (currentStage >= 2) {
            onImmunityBlocked(level, category);
            return false;
        }

        // Track hit progress (faster adaptation on rapid consecutive hits!)
        long now = level.getGameTime();
        long prev = this.lastHitGameTime.getOrDefault(category, -1000L);
        int gain = (now - prev <= 25L) ? 2 : 1; // double adaptation speed under rapid barrage
        this.lastHitGameTime.put(category, now);

        int progress = this.adaptationProgress.getOrDefault(category, 0) + gain;
        this.adaptationProgress.put(category, progress);

        int threshold = category.getHitsPerStage();
        if (currentStage == 0 && progress >= threshold) {
            advanceToStage1(level, category);
            currentStage = 1;
        } else if (currentStage == 1 && progress >= threshold * 2) {
            advanceToStage2(level, category);
            // CRITICAL FIX: immediately negate damage on the exact hit completing Stage 2 immunity!
            return false;
        }

        float adjustedAmount = (currentStage == 1) ? amount * 0.5f : amount;
        return super.hurtServer(level, source, adjustedAmount);
    }

    private void advanceToStage1(ServerLevel level, AdaptationCategory category) {
        this.adaptationStage.put(category, 1);
        this.entityData.set(DATA_TOTAL_SPINS, this.getTotalWheelSpins() + 1);
        this.heal(10.0f);
        this.triggerWheelSpin(22);

        level.playSound(null, this.blockPosition(), SoundEvents.BELL_BLOCK, this.getSoundSource(), 1.8f, 1.0f);
        level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY() + 3.1, this.getZ(), 16, 0.55, 0.25, 0.55, 0.05);
        broadcastNearby(level, Component.translatable("message.mahoraga_mod.adapted_stage1", category.getDisplayName()));
    }

    private void advanceToStage2(ServerLevel level, AdaptationCategory category) {
        this.adaptationStage.put(category, 2);
        this.entityData.set(DATA_TOTAL_SPINS, this.getTotalWheelSpins() + 1);
        this.heal(15.0f);
        this.triggerWheelSpin(28);
        this.triggerImmunityGlow(40);

        level.playSound(null, this.blockPosition(), SoundEvents.BELL_RESONATE, this.getSoundSource(), 2.2f, 0.8f);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 3.1, this.getZ(), 28, 0.65, 0.35, 0.65, 0.08);
        broadcastNearby(level, Component.translatable("message.mahoraga_mod.adapted_stage2", category.getDisplayName()));
    }

    private void onImmunityBlocked(ServerLevel level, AdaptationCategory category) {
        this.triggerImmunityGlow(12);
        level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), this.getSoundSource(), 1.0f, 1.25f);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 8, 0.4, 0.5, 0.4, 0.03);
    }

    protected void broadcastNearby(ServerLevel level, Component message) {
        for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
            player.displayClientMessage(message, true);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("TotalWheelSpins", this.getTotalWheelSpins());
        for (AdaptationCategory cat : AdaptationCategory.values()) {
            int st = this.adaptationStage.getOrDefault(cat, 0);
            int pr = this.adaptationProgress.getOrDefault(cat, 0);
            if (st > 0) output.putInt("AdaptStage_" + cat.name(), st);
            if (pr > 0) output.putInt("AdaptProg_" + cat.name(), pr);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_TOTAL_SPINS, input.getIntOr("TotalWheelSpins", 0));
        this.adaptationStage.clear();
        this.adaptationProgress.clear();
        for (AdaptationCategory cat : AdaptationCategory.values()) {
            int st = input.getIntOr("AdaptStage_" + cat.name(), 0);
            int pr = input.getIntOr("AdaptProg_" + cat.name(), 0);
            if (st > 0) this.adaptationStage.put(cat, st);
            if (pr > 0) this.adaptationProgress.put(cat, pr);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("move_controller", 4, state ->
                state.isMoving() ? state.setAndContinue(ANIM_WALK) : state.setAndContinue(ANIM_IDLE)
        ));
        controllers.add(new AnimationController<>("action_controller", 2, state -> PlayState.STOP)
                .triggerableAnim("attack", ANIM_ATTACK)
                .triggerableAnim("slash", ANIM_SLASH)
                .triggerableAnim("leap", ANIM_LEAP));
        controllers.add(new AnimationController<>("wheel_controller", 2, state -> PlayState.STOP)
                .triggerableAnim("wheel_spin", ANIM_WHEEL_SPIN));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void swing(net.minecraft.world.InteractionHand hand) {
        super.swing(hand);
        if (!this.level().isClientSide()) {
            this.triggerAnim("action_controller", "attack");
        }
    }
}
