package qikahome.tinkersdelightplus.block;

import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import slimeknights.tconstruct.world.block.SlimeSaplingBlock;

public class ExtendedSlimeSaplingBlock extends SlimeSaplingBlock {

    public ExtendedSlimeSaplingBlock(AbstractTreeGrower treeIn, ExtendedFoliageType type, Properties properties) {
        super(treeIn, null, properties);
        this.type = type;
    }

    private final ExtendedFoliageType type;
}
