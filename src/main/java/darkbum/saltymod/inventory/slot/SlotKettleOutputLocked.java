package darkbum.saltymod.inventory.slot;

import darkbum.saltymod.tileentity.TileEntityKettle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public class SlotKettleOutputLocked extends SlotOutputLockedBase {

    public SlotKettleOutputLocked(EntityPlayer player, IInventory inventory, int slotIndex, int x, int y, IInventory keyInventory, int keySlotIndex) {
        super(player, inventory, slotIndex, x, y, keyInventory, keySlotIndex);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        ItemStack key = keyInventory.getStackInSlot(keySlotIndex);
        ItemStack output = getStack();
        return output != null && TileEntityKettle.isValidBottle(key) && key.stackSize >= output.stackSize;
    }

    /** One bottle per taken item. Public so the container's shift-click can call it. */
    @Override
    public void onConsumeKeys(int amountTaken) {
        ItemStack key = keyInventory.getStackInSlot(keySlotIndex);
        if (key == null) return;

        key.stackSize -= amountTaken;
        keyInventory.setInventorySlotContents(keySlotIndex, key.stackSize > 0 ? key : null);
        keyInventory.markDirty();
    }
}
