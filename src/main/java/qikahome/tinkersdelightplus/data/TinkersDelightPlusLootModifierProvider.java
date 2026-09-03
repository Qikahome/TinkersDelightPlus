package qikahome.tinkersdelightplus.data;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import qikahome.tinkersdelightplus.loot.SlimeCakeSlicingModifier;
import vectorwing.farmersdelight.common.tag.ModTags;

/** 生成全局战利品修饰符：用刀破坏 TCon 黏液蛋糕 → 掉 TinkersDelight 蛋糕片（data/<ns>/loot_modifiers/ + global_loot_modifiers.json） */
public class TinkersDelightPlusLootModifierProvider extends GlobalLootModifierProvider {

  public TinkersDelightPlusLootModifierProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
    super(output, TinkersDelightPlus.MODID);
  }

  @Override
  protected void start() {
    LootItemCondition[] conditions = new LootItemCondition[] {
        MatchTool.toolMatches(ItemPredicate.Builder.item().of(ModTags.Items.KNIVES)).build()
    };
    add("slime_cake_slicing", new SlimeCakeSlicingModifier(conditions));
  }
}
