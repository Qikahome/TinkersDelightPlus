package qikahome.tinkersdelightplus.item;

import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 瞬发食物：进食时对食用者执行一次传入的消费逻辑（用于瞬间治疗/抵消 debuff 等瞬发效果，不驻留、无每 tick 开销） */
public class InstantenousFoodItem extends Item {
    private final Consumer<LivingEntity> effect;

    public InstantenousFoodItem(Properties props, Consumer<LivingEntity> effect) {
        super(props);
        this.effect = effect;
    }

    /** 原版食物进食走 addEatEffect 只 addEffect，不触发瞬发，故在完成进食后于服务端手动执行一次 */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        ItemStack result = super.finishUsingItem(stack, level, living);
        if (!level.isClientSide) {
            this.effect.accept(living);
        }
        return result;
    }
}