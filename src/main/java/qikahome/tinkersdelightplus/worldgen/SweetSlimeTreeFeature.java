package qikahome.tinkersdelightplus.worldgen;

import com.mojang.serialization.Codec;
import java.util.function.BiConsumer;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import slimeknights.tconstruct.common.TinkerTags;

/**
 * 甜蜜糖果树地物：树形走原版 {@link TreeConfiguration}（樱桃树形），
 * 但落点检查要求下方方块属于 SLIMY_SOIL 标签。
 * 原版 {@code TreeFeature.place} 是 final 的，通过 AT 放开了 {@code doPlace} 以便在放置前插入检查。
 */
public class SweetSlimeTreeFeature extends TreeFeature {

    public SweetSlimeTreeFeature(Codec<TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    protected boolean doPlace(WorldGenLevel level, RandomSource random, BlockPos origin,
                              BiConsumer<BlockPos, BlockState> trunkBlocks,
                              BiConsumer<BlockPos, BlockState> logBlocks,
                              FoliagePlacer.FoliageSetter leavesSetter,
                              TreeConfiguration config) {
        // 落点必须是黏液土壤
        BlockPos below = origin.below();
        if (!level.getBlockState(below).is(TinkerTags.Blocks.SLIMY_SOIL)) {
            return false;
        }
        // 照抄 TCon SlimeTreeFeature.setDirtAt：原版 TreeFeature 会用 dirt_provider 换土，
        // 这里还原地面——原本是 minecraft:dirt 就保持 dirt，原本是黏液地面/草则原样保留，避免吞掉甜蜜草泥
        BlockState originalGround = level.getBlockState(below);
        boolean placed = super.doPlace(level, random, origin, trunkBlocks, logBlocks, leavesSetter, config);
        if (placed) {
            BlockState restore = originalGround.is(BlockTags.DIRT) ? Blocks.DIRT.defaultBlockState() : originalGround;
            level.setBlock(below, restore, 2);
        }
        return placed;
    }
}
