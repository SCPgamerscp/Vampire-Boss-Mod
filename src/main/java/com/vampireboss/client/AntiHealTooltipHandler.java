package com.vampireboss.client;

import com.vampireboss.VampireBossMod;
import com.vampireboss.effect.AntiHealBlessingEffect;
import com.vampireboss.effect.HolyBlessingEffect;
import com.vampireboss.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AntiHealTooltipHandler {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        if (!(item instanceof PotionItem) && !(item instanceof TippedArrowItem)) {
            return;
        }
        boolean addedAntiHeal = false;
        boolean addedHoly = false;
        for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) {
            if (!addedAntiHeal && effect.getEffect() == ModEffects.ANTI_HEAL_BLESSING.get()) {
                String percent = AntiHealBlessingEffect.formatInhibitionPercent(effect.getAmplifier());
                int debuffSeconds = AntiHealBlessingEffect.DEBUFF_DURATION_TICKS / 20;
                event.getToolTip().add(Component.translatable(
                        "tooltip.vampireboss.anti_heal_blessing.1", percent, debuffSeconds));
                event.getToolTip().add(Component.translatable(
                        "tooltip.vampireboss.anti_heal_blessing.2"));
                addedAntiHeal = true;
            } else if (!addedHoly && effect.getEffect() == ModEffects.HOLY_BLESSING.get()) {
                String percent = HolyBlessingEffect.formatReductionPercent(effect.getAmplifier());
                event.getToolTip().add(Component.translatable(
                        "tooltip.vampireboss.holy_blessing.1", percent));
                event.getToolTip().add(Component.translatable(
                        "tooltip.vampireboss.holy_blessing.2"));
                addedHoly = true;
            }
        }
    }
}
