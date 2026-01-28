package ltd.opens.mg.mc.core.blueprint.inventory;

import ltd.opens.mg.mc.core.registry.MGMCRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class BlueprintWorkbenchMenu extends AbstractContainerMenu {
    private final Player player;

    public BlueprintWorkbenchMenu(int containerId, Inventory playerInventory) {
        super(MGMCRegistries.BLUEPRINT_WORKBENCH_MENU, containerId);
        this.player = playerInventory.player;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
    
    public ItemStack getTargetItem() {
        return this.player.getMainHandItem();
    }
}
