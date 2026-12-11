package com.vampireboss.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.projectile.BloodBeamEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class BloodBeamRenderer extends EntityRenderer<BloodBeamEntity> {
    private static final ResourceLocation BEAM_TEX =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/blood_beam.png");

    public BloodBeamRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public boolean shouldRender(BloodBeamEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true; // Always render giant laser even if origin is off-screen
    }

    @Override
    public void render(BloodBeamEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Vec3 start = entity.position();
        Vec3 end = entity.getEndPos();
        Vec3 diff = end.subtract(start);
        float length = (float) diff.length();
        if (length < 0.2F) {
            return;
        }

        float horiz = (float) Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float yRot = (float) (Mth.atan2(diff.x, diff.z) * Mth.RAD_TO_DEG);
        float xRot = (float) (Mth.atan2(diff.y, horiz) * Mth.RAD_TO_DEG);
        float radius = entity.getRadius() * (0.9F + 0.14F * Mth.sin((entity.tickCount + partialTicks) * 0.9F));
        float scroll = -((entity.tickCount + partialTicks) * 0.14F);
        float spin = (entity.tickCount + partialTicks) * 14.0F;
        int light = 0xF000F0;

        poseStack.pushPose();
        // Align +X axis along the beam direction
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(xRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(spin));

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(BEAM_TEX));

        // 3 crossed outer crimson aura planes (60 deg apart) for full 3D volumetric beam
        for (int i = 0; i < 3; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(i * 60.0F));
            drawBeamPlane(poseStack.last(), consumer, length, radius, scroll, 255, 45, 70, 215, light);
            poseStack.popPose();
        }

        // Bright white-pink inner core planes
        float coreR = radius * 0.42F;
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(i * 90.0F + 30.0F));
            drawBeamPlane(poseStack.last(), consumer, length, coreR, scroll * 1.4F, 255, 235, 245, 255, light);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void drawBeamPlane(PoseStack.Pose pose, VertexConsumer consumer, float length, float halfW,
                               float uOffset, int r, int g, int b, int a, int light) {
        Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();
        float u0 = uOffset;
        float u1 = uOffset + length * 0.35F;

        // Front & back so it's visible from every angle
        consumer.vertex(mat, 0.0F, -halfW, 0.0F).color(r, g, b, a).uv(u0, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, 1).endVertex();
        consumer.vertex(mat, length, -halfW, 0.0F).color(r, g, b, a).uv(u1, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, 1).endVertex();
        consumer.vertex(mat, length, halfW, 0.0F).color(r, g, b, a).uv(u1, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, 1).endVertex();
        consumer.vertex(mat, 0.0F, halfW, 0.0F).color(r, g, b, a).uv(u0, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, 1).endVertex();

        consumer.vertex(mat, 0.0F, halfW, 0.0F).color(r, g, b, a).uv(u0, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, -1).endVertex();
        consumer.vertex(mat, length, halfW, 0.0F).color(r, g, b, a).uv(u1, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, -1).endVertex();
        consumer.vertex(mat, length, -halfW, 0.0F).color(r, g, b, a).uv(u1, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, -1).endVertex();
        consumer.vertex(mat, 0.0F, -halfW, 0.0F).color(r, g, b, a).uv(u0, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0, 0, -1).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(BloodBeamEntity entity) {
        return BEAM_TEX;
    }
}
