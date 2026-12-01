package darkbum.saltymod.inventory.container;

import darkbum.saltymod.inventory.slot.SlotClayOvenOutputLocked;
import darkbum.saltymod.inventory.slot.SlotClayOvenSpade;
import darkbum.saltymod.util.MachineUtilRegistry;
import darkbum.saltymod.tileentity.TileEntityClayOven;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.Objects;

public class ContainerClayOven extends ContainerProcessingMachine<TileEntityClayOven> {

    private static final int INGREDIENT_COUNT = 4;
    public static final int SLOT_OUTPUT = TileEntityClayOven.slotOutput[0];
    private static final int SLOT_SPADE = 5;
    private static final int SLOT_COUNT_MACHINE = 6;

    public ContainerClayOven(InventoryPlayer playerInventory, TileEntityClayOven tile) {
        super(tile, SLOT_COUNT_MACHINE);

        addIngredientGrid(playerInventory.player, INGREDIENT_COUNT, 2, 40, 17);
        addSlotToContainer(new SlotClayOvenOutputLocked(playerInventory.player, tile, SLOT_OUTPUT, 116, 26, tile, SLOT_SPADE));
        addSlotToContainer(new SlotClayOvenSpade(tile, SLOT_SPADE, 116, 55));
        addPlayerSlots(playerInventory);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stackInSlot = slot.getStack();
        ItemStack original = stackInSlot.copy();

        if (slotIndex == SLOT_OUTPUT && slot instanceof SlotClayOvenOutputLocked) {
            return takeLockedOutput(slot, stackInSlot, original);
        }

        if (slotIndex < playerInvStart) {
            if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, true)) return null;
        } else {
            boolean merged = MachineUtilRegistry.isValidSpade(stackInSlot)
                ? mergeItemStack(stackInSlot, SLOT_SPADE, SLOT_SPADE + 1, false)
                : mergeItemStack(stackInSlot, 0, INGREDIENT_COUNT, false);

            if (!merged && !mergeWithinPlayerInventory(stackInSlot, slotIndex)) return null;
        }

        if (!commitTransfer(slot, stackInSlot, original)) return null;

        slot.onPickupFromSlot(player, stackInSlot);
        return original;
    }

    /** Shift-clicking the locked output: checks the spade, then charges it for the taken amount. */
    private ItemStack takeLockedOutput(Slot slot, ItemStack stackInSlot, ItemStack original) {
        ItemStack keyStack = tile.getStackInSlot(SLOT_SPADE);
        if (!MachineUtilRegistry.isValidSpade(keyStack)) return null;

        int amountTaken = stackInSlot.stackSize;
        int durabilityLeft = keyStack.getMaxDamage() - keyStack.getItemDamage();
        if (durabilityLeft < amountTaken) return null;

        if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, true)) return null;

        if (Objects.requireNonNull(keyStack.getItem()).isDamageable()) {
            keyStack.setItemDamage(keyStack.getItemDamage() + amountTaken);
            // the spade breaks once its durability is used up
            tile.setInventorySlotContents(SLOT_SPADE, keyStack.getItemDamage() >= keyStack.getMaxDamage() ? null : keyStack);
            tile.markDirty();
        }

        slot.putStack(null);
        slot.onSlotChanged();
        return original;
    }
}
