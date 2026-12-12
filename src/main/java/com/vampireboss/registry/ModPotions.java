package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTIONS, VampireBossMod.MOD_ID);

    private static final String BASE_NAME = "anti_heal_blessing";

    // Level 1: 80% healing inhibition (3:00 / extended 8:00)
    public static final RegistryObject<Potion> ANTI_HEAL_BLESSING =
            POTIONS.register("anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 3600, 0)));

    public static final RegistryObject<Potion> LONG_ANTI_HEAL_BLESSING =
            POTIONS.register("long_anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 9600, 0)));

    // Level 2: 90% healing inhibition (2:00 / extended 5:00)
    public static final RegistryObject<Potion> STRONG_ANTI_HEAL_BLESSING =
            POTIONS.register("strong_anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 2400, 1)));

    public static final RegistryObject<Potion> LONG_STRONG_ANTI_HEAL_BLESSING =
            POTIONS.register("long_strong_anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 6000, 1)));

    // Level 3: 95% healing inhibition (1:30 / extended 4:00)
    public static final RegistryObject<Potion> ULTIMATE_ANTI_HEAL_BLESSING =
            POTIONS.register("ultimate_anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 1800, 2)));

    public static final RegistryObject<Potion> LONG_ULTIMATE_ANTI_HEAL_BLESSING =
            POTIONS.register("long_ultimate_anti_heal_blessing",
                    () -> new Potion(BASE_NAME, new MobEffectInstance(ModEffects.ANTI_HEAL_BLESSING.get(), 4800, 2)));

    public static void registerBrewingRecipes() {
        // Awkward + Withered Blood Rose -> Lv.1 (3:00)
        addMix(() -> Potions.AWKWARD, ModItems.WITHERED_BLOOD_ROSE, ANTI_HEAL_BLESSING);

        // Lv.1 + Redstone -> Lv.1 Extended (8:00)
        addMix(ANTI_HEAL_BLESSING, () -> Items.REDSTONE, LONG_ANTI_HEAL_BLESSING);

        // Lv.1 (normal or extended) + Glowstone Dust -> Lv.2 (2:00)
        addMix(ANTI_HEAL_BLESSING, () -> Items.GLOWSTONE_DUST, STRONG_ANTI_HEAL_BLESSING);
        addMix(LONG_ANTI_HEAL_BLESSING, () -> Items.GLOWSTONE_DUST, STRONG_ANTI_HEAL_BLESSING);

        // Lv.2 + Redstone -> Lv.2 Extended (5:00)
        addMix(STRONG_ANTI_HEAL_BLESSING, () -> Items.REDSTONE, LONG_STRONG_ANTI_HEAL_BLESSING);

        // Lv.2 (normal or extended) + Withered Blood Rose -> Lv.3 (1:30)
        addMix(STRONG_ANTI_HEAL_BLESSING, ModItems.WITHERED_BLOOD_ROSE, ULTIMATE_ANTI_HEAL_BLESSING);
        addMix(LONG_STRONG_ANTI_HEAL_BLESSING, ModItems.WITHERED_BLOOD_ROSE, ULTIMATE_ANTI_HEAL_BLESSING);

        // Lv.3 + Redstone -> Lv.3 Extended (4:00)
        addMix(ULTIMATE_ANTI_HEAL_BLESSING, () -> Items.REDSTONE, LONG_ULTIMATE_ANTI_HEAL_BLESSING);
    }

    private static void addMix(Supplier<Potion> inputPotion, Supplier<Item> ingredient, Supplier<Potion> outputPotion) {
        BrewingRecipeRegistry.addRecipe(new PotionMixRecipe(inputPotion, ingredient, outputPotion));
    }

    private static final class PotionMixRecipe implements IBrewingRecipe {
        private final Supplier<Potion> inputPotion;
        private final Supplier<Item> ingredient;
        private final Supplier<Potion> outputPotion;

        private PotionMixRecipe(Supplier<Potion> inputPotion, Supplier<Item> ingredient, Supplier<Potion> outputPotion) {
            this.inputPotion = inputPotion;
            this.ingredient = ingredient;
            this.outputPotion = outputPotion;
        }

        @Override
        public boolean isInput(ItemStack input) {
            if (input.isEmpty()) {
                return false;
            }
            Item item = input.getItem();
            if (item != Items.POTION && item != Items.SPLASH_POTION && item != Items.LINGERING_POTION) {
                return false;
            }
            return PotionUtils.getPotion(input) == this.inputPotion.get();
        }

        @Override
        public boolean isIngredient(ItemStack stack) {
            return !stack.isEmpty() && stack.is(this.ingredient.get());
        }

        @Override
        public ItemStack getOutput(ItemStack input, ItemStack stack) {
            if (!isInput(input) || !isIngredient(stack)) {
                return ItemStack.EMPTY;
            }
            return PotionUtils.setPotion(new ItemStack(input.getItem()), this.outputPotion.get());
        }
    }
}
