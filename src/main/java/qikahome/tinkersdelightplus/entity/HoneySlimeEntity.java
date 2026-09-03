package qikahome.tinkersdelightplus.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.library.materials.RandomMaterial;

public class HoneySlimeEntity extends TravelersPotSlimeEntity {

    public HoneySlimeEntity(EntityType<? extends HoneySlimeEntity> type, Level world) {
        super(type, world);
    }

    /** 弹跳粒子：蜂蜜黏液球贴图 */
    @Override
    protected ParticleOptions getParticleType() {
        return ModRegistry.honeySlimeParticle.get();
    }

    /** 中毒免疫：与自身施毒能力对应（同原版蜘蛛免毒的写法） */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    /** 施毒与自杀：原版 Slime.dealDamage 只在攻击真正命中（hurt 返回 true）时调用本方法，创造玩家免伤不会触发 */
    @Override
    public void doEnchantDamageEffects(LivingEntity attacker, Entity target) {
        super.doEnchantDamageEffects(attacker, target);
        if (target instanceof LivingEntity living && this.getRandom().nextDouble() < 0.05
                && living.addEffect(new MobEffectInstance(MobEffects.POISON,
                        this.level().getDifficulty() == Difficulty.HARD ? 360 : 200))) {
            // 与原版蜜蜂一致：简单/普通难度中毒 I 10 秒，困难难度中毒 I 18 秒，蜇人后自杀
            this.kill();
        }
    }

    @Override
    protected RandomMaterial getCuirass() {
        return RandomMaterial.random().tier(0, 2).build();
    }

    @Override
    protected RandomMaterial getMaille() {
        return RandomMaterial.random().tier(0, 2).build();
    }

    @Override
    public InteractionResult interactAt(Player player, Vec3 location, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!itemstack.canPerformAction(ToolActions.SHEARS_HARVEST)) {
            BlockPos fakePos = new BlockPos(0, Integer.MAX_VALUE, 0);
            // 按点击位置推算右击的面，供读取 event.getFace() 的模组参考
            Direction face = Direction.getNearest(location.x, location.y, location.z);
            BlockHitResult fakeHit = new BlockHitResult(location, face, fakePos, false);
            // 先触发 Forge RightClickBlock 事件，让监听该事件的模组也能处理（含自定义接蜜物品）
            PlayerInteractEvent.RightClickBlock event = ForgeHooks.onRightClickBlock(player, hand, fakePos, fakeHit);
            InteractionResult result = event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
            if (!result.consumesAction()) {
                // 事件未消费，走原版蜂巢 use（自动包含其他模组对 BeehiveBlock.use 的 mixin）
                BlockState state = Blocks.BEEHIVE.defaultBlockState()
                        .setValue(BeehiveBlock.HONEY_LEVEL, BeehiveBlock.MAX_HONEY_LEVELS);
                result = state.use(this.level(), player, hand, fakeHit);
            }
            if (result.consumesAction()) {
                // 已是最小尺寸时再被接蜜则直接消失（不走死亡流程，无掉落/经验/死亡动画）
                if (this.getSize() <= 1) {
                    this.discard();
                } else {
                    this.setSize(this.getSize() - 1, true);
                }
                return result;
            }
        }
        return super.interactAt(player, location, hand);
    }
}
