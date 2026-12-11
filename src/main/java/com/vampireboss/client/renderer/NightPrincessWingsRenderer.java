package com.vampireboss.client.renderer;

import com.vampireboss.client.model.NightPrincessWingsModel;
import com.vampireboss.item.NightPrincessWingsItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class NightPrincessWingsRenderer extends GeoArmorRenderer<NightPrincessWingsItem> {
    public NightPrincessWingsRenderer() {
        super(new NightPrincessWingsModel());
    }

    @Override
    public RenderType getRenderType(NightPrincessWingsItem animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
