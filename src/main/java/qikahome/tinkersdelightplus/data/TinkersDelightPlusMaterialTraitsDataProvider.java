package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.data.material.AbstractMaterialDataProvider;
import slimeknights.tconstruct.library.data.material.AbstractMaterialTraitDataProvider;

/** 材料特性：sweetskin 与糖心蕨共用 sweet_hearted（糖心特性，见 TinkersDelightPlusModifierProvider） */
public class TinkersDelightPlusMaterialTraitsDataProvider extends AbstractMaterialTraitDataProvider {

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
  }
}
