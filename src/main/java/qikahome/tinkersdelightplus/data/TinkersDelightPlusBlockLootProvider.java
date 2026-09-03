package qikahome.tinkersdelightplus.data;

import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.loot.CanToolPerformAction;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;
import slimeknights.tconstruct.world.TinkerWorld;

/** Loot table provider for the mod blocks, mirrors the TConstruct behavior */
public class TinkersDelightPlusBlockLootProvider extends BlockLootSubProvider {
    protected TinkersDelightPlusBlockLootProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @SuppressWarnings("deprecation")
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> TinkersDelightPlus.MODID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace()))
                .collect(Collectors.toList());
    }

    @Override
    protected void generate() {
        // slime dirt drops itself
        this.dropSelf(ModRegistry.sweetSlimeDirt.get());
        this.dropSelf(ModRegistry.sweetSlimeRoots.get());

        // grass on sweet slime dirt: silk touch drops the grass, otherwise the sweet slime dirt
        ModRegistry.sweetSlimeGrass.forEach(block -> this.add(block, createSingleItemTableWithSilkTouch(block, ModRegistry.sweetSlimeDirt.get())));
        this.add(ModRegistry.sweetSweetSlimeGrass.get(), createSingleItemTableWithSilkTouch(ModRegistry.sweetSweetSlimeGrass.get(), ModRegistry.sweetSlimeDirt.get()));
        // grass on tconstruct dirt: silk touch drops the grass, otherwise the dirt underneath
        ModRegistry.sweetGrass.forEach((dirt, grass) -> this.add(grass.get(), createSingleItemTableWithSilkTouch(grass.get(), TinkerWorld.allDirt.get(dirt))));

        // sapling
        this.dropSelf(ModRegistry.sweetSlimeSapling.get());
        // leaves: 精准采集/剪刀掉自身，否则随机掉落光之糖果或糖果树苗
        this.add(ModRegistry.sweetSlimeLeaves.get(), leaves -> dropCandyOrSapling(leaves, ModRegistry.lightCandy, ModRegistry.sweetSlimeSapling.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        // foliage drops only with shears, matching tconstruct
        this.add(ModRegistry.sweetSlimeFern.get(), TinkersDelightPlusBlockLootProvider::onlyShears);
        this.add(ModRegistry.sweetSlimeTallGrass.get(), TinkersDelightPlusBlockLootProvider::onlyShears);
        // potted
        this.dropPottedContents(ModRegistry.pottedSweetSlimeFern.get());

        // wood
        this.registerWoodLootTables(ModRegistry.lightcandy);

        // geode (sweet slime crystal)
        this.registerGeode(ModRegistry.sweetGeode);

        // slime blocks drop themselves
        this.dropSelf(ModRegistry.sweetCongealedSlime.get());
        this.dropSelf(ModRegistry.sweetSlimeBlock.get());

        this.add(ModRegistry.sweetCake.get(),noDrop());

        // 可放置工匠厨锅无 BlockItem：方块不产生掉落（工具由方块破坏逻辑弹出）
        this.add(ModRegistry.modifiableCookingPot.get(), noDrop());

        // 甜瓜（糖心瓜）：与原版西瓜一致——精准采集掉方块，否则掉 3-7 片 + 时运加成
        this.add(ModRegistry.sweetMelon.get(), (block) -> createSilkTouchDispatchTable(block,
                this.applyExplosionDecay(block, LootItem.lootTableItem(ModRegistry.sweetMelonSlice.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(Enchantments.BLOCK_FORTUNE)))));
        // 藤/已结瓜的藤：与原版一致，按年龄掉种子
        this.add(ModRegistry.sweetMelonStem.get(), (block) -> this.createStemDrops(block, ModRegistry.sweetMelonSeeds.get()));
        this.add(ModRegistry.attachedSweetMelonStem.get(), (block) -> this.createAttachedStemDrops(block, ModRegistry.sweetMelonSeeds.get()));
    }


  /* Utils */

    private static final LootItemCondition.Builder SHEARS = CanToolPerformAction.canToolPerformAction(ToolActions.SHEARS_DIG);
    private static final LootItemCondition.Builder SILK_TOUCH = MatchTool.toolMatches(ItemPredicate.Builder.item().hasEnchantment(new EnchantmentPredicate(Enchantments.SILK_TOUCH, MinMaxBounds.Ints.atLeast(1))));
    private static final LootItemCondition.Builder SILK_TOUCH_OR_SHEARS = SHEARS.or(SILK_TOUCH);
    private static final LootItemCondition.Builder HAS_NO_SHEARS_OR_SILK_TOUCH = SILK_TOUCH_OR_SHEARS.invert();

    private static LootTable.Builder onlyShears(ItemLike item) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).when(SHEARS).add(LootItem.lootTableItem(item)));
    }

    /** 树叶掉落：精准采集/剪刀掉自身，否则概率掉树苗，另有一池子概率掉光之糖果（参照 TCon randomDropSlimeBallOrSapling） */
    private LootTable.Builder dropCandyOrSapling(Block leaves, ItemLike candy, Block sapling, float... fortune) {
        LootTable.Builder builder = createSelfDropDispatchTable(leaves, SILK_TOUCH_OR_SHEARS,
                applyExplosionCondition(leaves, LootItem.lootTableItem(sapling))
                        .when(BonusLevelTableCondition.bonusLevelFlatChance(Enchantments.BLOCK_FORTUNE, fortune)));
        return builder.withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .when(HAS_NO_SHEARS_OR_SILK_TOUCH)
                .add(applyExplosionCondition(leaves, LootItem.lootTableItem(candy))
                        .when(BonusLevelTableCondition.bonusLevelFlatChance(Enchantments.BLOCK_FORTUNE, 1 / 50f, 1 / 45f, 1 / 40f, 1 / 30f, 1 / 20f))));
    }

    /** Adds all loot tables relevant to the given geode block set */
    private void registerGeode(GeodeItemObject geode) {
        this.dropSelf(geode.getBlock());
        // cluster
        registerCluster(geode.getBud(BudSize.CLUSTER), geode);
        // buds
        for (BudSize size : BudSize.SIZES) {
            this.dropWhenSilkTouch(geode.getBud(size));
        }
        this.add(geode.getBudding(), noDrop());
    }

    /** Registers drops for a cluster */
    private void registerCluster(Block cluster, ItemLike drop) {
        this.add(cluster, block -> createSilkTouchDispatchTable(
                block, LootItem.lootTableItem(drop)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F)))
                        .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))
                        .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(ItemTags.CLUSTER_MAX_HARVESTABLES)))
                        .otherwise(applyExplosionDecay(block, LootItem.lootTableItem(drop)
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F)))))));
    }

    /** Adds all loot tables relevant to the given wood object */
    private void registerWoodLootTables(WoodBlockObject object) {
        this.dropSelf(object.get());
        this.add(object.getSlab(), this::createSlabItemTable);
        this.dropSelf(object.getStairs());
        this.dropSelf(object.getFence());
        this.dropSelf(object.getFenceGate());
        this.dropSelf(object.getLog());
        this.dropSelf(object.getStrippedLog());
        this.dropSelf(object.getWood());
        this.dropSelf(object.getStrippedWood());
        this.add(object.getDoor(), this::createDoorTable);
        this.dropSelf(object.getTrapdoor());
        this.dropSelf(object.getPressurePlate());
        this.dropSelf(object.getButton());
        this.dropSelf(object.getSign());
        this.dropSelf(object.getHangingSign());
    }
}
