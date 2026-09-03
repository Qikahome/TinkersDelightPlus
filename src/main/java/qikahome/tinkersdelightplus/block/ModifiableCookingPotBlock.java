package qikahome.tinkersdelightplus.block;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.EmptyHandler;
import qikahome.tconlib.placeabletool.PlacedToolBlock;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import qikahome.tinkersdelightplus.menu.TinkerCookingPotMenu;
import qikahome.tinkersdelightplus.modifier.CookingPotModifierModule;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.tools.nbt.MaterialIdNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import vectorwing.farmersdelight.common.block.CookingPotBlock;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

/** 可放置工匠厨锅：复用 FarmersDelight 烹饪锅方块逻辑，方块实体存工具并实现可放置工具接口 */
public class ModifiableCookingPotBlock extends CookingPotBlock {

  private static BlockEntityType<ModifiableCookingPotBlockEntity> getType() {
    return ModRegistry.modifiableCookingPotEntity.get();
  }

  public ModifiableCookingPotBlock(Properties properties) {
    super(properties);
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new ModifiableCookingPotBlockEntity(pos, state);
  }

  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
      BlockEntityType<T> type) {
    // 官方 getTicker 只认官方 type（会返回 null），这里匹配自定义 type；客户端跑动画 tick，服务端跑烹饪 tick
    return type == getType()
        ? level.isClientSide
            ? createTickerHelper(type, getType(), CookingPotBlockEntity::animationTick)
            : createTickerHelper(type, getType(), CookingPotBlockEntity::cookingTick)
        : null;
  }

  @Override
  public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
    // 中键选取：返回放置的工具
    if (level.getBlockEntity(pos) instanceof ModifiableCookingPotBlockEntity ptbe) {
      return ptbe.getStack().copy();
    }
    return ItemStack.EMPTY;
  }

  @Override
  public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    // 方块被替换/破坏时弹出放置的工具（容器食材仍由官方 onRemove 掉落）
    if (!level.isClientSide && !oldState.is(newState.getBlock())) {
      BlockEntity be = level.getBlockEntity(pos);
      if (be instanceof ModifiableCookingPotBlockEntity ptbe && !ptbe.getStack().isEmpty()) {
        ItemEntity itementity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
            ptbe.getStack().copy());
        itementity.setDeltaMovement(level.random.triangle(0.0D, 0.11485000171139836D),
            level.random.triangle(0.2D, 0.11485000171139836D),
            level.random.triangle(0.0D, 0.11485000171139836D));
        level.addFreshEntity(itementity);
      }
    }
    super.onRemove(oldState, level, pos, newState, isMoving);
  }

  @Override
  public PushReaction getPistonPushReaction(BlockState state) {
    // 活塞推动时销毁并掉落工具（走 onRemove），避免 BE 跟随移动导致工具丢失
    return PushReaction.DESTROY;
  }

  public static class ModifiableCookingPotBlockEntity extends CookingPotBlockEntity
      implements PlacedToolBlock.IToolBlockEntity {

    private ItemStack stack = ItemStack.EMPTY;
    private ToolStack cachedTool;
    private IItemHandlerModifiable cachedHandler;

    public ModifiableCookingPotBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
      super.load(tag);
      this.stack = ItemStack.of(tag.getCompound("tool"));
      this.cachedTool = null;
      this.cachedHandler = null;
      RetexturedHelper.onTextureUpdated(this);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
      super.saveAdditional(tag);
      tag.put("tool", getStack().save(new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag() {
      // FD 的 getUpdateTag 只写物品槽（writeItems），不带 saveAdditional 的字段；
      // 必须补上 tool，否则客户端 BE 拿不到工具，渲染不上色
      CompoundTag tag = super.getUpdateTag();
      CompoundTag itemTag = new CompoundTag();
      this.stack.save(itemTag);
      tag.put("tool", itemTag);
      return tag;
    }

    @Override
    public BlockEntityType<?> getType() {
      return ModifiableCookingPotBlock.getType();
    }

    @Override
    public ModelData getModelData() {
      TinkersDelightPlus.LOGGER.info("get model data, stack: {}", stack);
      return ModelData.builder()
          .with(ModelProperties.MATERIALS, MaterialIdNBT.from(stack))
          .build();
    }

    @Override
    public void setStack(ItemStack stack) {
      this.stack = stack;
      this.cachedTool = null;
      this.cachedHandler = null;
      super.load(CookingPotModifierModule.loadMeal(getToolStack()));
      setChanged();
      // 服务端变更后主动推送更新包到客户端（否则客户端 BE 一直是空数据，渲染不上色）
      if (level != null && !level.isClientSide) {
        BlockState state = level.getBlockState(worldPosition);
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
      }
      RetexturedHelper.onTextureUpdated(this);
    }

    @Override
    public ItemStack getStack() {
      CookingPotModifierModule.writeMeal(getToolStack(), super.writeMeal(new CompoundTag()));
      return stack;
    }

    @Override
    public ToolStack getToolStack() {
      if (cachedTool == null) {
        cachedTool = ToolStack.from(stack);
      }
      return cachedTool;
    }

    @Override
    public IItemHandlerModifiable getHandler() {
      if (cachedHandler == null) {
        cachedHandler = stack.getCapability(ForgeCapabilities.ITEM_HANDLER)
            .filter(cap -> cap instanceof IItemHandlerModifiable)
            .map(cap -> (IItemHandlerModifiable) cap)
            .orElseGet(EmptyHandler::new);
      }
      return cachedHandler;
    }

    @Override
    public void addViewer(ServerPlayer player) {
    }

    @Override
    public void removeViewer(ServerPlayer player) {
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory player, Player entity) {
      return new TinkerCookingPotMenu(id, player, this, this.cookingPotData);
    }

    @Override
    public Component getName() {
      return stack != null ? stack.getHoverName() : super.getName();
    }

    @Nullable
    public Component getCustomName() {
      return getName();
    }
  }
}
