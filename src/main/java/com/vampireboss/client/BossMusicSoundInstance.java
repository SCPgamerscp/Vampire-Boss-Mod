package com.vampireboss.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class BossMusicSoundInstance extends AbstractTickableSoundInstance {
    private static final float TARGET_VOLUME = 0.85F;
    private static final float FADE_IN_STEP = 0.04F;
    private static final float FADE_OUT_STEP = 0.03F;

    private boolean bossActive = true;

    public BossMusicSoundInstance(SoundEvent soundEvent) {
        super(soundEvent, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.02F;
        this.pitch = 1.0F;
        this.attenuation = Attenuation.NONE;
        this.relative = true;
    }

    public void setBossActive(boolean active) {
        this.bossActive = active;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.bossActive) {
            if (this.volume < TARGET_VOLUME) {
                this.volume = Math.min(TARGET_VOLUME, this.volume + FADE_IN_STEP);
            }
        } else {
            this.volume -= FADE_OUT_STEP;
            if (this.volume <= 0.0F) {
                this.volume = 0.0F;
                this.stop();
            }
        }
    }
}
