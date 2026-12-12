package com.vampireboss.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class AntiHealBlessingEffect extends MobEffect {
    public static final int DEBUFF_DURATION_TICKS = 600; // 30 seconds

    public AntiHealBlessingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8A1C5A);
    }

    public static int getInhibitionPercent(int amplifier) {
        if (amplifier <= 0) {
            return 80;
        }
        if (amplifier == 1) {
            return 90;
        }
        return 95;
    }

    public static float getRemainingHealMultiplier(int amplifier) {
        return (100 - getInhibitionPercent(amplifier)) / 100.0F;
    }
}
