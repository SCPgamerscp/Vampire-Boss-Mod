package com.vampireboss.client.model;

import com.vampireboss.VampireBossMod;
import com.vampireboss.item.NightPrincessWingsItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightPrincessWingsModel extends GeoModel<NightPrincessWingsItem> {
    private static final ResourceLocation MODEL =
            new ResourceLocation(VampireBossMod.MOD_ID, "geo/night_princess_wings.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(VampireBossMod.MOD_ID, "textures/entity/vampire_boss.png");
    private static final ResourceLocation ANIMATION =
            new ResourceLocation(VampireBossMod.MOD_ID, "animations/night_princess_wings.animation.json");

    @Override
    public ResourceLocation getModelResource(NightPrincessWingsItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(NightPrincessWingsItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(NightPrincessWingsItem animatable) {
        return ANIMATION;
    }
}
