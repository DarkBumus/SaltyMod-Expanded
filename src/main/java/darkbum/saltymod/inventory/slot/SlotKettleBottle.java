package darkbum.saltymod.inventory.slot;

import darkbum.saltymod.tileentity.TileEntityKettle;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotKettleBottle extends Slot {

    public SlotKettleBottle(IInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return TileEntityKettle.isValidBottle(stack);
    }
}
