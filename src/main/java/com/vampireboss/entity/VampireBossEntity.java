package com.vampireboss.entity;

import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.entity.projectile.BloodBeamEntity;
import com.vampireboss.entity.projectile.BloodPetalEntity;
import com.vampireboss.registry.ModDamageTypes;
import com.vampireboss.registry.ModEffects;
import com.vampireboss.registry.ModEntities;
import com.vampireboss.registry.ModItems;
import com.vampireboss.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class VampireBossEntity extends Monster implements GeoEntity {
    public static final float MAX_HP = 2500.0F;
    private static final float SINGLE_HIT_DAMAGE_CAP = 200.0F;
    private static final float BASE_REGEN_PER_SEC = 5.0F;
    private static final float BLEED_BONUS_PER_LEVEL = 3.0F;
    private static final float MAX_REGEN_PER_SEC = 40.0F;
    private static final double BLEED_SCAN_RADIUS = 32.0D;

    private static final EntityDataAccessor<Integer> ATTACK_STATE =
            SynchedEntityData.defineId(VampireBossEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DOMAIN_TICKS =
            SynchedEntityData.defineId(VampireBossEntity.class, EntityDataSerializers.INT);

    private static final int STATE_NONE = 0;
    private static final int STATE_CLAW = 1;
    private static final int STATE_BARRAGE = 2;
    private static final int STATE_DIVE = 3;
    private static final int STATE_DOMAIN = 4;
    private static final int STATE_SPEAR_RAIN = 5;
    private static final int STATE_BLOOD_BEAM = 6;
    private static final int STATE_PHANTOM_SLASH = 7;
    private static final int STATE_ROSE_TEMPEST = 8;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.vampire_boss.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.vampire_boss.walk");
    private static final RawAnimation ANIM_CLAW = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_claw");
    private static final RawAnimation ANIM_BARRAGE = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_blood_barrage");
    private static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_crimson_dive");
    private static final RawAnimation ANIM_DOMAIN = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_domain");
    private static final RawAnimation ANIM_SPEAR_RAIN = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_spear_rain");
    private static final RawAnimation ANIM_BLOOD_BEAM = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_blood_beam");
    private static final RawAnimation ANIM_PHANTOM_SLASH = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_phantom_slash");
    private static final RawAnimation ANIM_ROSE_TEMPEST = RawAnimation.begin().thenPlay("animation.vampire_boss.attack_rose_tempest");
    private static final RawAnimation ANIM_DEATH = RawAnimation.begin().thenPlayAndHold("animation.vampire_boss.death");
    private static final RawAnimation ANIM_HURT = RawAnimation.begin().thenPlay("animation.vampire_boss.hurt");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("boss.vampireboss.rosetta"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private boolean enteredPhase3 = false;
    private int highestPhase = 1;
    private int customDeathTicks = 0;
    private Vec3 domainCenter = Vec3.ZERO;
    private int lastClientAttackState = STATE_NONE;

    public VampireBossEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 500;
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACK_STATE, STATE_NONE);
        this.entityData.define(DOMAIN_TICKS, 0);
    }

    public int getAttackState() {
        return this.entityData.get(ATTACK_STATE);
    }

    public void setAttackState(int state) {
        this.entityData.set(ATTACK_STATE, state);
    }

    public int getDomainTicks() {
        return this.entityData.get(DOMAIN_TICKS);
    }

    public void setDomainTicks(int ticks) {
        this.entityData.set(DOMAIN_TICKS, Math.max(0, ticks));
    }

    public boolean isDomainActive() {
        return this.getDomainTicks() > 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HP)
                .add(Attributes.ARMOR, 24.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0D)
                .add(Attributes.ATTACK_DAMAGE, 27.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FLYING_SPEED, 0.48D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new VampireBossCombatGoal(this));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int getPhase() {
        float ratio = this.getHealth() / this.getMaxHealth();
        if (ratio <= 0.30F) {
            this.highestPhase = 3;
        } else if (ratio <= 0.65F && this.highestPhase < 2) {
            this.highestPhase = 2;
        }
        return this.highestPhase;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide() && this.isAlive()) {
            // 1. Eternal Midnight while Rosetta is alive (Blood Moon hangs overhead!)
            if (this.level() instanceof ServerLevel sl && this.tickCount % 20 == 0) {
                long timeOfDay = sl.getDayTime() % 24000L;
                if (timeOfDay < 15000L || timeOfDay > 21000L) {
                    long dayCount = sl.getDayTime() / 24000L;
                    sl.setDayTime(dayCount * 24000L + 18000L);
                }
            }

            // 2. Sunlight burning if forced to day (regeneration NEVER stops)
            if (this.isSunBurnTick() && !this.isInWaterRainOrBubble()) {
                this.setSecondsOnFire(4);
            }

            // 3. Passive custom Rose Petal & Crimson Rune aura
            if (this.level() instanceof ServerLevel sl && this.tickCount % 3 == 0) {
                double a = this.tickCount * 0.22D;
                double r = 1.25D;
                sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                        this.getX() + Math.cos(a) * r,
                        this.getY() + 0.7D + this.random.nextDouble() * 1.4D,
                        this.getZ() + Math.sin(a) * r,
                        2, 0.35, 0.25, 0.35, 0.02);
                if (this.getPhase() >= 2 && this.tickCount % 6 == 0) {
                    sl.sendParticles(ModParticles.CRIMSON_RUNE.get(),
                            this.getX() - Math.cos(a) * r,
                            this.getY() + 0.5D,
                            this.getZ() - Math.sin(a) * r,
                            1, 0.2, 0.2, 0.2, 0.01);
                }
            }

            // 4. Constant regeneration every 1 second (+5 HP base + bleeding boost)
            if (this.tickCount % 20 == 0) {
                float regen = computeRegenAndSpawnDrainParticles();
                this.heal(regen);
            }

            // 5. Domain Expansion active aura
            int dTicks = this.getDomainTicks();
            if (dTicks > 0) {
                this.setDomainTicks(dTicks - 1);
                tickDomainAura(dTicks);
            }

            // 6. Boss bar update
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            boolean dark = this.isDomainActive() || this.getPhase() == 3;
            this.bossEvent.setDarkenScreen(dark);
            this.bossEvent.setCreateWorldFog(dark);
        }
    }

    private float computeRegenAndSpawnDrainParticles() {
        List<LivingEntity> victims = this.level().getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(BLEED_SCAN_RADIUS),
                e -> e != this && e.isAlive() && e.hasEffect(ModEffects.BLEEDING.get())
        );

        float bleedBonus = 0.0F;
        for (LivingEntity victim : victims) {
            MobEffectInstance inst = victim.getEffect(ModEffects.BLEEDING.get());
            if (inst != null) {
                bleedBonus += BLEED_BONUS_PER_LEVEL * (inst.getAmplifier() + 1);
                if (this.level() instanceof ServerLevel serverLevel) {
                    spawnBloodDrainBeam(serverLevel, victim.position().add(0, 1.0, 0), this.position().add(0, 1.2, 0));
                }
            }
        }

        if (this.isDomainActive()) {
            bleedBonus *= 1.5F;
        }
        return Math.min(BASE_REGEN_PER_SEC + bleedBonus, MAX_REGEN_PER_SEC);
    }

    private void spawnBloodDrainBeam(ServerLevel level, Vec3 from, Vec3 to) {
        int steps = 14;
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) (steps + 1);
            Vec3 base = from.lerp(to, t);
            double spiral = t * Math.PI * 4.0D + this.tickCount * 0.4D;
            double offset = Math.sin(t * Math.PI) * 0.4D;
            level.sendParticles(ModParticles.BLOOD_ORB.get(),
                    base.x + Math.cos(spiral) * offset,
                    base.y + Math.sin(spiral) * offset,
                    base.z + Math.sin(spiral) * offset,
                    1, 0.03, 0.03, 0.03, 0.01);
        }
        level.sendParticles(ModParticles.CRIMSON_RUNE.get(), this.getX(), this.getY() + 1.2D, this.getZ(), 4, 0.4, 0.5, 0.4, 0.02);
    }

    private void tickDomainAura(int remainingTicks) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 center = this.domainCenter.lengthSqr() > 1.0D ? this.domainCenter : this.position();

        if (this.tickCount % 4 == 0) {
            for (int p = 0; p < 8; p++) {
                double angle = (Math.PI * 2.0D * p) / 8.0D + (this.tickCount * 0.005D);
                double px = center.x + Math.cos(angle) * 15.0D;
                double pz = center.z + Math.sin(angle) * 15.0D;
                for (int h = 0; h < 12; h += 2) {
                    serverLevel.sendParticles(h % 4 == 0 ? ModParticles.CRIMSON_RUNE.get() : ModParticles.BLOOD_ORB.get(),
                            px, center.y + h, pz, 1, 0.12, 0.18, 0.12, 0.01);
                }
            }
        }

        if (this.tickCount % 3 == 0) {
            for (int i = 0; i < 16; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double dist = 1.5D + this.random.nextDouble() * 17.0D;
                double x = center.x + Math.cos(angle) * dist;
                double y = center.y + 3.5D + this.random.nextDouble() * 9.0D;
                double z = center.z + Math.sin(angle) * dist;
                serverLevel.sendParticles(ModParticles.ROSE_PETAL.get(),
                        x, y, z, 1, 0.15, 0.2, 0.15, 0.02);
            }
        }

        if (this.tickCount % 20 == 0) {
            List<Player> players = serverLevel.getEntitiesOfClass(
                    Player.class,
                    this.getBoundingBox().inflate(BLEED_SCAN_RADIUS),
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            for (Player p : players) {
                p.hurt(ModDamageTypes.bloodMagic(this.level(), this, this), 3.0F);
            }
        }

        if (remainingTicks % 80 == 0) {
            this.playSound(SoundEvents.PHANTOM_FLAP, 1.5F, 0.85F);
            for (int i = 0; i < 20; i++) {
                CrimsonBatEntity bat = ModEntities.CRIMSON_BAT.get().create(serverLevel);
                if (bat != null) {
                    double angle = (Math.PI * 2.0D * i) / 20.0D + this.random.nextDouble() * 0.25D;
                    double radius = 2.8D + this.random.nextDouble() * 3.8D;
                    double yOff = 1.4D + this.random.nextDouble() * 3.2D;
                    bat.moveTo(this.getX() + Math.cos(angle) * radius,
                            this.getY() + yOff,
                            this.getZ() + Math.sin(angle) * radius,
                            this.random.nextFloat() * 360.0F, 0.0F);
                    if (this.getTarget() != null && this.getTarget().isAlive()) {
                        bat.setTarget(this.getTarget());
                    }
                    serverLevel.addFreshEntity(bat);
                    serverLevel.sendParticles(ModParticles.ROSE_PETAL.get(),
                            bat.getX(), bat.getY() + 0.3D, bat.getZ(),
                            3, 0.2, 0.2, 0.2, 0.03);
                }
            }
        }
    }

    public void applyLifesteal(LivingEntity target, float baseHeal) {
        if (target == null) {
            this.heal(baseHeal);
            return;
        }
        MobEffectInstance inst = target.getEffect(ModEffects.BLEEDING.get());
        float mult = inst == null ? 1.0F : 1.0F + 0.2F * (inst.getAmplifier() + 1);
        this.heal(baseHeal * mult);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount = Math.min(amount, SINGLE_HIT_DAMAGE_CAP);
        }
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && this.getAttackState() == STATE_NONE) {
            this.triggerAnim("hurt_controller", "hurt");
        }
        return result;
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel sl) {
            this.setDomainTicks(0);
            this.bossEvent.setDarkenScreen(false);
            this.bossEvent.setCreateWorldFog(false);
            this.bossEvent.setProgress(0.0F);
            this.bossEvent.removeAllPlayers();

            // Restore morning sky if no other living VampireBossEntity remains
            boolean otherAlive = false;
            for (var e : sl.getAllEntities()) {
                if (e instanceof VampireBossEntity other && other != this && other.isAlive() && !other.isDeadOrDying()) {
                    otherAlive = true;
                    break;
                }
            }
            if (!otherAlive) {
                long dayCount = sl.getDayTime() / 24000L;
                sl.setDayTime((dayCount + 1L) * 24000L + 1000L);
            }
        }
    }

    @Override
    protected void tickDeath() {
        this.customDeathTicks++;
        if (this.level() instanceof ServerLevel serverLevel && this.customDeathTicks % 2 == 0) {
            double r = 0.5D + (this.customDeathTicks / 48.0D) * 2.5D;
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * 2.0D * i) / 8.0D + this.customDeathTicks * 0.25D;
                serverLevel.sendParticles(ModParticles.ROSE_PETAL.get(),
                        this.getX() + Math.cos(a) * r,
                        this.getY() + 0.5D + (this.customDeathTicks / 48.0D) * 2.5D,
                        this.getZ() + Math.sin(a) * r,
                        1, 0.1, 0.1, 0.1, 0.03);
            }
            if (this.customDeathTicks == 44) {
                serverLevel.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY() + 1.2D, this.getZ(), 1, 0, 0, 0, 0);
            }
        }
        if (this.customDeathTicks >= 48 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.CRIMSON_ROSE_RAPIER.get()));
        this.spawnAtLocation(new ItemStack(ModItems.NIGHT_PRINCESS_WINGS.get()));
        this.spawnAtLocation(new ItemStack(ModItems.BLOOD_ROSE_BROOCH.get()));
        this.spawnAtLocation(new ItemStack(ModItems.CRIMSON_CHALICE.get()));
        this.spawnAtLocation(new ItemStack(Items.NETHER_STAR, 3));
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        if (name != null) {
            this.bossEvent.setName(name);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DomainTicks", this.getDomainTicks());
        tag.putBoolean("EnteredPhase3", this.enteredPhase3);
        tag.putInt("HighestPhase", this.highestPhase);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDomainTicks(tag.getInt("DomainTicks"));
        this.enteredPhase3 = tag.getBoolean("EnteredPhase3");
        this.highestPhase = Math.max(1, tag.getInt("HighestPhase"));
        if (this.enteredPhase3) {
            this.highestPhase = 3;
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 3, state -> {
            if (this.isDeadOrDying()) {
                return state.setAndContinue(ANIM_DEATH);
            }
            int atk = this.getAttackState();
            if (atk != this.lastClientAttackState) {
                this.lastClientAttackState = atk;
                if (atk != STATE_NONE) {
                    state.getController().forceAnimationReset();
                }
            }
            return switch (atk) {
                case STATE_CLAW -> state.setAndContinue(ANIM_CLAW);
                case STATE_BARRAGE -> state.setAndContinue(ANIM_BARRAGE);
                case STATE_DIVE -> state.setAndContinue(ANIM_DIVE);
                case STATE_DOMAIN -> state.setAndContinue(ANIM_DOMAIN);
                case STATE_SPEAR_RAIN -> state.setAndContinue(ANIM_SPEAR_RAIN);
                case STATE_BLOOD_BEAM -> state.setAndContinue(ANIM_BLOOD_BEAM);
                case STATE_PHANTOM_SLASH -> state.setAndContinue(ANIM_PHANTOM_SLASH);
                case STATE_ROSE_TEMPEST -> state.setAndContinue(ANIM_ROSE_TEMPEST);
                default -> (state.isMoving() || this.getDeltaMovement().horizontalDistanceSqr() > 0.008D)
                        ? state.setAndContinue(ANIM_WALK)
                        : state.setAndContinue(ANIM_IDLE);
            };
        }));

        controllers.add(new AnimationController<>(this, "hurt_controller", 1, state -> PlayState.STOP)
                .triggerableAnim("hurt", ANIM_HURT));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public void announceAttack(String langKey) {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        Component attackName = Component.translatable(langKey);
        Component chatMsg = Component.translatable("message.vampireboss.attack_chat", attackName);
        Component actionBarMsg = Component.translatable("message.vampireboss.attack_bar", attackName);
        List<ServerPlayer> players = sl.getEntitiesOfClass(
                ServerPlayer.class,
                this.getBoundingBox().inflate(64.0D),
                LivingEntity::isAlive
        );
        for (ServerPlayer p : players) {
            p.sendSystemMessage(chatMsg);
            p.displayClientMessage(actionBarMsg, true);
        }
    }

    // --- Boss Combat AI State Machine (8 Distinct Flashy Attacks) ---
    private enum AttackType {
        NONE(0, STATE_NONE, null),
        CLAW(24, STATE_CLAW, "attack.vampireboss.claw"),
        BARRAGE(40, STATE_BARRAGE, "attack.vampireboss.barrage"),
        DIVE(32, STATE_DIVE, "attack.vampireboss.dive"),
        DOMAIN(64, STATE_DOMAIN, "attack.vampireboss.domain"),
        SPEAR_RAIN(60, STATE_SPEAR_RAIN, "attack.vampireboss.spear_rain"),
        BLOOD_BEAM(72, STATE_BLOOD_BEAM, "attack.vampireboss.blood_beam"),
        PHANTOM_SLASH(56, STATE_PHANTOM_SLASH, "attack.vampireboss.phantom_slash"),
        ROSE_TEMPEST(100, STATE_ROSE_TEMPEST, "attack.vampireboss.rose_tempest");

        final int duration;
        final int stateId;
        final String langKey;

        AttackType(int duration, int stateId, String langKey) {
            this.duration = duration;
            this.stateId = stateId;
            this.langKey = langKey;
        }
    }

    private static class VampireBossCombatGoal extends Goal {
        private final VampireBossEntity boss;
        private AttackType currentAttack = AttackType.NONE;
        private AttackType lastAttack = AttackType.NONE;
        private int attackTick = 0;
        private int cooldown = 20;
        private int domainCooldown = 0;
        private Vec3 diveTargetPos = Vec3.ZERO;
        private Vec3 diveImpactPos = Vec3.ZERO;
        private float strafeAngle = 0.0F;

        // Blood Moon Cannon beam state
        private BloodBeamEntity activeBeam = null;
        private Vec3 beamCurrentEnd = Vec3.ZERO;

        // Phantom Slash carved lines
        private final List<Vec3> slashStarts = new ArrayList<>();
        private final List<Vec3> slashEnds = new ArrayList<>();

        public VampireBossCombatGoal(VampireBossEntity boss) {
            this.boss = boss;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = boss.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void stop() {
            this.currentAttack = AttackType.NONE;
            this.attackTick = 0;
            this.boss.setAttackState(STATE_NONE);
            if (this.activeBeam != null) {
                this.activeBeam.discard();
                this.activeBeam = null;
            }
        }

        @Override
        public void tick() {
            LivingEntity target = boss.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }

            boss.getLookControl().setLookAt(target, 35.0F, 35.0F);
            if (this.domainCooldown > 0) {
                this.domainCooldown--;
            }

            if (this.currentAttack != AttackType.NONE) {
                tickCurrentAttack(target);
                return;
            }

            if (boss.getPhase() == 3 && !boss.enteredPhase3) {
                boss.enteredPhase3 = true;
                startAttack(AttackType.DOMAIN, target);
                return;
            }

            glideAroundTarget(target);

            if (this.cooldown > 0) {
                this.cooldown--;
                return;
            }

            AttackType next = chooseNextAttack(target);
            startAttack(next, target);
        }

        private AttackType chooseNextAttack(LivingEntity target) {
            int phase = boss.getPhase();
            if (phase == 3 && this.domainCooldown <= 0 && !boss.isDomainActive()) {
                return AttackType.DOMAIN;
            }

            double distSq = boss.distanceToSqr(target);
            List<AttackType> pool = new ArrayList<>();
            pool.add(AttackType.BARRAGE);
            pool.add(AttackType.SPEAR_RAIN);
            pool.add(AttackType.BLOOD_BEAM);
            pool.add(AttackType.PHANTOM_SLASH);
            pool.add(AttackType.ROSE_TEMPEST);
            if (distSq < 100.0D) {
                pool.add(AttackType.CLAW);
                pool.add(AttackType.CLAW);
            }
            if (phase >= 2 || distSq > 49.0D) {
                pool.add(AttackType.DIVE);
            }
            pool.removeIf(a -> a == this.lastAttack && pool.size() > 1);
            return pool.get(boss.random.nextInt(pool.size()));
        }

        private void glideAroundTarget(LivingEntity target) {
            this.strafeAngle += 0.06F * (boss.getPhase() >= 2 ? 1.35F : 1.0F);
            double desiredDist = 7.5D;
            double desiredX = target.getX() + Math.cos(this.strafeAngle) * desiredDist;
            double desiredY = target.getY() + 2.6D + Math.sin(boss.tickCount * 0.08D) * 0.5D;
            double desiredZ = target.getZ() + Math.sin(this.strafeAngle) * desiredDist;

            Vec3 diff = new Vec3(desiredX - boss.getX(), desiredY - boss.getY(), desiredZ - boss.getZ());
            double speed = boss.getPhase() >= 2 ? 0.38D : 0.30D;
            if (diff.lengthSqr() > 0.25D) {
                boss.setDeltaMovement(diff.normalize().scale(speed));
            }
        }

        private void startAttack(AttackType type, LivingEntity target) {
            this.currentAttack = type;
            this.lastAttack = type;
            this.attackTick = 0;
            this.boss.setAttackState(type.stateId);
            this.diveTargetPos = target.position();
            this.diveImpactPos = target.position();
            this.slashStarts.clear();
            this.slashEnds.clear();

            if (type.langKey != null) {
                this.boss.announceAttack(type.langKey);
            }

            if (type == AttackType.DOMAIN) {
                this.domainCooldown = 500;
            }
        }

        private void tickCurrentAttack(LivingEntity target) {
            this.attackTick++;

            switch (this.currentAttack) {
                case CLAW -> tickClaw(target);
                case BARRAGE -> tickBarrage(target);
                case DIVE -> tickDive(target);
                case DOMAIN -> tickDomain();
                case SPEAR_RAIN -> tickSpearRain(target);
                case BLOOD_BEAM -> tickBloodBeam(target);
                case PHANTOM_SLASH -> tickPhantomSlash(target);
                case ROSE_TEMPEST -> tickRoseTempest(target);
                default -> {}
            }

            if (this.attackTick >= this.currentAttack.duration) {
                if (this.activeBeam != null) {
                    this.activeBeam.discard();
                    this.activeBeam = null;
                }
                this.currentAttack = AttackType.NONE;
                this.attackTick = 0;
                this.boss.setAttackState(STATE_NONE);
                int phase = boss.getPhase();
                this.cooldown = phase == 3 ? 16 : (phase == 2 ? 22 : 28);
            }
        }

        // 1) Close-range Claw Cross-Slash
        private void tickClaw(LivingEntity target) {
            if (this.attackTick == 1) {
                boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.4F);
            }
            if (this.attackTick <= 6) {
                Vec3 toTarget = target.position().add(0, 0.4D, 0).subtract(boss.position());
                double dist = toTarget.length();
                if (dist > 2.2D) {
                    boss.setDeltaMovement(toTarget.normalize().scale(Math.min(1.45D, dist * 0.35D)));
                } else {
                    boss.setDeltaMovement(Vec3.ZERO);
                }
            }
            if (this.attackTick <= 8 && boss.level() instanceof ServerLevel sl) {
                sl.sendParticles(ModParticles.ROSE_PETAL.get(), boss.getX(), boss.getY() + 1.1D, boss.getZ(),
                        4, 0.3, 0.6, 0.3, 0.04);
                sl.sendParticles(ModParticles.BLOOD_ORB.get(), boss.getX(), boss.getY() + 1.1D, boss.getZ(),
                        3, 0.25, 0.4, 0.25, 0.02);
            }
            if (this.attackTick == 8 || this.attackTick == 16) {
                double reach = 4.6D;
                AABB box = boss.getBoundingBox().inflate(reach, 2.2D, reach);
                List<LivingEntity> victims = boss.level().getEntitiesOfClass(
                        LivingEntity.class, box, e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive());
                for (LivingEntity v : victims) {
                    v.hurt(boss.damageSources().mobAttack(boss), 24.0F);
                    BleedingEffect.applyStack(v, 1);
                    boss.applyLifesteal(v, 12.0F);
                }
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, this.attackTick == 8 ? 1.1F : 1.35F);
                boss.playSound(SoundEvents.TRIDENT_THROW, 1.0F, 1.45F);
                if (boss.level() instanceof ServerLevel sl) {
                    spawnCrescentSlashArc(sl, this.attackTick == 8 ? 1.0D : -1.0D);
                }
            }
        }

        private void spawnCrescentSlashArc(ServerLevel sl, double tiltSign) {
            Vec3 forward = boss.getLookAngle().multiply(1, 0, 1);
            if (forward.lengthSqr() < 0.01D) {
                forward = new Vec3(0, 0, 1);
            }
            forward = forward.normalize();
            Vec3 right = new Vec3(-forward.z, 0, forward.x);
            Vec3 origin = boss.position().add(0, 1.25D, 0);

            for (int i = -14; i <= 14; i++) {
                double angle = Math.toRadians(i * 5.5D);
                double radius = 3.2D;
                Vec3 p = origin
                        .add(forward.scale(Math.cos(angle) * radius))
                        .add(right.scale(Math.sin(angle) * radius))
                        .add(0, Math.sin(angle) * 1.1D * tiltSign, 0);
                sl.sendParticles(ModParticles.BLOOD_SLASH.get(), p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.01);
                if (i % 3 == 0) {
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), p.x, p.y, p.z, 1, 0.12, 0.12, 0.12, 0.04);
                }
            }
        }

        // 2) Full 3D 360-degree Spherical Bullet-Hell
        private void tickBarrage(LivingEntity target) {
            boss.setDeltaMovement(0, this.attackTick < 12 ? 0.16D : 0.0D, 0);

            if (this.attackTick <= 34 && boss.level() instanceof ServerLevel sl && this.attackTick % 2 == 0) {
                double spin = this.attackTick * 0.16D;
                double radius = 3.4D;
                for (int i = 0; i < 16; i++) {
                    double a = spin + (Math.PI * 2.0D * i) / 16.0D;
                    sl.sendParticles(i % 2 == 0 ? ModParticles.CRIMSON_RUNE.get() : ModParticles.BLOOD_ORB.get(),
                            boss.getX() + Math.cos(a) * radius,
                            boss.getY() + 0.35D,
                            boss.getZ() + Math.sin(a) * radius,
                            1, 0.02, 0.02, 0.02, 0.0);
                }
            }

            if (this.attackTick == 16 || this.attackTick == 24 || this.attackTick == 32) {
                int phase = boss.getPhase();
                double offsetAngle = this.attackTick * 0.45D;
                double speed = phase >= 2 ? 0.90D : 0.74D;

                double[] pitches = phase >= 2
                        ? new double[]{-38.0D, -16.0D, 6.0D, 28.0D, 46.0D}
                        : new double[]{-30.0D, -6.0D, 18.0D, 40.0D};
                int[] counts = phase >= 2
                        ? new int[]{8, 12, 14, 12, 6}
                        : new int[]{8, 12, 10, 6};

                for (int layer = 0; layer < pitches.length; layer++) {
                    double pitchRad = Math.toRadians(pitches[layer]);
                    double cosP = Math.cos(pitchRad);
                    double sinP = Math.sin(pitchRad);
                    int count = counts[layer];
                    double layerOffset = offsetAngle + layer * 0.32D;

                    for (int i = 0; i < count; i++) {
                        double yawRad = layerOffset + (Math.PI * 2.0D * i) / count;
                        BloodPetalEntity petal = new BloodPetalEntity(boss.level(), boss, false, 13.5F);
                        petal.setPos(boss.getX(), boss.getY() + 1.5D, boss.getZ());
                        Vec3 dir = new Vec3(Math.cos(yawRad) * cosP, sinP, Math.sin(yawRad) * cosP).normalize();
                        petal.setDeltaMovement(dir.scale(speed));
                        boss.level().addFreshEntity(petal);
                    }
                }

                int spearCount = phase == 3 ? 4 : (phase == 2 ? 3 : 2);
                for (int s = 0; s < spearCount; s++) {
                    double spread = (s - (spearCount - 1) / 2.0D) * 1.1D;
                    BloodPetalEntity spear = new BloodPetalEntity(boss.level(), boss, true, 18.0F);
                    spear.setPos(boss.getX() + spread, boss.getY() + 2.4D, boss.getZ());
                    spear.setHomingTarget(target);
                    Vec3 toTarget = target.position().add(0, 1.0, 0).subtract(spear.position()).normalize();
                    spear.setDeltaMovement(toTarget.scale(0.88D));
                    boss.level().addFreshEntity(spear);
                }

                boss.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.4F, 1.25F);
                boss.playSound(SoundEvents.BLAZE_SHOOT, 1.0F, 1.35F);
                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), boss.getX(), boss.getY() + 1.6D, boss.getZ(),
                            18, 1.2, 0.8, 1.2, 0.08);
                }
            }
        }

        // 3) Crimson Dive + Shockwave
        private void tickDive(LivingEntity target) {
            if (this.attackTick <= 13) {
                boss.setDeltaMovement(0, 0.36D, 0);
                this.diveTargetPos = target.position();

                if (boss.level() instanceof ServerLevel sl) {
                    double spin = this.attackTick * 0.55D;
                    for (int i = 0; i < 6; i++) {
                        double a = spin + (Math.PI * 2.0D * i) / 6.0D;
                        sl.sendParticles(ModParticles.BLOOD_ORB.get(),
                                boss.getX() + Math.cos(a) * 1.4D,
                                boss.getY() + 1.0D,
                                boss.getZ() + Math.sin(a) * 1.4D,
                                1, 0.05, 0.05, 0.05, 0.02);
                    }
                    double warnRadius = Mth.lerp(this.attackTick / 13.0D, 4.8D, 1.8D);
                    for (int i = 0; i < 16; i++) {
                        double a = (Math.PI * 2.0D * i) / 16.0D;
                        sl.sendParticles(ModParticles.CRIMSON_RUNE.get(),
                                diveTargetPos.x + Math.cos(a) * warnRadius,
                                diveTargetPos.y + 0.2D,
                                diveTargetPos.z + Math.sin(a) * warnRadius,
                                1, 0.02, 0.02, 0.02, 0.0);
                    }
                    for (int h = 0; h < 7; h++) {
                        sl.sendParticles(ModParticles.BLOOD_ORB.get(),
                                diveTargetPos.x, diveTargetPos.y + h * 1.2D, diveTargetPos.z,
                                1, 0.05, 0.05, 0.05, 0.0);
                    }
                }
            } else if (this.attackTick <= 18) {
                Vec3 dir = diveTargetPos.subtract(boss.position());
                if (dir.lengthSqr() > 0.2D) {
                    boss.setDeltaMovement(dir.normalize().scale(2.1D));
                }
                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.BLOOD_SLASH.get(), boss.getX(), boss.getY() + 1.0D, boss.getZ(),
                            6, 0.4, 0.4, 0.4, 0.04);
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), boss.getX(), boss.getY() + 1.0D, boss.getZ(),
                            6, 0.4, 0.4, 0.4, 0.05);
                }
            }

            if (this.attackTick == 18) {
                boss.setDeltaMovement(Vec3.ZERO);
                this.diveImpactPos = boss.position();
                AABB impactBox = boss.getBoundingBox().inflate(5.4D, 2.8D, 5.4D);
                List<LivingEntity> victims = boss.level().getEntitiesOfClass(
                        LivingEntity.class, impactBox, e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive());
                for (LivingEntity v : victims) {
                    v.hurt(boss.damageSources().mobAttack(boss), 33.0F);
                    BleedingEffect.applyStack(v, 2);
                    boss.applyLifesteal(v, 25.0F);
                    Vec3 kb = v.position().subtract(boss.position()).normalize();
                    v.push(kb.x * 1.5D, 0.72D, kb.z * 1.5D);
                }
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.85F);
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 1.2F);

                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLASH, diveImpactPos.x, diveImpactPos.y + 1.0D, diveImpactPos.z, 1, 0, 0, 0, 0);
                    for (int h = 0; h < 14; h++) {
                        sl.sendParticles(h % 2 == 0 ? ModParticles.BLOOD_SLASH.get() : ModParticles.BLOOD_ORB.get(),
                                diveImpactPos.x, diveImpactPos.y + h * 0.6D, diveImpactPos.z,
                                5, 0.55, 0.2, 0.55, 0.05);
                    }
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), diveImpactPos.x, diveImpactPos.y + 1.0D, diveImpactPos.z,
                            35, 1.8, 1.2, 1.8, 0.12);
                }
            }

            if (this.attackTick >= 19 && this.attackTick <= 26 && boss.level() instanceof ServerLevel sl) {
                double ringR = (this.attackTick - 18) * 1.1D;
                int pts = 20 + (this.attackTick - 18) * 4;
                for (int i = 0; i < pts; i++) {
                    double a = (Math.PI * 2.0D * i) / pts;
                    sl.sendParticles(i % 2 == 0 ? ModParticles.BLOOD_SLASH.get() : ModParticles.CRIMSON_RUNE.get(),
                            diveImpactPos.x + Math.cos(a) * ringR,
                            diveImpactPos.y + 0.35D,
                            diveImpactPos.z + Math.sin(a) * ringR,
                            1, 0.05, 0.12, 0.05, 0.02);
                }
            }
        }

        // 4) Domain Expansion: Blood Cathedral
        private void tickDomain() {
            boss.setDeltaMovement(0, this.attackTick < 24 ? 0.14D : 0.0D, 0);

            if (this.attackTick < 36 && boss.level() instanceof ServerLevel sl) {
                if (this.attackTick % 2 == 0) {
                    double moonR = Mth.lerp(this.attackTick / 36.0D, 0.6D, 2.4D);
                    Vec3 moonCenter = boss.position().add(0, 4.8D, 0);
                    for (int i = 0; i < 16; i++) {
                        double theta = boss.random.nextDouble() * Math.PI * 2.0D;
                        double phi = Math.acos(2.0D * boss.random.nextDouble() - 1.0D);
                        sl.sendParticles(ModParticles.BLOOD_ORB.get(),
                                moonCenter.x + moonR * Math.sin(phi) * Math.cos(theta),
                                moonCenter.y + moonR * Math.cos(phi),
                                moonCenter.z + moonR * Math.sin(phi) * Math.sin(theta),
                                1, 0.02, 0.02, 0.02, 0.0);
                    }
                    double r = Mth.lerp(this.attackTick / 36.0D, 9.0D, 1.5D);
                    for (int i = 0; i < 12; i++) {
                        double a = (Math.PI * 2.0D * i) / 12.0D + this.attackTick * 0.2D;
                        sl.sendParticles(i % 2 == 0 ? ModParticles.CRIMSON_RUNE.get() : ModParticles.ROSE_PETAL.get(),
                                boss.getX() + Math.cos(a) * r,
                                boss.getY() + (this.attackTick % 12) * 0.35D,
                                boss.getZ() + Math.sin(a) * r,
                                1, 0.05, 0.1, 0.05, 0.03);
                    }
                }
                if (this.attackTick == 1) {
                    boss.playSound(SoundEvents.BEACON_ACTIVATE, 1.6F, 0.7F);
                }
            }

            if (this.attackTick == 36) {
                boss.setDomainTicks(300);
                boss.domainCenter = boss.position();
                boss.playSound(SoundEvents.WITHER_SPAWN, 1.6F, 0.82F);
                boss.playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.2F, 0.9F);
                boss.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 1.1F);

                List<LivingEntity> victims = boss.level().getEntitiesOfClass(
                        LivingEntity.class,
                        boss.getBoundingBox().inflate(BLEED_SCAN_RADIUS),
                        e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive()
                );
                for (LivingEntity v : victims) {
                    v.hurt(ModDamageTypes.bloodMagic(boss.level(), boss, boss), 21.0F);
                    BleedingEffect.applyStack(v, 1);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
                }

                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLASH, boss.getX(), boss.getY() + 2.0D, boss.getZ(), 2, 0.5, 0.5, 0.5, 0);
                    for (int ring = 1; ring <= 5; ring++) {
                        double elev = (Math.PI * 0.45D * ring) / 5.0D;
                        double ringR = Math.cos(elev) * 16.0D;
                        double ringY = Math.sin(elev) * 12.0D;
                        int count = 24;
                        for (int i = 0; i < count; i++) {
                            double a = (Math.PI * 2.0D * i) / count;
                            sl.sendParticles(ring % 2 == 0 ? ModParticles.CRIMSON_RUNE.get() : ModParticles.ROSE_PETAL.get(),
                                    boss.getX() + Math.cos(a) * ringR,
                                    boss.getY() + ringY,
                                    boss.getZ() + Math.sin(a) * ringR,
                                    1, 0.1, 0.1, 0.1, 0.02);
                        }
                    }
                }
            }
        }

        // 5) NEW: Scarlet Rain — 16 hovering giant 3D blood spears surrounding player + staggered launch
        private void tickSpearRain(LivingEntity target) {
            boss.setDeltaMovement(0, this.attackTick < 14 ? 0.20D : 0.0D, 0);

            if (this.attackTick == 1) {
                boss.playSound(SoundEvents.BEACON_ACTIVATE, 1.4F, 1.35F);
            }

            // Spawn 16 giant hovering blood spears in a 360-degree overhead dome around target (ticks 4..34)
            if (this.attackTick >= 4 && this.attackTick <= 34 && this.attackTick % 2 == 0) {
                int idx = (this.attackTick - 4) / 2; // 0..15
                double angle = (Math.PI * 2.0D * idx) / 16.0D;
                double radius = 6.5D + (idx % 2) * 2.2D;
                double height = 5.5D + (idx % 3) * 1.6D;
                Vec3 spawnPos = target.position().add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);

                BloodPetalEntity spear = new BloodPetalEntity(boss.level(), boss, true, 19.5F);
                spear.setExplosiveSpear(true);
                spear.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                spear.setHomingTarget(target);
                Vec3 aim = target.position().add(0, 1.0, 0).subtract(spawnPos).normalize();
                spear.setAimVector(aim);
                spear.setHoverDelay(22 + (idx % 4) * 3, 1.65D);
                boss.level().addFreshEntity(spear);

                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.CRIMSON_RUNE.get(), spawnPos.x, spawnPos.y, spawnPos.z, 6, 0.35, 0.35, 0.35, 0.02);
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), spawnPos.x, spawnPos.y, spawnPos.z, 5, 0.3, 0.3, 0.3, 0.04);
                }
                if (idx % 3 == 0) {
                    boss.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.85F + idx * 0.04F);
                }
            }
        }

        // 6) NEW: Blood Moon Cannon — Giant 3D sweeping crimson laser beam!
        private void tickBloodBeam(LivingEntity target) {
            boss.setDeltaMovement(0, this.attackTick < 14 ? 0.12D : 0.0D, 0);
            Vec3 muzzle = boss.position().add(0, 1.45D, 0).add(boss.getLookAngle().scale(0.9D));

            if (this.attackTick < 24) {
                if (this.attackTick == 1) {
                    boss.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 0.85F);
                }
                if (boss.level() instanceof ServerLevel sl && this.attackTick % 2 == 0) {
                    double r = Mth.lerp(this.attackTick / 24.0D, 3.2D, 0.4D);
                    for (int i = 0; i < 12; i++) {
                        double a = (Math.PI * 2.0D * i) / 12.0D + this.attackTick * 0.3D;
                        sl.sendParticles(i % 2 == 0 ? ModParticles.BLOOD_ORB.get() : ModParticles.CRIMSON_RUNE.get(),
                                muzzle.x + Math.cos(a) * r,
                                muzzle.y + Math.sin(a) * r,
                                muzzle.z + Math.sin(a) * r,
                                1, 0.03, 0.03, 0.03, 0.0);
                    }
                }
                this.beamCurrentEnd = target.position().add(0, 1.0D, 0);
                return;
            }

            // Fire & sweep beam from tick 24 to tick 66!
            if (this.attackTick == 24) {
                Vec3 dir = this.beamCurrentEnd.subtract(muzzle).normalize();
                Vec3 farEnd = muzzle.add(dir.scale(28.0D));
                this.beamCurrentEnd = farEnd;
                this.activeBeam = new BloodBeamEntity(boss.level(), muzzle, farEnd, 1.15F, 44);
                boss.level().addFreshEntity(this.activeBeam);
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.6F, 0.78F);
                boss.playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.3F, 1.05F);
            }

            if (this.attackTick >= 24 && this.attackTick <= 66 && this.activeBeam != null) {
                Vec3 desiredDir = target.position().add(0, 1.0D, 0).subtract(muzzle).normalize();
                Vec3 desiredEnd = muzzle.add(desiredDir.scale(28.0D));
                // Smooth slow sweep toward player so it feels intense yet dodgeable
                this.beamCurrentEnd = this.beamCurrentEnd.lerp(desiredEnd, 0.09D);
                Vec3 sweptDir = this.beamCurrentEnd.subtract(muzzle).normalize();
                Vec3 end = muzzle.add(sweptDir.scale(28.0D));

                this.activeBeam.setPos(muzzle.x, muzzle.y, muzzle.z);
                this.activeBeam.setEndPos(end);

                // Beam collision & ground eruption particles along the laser line
                if (boss.level() instanceof ServerLevel sl) {
                    if (this.attackTick % 2 == 0) {
                        for (int step = 2; step <= 26; step += 3) {
                            Vec3 p = muzzle.add(sweptDir.scale(step));
                            sl.sendParticles(ModParticles.ROSE_PETAL.get(), p.x, p.y, p.z, 1, 0.45, 0.45, 0.45, 0.04);
                            if (step % 6 == 0) {
                                sl.sendParticles(ModParticles.BLOOD_SLASH.get(), p.x, p.y, p.z, 1, 0.35, 0.35, 0.35, 0.03);
                            }
                        }
                    }
                    if (this.attackTick % 4 == 0) {
                        AABB search = new AABB(muzzle, end).inflate(2.2D);
                        List<LivingEntity> victims = sl.getEntitiesOfClass(
                                LivingEntity.class, search, e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive());
                        for (LivingEntity v : victims) {
                            Vec3 toV = v.position().add(0, 1.0, 0).subtract(muzzle);
                            double proj = toV.dot(sweptDir);
                            if (proj > 0.0D && proj < 28.0D) {
                                Vec3 closest = muzzle.add(sweptDir.scale(proj));
                                if (closest.distanceToSqr(v.position().add(0, 1.0, 0)) < 3.6D) {
                                    v.hurt(ModDamageTypes.bloodMagic(boss.level(), boss, boss), 12.0F);
                                    BleedingEffect.applyStack(v, 1);
                                    boss.applyLifesteal(v, 6.0F);
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7) NEW: Crimson Phantom Slash — 4 high-speed teleports carving 4 glowing lines that detonate together!
        private void tickPhantomSlash(LivingEntity target) {
            if (this.attackTick == 6 || this.attackTick == 15 || this.attackTick == 24 || this.attackTick == 33) {
                int idx = (this.attackTick - 6) / 9; // 0..3
                double angle = idx * (Math.PI * 0.5D) + 0.4D;
                Vec3 startPos = target.position().add(Math.cos(angle) * 5.2D, 1.2D + (idx % 2) * 1.2D, Math.sin(angle) * 5.2D);
                Vec3 endPos = target.position().add(-Math.cos(angle) * 5.2D, 1.2D + ((idx + 1) % 2) * 1.2D, -Math.sin(angle) * 5.2D);

                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), boss.getX(), boss.getY() + 1.0D, boss.getZ(), 14, 0.5, 0.7, 0.5, 0.06);
                }

                boss.setPos(endPos.x, endPos.y, endPos.z);
                boss.setDeltaMovement(Vec3.ZERO);
                this.slashStarts.add(startPos);
                this.slashEnds.add(endPos);

                boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.3F, 1.25F + idx * 0.1F);
                boss.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 1.3F);

                if (boss.level() instanceof ServerLevel sl) {
                    for (int i = 0; i <= 18; i++) {
                        Vec3 p = startPos.lerp(endPos, i / 18.0D);
                        sl.sendParticles(ModParticles.BLOOD_SLASH.get(), p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.0);
                    }
                }
            }

            // Keep carved crimson lines glowing until detonation
            if (this.attackTick > 6 && this.attackTick < 46 && this.attackTick % 4 == 0 && boss.level() instanceof ServerLevel sl) {
                for (int l = 0; l < this.slashStarts.size(); l++) {
                    Vec3 a = this.slashStarts.get(l);
                    Vec3 b = this.slashEnds.get(l);
                    for (int i = 0; i <= 12; i++) {
                        Vec3 p = a.lerp(b, i / 12.0D);
                        sl.sendParticles(ModParticles.BLOOD_ORB.get(), p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.0);
                    }
                }
            }

            // Simultaneous Judgment Detonation at tick 46!
            if (this.attackTick == 46) {
                boss.playSound(SoundEvents.TRIDENT_THUNDER, 1.5F, 1.15F);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.3F, 1.25F);

                if (boss.level() instanceof ServerLevel sl) {
                    for (int l = 0; l < this.slashStarts.size(); l++) {
                        Vec3 a = this.slashStarts.get(l);
                        Vec3 b = this.slashEnds.get(l);
                        for (int i = 0; i <= 16; i++) {
                            Vec3 p = a.lerp(b, i / 16.0D);
                            sl.sendParticles(ModParticles.BLOOD_SLASH.get(), p.x, p.y, p.z, 2, 0.25, 0.25, 0.25, 0.05);
                            if (i % 3 == 0) {
                                sl.sendParticles(ModParticles.ROSE_PETAL.get(), p.x, p.y, p.z, 2, 0.3, 0.3, 0.3, 0.08);
                            }
                        }
                    }
                    Vec3 center = target.position();
                    sl.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1.2D, center.z, 1, 0, 0, 0, 0);
                    AABB box = new AABB(center, center).inflate(5.8D, 3.5D, 5.8D);
                    List<LivingEntity> victims = sl.getEntitiesOfClass(
                            LivingEntity.class, box, e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive());
                    for (LivingEntity v : victims) {
                        v.hurt(ModDamageTypes.bloodMagic(boss.level(), boss, boss), 30.0F);
                        BleedingEffect.applyStack(v, 2);
                        boss.applyLifesteal(v, 20.0F);
                    }
                }
            }
        }

        // 8) Scarlet Tempest — 14-block crimson rose tornado -> explosion -> 7-wave 3D Berserk Danmaku Rush!
        private void tickRoseTempest(LivingEntity target) {
            boss.setDeltaMovement(0, this.attackTick < 14 ? 0.10D : 0.0D, 0);

            if (this.attackTick == 1) {
                boss.playSound(SoundEvents.ELYTRA_FLYING, 1.4F, 0.7F);
                boss.playSound(SoundEvents.WITHER_AMBIENT, 1.2F, 1.1F);
            }

            // Phase A (ticks 1..50): 14-block double-helix rose tornado pulling players in
            if (this.attackTick <= 50 && boss.level() instanceof ServerLevel sl) {
                double baseSpin = this.attackTick * 0.42D;
                for (int h = 0; h < 14; h++) {
                    double frac = h / 14.0D;
                    double r = 1.6D + frac * 6.5D;
                    for (int strand = 0; strand < 2; strand++) {
                        double a = baseSpin + h * 0.48D + strand * Math.PI;
                        double x = boss.getX() + Math.cos(a) * r;
                        double y = boss.getY() - 0.5D + h;
                        double z = boss.getZ() + Math.sin(a) * r;
                        sl.sendParticles(h % 3 == 0 ? ModParticles.CRIMSON_RUNE.get() : ModParticles.ROSE_PETAL.get(),
                                x, y, z, 1, 0.12, 0.12, 0.12, 0.02);
                    }
                }

                List<Player> players = sl.getEntitiesOfClass(
                        Player.class,
                        boss.getBoundingBox().inflate(14.0D),
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                );
                for (Player p : players) {
                    Vec3 pull = boss.position().subtract(p.position());
                    if (pull.lengthSqr() > 9.0D) {
                        Vec3 v = pull.normalize().scale(0.11D);
                        p.push(v.x, 0.02D, v.z);
                        p.hurtMarked = true;
                    }
                }

                if (this.attackTick % 10 == 0) {
                    CrimsonBatEntity bat = ModEntities.CRIMSON_BAT.get().create(sl);
                    if (bat != null) {
                        bat.moveTo(boss.getX(), boss.getY() + 2.0D, boss.getZ(), boss.random.nextFloat() * 360.0F, 0.0F);
                        if (target != null && target.isAlive()) {
                            bat.setTarget(target);
                        }
                        sl.addFreshEntity(bat);
                    }
                    boss.playSound(SoundEvents.PHANTOM_FLAP, 1.3F, 0.9F);
                }
            }

            // Phase B (tick 52): Outward Tornado Explosion clearing space for Berserk Danmaku
            if (this.attackTick == 52) {
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.9F);
                boss.playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.4F, 1.0F);

                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLASH, boss.getX(), boss.getY() + 1.5D, boss.getZ(), 2, 0.4, 0.4, 0.4, 0);
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(), boss.getX(), boss.getY() + 1.5D, boss.getZ(), 50, 2.5, 2.0, 2.5, 0.25);
                    sl.sendParticles(ModParticles.BLOOD_SLASH.get(), boss.getX(), boss.getY() + 1.5D, boss.getZ(), 28, 2.0, 1.2, 2.0, 0.18);

                    AABB box = boss.getBoundingBox().inflate(9.5D, 5.0D, 9.5D);
                    List<LivingEntity> victims = sl.getEntitiesOfClass(
                            LivingEntity.class, box, e -> e != boss && !(e instanceof CrimsonBatEntity) && e.isAlive());
                    for (LivingEntity v : victims) {
                        v.hurt(ModDamageTypes.bloodMagic(boss.level(), boss, boss), 24.0F);
                        BleedingEffect.applyStack(v, 2);
                        boss.applyLifesteal(v, 16.0F);
                        Vec3 push = v.position().subtract(boss.position()).normalize();
                        v.push(push.x * 1.8D, 0.75D, push.z * 1.8D);
                        v.hurtMarked = true;
                    }
                }
            }

            // Phase C (ticks 56..92): 7-WAVE 3D BERSERK DANMAKU RUSH (発狂弾幕!)
            if (this.attackTick == 56) {
                boss.announceAttack("attack.vampireboss.berserk_danmaku");
            }
            if (this.attackTick >= 56 && this.attackTick <= 92 && (this.attackTick - 56) % 6 == 0) {
                int wave = (this.attackTick - 56) / 6; // 0..6 (7 rapid waves)
                double twistDir = (wave % 2 == 0) ? 1.0D : -1.0D;
                double baseYaw = wave * 0.38D * twistDir;
                double speed = 0.78D + (wave % 3) * 0.14D;

                // 3 elevation rings x 14-16 petals = 42-48 petals per wave (~300+ bullets total!)
                double[] pitches = new double[]{-22.0D, 2.0D, 26.0D};
                int[] counts = new int[]{12, 16, 12};

                for (int layer = 0; layer < pitches.length; layer++) {
                    double pitchRad = Math.toRadians(pitches[layer]);
                    double cosP = Math.cos(pitchRad);
                    double sinP = Math.sin(pitchRad);
                    int count = counts[layer];
                    double layerOffset = baseYaw + layer * 0.25D * twistDir;

                    for (int i = 0; i < count; i++) {
                        double yawRad = layerOffset + (Math.PI * 2.0D * i) / count;
                        BloodPetalEntity petal = new BloodPetalEntity(boss.level(), boss, false, 12.0F);
                        petal.setPos(boss.getX(), boss.getY() + 1.8D, boss.getZ());
                        Vec3 dir = new Vec3(Math.cos(yawRad) * cosP, sinP, Math.sin(yawRad) * cosP).normalize();
                        petal.setDeltaMovement(dir.scale(speed));
                        boss.level().addFreshEntity(petal);
                    }
                }

                // Every 2nd wave also fires 3 homing 3D Blood Spears through the bullet storm!
                if (wave % 2 == 1) {
                    for (int s = -1; s <= 1; s++) {
                        BloodPetalEntity spear = new BloodPetalEntity(boss.level(), boss, true, 16.5F);
                        spear.setPos(boss.getX() + s * 1.2D, boss.getY() + 2.6D, boss.getZ());
                        spear.setHomingTarget(target);
                        Vec3 toTarget = target.position().add(0, 1.0, 0).subtract(spear.position()).normalize();
                        spear.setDeltaMovement(toTarget.scale(0.95D));
                        boss.level().addFreshEntity(spear);
                    }
                }

                boss.playSound(SoundEvents.BLAZE_SHOOT, 1.25F, 1.15F + wave * 0.08F);
                boss.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.9F + wave * 0.09F);
                if (boss.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.CRIMSON_RUNE.get(), boss.getX(), boss.getY() + 1.8D, boss.getZ(),
                            14, 1.6, 1.0, 1.6, 0.06);
                }
            }
        }
    }
}
