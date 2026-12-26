package com.hussain.rocketmod.entity;

import com.hussain.rocketmod.RocketMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public class MissileEntity extends Entity {
    private static final EntityDataAccessor<Integer> MISSILE_TYPE_ID =
        SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.INT);

    private UUID ownerId;
    private Vec3 startPos;
    private Vec3 targetPos;
    private int ageTicks = 0;
    private int flightDuration = 70;

    public MissileEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(UUID ownerId, BlockPos pad, BlockPos target, RocketMod.MissileType type) {
        this.ownerId = ownerId;
        this.startPos = new Vec3(pad.getX() + 0.5, pad.getY() + 1.4, pad.getZ() + 0.5);
        this.targetPos = new Vec3(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        this.entityData.set(MISSILE_TYPE_ID, type.id);
        double dist = startPos.distanceTo(targetPos);
        this.flightDuration = Mth.clamp((int) (dist * 1.1) + 45, 50, 140);
        this.setPos(startPos.x, startPos.y, startPos.z);
    }

    public int getMissileTypeId() {
        return this.entityData.get(MISSILE_TYPE_ID);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(MISSILE_TYPE_ID, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if (startPos == null || targetPos == null) {
            startPos = position();
            targetPos = position();
        }

        ageTicks++;
        float t = Math.min(1.0f, ageTicks / (float) flightDuration);

        double arcHeight = Math.max(45.0, startPos.distanceTo(targetPos) * 0.55);
        double x = Mth.lerp(t, startPos.x, targetPos.x);
        double z = Mth.lerp(t, startPos.z, targetPos.z);
        double baseY = Mth.lerp(t, startPos.y, targetPos.y);
        double y = baseY + Math.sin(t * Math.PI) * arcHeight;

        Vec3 next = new Vec3(x, y, z);
        Vec3 delta = next.subtract(position());
        setPos(x, y, z);

        if (delta.lengthSqr() > 1.0E-4) {
            double horiz = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            this.setYRot((float) (Mth.atan2(delta.x, delta.z) * (180.0 / Math.PI)));
            this.setXRot((float) (Mth.atan2(delta.y, horiz) * (180.0 / Math.PI)));
        }

        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLAME, x, y, z, 4, 0.15, 0.15, 0.15, 0.02);
            sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 2, 0.2, 0.2, 0.2, 0.01);
        }

        if (t >= 1.0f) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                RocketMod.MissileType type = RocketMod.MissileType.byId(getMissileTypeId());
                Entity owner = ownerId != null ? sl.getPlayerByUUID(ownerId) : null;
                sl.explode(owner, targetPos.x, targetPos.y, targetPos.z, type.power, type.fire, Explosion.BlockInteraction.DESTROY);
            }
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(MISSILE_TYPE_ID, tag.getInt("TypeId"));
        this.ageTicks = tag.getInt("Age");
        this.flightDuration = Math.max(1, tag.getInt("Duration"));
        this.startPos = new Vec3(tag.getDouble("SX"), tag.getDouble("SY"), tag.getDouble("SZ"));
        this.targetPos = new Vec3(tag.getDouble("TX"), tag.getDouble("TY"), tag.getDouble("TZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TypeId", getMissileTypeId());
        tag.putInt("Age", ageTicks);
        tag.putInt("Duration", flightDuration);
        if (startPos != null) {
            tag.putDouble("SX", startPos.x);
            tag.putDouble("SY", startPos.y);
            tag.putDouble("SZ", startPos.z);
        }
        if (targetPos != null) {
            tag.putDouble("TX", targetPos.x);
            tag.putDouble("TY", targetPos.y);
            tag.putDouble("TZ", targetPos.z);
        }
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
