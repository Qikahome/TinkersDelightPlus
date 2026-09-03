package qikahome.tinkersdelightplus.worldgen.islands;

import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import qikahome.tinkersdelightplus.ModRegistry;

import javax.annotation.Nullable;
import java.util.Optional;

/** 岛屿结构部件（移植自 TCon IslandPiece）。在 slime_tall_grass 处理中对非 BushBlock 直接放置（如糖心瓜）。 */
public class IslandPiece extends TemplateStructurePiece {
  @Nullable
  private final ConfiguredFeature<?, ?> tree;
  private final IslandStructure structure;
  private int numberOfTreesPlaced;
  private ChunkGenerator chunkGenerator;

  public IslandPiece(StructureTemplateManager manager, IslandStructure structure, ResourceLocation templateName, BlockPos templatePos, @Nullable ConfiguredFeature<?, ?> tree, Rotation rotation, Mirror mirror) {
    super(ModRegistry.ISLAND_PIECE.get(), 0, manager, templateName, templateName.toString(), makeSettings(rotation, mirror), templatePos);
    this.structure = structure;
    this.numberOfTreesPlaced = 0;
    this.tree = tree;
  }

  public IslandPiece(StructurePieceSerializationContext context, CompoundTag nbt) {
    super(ModRegistry.ISLAND_PIECE.get(), nbt, context.structureTemplateManager(), id -> makeSettings(Rotation.valueOf(nbt.getString("Rot")), Mirror.valueOf(nbt.getString("Mi"))));
    RegistryAccess access = context.registryAccess();
    if (find(access.registryOrThrow(Registries.STRUCTURE), nbt.getString("Structure")) instanceof IslandStructure island) {
      this.structure = island;
    } else {
      this.structure = null;
    }
    this.tree = find(access.registryOrThrow(Registries.CONFIGURED_FEATURE), nbt.getString("Tree"));
    this.numberOfTreesPlaced = nbt.getInt("NumberOfTreesPlaced");
  }

  private static StructurePlaceSettings makeSettings(Rotation rotation, Mirror mirror) {
    // AIR：模板内的空气格子不落地，避免把海洋的水替换成空气（TCon 旧模板本就不含空气，天然如此）
    return new StructurePlaceSettings().setIgnoreEntities(true).addProcessor(BlockIgnoreProcessor.AIR).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK).setRotation(rotation).setMirror(mirror);
  }

  @Override
  protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    super.addAdditionalSaveData(context, tag);
    RegistryAccess access = context.registryAccess();
    ResourceLocation structure = access.registryOrThrow(Registries.STRUCTURE).getKey(this.structure);
    if (structure != null) {
      tag.putString("Structure", structure.toString());
    }
    tag.putString("Rot", this.placeSettings.getRotation().name());
    tag.putString("Mi", this.placeSettings.getMirror().name());
    tag.putInt("NumberOfTreesPlaced", this.numberOfTreesPlaced);
    if (tree != null) {
      ResourceLocation key = access.registryOrThrow(Registries.CONFIGURED_FEATURE).getKey(tree);
      if (key != null) {
        tag.putString("Tree", key.toString());
      }
    }
  }

  @Override
  protected void handleDataMarker(String function, BlockPos pos, ServerLevelAccessor level, RandomSource rand, BoundingBox sbb) {
    switch (function) {
      case "tconstruct:slime_vine" -> {
        // 本模组暂无藤方块，vines 恒为空，跳过
      }
      case "tconstruct:slime_tree" -> {
        if (tree != null && this.numberOfTreesPlaced < 3 && rand.nextBoolean() && level instanceof WorldGenLevel worldgenLevel) {
          if (tree.place(worldgenLevel, this.chunkGenerator, rand, pos)) {
            this.numberOfTreesPlaced++;
          }
        }
      }
      case "tconstruct:slime_tall_grass" -> {
        if (rand.nextBoolean()) {
          Optional<Block> plant = this.structure.getGrasses().getRandomValue(rand);
          if (plant.isPresent()) {
            Block block = plant.get();
            BlockState state = block.defaultBlockState();
            if (block instanceof BushBlock bush) {
              // BushBlock 需校验能否存活
              if (bush.canSurvive(state, level, pos)) {
                level.setBlock(pos, state, 2);
              }
            } else {
              // 非 BushBlock（如糖心瓜）直接放置，不校验 canSurvive
              level.setBlock(pos, state, 2);
            }
          }
        }
      }
    }
  }

  @Override
  public void postProcess(WorldGenLevel world, StructureManager manager, ChunkGenerator generator, RandomSource rand, BoundingBox bounds, ChunkPos chunk, BlockPos pos) {
    this.chunkGenerator = generator;
    super.postProcess(world, manager, generator, rand, bounds, chunk, pos);
  }

  /** 通过注册表 id 查找对象 */
  @Nullable
  private static <T> T find(net.minecraft.core.Registry<T> registry, String key) {
    ResourceLocation id = ResourceLocation.tryParse(key);
    if (id != null) {
      return registry.get(id);
    }
    return null;
  }
}