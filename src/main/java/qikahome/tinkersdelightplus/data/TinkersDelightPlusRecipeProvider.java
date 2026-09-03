package qikahome.tinkersdelightplus.data;

import java.util.function.Consumer;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.IntersectionIngredient;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.mantle.recipe.data.ICommonRecipeHelper;
import slimeknights.mantle.recipe.ingredient.EntityIngredient;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.library.data.recipe.IMaterialRecipeHelper;
import slimeknights.tconstruct.library.data.recipe.IToolRecipeHelper;
import slimeknights.tconstruct.library.json.predicate.modifier.ModifierPredicate;
import slimeknights.tconstruct.library.json.predicate.modifier.SlotTypeModifierPredicate;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.recipe.casting.ItemCastingRecipeBuilder;
import slimeknights.tconstruct.library.recipe.entitymelting.EntityMeltingRecipeBuilder;
import slimeknights.tconstruct.library.recipe.melting.IMeltingContainer.OreRateType;
import slimeknights.tconstruct.library.recipe.melting.MeltingRecipeBuilder;
import slimeknights.tconstruct.library.recipe.modifiers.adding.SwappableModifierRecipeBuilder;
import slimeknights.tconstruct.library.recipe.modifiers.severing.SeveringRecipeBuilder;
import slimeknights.tconstruct.library.recipe.tinkerstation.building.ToolBuildingRecipeBuilder;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.shared.TinkerMaterials;
import slimeknights.tconstruct.tools.recipe.EnchantmentConvertingRecipeBuilder;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.FoliageType;
import vectorwing.farmersdelight.common.tag.ModTags;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;
import com.cxxxxxlt.tinkers_delight.Register.ModFluids;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;

/** 数据包配方：甜心木整套木材配方 + 甜蜜黏液系列配方 */
public class TinkersDelightPlusRecipeProvider extends RecipeProvider implements ICommonRecipeHelper, IToolRecipeHelper, IMaterialRecipeHelper {

    public TinkersDelightPlusRecipeProvider(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        // lightcandy 整套木材配方（木板/楼梯/台阶/栅栏/门/活板门/告示牌等）
        woodCrafting(consumer, ModRegistry.lightcandy, "world/wood/lightcandy/");
        // 甜蜜黏液结晶糖 -> 甜蜜黏液结晶糖块（4 合成 1，与 TCon 相同）
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModRegistry.sweetGeode.getBlock())
                .define('#', ModRegistry.sweetGeode.asItem())
                .pattern("##")
                .pattern("##")
                .unlockedBy("has_item", has(ModRegistry.sweetGeode.asItem()))
                .save(consumer, location("common/slime/sweet/crystal_block"));
        // 甜蜜黏液泥土高温烧炼 -> 甜蜜黏液结晶糖（与 TCon 相同，官方只烧泥土不烧草方块）
        SimpleCookingRecipeBuilder
                .blasting(Ingredient.of(ModRegistry.sweetSlimeDirt.get()), RecipeCategory.MISC,
                        ModRegistry.sweetGeode.asItem(), 0.2f, 400)
                .unlockedBy("has_dirt", has(ModRegistry.sweetSlimeDirt.get()))
                .group("tinkers_delight_plus:slime_dirt")
                .save(consumer, location("common/slime/sweet/crystal_growing"));

