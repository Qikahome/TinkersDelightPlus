package qikahome.tinkersdelightplus.data;

import slimeknights.tconstruct.library.client.data.material.AbstractMaterialSpriteProvider;
import slimeknights.tconstruct.library.client.data.spritetransformer.GreyToColorMapping;

import static slimeknights.tconstruct.tools.data.sprite.TinkerPartSpriteProvider.WOOD;

/**
 * 材料染色调色板：甜心木（TCon 黏液木变种）。
 * 调色板按亮度取自甜心木自己的木材贴图——暗端取原木树皮（log.png）的深品红，亮端取木板（planks.png）的亮粉，
 * 中间按亮度线性插值，形状对齐 TCon 黏液木变种（greenheart 等）的 7 段灰阶调色板。
 */
public class TinkersDelightPlusMaterialSpriteProvider extends AbstractMaterialSpriteProvider {

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Material Sprites";
  }

  @Override
  protected void addAllMaterials() {
    // 支持与 slimewood 相同的部件（头/柄/绑定结/修复包/四肢/握把/盾芯/木杖/箭杆）
    buildMaterial(MaterialIds.LIGHTCANDY)
        .variant()
        .meleeHarvest().ranged().shieldCore().statType(WOOD).arrowShaft()
        .fallbacks("slime_wood", "wood", "stick", "primitive")
        .colorMapper(GreyToColorMapping.builderFromBlack()
            .addARGB(63, 0xFF92193F)   // 原木树皮暗部 (146,25,63)
            .addARGB(102, 0xFFA82B5C)
            .addARGB(140, 0xFFBE3C78)
            .addARGB(178, 0xFFD34D94)
            .addARGB(216, 0xFFE95EB0)
            .addARGB(234, 0xFFF366BD)
            .addARGB(255, 0xFFFF70CD)  // 木板亮部 (255,112,205)
            .build());

    // 甜蜜黏液：只服务黏液套（头盔/胸甲/护腿/靴子 + 修复包），
    // 调色板对齐 TCon 黏液材料的 9 段灰阶（216 段即主色 #F27FA5，与甜心皮一致）
    buildMaterial(MaterialIds.SWEETSLIME)
        .slime()
        .colorMapper(GreyToColorMapping.builderFromBlack()
            .addARGB(63, 0xFF4A1C2C)
            .addARGB(102, 0xFF6E2A43)
            .addARGB(127, 0xFF853453)
            .addARGB(140, 0xFF9A3D60)
            .addARGB(178, 0xFFB85178)
            .addARGB(193, 0xFFC75F89)
            .addARGB(216, 0xFFF27FA5)   // 主色
            .addARGB(255, 0xFFFFC0D6)
            .build());
  }
}
