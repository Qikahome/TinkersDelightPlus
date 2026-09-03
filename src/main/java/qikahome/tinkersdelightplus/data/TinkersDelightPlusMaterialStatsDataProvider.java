package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.data.material.AbstractMaterialDataProvider;
import slimeknights.tconstruct.library.data.material.AbstractMaterialStatsDataProvider;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

/** 材料属性：sweetskin 为护甲内衬（锁甲/胸甲）与修复包辅料，无头柄数值 */
public class TinkersDelightPlusMaterialStatsDataProvider extends AbstractMaterialStatsDataProvider {

  public TinkersDelightPlusMaterialStatsDataProvider(PackOutput packOutput, AbstractMaterialDataProvider materials) {
    super(packOutput, materials);
  }

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Material Stats";
  }

  @Override
  protected void addMaterialStats() {
    // 护甲内衬：锁甲 / 胸甲（厨锅布局的 maille 槽可用）
    addMaterialStats(MaterialIds.SWEETSKIN, StatlessMaterialStats.MAILLE, StatlessMaterialStats.CUIRASS);
    // 修复包
    addMaterialStats(MaterialIds.SWEETSKIN, StatlessMaterialStats.REPAIR_KIT);
    // 糖心蕨：绑定结（绑定）+ 弓弦（同 vine/string 植物辅料）
    addMaterialStats(MaterialIds.SWEET_SLIME_FERN, StatlessMaterialStats.BINDING, StatlessMaterialStats.BOWSTRING);
  }
}
