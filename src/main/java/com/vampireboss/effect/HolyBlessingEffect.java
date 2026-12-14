package com.vampireboss.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import java.text.DecimalFormat;

public class HolyBlessingEffect extends MobEffect {
    private static final double PER_LEVEL_DAMAGE_MULTIPLIER = 0.25D;

    public HolyBlessingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF5D76E);
    }

    /**
     * Each level reduces remaining incoming damage by 75% (multiplies by 0.25 per level).
     * Lv.1 (amp 0) = 0.25 (75% reduction), Lv.2 (amp 1) = 0.0625 (93.75%), Lv.3 (amp 2) = 0.015625 (98.4375%).
     */
    public static double getDamageMultiplier(int amplifier) {
        int level = Math.max(0, amplifier) + 1;
        return Math.pow(PER_LEVEL_DAMAGE_MULTIPLIER, level);
    }

    public static String formatReductionPercent(int amplifier) {
        double reduction = (1.0D - getDamageMultiplier(amplifier)) * 100.0D;
        if (reduction > 99.99D && reduction < 100.0D) {
            return "99.99";
        }
        DecimalFormat df = new DecimalFormat("0.##");
        return df.format(reduction);
    }
}
