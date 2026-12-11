package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.CrimsonBatEntity;
import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.entity.projectile.BloodBeamEntity;
import com.vampireboss.entity.projectile.BloodPetalEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, VampireBossMod.MOD_ID);

    public static final RegistryObject<EntityType<VampireBossEntity>> VAMPIRE_BOSS =
            ENTITIES.register("vampire_boss",
                    () -> EntityType.Builder.of(VampireBossEntity::new, MobCategory.MONSTER)
                            .sized(0.8F, 2.05F)
                            .clientTrackingRange(10)
                            .build(new ResourceLocation(VampireBossMod.MOD_ID, "vampire_boss").toString()));

    public static final RegistryObject<EntityType<CrimsonBatEntity>> CRIMSON_BAT =
            ENTITIES.register("crimson_bat",
                    () -> EntityType.Builder.of(CrimsonBatEntity::new, MobCategory.MONSTER)
                            .sized(0.65F, 0.75F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(VampireBossMod.MOD_ID, "crimson_bat").toString()));

    public static final RegistryObject<EntityType<BloodPetalEntity>> BLOOD_PETAL =
            ENTITIES.register("blood_petal",
                    () -> EntityType.Builder.<BloodPetalEntity>of(BloodPetalEntity::new, MobCategory.MISC)
                            .sized(0.45F, 0.45F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .build(new ResourceLocation(VampireBossMod.MOD_ID, "blood_petal").toString()));

    public static final RegistryObject<EntityType<BloodBeamEntity>> BLOOD_BEAM =
            ENTITIES.register("blood_beam",
                    () -> EntityType.Builder.<BloodBeamEntity>of(BloodBeamEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(12)
                            .updateInterval(1)
                            .build(new ResourceLocation(VampireBossMod.MOD_ID, "blood_beam").toString()));
}
