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
    private int ascentTicks = 28;
    private int cruiseTicks = 24;
    private int descentTicks = 28;

    public MissileEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(UUID ownerId, BlockPos pad, BlockPos target, RocketMod.MissileType type) {
        this.ownerId = ownerId;
        this.startPos = new Vec3(pad.getX() + 0.5, pad.getY() + 1.2, pad.getZ() + 0.5);
        this.targetPos = new Vec3(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        this.entityData.set(MISSILE_TYPE_ID, type.id);
        double horizDist = Math.hypot(targetPos.x - startPos.x, targetPos.z - startPos.z);
        this.cruiseTicks = Mth.clamp((int) (horizDist * 0.45), 14, 55);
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
        double skyY = Math.max(startPos.y, targetPos.y) + 65.0;
        Vec3 next;

        if (ageTicks <= ascentTicks) {
            float p = ageTicks / (float) ascentTicks;
            double y = Mth.lerp(p, startPos.y, skyY);
            next = new Vec3(startPos.x, y, startPos.z);
        } else if (ageTicks <= ascentTicks + cruiseTicks) {
            float p = (ageTicks - ascentTicks) / (float) cruiseTicks;
            double x = Mth.lerp(p, startPos.x, targetPos.x);
            double z = Mth.lerp(p, startPos.z, targetPos.z);
            next = new Vec3(x, skyY, z);
        } else {
            float p = Math.min(1.0f, (ageTicks - ascentTicks - cruiseTicks) / (float) descentTicks);
            double y = Mth.lerp(p, skyY, targetPos.y);
            next = new Vec3(targetPos.x, y, targetPos.z);
        }

        Vec3 delta = next.subtract(position());
        setPos(next.x, next.y, next.z);

        if (delta.lengthSqr() > 1.0E-4) {
            double horiz = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            this.setYRot((float) (Mth.atan2(delta.x, delta.z) * (180.0 / Math.PI)));
            this.setXRot((float) (Mth.atan2(delta.y, horiz) * (180.0 / Math.PI)));
        }

        if (level instanceof ServerLevel sl) {
            int id = getMissileTypeId();
            int flameCount = id >= 8 ? 14 : 7;
            sl.sendParticles(ParticleTypes.FLAME, next.x, next.y, next.z, flameCount, 0.35, 0.35, 0.35, 0.04);
            sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, next.x, next.y, next.z, 5, 0.4, 0.4, 0.4, 0.02);
        }

        if (ageTicks >= ascentTicks + cruiseTicks + descentTicks) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                RocketMod.MissileType type = RocketMod.MissileType.byId(getMissileTypeId());
                Entity owner = ownerId != null ? sl.getPlayerByUUID(ownerId) : null;
                sl.explode(owner, targetPos.x, targetPos.y, targetPos.z, type.power, type.fire, Explosion.BlockInteraction.DESTROY);
                for (int i = 0; i < 36; i++) {
                    double py = targetPos.y + i * 1.6;
                    sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, targetPos.x, py, targetPos.z, 8, 0.8, 0.5, 0.8, 0.02);
                }
            }
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(MISSILE_TYPE_ID, tag.getInt("TypeId"));
        this.ageTicks = tag.getInt("Age");
        this.startPos = new Vec3(tag.getDouble("SX"), tag.getDouble("SY"), tag.getDouble("SZ"));
        this.targetPos = new Vec3(tag.getDouble("TX"), tag.getDouble("TY"), tag.getDouble("TZ"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TypeId", getMissileTypeId());
        tag.putInt("Age", ageTicks);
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
