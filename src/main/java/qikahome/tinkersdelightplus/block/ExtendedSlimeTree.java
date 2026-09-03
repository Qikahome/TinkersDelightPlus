package qikahome.tinkersdelightplus.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import slimeknights.tconstruct.world.worldgen.trees.SlimeTree;

public class ExtendedSlimeTree extends SlimeTree {

    public ExtendedSlimeTree(ExtendedFoliageType type) {
        super(null);
        this.type = type;
    }

    private final ExtendedFoliageType type;

    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean largeHive) {
        return type.getTreeFeature(random, largeHive);
    }
}
