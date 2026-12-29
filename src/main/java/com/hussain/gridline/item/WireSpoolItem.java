package com.hussain.gridline.item;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class WireSpoolItem extends Item {
    public WireSpoolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (level.isClientSide || player == null) return InteractionResult.SUCCESS;

        BlockPos pos = ctx.getClickedPos();
        ItemStack stack = ctx.getItemInHand();
        CompoundTag tag = stack.getOrCreateTag();

        if (!tag.contains("StartX")) {
            tag.putInt("StartX", pos.getX());
            tag.putInt("StartY", pos.getY());
            tag.putInt("StartZ", pos.getZ());
            player.sendSystemMessage(Component.literal("Wire start: " + pos.toShortString()));
        } else {
            BlockPos start = new BlockPos(tag.getInt("StartX"), tag.getInt("StartY"), tag.getInt("StartZ"));
            double dist = Math.sqrt(pos.distSqr(start));
            tag.remove("StartX"); tag.remove("StartY"); tag.remove("StartZ");
            if (dist > 24.0) {
                player.sendSystemMessage(Component.literal("Wire too long (" + (int) dist + "m, max 24m)"));
            } else {
                player.sendSystemMessage(Component.literal("Connected wire (" + (int) dist + "m)"));
            }
        }
        return InteractionResult.CONSUME;
    }
}
