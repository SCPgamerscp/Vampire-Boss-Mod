package com.vampireboss.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.VampireBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BloodMoonSkyRenderer {
    private static final ResourceLocation BLOOD_MOON_TEX =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/environment/blood_moon.png");

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || !hasLivingVampireBoss(level)) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        float partialTick = event.getPartialTick();

        poseStack.pushPose();
        // Match vanilla LevelRenderer.renderSky moon orientation exactly
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(level.getTimeOfDay(partialTick) * 360.0F));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, BLOOD_MOON_TEX);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        Matrix4f mat = poseStack.last().pose();
        float size = 25.0F;
        float dist = -99.0F; // Slightly closer than vanilla moon (-100.0F) to cleanly cover it

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bb.vertex(mat, -size, dist, size).uv(0.0F, 0.0F).endVertex();
        bb.vertex(mat, size, dist, size).uv(1.0F, 0.0F).endVertex();
        bb.vertex(mat, size, dist, -size).uv(1.0F, 1.0F).endVertex();
        bb.vertex(mat, -size, dist, -size).uv(0.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(bb.end());

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static boolean hasLivingVampireBoss(ClientLevel level) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof VampireBossEntity boss && boss.isAlive() && !boss.isDeadOrDying()) {
                return true;
            }
        }
        return false;
    }
}
