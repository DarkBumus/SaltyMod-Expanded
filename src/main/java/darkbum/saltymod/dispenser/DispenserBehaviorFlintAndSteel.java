package darkbum.saltymod.dispenser;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import static darkbum.saltymod.init.ModBlocks.*;
import static darkbum.saltymod.init.ModExternalLoader.*;
import static net.minecraft.init.Items.*;

/**
 * Custom dispenser behavior for flint and steel.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class DispenserBehaviorFlintAndSteel implements IBehaviorDispenseItem {

    Block campfire = campfireBackportBlocks.get("campfire");
    Block soul_campfire = campfireBackportBlocks.get("soul_campfire");
    Block campfire_base = campfireBackportBlocks.get("campfire_base");
    Block soul_campfire_base = campfireBackportBlocks.get("soul_campfire_base");

    private final IBehaviorDispenseItem defaultBehavior;

    public DispenserBehaviorFlintAndSteel() {
        this.defaultBehavior = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(flint_and_steel);
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        World world = source.getWorld();
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());

        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();

        Block block = world.getBlock(x, y, z);

        if (block != stove &&
            block != campfire_base &&
            block != soul_campfire_base) {
            return defaultBehavior.dispense(source, stack);
        }

        int meta = world.getBlockMetadata(x, y, z);

        if (!world.isRemote) {
            if (block == stove) world.setBlock(x, y, z, lit_stove, meta, 3);
            else if (block == campfire_base) world.setBlock(x, y, z, campfire, meta, 3);
            else if (block == soul_campfire_base) world.setBlock(x, y, z, soul_campfire, meta, 3);

            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "fire.ignite", 1.0F, world.rand.nextFloat() * 0.4F + 0.8F);

            stack.setItemDamage(stack.getItemDamage() + 1);
            if (stack.getItemDamage() >= stack.getMaxDamage()) {
                stack.stackSize--;
            }
        }

        return stack;
    }
}
