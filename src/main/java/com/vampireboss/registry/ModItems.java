package com.vampireboss.registry;

import com.vampireboss.VampireBossMod;
import com.vampireboss.item.BloodRoseBroochItem;
import com.vampireboss.item.CrimsonChaliceItem;
import com.vampireboss.item.CrimsonRoseRapierItem;
import com.vampireboss.item.NightPrincessWingsItem;
import com.vampireboss.item.WitheredBloodRoseItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, VampireBossMod.MOD_ID);

    public static final RegistryObject<Item> VAMPIRE_BOSS_SPAWN_EGG =
            ITEMS.register("vampire_boss_spawn_egg",
                    () -> new ForgeSpawnEggItem(ModEntities.VAMPIRE_BOSS, 0x1A0810, 0xB80F2E, new Item.Properties()));

    public static final RegistryObject<Item> CRIMSON_ROSE_RAPIER =
            ITEMS.register("crimson_rose_rapier",
                    () -> new CrimsonRoseRapierItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> CRIMSON_CHALICE =
            ITEMS.register("crimson_chalice",
                    () -> new CrimsonChaliceItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> NIGHT_PRINCESS_WINGS =
            ITEMS.register("night_princess_wings",
                    () -> new NightPrincessWingsItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> BLOOD_ROSE_BROOCH =
            ITEMS.register("blood_rose_brooch",
                    () -> new BloodRoseBroochItem(new Item.Properties().durability(10000).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> WITHERED_BLOOD_ROSE =
            ITEMS.register("withered_blood_rose",
                    () -> new WitheredBloodRoseItem(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON)));
}
