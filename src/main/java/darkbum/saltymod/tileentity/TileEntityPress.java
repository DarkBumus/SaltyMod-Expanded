package darkbum.saltymod.tileentity;

import darkbum.saltymod.util.BlockUtils;
import darkbum.saltymod.util.PressingRecipe;
import darkbum.saltymod.util.MachineUtilRegistry;
import darkbum.saltymod.init.ModBlocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityPress extends TileEntityProcessingMachine {

    private static final int[] SLOTS_TOP = new int[]{0};
    private static final int[] SLOTS_BOTTOM = new int[]{1, 2};
    private static final int[] SLOTS_VESSEL = new int[]{3};

    public boolean isMillNearby = false;

    public TileEntityPress() {
        super(4);
    }

    @Override
    protected String getDefaultName() {
        return "container.press";
    }

    @Override
    protected int getProcessDuration() {
        return 100;
    }

    // --- automation ---

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (index == 0) return true;
        if (index == 3) return MachineUtilRegistry.isValidVessel(stack);
        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        if (side == 0) return SLOTS_BOTTOM;
        if (side == 1) return SLOTS_TOP;
        return SLOTS_VESSEL;
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, int side) {
        return isItemValidForSlot(index, stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, int side) {
        return index != 0;
    }

    // --- surroundings: any adjacent heater, and a mill directly behind ---

    @Override
    protected void updateSurroundings() {
        heated = false;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (isHeaterAt(xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ)) {
                heated = true;
                break;
            }
        }
        isMillNearby = checkForMill();
    }

    private boolean checkForMill() {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        if (meta < 0 || meta > 3) return false;

        ForgeDirection back = ForgeDirection.getOrientation(BlockUtils.getBackSide(meta));
        int mx = xCoord + back.offsetX;
        int my = yCoord + back.offsetY;
        int mz = zCoord + back.offsetZ;

        // press meta 0..3 pairs with mill meta 6, 7, 4, 5
        return worldObj.getBlock(mx, my, mz) == ModBlocks.mill
            && worldObj.getBlockMetadata(mx, my, mz) == 4 + ((meta + 2) & 3);
    }

    // --- processing ---

    @Override
    protected boolean canProcess() {
        ItemStack input = inventory[0];
        if (input == null) return false;

        // getRecipeFor already filters on heater, mill and vessel
        PressingRecipe.PressRecipe recipe = PressingRecipe.pressing().getRecipeFor(input, inventory[3], heated, isMillNearby);
        if (recipe == null) return false;

        return canMergeInto(inventory[1], getRecipeOutput(recipe.output1(), recipe, input))
            && canMergeInto(inventory[2], getRecipeOutput(recipe.output2(), recipe, input));
    }

    @Override
    protected void process() {
        ItemStack input = inventory[0];
        if (input == null) return;

        PressingRecipe.PressRecipe recipe = PressingRecipe.pressing().getRecipeFor(input, inventory[3], heated, isMillNearby);
        if (recipe == null) return;

        addToSlot(1, getRecipeOutput(recipe.output1(), recipe, input));
        addToSlot(2, getRecipeOutput(recipe.output2(), recipe, input));

        if (--inventory[0].stackSize <= 0) inventory[0] = null;

        if (recipe.vesselItem() != null
            && inventory[3] != null
            && MachineUtilRegistry.isValidVessel(inventory[3])
            && inventory[3].getItem() == recipe.vesselItem().getItem()) {
            if (--inventory[3].stackSize <= 0) inventory[3] = null;
        }
    }

    private ItemStack getRecipeOutput(ItemStack output, PressingRecipe.PressRecipe recipe, ItemStack input) {
        if (output == null) return null;

        ItemStack result = output.copy();
        if (recipe.copyInputMeta()) result.setItemDamage(input.getItemDamage());
        return result;
    }
}
