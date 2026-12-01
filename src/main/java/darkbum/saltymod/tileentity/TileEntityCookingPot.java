package darkbum.saltymod.tileentity;

import darkbum.saltymod.util.IngredientRecipeRegistry;
import darkbum.saltymod.util.PotcookingRecipe;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Tile Entity class for the cooking pot block.
 * The cooking pot is a tile entity container block that produces items in a cooking context.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class TileEntityCookingPot extends TileEntityIngredientMachine<PotcookingRecipe.PotRecipe> {

    public static final int[] slotOutput = new int[]{6};
    private static final int[] SLOTS_INPUT = new int[]{0, 1, 2, 3, 4, 5, 7};

    public boolean isOutputBucketRecipe = false;

    public TileEntityCookingPot() {
        super(9);
    }

    @Override
    protected String getDefaultName() {
        return "container.cooking_pot";
    }

    @Override
    protected int getProcessDuration() {
        return 200;
    }

    @Override
    protected IngredientRecipeRegistry<PotcookingRecipe.PotRecipe> getRegistry() {
        return PotcookingRecipe.cooking();
    }

    @Override
    protected int[] getInputSlots() {
        return SLOTS_INPUT;
    }

    @Override
    protected int getOutputSlot() {
        return slotOutput[0];
    }

    @Override
    public boolean shouldDropOnBreak(int slot) {
        return slot != slotOutput[0]; // preserved original behavior, see notes
    }

    @Override
    protected boolean canAcceptOutput(PotcookingRecipe.PotRecipe recipe) {
        if (recipe.output() == null || inventory[getOutputSlot()] == null) return true;
        if (isOutputBucketRecipe != recipe.isBucketRecipe()) return false;
        return super.canAcceptOutput(recipe);
    }

    @Override
    protected ItemStack getContainerItem(PotcookingRecipe.PotRecipe recipe, ItemStack input) {
        return recipe.isBucketRecipe() ? null : super.getContainerItem(recipe, input);
    }

    @Override
    protected void onOutputStackCreated(PotcookingRecipe.PotRecipe recipe) {
        isOutputBucketRecipe = recipe.isBucketRecipe();
    }

    @Override
    protected float getXpAmount(PotcookingRecipe.PotRecipe recipe) {
        return recipe.xpChance();
    }

    public boolean isOutputBucketRecipe() {
        return isOutputBucketRecipe;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        isOutputBucketRecipe = nbt.getBoolean("OutputIsBucketRecipe");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean("OutputIsBucketRecipe", isOutputBucketRecipe);
    }
}
