package darkbum.saltymod.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;

public abstract class TileEntityMachine extends TileEntity implements ISidedInventory {

    private static final int[] NO_SLOTS = new int[0];

    protected ItemStack[] inventory;
    private String customName;

    protected TileEntityMachine(int inventorySize) {
        inventory = new ItemStack[inventorySize];
    }

    protected abstract String getDefaultName();

    /** Whether the stack in this slot is dropped when the block is broken. */
    public boolean shouldDropOnBreak(int slot) {
        return true;
    }

    @Override
    public String getInventoryName() {
        return hasCustomInventoryName() ? customName : getDefaultName();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return customName != null && !customName.isEmpty();
    }

    public void setCustomInventoryName(String name) {
        customName = name;
    }

    @Override
    public int getSizeInventory() {
        return inventory.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return inventory[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = inventory[slot];
        if (stack == null) return null;

        if (stack.stackSize <= amount) {
            inventory[slot] = null;
            return stack;
        }

        ItemStack split = stack.splitStack(amount);
        if (stack.stackSize == 0) inventory[slot] = null;
        return split;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = inventory[slot];
        inventory[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        inventory[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    // No automation by default; machines that allow it override these four.
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return NO_SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return false;
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }

    protected static boolean canMergeInto(ItemStack current, ItemStack output) {
        if (output == null || current == null) return true;
        if (!current.isItemEqual(output) || !ItemStack.areItemStackTagsEqual(current, output)) return false;
        return current.stackSize + output.stackSize <= current.getMaxStackSize();
    }

    protected void addToSlot(int slot, ItemStack output) {
        if (output == null) return;
        if (inventory[slot] == null) {
            inventory[slot] = output.copy();
        } else {
            inventory[slot].stackSize += output.stackSize;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        inventory = new ItemStack[inventory.length];

        NBTTagList list = nbt.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < inventory.length) inventory[slot] = ItemStack.loadItemStackFromNBT(tag);
        }

        if (nbt.hasKey("CustomName", 8)) customName = nbt.getString("CustomName");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);

        NBTTagList list = new NBTTagList();
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                inventory[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        nbt.setTag("Items", list);

        if (hasCustomInventoryName()) nbt.setString("CustomName", customName);
    }
}
