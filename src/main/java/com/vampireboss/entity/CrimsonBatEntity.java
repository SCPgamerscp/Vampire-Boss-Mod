package com.vampireboss.entity;

import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.entity.projectile.BloodPetalEntity;
import com.vampireboss.registry.ModEffects;
import com.vampireboss.registry.ModParticles;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class CrimsonBatEntity extends Monster {
    private static final int MAX_LIFETIME_TICKS = 3600; // 3 minutes
    private int lifeTicks = 0;

    public CrimsonBatEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 24, true);
        this.setNoGravity(true);
        this.xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.42D)
                .add(Attributes.FLYING_SPEED, 0.62D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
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
        this.goalSelector.addGoal(1, new CrimsonBatSwarmGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.lifeTicks++;
            if (this.lifeTicks >= MAX_LIFETIME_TICKS) {
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                            this.getX(), this.getY() + 0.3D, this.getZ(),
                            6, 0.25, 0.25, 0.25, 0.04);
                }
                this.discard();
                return;
            }
            if (this.tickCount % 6 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ModParticles.BLOOD_ORB.get(),
                        this.getX(), this.getY() + 0.25D, this.getZ(),
                        1, 0.1, 0.1, 0.1, 0.01);
            }
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.getEntity() instanceof VampireBossEntity
                || source.getDirectEntity() instanceof VampireBossEntity
                || source.getDirectEntity() instanceof BloodPetalEntity
                || source.getEntity() instanceof CrimsonBatEntity) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.getEffect() == ModEffects.BLEEDING.get()) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.45F;
    }

    private static class CrimsonBatSwarmGoal extends Goal {
        private final CrimsonBatEntity bat;
        private int biteCooldown = 0;
        private float orbitSeed;

        public CrimsonBatSwarmGoal(CrimsonBatEntity bat) {
            this.bat = bat;
            this.orbitSeed = bat.getRandom().nextFloat() * (float) (Math.PI * 2.0D);
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = bat.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = bat.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            if (this.biteCooldown > 0) {
                this.biteCooldown--;
            }

            bat.getLookControl().setLookAt(target, 45.0F, 45.0F);

            Vec3 targetCenter = target.position().add(0, target.getBbHeight() * 0.6D, 0);
            double distSq = bat.position().distanceToSqr(targetCenter);

            if (this.biteCooldown <= 0) {
                // Swoop straight at player to bite
                Vec3 dir = targetCenter.subtract(bat.position());
                if (dir.lengthSqr() > 0.01D) {
                    Vec3 motion = dir.normalize().scale(0.54D);
                    bat.setDeltaMovement(bat.getDeltaMovement().lerp(motion, 0.35D));
                }
                if (distSq <= 3.0D) {
                    target.hurt(bat.damageSources().mobAttack(bat), 7.5F);
                    BleedingEffect.applyStack(target, 1);
                    bat.heal(3.0F);
                    bat.playSound(SoundEvents.PHANTOM_BITE, 0.7F, 1.45F);
                    if (bat.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ModParticles.BLOOD_SLASH.get(),
                                targetCenter.x, targetCenter.y, targetCenter.z,
                                3, 0.25, 0.25, 0.25, 0.02);
                    }
                    // Brief dart-away after biting
                    Vec3 away = bat.position().subtract(targetCenter);
                    if (away.lengthSqr() < 0.01D) {
                        away = new Vec3(0.5D, 0.6D, 0.5D);
                    }
                    bat.setDeltaMovement(away.normalize().scale(0.55D).add(0, 0.25D, 0));
                    this.biteCooldown = 18;
                }
            } else {
                // Erratic bat flutter orbit around target while preparing next swoop
                this.orbitSeed += 0.22F;
                Vec3 desired = targetCenter.add(
                        Math.cos(this.orbitSeed) * 3.2D,
                        1.0D + Math.sin(this.orbitSeed * 1.5D) * 0.8D,
                        Math.sin(this.orbitSeed) * 3.2D
                );
                Vec3 dir = desired.subtract(bat.position());
                if (dir.lengthSqr() > 0.04D) {
                    bat.setDeltaMovement(bat.getDeltaMovement().lerp(dir.normalize().scale(0.46D), 0.25D));
                }
            }
        }
    }
}
