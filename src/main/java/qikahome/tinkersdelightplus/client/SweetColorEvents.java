package qikahome.tinkersdelightplus.client;

import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.client.SlimeColorizer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Registers the sweet slime color handlers and colormap reload listener */
@EventBusSubscriber(modid = TinkersDelightPlus.MODID, value = Dist.CLIENT, bus = Bus.MOD)
public class SweetColorEvents {
  @SubscribeEvent
  static void addResourceListener(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener(new SweetColorReloadListener());
  }

  @SubscribeEvent
  static void registerBlockColorHandlers(RegisterColorHandlersEvent.Block event) {
    // grass using vanilla foliage types color by their foliage type (tconstruct colorizer)
    for (FoliageType type : FoliageType.values()) {
      event.register((state, reader, pos, index) -> getSlimeColorByPos(pos, type), ModRegistry.sweetSlimeGrass.get(type));
    }
    // sweet foliage blocks use the sweet colorizer
    event.register((state, reader, pos, index) -> SweetColorizer.getColorForPos(pos), getSweetFoliageBlocks().toArray(new Block[0]));
    // 糖心瓜藤：粉色藤（复用甜蜜色的淡粉色 DEFAULT_COLOR）
    event.register((state, reader, pos, index) -> SweetColorizer.DEFAULT_COLOR,
            ModRegistry.sweetMelonStem.get(), ModRegistry.attachedSweetMelonStem.get());
  }

  @SubscribeEvent
  static void registerItemColorHandlers(RegisterColorHandlersEvent.Item event) {
    BlockColors blockColors = event.getBlockColors();
    ItemColors itemColors = event.getItemColors();
    for (Block block : getAllTintedBlocks()) {
      itemColors.register((stack, index) -> blockColors.getColor(block.defaultBlockState(), null, null, index), block);
    }
  }

  /** Gets the tconstruct slime color for the position, falling back to the foliage color for items */
  private static int getSlimeColorByPos(@Nullable BlockPos pos, FoliageType type) {
    return pos == null ? type.getColor() : SlimeColorizer.getColorForPos(pos, type);
  }

  /** Blocks with the sweet foliage tint (custom foliage type) */
  private static List<Block> getSweetFoliageBlocks() {
    List<Block> blocks = new ArrayList<>();
    blocks.add(ModRegistry.sweetSlimeFern.get());
    blocks.add(ModRegistry.sweetSlimeTallGrass.get());
    blocks.add(ModRegistry.pottedSweetSlimeFern.get());
    return blocks;
  }

  /** All blocks with any slime tint, used for item colors */
  private static List<Block> getAllTintedBlocks() {
    List<Block> blocks = new ArrayList<>(getSweetFoliageBlocks());
    blocks.addAll(ModRegistry.sweetSlimeGrass.values());
    return blocks;
  }
}
