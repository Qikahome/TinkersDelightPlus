package qikahome.tinkersdelightplus.modifier;

import java.util.List;

import com.c2h6s.etstlib.register.EtSTLibHooks;
import com.c2h6s.etstlib.tool.hooks.CustomBarDisplayModifierHook;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.items.ItemStackHandler;
import qikahome.tconlib.TconLib;
import qikahome.tconlib.hook.ImageTooltipModifierHook;
import qikahome.tconlib.placeabletool.hook.ToolPlacingModifierHook;
import qikahome.tinkersdelightplus.ModRegistry;
import qikahome.tinkersdelightplus.TinkersDelightPlus;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.loadable.record.SingletonLoader;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import vectorwing.farmersdelight.client.gui.CookingPotTooltip;
import vectorwing.farmersdelight.common.block.CookingPotBlock;

public enum CookingPotModifierModule
        implements ModifierModule, ToolPlacingModifierHook, CustomBarDisplayModifierHook, ImageTooltipModifierHook {
    INSTANCE;

    public static final RecordLoadable<CookingPotModifierModule> LOADER = new SingletonLoader<CookingPotModifierModule>(
            INSTANCE);
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider
            .defaultHooks(new ModuleHook[] { TconLib.TOOL_PLACING_MODIFIER_HOOK, EtSTLibHooks.CUSTOM_BAR,
                    TconLib.IMAGE_TOOLTIP_MODIFIER_HOOK });
    private static final int BAR_COLOR = Mth.color(0.4F, 0.4F, 1.0F) | 0xff000000;
    /** 厨锅物品在工具持久 NBT 里的存储 key（不经 GUI，仅逻辑层读写） */
    private static final ResourceLocation INVENTORY_KEY = TinkersDelightPlus.getResource("cooking_pot_inventory");

    /** 把物品写入厨锅的持久 NBT；空栈会移除该 key */
    public static void writeMeal(IToolStackView tool, CompoundTag meal) {
        ModDataNBT data = tool.getPersistentData();
        if (meal.isEmpty()) {
            data.remove(INVENTORY_KEY);
        } else {
            data.put(INVENTORY_KEY, meal);
        }
    }

    public static int getServingCount(IToolStackView tool) {
        CompoundTag nbt = tool.getPersistentData().getCompound(INVENTORY_KEY);
        if (nbt == null) {
            return 0;
        } else {
            ItemStack mealStack = getMealFromTag(nbt);
            return mealStack.getCount();
        }
    }

    public static ItemStack getMealFromTool(IToolStackView tool) {
        return getMealFromTag(tool.getPersistentData().getCompound(INVENTORY_KEY));
    }

    public static ItemStack getMealFromTag(CompoundTag compound) {
        CompoundTag inventoryTag = compound.getCompound("Inventory");
        if (inventoryTag.contains("Items", 9)) {
            ItemStackHandler handler = new ItemStackHandler();
            handler.deserializeNBT(inventoryTag);
            return handler.getStackInSlot(6);
        }
        return ItemStack.EMPTY;
    }

    /** 从厨锅的持久 NBT 取出物品 */
    public static CompoundTag loadMeal(IToolStackView tool) {
        return tool.getPersistentData().getCompound(INVENTORY_KEY);
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }

    @Override
    public BlockState onPlace(IToolStackView arg0, ModifierEntry arg1, UseOnContext arg2, BlockPlaceContext arg3,
            InteractionSource arg4, BlockState arg5, ItemStack arg6) {
        // 放置成工匠厨锅：沿用放置方向，但烹饪锅只接受水平朝向（竖直放置默认北）
        Direction facing = arg5.getValue(BlockStateProperties.FACING);
        if (!facing.getAxis().isHorizontal()) {
            facing = Direction.NORTH;
        }
        return ModRegistry.modifiableCookingPot.get().defaultBlockState().setValue(CookingPotBlock.FACING, facing);
    }

    @Override
    public RecordLoadable<? extends ModifierModule> getLoader() {
        return LOADER;
    }

    @Override
    public String barId(IToolStackView arg0, ModifierEntry arg1, int arg2) {
        return INVENTORY_KEY.toString();
    }

    @Override
    public int getBarRGB(IToolStackView arg0, ModifierEntry arg1, int arg2) {
        return BAR_COLOR;
    }

    @Override
    public Vec2 getBarXYSize(IToolStackView arg0, ModifierEntry arg1, int arg2) {
        return new Vec2(Math.min(1 + 12 * getServingCount(arg0) / 64, 13), 1);
    }

    @Override
    public boolean showBar(IToolStackView arg0, ModifierEntry arg1, int arg2) {
        return getServingCount(arg0) > 0;
    }

    @Override
    public TooltipComponent getTooltipImage(IToolStackView arg0, ModifierEntry arg1) {
        ItemStack mealStack = getMealFromTool(arg0);
        return new CookingPotTooltip.CookingPotTooltipComponent(mealStack);
    }

}
