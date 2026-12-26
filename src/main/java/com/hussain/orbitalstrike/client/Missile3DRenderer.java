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
        {239, 68, 68},    // 1 Viper HE
        {249, 115, 22},   // 2 Hellfire
        {148, 163, 184},  // 3 Bastion Breaker
        {250, 204, 21},   // 4 Scatter Storm
        {56, 189, 248},   // 5 Pulse Wave
        {251, 113, 133},  // 6 Fuel-Air Titan
        {254, 240, 138},  // 7 Solar Flare
        {192, 132, 252},  // 8 Abyss Crater
        {52, 211, 153},   // 9 Faultline
        {245, 158, 11}    // 10 Aegis Omega
    };

    @Override
    public void render(MissileEntity entity, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        int id = Math.max(1, Math.min(10, entity.getMissileTypeId()));
        int[] rgb = TINTS[id - 1];
        float scale = 0.85f + id * 0.13f;

        ps.pushPose();
        ps.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()));
        ps.mulPose(Vector3f.XP.rotationDegrees(90.0f - entity.getXRot()));
        ps.scale(scale, scale, scale);

        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + id + ".png");
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(tex));
        Matrix4f m = ps.last().pose();

        float r = 0.30f + (id % 3) * 0.08f;
        float finSpan = r * (1.7f + (id % 4) * 0.25f);

        // Fuselage
        drawBox(m, vc, -r, -1.2f, -r, r, 1.15f, r, light, rgb[0], rgb[1], rgb[2]);
        // Nose cone (brighter accent)
        drawBox(m, vc, -r * 0.65f, 1.15f, -r * 0.65f, r * 0.65f, 1.95f, r * 0.65f, light, 255, 245, 220);
        // Fins
        drawBox(m, vc, -finSpan, -1.2f, -0.07f, finSpan, -0.35f, 0.07f, light, rgb[0], rgb[1], rgb[2]);
        drawBox(m, vc, -0.07f, -1.2f, -finSpan, 0.07f, -0.35f, finSpan, light, rgb[0], rgb[1], rgb[2]);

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
