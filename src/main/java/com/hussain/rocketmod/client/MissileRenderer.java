package com.hussain.rocketmod.client;

import com.hussain.rocketmod.RocketMod;
import com.hussain.rocketmod.entity.MissileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class MissileRenderer extends EntityRenderer<MissileEntity> {
    public MissileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(MissileEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int id = entity.getMissileTypeId();
        float scale = 0.85f + (id * 0.14f);

        poseStack.pushPose();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0f - entity.getXRot()));
        poseStack.scale(scale, scale, scale);

        ResourceLocation tex = new ResourceLocation(RocketMod.MOD_ID, "textures/item/missile_" + id + ".png");
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tex));

        int planes = id >= 7 ? 3 : 2;
        for (int i = 0; i < planes; i++) {
            drawRocketPlane(poseStack.last().pose(), vc, packedLight);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0f / planes));
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private void drawRocketPlane(com.mojang.math.Matrix4f mat, VertexConsumer vc, int light) {
        float w = 0.55f;
        float h = 2.8f;
        vc.vertex(mat, -w, -h / 2f, 0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(mat,  w, -h / 2f, 0).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(mat,  w,  h / 2f, 0).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
        vc.vertex(mat, -w,  h / 2f, 0).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 0, 1).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity entity) {
        return new ResourceLocation(RocketMod.MOD_ID, "textures/item/missile_" + entity.getMissileTypeId() + ".png");
    }
}
