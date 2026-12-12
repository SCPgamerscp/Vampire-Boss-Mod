package com.vampireboss.effect;

import com.vampireboss.registry.ModEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class AntiHealEffect extends MobEffect {
    public AntiHealEffect() {
        super(MobEffectCategory.HARMFUL, 0x4B0E38);
    }

    /**
     * Applies or refreshes Anti-Heal on the target without downgrading an active higher-level instance.
     */
    public static void applyOrRefresh(LivingEntity target, int amplifier, int durationTicks) {
        if (target == null || target.level().isClientSide() || durationTicks <= 0) {
            return;
        }
        int clampedAmp = Math.max(0, amplifier);
        MobEffect effect = ModEffects.ANTI_HEAL.get();
        MobEffectInstance current = target.getEffect(effect);
        if (current != null && current.getAmplifier() > clampedAmp) {
            return;
        }
        int nextDuration = current != null && current.getAmplifier() == clampedAmp
                ? Math.max(current.getDuration(), durationTicks)
                : durationTicks;
        target.addEffect(new MobEffectInstance(effect, nextDuration, clampedAmp));
    }
}
