package darkbum.saltymod.util;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.Objects;

public final class FluidItemUtils {

    private FluidItemUtils() {}

    public static boolean fillTank(World world, int x, int y, int z, IFluidHandler tank, ItemStack stack, EntityPlayer player) {
        if (stack == null) return false;

        FluidStack heldContents = FluidContainerRegistry.getFluidForFilledItem(stack);
        if (heldContents != null && stack.getItem() != Items.potionitem) {
            int used = tank.fill(ForgeDirection.UNKNOWN, heldContents, true);
            if (used > 0) {
                ItemStack consumedStack = Objects.requireNonNull(stack.getItem()).getContainerItem(stack);
                if (consumedStack != null && !player.capabilities.isCreativeMode)
                    replaceHeldItem(world, x, y, z, stack, player, consumedStack);
                return true;
            }
        } else if (stack.getItemDamage() == 0
            && stack.getItem() == Items.potionitem
            && (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("CustomPotionEffects"))) {
            int used = tank.fill(ForgeDirection.UNKNOWN, new FluidStack(FluidRegistry.WATER, 333), true);
            if (used > 0) {
                if (!player.capabilities.isCreativeMode)
                    replaceHeldItem(world, x, y, z, stack, player, new ItemStack(Items.glass_bottle));
                return true;
            }
        }
        return false;
    }

    public static boolean drainTank(World world, int x, int y, int z, IFluidHandler tank, ItemStack stack, EntityPlayer player) {
        if (stack == null) return false;

        FluidStack available = tank.drain(ForgeDirection.UNKNOWN, Integer.MAX_VALUE, false);
        if (available == null) return false;

        ItemStack filled = FluidContainerRegistry.fillFluidContainer(available, stack);
        FluidStack heldContents = FluidContainerRegistry.getFluidForFilledItem(filled);

        if (available.getFluid() == FluidRegistry.WATER && stack.getItem() == Items.glass_bottle && available.amount >= 333) {
            if (!player.capabilities.isCreativeMode)
                replaceHeldItem(world, x, y, z, stack, player, new ItemStack(Items.potionitem));
            tank.drain(ForgeDirection.UNKNOWN, 333, true);
            return true;
        }
        if (heldContents != null) {
            if (!player.capabilities.isCreativeMode) replaceHeldItem(world, x, y, z, stack, player, filled);
            tank.drain(ForgeDirection.UNKNOWN, heldContents.amount, true);
            return true;
        }
        return false;
    }

    /** Uses up one held item and hands the player the replacement (or drops it). */
    private static void replaceHeldItem(World world, int x, int y, int z, ItemStack held, EntityPlayer player, ItemStack replacement) {
        if (--held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);

        if (player.inventory.getCurrentItem() != null) {
            if (!player.inventory.addItemStackToInventory(replacement)) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 1.5D, z + 0.5D, replacement));
            } else if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).sendContainerToPlayer(player.inventoryContainer);
            }
        } else {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, replacement);
            if (player instanceof EntityPlayerMP) ((EntityPlayerMP) player).sendContainerToPlayer(player.inventoryContainer);
        }
    }
}
