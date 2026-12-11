package com.vampireboss.client;

import com.vampireboss.VampireBossMod;
import com.vampireboss.client.model.CrimsonBatModel;
import com.vampireboss.client.particle.VampireCustomParticle;
import com.vampireboss.client.renderer.BloodBeamRenderer;
import com.vampireboss.client.renderer.BloodPetalRenderer;
import com.vampireboss.client.renderer.CrimsonBatRenderer;
import com.vampireboss.client.renderer.VampireBossRenderer;
import com.vampireboss.registry.ModEntities;
import com.vampireboss.registry.ModParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.VAMPIRE_BOSS.get(), VampireBossRenderer::new);
        event.registerEntityRenderer(ModEntities.CRIMSON_BAT.get(), CrimsonBatRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_PETAL.get(), BloodPetalRenderer::new);
        event.registerEntityRenderer(ModEntities.BLOOD_BEAM.get(), BloodBeamRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CrimsonBatModel.LAYER_LOCATION, CrimsonBatModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.ROSE_PETAL.get(),
                sprites -> new VampireCustomParticle.Provider(sprites, VampireCustomParticle.Mode.ROSE_PETAL));
        event.registerSpriteSet(ModParticles.BLOOD_SLASH.get(),
                sprites -> new VampireCustomParticle.Provider(sprites, VampireCustomParticle.Mode.BLOOD_SLASH));
        event.registerSpriteSet(ModParticles.CRIMSON_RUNE.get(),
                sprites -> new VampireCustomParticle.Provider(sprites, VampireCustomParticle.Mode.CRIMSON_RUNE));
        event.registerSpriteSet(ModParticles.BLOOD_ORB.get(),
                sprites -> new VampireCustomParticle.Provider(sprites, VampireCustomParticle.Mode.BLOOD_ORB));
    }
}
