package com.hussain.orbitalstrike.entity;

import com.hussain.orbitalstrike.OrbitalStrikeMod;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

public class MissileEntity extends Entity {
    private static final EntityDataAccessor<Integer> MISSILE_TYPE_ID = SynchedEntityData.defineId(MissileEntity.class, EntityDataSerializers.INT);
    private UUID ownerId;
    private Vec3 startPos, targetPos;
    private int ageTicks = 0;
    private int ascentTicks = 48; // slower start that accelerates smoothly
    private int cruiseTicks = 28;
    private int descentTicks = 32;
    private ChunkPos lastForcedChunk = null;

    public MissileEntity(EntityType<?> type, Level level) { super(type, level); this.noPhysics = true; }

    public void configure(UUID ownerId, BlockPos pad, BlockPos target, OrbitalStrikeMod.MissileType type) {
        this.ownerId = ownerId;
        this.startPos = new Vec3(pad.getX() + 0.5, pad.getY() + 1.4, pad.getZ() + 0.5);
        this.targetPos = new Vec3(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        this.entityData.set(MISSILE_TYPE_ID, type.id);
        double d = Math.hypot(targetPos.x - startPos.x, targetPos.z - startPos.z);
        this.cruiseTicks = Mth.clamp((int) (d * 0.45), 18, 90);
        this.setPos(startPos.x, startPos.y, startPos.z);
        this.xo = startPos.x; this.yo = startPos.y; this.zo = startPos.z;
    }

    public int getMissileTypeId() { return this.entityData.get(MISSILE_TYPE_ID); }
    @Override protected void defineSynchedData() { this.entityData.define(MISSILE_TYPE_ID, 1); }

    @Override
    public void tick() {
        super.tick();
        if (startPos == null || targetPos == null) { startPos = position(); targetPos = position(); }
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();

        ageTicks++;
        double skyY = Math.max(startPos.y, targetPos.y) + 95.0;
        Vec3 next;
        if (ageTicks <= ascentTicks) {
            // Smooth ease-in acceleration: slow at launch, faster as it climbs
            float t = ageTicks / (float) ascentTicks;
            float eased = t * t * t;
            next = new Vec3(startPos.x, Mth.lerp(eased, startPos.y, skyY), startPos.z);
        } else if (ageTicks <= ascentTicks + cruiseTicks) {
            float p = (ageTicks - ascentTicks) / (float) cruiseTicks;
            next = new Vec3(Mth.lerp(p, startPos.x, targetPos.x), skyY, Mth.lerp(p, startPos.z, targetPos.z));
        } else {
            float p = Math.min(1.0f, (ageTicks - ascentTicks - cruiseTicks) / (float) descentTicks);
            float eased = p * p; // accelerates downward on impact
            next = new Vec3(targetPos.x, Mth.lerp(eased, skyY, targetPos.y), targetPos.z);
        }

        Vec3 delta = next.subtract(position());
        setPos(next.x, next.y, next.z);
        if (delta.lengthSqr() > 1.0E-5) {
            double h = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
            this.setYRot((float) (Mth.atan2(delta.x, delta.z) * (180.0 / Math.PI)));
            this.setXRot((float) (Mth.atan2(delta.y, h) * (180.0 / Math.PI)));
        }

        if (level instanceof ServerLevel sl) {
            // Keep current & target chunks loaded so long-range missiles always arrive and explode
            ChunkPos cur = new ChunkPos(blockPosition());
            if (lastForcedChunk == null || !lastForcedChunk.equals(cur)) {
                if (lastForcedChunk != null) sl.setChunkForced(lastForcedChunk.x, lastForcedChunk.z, false);
                sl.setChunkForced(cur.x, cur.z, true);
                lastForcedChunk = cur;
            }
            ChunkPos tgtChunk = new ChunkPos(new BlockPos(targetPos));
            sl.setChunkForced(tgtChunk.x, tgtChunk.z, true);

            int id = getMissileTypeId();
            sl.sendParticles(ParticleTypes.FLAME, next.x, next.y, next.z, id >= 8 ? 24 : 14, 0.35, 0.35, 0.35, 0.04);
            sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, next.x, next.y, next.z, id >= 8 ? 14 : 7, 0.45, 0.45, 0.45, 0.02);
        }

        if (ageTicks >= ascentTicks + cruiseTicks + descentTicks) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                OrbitalStrikeMod.MissileType type = OrbitalStrikeMod.MissileType.byId(getMissileTypeId());
                Entity owner = ownerId != null ? sl.getPlayerByUUID(ownerId) : null;
                sl.explode(owner, targetPos.x, targetPos.y, targetPos.z, type.power, type.fire, Explosion.BlockInteraction.DESTROY);
                int cols = type.id >= 8 ? 78 : 48;
                for (int i = 0; i < cols; i++) {
                    sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, targetPos.x, targetPos.y + i * 2.2, targetPos.z, 14, 1.4, 0.7, 1.4, 0.02);
                }
                if (lastForcedChunk != null) sl.setChunkForced(lastForcedChunk.x, lastForcedChunk.z, false);
                ChunkPos tgtChunk = new ChunkPos(new BlockPos(targetPos));
                sl.setChunkForced(tgtChunk.x, tgtChunk.z, false);
            }
            discard();
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag t) {
        this.entityData.set(MISSILE_TYPE_ID, t.getInt("TypeId")); this.ageTicks = t.getInt("Age");
        this.startPos = new Vec3(t.getDouble("SX"), t.getDouble("SY"), t.getDouble("SZ"));
        this.targetPos = new Vec3(t.getDouble("TX"), t.getDouble("TY"), t.getDouble("TZ"));
    }
    @Override protected void addAdditionalSaveData(CompoundTag t) {
        t.putInt("TypeId", getMissileTypeId()); t.putInt("Age", ageTicks);
        if (startPos != null) { t.putDouble("SX", startPos.x); t.putDouble("SY", startPos.y); t.putDouble("SZ", startPos.z); }
        if (targetPos != null) { t.putDouble("TX", targetPos.x); t.putDouble("TY", targetPos.y); t.putDouble("TZ", targetPos.z); }
    }
    @Override public Packet<?> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
