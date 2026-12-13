package qikahome.tinkersdelightplus;

import net.minecraftforge.common.ForgeConfigSpec;

/** 本模组的配置（目前只有 JEI 相关的一项）。 */
public final class TDPConfig {
  public static final ForgeConfigSpec SPEC;
  public static final ForgeConfigSpec.BooleanValue JEI_VALIDATE_TOOLS;

  static {
    ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
    builder.comment(
        "让 JEI 把无法通过 TCon 校验（ToolStack#tryValidate，含槽位为负）的工具视为非法 ingredient。",
        "开启后，这类工具在 JEI 的槽位里会渲染成空白（而不是一个实际做不出来的结果）。",
        "关掉可恢复 JEI 的原生行为。");
    JEI_VALIDATE_TOOLS = builder.define("jei_validate_tool_ingredients", true);
    SPEC = builder.build();
  }

  /**
   * 配置可能早于读取时机（JEI 在客户端构建物品列表时会调用校验），此时退回默认值 true。
   */
  public static boolean isJeiToolValidationEnabled() {
    try {
      return JEI_VALIDATE_TOOLS.get();
    } catch (IllegalStateException e) {
      return true;
    }
  }

  private TDPConfig() {}
}
