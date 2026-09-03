package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ArmorItem;
import slimeknights.tconstruct.library.data.tinkering.AbstractToolDefinitionDataProvider;
import slimeknights.tconstruct.library.materials.RandomMaterial;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.definition.module.build.ToolSlotsModule;
import slimeknights.tconstruct.library.tools.definition.module.build.ToolTraitsModule;
import slimeknights.tconstruct.library.tools.definition.module.display.MaterialToolNameModule;
import slimeknights.tconstruct.library.tools.definition.module.material.DefaultMaterialsModule;
import slimeknights.tconstruct.library.tools.definition.module.material.PartStatsModule;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.data.ModifierIds;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;

import static qikahome.tinkersdelightplus.data.TinkersDelightPlusModifierProvider.*;;

/** 匠魂工具/盔甲定义数据生成：工匠厨锅头盔（cooking_pot_head），结构参考 TCon plate 盔甲 */
public class TinkersDelightPlusToolDefinitionDataProvider extends AbstractToolDefinitionDataProvider {

  public TinkersDelightPlusToolDefinitionDataProvider(PackOutput packOutput) {
    super(packOutput, TinkersDelightPlus.MODID);
  }

  @Override
  protected void addToolDefinitions() {
    // 工匠厨锅头盔：镶板 + 锁子甲两个部件槽，默认材料 1~2 阶随机，升级 2 槽 / 防御 3 槽
    defineArmor(ModRegistry.COOKING_POT)
        .modules(slots -> PartStatsModule.armor(slots)
            .part(TinkerToolParts.maille, 1)
            .part(ModRegistry.potBody, 1)
            .part(TinkerToolParts.plating.getSupplier(ArmorItem.Type.HELMET), 1))
        .module(DefaultMaterialsModule.builder()
            .material(RandomMaterial.random().tier(0, 2).build())
            .material(RandomMaterial.random().tier(0, 2).build())
            .material(RandomMaterial.random().tier(0, 2).build()).build())
        .module(ToolSlotsModule.builder()
            .slots(SlotType.UPGRADE, 1)
            .slots(SlotType.DEFENSE, 2)
            .slots(SlotType.ABILITY, 1).build())
        .module(ToolTraitsModule.builder()
            .trait(COOKING_POT).trait(ModifierIds.fiery).build())
        .module(MaterialToolNameModule.REPAIRABLE);
  }

  @Override
  public String getName() {
    return "Tinkers Delight Plus Tool Definitions";
  }
}
