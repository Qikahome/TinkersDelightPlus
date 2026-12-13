package qikahome.tinkersdelightplus;

import com.mojang.logging.LogUtils;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import qikahome.tinkersdelightplus.data.TinkersDelightPlusBlockTagProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusEntityTypeTagProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusFluidTagProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusItemTagProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusLootTableProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusMaterialDataProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusMaterialRenderInfoProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusMaterialSpriteProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusMaterialStatsDataProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusMaterialTraitsDataProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusModifierProvider;
import qikahome.tinkersdelightplus.data.TinkersDelightPlusRecipeProvider;
import slimeknights.tconstruct.library.client.data.material.MaterialPartTextureGenerator;
import slimeknights.tconstruct.tools.data.sprite.TinkerPartSpriteProvider;
import slimeknights.tconstruct.world.entity.SlimePlacementPredicate;

import java.util.concurrent.CompletableFuture;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(TinkersDelightPlus.MODID)
public class TinkersDelightPlus {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tinkers_delight_plus";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public TinkersDelightPlus() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 配置文件（目前只有 JEI 的工具校验开关）
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TDPConfig.SPEC);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);
        ModRegistry.BLOCKS.register(modEventBus);
        ModRegistry.ITEMS.register(modEventBus);
        ModRegistry.FLUIDS.register(modEventBus);
        ModRegistry.FEATURES.register(modEventBus);
        ModRegistry.ENTITIES.register(modEventBus);
        ModRegistry.MOB_EFFECTS.register(modEventBus);
        ModRegistry.PARTICLE_TYPES.register(modEventBus);
        ModRegistry.CREATIVE_TABS.register(modEventBus);
        ModRegistry.STRUCTURE_TYPE.register(modEventBus);
        ModRegistry.STRUCTURE_PIECE.register(modEventBus);
        modEventBus.addListener(this::gatherData);
        modEventBus.addListener(this::entityAttributes);
        modEventBus.addListener(this::registerSpawnPlacement);
        modEventBus.addListener(this::commonSetup);
        LOGGER.info("{} loading", MODID);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Start TconLib common setup.");
        event.enqueueWork(() -> {
            // 糖心瓜堆肥：与原版一致——瓜片 50%、种子 30%
            ComposterBlock.COMPOSTABLES.put(ModRegistry.sweetMelonSlice.get(), 0.5F);
            ComposterBlock.COMPOSTABLES.put(ModRegistry.sweetMelonSeeds.get(), 0.3F);
        });
    }

    /** Registers datagen providers */
    private void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        generator.addProvider(event.includeServer(), new TinkersDelightPlusLootTableProvider(output));
        TinkersDelightPlusBlockTagProvider blockTags = new TinkersDelightPlusBlockTagProvider(output, lookupProvider,
                existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new TinkersDelightPlusItemTagProvider(output, lookupProvider,
                blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new TinkersDelightPlusModifierProvider(output));
        generator.addProvider(event.includeServer(), new TinkersDelightPlusRecipeProvider(output));
        generator.addProvider(event.includeServer(), new TinkersDelightPlusFluidTagProvider(output, lookupProvider,
                existingFileHelper));
        generator.addProvider(event.includeServer(), new TinkersDelightPlusEntityTypeTagProvider(output, lookupProvider,
                existingFileHelper));
        // 材料：sweetskin 甜心皮（定义→属性→特性；客户端渲染信息；复合配方在主 RecipeProvider）
        TinkersDelightPlusMaterialDataProvider materials = new TinkersDelightPlusMaterialDataProvider(output);
        generator.addProvider(event.includeServer(), materials);
        generator.addProvider(event.includeServer(), new TinkersDelightPlusMaterialStatsDataProvider(output, materials));
        generator.addProvider(event.includeServer(), new TinkersDelightPlusMaterialTraitsDataProvider(output, materials));
        generator.addProvider(event.includeClient(), new TinkersDelightPlusMaterialRenderInfoProvider(output,
                new TinkersDelightPlusMaterialSpriteProvider(), existingFileHelper));
        // TCon 部件模板 × 本模组材料（甜心木黏液木变种）→ 该变种的工具部件染色纹理
        generator.addProvider(event.includeClient(), new MaterialPartTextureGenerator(
                output, existingFileHelper, new TinkerPartSpriteProvider(),
                new TinkersDelightPlusMaterialSpriteProvider()));
    }

    /** Registers entity attributes, mirrors TConstruct */
    private void entityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModRegistry.sweetSlimeEntity.get(), Monster.createMonsterAttributes().build());
        event.put(ModRegistry.honeySlimeEntity.get(), Monster.createMonsterAttributes().build());
        event.put(ModRegistry.cottonCandyCubeEntity.get(), Monster.createMonsterAttributes().add(ForgeMod.ENTITY_GRAVITY.get(),0.02).build());
    }

    /**
     * 史莱姆放置条件：与 TCon 一致，要求脚下方块位于对应 #tinkers_delight_plus:*_spawn 方块 tag
     * （参考 TinkerWorld::registerSpawnPlacement）。这样甜蜜/蜂蜜/棉花糖史莱姆只会在各自地表上生成。
     */
    private void registerSpawnPlacement(SpawnPlacementRegisterEvent event) {
        event.register(ModRegistry.sweetSlimeEntity.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new SlimePlacementPredicate<>(BlockTags.create(getResource("sweet_slime_spawn"))), Operation.OR);
        event.register(ModRegistry.honeySlimeEntity.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new SlimePlacementPredicate<>(BlockTags.create(getResource("honey_slime_spawn"))), Operation.OR);
        event.register(ModRegistry.cottonCandyCubeEntity.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new SlimePlacementPredicate<>(BlockTags.create(getResource("cotton_candy_spawn"))), Operation.OR);
    }
    
    public static final ResourceLocation getResource(String path) {
        return new ResourceLocation(MODID, path);
    }
}
