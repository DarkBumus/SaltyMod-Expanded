package darkbum.saltymod.block;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockCompactMachine extends BlockMachine {

    private static final float INSET = 2.0F / 16.0F;

    private final float height;

    protected BlockCompactMachine(Material material, String name, CreativeTabs tab, int heightInPixels) {
        super(material, name, tab);
        this.height = heightInPixels / 16.0F;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(INSET, 0.0F, INSET, 1.0F - INSET, height, 1.0F - INSET);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(x + INSET, y, z + INSET, x + 1.0F - INSET, y + height, z + 1.0F - INSET);
    }
}
