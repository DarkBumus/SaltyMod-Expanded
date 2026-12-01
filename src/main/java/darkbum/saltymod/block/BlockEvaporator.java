package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.SaltyMod;
import darkbum.saltymod.init.ModBlocks;
import darkbum.saltymod.tileentity.TileEntityEvaporator;
import darkbum.saltymod.util.BlockUtils;
import darkbum.saltymod.util.FluidItemUtils;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;

import java.util.Random;

import static darkbum.saltymod.util.BlockUtils.*;

/**
 * Static block class for the evaporator block.
 * The evaporator is a tile entity container block that stores fluids and produces items in an evaporation context.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class BlockEvaporator extends BlockMachine {

    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    @SideOnly(Side.CLIENT)
    private IIcon iconFront;

    private static boolean swappingState;
    private final boolean isActive;
    private final boolean isEvaporating;

    public BlockEvaporator(String name, CreativeTabs tab, boolean active, boolean evaporating) {
        super(Material.rock, name, tab);
        isActive = active;
        isEvaporating = evaporating;
        propertiesEvaporator(this);
    }

    @Override
    protected int getGuiId() {
        return 0;
    }

    @Override
    protected boolean shouldDropInventory() {
        return !swappingState;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        iconTop = icon.registerIcon("saltymod:evaporator_top");
        iconBottom = icon.registerIcon("furnace_top");
        iconSide = icon.registerIcon("furnace_side");
        iconFront = icon.registerIcon(isActive ? "saltymod:evaporator_front_on" : "saltymod:evaporator_front_off");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return getFacingIcon(side, meta, iconBottom, iconTop, iconSide, iconFront);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityEvaporator();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        TileEntityEvaporator tile = (TileEntityEvaporator) world.getTileEntity(x, y, z);
        if (tile != null) {
            ItemStack held = player.inventory.getCurrentItem();
            if (!FluidItemUtils.fillTank(world, x, y, z, tile, held, player)
                && !FluidItemUtils.drainTank(world, x, y, z, tile, held, player)) {
                player.openGui(SaltyMod.instance, getGuiId(), world, x, y, z);
            }
        }
        return true;
    }

    public static void updateEvaporatorState(boolean burning, boolean evaporator, World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        TileEntity tile = world.getTileEntity(x, y, z);

        swappingState = true;
        if (burning) {
            world.setBlock(x, y, z, evaporator ? ModBlocks.steam_evaporator : ModBlocks.lit_evaporator);
        } else {
            world.setBlock(x, y, z, ModBlocks.evaporator);
        }
        swappingState = false;

        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
        if (tile != null) {
            tile.validate();
            world.setTileEntity(x, y, z, tile);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(ModBlocks.evaporator);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(ModBlocks.evaporator);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (!isActive) return;

        ForgeDirection front = ForgeDirection.getOrientation(BlockUtils.getFrontSide(world.getBlockMetadata(x, y, z)));
        float sideOffset = 0.52F;
        float randomOffset = random.nextFloat() * 0.6F - 0.3F;

        double px = x + 0.5D + front.offsetX * sideOffset + Math.abs(front.offsetZ) * randomOffset;
        double py = y + random.nextFloat() * 6.0F / 16.0F;
        double pz = z + 0.5D + front.offsetZ * sideOffset + Math.abs(front.offsetX) * randomOffset;
        world.spawnParticle("smoke", px, py, pz, 0.0D, 0.0D, 0.0D);
        world.spawnParticle("flame", px, py, pz, 0.0D, 0.0D, 0.0D);

        boolean isAboveClear = !world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)
            && FluidRegistry.lookupFluidForBlock(world.getBlock(x, y + 1, z)) == null;

        if (isEvaporating && isAboveClear) {
            world.spawnParticle("explode", x + random.nextFloat() * 0.4F + 0.3F, y + 1.1D, z + random.nextFloat() * 0.4F + 0.3F, 0.0D, 0.1D, 0.0D);
            if (world.isSideSolid(x, y + 2, z, ForgeDirection.DOWN) && random.nextInt(10) == 0)
                world.spawnParticle("dripWater", x + random.nextFloat(), y + 1.95D, z + random.nextFloat(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntityEvaporator tile = (TileEntityEvaporator) world.getTileEntity(x, y, z);
        return (tile.tank.getFluid() != null) ? tile.getFluidAmountScale(15) : 0;
    }
}
