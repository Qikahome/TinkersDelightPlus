package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import slimeknights.tconstruct.library.client.data.material.AbstractMaterialRenderInfoProvider;
import slimeknights.tconstruct.library.client.data.material.AbstractMaterialSpriteProvider;

/**
 * 材料渲染信息（客户端资源）：sweetskin 甜蜜粉染色 + cloth 基础纹理（同 slimeskin 的 cloth fallback）；
 * 甜心木的染色/调色板来自 {@link TinkersDelightPlusMaterialSpriteProvider}（由构造参数注入，自动带出 color/fallbacks/generator）
 */
public class TinkersDelightPlusMaterialRenderInfoProvider extends AbstractMaterialRenderInfoProvider {

  public TinkersDelightPlusMaterialRenderInfoProvider(PackOutput packOutput, AbstractMaterialSpriteProvider spriteProvider,
      ExistingFileHelper existingFileHelper) {
    super(packOutput, spriteProvider, existingFileHelper);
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
    // 甜心木：黏液木变种，颜色/fallbacks/调色板由 sprite provider 提供（见 TinkersDelightPlusMaterialSpriteProvider）
    buildRenderInfo(MaterialIds.LIGHTCANDY);
    // 甜蜜黏液：颜色/调色板/supported_stats 全部由 sprite provider 提供
    buildRenderInfo(MaterialIds.SWEETSLIME);
  }
}
