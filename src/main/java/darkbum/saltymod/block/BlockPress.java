package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.tileentity.TileEntityPress;
import darkbum.saltymod.util.BlockUtils;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import static darkbum.saltymod.util.BlockUtils.*;

/**
 * Block class for the press block.
 * The press is a tile entity container block that turns items into others through recipes.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class BlockPress extends BlockMachine {

    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    @SideOnly(Side.CLIENT)
    private IIcon iconSides;

    @SideOnly(Side.CLIENT)
    private IIcon iconFront;

    @SideOnly(Side.CLIENT)
    private IIcon iconBack;

    public BlockPress(String name, CreativeTabs tab) {
        super(Material.wood, name, tab);
        propertiesMillPress(this);
    }

    @Override
    protected int getGuiId() {
        return 3;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        iconBottom = icon.registerIcon("saltymod:press_bottom");
        iconTop = icon.registerIcon("saltymod:press_top");
        iconSides = icon.registerIcon("saltymod:press_side");
        iconFront = icon.registerIcon("saltymod:press_front");
        iconBack = icon.registerIcon("saltymod:press_back");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 0) return iconBottom;
        if (side == 1) return iconTop;
        if (side == BlockUtils.getFrontSide(meta)) return iconFront;
        if (side == BlockUtils.getBackSide(meta)) return iconBack;
        return iconSides;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPress();
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof IInventory ? Container.calcRedstoneFromInventory((IInventory) tile) : 0;
    }
}
