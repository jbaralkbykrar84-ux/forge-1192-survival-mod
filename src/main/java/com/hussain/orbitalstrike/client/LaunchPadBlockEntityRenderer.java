package com.hussain.orbitalstrike.client;

import com.hussain.orbitalstrike.OrbitalStrikeMod;
import com.hussain.orbitalstrike.blockentity.LaunchPadBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

public class LaunchPadBlockEntityRenderer implements BlockEntityRenderer<LaunchPadBlockEntity> {
    public LaunchPadBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(LaunchPadBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ItemStack stack = be.getMissileStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof OrbitalStrikeMod.MissileItem item)) return;
        ps.pushPose();
        ps.translate(0.5, 1.85, 0.5);
        Missile3DRenderer.renderMissileModel(item.getType().id, ps, buf, light);
        ps.popPose();
    }
}
