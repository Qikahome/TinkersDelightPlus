package qikahome.tinkersdelightplus.event;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import qikahome.tinkersdelightplus.loot.SlimeCakeSlices;
import vectorwing.farmersdelight.common.item.KnifeItem.KnifeEvents;
import vectorwing.farmersdelight.common.registry.ModSounds;
import vectorwing.farmersdelight.common.utility.ItemUtils;

/** 手持刀右键 TCon 黏液蛋糕 → 切一刀：BITES+1，掉 1 片 TinkersDelight 蛋糕片（仿 FD 的 KnifeEvents.onCakeInteraction） */
@Mod.EventBusSubscriber(modid = TinkersDelightPlus.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SlimeCakeSliceEvents {

  @SubscribeEvent
  public static void onCakeInteraction(PlayerInteractEvent.RightClickBlock event) {
    Level level = event.getLevel();
    if (level.isClientSide) {
      return;
    }
    Player player = event.getEntity();
    ItemStack held = player.getItemInHand(event.getHand());
    if (!ItemUtils.isKnife(held)) {
      return;
    }
    BlockPos pos = event.getPos();
    BlockState state = level.getBlockState(pos);
    Item slice = SlimeCakeSlices.getSlice(state.getBlock());
    if (slice == null) {
      return;
    }
    // 切一刀：BITES + 1，最后一刀销毁方块
    int bites = state.getValue(CakeBlock.BITES);
    if (bites < 6) {
      level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
    } else {
      level.removeBlock(pos, false);
    }
    // 掉 1 片到蛋糕上方
    
    ItemUtils.spawnItemEntity(level, new ItemStack(slice), (double)pos.getX() + (double)bites * 0.1, (double)pos.getY() + 0.2, (double)pos.getZ() + (double)0.5F, -0.05, (double)0.0F, (double)0.0F);
    level.playSound(null, pos, ModSounds.BLOCK_FOOD_SLICE.get(), SoundSource.PLAYERS, 0.8F, 0.8F);
    player.awardStat(Stats.ITEM_USED.get(held.getItem()));
    event.setCancellationResult(InteractionResult.SUCCESS);
    event.setCanceled(true);
  }
}
