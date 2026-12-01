package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.tileentity.TileEntityClayOven;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import static darkbum.saltymod.util.BlockUtils.*;

/**
 * Block class for the clay oven block.
 * The clay oven is a tile entity container block that produces item in a cooking context.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class BlockClayOven extends BlockCompactMachine {

    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    @SideOnly(Side.CLIENT)
    private IIcon iconFront;

    public BlockClayOven(String name, CreativeTabs tab) {
        super(Material.rock, name, tab, 12);
        propertiesClayOven(this);
    }

    @Override
    protected int getGuiId() {
        return 5;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        iconBottom = icon.registerIcon("saltymod:clay_oven_bottom");
        iconSide = icon.registerIcon("saltymod:clay_oven_side");
        iconTop = icon.registerIcon("saltymod:clay_oven_top");
        iconFront = icon.registerIcon("saltymod:clay_oven_front");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return getFacingIcon(side, meta, iconBottom, iconTop, iconSide, iconFront);
    }

    @Override
    public String getItemIconName() {
        return "clay_oven";
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityClayOven();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z).getMaterial().isSolid();
    }
}
