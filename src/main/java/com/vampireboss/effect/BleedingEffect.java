package com.vampireboss.effect;

import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.registry.ModDamageTypes;
import com.vampireboss.registry.ModEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class BleedingEffect extends MobEffect {
    public static final int MAX_AMPLIFIER = 4; // Lv.5
    public static final int DEFAULT_DURATION = 160; // 8 seconds

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8B0000);
    }

    @Override
    public void applyEffectTick(LivingEntity target, int amplifier) {
        if (!target.level().isClientSide()) {
            float damage = 2.0F * (amplifier + 1);
            LivingEntity attacker = target.getKillCredit();
            if (attacker == null) {
                attacker = target.getLastHurtByMob();
            }
            if (attacker == null) {
                List<VampireBossEntity> bosses = target.level().getEntitiesOfClass(
                        VampireBossEntity.class,
                        target.getBoundingBox().inflate(48.0D),
                        e -> e.isAlive() && !e.isRemoved()
                );
                if (!bosses.isEmpty()) {
                    attacker = bosses.get(0);
                }
            }
            target.hurt(ModDamageTypes.bleeding(target.level(), attacker), damage);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration > 0 && duration % 20 == 0;
    }

    public static void applyStack(LivingEntity target, int addLevels) {
        if (target == null || target.level().isClientSide()) {
            return;
        }
        MobEffect effect = ModEffects.BLEEDING.get();
        MobEffectInstance current = target.getEffect(effect);
        int nextAmp = current == null
                ? Math.min(Math.max(addLevels - 1, 0), MAX_AMPLIFIER)
                : Math.min(current.getAmplifier() + addLevels, MAX_AMPLIFIER);
        target.addEffect(new MobEffectInstance(effect, DEFAULT_DURATION, nextAmp));
    }
}
