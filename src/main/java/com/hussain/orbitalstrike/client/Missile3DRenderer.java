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

    private static final int[][] TINTS = {
        {239, 68, 68}, {249, 115, 22}, {148, 163, 184}, {250, 204, 21}, {56, 189, 248},
        {251, 113, 133}, {254, 240, 138}, {192, 132, 252}, {52, 211, 153}, {245, 158, 11}
    };

    @Override
    public void render(MissileEntity entity, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        int id = Math.max(1, Math.min(10, entity.getMissileTypeId()));
        int[] rgb = TINTS[id - 1];
        float scale = 0.85f + id * 0.14f;

        ps.pushPose();
        ps.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()));
        ps.mulPose(Vector3f.XP.rotationDegrees(90.0f - entity.getXRot()));
        ps.scale(scale, scale, scale);

        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + id + ".png");
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(tex));
        Matrix4f m = ps.last().pose();

        float r = 0.28f + (id % 4) * 0.08f;
        float len = 1.0f + (id / 3.0f) * 0.35f;
        float finSpan = r * (1.6f + (id % 3) * 0.35f);

        // Fuselage + nose + engine nozzle + fins
        drawBox(m, vc, -r, -len, -r, r, len, r, light, rgb[0], rgb[1], rgb[2]);
        drawBox(m, vc, -r * 0.6f, len, -r * 0.6f, r * 0.6f, len + 0.75f, r * 0.6f, light, 255, 245, 220);
        drawBox(m, vc, -r * 0.75f, -len - 0.35f, -r * 0.75f, r * 0.75f, -len, r * 0.75f, light, 255, 140, 20);
        drawBox(m, vc, -finSpan, -len, -0.07f, finSpan, -len + 0.85f, 0.07f, light, rgb[0], rgb[1], rgb[2]);
        drawBox(m, vc, -0.07f, -len, -finSpan, 0.07f, -len + 0.85f, finSpan, light, rgb[0], rgb[1], rgb[2]);

        ps.popPose();
        super.render(entity, yaw, pt, ps, buf, light);
    }

    private void drawBox(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int light, int r, int g, int b) {
        quad(m, vc, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, light, r, g, b);
        quad(m, vc, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, light, r, g, b);
        quad(m, vc, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, light, r, g, b);
        quad(m, vc, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, light, r, g, b);
        quad(m, vc, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, light, r, g, b);
        quad(m, vc, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, light, r, g, b);
    }

    private void quad(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int light, int r, int g, int b) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity e) {
        return ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + e.getMissileTypeId() + ".png");
    }
}
