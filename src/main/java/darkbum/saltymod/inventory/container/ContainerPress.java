package darkbum.saltymod.inventory.container;

import darkbum.saltymod.inventory.slot.SlotMachineOutput;
import darkbum.saltymod.inventory.slot.SlotPressInput;
import darkbum.saltymod.inventory.slot.SlotPressVessel;
import darkbum.saltymod.util.MachineUtilRegistry;
import darkbum.saltymod.tileentity.TileEntityPress;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerPress extends ContainerProcessingMachine<TileEntityPress> {

    private static final int SLOT_INPUT = 0;
    private static final int SLOT_OUTPUT_1 = 1;
    private static final int SLOT_OUTPUT_2 = 2;
    private static final int SLOT_VESSEL = 3;
    private static final int SLOT_COUNT_MACHINE = 4;

    public ContainerPress(InventoryPlayer playerInventory, TileEntityPress tile) {
        super(tile, SLOT_COUNT_MACHINE);

        addSlotToContainer(new SlotPressInput(playerInventory.player, tile, SLOT_INPUT, 80, 17));
        addSlotToContainer(new SlotMachineOutput(tile, SLOT_OUTPUT_1, 62, 55));
        addSlotToContainer(new SlotMachineOutput(tile, SLOT_OUTPUT_2, 98, 55));
        addSlotToContainer(new SlotPressVessel(tile, SLOT_VESSEL, 26, 55));
        addPlayerSlots(playerInventory);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stackInSlot = slot.getStack();
        ItemStack original = stackInSlot.copy();

        if (slotIndex == SLOT_INPUT || slotIndex == SLOT_OUTPUT_1 || slotIndex == SLOT_OUTPUT_2) {
            if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, false)) return null;
            slot.onSlotChange(stackInSlot, original);

        } else if (slotIndex == SLOT_VESSEL) {
            if (!MachineUtilRegistry.isValidVessel(stackInSlot)
                || !mergeItemStack(stackInSlot, playerInvStart, totalSlots, false)) return null;
            slot.onSlotChange(stackInSlot, original);

        } else if (MachineUtilRegistry.isValidVessel(stackInSlot)) {
            if (!mergeItemStack(stackInSlot, SLOT_VESSEL, SLOT_VESSEL + 1, false)
                && !mergeItemStack(stackInSlot, SLOT_INPUT, SLOT_INPUT + 1, false)) return null;

        } else if (!mergeItemStack(stackInSlot, SLOT_INPUT, SLOT_INPUT + 1, false)
            && !mergeItemStack(stackInSlot, playerInvStart, hotbarStart, false)) {
            return null;
        }

        if (!commitTransfer(slot, stackInSlot, original)) return null;

        slot.onPickupFromSlot(player, stackInSlot);
        return original;
    }
}
