package darkbum.saltymod.inventory.container;

import darkbum.saltymod.inventory.slot.SlotCookingPotBowl;
import darkbum.saltymod.inventory.slot.SlotCookingPotOutputLocked;
import darkbum.saltymod.inventory.slot.SlotCookingPotPinch;
import darkbum.saltymod.util.MachineUtilRegistry;
import darkbum.saltymod.tileentity.TileEntityCookingPot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerCookingPot extends ContainerProcessingMachine<TileEntityCookingPot> {

    private static final int INGREDIENT_COUNT = 6;
    public static final int SLOT_OUTPUT = TileEntityCookingPot.slotOutput[0];
    private static final int SLOT_PINCH = 7;
    private static final int SLOT_BOWL = 8;
    private static final int SLOT_COUNT_MACHINE = 9;

    public ContainerCookingPot(InventoryPlayer playerInventory, TileEntityCookingPot tile) {
        super(tile, SLOT_COUNT_MACHINE);

        addIngredientGrid(playerInventory.player, INGREDIENT_COUNT, 3, 30, 17);
        addSlotToContainer(new SlotCookingPotOutputLocked(playerInventory.player, tile, SLOT_OUTPUT, 124, 26, tile, SLOT_BOWL));
        addSlotToContainer(new SlotCookingPotPinch(tile, SLOT_PINCH, 8, 17));
        addSlotToContainer(new SlotCookingPotBowl(tile, SLOT_BOWL, 124, 55));
        addPlayerSlots(playerInventory);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stackInSlot = slot.getStack();
        ItemStack original = stackInSlot.copy();

        if (slotIndex < playerInvStart) {
            if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, true)) return null;
        } else {
            boolean merged = false;

            if (MachineUtilRegistry.isValidPinch(stackInSlot)) {
                merged = mergeItemStack(stackInSlot, SLOT_PINCH, SLOT_PINCH + 1, false);
            } else if (MachineUtilRegistry.isValidBowl(stackInSlot)) {
                merged = mergeItemStack(stackInSlot, SLOT_BOWL, SLOT_BOWL + 1, false);
            } else if (!MachineUtilRegistry.isValidSpade(stackInSlot)) {
                merged = mergeItemStack(stackInSlot, 0, INGREDIENT_COUNT, false);
            }

            if (!merged && !mergeWithinPlayerInventory(stackInSlot, slotIndex)) return null;
        }

        if (!commitTransfer(slot, stackInSlot, original)) return null;

        if (slotIndex == SLOT_OUTPUT && slot instanceof SlotCookingPotOutputLocked lockedSlot) {
            lockedSlot.onConsumeKeys(original.stackSize);
            slot.onPickupFromSlot(player, stackInSlot);
            return null;
        }

        slot.onPickupFromSlot(player, stackInSlot);
        return original;
    }
}
