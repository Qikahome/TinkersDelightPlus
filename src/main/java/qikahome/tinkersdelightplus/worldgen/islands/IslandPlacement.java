package qikahome.tinkersdelightplus.worldgen.islands;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.Locale;

/** 岛屿高度生成选项（移植自 TCon IslandPlacement，SEA=海面 / SKY=高空） */
public enum IslandPlacement implements StringRepresentable {
  /** 高空浮空岛 */
  SKY {
    @Override
    int getHeight(ChunkPos chunkPos, ChunkGenerator generator, LevelHeightAccessor pLevel, Rotation rotation, RandomSource random, RandomState randomState) {
      int xOffset;
      int yOffset;
      switch (rotation) {
        case CLOCKWISE_90 -> {
          xOffset = -5;
          yOffset = 5;
        }
        case CLOCKWISE_180 -> {
          xOffset = -5;
          yOffset = -5;
        }
        case COUNTERCLOCKWISE_90 -> {
          xOffset = 5;
          yOffset = -5;
        }
        default -> {
          xOffset = 5;
          yOffset = 5;
        }
      }

      int x = chunkPos.getBlockX(7);
      int z = chunkPos.getBlockZ(7);
      int minXMinZ = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, pLevel, randomState);
      int minXMaxZ = generator.getFirstOccupiedHeight(x, z + yOffset, Heightmap.Types.WORLD_SURFACE_WG, pLevel, randomState);
      int maxXMinZ = generator.getFirstOccupiedHeight(x + xOffset, z, Heightmap.Types.WORLD_SURFACE_WG, pLevel, randomState);
      int maxXMaxZ = generator.getFirstOccupiedHeight(x + xOffset, z + yOffset, Heightmap.Types.WORLD_SURFACE_WG, pLevel, randomState);
      // 取 4 点最小地表高度上浮 60 + 随机 50（最高 ~110），并留出世界顶端 20 格
      return Math.min(Math.min(Math.min(minXMinZ, minXMaxZ), Math.min(maxXMinZ, maxXMaxZ)) + 60 + random.nextInt(50), generator.getGenDepth() - 20);
    }
  },
  /** 海面岛屿 */
  SEA {
    @Override
    int getHeight(ChunkPos chunkPos, ChunkGenerator generator, LevelHeightAccessor pLevel, Rotation rotation, RandomSource random, RandomState randomState) {
      return Math.max(generator.getSeaLevel() - 7, 0);
    }

    @Override
    public boolean isPositionValid(WorldGenLevel world, BlockPos pos, ChunkGenerator generator) {
      BlockPos up = pos.above();
      if (isFluidOrEmpty(world, up)) {
        for (Direction direction : Plane.HORIZONTAL) {
          if (!isFluidOrEmpty(world, up.relative(direction))) {
            return false;
          }
        }
        return true;
      }
      return false;
    }
  };

  public static final com.mojang.serialization.Codec<IslandPlacement> CODEC = StringRepresentable.fromEnum(IslandPlacement::values);

  /** 该位置是否为空或流体 */
  private static boolean isFluidOrEmpty(WorldGenLevel world, BlockPos pos) {
    return world.isEmptyBlock(pos) || world.getBlockState(pos).getBlock() instanceof LiquidBlock;
  }

  private final String serializedName = this.name().toLowerCase(Locale.ROOT);

  @Override
  public String getSerializedName() {
    return serializedName;
  }

  /** 校验该岛屿位置是否有效（默认恒真，SEA 覆写） */
  public boolean isPositionValid(WorldGenLevel world, BlockPos pos, ChunkGenerator generator) {
    return true;
  }

  /** 计算岛屿生成高度 */
  abstract int getHeight(ChunkPos chunkPos, ChunkGenerator generator, LevelHeightAccessor pLevel, Rotation rotation, RandomSource random, RandomState randomState);
}