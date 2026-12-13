package qikahome.tinkersdelightplus.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import vectorwing.farmersdelight.common.tag.ModTags;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 方块标签数据生成，与 TCon 的 BlockTagProvider 对齐，替代手写 JSON */
public class TinkersDelightPlusBlockTagProvider extends BlockTagsProvider {

  public TinkersDelightPlusBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
    super(output, lookupProvider, MODID, existingFileHelper);
  }

  @Override
  protected void addTags(HolderLookup.Provider pProvider) {
    addSlimeWorld();
    addWood();
  }

  /** 甜蜜黏液世界方块：泥土/草方块/灌木/树苗/树叶/黏液块 */
  private void addSlimeWorld() {
    // 甜蜜黏液土与全部草方块：tools（mineable/shovel）+ 需石镐（needs_stone_tool），不并入 minecraft:dirt
    var shovel = this.tag(BlockTags.MINEABLE_WITH_SHOVEL);
    var stoneTool = this.tag(BlockTags.NEEDS_STONE_TOOL);
    shovel.add(ModRegistry.sweetSlimeDirt.get());
    stoneTool.add(ModRegistry.sweetSlimeDirt.get());
    // 甜蜜黏液根（同 TCon slimy enderbark roots：shovel + 钻石工具等级），也是甜蜜土壤
    var diamondTool = this.tag(BlockTags.NEEDS_DIAMOND_TOOL);
    shovel.add(ModRegistry.sweetSlimeRoots.get());
    diamondTool.add(ModRegistry.sweetSlimeRoots.get());
    // 并入 TCon enderbark roots tag：TCon 末影树生成时其根/树干 can_grow_through（#…/logs|roots_can_grow_through 都引用 #enderbark/roots）
    // 会把我们这块当作可穿透方块并替换成 enderbark 根方块
    this.tag(BlockTags.create(new ResourceLocation("tconstruct", "enderbark/roots"))).add(ModRegistry.sweetSlimeRoots.get());
    // 官方草顶 x 甜蜜泥：并入对应 TCon 草 tag；sweet 顶 x 官方泥：并入对应 TCon 泥土 tag
    ModRegistry.sweetSlimeGrass.forEach((foliage, block) -> {
      shovel.add(block);
      stoneTool.add(block);
      this.tag(foliage.getGrassBlockTag()).add(block);
    });
    ModRegistry.sweetGrass.forEach((dirtType, grass) -> {
      Block block = grass.get();
      shovel.add(block);
      stoneTool.add(block);
      this.tag(dirtType.getBlockTag()).add(block);
    });
    shovel.add(ModRegistry.sweetSweetSlimeGrass.get());
    stoneTool.add(ModRegistry.sweetSweetSlimeGrass.get());

    // 本模组聚合 tag
    var sweetGrassTag = this.tag(BlockTags.create(new ResourceLocation(MODID, "slimy_grass/sweet")));
    sweetGrassTag.add(ModRegistry.sweetSweetSlimeGrass.get());
    ModRegistry.sweetGrass.forEach((dirtType, grass) -> sweetGrassTag.add(grass.get()));
    var sweetSoilTag = this.tag(BlockTags.create(new ResourceLocation(MODID, "slimy_soil/sweet")));
    sweetSoilTag.add(ModRegistry.sweetSlimeDirt.get());
    sweetSoilTag.add(ModRegistry.sweetSlimeRoots.get());
    ModRegistry.sweetSlimeGrass.forEach(block -> sweetSoilTag.add(block));
    sweetSoilTag.add(ModRegistry.sweetSweetSlimeGrass.get());
    ModRegistry.sweetGrass.forEach((dirtType, grass) -> sweetSoilTag.add(grass.get()));

    // TCon 集成 tag
    this.tag(TinkerTags.Blocks.SLIMY_GRASS).addTag(BlockTags.create(new ResourceLocation(MODID, "slimy_grass/sweet")));
    this.tag(TinkerTags.Blocks.SLIMY_SOIL).addTag(BlockTags.create(new ResourceLocation(MODID, "slimy_soil/sweet")));
    this.tag(TinkerTags.Blocks.SLIME_BLOCK).add(ModRegistry.sweetSlimeBlock.get());
    this.tag(TinkerTags.Blocks.CONGEALED_SLIME).add(ModRegistry.sweetCongealedSlime.get());
    this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModRegistry.sweetCongealedSlime.get());
    this.tag(TinkerTags.Blocks.SLIMY_LEAVES).add(ModRegistry.sweetSlimeLeaves.get());
    this.tag(TinkerTags.Blocks.SLIMY_SAPLINGS).add(ModRegistry.sweetSlimeSapling.get());

    // 灌木与花盆
    this.tag(BlockTags.REPLACEABLE).add(ModRegistry.sweetSlimeFern.get(), ModRegistry.sweetSlimeTallGrass.get());
    this.tag(BlockTags.SWORD_EFFICIENT).add(ModRegistry.sweetSlimeFern.get(), ModRegistry.sweetSlimeTallGrass.get());
    this.tag(BlockTags.FLOWER_POTS).add(ModRegistry.pottedSweetSlimeFern.get());

    // #minecraft:flowers（蜜蜂可采）：甜树叶/甘草/糖心蕨 + 甜蜜系粘液草方块聚合 tag（slimy_grass/sweet）
    var flowers = this.tag(BlockTags.FLOWERS);
    flowers.add(ModRegistry.sweetSlimeLeaves.get(), ModRegistry.sweetSlimeTallGrass.get(), ModRegistry.sweetSlimeFern.get());
    flowers.addTag(BlockTags.create(new ResourceLocation(MODID, "slimy_grass/sweet")));

    var mineableWithKnife = this.tag(ModTags.Blocks.MINEABLE_WITH_KNIFE).add(ModRegistry.sweetCake.get(),TinkerGadgets.magmaCake.get());
    TinkerGadgets.cake.forEach(b->mineableWithKnife.add(b));

    // 甜瓜（糖心瓜）：与原版西瓜一致的标签——刀挖/剑/末影人可拿/剑高效/TCon 各可挖工具 + 斧
    Block sweetMelon = ModRegistry.sweetMelon.get();
    this.tag(BlockTags.MINEABLE_WITH_AXE).add(sweetMelon);
    this.tag(ModTags.Blocks.MINEABLE_WITH_KNIFE).add(sweetMelon);
    this.tag(TinkerTags.Blocks.MINABLE_WITH_SWORD).add(sweetMelon);
    this.tag(BlockTags.ENDERMAN_HOLDABLE).add(sweetMelon);
    this.tag(BlockTags.SWORD_EFFICIENT).add(sweetMelon);
    this.tag(TinkerTags.Blocks.MINABLE_WITH_DAGGER).add(sweetMelon);
    this.tag(TinkerTags.Blocks.MINABLE_WITH_HAND_AXE).add(sweetMelon);

    // 藤/已结瓜藤：与原版 melon_stem 一致的标签——作物/蜂授粉/保持耕地/剑高效/TCon 收获 + 各可挖工具 + 黏液真菌可生长透过
    for (Block stem : new Block[]{ModRegistry.sweetMelonStem.get(), ModRegistry.attachedSweetMelonStem.get()}) {
      this.tag(TinkerTags.Blocks.MINABLE_WITH_SWORD).add(stem);
      this.tag(BlockTags.BEE_GROWABLES).add(stem);
      this.tag(BlockTags.CROPS).add(stem);
      this.tag(BlockTags.MAINTAINS_FARMLAND).add(stem);
      this.tag(BlockTags.MINEABLE_WITH_AXE).add(stem);
      this.tag(BlockTags.SWORD_EFFICIENT).add(stem);
      this.tag(TinkerTags.Blocks.HARVESTABLE).add(stem);
      this.tag(TinkerTags.Blocks.HARVESTABLE_CROPS).add(stem);
      this.tag(TinkerTags.Blocks.MINABLE_WITH_DAGGER).add(stem);
      this.tag(TinkerTags.Blocks.MINABLE_WITH_HAND_AXE).add(stem);
      this.tag(TinkerTags.Blocks.MINABLE_WITH_SCYTHE).add(stem);
      this.tag(TinkerTags.Blocks.SLIMY_FUNGUS_CAN_GROW_THROUGH).add(stem);
    }
  }

  /** 光之糖果木：原版木质方块 tag + TCon 黏液木 tag（对齐 TCon BlockTagProvider.addWoodTags） */
  private void addWood() {
    WoodBlockObject wood = ModRegistry.lightcandy;
    // 原木 tag（即 tinkers_delight_plus:lightcandy_logs）：4 种原木/木头
    TagKey<Block> lightcandyLogs = wood.getLogBlockTag();
    this.tag(lightcandyLogs).add(wood.getLog(), wood.getStrippedLog(), wood.getWood(), wood.getStrippedWood());
    // 黏液木 tag
    this.tag(TinkerTags.Blocks.SLIMY_LOGS).addTag(lightcandyLogs);
    this.tag(TinkerTags.Blocks.SLIMY_PLANKS).add(wood.get());
    // 原版木板/原木：由 TCon 黏液木 tag 汇总（同官方，不直接加木板/原木本体）
    this.tag(BlockTags.PLANKS).addTag(TinkerTags.Blocks.SLIMY_PLANKS);
    this.tag(BlockTags.LOGS).addTag(TinkerTags.Blocks.SLIMY_LOGS);

    this.tag(BlockTags.WOODEN_SLABS).add(wood.getSlab());
    this.tag(BlockTags.WOODEN_STAIRS).add(wood.getStairs());
    this.tag(BlockTags.WOODEN_FENCES).add(wood.getFence());
    this.tag(Tags.Blocks.FENCES_WOODEN).add(wood.getFence());
    this.tag(BlockTags.FENCE_GATES).add(wood.getFenceGate());
    this.tag(Tags.Blocks.FENCE_GATES_WOODEN).add(wood.getFenceGate());
    this.tag(BlockTags.WOODEN_DOORS).add(wood.getDoor());
    this.tag(BlockTags.WOODEN_TRAPDOORS).add(wood.getTrapdoor());
    this.tag(BlockTags.WOODEN_BUTTONS).add(wood.getButton());
    this.tag(BlockTags.WOODEN_PRESSURE_PLATES).add(wood.getPressurePlate());
    this.tag(BlockTags.STANDING_SIGNS).add(wood.getSign());
    this.tag(BlockTags.WALL_SIGNS).add(wood.getWallSign());
    this.tag(BlockTags.CEILING_HANGING_SIGNS).add(wood.getHangingSign());
    this.tag(BlockTags.WALL_HANGING_SIGNS).add(wood.getWallHangingSign());
  }
}