        // 甜蜜黏液结晶糖 -> 强化台材料替代（照官方 enchantment_converting 结构：官方 slotless=紫水晶、
        //  upgrade=碧空黏晶+青金石×3、defense=大地黏晶+金锭；此处均可用甜蜜黏液结晶糖，book/tool 两版）
        ModifierId rebalancedId = new ModifierId("tconstruct", "rebalanced");
        for (boolean matchBook : new boolean[]{false, true}) {
            String suffix = matchBook ? "_book" : "_tool";
            EnchantmentConvertingRecipeBuilder.converting("slotless", matchBook)
                    .addInput(ModRegistry.sweetGeode.asItem())
                    .modifierPredicate(ModifierPredicate.and(new SlotTypeModifierPredicate(null),
                            ModifierPredicate.tag(TinkerTags.Modifiers.EXTRACT_SLOTLESS_BLACKLIST).inverted()))
                    .save(consumer, location("tools/modifiers/worktable/enchantment_converting/slotless_sweet" + suffix));
            EnchantmentConvertingRecipeBuilder.converting("upgrades", matchBook)
                    .addInput(ModRegistry.sweetGeode.asItem())
                    .addInput(Tags.Items.GEMS_LAPIS, 3)
                    .modifierPredicate(ModifierPredicate.and(new SlotTypeModifierPredicate(SlotType.UPGRADE),
                            ModifierPredicate.tag(TinkerTags.Modifiers.EXTRACT_UPGRADE_BLACKLIST).inverted()))
                    .save(consumer, location("tools/modifiers/worktable/enchantment_converting/upgrade_sweet" + suffix));
            EnchantmentConvertingRecipeBuilder.converting("defense", matchBook)
                    .addInput(ModRegistry.sweetGeode.asItem())
                    .addInput(Tags.Items.INGOTS_GOLD, 1)
                    .modifierPredicate(new SlotTypeModifierPredicate(SlotType.DEFENSE))
                    .save(consumer, location("tools/modifiers/worktable/enchantment_converting/defense_sweet" + suffix));
        }
        // 甜蜜黏液结晶糖块 -> 均衡（rebalanced）材料替代（照官方：晶块×2 + 钴/玫瑰金粒×2 + 末地水晶）
        SwappableModifierRecipeBuilder.modifier(rebalancedId, SlotType.DEFENSE.getName())
                .setTools(IntersectionIngredient.of(
                        CompoundIngredient.of(Ingredient.of(TinkerTags.Items.ARMOR), Ingredient.of(TinkerTags.Items.HELD)),
                        Ingredient.of(TinkerTags.Items.BONUS_SLOTS)))
                .addInput(TinkerMaterials.cobalt.getNuggetTag())
                .addInput(Items.END_CRYSTAL)
                .addInput(TinkerMaterials.cobalt.getNuggetTag())
                .addInput(ModRegistry.sweetGeode.getBlock())
                .addInput(ModRegistry.sweetGeode.getBlock())
                .disallowCrystal()
                .save(consumer, location("tools/modifiers/slotless/rebalanced_sweet_" + SlotType.DEFENSE.getName()));
        SwappableModifierRecipeBuilder.modifier(rebalancedId, SlotType.UPGRADE.getName())
                .setTools(Ingredient.of(TinkerTags.Items.BONUS_SLOTS))
                .addInput(TinkerMaterials.roseGold.getNuggetTag())
                .addInput(Items.END_CRYSTAL)
                .addInput(TinkerMaterials.roseGold.getNuggetTag())
                .addInput(ModRegistry.sweetGeode.getBlock())
                .addInput(ModRegistry.sweetGeode.getBlock())
                .disallowCrystal()
                .save(consumer, location("tools/modifiers/slotless/rebalanced_sweet_" + SlotType.UPGRADE.getName()));

