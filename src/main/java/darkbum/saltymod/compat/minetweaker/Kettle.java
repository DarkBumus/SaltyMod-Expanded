package darkbum.saltymod.compat.minetweaker;

import darkbum.saltymod.util.IIngredientMatcher;
import darkbum.saltymod.util.IngredientMatchers;
import darkbum.saltymod.util.KettlebrewingRecipe;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
import net.minecraft.item.ItemStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;

@ZenClass("mods.saltymod.kettle")
public class Kettle {

    @SuppressWarnings("unused")
    @ZenMethod
    public static void addRecipe(IItemStack output, boolean requiresHeater, double xpChance, IIngredient[] ingredients) {
        if (ingredients == null || ingredients.length == 0) {
            throw new IllegalArgumentException("Kettle recipe must contain at least one ingredient.");
        }
        if (ingredients.length > 4) {
            throw new IllegalArgumentException("Kettle recipes cannot contain more than 4 ingredients.");
        }

        ItemStack outputStack = getItemStack(output);
        if (outputStack == null) {
            throw new IllegalArgumentException("Kettle recipe output must be a valid item.");
        }

        List<IIngredientMatcher> matchers = new ArrayList<>();

        for (int i = 0; i < ingredients.length; i++) {
            IIngredient ingredient = ingredients[i];
            if (ingredient == null) {
                throw new IllegalArgumentException("Kettle recipe ingredient at position " + i + " must not be null.");
            }

            List<ItemStack> stacks = new ArrayList<>();
            for (IItemStack item : ingredient.getItems()) {
                ItemStack stack = getItemStack(item);
                if (stack != null) stacks.add(stack);
            }

            if (stacks.isEmpty()) {
                throw new IllegalArgumentException("Kettle recipe ingredient at position " + i + " contains no valid items.");
            }

            matchers.add(new IngredientMatchers.MultiStackIngredient(stacks));
        }

        MineTweakerAPI.apply(new KettleActions.AddRecipeAction(
            new KettlebrewingRecipe.KettleRecipe(outputStack, requiresHeater, matchers, (float) xpChance)
        ));
    }

    @SuppressWarnings("unused")
    @ZenMethod
    public static void removeRecipe(IItemStack output) {
        ItemStack outputStack = getItemStack(output);
        if (outputStack == null) {
            throw new IllegalArgumentException("Kettle recipe output must be a valid item.");
        }

        MineTweakerAPI.apply(new KettleActions.RemoveRecipeAction(outputStack));
    }

    private static ItemStack getItemStack(IItemStack ingredient) {
        if (ingredient == null) return null;

        Object internal = ingredient.getInternal();
        return internal instanceof ItemStack ? ((ItemStack) internal).copy() : null;
    }
}
