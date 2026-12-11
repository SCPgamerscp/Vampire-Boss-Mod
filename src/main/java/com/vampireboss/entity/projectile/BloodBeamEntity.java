package com.vampireboss.entity.projectile;

import com.vampireboss.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class BloodBeamEntity extends Entity {
    private static final EntityDataAccessor<Float> END_X =
            SynchedEntityData.defineId(BloodBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> END_Y =
            SynchedEntityData.defineId(BloodBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> END_Z =
            SynchedEntityData.defineId(BloodBeamEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RADIUS =
            SynchedEntityData.defineId(BloodBeamEntity.class, EntityDataSerializers.FLOAT);

    private int maxLife = 44;

    public BloodBeamEntity(EntityType<? extends BloodBeamEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public BloodBeamEntity(Level level, Vec3 start, Vec3 end, float radius, int maxLife) {
        this(ModEntities.BLOOD_BEAM.get(), level);
        this.setPos(start.x, start.y, start.z);
        this.setEndPos(end);
        this.setRadius(radius);
        this.maxLife = maxLife;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(END_X, 0.0F);
        this.entityData.define(END_Y, 0.0F);
        this.entityData.define(END_Z, 0.0F);
        this.entityData.define(RADIUS, 1.1F);
    }

    public void setEndPos(Vec3 end) {
        this.entityData.set(END_X, (float) end.x);
        this.entityData.set(END_Y, (float) end.y);
        this.entityData.set(END_Z, (float) end.z);
    }

    public Vec3 getEndPos() {
        return new Vec3(this.entityData.get(END_X), this.entityData.get(END_Y), this.entityData.get(END_Z));
    }

    public void setRadius(float radius) {
        this.entityData.set(RADIUS, radius);
    }

    public float getRadius() {
        return this.entityData.get(RADIUS);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount > this.maxLife) {
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
