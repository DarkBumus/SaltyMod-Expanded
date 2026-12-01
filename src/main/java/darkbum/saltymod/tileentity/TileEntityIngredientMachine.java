package darkbum.saltymod.tileentity;

import darkbum.saltymod.util.IngredientRecipe;
import darkbum.saltymod.util.IngredientRecipeRegistry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static darkbum.saltymod.util.MachineUtilRegistry.spawnXp;

public abstract class TileEntityIngredientMachine<R extends IngredientRecipe> extends TileEntityProcessingMachine {

    protected TileEntityIngredientMachine(int inventorySize) {
        super(inventorySize);
    }

    protected abstract IngredientRecipeRegistry<R> getRegistry();

    protected abstract int[] getInputSlots();

    protected abstract int getOutputSlot();

    protected List<ItemStack> collectIngredients() {
        List<ItemStack> ingreds = new ArrayList<>();
        for (int slot : getInputSlots()) {
            if (inventory[slot] != null) ingreds.add(inventory[slot]);
        }
        return ingreds;
    }

    @Override
    protected boolean canProcess() {
        List<ItemStack> ingreds = collectIngredients();
        if (ingreds.isEmpty()) return false;

        R recipe = getRegistry().getRecipeFor(ingreds);
        return recipe != null && isRecipeRunnable(recipe);
    }

    protected boolean isRecipeRunnable(R recipe) {
        return recipe.requiresHeater() == heated && canAcceptOutput(recipe);
    }

    protected boolean canAcceptOutput(R recipe) {
        return canMergeInto(inventory[getOutputSlot()], recipe.output());
    }

    @Override
    protected void process() {
        R recipe = getRegistry().getRecipeFor(collectIngredients());
        if (recipe == null || !isRecipeRunnable(recipe)) return;

        ItemStack output = recipe.output();
        if (output != null) {
            int out = getOutputSlot();
            boolean created = inventory[out] == null;
            addToSlot(out, output);
            if (created) onOutputStackCreated(recipe);
        }

        for (int slot : getInputSlots()) consumeIngredient(slot, recipe);

        if (recipe.shouldSpawnXp()) {
            spawnXp(worldObj, xCoord, yCoord, zCoord, getXpAmount(recipe));
            onRecipeCompleted(recipe);
        }
    }

    protected void onRecipeCompleted(R recipe) {}

    protected void consumeIngredient(int slot, R recipe) {
        ItemStack input = inventory[slot];
        if (input == null) return;

        ItemStack container = getContainerItem(recipe, input);

        input.stackSize--;
        if (input.stackSize <= 0) inventory[slot] = null;

        if (container != null) {
            if (inventory[slot] == null) {
                inventory[slot] = container.copy();
            } else if (!worldObj.isRemote) {
                worldObj.spawnEntityInWorld(new EntityItem(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, container.copy()));
            }
        }
    }

    // --- hooks ---

    protected ItemStack getContainerItem(R recipe, ItemStack input) {
        return Objects.requireNonNull(input.getItem()).getContainerItem(input);
    }

    protected void onOutputStackCreated(R recipe) {}

    protected float getXpAmount(R recipe) {
        return 1.0F;
    }
}
