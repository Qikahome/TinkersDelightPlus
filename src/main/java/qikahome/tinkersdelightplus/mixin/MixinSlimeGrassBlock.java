package qikahome.tinkersdelightplus.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.level.block.state.BlockState;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeGrassBlock;

/**
 * 原版 {@link SlimeGrassBlock#getStateFromDirt(BlockState, FoliageType)} 只认 TCon 的泥土，
 * 导致原生 foliage 的草方块（含 TCon 原版草）无法蔓延到本模组的甜蜜史莱姆泥土上。
 * 在此统一入口补充：目标是甜蜜史莱姆泥土时返回对应的 <foliage>_sweet_slime_grass 草方块。
 */
@Mixin(SlimeGrassBlock.class)
public class MixinSlimeGrassBlock {

    @Inject(method = "getStateFromDirt", at = @At("RETURN"), cancellable = true, remap = false)
    private static void tinkerdelightplus$getStateFromDirt(BlockState dirtState, FoliageType foliageType,
            CallbackInfoReturnable<BlockState> cir) {
        if (cir.getReturnValue() == null && dirtState.is(ModRegistry.sweetSlimeDirt.get())) {
            cir.setReturnValue(ModRegistry.sweetSlimeGrass.get(foliageType).defaultBlockState());
        }
    }
}
