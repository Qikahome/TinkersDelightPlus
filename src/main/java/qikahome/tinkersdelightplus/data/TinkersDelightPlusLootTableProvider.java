package qikahome.tinkersdelightplus.data;

import java.util.List;
import java.util.Set;

import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class TinkersDelightPlusLootTableProvider extends LootTableProvider {
    public TinkersDelightPlusLootTableProvider(PackOutput packOutput) {
        super(packOutput, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(TinkersDelightPlusBlockLootProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(TinkersDelightPlusEntityLootProvider::new, LootContextParamSets.ENTITY)));
    }
}
