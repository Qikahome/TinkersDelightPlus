package qikahome.tinkersdelightplus.effect;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerEffect;

/** 甜蜜之愈：瞬发效果（同瞬间治疗/瞬间伤害），施加时立即按层数抵消负面效果后消失，不驻留、无每 tick 开销 */
public class SweetCureEffect extends TinkerEffect {
    public SweetCureEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFAED63C, true);
    }

    /** 标记为瞬发：由食物物品的 finishUsingItem 主动触发一次（原版食物进食只 addEffect，不会自动走瞬发逻辑） */
    @Override
    public boolean isInstantenous() {
        return true;
    }

    /** 每 1 层（amplifier+1）移除 1 个负面效果；移除目标从实体当前所有 harmful 效果里按其层数加权随机的其中一个 */
    @Override
    public void applyInstantenousEffect(Entity source, Entity indirectSource, LivingEntity living, int amplifier, double health) {
        int layers = amplifier + 1; // 甜蜜之愈自身层数：每层抵消 1 层负面效果
        for (int i = 0; i < layers; i++) {
            MobEffectInstance target = pickWeightedHarmful(living);
            if (target == null) {
                break; // 实体身上已无负面效果
            }
            reduceOneLayer(living, target);
        }
    }

    /** 抵消目标效果的一层：降 1 级 amplifier；已是 1 级（amplifier 0）则整体移除 */
    private void reduceOneLayer(LivingEntity living, MobEffectInstance instance) {
        int newAmplifier = instance.getAmplifier() - 1;
        if (newAmplifier >= 0) {
            living.forceAddEffect(new MobEffectInstance(instance.getEffect(), instance.getDuration(),
                    newAmplifier, instance.isAmbient(), instance.isVisible(), instance.showIcon()), null);
        } else {
            living.removeEffect(instance.getEffect());
        }
    }

    /** 从实体所有 harmful 效果中按自身层数（amplifier+1）加权随机挑一个；无负面效果返回 null */
    private MobEffectInstance pickWeightedHarmful(LivingEntity living) {
        java.util.List<MobEffectInstance> harmful = new java.util.ArrayList<>();
        int total = 0;
        for (MobEffectInstance instance : living.getActiveEffectsMap().values()) {
            if (instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(instance);
                total += instance.getAmplifier() + 1;
            }
        }
        if (harmful.isEmpty()) {
            return null;
        }
        int roll = living.getRandom().nextInt(total);
        int acc = 0;
        for (MobEffectInstance instance : harmful) {
            acc += instance.getAmplifier() + 1;
            if (roll < acc) {
                return instance;
            }
        }
        return harmful.get(harmful.size() - 1); // 兜底（浮点误差不可能，仅为编译/逻辑安全）
    }
}