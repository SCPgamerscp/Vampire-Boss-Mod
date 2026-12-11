package com.vampireboss.client;

import com.vampireboss.VampireBossMod;
import com.vampireboss.entity.VampireBossEntity;
import com.vampireboss.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = VampireBossMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class BossMusicHandler {
    private static final double MUSIC_RANGE = 96.0;
    private static BossMusicSoundInstance currentMusic = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (currentMusic != null) {
                mc.getSoundManager().stop(currentMusic);
                currentMusic = null;
            }
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        List<VampireBossEntity> bosses = mc.level.getEntitiesOfClass(
                VampireBossEntity.class,
                mc.player.getBoundingBox().inflate(MUSIC_RANGE),
                e -> e.isAlive() && !e.isRemoved() && e.getHealth() > 0.0F
        );

        boolean bossAliveNearby = !bosses.isEmpty();

        if (bossAliveNearby) {
            mc.getMusicManager().stopPlaying();
            if (currentMusic == null || currentMusic.isStopped() || !mc.getSoundManager().isActive(currentMusic)) {
                currentMusic = new BossMusicSoundInstance(ModSounds.ROSETTA_BOSS_BGM.get());
                mc.getSoundManager().play(currentMusic);
            } else {
                currentMusic.setBossActive(true);
            }
        } else if (currentMusic != null) {
            currentMusic.setBossActive(false);
            if (currentMusic.isStopped()) {
                currentMusic = null;
            }
        }
    }
}
