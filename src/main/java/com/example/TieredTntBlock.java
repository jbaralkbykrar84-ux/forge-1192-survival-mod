package com.example.tieredtnt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

public class TieredTntBlock extends TntBlock {
    private final float radius;

    public TieredTntBlock(Properties properties, float radius) {
        super(properties);
        this.radius = radius;
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction direction, @Nullable LivingEntity igniter) {
        if (level.isClientSide) return;
        TieredPrimedTnt tnt = new TieredPrimedTnt(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, igniter, radius);
        level.addFreshEntity(tnt);
        level.removeBlock(pos, false);
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (!level.isClientSide) onCaughtFire(defaultBlockState(), level, pos, null, null);
    }
}
