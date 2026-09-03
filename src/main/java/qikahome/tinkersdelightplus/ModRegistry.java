package qikahome.tinkersdelightplus;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.MelonBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import qikahome.tinkersdelightplus.block.ExtendedSlimeGrassBlock;
import qikahome.tinkersdelightplus.block.ExtendedSlimeLeavesBlock;
import qikahome.tinkersdelightplus.block.ExtendedSlimeNyliumBlock;
import qikahome.tinkersdelightplus.block.ExtendedSlimeSaplingBlock;
import qikahome.tinkersdelightplus.block.ExtendedSlimeTallGrassBlock;
import qikahome.tinkersdelightplus.block.ExtendedSlimeTree;
import qikahome.tinkersdelightplus.block.ModifiableCookingPotBlock;
import qikahome.tinkersdelightplus.block.ExtendedFoliageType;
import qikahome.tinkersdelightplus.effect.SweetCureEffect;
import qikahome.tinkersdelightplus.effect.SweetEffect;
import qikahome.tinkersdelightplus.entity.CottonCandyCubeEntity;
import qikahome.tinkersdelightplus.entity.HoneySlimeEntity;
import qikahome.tinkersdelightplus.entity.SweetSlimeEntity;
import qikahome.tinkersdelightplus.loot.SlimeCakeSlicingModifier;
import qikahome.tinkersdelightplus.fluid.SweetSlimeBucketItem;
import qikahome.tinkersdelightplus.fluid.SweetSlimeFluidType;
import qikahome.tinkersdelightplus.menu.TinkerCookingPotMenu;
import qikahome.tinkersdelightplus.worldgen.SweetSlimeTreeFeature;
import qikahome.tinkersdelightplus.worldgen.islands.IslandPiece;
import qikahome.tinkersdelightplus.worldgen.islands.IslandStructure;
import qikahome.tinkersdelightplus.item.InstantenousFoodItem;
import slimeknights.mantle.item.BlockTooltipItem;
import slimeknights.mantle.registration.RegistrationHelper;
import slimeknights.mantle.registration.deferred.BlockEntityTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.EntityTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.deferred.MenuTypeDeferredRegister;
import slimeknights.mantle.registration.object.EntityObject;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.mantle.registration.object.WoodBlockObject.WoodVariant;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.fluids.block.MobEffectLiquidBlock;
import slimeknights.tconstruct.fluids.fluids.SlimeFluid;
import slimeknights.tconstruct.fluids.item.ContainerFoodItem.FluidContainerFoodItem;
import slimeknights.tconstruct.gadgets.block.FoodCakeBlock;
import slimeknights.tconstruct.gadgets.block.FoodCakeBlock.EffectCombination;
import slimeknights.tconstruct.smeltery.item.DummyMaterialItem;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.armor.MultilayerArmorItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.shared.TinkerFood;
import slimeknights.tconstruct.tools.stats.PlatingMaterialStats;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.CongealedSlimeBlock;
import slimeknights.tconstruct.world.block.DirtType;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeDirtBlock;
import slimeknights.tconstruct.world.block.StickySlimeBlock;
import vectorwing.farmersdelight.common.item.ConsumableItem;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.MODID;
import static qikahome.tinkersdelightplus.TinkersDelightPlus.getResource;

public class ModRegistry {
    protected static final Item.Properties ITEM_PROPS = new Item.Properties();
    protected static final Item.Properties UNSTACKABLE_PROPS = new Item.Properties().stacksTo(1);
    protected static final Function<Block, ? extends BlockItem> TOOLTIP_BLOCK_ITEM = (b) -> new BlockTooltipItem(b, ITEM_PROPS);
    public static final MapColor SWEET_COLOR = MapColor.COLOR_PINK;
    public static final MapColor SWEET_OUT_COLOR = MapColor.COLOR_MAGENTA;
    public static final BlockDeferredRegisterExtension BLOCKS = new BlockDeferredRegisterExtension(MODID);
    public static final ItemDeferredRegisterExtension ITEMS = new ItemDeferredRegisterExtension(MODID);
    public static final EntityTypeDeferredRegister ENTITIES = new EntityTypeDeferredRegister(MODID);
    public static final BlockEntityTypeDeferredRegister BLOCK_ENTITIES = new BlockEntityTypeDeferredRegister(MODID);
    public static final MenuTypeDeferredRegister MENU_TYPES = new MenuTypeDeferredRegister(MODID);

