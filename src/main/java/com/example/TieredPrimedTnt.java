package com.example.tieredtnt;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class TieredPrimedTnt extends PrimedTnt {
    private float explosionRadius = 4.0F;
    @Nullable
    private LivingEntity placedBy;

    public TieredPrimedTnt(EntityType<? extends PrimedTnt> type, Level level) {
        super(type, level);
    }

    public TieredPrimedTnt(EntityType<? extends PrimedTnt> type, Level level, double x, double y, double z, @Nullable LivingEntity owner, float radius) {
        this(type, level);
        this.setPos(x, y, z);
        double angle = level.random.nextDouble() * (Math.PI * 2.0D);
        this.setDeltaMovement(-Math.sin(angle) * 0.02D, 0.2D, -Math.cos(angle) * 0.02D);
        this.setFuse(80);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.placedBy = owner;
        this.explosionRadius = radius;
    }

    @Override
    @Nullable
    public LivingEntity getOwner() {
        return this.placedBy != null ? this.placedBy : super.getOwner();
    }

    @Override
    protected void explode() {
        this.level.explode(
                this,
                this.getX(),
                this.getY(0.0625D),
                this.getZ(),
                this.explosionRadius,
                Explosion.BlockInteraction.BREAK
        );
    }
}
