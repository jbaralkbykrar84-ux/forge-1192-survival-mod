package com.hussain.gridline;

import com.hussain.gridline.blockentity.GeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class StreetLampBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public StreetLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) level.scheduleTick(pos, this, 20);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) level.scheduleTick(pos, this, 5);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean powered = hasNearbyGenerator(level, pos, 8);
        if (state.getValue(LIT) != powered) {
            level.setBlock(pos, state.setValue(LIT, powered), 3);
        }
        level.scheduleTick(pos, this, 20);
    }

    private boolean hasNearbyGenerator(Level level, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (level.getBlockEntity(center.offset(dx, dy, dz)) instanceof GeneratorBlockEntity gen && gen.hasPower()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
