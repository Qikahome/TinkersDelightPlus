package qikahome.tinkersdelightplus.effect;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerEffect;

/** 甜蜜效果：清除并持续免疫饥饿、反胃、缓慢 */
public class SweetEffect extends TinkerEffect {

    public SweetEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF69B4, true);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity living, int amplifier) {
        // 每 tick 移除目标身上的这几个效果，实现"清除 + 持续免疫"
        living.removeEffect(MobEffects.HUNGER);
        living.removeEffect(MobEffects.CONFUSION);
        living.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
    }
}
