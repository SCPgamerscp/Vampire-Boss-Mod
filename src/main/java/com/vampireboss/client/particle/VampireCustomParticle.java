package com.vampireboss.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class VampireCustomParticle extends TextureSheetParticle {
    private final Mode mode;
    private final float baseScale;
    private final float swayPhase;

    public enum Mode {
        ROSE_PETAL,
        BLOOD_SLASH,
        CRIMSON_RUNE,
        BLOOD_ORB
    }

    protected VampireCustomParticle(ClientLevel level, double x, double y, double z,
                                    double xd, double yd, double zd,
                                    SpriteSet sprites, Mode mode) {
        super(level, x, y, z, xd, yd, zd);
        this.mode = mode;
        this.swayPhase = this.random.nextFloat() * 6.283F;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.hasPhysics = false;

        switch (mode) {
            case ROSE_PETAL -> {
                this.lifetime = 36 + this.random.nextInt(24);
                this.baseScale = 0.24F + this.random.nextFloat() * 0.14F;
                this.gravity = 0.035F;
                this.roll = this.random.nextFloat() * 0.5F - 0.25F;
                this.oRoll = this.roll;
            }
            case BLOOD_SLASH -> {
                this.lifetime = 12 + this.random.nextInt(6);
                this.baseScale = 0.42F + this.random.nextFloat() * 0.16F;
                this.gravity = 0.0F;
            }
            case CRIMSON_RUNE -> {
                this.lifetime = 22 + this.random.nextInt(10);
                this.baseScale = 0.34F + this.random.nextFloat() * 0.14F;
                this.gravity = -0.015F;
            }
            case BLOOD_ORB -> {
                this.lifetime = 16 + this.random.nextInt(10);
                this.baseScale = 0.28F + this.random.nextFloat() * 0.12F;
                this.gravity = 0.0F;
            }
            default -> {
                this.lifetime = 20;
                this.baseScale = 0.25F;
            }
        }
        this.quadSize = this.baseScale;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) this.age / (float) Math.max(1, this.lifetime);

        switch (this.mode) {
            case ROSE_PETAL -> {
                // Gentle fluttering drift
                this.xd += Math.cos(this.age * 0.22F + this.swayPhase) * 0.004D;
                this.zd += Math.sin(this.age * 0.22F + this.swayPhase) * 0.004D;
                this.oRoll = this.roll;
                this.roll += (float) Math.sin(this.age * 0.18F + this.swayPhase) * 0.04F;
                this.alpha = progress > 0.7F ? 1.0F - (progress - 0.7F) / 0.3F : 1.0F;
            }
            case BLOOD_SLASH -> {
                this.quadSize = this.baseScale * (1.0F + progress * 0.55F);
                this.alpha = 1.0F - progress * progress;
            }
            case CRIMSON_RUNE -> {
                this.quadSize = this.baseScale * (0.75F + (float) Math.sin(progress * Math.PI) * 0.55F);
                this.alpha = progress > 0.65F ? 1.0F - (progress - 0.65F) / 0.35F : 1.0F;
            }
            case BLOOD_ORB -> {
                this.quadSize = this.baseScale * (1.0F - progress * 0.65F);
                this.alpha = 1.0F - progress;
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0; // Full-bright glowing crimson particles
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final Mode mode;

        public Provider(SpriteSet sprites, Mode mode) {
            this.sprites = sprites;
            this.mode = mode;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new VampireCustomParticle(level, x, y, z, xd, yd, zd, this.sprites, this.mode);
        }
    }
}
