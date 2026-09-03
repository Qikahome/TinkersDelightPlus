package qikahome.tinkersdelightplus.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.concurrent.CompletableFuture;

/** Fluid tags for the sweet slime fluid, mirrors TConstruct's FluidTagProvider */
public class TinkersDelightPlusFluidTagProvider extends FluidTagsProvider {
    public TinkersDelightPlusFluidTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                              ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, TinkersDelightPlus.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        // 本地 tag：still + flowing 两种形态都要（同 TCon 的 fluidTag 写法）
        this.tag(ModRegistry.sweetSlime.getLocalTag()).add(ModRegistry.sweetSlime.getStill(), ModRegistry.sweetSlime.getFlowing());
        // 加入 tconstruct:slime，运行时与 TCon 的 tag 内容合并
        this.tag(TinkerTags.Fluids.SLIME).addTag(ModRegistry.sweetSlime.getLocalTag());
    }
}
