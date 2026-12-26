package com.hussain.rocketmod.blockentity;

import com.hussain.rocketmod.RocketMod;
import com.hussain.rocketmod.menu.LaunchPadMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

public class LaunchPadBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof RocketMod.MissileItem;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private BlockPos target = new BlockPos(0, 70, 0);

    public LaunchPadBlockEntity(BlockPos pos, BlockState state) {
        super(RocketMod.LAUNCH_PAD_BE.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStack getMissileStack() {
        return inventory.getStackInSlot(0);
    }

    public BlockPos getTarget() {
        return target;
    }

    public void setTarget(BlockPos target) {
        this.target = target;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LaunchPadBlockEntity be) {}

    @Override
    public Component getDisplayName() {
        return Component.literal("Rocket Launch Control");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new LaunchPadMenu(id, inv, worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inv", inventory.serializeNBT());
        tag.putInt("TX", target.getX());
        tag.putInt("TY", target.getY());
        tag.putInt("TZ", target.getZ());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inv")) {
            inventory.deserializeNBT(tag.getCompound("Inv"));
        }
        target = new BlockPos(tag.getInt("TX"), tag.getInt("TY"), tag.getInt("TZ"));
    }
}
