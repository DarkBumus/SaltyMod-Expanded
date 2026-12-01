package darkbum.saltymod.inventory.gui;

import darkbum.saltymod.inventory.container.ContainerCookingPot;
import darkbum.saltymod.tileentity.TileEntityCookingPot;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiCookingPot extends GuiLockedOutputMachine<TileEntityCookingPot> {

    public GuiCookingPot(InventoryPlayer inventoryPlayer, TileEntityCookingPot tile) {
        super(new ContainerCookingPot(inventoryPlayer, tile), tile, "cooking_pot", ContainerCookingPot.SLOT_OUTPUT, 89, 49, 137);
    }
}
