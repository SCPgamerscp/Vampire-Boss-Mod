package com.vampireboss.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vampireboss.VampireBossMod;
import com.vampireboss.client.model.CrimsonBatModel;
import com.vampireboss.entity.CrimsonBatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrimsonBatRenderer extends MobRenderer<CrimsonBatEntity, CrimsonBatModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/crimson_bat.png");

    public CrimsonBatRenderer(EntityRendererProvider.Context context) {
        super(context, new CrimsonBatModel(context.bakeLayer(CrimsonBatModel.LAYER_LOCATION)), 0.35F);
    }

    @Override
    protected void scale(CrimsonBatEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.65F, 0.65F, 0.65F);
    }

    @Override
    public ResourceLocation getTextureLocation(CrimsonBatEntity entity) {
        return TEXTURE;
    }
}
