package qikahome.tinkersdelightplus.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.world.block.SlimeLeavesBlock;

public class ExtendedSlimeLeavesBlock extends SlimeLeavesBlock {

    private final ExtendedFoliageType type;

    public ExtendedSlimeLeavesBlock(Properties properties, ExtendedFoliageType type) {
        super(properties, null);
        this.type = type;
    }

    public ExtendedFoliageType getExtendedFoliageType() {
        return type;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        // 复用樱花树落花逻辑：10% 概率在下方飘落花瓣
        if (random.nextInt(10) == 0) {
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            VoxelShape belowShape = belowState.getCollisionShape(level, below);
            if (!Block.isFaceFull(belowShape, Direction.UP)) {
                ParticleUtils.spawnParticleBelow(level, pos, random, ModRegistry.sweetSlimeLeavesParticle.get());
            }
        }
    }

}
