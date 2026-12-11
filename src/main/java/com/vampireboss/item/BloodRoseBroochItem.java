package com.vampireboss.item;

import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.registry.ModEffects;
import com.vampireboss.registry.ModParticles;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

public class BloodRoseBroochItem extends Item {
    public BloodRoseBroochItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity instanceof Player player) {
            if (player.hasEffect(ModEffects.BLEEDING.get())) {
                player.removeEffect(ModEffects.BLEEDING.get());
            }
            if (player.tickCount % 20 == 0) {
                int strAmp = level.isNight() ? 1 : 0;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, strAmp, true, false, false));
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            AABB box = player.getBoundingBox().inflate(8.0D, 4.0D, 8.0D);
            List<LivingEntity> targets = sl.getEntitiesOfClass(
                    LivingEntity.class, box, e -> e != player && e.isAlive());
            for (LivingEntity target : targets) {
                target.hurt(player.damageSources().indirectMagic(player, player), 10.0F);
                BleedingEffect.applyStack(target, 2);
            }

            player.heal(6.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));

            for (int i = 0; i < 36; i++) {
                double a = (Math.PI * 2.0D * i) / 36.0D;
                for (double r = 2.0D; r <= 7.0D; r += 2.5D) {
                    sl.sendParticles(i % 2 == 0 ? ModParticles.ROSE_PETAL.get() : ModParticles.BLOOD_SLASH.get(),
                            player.getX() + Math.cos(a) * r,
                            player.getY() + 0.8D,
                            player.getZ() + Math.sin(a) * r,
                            1, 0.1, 0.2, 0.1, 0.03);
                }
            }

            level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                    SoundSource.PLAYERS, 1.2F, 1.25F);
            player.getCooldowns().addCooldown(this, 200);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.vampireboss.blood_rose_brooch.1"));
        tooltip.add(Component.translatable("tooltip.vampireboss.blood_rose_brooch.2"));
        tooltip.add(Component.translatable("tooltip.vampireboss.blood_rose_brooch.3"));
        tooltip.add(Component.translatable("tooltip.vampireboss.blood_rose_brooch.4"));
    }
}
