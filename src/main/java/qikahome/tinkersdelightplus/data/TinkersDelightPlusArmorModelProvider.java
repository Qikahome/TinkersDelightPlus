package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.client.data.AbstractArmorModelProvider;

/** 盔甲模型数据生成：cooking_pot 头盔穿上后的纹理层（槽位顺序：maille=0 / potBody=1 / plating=2） */
public class TinkersDelightPlusArmorModelProvider extends AbstractArmorModelProvider {

  public TinkersDelightPlusArmorModelProvider(PackOutput packOutput) {
    super(packOutput);
  }

  @Override
  protected void addModels() {
    // qikas_tconlib:item_model 的注册在 FMLClientSetupEvent，runData（无客户端）无法序列化，
    // 故该模型手写在 src/main/resources/assets/tinkers_delight_plus/tinkering/armor_models/cooking_pot.json
  }

  @Override
  public String getName() {
    return "Tinkers Delight Plus Armor Models";
  }
}
