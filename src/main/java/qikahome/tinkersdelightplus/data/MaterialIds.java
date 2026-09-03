package qikahome.tinkersdelightplus.data;

import slimeknights.tconstruct.library.materials.definition.MaterialId;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 本模组材料 id 常量（仿 TCon tools/data/material/MaterialIds） */
public final class MaterialIds {

  private MaterialIds() {}

  /** 甜心皮：皮革浸甜蜜黏液复合而成（参考 TCon slimeskin），用于辅料位（锁甲/弓弦/修复包） */
  public static final MaterialId SWEETSKIN = id("sweetskin");

  /** 糖心蕨：直接以蕨方块为材料（id 与方块同名，经典实现），用于绑定结/弓弦 */
  public static final MaterialId SWEET_SLIME_FERN = id("sweet_slime_fern");

  private static MaterialId id(String path) {
    return new MaterialId(MODID, path);
  }
}
