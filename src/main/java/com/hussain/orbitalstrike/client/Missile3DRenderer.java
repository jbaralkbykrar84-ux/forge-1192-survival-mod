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

    private static final String[] TEX_NAMES = {
        "breaching",
        "cluster",
        "exothermic",
        "fragmentation",
        "incendiary",
        "nuclear",
        "redmatter_body",
        "sonic",
        "thermobaric",
        "tier2",
        "redmatter_body"
    };

    private static ResourceLocation texForId(int id) {
        int idx = Math.max(0, Math.min(TEX_NAMES.length - 1, id - 1));
        return new ResourceLocation(OrbitalStrikeMod.MOD_ID, "textures/entity/missiles/" + TEX_NAMES[idx] + ".png");
    }

    public static void renderMissileModel(int id, PoseStack ps, MultiBufferSource buf, int light) {
        float scale = 0.40f + Math.min(id, 11) * 0.025f;
        ps.scale(scale, scale * 0.9f, scale);

        ResourceLocation tex = texForId(id);
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(tex));
        Matrix4f m = ps.last().pose();

        float r = 0.30f + (id % 3) * 0.05f;
        float len = 0.95f + (id / 4.0f) * 0.14f;
        float fin = r * 1.9f;

        // Engine nozzle
        drawBox(m, vc, -r * 0.75f, -len - 0.22f, -r * 0.75f, r * 0.75f, -len, r * 0.75f, light);
        // Main fuselage
        drawBox(m, vc, -r, -len, -r, r, len * 0.65f, r, light);
        // Warhead taper
        drawBox(m, vc, -r * 0.78f, len * 0.65f, -r * 0.78f, r * 0.78f, len * 1.05f, r * 0.78f, light);
        drawBox(m, vc, -r * 0.42f, len * 1.05f, -r * 0.42f, r * 0.42f, len * 1.32f, r * 0.42f, light);
        // Stabilizer fins
        drawBox(m, vc, -fin, -len, -0.06f, fin, -len + 0.65f, 0.06f, light);
        drawBox(m, vc, -0.06f, -len, -fin, 0.06f, -len + 0.65f, fin, light);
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

    private static void drawBox(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        quad(m, vc, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, light);
        quad(m, vc, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, light);
        quad(m, vc, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, light);
        quad(m, vc, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, light);
        quad(m, vc, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, light);
        quad(m, vc, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, light);
    }

    private static void quad(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int light) {
        vc.vertex(m, x0, y0, z0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x1, y1, z1).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x2, y2, z2).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        vc.vertex(m, x3, y3, z3).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity e) {
        return texForId(e.getMissileTypeId());
    }
}
