package qikahome.tinkersdelightplus.fluid;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import qikahome.tinkersdelightplus.ModRegistry;

import java.util.function.Supplier;

/**
 * 甜蜜黏液桶：右键饮用（与桶装药水一样食用时间较长），恢复 15 点饥饿值、0.8 点饱和度，获得半分钟甜蜜 buff。
 * 饱食度已满时退化为普通流体桶放置逻辑。
 */
public class SweetSlimeBucketItem extends BucketItem {

    public SweetSlimeBucketItem(Supplier<? extends Fluid> supplier, Properties builder) {
        super(supplier, builder);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 潜行右键：放置流体（保留桶的原始行为）；普通右键：始终饮用
        if (player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            if (entity instanceof Player player) {
                player.getFoodData().eat(15, 0.8f);
                player.addEffect(new MobEffectInstance(ModRegistry.sweetEffect.get(), 30 * 20));
            } else {
                entity.eat(level, stack);
            }
        }
        return stack.getCount() == 1 ? new ItemStack(Items.BUCKET) : finishAndReturnBucket(stack, entity);
    }

    /** 堆叠桶（一般不会发生）时返还空桶 */
    private static ItemStack finishAndReturnBucket(ItemStack stack, LivingEntity entity) {
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack bucket = new ItemStack(Items.BUCKET);
            if (!player.getInventory().add(bucket)) {
                player.drop(bucket, false);
            }
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }
}
