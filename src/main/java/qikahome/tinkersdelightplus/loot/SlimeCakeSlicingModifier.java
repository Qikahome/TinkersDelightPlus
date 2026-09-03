package qikahome.tinkersdelightplus.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** 用刀破坏 TCon 黏液蛋糕时，把掉落替换为对应数量的 TinkersDelight 蛋糕片（仿 FD 的 PastrySlicingModifier） */
public class SlimeCakeSlicingModifier extends LootModifier {

  public static final Codec<SlimeCakeSlicingModifier> CODEC = RecordCodecBuilder
      .create(inst -> inst.group(
          LootModifier.LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter(l -> l.conditions))
          .apply(inst, SlimeCakeSlicingModifier::new));

  public SlimeCakeSlicingModifier(LootItemCondition[] conditionsIn) {
    super(conditionsIn);
  }

  @Override
  protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
    if (state != null) {
      Item slice = SlimeCakeSlices.getSlice(state.getBlock());
      if (slice != null) {
        generatedLoot.clear();
        int bites = state.getValue(CakeBlock.BITES);
        generatedLoot.add(new ItemStack(slice, 7 - bites));
      }
    }
    return generatedLoot;
  }

  @Override
  public Codec<? extends IGlobalLootModifier> codec() {
    return CODEC;
  }
}
