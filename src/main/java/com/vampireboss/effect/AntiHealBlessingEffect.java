package com.vampireboss.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import java.text.DecimalFormat;

public class AntiHealBlessingEffect extends MobEffect {
    public static final int DEBUFF_DURATION_TICKS = 600; // 30 seconds

    public AntiHealBlessingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8A1C5A);
    }

    private static double remainingHealing(int amplifier) {
        // 20%, 10%, 5%, 2.5% ... of healing remains.
        return Math.scalb(0.20D, -Math.max(0, amplifier));
    }

    public static int getInhibitionPercent(int amplifier) {
        return (int) (100.0D - 100.0D * remainingHealing(amplifier));
    }

    public static String formatInhibitionPercent(int amplifier) {
        double remainingPercent = 100.0D * remainingHealing(amplifier);
        if (remainingPercent < 0.01D) {
            return ">99.99";
        }
        return new DecimalFormat("0.##").format(100.0D - remainingPercent);
    }

    public static float getRemainingHealMultiplier(int amplifier) {
        return (float) remainingHealing(amplifier);
    }
}
