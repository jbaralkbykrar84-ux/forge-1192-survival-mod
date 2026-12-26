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

    private static final int[][] BODY_COLORS = {
        {220, 38, 38}, {234, 88, 12}, {100, 116, 139}, {202, 138, 4}, {37, 99, 235},
        {190, 18, 60}, {250, 204, 21}, {88, 28, 135}, {5, 150, 105}, {30, 27, 75}, {255, 215, 0}
    };
    private static final int[][] ACCENT_COLORS = {
        {245, 245, 245}, {254, 215, 170}, {226, 232, 240}, {254, 240, 138}, {125, 211, 252},
        {253, 164, 175}, {255, 255, 255}, {216, 180, 254}, {110, 231, 183}, {245, 158, 11}, {0, 255, 255}
    };

    public static void renderMissileModel(int id, PoseStack ps, MultiBufferSource buf, int light) {
        int idx = Math.max(0, Math.min(10, id - 1));
        int[] body = BODY_COLORS[idx];
        int[] acc = ACCENT_COLORS[idx];
        float scale = 0.42f + Math.min(id, 11) * 0.025f;

        ps.scale(scale, scale * 0.85f, scale);
        ResourceLocation tex = new ResourceLocation(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + Math.min(id, 10) + ".png");
        VertexConsumer vc = buf.getBuffer(RenderType.entitySolid(tex));
        Matrix4f m = ps.last().pose();

        float r = 0.34f + (id % 3) * 0.07f;
        float len = 0.85f + (id / 4.0f) * 0.16f;
        float fin = r * (1.85f + (id % 3) * 0.22f);

        drawBox(m, vc, -r * 0.78f, -len - 0.25f, -r * 0.78f, r * 0.78f, -len, r * 0.78f, light, 55, 55, 60);
        drawBox(m, vc, -r, -len, -r, r, len * 0.60f, r, light, body[0], body[1], body[2]);
        drawBox(m, vc, -r * 1.08f, len * 0.10f, -r * 1.08f, r * 1.08f, len * 0.40f, r * 1.08f, light, acc[0], acc[1], acc[2]);
        drawBox(m, vc, -r * 0.82f, len * 0.60f, -r * 0.82f, r * 0.82f, len * 1.05f, r * 0.82f, light, acc[0], acc[1], acc[2]);
        drawBox(m, vc, -r * 0.45f, len * 1.05f, -r * 0.45f, r * 0.45f, len * 1.35f, r * 0.45f, light, 255, 245, 220);
        drawBox(m, vc, -fin, -len, -0.08f, fin, -len + 0.72f, 0.08f, light, acc[0], acc[1], acc[2]);
        drawBox(m, vc, -0.08f, -len, -fin, 0.08f, -len + 0.72f, fin, light, acc[0], acc[1], acc[2]);
    }

    @Override
    public void render(MissileEntity entity, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        ps.mulPose(Vector3f.YP.rotationDegrees(entity.getYRot()));
        ps.mulPose(Vector3f.XP.rotationDegrees(90.0f - entity.getXRot()));
        renderMissileModel(entity.getMissileTypeId(), ps, buf, light);
        ps.popPose();
        super.render(entity, yaw, pt, ps, buf, light);
    }

    private static void drawBox(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int light, int r, int g, int b) {
        quad(m, vc, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, light, r, g, b);
        quad(m, vc, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, light, r, g, b);
        quad(m, vc, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, light, r, g, b);
        quad(m, vc, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, light, r, g, b);
        quad(m, vc, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, light, r, g, b);
        quad(m, vc, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, light, r, g, b);
    }

    private static void quad(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int light, int r, int g, int b) {
        vc.vertex(m, x0, y0, z0).color(r, g, b, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x3, y3, z3).color(r, g, b, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity e) {
        return new ResourceLocation(OrbitalStrikeMod.MOD_ID, "textures/item/missile_" + Math.min(e.getMissileTypeId(), 10) + ".png");
    }
}
