package qikahome.tinkersdelightplus.data;

import java.util.concurrent.CompletableFuture;

import com.cxxxxxlt.tinkers_delight.Register.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import qikahome.tinkersdelightplus.ModRegistry;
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
    // 光之糖果木物品 tag 复制自方块 tag
    this.copy(BlockTags.create(new ResourceLocation(MODID, "lightcandy_logs")),
        ItemTags.create(new ResourceLocation(MODID, "lightcandy_logs")));
    // 锅身铸模 tag（对齐官方 addCast）：
    // 金铸模（multi_use）→ casts/multi_use/pot_body + 官方 #tconstruct:casts/multi_use 汇总
    // 沙/红沙铸模（single_use）→ casts/single_use/pot_body + 官方 #tconstruct:casts/single_use、casts/sand、casts/red_sand 汇总
    // datagen 生成端不合并已存在文件，但运行时按数据包叠加：文件不带 "replace": true 即与官方值追加合并，不会覆盖
    this.tag(ModRegistry.potBodyCast.getMultiUseTag()).add(ModRegistry.potBodyCast.get());
    this.tag(ModRegistry.potBodyCast.getSingleUseTag()).add(ModRegistry.potBodyCast.getSand(),
        ModRegistry.potBodyCast.getRedSand());
    this.tag(TinkerTags.Items.MULTI_USE_CASTS).addTag(ModRegistry.potBodyCast.getMultiUseTag());
    this.tag(TinkerTags.Items.SINGLE_USE_CASTS).addTag(ModRegistry.potBodyCast.getSingleUseTag());
    this.tag(TinkerTags.Items.SAND_CASTS).add(ModRegistry.potBodyCast.getSand());
    this.tag(TinkerTags.Items.RED_SAND_CASTS).add(ModRegistry.potBodyCast.getRedSand());
    // 工匠厨锅头盔 tag：多部件/耐久/槽/染色/纹饰 + 槽位（HELMETS 自动进 armor → modifiable）
    this.tag(TinkerTags.Items.MULTIPART_TOOL).add(ModRegistry.cookingPot.get());
    this.tag(TinkerTags.Items.DURABILITY).add(ModRegistry.cookingPot.get());
    this.tag(TinkerTags.Items.BONUS_SLOTS).add(ModRegistry.cookingPot.get());
    this.tag(TinkerTags.Items.DYEABLE).add(ModRegistry.cookingPot.get());
    this.tag(TinkerTags.Items.TRIM).add(ModRegistry.cookingPot.get());
    this.tag(TinkerTags.Items.HELMETS).add(ModRegistry.cookingPot.get());
    this.tag(Tags.Items.ARMORS_HELMETS).add(ModRegistry.cookingPot.get());
    // 锅身部件：TOOL_PARTS（JEI/书显示用）
    this.tag(TinkerTags.Items.TOOL_PARTS).add(ModRegistry.potBody.get());

    var sweets = this.tag(ModTags.Items.SWEETS).add(
        ModItems.SLICE_OF_EARTH_CAKE.get(),
        ModItems.SLICE_OF_ENDER_CAKE.get(),
        ModItems.SLICE_OF_MAGMA_CAKE.get(),
        ModItems.SLICE_OF_SKY_CAKE.get(),
        ModItems.SLICE_OF_ICHOR_CAKE.get(),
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
}
