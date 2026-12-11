package com.vampireboss.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.projectile.BloodPetalEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class BloodPetalRenderer extends EntityRenderer<BloodPetalEntity> {
    private static final ResourceLocation PETAL_TEX =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/blood_petal.png");
    private static final ResourceLocation SPEAR_TEX =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/blood_spear.png");

    public BloodPetalRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(BloodPetalEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        int light = 0xF000F0;

        if (entity.isHoming() || entity.isExplosiveSpear()) {
            Vec3 aim = entity.getAimVector();
            double horiz = Math.sqrt(aim.x * aim.x + aim.z * aim.z);
            float yRot = (float) (Mth.atan2(aim.x, aim.z) * Mth.RAD_TO_DEG);
            float xRot = (float) (Mth.atan2(aim.y, horiz) * Mth.RAD_TO_DEG);

            poseStack.mulPose(Axis.YP.rotationDegrees(yRot - 90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(xRot));
            float lenScale = entity.isExplosiveSpear() ? 2.2F : 1.45F;
            float wScale = entity.isExplosiveSpear() ? 1.05F : 0.75F;
            poseStack.scale(lenScale, wScale, wScale);

            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(SPEAR_TEX));
            drawQuad(poseStack.last(), consumer, light);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            drawQuad(poseStack.last(), consumer, light);
        } else {
            poseStack.scale(0.55F, 0.55F, 0.55F);
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(PETAL_TEX));
            drawQuad(poseStack.last(), consumer, light);
        }

        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void drawQuad(PoseStack.Pose pose, VertexConsumer consumer, int light) {
        Matrix4f mat = pose.pose();
        Matrix3f normal = pose.normal();
        consumer.vertex(mat, -0.5F, -0.5F, 0.0F).color(255, 255, 255, 255).uv(0, 1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(mat, 0.5F, -0.5F, 0.0F).color(255, 255, 255, 255).uv(1, 1)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(mat, 0.5F, 0.5F, 0.0F).color(255, 255, 255, 255).uv(1, 0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(mat, -0.5F, 0.5F, 0.0F).color(255, 255, 255, 255).uv(0, 0)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(BloodPetalEntity entity) {
        return (entity.isHoming() || entity.isExplosiveSpear()) ? SPEAR_TEX : PETAL_TEX;
    }
}
