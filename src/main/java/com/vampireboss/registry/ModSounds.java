package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, VampireBossMod.MOD_ID);

    public static final RegistryObject<SoundEvent> ROSETTA_BOSS_BGM = SOUNDS.register(
            "music.rosetta_boss",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(VampireBossMod.MOD_ID, "music.rosetta_boss"))
    );
}
