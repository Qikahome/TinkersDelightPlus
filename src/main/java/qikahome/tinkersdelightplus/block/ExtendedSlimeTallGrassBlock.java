package qikahome.tinkersdelightplus.block;

import slimeknights.tconstruct.world.block.SlimeTallGrassBlock;

public class ExtendedSlimeTallGrassBlock extends SlimeTallGrassBlock {

    private final ExtendedFoliageType type;

    public ExtendedSlimeTallGrassBlock(Properties properties, ExtendedFoliageType type) {
        super(properties, null);
        this.type = type;
    }

    public ExtendedFoliageType getExtendedFoliageType() {
        return type;
    }
}
