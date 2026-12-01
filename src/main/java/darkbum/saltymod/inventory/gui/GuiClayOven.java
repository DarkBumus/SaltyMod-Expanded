package darkbum.saltymod.inventory.gui;

import darkbum.saltymod.inventory.container.ContainerClayOven;
import darkbum.saltymod.tileentity.TileEntityClayOven;
import net.minecraft.entity.player.InventoryPlayer;

public class GuiClayOven extends GuiLockedOutputMachine<TileEntityClayOven> {

    public GuiClayOven(InventoryPlayer inventoryPlayer, TileEntityClayOven tile) {
        super(new ContainerClayOven(inventoryPlayer, tile), tile, "clay_oven", ContainerClayOven.SLOT_OUTPUT, 81, 50, 129);
    }
}
