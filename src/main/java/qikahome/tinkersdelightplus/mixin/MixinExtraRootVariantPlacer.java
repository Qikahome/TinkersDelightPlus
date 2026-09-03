package qikahome.tinkersdelightplus.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.world.worldgen.trees.ExtraRootVariantPlacer;

import java.util.function.BiConsumer;

/**
 * 末影树(ExtraRootVariantPlacer)根生成到我们甜蜜系方块上时，模仿 TCon 黏液根变体替换：
 * 命中 sweet_congealed_slime 或 sweet_slime_roots → 原位替换为 sweet_slime_roots（甜蜜黏液根），
 * 而不是走默认链路被换成普通 enderbark_roots。
 */
@Mixin(ExtraRootVariantPlacer.class)
public abstract class MixinExtraRootVariantPlacer {

  @Inject(method = "placeRoot", at = @At("HEAD"), cancellable = true)
  private void tinkerdelightplus$placeRoot(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> placer, RandomSource random, BlockPos pos, TreeConfiguration config, CallbackInfo ci) {
    if (level.isStateAtPosition(pos, state -> state.is(ModRegistry.sweetCongealedSlime.get()) || state.is(ModRegistry.sweetSlimeRoots.get()))) {
      placer.accept(pos, ModRegistry.sweetSlimeRoots.get().defaultBlockState());
      ci.cancel();
    }
  }
}
