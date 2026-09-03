package qikahome.tinkersdelightplus.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeGrassBlock;

public class ExtendedSlimeGrassBlock extends SlimeGrassBlock {

    // 用于自定义草类型的（dirtState 必须传，否则退化时查官方 DirtType 表会落到原版泥土）
    public ExtendedSlimeGrassBlock(Properties properties, ExtendedFoliageType type, Supplier<BlockState> dirtState) {
        super(properties, null);
        this.type = type;
        this.dirtState = dirtState;
    }

    // 用于原版草类型+自定义泥土的
    public ExtendedSlimeGrassBlock(Properties properties, FoliageType type, Supplier<BlockState> dirtState) {
        super(properties, type);
        this.type = ExtendedFoliageType.fromFoliageType(type);
        this.dirtState = dirtState;
    }

    private final ExtendedFoliageType type;
    private final Supplier<BlockState> dirtState;

    public static void growGrass(ServerLevel world, RandomSource rand, BlockPos pos, TagKey<Block> validBase,
            ExtendedFoliageType foliageType, boolean includeSapling, boolean spread) {
        // based on vanilla logic, reimplemented to switch plant types
        BlockPos up = pos.above();
        mainLoop: for (int i = 0; i < 128; i++) {
            // locate target
            BlockPos target = up;
            for (int j = 0; j < i / 16; j++) {
                target = target.offset(rand.nextInt(3) - 1, (rand.nextInt(3) - 1) * rand.nextInt(3) / 2,
                        rand.nextInt(3) - 1);
                BlockPos below = target.below();
                BlockState belowState = world.getBlockState(below);
                // stop if opaque above
                if (world.getBlockState(target).isCollisionShapeFullBlock(world, target)) {
                    continue mainLoop;
                }
                // spread if requested
                if (spread && (belowState.is(TinkerTags.Blocks.SLIMY_SOIL)
                        || TinkerWorld.allDirt.contains(belowState.getBlock()))) {
                    BlockState grassState = foliageType.getStateFromDirt(belowState);
                    if (grassState != null) {
                        world.setBlockAndUpdate(below, grassState);
                    }
                    continue mainLoop;
                }
                // stop if not a valid base block
                if (!belowState.is(validBase)) {
                    continue mainLoop;
                }
            }
            // grow the plants if empty
            if (world.isEmptyBlock(target)) {
                BlockState plantState;
                int plant = rand.nextInt(32);
                if (plant == 0 && includeSapling) {
                    plantState = foliageType.getSlimeSapling().defaultBlockState();
                } else if (plant < 6) {
                    plantState = foliageType.getSlimeFern().defaultBlockState();
                } else {
                    plantState = foliageType.getSlimeTallGrass().defaultBlockState();
                }
                if (plantState.canSurvive(world, target)) {
                    world.setBlock(target, plantState, 3);
                }
            }
        }
    }

    @Override
    public void performBonemeal(ServerLevel world, RandomSource rand, BlockPos pos, BlockState state) {
        growGrass(world, rand, pos, TinkerTags.Blocks.SLIMY_GRASS, type, false, false);
    }

    @SuppressWarnings("deprecation")
    @Deprecated
    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        // based on vanilla logic, reimplemented to remove dirt hardcode
        // prevent loading unloaded chunks
        if (!world.isAreaLoaded(pos, 3))
            return;

        // if this is no longer valid grass, destroy
        if (!isValidPos(state, world, pos)) {
            world.setBlockAndUpdate(pos, this.dirtState.get());
        } else if (world.getMaxLocalRawBrightness(pos.above()) >= 9) {
            // otherwise, attempt spreading
            for (int i = 0; i < 4; ++i) {
                BlockPos newGrass = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                BlockState newState = type.getStateFromDirt(world.getBlockState(newGrass));
                if (newState != null && canSpread(newState, world, newGrass)) {
                    world.setBlockAndUpdate(newGrass,
                            newState.setValue(SNOWY, world.getBlockState(newGrass.above()).is(Blocks.SNOW)));
                }
            }
        }
    }

    /** Checks if the grass at the given position can spread */
    private static boolean canSpread(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos above = pos.above();
        return isValidPos(state, world, pos) && !world.getFluidState(above).is(FluidTags.WATER);
    }

    /** Checks if the position can be slime grass */
    private static boolean isValidPos(BlockState targetState, LevelReader world, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = world.getBlockState(above);
        // under snow is fine
        if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        // under liquid is not fine
        if (aboveState.getFluidState().getAmount() == 8) {
            return false;
        }
        // fallback to light level check
        return LightEngine.getLightBlockInto(world, targetState, pos, aboveState, above, Direction.UP,
                aboveState.getLightBlock(world, above)) < world.getMaxLightLevel();
    }
}
