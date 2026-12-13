package qikahome.tinkersdelightplus.data;

import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 本模组材料 id 常量（仿 TCon tools/data/material/MaterialIds） */
public final class MaterialIds {

  private MaterialIds() {}

  /** 甜心皮：皮革浸甜蜜黏液复合而成（参考 TCon slimeskin），用于辅料位（锁甲/弓弦/修复包） */
  public static final MaterialId SWEETSKIN = id("sweetskin");

  /** 糖心蕨：直接以蕨方块为材料（id 与方块同名，经典实现），用于绑定结/弓弦 */
  public static final MaterialId SWEET_SLIME_FERN = id("sweet_slime_fern");

  /**
   * 甜蜜黏液：TCon 黏液套（头盔/胸甲/护腿/靴子）的材料，四件套在浇注盆中用甜蜜黏液浇铸。
   * 提供 tconstruct:slime 统计（耐久/覆层容量）与箭矢头部，渲染沿用黏液材料的灰阶染色管线。
   */
  public static final MaterialId SWEETSLIME = id("sweetslime");

  /**
   * 甜心木：TCon 黏液木（slimewood）的变种，与 greenheart/skyroot/bloodshroom/enderbark 同类——
   * 数值与特性共用 slimewood，变种只负责颜色与材料配方（见渲染信息与 RecipeProvider）
   */
  public static final MaterialVariantId LIGHTCANDY = MaterialVariantId
      .create(slimeknights.tconstruct.tools.data.material.MaterialIds.slimewood, "lightcandy");

  private static MaterialId id(String path) {
    return new MaterialId(MODID, path);
  }
}
