package darkbum.saltymod.tileentity;

import darkbum.saltymod.util.ITankMachine;
import darkbum.saltymod.util.IngredientRecipeRegistry;
import darkbum.saltymod.util.KettlebrewingRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;

public class TileEntityKettle extends TileEntityIngredientMachine<KettlebrewingRecipe.KettleRecipe> implements ITankMachine {

    public static final int[] slotOutput = new int[]{4};
    public static final int SLOT_BOTTLE = 5;
    private static final int[] SLOTS_INPUT = new int[]{0, 1, 2, 3};

    public static final int TANK_CAPACITY = 1000;
    public static final int WATER_PER_BATCH = 250;

    private final FluidTank tank = new FluidTank(TANK_CAPACITY);

    public TileEntityKettle() {
        super(6);
    }

    public static boolean isValidBottle(ItemStack stack) {
        return stack != null && stack.getItem() == Items.glass_bottle;
    }

    // --- tank ---

    @Override
    public FluidTank getTank() {
        return tank;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) {
        return fluid == FluidRegistry.WATER;
    }

    private boolean hasEnoughWater() {
        FluidStack fluid = tank.getFluid();
        return fluid != null && fluid.getFluid() == FluidRegistry.WATER && fluid.amount >= WATER_PER_BATCH;
    }

    /** Used by the container to mirror the server's water level on the client. */
    public void setClientWater(int amount) {
        tank.setFluid(amount > 0 ? new FluidStack(FluidRegistry.WATER, amount) : null);
    }

    // --- machine ---

    @Override
    protected String getDefaultName() {
        return "container.kettle";
    }

    @Override
    protected int getProcessDuration() {
        return 200;
    }

    @Override
    protected IngredientRecipeRegistry<KettlebrewingRecipe.KettleRecipe> getRegistry() {
        return KettlebrewingRecipe.brewing();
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
        return slot != slotOutput[0]; // locked output is lost on break, like pot and oven
    }

    @Override
    protected boolean isRecipeRunnable(KettlebrewingRecipe.KettleRecipe recipe) {
        return hasEnoughWater() && super.isRecipeRunnable(recipe);
    }

    @Override
    protected void onRecipeCompleted(KettlebrewingRecipe.KettleRecipe recipe) {
        tank.drain(WATER_PER_BATCH, true);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        loadTank(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        saveTank(nbt);
    }
}
