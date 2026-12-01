package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.SaltyMod;
import darkbum.saltymod.tileentity.TileEntityMachine;
import darkbum.saltymod.util.BlockUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Random;

public abstract class BlockMachine extends BlockContainer {

    private final Random random = new Random();

    protected BlockMachine(Material material, String name, CreativeTabs tab) {
        super(material);
        setBlockName(name);
        setCreativeTab(tab);
    }

    protected abstract int getGuiId();

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null || player.isSneaking()) return false;
        player.openGui(SaltyMod.instance, getGuiId(), world, x, y, z);
        return true;
    }

    /** Default: horizontal facing in meta 0-3. Override for blocks with their own meta layout. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        BlockUtils.setBlockDirectionFromEntity(world, x, y, z, entity);
    }

    /** Return false while the block is being swapped for another state, so contents aren't dropped. */
    protected boolean shouldDropInventory() {
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (shouldDropInventory() && world.getTileEntity(x, y, z) instanceof TileEntityMachine machine) {
            for (int i = 0; i < machine.getSizeInventory(); i++) {
                ItemStack stack = machine.getStackInSlot(i);
                if (stack != null && machine.shouldDropOnBreak(i)) spawnItemStack(world, x, y, z, stack);
            }
            world.func_147453_f(x, y, z, block);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    protected void spawnItemStack(World world, int x, int y, int z, ItemStack stack) {
        float dx = random.nextFloat() * 0.8F + 0.1F;
        float dy = random.nextFloat() * 0.8F + 0.1F;
        float dz = random.nextFloat() * 0.8F + 0.1F;

        while (stack.stackSize > 0) {
            int dropAmount = Math.min(random.nextInt(21) + 10, stack.stackSize);
            stack.stackSize -= dropAmount;

            ItemStack drop = new ItemStack(stack.getItem(), dropAmount, stack.getItemDamage());
            if (stack.hasTagCompound()) drop.setTagCompound((NBTTagCompound) stack.getTagCompound().copy());

            EntityItem entity = new EntityItem(world, x + dx, y + dy, z + dz, drop);
            entity.motionX = (float) random.nextGaussian() * 0.05F;
            entity.motionY = (float) random.nextGaussian() * 0.05F + 0.2F;
            entity.motionZ = (float) random.nextGaussian() * 0.05F;
            world.spawnEntityInWorld(entity);
        }
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    protected static IIcon getFacingIcon(int side, int meta, IIcon bottom, IIcon top, IIcon sides, IIcon front) {
        if (side == 0) return bottom;
        if (side == 1) return top;
        return side == BlockUtils.getFrontSide(meta) ? front : sides;
    }
}
