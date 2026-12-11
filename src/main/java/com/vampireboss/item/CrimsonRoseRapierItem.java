package com.vampireboss.item;

import com.vampireboss.effect.BleedingEffect;
import com.vampireboss.registry.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CrimsonRoseRapierItem extends SwordItem {
    public CrimsonRoseRapierItem(Properties properties) {
        super(Tiers.NETHERITE, 9, -1.8F, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        BleedingEffect.applyStack(target, 1);
        attacker.heal(2.5F);
        if (target.level() instanceof ServerLevel sl) {
            sl.sendParticles(ModParticles.BLOOD_SLASH.get(), target.getX(), target.getY() + 1.0D, target.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            Vec3 look = player.getLookAngle().normalize();
            Vec3 start = player.position();
            Vec3 dash = look.scale(1.85D);
            player.setDeltaMovement(dash.x, Math.max(dash.y * 0.4D, 0.15D), dash.z);
            player.hurtMarked = true;

            AABB slashBox = player.getBoundingBox().expandTowards(look.scale(5.5D)).inflate(1.5D);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, slashBox, e -> e != player && e.isAlive());
            for (LivingEntity target : targets) {
                target.hurt(player.damageSources().playerAttack(player), 12.0F);
                BleedingEffect.applyStack(target, 2);
                player.heal(3.0F);
            }

            for (int i = 0; i < 20; i++) {
                double t = i / 20.0D;
                Vec3 p = start.add(look.scale(t * 5.0D)).add(0, 1.0, 0);
                serverLevel.sendParticles(i % 2 == 0 ? ModParticles.BLOOD_SLASH.get() : ModParticles.ROSE_PETAL.get(),
                        p.x, p.y, p.z, 1, 0.2, 0.2, 0.2, 0.02);
            }

            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 1.2F, 1.35F);
            player.getCooldowns().addCooldown(this, 60);
            stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
