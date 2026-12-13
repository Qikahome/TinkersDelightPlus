package qikahome.tinkersdelightplus.mixin;

import mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import qikahome.tinkersdelightplus.TDPConfig;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 让 JEI 把"校验不通过的工具"当作非法 ingredient。
 * <p>
 * JEI 判定 ingredient 是否有效时会调用 {@code IIngredientHelper#isValidIngredient}（ItemStack 版本就是
 * {@code !stack.isEmpty()}），而 {@code  DisplayIngredientAcceptor#addIngredients} →
 * {@code TypedIngredient#createAndFilterInvalidListForDisplay} 会把"无效"的条目**保留成长度不变的空白位**。
 * 所以这里额外跑一次 TCon 的 {@code ToolStack#tryValidate()}（其中已包含"空闲槽位为负"的检查），
 * 校验不过就让它变成空白位——既覆盖换部件页/工具制造页里那些做不出来的候选结果，
 * 也覆盖玫瑰金那种槽位为负的情况。
 */
@Mixin(value = ItemStackHelper.class, remap = false)
public abstract class MixinItemStackHelper {
  /** 单次缓存上限，超过就整体清空（避免长时间游戏后无限增长）。 */
  @Unique
  private static final int TDP$CACHE_LIMIT = 4096;

  /** 校验结果缓存：JEI 会高频调用 isValidIngredient，不缓存的话每次都要复制 NBT 并遍历所有 modifier。 */
  @Unique
  private static Map<ItemStack, Boolean> tdp$validateCache;

  @Unique
  private static Map<ItemStack, Boolean> tdp$cache() {
    Map<ItemStack, Boolean> cache = tdp$validateCache;
    if (cache == null) {
      cache = new ConcurrentHashMap<>();
      tdp$validateCache = cache;
    }
    return cache;
  }

  @Inject(method = "isValidIngredient(Lnet/minecraft/world/item/ItemStack;)Z",
      at = @At("RETURN"), cancellable = true, require = 0)
  private void tinkersdelightplus$validateToolIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
    // JEI 已经认定无效的直接放过；总开关关掉时完全不参与
    if (!cir.getReturnValueZ() || !TDPConfig.isJeiToolValidationEnabled()) {
      return;
    }
    // 没 NBT 的是"还没成型的工具"（无材料、无强化），必然合法；
    // 同时避免 ToolStack.from 往 stack 上写空 tag（那是它对无 NBT 工具的副作用）
    if (stack.getTag() == null || !(stack.getItem() instanceof IModifiable)) {
      return;
    }

    Map<ItemStack, Boolean> cache = tdp$cache();
    Boolean valid = cache.get(stack);
    if (valid == null) {
      if (cache.size() >= TDP$CACHE_LIMIT) {
        cache.clear();
      }
      try {
        valid = ToolStack.from(stack).tryValidate() == null;
      } catch (RuntimeException e) {
        // 校验本身出问题时放行，避免因为一次异常把工具从 JEI 里整个抹掉
        valid = true;
      }
      cache.put(stack, valid);
    }
    if (!valid) {
      cir.setReturnValue(false);
    }
  }
}
