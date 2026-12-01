package darkbum.saltymod.inventory.container;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.inventory.slot.SlotMachineIngred;
import darkbum.saltymod.tileentity.TileEntityProcessingMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public abstract class ContainerProcessingMachine<T extends TileEntityProcessingMachine> extends Container {

    protected final T tile;

    protected final int playerInvStart;
    protected final int hotbarStart;
    protected final int totalSlots;

    private int lastProgress;

    protected ContainerProcessingMachine(T tile, int machineSlotCount) {
        this.tile = tile;
        this.playerInvStart = machineSlotCount;
        this.hotbarStart = playerInvStart + 27;
        this.totalSlots = hotbarStart + 9;
    }

    /** Adds ingredient slots 0..count-1 in a grid. */
    protected final void addIngredientGrid(EntityPlayer player, int count, int columns, int x, int y) {
        for (int i = 0; i < count; i++) {
            addSlotToContainer(new SlotMachineIngred(player, tile, i, x + 18 * (i % columns), y + 18 * (i / columns)));
        }
    }

    /** Call last in the constructor, after the machine's own slots. */
    protected final void addPlayerSlots(InventoryPlayer inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        crafter.sendProgressBarUpdate(this, 0, tile.progress);
        lastProgress = tile.progress;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();

        if (lastProgress != tile.progress) {
            for (ICrafting crafter : crafters) {
                crafter.sendProgressBarUpdate(this, 0, tile.progress);
            }
            lastProgress = tile.progress;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void updateProgressBar(int id, int value) {
        if (id == 0) tile.progress = value;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.isUseableByPlayer(player);
    }

    /** Shift-click inside the player inventory: main inventory <-> hotbar. */
    protected final boolean mergeWithinPlayerInventory(ItemStack stack, int slotIndex) {
        if (slotIndex < hotbarStart) return mergeItemStack(stack, hotbarStart, totalSlots, false);
        if (slotIndex < totalSlots) return mergeItemStack(stack, playerInvStart, hotbarStart, false);
        return false;
    }

    /** Updates the source slot after a shift-click. Returns false if nothing was actually moved. */
    protected final boolean commitTransfer(Slot slot, ItemStack remaining, ItemStack original) {
        if (remaining.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        return remaining.stackSize != original.stackSize;
    }
}
