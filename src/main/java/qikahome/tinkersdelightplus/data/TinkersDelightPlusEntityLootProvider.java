package qikahome.tinkersdelightplus.data;

import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.advancements.critereon.SlimePredicate;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext.EntityTarget;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.ForgeRegistries;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.tconstruct.world.entity.ArmoredSlimeEntity;

import javax.annotation.Nullable;

import com.cxxxxxlt.tinkers_delight.Register.ModItems;

import java.util.Map.Entry;
import java.util.stream.Stream;

/** Entity loot tables for the sweet and honey slimes, mirrors the TConstruct slime drops */
public class TinkersDelightPlusEntityLootProvider extends EntityLootSubProvider {
    protected TinkersDelightPlusEntityLootProvider() {
        super(FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return ForgeRegistries.ENTITY_TYPES.getEntries().stream()
                .filter(entry -> TinkersDelightPlus.MODID.equals(entry.getKey().location().getNamespace()))
                .map(Entry::getValue);
    }

    @Override
    public void generate() {
        // 甜蜜史莱姆：普通掉甜蜜黏液球，金属变种（light candy）掉光之糖果
        this.add(ModRegistry.sweetSlimeEntity.get(), dropSlimeDrops(ModRegistry.sweetSlimeBall.get(), ModRegistry.lightCandy.get()));
        // 蜂蜜史莱姆：普通掉蜜脾，金属变种（pig iron）掉生铁碎片
        this.add(ModRegistry.honeySlimeEntity.get(), dropSlimeDrops(Items.HONEYCOMB, ModRegistry.pigIronShard.get()));
        // 棉花糖方块：掉光之糖果，无金属变种（对应粘土怪掉黏土）
        this.add(ModRegistry.cottonCandyCubeEntity.get(), dropSlimeDrops(ModItems.COTTON_CANDY.get(), null));
    }

    /** Drops an item using the same chances as slimeballs */
    private static LootPoolEntryContainer.Builder<?> slimeball(Item item) {
        return LootItem.lootTableItem(item)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0.0F, 1.0F)));
    }

    /** Drops a single item when killed by a frog */
    private static LootPoolEntryContainer.Builder<?> frogball(Item item) {
        return LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)));
    }

    /** Drops the slime drop, or the shard when the slime is the metal variant. Only small (size 1) slimes drop loot. */
    private LootTable.Builder dropSlimeDrops(Item drop, @Nullable Item shard) {
        LootItemCondition.Builder small = smallSlime();
        LootItemCondition.Builder killedByFrog = killedByFrog();
        LootPool.Builder noFrog = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).when(killedByFrog.invert()).when(small);
        LootPool.Builder frog = LootPool.lootPool().setRolls(ConstantValue.exactly(1)).when(killedByFrog).when(small);
        // metal slimes drop the shard instead of the normal drop, matching tconstruct
        CompoundTag isMetal = new CompoundTag();
        isMetal.putBoolean(ArmoredSlimeEntity.TAG_METAL, true);
        LootItemCondition.Builder predicate = LootItemEntityPropertyCondition.hasProperties(EntityTarget.THIS,
                EntityPredicate.Builder.entity().nbt(new NbtPredicate(isMetal)));
        if (shard != null) {
            noFrog.add(slimeball(drop).when(predicate.invert()));
            noFrog.add(slimeball(shard).when(predicate));
            frog.add(frogball(drop).when(predicate.invert()));
            frog.add(frogball(shard).when(predicate));
        } else {
            noFrog.add(slimeball(drop));
            frog.add(frogball(drop));
        }
        return LootTable.lootTable().withPool(noFrog).withPool(frog);
    }

    /** Condition for a size 1 slime */
    private static LootItemCondition.Builder smallSlime() {
        return LootItemEntityPropertyCondition.hasProperties(EntityTarget.THIS,
                EntityPredicate.Builder.entity().subPredicate(SlimePredicate.sized(MinMaxBounds.Ints.exactly(1))));
    }
}
