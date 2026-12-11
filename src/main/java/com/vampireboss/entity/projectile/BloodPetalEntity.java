package com.vampireboss.entity.projectile;

import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.entity.CrimsonBatEntity;
import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.registry.ModDamageTypes;
import com.vampireboss.registry.ModEntities;
import com.vampireboss.registry.ModParticles;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BloodPetalEntity extends Projectile {
    private static final EntityDataAccessor<Boolean> HOMING =
            SynchedEntityData.defineId(BloodPetalEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EXPLOSIVE_SPEAR =
            SynchedEntityData.defineId(BloodPetalEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> AIM_X =
            SynchedEntityData.defineId(BloodPetalEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_Y =
            SynchedEntityData.defineId(BloodPetalEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_Z =
            SynchedEntityData.defineId(BloodPetalEntity.class, EntityDataSerializers.FLOAT);

    private LivingEntity homingTarget;
    private float damage = 13.5F;
    private int lifeTicks = 0;
    private int hoverTicks = 0;
    private double launchSpeed = 1.6D;

    public BloodPetalEntity(EntityType<? extends BloodPetalEntity> type, Level level) {
        super(type, level);
    }

    public BloodPetalEntity(Level level, LivingEntity owner, boolean homing, float damage) {
        this(ModEntities.BLOOD_PETAL.get(), level);
        this.setOwner(owner);
        this.setHoming(homing);
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(HOMING, false);
        this.entityData.define(EXPLOSIVE_SPEAR, false);
        this.entityData.define(AIM_X, 1.0F);
        this.entityData.define(AIM_Y, 0.0F);
        this.entityData.define(AIM_Z, 0.0F);
    }

    public boolean isHoming() {
        return this.entityData.get(HOMING);
    }

    public void setHoming(boolean homing) {
        this.entityData.set(HOMING, homing);
    }

    public boolean isExplosiveSpear() {
        return this.entityData.get(EXPLOSIVE_SPEAR);
    }

    public void setExplosiveSpear(boolean explosive) {
        this.entityData.set(EXPLOSIVE_SPEAR, explosive);
    }

    public void setHoverDelay(int ticks, double speed) {
        this.hoverTicks = ticks;
        this.launchSpeed = speed;
    }

    public Vec3 getAimVector() {
        Vec3 vel = this.getDeltaMovement();
        if (vel.lengthSqr() > 0.002D) {
            return vel;
        }
        return new Vec3(this.entityData.get(AIM_X), this.entityData.get(AIM_Y), this.entityData.get(AIM_Z));
    }

    public void setAimVector(Vec3 dir) {
        if (dir.lengthSqr() > 0.0001D) {
            Vec3 n = dir.normalize();
            this.entityData.set(AIM_X, (float) n.x);
            this.entityData.set(AIM_Y, (float) n.y);
            this.entityData.set(AIM_Z, (float) n.z);
        }
    }

    public void setHomingTarget(LivingEntity target) {
        this.homingTarget = target;
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;
        int maxAge = (this.isHoming() || this.isExplosiveSpear()) ? 140 : 85;
        if (this.lifeTicks > maxAge) {
            this.discard();
            return;
        }

        // Hover-and-lock-on mode for Scarlet Rain spears
        if (!this.level().isClientSide() && this.hoverTicks > 0) {
            this.hoverTicks--;
            this.setDeltaMovement(Vec3.ZERO);
            if (this.homingTarget != null && this.homingTarget.isAlive()) {
                Vec3 dir = this.homingTarget.position().add(0, this.homingTarget.getBbHeight() * 0.5D, 0)
                        .subtract(this.position()).normalize();
                this.setAimVector(dir);
                if (this.level() instanceof ServerLevel sl && this.hoverTicks % 4 == 0) {
                    sl.sendParticles(ModParticles.CRIMSON_RUNE.get(), this.getX(), this.getY(), this.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
                    // Lock-on laser line toward target
                    for (int i = 1; i <= 4; i++) {
                        Vec3 p = this.position().add(dir.scale(i * 1.6D));
                        sl.sendParticles(ModParticles.BLOOD_ORB.get(), p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
                    }
                }
            }
            if (this.hoverTicks == 0) {
                Vec3 launchDir = this.getAimVector().normalize();
                this.setDeltaMovement(launchDir.scale(this.launchSpeed));
                this.playSound(SoundEvents.TRIDENT_THROW, 1.1F, 1.3F);
            }
            return;
        }

        if (!this.level().isClientSide() && this.isHoming() && !this.isExplosiveSpear()
                && this.homingTarget != null && this.homingTarget.isAlive()) {
            Vec3 toTarget = this.homingTarget.position()
                    .add(0, this.homingTarget.getBbHeight() * 0.5D, 0)
                    .subtract(this.position())
                    .normalize();
            Vec3 current = this.getDeltaMovement();
            double speed = Math.max(current.length(), 0.82D);
            Vec3 steered = current.normalize().scale(0.84D).add(toTarget.scale(0.16D)).normalize().scale(speed);
            this.setDeltaMovement(steered);
            this.setAimVector(steered);
        }

        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
        }

        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);

        if (this.level().isClientSide()) {
            if (this.isHoming() || this.isExplosiveSpear()) {
                this.level().addParticle(ModParticles.BLOOD_ORB.get(), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
                if (this.lifeTicks % 2 == 0) {
                    this.level().addParticle(ModParticles.ROSE_PETAL.get(), this.getX(), this.getY(), this.getZ(), 0, 0.01, 0);
                }
            } else if (this.lifeTicks % 2 == 0) {
                this.level().addParticle(ModParticles.BLOOD_ORB.get(), this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide()) {
            Entity target = result.getEntity();
            Entity owner = this.getOwner();
            if (target == owner || target instanceof CrimsonBatEntity) {
                return;
            }
            if (target instanceof LivingEntity living) {
                if (owner instanceof LivingEntity livingOwner) {
                    living.hurt(this.damageSources().mobProjectile(this, livingOwner), this.damage);
                } else {
                    living.hurt(this.damageSources().magic(), this.damage);
                }
                if (this.isHoming() || this.isExplosiveSpear() || this.random.nextFloat() < 0.7F) {
                    BleedingEffect.applyStack(living, 1);
                }
                if (owner instanceof VampireBossEntity boss) {
                    boss.applyLifesteal(living, this.isExplosiveSpear() ? 14.0F : (this.isHoming() ? 10.0F : 5.0F));
                }
            }
            spawnImpactBurst();
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            spawnImpactBurst();
            this.discard();
        }
    }

    private void spawnImpactBurst() {
        if (this.level() instanceof ServerLevel serverLevel) {
            if (this.isExplosiveSpear()) {
                // Scarlet Rain cross-slash AoE explosion!
                Entity owner = this.getOwner();
                AABB box = this.getBoundingBox().inflate(2.6D);
                List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                        LivingEntity.class, box, e -> e != owner && !(e instanceof CrimsonBatEntity) && e.isAlive());
                for (LivingEntity v : victims) {
                    v.hurt(ModDamageTypes.bloodMagic(this.level(), this, owner), this.damage * 0.85F);
                    BleedingEffect.applyStack(v, 1);
                }
                for (int i = -4; i <= 4; i++) {
                    serverLevel.sendParticles(ModParticles.BLOOD_SLASH.get(),
                            this.getX() + i * 0.45D, this.getY() + 0.3D, this.getZ(), 1, 0.04, 0.04, 0.04, 0.01);
                    serverLevel.sendParticles(ModParticles.BLOOD_SLASH.get(),
                            this.getX(), this.getY() + 0.3D, this.getZ() + i * 0.45D, 1, 0.04, 0.04, 0.04, 0.01);
                }
                serverLevel.sendParticles(ModParticles.ROSE_PETAL.get(),
                        this.getX(), this.getY() + 0.4D, this.getZ(), 18, 0.7, 0.6, 0.7, 0.08);
                this.playSound(SoundEvents.GENERIC_EXPLODE, 0.85F, 1.35F);
            } else {
                serverLevel.sendParticles(ModParticles.ROSE_PETAL.get(),
                        this.getX(), this.getY(), this.getZ(), this.isHoming() ? 14 : 6, 0.3, 0.3, 0.3, 0.06);
                if (this.isHoming()) {
                    serverLevel.sendParticles(ModParticles.BLOOD_SLASH.get(),
                            this.getX(), this.getY(), this.getZ(), 6, 0.25, 0.25, 0.25, 0.04);
                    this.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9F, 0.75F);
                }
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && entity != this.getOwner() && !(entity instanceof BloodPetalEntity) && !(entity instanceof CrimsonBatEntity);
    }
}
