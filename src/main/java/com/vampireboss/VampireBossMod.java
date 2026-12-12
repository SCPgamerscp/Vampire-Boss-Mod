package com.vampireboss;

import com.vampireboss.entity.CrimsonBatEntity;
import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.network.ModNetwork;
import com.vampireboss.registry.ModCreativeTabs;
import com.vampireboss.registry.ModEffects;
import com.vampireboss.registry.ModEntities;
import com.vampireboss.registry.ModItems;
import com.vampireboss.registry.ModParticles;
import com.vampireboss.registry.ModPotions;
import com.vampireboss.registry.ModSounds;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

@Mod(VampireBossMod.MOD_ID)
public class VampireBossMod {
    public static final String MOD_ID = "vampireboss";

    public VampireBossMod() {
        GeckoLib.initialize();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModEffects.EFFECTS.register(modEventBus);
        ModPotions.POTIONS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::commonSetup);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.VAMPIRE_BOSS.get(), VampireBossEntity.createAttributes().build());
        event.put(ModEntities.CRIMSON_BAT.get(), CrimsonBatEntity.createAttributes().build());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            ModPotions.registerBrewingRecipes();
        });
    }
}
