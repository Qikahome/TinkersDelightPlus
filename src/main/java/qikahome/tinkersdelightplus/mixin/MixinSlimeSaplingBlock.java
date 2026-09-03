package qikahome.tinkersdelightplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.block.SlimeSaplingBlock;
import slimeknights.tconstruct.world.block.SlimeTallGrassBlock;

@Mixin({SlimeSaplingBlock.class,SlimeTallGrassBlock.class})
public class MixinSlimeSaplingBlock {
    @Inject(method = "mayPlaceOn", at = @At("RETURN"), cancellable = true)
    private void tinkerdelightplus$mayPlaceOn(BlockState state, BlockGetter worldIn, BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {
        // 原版硬编码只认 TCon 自身方块，这里补充标签判断，允许种在本模组 sweet 系土壤/草地/菌丝上
        // SLIMY_SOIL 已涵盖 SLIMY_GRASS 和 SLIMY_NYLIUM 的全部内容，只查它即可
        if (!cir.getReturnValue()) {
            cir.setReturnValue(state.is(TinkerTags.Blocks.SLIMY_SOIL));
        }
    }
}
