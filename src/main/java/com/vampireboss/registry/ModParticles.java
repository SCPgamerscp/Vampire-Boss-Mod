package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, VampireBossMod.MOD_ID);

    public static final RegistryObject<SimpleParticleType> ROSE_PETAL =
            PARTICLES.register("rose_petal", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> BLOOD_SLASH =
            PARTICLES.register("blood_slash", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> CRIMSON_RUNE =
            PARTICLES.register("crimson_rune", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> BLOOD_ORB =
            PARTICLES.register("blood_orb", () -> new SimpleParticleType(true));
}
