package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.data.material.AbstractMaterialDataProvider;
import slimeknights.tconstruct.library.data.material.AbstractMaterialTraitDataProvider;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.tools.stats.SlimeStats;

/** 材料特性：sweetskin 与糖心蕨共用 sweet_hearted（糖心特性，见 TinkersDelightPlusModifierProvider） */
public class TinkersDelightPlusMaterialTraitsDataProvider extends AbstractMaterialTraitDataProvider {

  /** TCon 大地黏液的黏液套特性：覆层生长 + 覆层（由模块数据生成，只能按 id 引用） */
  private static final ModifierId OVERGROWTH = new ModifierId("tconstruct", "overgrowth");
  private static final ModifierId OVERSLIME = new ModifierId("tconstruct", "overslime");

  public TinkersDelightPlusMaterialTraitsDataProvider(PackOutput packOutput, AbstractMaterialDataProvider materials) {
    super(packOutput, materials);
  }

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Material Traits";
  }

  @Override
  protected void addMaterialTraits() {
    // 糖心蕨/甜心皮共用糖心特性：近战/弓对 debuffing tag 内怪物 +5%/级，受该类怪物攻击时护甲 -5%/级
    addDefaultTraits(MaterialIds.SWEET_SLIME_FERN, TinkersDelightPlusModifierProvider.SWEET_HEARTED);
    addDefaultTraits(MaterialIds.SWEETSKIN, TinkersDelightPlusModifierProvider.SWEET_HEARTED);
    // 甜蜜黏液：黏液套统计上挂 TCon 覆层生长/覆层（同大地黏液），再额外给糖心作为本模组特色
    addTraits(MaterialIds.SWEETSLIME, SlimeStats.ID, OVERGROWTH, OVERSLIME,
        TinkersDelightPlusModifierProvider.SWEET_HEARTED);
  }
}
