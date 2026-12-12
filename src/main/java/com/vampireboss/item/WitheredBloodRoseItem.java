package com.vampireboss.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class WitheredBloodRoseItem extends Item {
    public WitheredBloodRoseItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.vampireboss.withered_blood_rose.1"));
        tooltip.add(Component.translatable("tooltip.vampireboss.withered_blood_rose.2"));
    }
}
