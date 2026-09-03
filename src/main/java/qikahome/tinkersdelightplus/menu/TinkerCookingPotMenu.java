package qikahome.tinkersdelightplus.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import qikahome.tinkersdelightplus.ModRegistry;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;

public class TinkerCookingPotMenu extends CookingPotMenu {

    private final ContainerLevelAccess canInteractWithCallable;

    public TinkerCookingPotMenu(int windowId, Inventory playerInventory, FriendlyByteBuf data) {
        super(windowId, playerInventory, data);
        this.canInteractWithCallable = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());
    }

    public TinkerCookingPotMenu(int windowId, Inventory playerInventory, CookingPotBlockEntity blockEntity,
            ContainerData cookingPotData) {
        super(windowId, playerInventory, blockEntity, cookingPotData);
        this.canInteractWithCallable = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());
    }

    public MenuType<?> getType() {
        return ModRegistry.tinkerCookingPotMenu.get();
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return stillValid(this.canInteractWithCallable, playerIn, ModRegistry.modifiableCookingPot.get());
    }
}