    // region world
    public static final ItemObject<SlimeDirtBlock> sweetSlimeDirt = BLOCKS.register("sweet_slime_dirt",() -> new SlimeDirtBlock(Block.Properties.of().sound(SoundType.SLIME_BLOCK).mapColor(SWEET_COLOR).strength(1.9f)), TOOLTIP_BLOCK_ITEM);
    /** 甜蜜黏液根：同 TCon slimy enderbark roots（SlimeDirtBlock 行为，cubeColumn 模型），盆浇甜蜜黏液于 enderbark_roots 得到 */
    public static final ItemObject<SlimeDirtBlock> sweetSlimeRoots = BLOCKS.register("sweet_slime_roots",() -> new SlimeDirtBlock(Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.MUDDY_MANGROVE_ROOTS).strength(0.7f)), TOOLTIP_BLOCK_ITEM);

    public static final ItemObject<ExtendedSlimeGrassBlock> sweetSweetSlimeGrass;
    // 以sweet slime grass为头顶的
    public static final Map<DirtType, ItemObject<ExtendedSlimeGrassBlock>> sweetGrass = new HashMap<>();
    // 以sweet slime dirt为基底的
    public static final EnumObject<FoliageType, Block> sweetSlimeGrass;

    public static final ExtendedFoliageType SWEET = new ExtendedFoliageType() {

        @Override
        public BlockState getStateFromDirt(BlockState dirt) {
            Block block = dirt.getBlock();
            for (DirtType type : DirtType.values()) {
                if (TinkerWorld.allDirt.get(type) == block) {
                    return sweetGrass.get(type).get().defaultBlockState();
                }
            }
            if (block == sweetSlimeDirt.get())
                return sweetSweetSlimeGrass.get().defaultBlockState();
            return null;
        }

        @Override
        public Block getSlimeSapling() {
            return sweetSlimeSapling.get();
        }

        @Override
        public Block getSlimeFern() {
            return sweetSlimeFern.get();
        }

        @Override
        public Block getSlimeTallGrass() {
            return sweetSlimeTallGrass.get();
        }

        @Override
        public ResourceKey<ConfiguredFeature<?, ?>> getTreeFeature(RandomSource random, boolean largeHive) {
            return sweetSlimeTree;
        }

    };
    static {
        Supplier<BlockState> sweetDirt = () -> sweetSlimeDirt.get().defaultBlockState();
        Function<FoliageType, BlockBehaviour.Properties> slimeGrassProps = type -> Block.Properties.of().mapColor(type.getMapColor()).sound(SoundType.SLIME_BLOCK).strength(2.0f).requiresCorrectToolForDrops().randomTicks();
        Function<FoliageType, Block> slimeGrassRegister = type -> type.isNether() ? new ExtendedSlimeNyliumBlock(slimeGrassProps.apply(type), type, sweetDirt) : new ExtendedSlimeGrassBlock(slimeGrassProps.apply(type), type, sweetDirt);
        sweetSlimeGrass = BLOCKS.registerEnum(FoliageType.values(), "sweet_slime_grass", slimeGrassRegister, TOOLTIP_BLOCK_ITEM);
        Function<Supplier<BlockState>,Supplier<ExtendedSlimeGrassBlock>> sweetSupplier = dirt -> () -> new ExtendedSlimeGrassBlock(Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.SLIME_BLOCK).strength(2.0f).requiresCorrectToolForDrops().randomTicks(), SWEET, dirt);
        sweetSweetSlimeGrass = BLOCKS.register("sweet_sweet_slime_grass", sweetSupplier.apply(sweetDirt), TOOLTIP_BLOCK_ITEM);
        for (var dirt : DirtType.values()) {
            sweetGrass.put(dirt, BLOCKS.register("sweet_" + dirt.name().toLowerCase() + "_slime_grass", sweetSupplier.apply(()->TinkerWorld.allDirt.getSupplier(dirt).get().defaultBlockState()), TOOLTIP_BLOCK_ITEM));
        }
    }
    /** Creates a wood variant properties function */
    private static Function<WoodVariant, BlockBehaviour.Properties> createSlimewood(MapColor planks, MapColor bark) {
        return type -> switch (type) {
            case WOOD -> BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(bark).sound(SoundType.WOOD).requiresCorrectToolForDrops();
            case LOG -> BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? planks : bark).sound(SoundType.WOOD).requiresCorrectToolForDrops();
            default -> BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(planks).sound(SoundType.SLIME_BLOCK);
        };
    }
    public static final WoodBlockObject lightcandy = BLOCKS.registerWood("lightcandy", createSlimewood(SWEET_OUT_COLOR, SWEET_COLOR), false);
    public static final BlockBehaviour.Properties sweetGrassProperties = BlockBehaviour.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.GRASS).offsetType(OffsetType.XYZ).replaceable().instabreak().noCollission().pushReaction(PushReaction.DESTROY);
    public static final ItemObject<ExtendedSlimeTallGrassBlock> sweetSlimeFern, sweetSlimeTallGrass;
    public static final RegistryObject<FlowerPotBlock> pottedSweetSlimeFern;
    public static final ItemObject<ExtendedSlimeSaplingBlock> sweetSlimeSapling;
    public static final ItemObject<ExtendedSlimeLeavesBlock> sweetSlimeLeaves;
    /** Configured feature for the light candy tree, loaded from the data pack */
    public static final ResourceKey<ConfiguredFeature<?, ?>> sweetSlimeTree = ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation(MODID, "sweet_slime_tree"));
    /** Worldgen features */
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
    public static final RegistryObject<Feature<?>> SWEET_SLIME_TREE = FEATURES.register("sweet_slime_tree", () -> new SweetSlimeTreeFeature(TreeConfiguration.CODEC));
    /** 岛屿结构类型与部件（移植 TCon，自定义 type，见 worldgen/islands） */
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPE = DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    public static final RegistryObject<StructureType<IslandStructure>> ISLAND = STRUCTURE_TYPE.register("island", () -> () -> IslandStructure.CODEC);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);
    public static final RegistryObject<StructurePieceType> ISLAND_PIECE = STRUCTURE_PIECE.register("island", () -> IslandPiece::new);
    /** Mob effects */
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    public static final RegistryObject<SweetEffect> sweetEffect = MOB_EFFECTS.register("sweet", SweetEffect::new);
    /** 甜蜜之愈：瞬发效果，抵消一级负面效果 */
    public static final RegistryObject<SweetCureEffect> sweetCure = MOB_EFFECTS.register("sweet_cure", SweetCureEffect::new);

    /** Particles */
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    public static final RegistryObject<SimpleParticleType> cottonCandyParticle = PARTICLE_TYPES.register("cotton_candy", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> sweetSlimeParticle = PARTICLE_TYPES.register("sweet_slime", () -> new SimpleParticleType(false));
    /** 蜂蜜史莱姆粒子：名字与贴图 honey_slime_ball 对应（textures/particle/） */
    public static final RegistryObject<SimpleParticleType> honeySlimeParticle = PARTICLE_TYPES.register("honey_slime_ball", () -> new SimpleParticleType(false));
    /** 甜蜜黏液叶下落花瓣粒子：贴图 particles/sweet_slime_leaves（复用 lightcandy leaves） */
    public static final RegistryObject<SimpleParticleType> sweetSlimeLeavesParticle = PARTICLE_TYPES.register("sweet_slime_leaves", () -> new SimpleParticleType(false));
    protected static final Function<Block,? extends BlockItem> BLOCK_ITEM = (b) -> new BlockItem(b, ITEM_PROPS);
    static{
        sweetSlimeFern = BLOCKS.register("sweet_slime_fern", ()->new ExtendedSlimeTallGrassBlock(sweetGrassProperties, SWEET), BLOCK_ITEM);
        sweetSlimeTallGrass = BLOCKS.register("sweet_slime_tall_grass", ()->new ExtendedSlimeTallGrassBlock(sweetGrassProperties, SWEET), BLOCK_ITEM);
        pottedSweetSlimeFern = BLOCKS.registerPotted("sweet_slime_fern", sweetSlimeFern);
        sweetSlimeSapling = BLOCKS.register("sweet_slime_sapling",()->new ExtendedSlimeSaplingBlock(new ExtendedSlimeTree(SWEET), SWEET,Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.GRASS).instabreak().noCollission().randomTicks().pushReaction(PushReaction.DESTROY)), TOOLTIP_BLOCK_ITEM);
        sweetSlimeLeaves = BLOCKS.register("sweet_slime_leaves", () -> new ExtendedSlimeLeavesBlock(Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.GRASS).strength(1.0f).randomTicks().noOcclusion().isValidSpawn(Blocks::never).isSuffocating(Blocks::never).isViewBlocking(Blocks::never).pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never), SWEET), TOOLTIP_BLOCK_ITEM);
    }
    
    public static final GeodeItemObject sweetGeode = BLOCKS.registerGeode("sweet_slime_crystal", SWEET_OUT_COLOR, Sounds.EARTH_CRYSTAL, Sounds.EARTH_CRYSTAL_CHIME.getSound(), Sounds.EARTH_CRYSTAL_CLUSTER, 3, new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationMod(0.3f).effect(()->new MobEffectInstance(sweetEffect.get(),400),1f).build()));// TODO: Make our own sound
    // endregion
    // region 黏液（流体）体系
    public static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(MODID);
    /** 甜蜜黏液流体属性：稠密粘稠，与 TCon slime 一致（温度同 earth slime 350，保证熔化/浇注配方可用） */
    private static FluidType.Properties slimeFluidProps(String name) {
        return FluidType.Properties.create().density(1600).viscosity(1600)
                .temperature(350)
                .descriptionId("fluid." + MODID + "." + name)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
    }
    /** 甜蜜黏液：品红色史莱姆黏液，浸入的实体获得 15 秒甜蜜 buff。不挂 forge:slime，走本地 tag（同 TCon sky slime）并加入 tconstruct:slime */
    public static final FlowingFluidObject<SlimeFluid> sweetSlime = FLUIDS.register("sweet_slime")
            .type(() -> new SweetSlimeFluidType(slimeFluidProps("sweet_slime")))
            .tickRate(50)
            .bucket(fluid -> new SweetSlimeBucketItem(fluid, RegistrationHelper.BUCKET_PROPS))
            .block(MobEffectLiquidBlock.createEffect(MapColor.COLOR_MAGENTA, 0, () -> new MobEffectInstance(sweetEffect.get(), 15 * 20)))
            .flowing(SlimeFluid.Source::new, SlimeFluid.Flowing::new);
    /** 瓶装甜蜜黏液：食用时间正常，恢复 5 点饥饿值、0.25 点饱和度，获得 15 秒甜蜜 buff */
    public static final ItemObject<Item> sweetSlimeBottle = ITEMS.register("sweet_slime_bottle", () -> new FluidContainerFoodItem(
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationMod(0.25f).alwaysEat()
                    .effect(() -> new MobEffectInstance(sweetEffect.get(), 15 * 20), 1.0f).build())
                    .stacksTo(16).craftRemainder(Items.GLASS_BOTTLE),
            () -> new FluidStack(sweetSlime.get(), FluidValues.BOTTLE)));
    /** 甜蜜黏液球：太甜太黏牙，不能食用 */
    public static final ItemObject<Item> sweetSlimeBall = ITEMS.register("sweet_slime_ball", () -> new Item(ITEM_PROPS));
    /** 蜂蜜黏液球：仅作蜂蜜史莱姆的粒子贴图（碎裂物品粒子），无配方、不进创造页 */
    public static final ItemObject<Item> honeySlimeBall = ITEMS.register("honey_slime_ball", () -> new Item(ITEM_PROPS));
    /** 生铁碎片：金属变种蜂蜜史莱姆的掉落物 */
    public static final ItemObject<Item> pigIronShard = ITEMS.register("pig_iron_shard", () -> new Item(ITEM_PROPS));
    /** 凝固甜蜜黏液块 */
    public static final ItemObject<CongealedSlimeBlock> sweetCongealedSlime = BLOCKS.register("sweet_congealed_slime",
            () -> new CongealedSlimeBlock(Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.SLIME_BLOCK).strength(0.5F).friction(0.5F)), TOOLTIP_BLOCK_ITEM);
    /** 甜蜜黏液块：与蜂蜜和 #tconstruct:slime_block 黏液块（含自身）相黏，与普通方块不相黏 */
    public static final ItemObject<StickySlimeBlock> sweetSlimeBlock = BLOCKS.register("sweet_slime",
            () -> new StickySlimeBlock(Block.Properties.of().mapColor(SWEET_COLOR).sound(SoundType.SLIME_BLOCK).friction(0.8F).noOcclusion(),
                    (state, other) -> other.getBlock() == Blocks.HONEY_BLOCK || other.is(TinkerTags.Blocks.SLIME_BLOCK)), TOOLTIP_BLOCK_ITEM);
    // endregion

    // region tool
    public static final ItemObject<ToolPartItem> potBody = ITEMS.register("pot_body", () -> new ToolPartItem(ITEM_PROPS, PlatingMaterialStats.HELMET.getId()));
    /** 锅身假部件（石质镶板）：部件制造台用石头做出，用于制造金/沙铸模（复用 TCon DummyMaterialItem，同 plating_dummy） */
    public static final ItemObject<DummyMaterialItem> potBodyDummy = ITEMS.register("pot_body_dummy", () -> new DummyMaterialItem(ITEM_PROPS));
    public static final ModifiableArmorMaterial COOKING_POT = ModifiableArmorMaterial.create(getResource("cooking_pot"), SoundType.LANTERN.getPlaceSound(), ArmorItem.Type.HELMET);
    public static final ItemObject<MultilayerArmorItem> cookingPot = ITEMS.register("cooking_pot", () -> new MultilayerArmorItem(COOKING_POT, ArmorItem.Type.HELMET, UNSTACKABLE_PROPS));
    public static final CastItemObject potBodyCast = ITEMS.registerCast(potBody,ITEM_PROPS);
    public static final RegistryObject<ModifiableCookingPotBlock> modifiableCookingPot = BLOCKS.registerNoItem("cooking_pot", () -> new ModifiableCookingPotBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.5F).sound(SoundType.LANTERN).noOcclusion()));
    public static final RegistryObject<BlockEntityType<ModifiableCookingPotBlock.ModifiableCookingPotBlockEntity>> modifiableCookingPotEntity = BLOCK_ENTITIES.register("cooking_pot", ModifiableCookingPotBlock.ModifiableCookingPotBlockEntity::new, modifiableCookingPot::get);
    public static final RegistryObject<MenuType<TinkerCookingPotMenu>> tinkerCookingPotMenu = MENU_TYPES.register("cooking_pot", TinkerCookingPotMenu::new);
    // endregion

    // region food
    /** 全局战利品修饰符序列化器：用刀破坏 TCon 黏液蛋糕 → 掉 TinkersDelight 蛋糕片 */
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SLIME_CAKE_SLICING = LOOT_MODIFIERS.register("slime_cake_slicing", () -> SlimeCakeSlicingModifier.CODEC);
    public static final ItemObject<Item> lightCandy = ITEMS.register("light_candy", new Item.Properties().food(new FoodProperties.Builder().fast().nutrition(4).saturationMod(0.4f).build()));
    public static final FoodProperties SWEET_CAKE = new FoodProperties.Builder().nutrition(8).saturationMod(0.5f).alwaysEat().effect(() -> new MobEffectInstance(sweetEffect.get(), 60 * 20, 0), 1.0f).build();
    public static final ItemObject<ConsumableItem> sweetCakeSlice = ITEMS.register("slice_of_sweet_cake", () -> new ConsumableItem(new Item.Properties().food(SWEET_CAKE)));
    public static final ItemObject<ConsumableItem> bloodCakeSlice = ITEMS.register("slice_of_blood_cake", () -> new ConsumableItem(new Item.Properties().food(TinkerFood.BLOOD_CAKE)));
    public static final ItemObject<FoodCakeBlock> sweetCake = BLOCKS.register("sweet_cake",()->new FoodCakeBlock(BlockBehaviour.Properties.of().sound(SoundType.WOOL).forceSolidOn().strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY),SWEET_CAKE,EffectCombination.ADD),TOOLTIP_BLOCK_ITEM );
    // endregion
    // region 甜瓜（糖心瓜）
    /** 糖心瓜片食物：原版西瓜（2 饥饿/1.2 饱和）基础上 +1 饥饿、+0.1 饱和；吃下瞬间抵消一级负面效果 */
    public static final FoodProperties SWEET_MELON = new FoodProperties.Builder().nutrition(3).saturationMod(1.3f).alwaysEat().build();
    public static final ItemObject<InstantenousFoodItem> sweetMelonSlice = ITEMS.register("sweet_melon_slice", () ->
            new InstantenousFoodItem(ITEM_PROPS.food(SWEET_MELON),
                    living -> ModRegistry.sweetCure.get().applyInstantenousEffect(living, living, living, 0, 1.0)));
    /** 糖心瓜方块：粉色西瓜，行为与原版一致，但 getStem/getAttachedStem 返回本模组的藤（原版硬编码返回 MELON_STEM） */
    public static final ItemObject<MelonBlock> sweetMelon = BLOCKS.register("sweet_melon",
            () -> new MelonBlock(Block.Properties.of().mapColor(SWEET_COLOR).strength(1.0F).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)) {
                @Override
                public StemBlock getStem() {
                    return ModRegistry.sweetMelonStem.get();
                }

                @Override
                public AttachedStemBlock getAttachedStem() {
                    return ModRegistry.attachedSweetMelonStem.get();
                }
            }, b -> new BlockItem(b, ITEM_PROPS));
    /** 已结瓜的藤（方块面无物品，就如原版 melon_stem） */
    public static final RegistryObject<AttachedStemBlock> attachedSweetMelonStem = BLOCKS.registerNoItem("attached_sweet_melon_stem",
            () -> new AttachedStemBlock(sweetMelon.get(), () -> ModRegistry.sweetMelonSeeds.get(),
                    Block.Properties.of().instabreak().noCollission().randomTicks()));
    /** 糖心瓜藤（方块面无物品，就如原版 melon_stem） */
    public static final RegistryObject<StemBlock> sweetMelonStem = BLOCKS.registerNoItem("sweet_melon_stem",
            () -> new StemBlock(sweetMelon.get(), () -> ModRegistry.sweetMelonSeeds.get(),
                    Block.Properties.of().instabreak().noCollission().randomTicks()));
    /** 糖心瓜种子：种下生成糖心瓜藤 */
    public static final ItemObject<Item> sweetMelonSeeds = ITEMS.register("sweet_melon_seeds",
            () -> new ItemNameBlockItem(sweetMelonStem.get(), ITEM_PROPS));
    // endregion
    // region entity
    /** 甜蜜史莱姆：免疫负面效果 */
    public static final EntityObject<SweetSlimeEntity> sweetSlimeEntity = ENTITIES.registerWithEgg("sweet_slime", () ->
            EntityType.Builder.of(SweetSlimeEntity::new, MobCategory.MONSTER)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(20)
                    .sized(2.04F, 2.04F)
                    .setCustomClientFactory((spawnEntity, world) -> ModRegistry.sweetSlimeEntity.get().create(world)), 0xFF69B4, 0xFFC0CB);
    /** 蜂蜜史莱姆：攻击附带中毒，手持玻璃瓶右键可接取蜂蜜 */
    public static final EntityObject<HoneySlimeEntity> honeySlimeEntity = ENTITIES.registerWithEgg("honey_slime", () ->
            EntityType.Builder.of(HoneySlimeEntity::new, MobCategory.MONSTER)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(20)
                    .sized(2.04F, 2.04F)
                    .setCustomClientFactory((spawnEntity, world) -> ModRegistry.honeySlimeEntity.get().create(world)), 0xFFB347, 0xFFE4B5);
    /** 棉花糖方块：方糖般的方块史莱姆，对应岩浆怪/粘土怪 */
    public static final EntityObject<CottonCandyCubeEntity> cottonCandyCubeEntity = ENTITIES.registerWithEgg("cotton_candy_cube", () ->
            EntityType.Builder.of(CottonCandyCubeEntity::new, MobCategory.MONSTER)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .sized(2.04F, 2.04F)
                    .setCustomClientFactory((spawnEntity, world) -> ModRegistry.cottonCandyCubeEntity.get().create(world)), 0xFFFFF6E5, 0xFFC8A165);
    // endregion

    /** Creative tab containing all registered blocks and items */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + MODID))
            .icon(() -> new ItemStack(sweetSlimeDirt))
            .displayItems((params, output) -> {
                output.accept(sweetSlimeDirt);
                output.accept(sweetSlimeRoots);
                sweetSlimeGrass.values().forEach(output::accept);
                output.accept(sweetSweetSlimeGrass);
                sweetGrass.values().forEach(output::accept);
                lightcandy.forEach(output::accept);
                output.accept(sweetSlimeSapling);
                output.accept(sweetSlimeFern);
                output.accept(sweetSlimeTallGrass);
                output.accept(sweetSlimeLeaves);
                output.accept(lightCandy);
                output.accept(sweetCake);
                output.accept(bloodCakeSlice);
                output.accept(sweetCakeSlice);
                
                output.accept(sweetGeode);
                output.accept(sweetGeode.getBlock());
                output.accept(sweetGeode.getBudding());
                for (BudSize size : BudSize.values()) {
                    output.accept(sweetGeode.getBud(size));
                }
                output.accept(sweetSlimeBall);
                output.accept(pigIronShard);
                output.accept(sweetCongealedSlime);
                output.accept(sweetSlimeBlock);
                output.accept(sweetSlimeBottle);
                output.accept(sweetSlime.getBucket());
                output.accept(sweetMelon);
                output.accept(sweetMelonSlice);
                output.accept(sweetMelonSeeds);

                output.accept(sweetSlimeEntity.asItem());
                output.accept(honeySlimeEntity.asItem());
                output.accept(cottonCandyCubeEntity.asItem());
                potBodyCast.values().forEach(output::accept);
                potBody.get().addVariants(output::accept,"");
                ToolBuildHandler.addVariants(output::accept, cookingPot.get(), "");
                
            })
            .build());
}
