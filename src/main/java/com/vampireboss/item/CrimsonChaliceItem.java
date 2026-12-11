package com.vampireboss.item;

import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.registry.ModEntities;
import com.vampireboss.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class CrimsonChaliceItem extends Item {
    public CrimsonChaliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            BlockPos pos = context.getClickedPos().above();
            VampireBossEntity boss = ModEntities.VAMPIRE_BOSS.get().create(serverLevel);
            if (boss != null) {
                boss.moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        level.random.nextFloat() * 360.0F, 0.0F);
                serverLevel.addFreshEntity(boss);

                for (int i = 0; i < 48; i++) {
                    double angle = (Math.PI * 2.0D * i) / 48.0D;
                    double r = 1.8D + (i % 3) * 0.45D;
                    serverLevel.sendParticles(i % 2 == 0 ? ModParticles.ROSE_PETAL.get() : ModParticles.CRIMSON_RUNE.get(),
                            pos.getX() + 0.5D + Math.cos(angle) * r,
                            pos.getY() + 0.4D + (i % 10) * 0.25D,
                            pos.getZ() + 0.5D + Math.sin(angle) * r,
                            1, 0.1, 0.1, 0.1, 0.02);
                }

                level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.15F);
                if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
