package qikahome.tinkersdelightplus.fluid;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.mantle.fluid.TextureFluidType;
import slimeknights.tconstruct.common.TinkerTags;

/** 甜蜜黏液流体类型：史莱姆不会在其中溺水（与 TCon SlimeFluidType 行为一致） */
public class SweetSlimeFluidType extends TextureFluidType {

    public SweetSlimeFluidType(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canDrownIn(LivingEntity entity) {
        return !entity.getType().is(TinkerTags.EntityTypes.SLIMES);
    }
}
