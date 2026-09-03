package qikahome.tinkersdelightplus.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** 蜂蜜史莱姆弹跳粒子：使用蜂蜜黏液球贴图（单帧 sprite，缓落） */
public class HoneySlimeParticle extends TextureSheetParticle {
    protected HoneySlimeParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.setSize(0.2F, 0.2F);
        this.lifetime = 10 + this.random.nextInt(6);
        this.gravity = 0.1F;
        this.setSprite(sprites.get(this.random));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleEngine.SpriteParticleRegistration<SimpleParticleType> {
        @Override
        public ParticleProvider<SimpleParticleType> create(SpriteSet sprites) {
            return (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new HoneySlimeParticle(level, x, y, z, sprites);
        }
    }
}
