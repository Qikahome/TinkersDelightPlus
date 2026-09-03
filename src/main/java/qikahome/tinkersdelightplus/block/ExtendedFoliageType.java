package qikahome.tinkersdelightplus.block;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.block.SlimeGrassBlock;

public interface ExtendedFoliageType {
    BlockState getStateFromDirt(BlockState dirt);

    Block getSlimeSapling();

    Block getSlimeFern();

    Block getSlimeTallGrass();

    ResourceKey<ConfiguredFeature<?, ?>> getTreeFeature(RandomSource random, boolean largeHive);

    static Map<FoliageType, ExtendedFoliageType> map = new HashMap<>();

    static ExtendedFoliageType fromFoliageType(FoliageType foliageType) {
        if (map.get(foliageType) == null)
            map.put(foliageType, new ExtendedFoliageType() {

                @Override
                public BlockState getStateFromDirt(BlockState dirt) {
                    return SlimeGrassBlock.getStateFromDirt(dirt, foliageType);
                }

                @Override
                public Block getSlimeSapling() {
                    return TinkerWorld.slimeSapling.get(foliageType);
                }

                @Override
                public Block getSlimeFern() {
                    return TinkerWorld.slimeFern.get(foliageType);
                }

                @Override
                public Block getSlimeTallGrass() {
                    return TinkerWorld.slimeTallGrass.get(foliageType);
                }

                @Override
                public ResourceKey<ConfiguredFeature<?, ?>> getTreeFeature(RandomSource random, boolean largeHive) {
                    return switch (foliageType) {
                        case EARTH -> TinkerStructures.earthSlimeTree;
                        case SKY -> TinkerStructures.skySlimeTree;
                        case ENDER -> random.nextFloat() < 0.85f ? TinkerStructures.enderSlimeTreeTall : TinkerStructures.enderSlimeTree;
                        case BLOOD -> TinkerStructures.bloodSlimeFungus;
                        case ICHOR -> TinkerStructures.ichorSlimeFungus;
                    };
                }

            });
        return map.get(foliageType);
    }
}
