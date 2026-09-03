package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import qikahome.tconlib.placeabletool.PlacingModule;
import qikahome.tinkersdelightplus.modifier.CookingPotModifierModule;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;
import slimeknights.tconstruct.library.data.tinkering.AbstractModifierProvider;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.modules.armor.ProtectionModule;
import slimeknights.tconstruct.library.modifiers.modules.combat.ConditionalMeleeDamageModule;
import slimeknights.tconstruct.library.modifiers.modules.combat.ConditionalPowerModule;
import slimeknights.tconstruct.library.modifiers.util.ModifierLevelDisplay;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 模块数据生成：tinkers_delight_plus:cooking_pot 放置为烹饪锅 */
public class TinkersDelightPlusModifierProvider extends AbstractModifierProvider {

  public TinkersDelightPlusModifierProvider(PackOutput packOutput) {
    super(packOutput);
  }

  public static final ModifierId COOKING_POT = new ModifierId(MODID, "cooking_pot");
  public static final ModifierId SWEET_HEARTED = new ModifierId(MODID, "sweet_hearted");

  @Override
  protected void addModifiers() {
    buildModifier(COOKING_POT)
        .levelDisplay(ModifierLevelDisplay.NO_LEVELS)
        .addModules(CookingPotModifierModule.INSTANCE, new PlacingModule(false, false));
    var debuffing = LivingEntityPredicate.tag(TinkersDelightPlusEntityTypeTagProvider.DEBUFFING);
    buildModifier(SWEET_HEARTED)
        .levelDisplay(ModifierLevelDisplay.NO_LEVELS)
        .addModules(
            ProtectionModule.builder().attacker(debuffing).eachLevel(0.05f),
            ConditionalMeleeDamageModule.builder().target(debuffing).percent().eachLevel(0.05f),
            ConditionalPowerModule.builder().target(debuffing).percent().eachLevel(0.05f));
  }

  @Override
  public String getName() {
    return "Tinkers Delight Plus Modifiers";
  }
}
