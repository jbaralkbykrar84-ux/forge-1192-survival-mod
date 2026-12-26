package com.hussain.orbitalstrike.client;

import com.hussain.orbitalstrike.OrbitalStrikeMod;
import com.hussain.orbitalstrike.entity.MissileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class Missile3DRenderer extends EntityRenderer<MissileEntity> {
    public Missile3DRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

    @Override public void render(MissileEntity entity, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        int id = entity.getMissileTypeId();
        float scale = 0.8f + id * 0.14f;
        ps.pushPose();
        ps.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()));
        ps.mulPose(Vector3f.XP.rotationDegrees(90.0f - entity.getXRot()));
        ps.scale(scale, scale, scale);

        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + id + ".png");
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(tex));
        Matrix4f m = ps.last().pose();

        // 3D fuselage + nose cone + fins
        float r = 0.34f + (id % 3) * 0.06f;
        drawBox(m, vc, -r, -1.1f, -r, r, 1.1f, r, light);
        drawBox(m, vc, -r * 0.65f, 1.1f, -r * 0.65f, r * 0.65f, 1.75f, r * 0.65f, light);
        drawBox(m, vc, -r * 1.85f, -1.1f, -0.06f, r * 1.85f, -0.35f, 0.06f, light);
        drawBox(m, vc, -0.06f, -1.1f, -r * 1.85f, 0.06f, -0.35f, r * 1.85f, light);

        ps.popPose();
        super.render(entity, yaw, pt, ps, buf, light);
    }

    private void drawBox(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        quad(m, vc, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, light);
        quad(m, vc, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, light);
        quad(m, vc, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, light);
        quad(m, vc, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, light);
        quad(m, vc, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, light);
        quad(m, vc, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, light);
    }

    private void quad(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int light) {
        vc.vertex(m, x0, y0, z0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x1, y1, z1).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x2, y2, z2).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x3, y3, z3).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }
    @Override public ResourceLocation getTextureLocation(MissileEntity e) {
        return ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + e.getMissileTypeId() + ".png");
    }
}
