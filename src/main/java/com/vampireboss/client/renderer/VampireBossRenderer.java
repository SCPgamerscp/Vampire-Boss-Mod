package com.vampireboss.client.renderer;

import com.vampireboss.client.model.VampireBossModel;
import com.vampireboss.entity.VampireBossEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VampireBossRenderer extends GeoEntityRenderer<VampireBossEntity> {
    public VampireBossRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new VampireBossModel());
        this.shadowRadius = 0.7F;
    }

    @Override
    public RenderType getRenderType(VampireBossEntity animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
