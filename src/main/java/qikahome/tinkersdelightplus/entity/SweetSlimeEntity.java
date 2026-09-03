package qikahome.tinkersdelightplus.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.library.materials.RandomMaterial;

public class SweetSlimeEntity extends TravelersPotSlimeEntity {

    public SweetSlimeEntity(EntityType<? extends SweetSlimeEntity> type, Level world) {
        super(type, world);
    }

    /** 弹跳粒子：碎裂的甜蜜黏液球 */
    @Override
    protected ParticleOptions getParticleType() {
        return ModRegistry.sweetSlimeParticle.get();
    }

    /** 免疫所有负面效果，参考原版 Spider 对中毒免疫的覆写写法 */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect().getCategory() != MobEffectCategory.HARMFUL && super.canBeAffected(effect);
    }

    @Override
    protected RandomMaterial getCuirass() {
        return RandomMaterial.random().tier(0, 2).build();
    }

    @Override
    protected RandomMaterial getMaille() {
        return RandomMaterial.random().tier(0, 2).build();
    }
}
