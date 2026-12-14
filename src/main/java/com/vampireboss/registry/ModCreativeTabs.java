package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VampireBossMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> VAMPIRE_BOSS_TAB =
            CREATIVE_MODE_TABS.register("vampire_boss_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vampireboss"))
                    .icon(() -> new ItemStack(ModItems.CRIMSON_ROSE_RAPIER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.VAMPIRE_BOSS_SPAWN_EGG.get());
                        output.accept(ModItems.CRIMSON_CHALICE.get());
                        output.accept(ModItems.CRIMSON_ROSE_RAPIER.get());
                        output.accept(ModItems.NIGHT_PRINCESS_WINGS.get());
                        output.accept(ModItems.BLOOD_ROSE_BROOCH.get());
                        output.accept(ModItems.WITHERED_BLOOD_ROSE.get());
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.STRONG_ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_STRONG_ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.ULTIMATE_ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_ULTIMATE_ANTI_HEAL_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.HOLY_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_HOLY_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.STRONG_HOLY_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_STRONG_HOLY_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.ULTIMATE_HOLY_BLESSING.get()));
                        output.accept(PotionUtils.setPotion(new ItemStack(Items.POTION), ModPotions.LONG_ULTIMATE_HOLY_BLESSING.get()));
                    })
                    .build());
}
