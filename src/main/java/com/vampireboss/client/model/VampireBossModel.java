package com.vampireboss.client.model;

import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.VampireBossEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class VampireBossModel extends GeoModel<VampireBossEntity> {
    @Override
    public ResourceLocation getModelResource(VampireBossEntity animatable) {
        return new ResourceLocation(VampireBossMod.MOD_ID, "geo/vampire_boss.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(VampireBossEntity animatable) {
        return new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/vampire_boss.png");
    }

    @Override
    public ResourceLocation getAnimationResource(VampireBossEntity animatable) {
        return new ResourceLocation(VampireBossMod.MOD_ID, "animations/vampire_boss.animation.json");
    }

    @Override
    public void setCustomAnimations(VampireBossEntity animatable, long instanceId, AnimationState<VampireBossEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (data != null) {
                // Set clamped head angles directly (never accumulate onto head.getRotY()) to prevent head spinning
                float pitch = Mth.clamp(data.headPitch(), -25.0F, 25.0F) * Mth.DEG_TO_RAD;
                float yaw = Mth.clamp(data.netHeadYaw(), -45.0F, 45.0F) * Mth.DEG_TO_RAD;
                head.setRotX(pitch);
                head.setRotY(yaw);
            }
        }
    }
}
