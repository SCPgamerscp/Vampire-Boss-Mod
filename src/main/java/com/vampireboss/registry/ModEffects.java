package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import com.vampireboss.effect.AntiHealBlessingEffect;
import com.vampireboss.effect.AntiHealEffect;
import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.effect.HolyBlessingEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, VampireBossMod.MOD_ID);

    public static final RegistryObject<MobEffect> BLEEDING =
            EFFECTS.register("bleeding", BleedingEffect::new);

    public static final RegistryObject<MobEffect> ANTI_HEAL_BLESSING =
            EFFECTS.register("anti_heal_blessing", AntiHealBlessingEffect::new);

    public static final RegistryObject<MobEffect> ANTI_HEAL =
            EFFECTS.register("anti_heal", AntiHealEffect::new);

    public static final RegistryObject<MobEffect> HOLY_BLESSING =
            EFFECTS.register("holy_blessing", HolyBlessingEffect::new);
}
