package qikahome.tinkersdelightplus.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeNyliumBlock;

public class ExtendedSlimeNyliumBlock extends SlimeNyliumBlock {

    // 用于自定义草类型的（dirtState 必须传，否则退化时查官方 DirtType 表会落到原版泥土）
    public ExtendedSlimeNyliumBlock(Properties properties, ExtendedFoliageType type, Supplier<BlockState> dirtState) {
        super(properties, null);
        this.type = type;
        this.dirtState = dirtState;
    }

    // 用于原版草类型+自定义泥土的
    public ExtendedSlimeNyliumBlock(Properties properties, FoliageType type, Supplier<BlockState> dirtState) {
        super(properties, type);
        this.type = ExtendedFoliageType.fromFoliageType(type);
        this.dirtState = dirtState;
    }

    private final ExtendedFoliageType type;
    private final Supplier<BlockState> dirtState;

    @Override
    public void performBonemeal(ServerLevel world, RandomSource rand, BlockPos pos, BlockState state) {
        ExtendedSlimeGrassBlock.growGrass(world, rand, pos, TinkerTags.Blocks.SLIMY_NYLIUM, type, true, true);
    }

    @SuppressWarnings("deprecation")
    @Deprecated
    @Override
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!isDarkEnough(state, world, pos)) {
            world.setBlockAndUpdate(pos, this.dirtState.get());
        }
    }

    /** Copied from {@link SlimeNyliumBlock}: checks if the nylium can survive at this position. */
    private static boolean isDarkEnough(BlockState state, LevelReader reader, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = reader.getBlockState(above);
        int light = LightEngine.getLightBlockInto(reader, state, pos, aboveState, above, Direction.UP,
                aboveState.getLightBlock(reader, above));
        return light < reader.getMaxLightLevel();
    }
}
