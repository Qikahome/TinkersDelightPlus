package qikahome.tinkersdelightplus.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.world.entity.TerracubeEntity;

/** 棉花糖方块：方块形史莱姆，行为同 TCon 粘土怪（岩浆怪式跳跃/无摔伤/原版头盔） */
public class CottonCandyCubeEntity extends TerracubeEntity {
    public CottonCandyCubeEntity(EntityType<? extends CottonCandyCubeEntity> type, Level world) {
        super(type, world);
    }

    /** 免疫 debuff：同甜蜜史莱姆，拒绝所有负面效果（效果在写入前被拒） */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect().getCategory() != MobEffectCategory.HARMFUL && super.canBeAffected(effect);
    }

    /** 攻击命中后给目标施加缓降：同蜂蜜史莱姆施毒模式，本方法只在伤害真正命中（hurt 返回 true）时被调用 */
    @Override
    public void doEnchantDamageEffects(LivingEntity attacker, Entity target) {
        super.doEnchantDamageEffects(attacker, target);
        if (target instanceof LivingEntity living) {
            // 缓降等级无实际意义（原版只判断是否拥有效果），给 5 秒缓降 I
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        }
    }

    @Override
    protected ParticleOptions getParticleType() {
        return ModRegistry.cottonCandyParticle.get();
    }
}
