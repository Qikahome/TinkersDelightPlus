package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.data.material.AbstractMaterialDataProvider;

/** 材料定义：sweetskin 甜心皮（皮革浸甜蜜黏液复合而来，参考 TCon slimeskin） */
public class TinkersDelightPlusMaterialDataProvider extends AbstractMaterialDataProvider {

  public TinkersDelightPlusMaterialDataProvider(PackOutput packOutput) {
    super(packOutput);
  }

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Materials";
  }

  @Override
  protected void addMaterials() {
    // tier 2、绑定类排序、不可直接制作（只能由皮革+甜蜜黏液复合获得，同 slimeskin）
    addMaterial(MaterialIds.SWEETSKIN, 2, ORDER_BINDING, false);
    // tier 1、绑定类排序、可直接制作（蕨方块即材料物品）
    addMaterial(MaterialIds.SWEET_SLIME_FERN, 1, ORDER_BINDING, true);
    // tier 2、与 TCon 大地/碧空黏液同排序（ORDER_REPAIR=25）、可直接制作（浇铸甜蜜黏液获得）
    addMaterial(MaterialIds.SWEETSLIME, 2, ORDER_REPAIR, true);
  }
}
