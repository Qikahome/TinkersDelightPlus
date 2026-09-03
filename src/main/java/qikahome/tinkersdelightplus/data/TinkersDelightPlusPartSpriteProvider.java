package qikahome.tinkersdelightplus.data;

import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.tconstruct.library.client.data.material.AbstractPartSpriteProvider;
import slimeknights.tconstruct.tools.stats.PlatingMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

/** 部件纹理模板：pot_body 锅身 3 张纹理，绑定头盔镶板统计，配合 TCon 材料生成染色纹理 */
public class TinkersDelightPlusPartSpriteProvider extends AbstractPartSpriteProvider {

  public TinkersDelightPlusPartSpriteProvider() {
    super(TinkersDelightPlus.MODID);
  }

  @Override
  protected void addAllSpites() {
    addTexture("item/cooking_pot/cooking_pot", PlatingMaterialStats.HELMET.getId());
    addTexture("item/cooking_pot/cooking_pot", StatlessMaterialStats.MAILLE.getType().getId());
  }

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Parts";
  }
}
