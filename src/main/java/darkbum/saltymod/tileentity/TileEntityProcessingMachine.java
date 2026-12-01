package darkbum.saltymod.tileentity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.util.MachineUtilRegistry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

public abstract class TileEntityProcessingMachine extends TileEntityMachine {

    public int progress;
    protected boolean heated;

    protected TileEntityProcessingMachine(int inventorySize) {
        super(inventorySize);
    }

    protected abstract int getProcessDuration();

    protected abstract boolean canProcess();

    /** Called on the server when progress reaches the duration. */
    protected abstract void process();

    /** Runs on both sides every tick (the client needs the heater state for sounds). Default: heater directly below. */
    protected void updateSurroundings() {
        heated = isHeaterAt(xCoord, yCoord - 1, zCoord);
    }

    protected final boolean isHeaterAt(int x, int y, int z) {
        return MachineUtilRegistry.isValidHeater(worldObj.getBlock(x, y, z));
    }

    public boolean isHeated() {
        return heated;
    }

    public boolean isRunning() {
        return progress > 0;
    }

    @SideOnly(Side.CLIENT)
    public int getProgressScale(int scale) {
        return progress * scale / getProcessDuration();
    }

    @Override
    public void updateEntity() {
        updateSurroundings();
        if (worldObj.isRemote) return;

        boolean changed = false;

        if (canProcess()) {
            progress++;
            if (progress >= getProcessDuration()) {
                progress = 0;
                process();
                changed = true;
            }
        } else if (progress != 0) {
            progress = 0;
            changed = true;
        }

        if (changed || progress > 0) markDirty();
        if (changed) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        progress = nbt.getShort("CookTime");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setShort("CookTime", (short) progress);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
