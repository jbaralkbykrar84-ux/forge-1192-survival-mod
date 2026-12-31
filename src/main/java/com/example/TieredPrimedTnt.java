package com.example.tieredtnt;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

public class TieredPrimedTnt extends PrimedTnt {
    private float explosionRadius = 4.0F;

    public TieredPrimedTnt(EntityType<? extends PrimedTnt> type, Level level) {
        super(type, level);
    }

    public TieredPrimedTnt(Level level, double x, double y, double z, @Nullable LivingEntity owner, float radius) {
        this(TieredTNT.PRIMED_TNT.get(), level);
        setPos(x, y, z);
        setFuse(80);
        setOwner(owner);
        this.explosionRadius = radius;
    }

    @Override
    protected void explode() {
        if (!level.isClientSide) {
            level.explode(this, getX(), getY(0.0625), getZ(), explosionRadius, Level.ExplosionInteraction.TNT);
        }
    }
}
