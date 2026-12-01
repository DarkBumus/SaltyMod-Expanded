package darkbum.saltymod.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.*;

public interface ITankMachine extends IFluidHandler {

    FluidTank getTank();

    @Override
    default int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null || !canFill(from, resource.getFluid())) return 0;
        return getTank().fill(resource, doFill);
    }

    @Override
    default FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (resource == null || !resource.isFluidEqual(getTank().getFluid())) return null;
        return drain(from, resource.amount, doDrain);
    }

    @Override
    default FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        return getTank().drain(maxDrain, doDrain);
    }

    /** Override to filter which fluids the machine accepts. */
    @Override
    default boolean canFill(ForgeDirection from, Fluid fluid) {
        return true;
    }

    @Override
    default boolean canDrain(ForgeDirection from, Fluid fluid) {
        return true;
    }

    @Override
    default FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[] { getTank().getInfo() };
    }

    default int getFluidAmount() {
        return getTank().getFluidAmount();
    }

    default boolean isFluidTankEmpty() {
        return getFluidAmount() == 0;
    }

    default int getFluidAmountScale(int scale) {
        return MathHelper.ceiling_float_int((float) (getFluidAmount() * scale) / getTank().getCapacity());
    }

    default void loadTank(NBTTagCompound nbt) {
        if (nbt.hasKey("Tank")) getTank().readFromNBT(nbt.getCompoundTag("Tank"));
    }

    default void saveTank(NBTTagCompound nbt) {
        NBTTagCompound tag = new NBTTagCompound();
        getTank().writeToNBT(tag);
        nbt.setTag("Tank", tag);
    }
}