        // 甜蜜黏液球：4 合成凝固块、9 合成黏液块，以及反向分解（与 TCon 一致）
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModRegistry.sweetCongealedSlime.get())
                .define('#', ModRegistry.sweetSlimeBall.get())
                .pattern("##")
                .pattern("##")
                .unlockedBy("has_slime_ball", has(ModRegistry.sweetSlimeBall.get()))
                .save(consumer, location("common/slime/sweet/congealed"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModRegistry.sweetSlimeBlock.get())
                .define('#', ModRegistry.sweetSlimeBall.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_slime_ball", has(ModRegistry.sweetSlimeBall.get()))
                .save(consumer, location("common/slime/sweet/slime_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.sweetSlimeBall.get(), 4)
                .requires(ModRegistry.sweetCongealedSlime.get())
                .group("tinkers_delight_plus:slime_balls")
                .unlockedBy("has_slime_ball", has(ModRegistry.sweetSlimeBall.get()))
                .save(consumer, location("common/slime/sweet/slimeball_from_congealed"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.sweetSlimeBall.get(), 9)
                .requires(ModRegistry.sweetSlimeBlock.get())
                .group("tinkers_delight_plus:slime_balls")
                .unlockedBy("has_slime_ball", has(ModRegistry.sweetSlimeBall.get()))
                .save(consumer, location("common/slime/sweet/slimeball_from_block"));
        // 甜蜜黏液结晶糖高温烧炼 -> 甜蜜黏液球（与 TCon 相同）
        SimpleCookingRecipeBuilder
                .blasting(Ingredient.of(ModRegistry.sweetGeode.asItem()), RecipeCategory.MISC,
                        ModRegistry.sweetSlimeBall.get(), 0.2f, 200)
                .unlockedBy("has_crystal", has(ModRegistry.sweetGeode.asItem()))
                .group("tinkers_delight_plus:slime_balls")
                .save(consumer, location("common/slime/sweet/slimeball_from_crystal"));

        // 甜蜜黏液系列：浇注盆/浇注台/熔炼
        slimeCasting(consumer);
        slimeMelting(consumer);
        crystalMelting(consumer);
        cakeRecipes(consumer);

        // 生铁碎片：熔炉/高炉烧炼成生铁粒（与 TCon 钢碎片/骑士金属碎片一致）
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModRegistry.pigIronShard), RecipeCategory.MISC,
                        TinkerMaterials.pigIron.getNugget(), 0.2f, 50)
                .unlockedBy("has_item", has(ModRegistry.pigIronShard))
                .save(consumer, location("smeltery/melting/metal/pig_iron_nugget_smelting"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ModRegistry.pigIronShard), RecipeCategory.MISC,
                        TinkerMaterials.pigIron.getNugget(), 0.2f, 25)
                .unlockedBy("has_item", has(ModRegistry.pigIronShard))
                .save(consumer, location("smeltery/melting/metal/pig_iron_nugget_blasting"));
        // 生铁碎片：也可直接进熔炼炉熔化成熔融生铁（16mb，与烧炼出的粒量一致）
        MeltingRecipeBuilder.melting(Ingredient.of(ModRegistry.pigIronShard), TinkerFluids.moltenPigIron, FluidValues.NUGGET, 1.0f)
                .save(consumer, location("smeltery/melting/metal/pig_iron_shard"));

        // 实体熔炼：三只新史莱姆在熔炼炉中熔化（伤害 2、产出 SLIMEBALL/10 = 25mb，与 TCon 各史莱姆一致）
        EntityMeltingRecipeBuilder.melting(EntityIngredient.of(ModRegistry.sweetSlimeEntity.get()), ModRegistry.sweetSlime.result(FluidValues.SLIMEBALL / 10))
                .save(consumer, location("smeltery/entity_melting/sweet_slime"));
        EntityMeltingRecipeBuilder.melting(EntityIngredient.of(ModRegistry.honeySlimeEntity.get()), TinkerFluids.honey.result(FluidValues.BOTTLE / 10))
                .save(consumer, location("smeltery/entity_melting/honey_slime"));
        EntityMeltingRecipeBuilder.melting(EntityIngredient.of(ModRegistry.cottonCandyCubeEntity.get()), ModFluids.SYRUP.result(FluidValues.BOTTLE / 10))
                .save(consumer, location("smeltery/entity_melting/cotton_candy_cube"));

        // 肢解：带肢解修饰符的武器击杀时概率掉落（5% 基础 + 1% 每级抢夺，同 TCon 各史莱姆）
        SeveringRecipeBuilder.severing(EntityIngredient.of(ModRegistry.sweetSlimeEntity.get()), ModRegistry.sweetSlimeBall.get())
                .save(consumer, location("tools/severing/sweet_slime_ball"));
        SeveringRecipeBuilder.severing(EntityIngredient.of(ModRegistry.honeySlimeEntity.get()), Items.HONEYCOMB)
                .save(consumer, location("tools/severing/honeycomb"));
        SeveringRecipeBuilder.severing(EntityIngredient.of(ModRegistry.cottonCandyCubeEntity.get()),
                        com.cxxxxxlt.tinkers_delight.Register.ModItems.COTTON_CANDY.get())
                .save(consumer, location("tools/severing/cotton_candy"));

        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModRegistry.sweetCake.get())
                .define('b', ModRegistry.sweetSlime.getBucket())
                .define('e', Items.EGG)
                .define('c', ModRegistry.lightCandy)
                .define('g', ModRegistry.sweetSlimeTallGrass)
                .pattern("bbb")
                .pattern("cec")
                .pattern("ggg")
                .unlockedBy("has_slime", has(ModRegistry.sweetSlimeTallGrass))
                .save(consumer, location("common/slime/sweet/cake"));

        // 甜瓜（糖心瓜）：与原版西瓜一致——9 片合成瓜块、1 片合成种子
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModRegistry.sweetMelon.get())
                .define('#', ModRegistry.sweetMelonSlice.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_slice", has(ModRegistry.sweetMelonSlice.get()))
                .save(consumer, location("common/sweet_melon/block_from_slice"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.sweetMelonSeeds.get())
                .requires(ModRegistry.sweetMelonSlice.get())
                .unlockedBy("has_slice", has(ModRegistry.sweetMelonSlice.get()))
                .save(consumer, location("common/sweet_melon/seeds_from_slice"));

        // 锅身：完全照官方镶板(plating)部件 partWithDummy 流程（假部件解锁首件 + 铸造台浇铸 + 官方沙铸模机制）
        partWithDummy(consumer, ModRegistry.potBody.get(), ModRegistry.potBodyDummy.get(), ModRegistry.potBodyCast, 4,
                "tools/parts/", "smeltery/casts/");

        // 甜心皮（sweetskin）材料获取：皮革材料 + 250mb 甜蜜黏液 → 甜心皮（材料级复合，同 TCon slimeskin）
        materialComposite(consumer, slimeknights.tconstruct.tools.data.material.MaterialIds.leather,
                MaterialIds.SWEETSKIN, ModRegistry.sweetSlime, FluidValues.SLIMEBALL, "tools/materials/sweetskin/", "sweet");
        // 糖心蕨材料：糖心蕨方块 → 糖心蕨材料（1:1，绑定结/弓弦）
        materialRecipe(consumer, MaterialIds.SWEET_SLIME_FERN, Ingredient.of(ModRegistry.sweetSlimeFern), 1, 1,
                "tools/materials/sweet_slime_fern");

        // 工匠厨锅：工匠站组装配方
        ToolBuildingRecipeBuilder.toolBuildingRecipe(ModRegistry.cookingPot.get())
                .layoutSlot(TinkersDelightPlusStationSlotLayoutProvider.cookingPot.getName())
                .save(consumer, location("tools/building/cooking_pot"));
    }

    /** 甜蜜黏液浇注：盆浇凝固块、凝固块加浇黏液块、台浇球、玻璃瓶装瓶、泥土制黏液泥土（与 TCon slimeCasting 一致） */
    private void slimeCasting(Consumer<FinishedRecipe> consumer) {
        ItemCastingRecipeBuilder.basinRecipe(ModRegistry.sweetCongealedSlime.get())
                .setFluidAndTime(ModRegistry.sweetSlime, FluidValues.SLIME_CONGEALED)
                .save(consumer, location("common/slime/sweet/congealed_cast"));
        ItemCastingRecipeBuilder.basinRecipe(ModRegistry.sweetSlimeBlock.get())
                .setFluidAndTime(ModRegistry.sweetSlime,
                        FluidValues.SLIME_BLOCK - FluidValues.SLIME_CONGEALED)
                .setCast(ModRegistry.sweetCongealedSlime.get(), true)
                .save(consumer, location("common/slime/sweet/slime_block_cast"));
        ItemCastingRecipeBuilder.tableRecipe(ModRegistry.sweetSlimeBall.get())
                .setFluidAndTime(ModRegistry.sweetSlime, FluidValues.SLIMEBALL)
                .save(consumer, location("common/slime/sweet/slimeball_cast"));
        ItemCastingRecipeBuilder.tableRecipe(ModRegistry.sweetSlimeBottle.get())
                .setFluidAndTime(ModRegistry.sweetSlime, FluidValues.SLIMEBALL)
                .setCast(Items.GLASS_BOTTLE, true)
                .save(consumer, location("common/slime/sweet/bottle_cast"));
        // 泥土浇注成甜蜜黏液泥土（与 TCon 一致）
        ItemCastingRecipeBuilder.basinRecipe(ModRegistry.sweetSlimeDirt.get())
                .setFluidAndTime(ModRegistry.sweetSlime, FluidValues.SLIMEBALL * 2)
                .setCast(Blocks.DIRT, true)
                .save(consumer, location("common/slime/sweet/dirt"));
        // 甜蜜黏液浇注在 TCon 普通根上成甜蜜黏液根（与 TCon slimeCasting roots 一致）
        ItemCastingRecipeBuilder.basinRecipe(ModRegistry.sweetSlimeRoots.get())
                .setFluidAndTime(ModRegistry.sweetSlime, FluidValues.SLIME_CONGEALED)
                .setCast(TinkerWorld.enderbarkRoots.get(), true)
                .save(consumer, location("common/slime/sweet/roots"));
    }

    /** 甜蜜黏液熔炼：黏液球/凝固块/黏液块熔成流体（与 TCon slimeMelting 一致） */
    private void slimeMelting(Consumer<FinishedRecipe> consumer) {
        MeltingRecipeBuilder
                .melting(Ingredient.of(ModRegistry.sweetSlimeBall.get()), ModRegistry.sweetSlime,
                        FluidValues.SLIMEBALL, 1.0f)
                .save(consumer, location("common/slime/sweet/melting/ball"));
        MeltingRecipeBuilder
                .melting(Ingredient.of(ModRegistry.sweetCongealedSlime.get()), ModRegistry.sweetSlime,
                        FluidValues.SLIME_CONGEALED, 2.0f)
                .save(consumer, location("common/slime/sweet/melting/congealed"));
        MeltingRecipeBuilder
                .melting(Ingredient.of(ModRegistry.sweetSlimeBlock.get()), ModRegistry.sweetSlime,
                        FluidValues.SLIME_BLOCK,
                        3.0f)
                .save(consumer, location("common/slime/sweet/melting/block"));
    }

    /** 甜蜜黏液结晶熔炼成流体（与 TCon 一致，芽按尺寸折算） */
    private void crystalMelting(Consumer<FinishedRecipe> consumer) {
        MeltingRecipeBuilder
                .melting(Ingredient.of(ModRegistry.sweetGeode.asItem()), ModRegistry.sweetSlime,
                        FluidValues.SLIMEBALL, 1.0f)
                .save(consumer, location("common/slime/sweet/melting/crystal"));
        MeltingRecipeBuilder
                .melting(Ingredient.of(ModRegistry.sweetGeode.getBlock()), ModRegistry.sweetSlime,
                        FluidValues.SLIMEBALL * 4,
                        2.0f)
                .save(consumer, location("common/slime/sweet/melting/crystal_block"));
        for (BudSize bud : BudSize.values()) {
            int size = bud.getSize();
            MeltingRecipeBuilder
                    .melting(Ingredient.of(ModRegistry.sweetGeode.getBud(bud)), ModRegistry.sweetSlime,
                            FluidValues.SLIMEBALL * size, (size + 1) / 2f)
                    .setOre(OreRateType.GEM)
                    .save(consumer, location("common/slime/sweet/melting/bud_" + bud.getName()));
        }
    }

    /** 蛋糕配方 */
    private void cakeRecipes(Consumer<FinishedRecipe> consumer) {
        CuttingBoardRecipeBuilder.cuttingRecipe(
                Ingredient.of(TinkerGadgets.cake.get(FoliageType.BLOOD)),
                Ingredient.of(ModTags.Items.KNIVES),
                ModRegistry.bloodCakeSlice, 7).save(consumer,location("cutting/blood_cake"));
        CuttingBoardRecipeBuilder.cuttingRecipe(
                Ingredient.of(ModRegistry.sweetCake),
                Ingredient.of(ModTags.Items.KNIVES),
                ModRegistry.sweetCakeSlice, 7).save(consumer,location("cutting/sweet_cake"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.cake.get(FoliageType.BLOOD))
                .requires(ModRegistry.bloodCakeSlice, 7)
                .unlockedBy("has_slice", has(ModRegistry.bloodCakeSlice))
                .save(consumer, location("cake_from_slices/blood"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.cake.get(FoliageType.EARTH))
                .requires(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_EARTH_CAKE.get(), 7)
                .unlockedBy("has_slice", has(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_EARTH_CAKE.get()))
                .save(consumer, location("cake_from_slices/earth"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.cake.get(FoliageType.ENDER))
                .requires(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_ENDER_CAKE.get(), 7)
                .unlockedBy("has_slice", has(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_ENDER_CAKE.get()))
                .save(consumer, location("cake_from_slices/ender"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.cake.get(FoliageType.ICHOR))
                .requires(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_ICHOR_CAKE.get(), 7)
                .unlockedBy("has_slice", has(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_ICHOR_CAKE.get()))
                .save(consumer, location("cake_from_slices/ichor"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.cake.get(FoliageType.SKY))
                .requires(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_SKY_CAKE.get(), 7)
                .unlockedBy("has_slice", has(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_SKY_CAKE.get()))
                .save(consumer, location("cake_from_slices/sky"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, TinkerGadgets.magmaCake)
                .requires(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_MAGMA_CAKE.get(), 7)
                .unlockedBy("has_slice", has(com.cxxxxxlt.tinkers_delight.Register.ModItems.SLICE_OF_MAGMA_CAKE.get()))
                .save(consumer, location("cake_from_slices/magma"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModRegistry.sweetCake)
                .requires(ModRegistry.sweetCakeSlice, 7)
                .unlockedBy("has_slice", has(ModRegistry.sweetCakeSlice))
                .save(consumer, location("cake_from_slices/sweet"));
    }


    @Override
    public String getModId() {
        return MODID;
    }
}
