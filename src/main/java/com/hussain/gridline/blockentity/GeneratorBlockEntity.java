package com.hussain.gridline.blockentity;

import com.hussain.gridline.GridLineMod;
import com.hussain.gridline.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GeneratorBlockEntity extends BlockEntity {
    private int energy = 0;
    private static final int MAX_ENERGY = 10000;
    private static final int GEN_PER_TICK = 20;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GENERATOR_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (level.isClientSide) return;
        if (be.energy < MAX_ENERGY) {
            be.energy = Math.min(MAX_ENERGY, be.energy + GEN_PER_TICK);
            be.setChanged();
        }
    }

    public boolean hasPower() {
        return energy >= 20;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(GridLineMod.MOD_ID + "_energy", energy);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy = tag.getInt(GridLineMod.MOD_ID + "_energy");
    }
}
