package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> BLOOD_MAGIC = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(VampireBossMod.MOD_ID, "blood_magic"));
    public static final ResourceKey<DamageType> BLEEDING = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(VampireBossMod.MOD_ID, "bleeding"));
    public static final ResourceKey<DamageType> BLEEDING_BOSS = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(VampireBossMod.MOD_ID, "bleeding_boss"));

    public static DamageSource bloodMagic(Level level, @Nullable Entity direct, @Nullable Entity attacker) {
        var holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BLOOD_MAGIC);
        if (attacker != null) {
            return new DamageSource(holder, direct != null ? direct : attacker, attacker);
        }
        return level.damageSources().magic();
    }

    public static DamageSource bleeding(Level level, @Nullable Entity attacker) {
        var reg = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        if (attacker != null) {
            return new DamageSource(reg.getHolderOrThrow(BLEEDING_BOSS), attacker, attacker);
        }
        return new DamageSource(reg.getHolderOrThrow(BLEEDING));
    }
}
