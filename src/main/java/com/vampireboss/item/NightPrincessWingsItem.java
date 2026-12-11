package com.vampireboss.item;

import com.vampireboss.VampireBossMod;
import com.vampireboss.client.renderer.NightPrincessWingsRenderer;
import com.vampireboss.registry.ModParticles;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class NightPrincessWingsItem extends ArmorItem implements GeoItem {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.night_princess_wings.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.night_princess_wings.walk");
    private static final RawAnimation ANIM_FLY = RawAnimation.begin().thenLoop("animation.night_princess_wings.fly");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public static final ArmorMaterial MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(Type type) {
            return 1024;
        }

        @Override
        public int getDefenseForType(Type type) {
            return 20;
        }

        @Override
        public int getEnchantmentValue() {
            return 20;
        }

        @Override
        public net.minecraft.sounds.SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_ELYTRA;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.NETHERITE_INGOT);
        }

        @Override
        public String getName() {
            return VampireBossMod.MOD_ID + ":night_princess";
        }

        @Override
        public float getToughness() {
            return 2.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.1F;
        }
    };

    public NightPrincessWingsItem(Properties properties) {
        super(MATERIAL, Type.CHESTPLATE, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (this.renderer == null) {
                    this.renderer = new NightPrincessWingsRenderer();
                }
                this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "wing_controller", 4, state -> {
            Entity entity = state.getData(DataTickets.ENTITY);
            if (entity instanceof LivingEntity living) {
                if (living.isFallFlying() || (!living.onGround() && living.getDeltaMovement().y > -0.15D)) {
                    return state.setAndContinue(ANIM_FLY);
                }
                if (living.getDeltaMovement().horizontalDistanceSqr() > 0.004D) {
                    return state.setAndContinue(ANIM_WALK);
                }
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
        return true;
    }

    @Override
    public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
        Level level = entity.level();
        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            if (flightTicks % 2 == 0) {
                sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                        entity.getX(), entity.getY() + 0.6D, entity.getZ(),
                        2, 0.35, 0.25, 0.35, 0.02);
            }
            if (level.isNight() && entity.isFallFlying() && flightTicks % 5 == 0) {
                Vec3 look = entity.getLookAngle().normalize();
                Vec3 vel = entity.getDeltaMovement();
                if (vel.lengthSqr() < 2.2D) {
                    entity.setDeltaMovement(vel.add(look.scale(0.06D)));
                    entity.hurtMarked = true;
                }
            }
        }
        return true;
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide()) {
            boolean isDarkOrNight = level.isNight() || level.getMaxLocalRawBrightness(player.blockPosition()) <= 7;
            if (isDarkOrNight && player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false, false));
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isFallFlying()) {
            if (!level.isClientSide() && level instanceof ServerLevel sl) {
                Vec3 look = player.getLookAngle().normalize();
                player.setDeltaMovement(look.x * 1.15D, Math.max(0.85D, look.y * 1.05D + 0.45D), look.z * 1.15D);
                player.hurtMarked = true;
                player.fallDistance = 0.0F;
                sl.sendParticles(ModParticles.ROSE_PETAL.get(),
                        player.getX(), player.getY() + 0.8D, player.getZ(),
                        20, 0.6, 0.4, 0.6, 0.06);
                level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP,
                        SoundSource.PLAYERS, 1.2F, 0.9F);
                player.getCooldowns().addCooldown(this, 30);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.vampireboss.night_princess_wings.1"));
        tooltip.add(Component.translatable("tooltip.vampireboss.night_princess_wings.2"));
        tooltip.add(Component.translatable("tooltip.vampireboss.night_princess_wings.3"));
    }
}
