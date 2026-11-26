package darkbum.saltymod.dispenser;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.IdentityHashMap;
import java.util.Map;

import static darkbum.saltymod.init.ModBlocks.*;
import static darkbum.saltymod.init.ModExternalLoader.*;

/**
 * Custom dispenser behavior for shovels.
 * Automatically supports all items extending ItemSpade.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class DispenserBehaviorShovel implements IBehaviorDispenseItem {

    Block campfire = campfireBackportBlocks.get("campfire");
    Block soul_campfire = campfireBackportBlocks.get("soul_campfire");
    Block campfire_base = campfireBackportBlocks.get("campfire_base");
    Block soul_campfire_base = campfireBackportBlocks.get("soul_campfire_base");

    private final Map<Item, IBehaviorDispenseItem> defaultBehaviors = new IdentityHashMap<>();

    /**
     * Registers a shovel and stores its original dispenser behavior.
     *
     * @param item The shovel item to register.
     */
    public void register(Item item) {
        if (!(item instanceof ItemSpade)) {
            return;
        }

        IBehaviorDispenseItem behavior = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item);

        if (behavior == this) {
            return;
        }

        if (behavior == null) {
            behavior = new BehaviorDefaultDispenseItem();
        }

        defaultBehaviors.put(item, behavior);
        BlockDispenser.dispenseBehaviorRegistry.putObject(item, this);
    }


    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        World world = source.getWorld();
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());

        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();

        Block block = world.getBlock(x, y, z);

        if (block == stove ||
            block == campfire_base ||
            block == soul_campfire_base) {
            return stack;
        }

        if (block != lit_stove &&
            block != campfire &&
            block != soul_campfire) {
            return defaultDispense(source, stack);
        }

        int meta = world.getBlockMetadata(x, y, z);

        if (!world.isRemote) {
            if (block == lit_stove) world.setBlock(x, y, z, stove, meta, 3);
            else if (block == campfire) world.setBlock(x, y, z, campfire_base, meta, 3);
            else if (block == soul_campfire) world.setBlock(x, y, z, soul_campfire_base, meta, 3);

            world.playSoundEffect(
                x + 0.5D, y + 0.5D, z + 0.5D,
                "random.fizz",
                1.0F,
                world.rand.nextFloat() * 0.4F + 0.8F
            );

            stack.setItemDamage(stack.getItemDamage() + 1);

            if (stack.getItemDamage() >= stack.getMaxDamage()) {
                stack.stackSize--;
            }
        }

        return stack;
    }


    /**
     * Executes the original dispenser behavior of the shovel.
     *
     * @param source The source block of the dispenser.
     * @param stack  The item stack being dispensed.
     * @return The updated item stack.
     */
    private ItemStack defaultDispense(IBlockSource source, ItemStack stack) {
        IBehaviorDispenseItem behavior = defaultBehaviors.get(stack.getItem());

        if (behavior == null) {
            behavior = new BehaviorDefaultDispenseItem();
        }

        return behavior.dispense(source, stack);
    }
}
