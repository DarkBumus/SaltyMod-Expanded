package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.tileentity.TileEntityKettle;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import static darkbum.saltymod.util.BlockUtils.propertiesKettle;

public class BlockKettle extends BlockFluidMachine {

    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    @SideOnly(Side.CLIENT)
    private IIcon iconFront;

    public BlockKettle(String name, CreativeTabs tab) {
        super(Material.iron, name, tab);
        propertiesKettle(this);
    }

    @Override
    protected int getGuiId() {
        return 6;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        iconBottom = icon.registerIcon("saltymod:kettle_bottom");
        iconTop = icon.registerIcon("saltymod:kettle_top");
        iconSide = icon.registerIcon("saltymod:kettle_side");
        iconFront = icon.registerIcon("saltymod:kettle_front");
    }

    @Override
    public String getItemIconName() {
        return "kettle";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return getFacingIcon(side, meta, iconBottom, iconTop, iconSide, iconFront);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityKettle();
    }
}
