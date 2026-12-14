package com.vampireboss.event;

import com.vampireboss.VampireBossMod;
import com.vampireboss.effect.AntiHealBlessingEffect;
import com.vampireboss.effect.AntiHealEffect;
import com.vampireboss.effect.HolyBlessingEffect;
import com.vampireboss.item.BloodRoseBroochItem;
import com.vampireboss.item.NightPrincessWingsItem;
import com.vampireboss.registry.ModEffects;
import com.vampireboss.registry.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VampirePlayerEvents {
    private static final Map<UUID, Long> WING_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PENDING_GLIDE_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> ANTI_HEAL_FX_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HOLY_BLESSING_FX_COOLDOWNS = new ConcurrentHashMap<>();

    public static void triggerWingFlap(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof NightPrincessWingsItem)) {
            return;
        }
        long now = player.level().getGameTime();
        long readyAt = WING_COOLDOWNS.getOrDefault(player.getUUID(), 0L);
        if (now < readyAt) {
            return;
        }
        WING_COOLDOWNS.put(player.getUUID(), now + 15L);

        Vec3 look = player.getLookAngle().normalize();
        if (player.isFallFlying()) {
            // Mid-air glide boost in look direction
            player.setDeltaMovement(look.scale(1.45D).add(0, 0.18D, 0));
        } else {
            // Launch upward & forward, then auto-engage bat-wing glide
            player.setDeltaMovement(look.x * 1.15D, Math.max(0.95D, look.y * 1.10D + 0.55D), look.z * 1.15D);
            PENDING_GLIDE_TICKS.put(player.getUUID(), 4);
        }
        player.hurtMarked = true;
        player.fallDistance = 0.0F;

        if (player.level() instanceof ServerLevel sl) {
            sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                    player.getX(), player.getY() + 0.8D, player.getZ(),
                    22, 0.65, 0.45, 0.65, 0.06);
            sl.sendParticles(ModParticles.CRIMSON_RUNE.get(),
                    player.getX(), player.getY() + 0.7D, player.getZ(),
                    8, 0.45, 0.35, 0.45, 0.02);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP,
                SoundSource.PLAYERS, 1.25F, 0.92F);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) {
            return;
        }
        UUID id = event.player.getUUID();
        Integer ticks = PENDING_GLIDE_TICKS.get(id);
        if (ticks != null) {
            if (ticks <= 1) {
                PENDING_GLIDE_TICKS.remove(id);
                if (!event.player.onGround() && !event.player.isInWater()
                        && event.player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof NightPrincessWingsItem) {
                    event.player.startFallFlying();
                }
            } else {
                PENDING_GLIDE_TICKS.put(id, ticks - 1);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chest.getItem() instanceof NightPrincessWingsItem) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (event.getEntity() != player && !findBrooch(player).isEmpty()) {
                float heal = Math.min(6.0F, Math.max(1.0F, event.getAmount() * 0.15F));
                player.heal(heal);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        Entity sourceEntity = event.getSource().getEntity();
        if (sourceEntity == null) {
            sourceEntity = event.getSource().getDirectEntity();
        }
        if (sourceEntity instanceof LivingEntity attacker && attacker != target) {
            MobEffectInstance blessing = attacker.getEffect(ModEffects.ANTI_HEAL_BLESSING.get());
            if (blessing != null) {
                AntiHealEffect.applyOrRefresh(target, blessing.getAmplifier(), AntiHealBlessingEffect.DEBUFF_DURATION_TICKS);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        MobEffectInstance antiHeal = entity.getEffect(ModEffects.ANTI_HEAL.get());
        if (antiHeal == null) {
            return;
        }
        float remainingMult = AntiHealBlessingEffect.getRemainingHealMultiplier(antiHeal.getAmplifier());
        event.setAmount(event.getAmount() * remainingMult);

        if (entity.level() instanceof ServerLevel sl) {
            long now = sl.getGameTime();
            UUID id = entity.getUUID();
            long nextAllowed = ANTI_HEAL_FX_COOLDOWNS.getOrDefault(id, 0L);
            if (now >= nextAllowed) {
                if (ANTI_HEAL_FX_COOLDOWNS.size() > 512) {
                    ANTI_HEAL_FX_COOLDOWNS.clear();
                }
                ANTI_HEAL_FX_COOLDOWNS.put(id, now + 10L);
                double y = entity.getY() + entity.getBbHeight() * 0.55D;
                double spread = Math.max(0.35D, entity.getBbWidth() * 0.45D);
                sl.sendParticles(ParticleTypes.WITCH, entity.getX(), y, entity.getZ(), 5, spread, 0.35D, spread, 0.02D);
                sl.sendParticles(ModParticles.CRIMSON_RUNE.get(), entity.getX(), y, entity.getZ(), 3, spread, 0.30D, spread, 0.01D);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamageHolyBlessing(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getAmount() <= 0.0F) {
            return;
        }
        MobEffectInstance holy = target.getEffect(ModEffects.HOLY_BLESSING.get());
        if (holy == null) {
            return;
        }
        double mult = HolyBlessingEffect.getDamageMultiplier(holy.getAmplifier());
        event.setAmount((float) (event.getAmount() * mult));

        if (target.level() instanceof ServerLevel sl) {
            long now = sl.getGameTime();
            UUID id = target.getUUID();
            long nextAllowed = HOLY_BLESSING_FX_COOLDOWNS.getOrDefault(id, 0L);
            if (now >= nextAllowed) {
                if (HOLY_BLESSING_FX_COOLDOWNS.size() > 512) {
                    HOLY_BLESSING_FX_COOLDOWNS.clear();
                }
                HOLY_BLESSING_FX_COOLDOWNS.put(id, now + 10L);
                double y = target.getY() + target.getBbHeight() * 0.55D;
                double spread = Math.max(0.4D, target.getBbWidth() * 0.5D);
                sl.sendParticles(ParticleTypes.END_ROD, target.getX(), y, target.getZ(), 4, spread, 0.35D, spread, 0.03D);
                sl.sendParticles(ParticleTypes.WAX_ON, target.getX(), y, target.getZ(), 5, spread, 0.35D, spread, 0.04D);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        UUID entityId = event.getEntity().getUUID();
        ANTI_HEAL_FX_COOLDOWNS.remove(entityId);
        HOLY_BLESSING_FX_COOLDOWNS.remove(entityId);
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        ItemStack brooch = findBrooch(player);
        if (brooch.isEmpty()) {
            return;
        }

        // Cancel death with NO cooldown and consume 1 durability
        event.setCanceled(true);
        player.setHealth(Math.max(8.0F, player.getMaxHealth() * 0.5F));
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));

        brooch.hurtAndBreak(1, player, p -> {});

        if (player.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1.0D, player.getZ(), 1, 0, 0, 0, 0);
            sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    40, 0.8, 1.0, 0.8, 0.12);
            sl.sendParticles(ModParticles.CRIMSON_RUNE.get(),
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    20, 0.7, 0.9, 0.7, 0.05);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE,
                SoundSource.PLAYERS, 1.0F, 0.85F);
    }

    private static ItemStack findBrooch(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof BloodRoseBroochItem) {
            return offhand;
        }
        ItemStack mainhand = player.getMainHandItem();
        if (mainhand.getItem() instanceof BloodRoseBroochItem) {
            return mainhand;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof BloodRoseBroochItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
