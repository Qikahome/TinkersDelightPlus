package qikahome.tinkersdelightplus.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.TinkerWorld;

import static qikahome.tinkersdelightplus.TinkersDelightPlus.getResource;
import static net.minecraft.world.entity.EntityType.*;
import java.util.concurrent.CompletableFuture;

/** 实体标签：三只新史莱姆加入 TCon 的 slimes 标签（forge:slimes）与青蛙食物标签 */
public class TinkersDelightPlusEntityTypeTagProvider extends EntityTypeTagsProvider {
    public TinkersDelightPlusEntityTypeTagProvider(PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, TinkersDelightPlus.MODID, existingFileHelper);
    }

    public static final TagKey<EntityType<?>> DEBUFFING = TagKey.create(Registries.ENTITY_TYPE,
            getResource("debuffing"));

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        this.tag(TinkerTags.EntityTypes.SLIMES).add(
                ModRegistry.sweetSlimeEntity.get(), ModRegistry.honeySlimeEntity.get(),
                ModRegistry.cottonCandyCubeEntity.get());
        this.tag(EntityTypeTags.FROG_FOOD).add(
                ModRegistry.sweetSlimeEntity.get(), ModRegistry.honeySlimeEntity.get(),
                ModRegistry.cottonCandyCubeEntity.get());
        this.tag(DEBUFFING).add(
                CAVE_SPIDER, STRAY, WITCH, WITHER, WITHER_SKELETON, ELDER_GUARDIAN, BEE, SHULKER, PUFFERFISH, HUSK,
                WARDEN, TinkerWorld.enderSlimeEntity.get(), ModRegistry.sweetSlimeEntity.get());
    }
}
