package darkbum.saltymod.block;

import darkbum.saltymod.SaltyMod;
import darkbum.saltymod.util.FluidItemUtils;
import darkbum.saltymod.util.ITankMachine;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public abstract class BlockFluidMachine extends BlockMachine {

    protected BlockFluidMachine(Material material, String name, CreativeTabs tab) {
        super(material, name, tab);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        if (world.getTileEntity(x, y, z) instanceof ITankMachine tank) {
            ItemStack held = player.inventory.getCurrentItem();
            if (!FluidItemUtils.fillTank(world, x, y, z, tank, held, player)
                && !FluidItemUtils.drainTank(world, x, y, z, tank, held, player)) {
                player.openGui(SaltyMod.instance, getGuiId(), world, x, y, z);
            }
        }
        return true;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof ITankMachine tank && !tank.isFluidTankEmpty()
            ? tank.getFluidAmountScale(15)
            : 0;
    }
}
