package com.hussain.gridline.client;

import com.hussain.gridline.GridLineMod;
import com.hussain.gridline.network.WireNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GridLineMod.MOD_ID, value = Dist.CLIENT)
public class WireRenderer {
    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());

        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = pose.last().pose();

        for (WireNetwork.WireLink link : WireNetwork.getClientLinks()) {
            Vec3 p1 = Vec3.atCenterOf(link.a()).add(0, 0.45, 0);
            Vec3 p2 = Vec3.atCenterOf(link.b()).add(0, 0.45, 0);
            int segments = 20;
            double sag = Math.min(2.0, p1.distanceTo(p2) * 0.12);
            int r = link.tier() >= 2 ? 255 : 230;
            int g = link.tier() >= 2 ? 150 : 195;
            int b = link.tier() >= 2 ? 50 : 60;

            Vec3 prev = p1;
            for (int i = 1; i <= segments; i++) {
                double t = i / (double) segments;
                double drop = 4.0 * sag * t * (1.0 - t);
                Vec3 cur = p1.lerp(p2, t).subtract(0, drop, 0);
                for (float off : new float[]{-0.04f, 0f, 0.04f}) {
                    drawLine(vc, mat, prev.add(0, off, 0), cur.add(0, off, 0), r, g, b);
                }
                prev = cur;
            }
        }

        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static void drawLine(VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, int r, int g, int bl) {
        vc.vertex(mat, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, 255).normal(0, 1, 0).endVertex();
        vc.vertex(mat, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, 255).normal(0, 1, 0).endVertex();
    }
}
