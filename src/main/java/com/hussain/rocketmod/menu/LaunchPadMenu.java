package com.hussain.rocketmod.menu;

import com.hussain.rocketmod.RocketMod;
import com.hussain.rocketmod.blockentity.LaunchPadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class LaunchPadMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final LaunchPadBlockEntity blockEntity;

    public LaunchPadMenu(int id, Inventory playerInv, BlockPos pos) {
        super(RocketMod.LAUNCH_PAD_MENU.get(), id);
        this.pos = pos;
        BlockEntity be = playerInv.player.level.getBlockEntity(pos);
        this.blockEntity = be instanceof LaunchPadBlockEntity pad ? pad : null;

        if (this.blockEntity != null) {
            this.addSlot(new SlotItemHandler(this.blockEntity.getInventory(), 0, 80, 22));
        }

        int invStartY = 84;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, invStartY + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, invStartY + 58));
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockPos getInitialTarget() {
        return blockEntity != null ? blockEntity.getTarget() : new BlockPos(0, 70, 0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index == 0) {
            if (!this.moveItemStackTo(stack, 1, this.slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
