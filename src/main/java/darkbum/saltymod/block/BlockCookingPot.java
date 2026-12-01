package darkbum.saltymod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.common.proxy.ClientProxy;
import darkbum.saltymod.tileentity.TileEntityCookingPot;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

import static darkbum.saltymod.util.BlockUtils.*;

/**
 * Block class for the cooking pot block.
 * The cooking pot is a tile entity container block that produces items in a cooking context.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class BlockCookingPot extends BlockCompactMachine {

    @SideOnly(Side.CLIENT)
    private IIcon iconBottom;

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;

    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    @SideOnly(Side.CLIENT)
    public static IIcon iconParts;

    @SideOnly(Side.CLIENT)
    public static IIcon iconHandle;

    public BlockCookingPot(String name, CreativeTabs tab) {
        super(Material.iron, name, tab, 10);
        propertiesCookingPot(this);
    }

    @Override
    protected int getGuiId() {
        return 4;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        iconBottom = icon.registerIcon("saltymod:cooking_pot_bottom");
        iconSide = icon.registerIcon("saltymod:cooking_pot_side");
        iconTop = icon.registerIcon("saltymod:cooking_pot_top");
        iconParts = icon.registerIcon("saltymod:cooking_pot_parts");
        iconHandle = icon.registerIcon("saltymod:cooking_pot_handle");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 0 ? iconBottom : (side == 1 ? iconTop : iconSide);
    }

    @SideOnly(Side.CLIENT)
    public static IIcon getPartsIcon() {
        return iconParts;
    }

    @SideOnly(Side.CLIENT)
    public static IIcon getHandleIcon() {
        return iconHandle;
    }

    @Override
    public String getItemIconName() {
        return "cooking_pot";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return ClientProxy.cookingPotRenderType;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCookingPot();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z).getMaterial().isSolid()
            || world.getBlock(x, y + 1, z).getMaterial().isSolid();
    }

    /** Meta 0-3 = standing, 4-7 = hanging (nothing solid below). */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int direction = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 2.5D) & 3;
        int base = world.getBlock(x, y - 1, z).isOpaqueCube() ? 0 : 4;
        world.setBlockMetadataWithNotify(x, y, z, base + direction, 2);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityCookingPot pot)) return;
        if (!pot.isHeated() || random.nextDouble() >= 0.1) return;

        boolean hasAnyItem = false;
        for (int i = 0; i <= 6; i++) {
            if (pot.getStackInSlot(i) != null) {
                hasAnyItem = true;
                break;
            }
        }

        world.playSound(x + 0.5, y + 0.5, z + 0.5,
            hasAnyItem ? "saltymod:block.cooking_pot.boil_full" : "saltymod:block.cooking_pot.boil_empty",
            1.0F, random.nextFloat() * 0.1F + 0.9F, false);
    }
}
