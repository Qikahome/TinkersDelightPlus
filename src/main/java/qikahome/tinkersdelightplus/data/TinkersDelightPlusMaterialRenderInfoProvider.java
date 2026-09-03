package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import slimeknights.tconstruct.library.client.data.material.AbstractMaterialRenderInfoProvider;

/** 材料渲染信息（客户端资源）：sweetskin 甜蜜粉染色 + cloth 基础纹理（同 slimeskin 的 cloth fallback） */
public class TinkersDelightPlusMaterialRenderInfoProvider extends AbstractMaterialRenderInfoProvider {

  public TinkersDelightPlusMaterialRenderInfoProvider(PackOutput packOutput) {
    super(packOutput);
  }

  @Override
  public String getName() {
    return "Tinkers' Delight Plus Material Render Info";
  }

  @Override
  protected void addMaterialRenderInfo() {
    // 甜蜜粉 (242,127,165)，与 sweet_cake 主色一致；无专属渐变贴图时按 cloth 基础模板染色
    buildRenderInfo(MaterialIds.SWEETSKIN).color(0xF27FA5).fallbacks("cloth");
    // 糖心蕨：品红粉染色 + 植物 vine 基础模板（同官方 vine 植物材料）
    buildRenderInfo(MaterialIds.SWEET_SLIME_FERN).color(0xF27FA5).fallbacks("vine");
  }
}
