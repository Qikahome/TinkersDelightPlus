package qikahome.tinkersdelightplus.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import vectorwing.farmersdelight.common.tag.ModTags;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 物品标签数据生成，替代手写 JSON */
public class TinkersDelightPlusItemTagProvider extends ItemTagsProvider {

  public TinkersDelightPlusItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
      CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
    super(output, lookupProvider, blockTags, MODID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.Provider pProvider) {
    // 甜蜜黏液球并入 Forge 通用黏液球 tag
    this.tag(Tags.Items.SLIMEBALLS).add(ModRegistry.sweetSlimeBall.get());
    addWood();

    var sweets = this.tag(ModTags.Items.SWEETS).add(
        ModRegistry.sweetCake.asItem(),
        ModRegistry.sweetCakeSlice.get(),
        ModRegistry.lightCandy.get(),
        TinkerGadgets.magmaCake.asItem());
    TinkerGadgets.cake.forEach(b -> sweets.add(b.asItem()));

    // 甜瓜（糖心瓜）：与原版 melon_seeds 一致的标签（Forge 通用种子 / Forge 瓜种子 / TCon 种子）
    this.tag(Tags.Items.SEEDS).add(ModRegistry.sweetMelonSeeds.get());
    this.tag(TagKey.create(Registries.ITEM, new ResourceLocation("forge", "seeds/melon"))).add(ModRegistry.sweetMelonSeeds.get());
    this.tag(TinkerTags.Items.SEEDS).add(ModRegistry.sweetMelonSeeds.get());

    // 甜蜜黏液块/凝固块：并入 TCon 对应物品标签（slime_block / congealed_slime）
    this.tag(TinkerTags.Items.SLIME_BLOCK).add(ModRegistry.sweetSlimeBlock.asItem());
    this.tag(TinkerTags.Items.CONGEALED_SLIME).add(ModRegistry.sweetCongealedSlime.asItem());
  }

  /** 光之糖果木：物品 tag（对齐 TCon ItemTagProvider.addWorld 的木质处理） */
  private void addWood() {
    WoodBlockObject wood = ModRegistry.lightcandy;
    // 黏液木 tag 与 原木 tag（lightcandy_logs）复制自方块 tag
    this.copy(TinkerTags.Blocks.SLIMY_LOGS, TinkerTags.Items.SLIMY_LOGS);
    this.copy(TinkerTags.Blocks.SLIMY_PLANKS, TinkerTags.Items.SLIMY_PLANKS);
    this.copy(wood.getLogBlockTag(), wood.getLogItemTag());
    // 非可燃木：木板/楼梯/栅栏/栅栏门/门/活板门/压力板/按钮 物品 + 全部原木
    this.tag(ItemTags.NON_FLAMMABLE_WOOD)
        .add(wood.asItem(), wood.getSlab().asItem(), wood.getStairs().asItem(),
            wood.getFence().asItem(), wood.getFenceGate().asItem(), wood.getDoor().asItem(), wood.getTrapdoor().asItem(),
            wood.getPressurePlate().asItem(), wood.getButton().asItem())
        .addTag(wood.getLogItemTag());
    // 原版木质物品 tag
    this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
    this.copy(BlockTags.LOGS, ItemTags.LOGS);
    this.copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
    this.copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
    this.copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
    this.copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
    this.copy(Tags.Blocks.FENCES_WOODEN, Tags.Items.FENCES_WOODEN);
    this.copy(Tags.Blocks.FENCE_GATES_WOODEN, Tags.Items.FENCE_GATES_WOODEN);
    this.copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
    this.copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
    this.copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
    this.copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
    this.copy(BlockTags.STANDING_SIGNS, ItemTags.SIGNS);
    this.copy(BlockTags.CEILING_HANGING_SIGNS, ItemTags.HANGING_SIGNS);
  }
}
