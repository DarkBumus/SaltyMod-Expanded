package darkbum.saltymod.inventory.container;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.inventory.slot.SlotKettleBottle;
import darkbum.saltymod.inventory.slot.SlotKettleOutputLocked;
import darkbum.saltymod.tileentity.TileEntityKettle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerKettle extends ContainerProcessingMachine<TileEntityKettle> {

    private static final int INGREDIENT_COUNT = 4;
    public static final int SLOT_OUTPUT = TileEntityKettle.slotOutput[0];
    private static final int SLOT_BOTTLE = TileEntityKettle.SLOT_BOTTLE;
    private static final int SLOT_COUNT_MACHINE = 6;

    private int lastWater;

    public ContainerKettle(InventoryPlayer playerInventory, TileEntityKettle tile) {
        super(tile, SLOT_COUNT_MACHINE);

        addIngredientGrid(playerInventory.player, INGREDIENT_COUNT, 2, 40, 17);
        addSlotToContainer(new SlotKettleOutputLocked(playerInventory.player, tile, SLOT_OUTPUT, 116, 26, tile, SLOT_BOTTLE));
        addSlotToContainer(new SlotKettleBottle(tile, SLOT_BOTTLE, 116, 55));
        addPlayerSlots(playerInventory);
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        crafter.sendProgressBarUpdate(this, 1, tile.getFluidAmount());
        lastWater = tile.getFluidAmount();
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();

        int water = tile.getFluidAmount();
        if (water != lastWater) {
            for (ICrafting crafter : crafters) {
                crafter.sendProgressBarUpdate(this, 1, water);
            }
            lastWater = water;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void updateProgressBar(int id, int value) {
        super.updateProgressBar(id, value);
        if (id == 1) tile.setClientWater(value);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stackInSlot = slot.getStack();
        ItemStack original = stackInSlot.copy();

        if (slotIndex == SLOT_OUTPUT && slot instanceof SlotKettleOutputLocked lockedSlot) {
            return takeLockedOutput(player, lockedSlot, stackInSlot, original);
        }

        if (slotIndex < playerInvStart) {
            if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, true)) return null;
        } else {
            boolean merged = TileEntityKettle.isValidBottle(stackInSlot)
                ? mergeItemStack(stackInSlot, SLOT_BOTTLE, SLOT_BOTTLE + 1, false)
                : mergeItemStack(stackInSlot, 0, INGREDIENT_COUNT, false);

            if (!merged && !mergeWithinPlayerInventory(stackInSlot, slotIndex)) return null;
        }

        if (!commitTransfer(slot, stackInSlot, original)) return null;

        slot.onPickupFromSlot(player, stackInSlot);
        return original;
    }

    /** Charges exactly as many bottles as items actually moved, and skips onPickupFromSlot so nothing is charged twice. */
    private ItemStack takeLockedOutput(EntityPlayer player, SlotKettleOutputLocked slot, ItemStack stackInSlot, ItemStack original) {
        if (!slot.canTakeStack(player)) return null;
        if (!mergeItemStack(stackInSlot, playerInvStart, totalSlots, true)) return null;

        slot.onConsumeKeys(original.stackSize - stackInSlot.stackSize);
        commitTransfer(slot, stackInSlot, original);
        return original;
    }
}
