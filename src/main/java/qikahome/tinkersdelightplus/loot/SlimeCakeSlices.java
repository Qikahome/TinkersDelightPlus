package qikahome.tinkersdelightplus.loot;

import java.util.HashMap;
import java.util.Map;

import com.cxxxxxlt.tinkers_delight.Register.ModItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.world.block.FoliageType;

/**
 * 可被刀切的蛋糕 → 蛋糕片 的映射（延迟初始化，运行时注册就绪后访问）。
 * TCon 5 种黏液蛋糕（blood 无对应片）→ TinkersDelight（匠魂乐事）的片；我们自己的甜心蛋糕 → 我们自己的片。
 */
public class SlimeCakeSlices {

  private static Map<Block, Item> MAPPINGS;

  private static Map<Block, Item> map() {
    if (MAPPINGS == null) {
      Map<Block, Item> result = new HashMap<>();
      result.put(TinkerGadgets.cake.get(FoliageType.BLOOD), ModRegistry.bloodCakeSlice.get());
      result.put(TinkerGadgets.cake.get(FoliageType.EARTH), ModItems.SLICE_OF_EARTH_CAKE.get());
      result.put(TinkerGadgets.cake.get(FoliageType.SKY),   ModItems.SLICE_OF_SKY_CAKE.get());
      result.put(TinkerGadgets.cake.get(FoliageType.ENDER), ModItems.SLICE_OF_ENDER_CAKE.get());
      result.put(TinkerGadgets.cake.get(FoliageType.ICHOR), ModItems.SLICE_OF_ICHOR_CAKE.get());
      result.put(TinkerGadgets.magmaCake.get(),             ModItems.SLICE_OF_MAGMA_CAKE.get());
      result.put(ModRegistry.sweetCake.get(),                  ModRegistry.sweetCakeSlice.get());
      MAPPINGS = result;
    }
    return MAPPINGS;
  }

  /** 返回该蛋糕对应的蛋糕片；不在映射里的蛋糕返回 null */
  public static Item getSlice(Block block) {
    return map().get(block);
  }
}
