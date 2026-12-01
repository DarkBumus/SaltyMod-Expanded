
package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.*;

import static net.minecraftforge.oredict.OreDictionary.*;

public class PressingRecipe {
    private static final PressingRecipe pressBase = new PressingRecipe();
    private final List<PressRecipe> recipes = new ArrayList<>();

    public static PressingRecipe pressing() {
        return pressBase;
    }

    public static IngredientMatchers.StackIngredient stack(ItemStack stack) {
        return IngredientMatchers.stack(stack);
    }

    public static IngredientMatchers.OreIngredient ore(String name) {
        return IngredientMatchers.ore(name);
    }

    public List<RemovedRecipe<PressRecipe>> removeRecipesByInput(ItemStack input) {
        List<RemovedRecipe<PressRecipe>> removedRecipes = new ArrayList<>();

        for (int i = recipes.size() - 1; i >= 0; i--) {
            PressRecipe recipe = recipes.get(i);

            if (recipe.input() != null && recipe.input().matches(input)) {
                removedRecipes.add(new RemovedRecipe<>(i, recipe));
                recipes.remove(i);
            }
        }

        Collections.reverse(removedRecipes);
        return removedRecipes;
    }

    public void restoreRecipes(List<RemovedRecipe<PressRecipe>> removedRecipes) {
        for (RemovedRecipe<PressRecipe> removed : removedRecipes) {
            recipes.add(Math.min(removed.index(), recipes.size()), removed.recipe());
        }
    }

    /**
     * Recipe definition.
     */
    @Desugar
    public record PressRecipe(
        IIngredientMatcher input,
        ItemStack output1,
        ItemStack output2,
        boolean requiresHeater,
        boolean requiresMill,
        ItemStack vesselItem,
        boolean copyInputMeta
    ) {

        public boolean requiresVessel() {
            return vesselItem != null;
        }
    }

    /**
     * Registers a new pressing recipe with a vessel.
     */
    public void registerRecipe(
        IIngredientMatcher input,
        ItemStack output1,
        ItemStack output2,
        boolean requiresHeater,
        boolean requiresMill,
        ItemStack vesselItem,
        boolean copyInputMeta
    ) {
        recipes.add(new PressRecipe(
            input,
            output1,
            output2,
            requiresHeater,
            requiresMill,
            vesselItem,
            copyInputMeta
        ));
    }

    /**
     * Registers a new pressing recipe without a vessel.
     */
    public void registerRecipe(
        IIngredientMatcher input,
        ItemStack output1,
        ItemStack output2,
        boolean requiresHeater,
        boolean requiresMill
    ) {
        registerRecipe(input, output1, output2, requiresHeater, requiresMill, null, false);
    }

    public void registerRecipe(PressRecipe recipe) {
        recipes.add(recipe);
    }


    /**
     * Removes a recipe by its exact object identity.
     */
    public void removeRecipe(PressRecipe recipe) {
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i) == recipe) {
                recipes.remove(i);
                return;
            }
        }
    }

    @SuppressWarnings("unused")
    private static boolean areOutputsEqual(
        ItemStack stack1,
        ItemStack stack2
    ) {
        if (stack1 == null || stack2 == null) {
            return false;
        }

        return stack1.isItemEqual(stack2)
            && ItemStack.areItemStackTagsEqual(stack1, stack2);
    }

    /**
     * Returns all registered recipes.
     */
    public List<PressRecipe> getRecipes() {
        return Collections.unmodifiableList(recipes);
    }

    /**
     * Retrieves a matching recipe, including machine and vessel requirements.
     */
    public PressRecipe getRecipeFor(
        ItemStack input,
        ItemStack vessel,
        boolean isHeaterNearby,
        boolean isMillNearby
    ) {
        for (PressRecipe recipe : recipes) {

            if (recipe.input() == null || !recipe.input().matches(input)) {
                continue;
            }

            if (recipe.requiresHeater() != isHeaterNearby) {
                continue;
            }

            if (recipe.requiresMill() != isMillNearby) {
                continue;
            }

            if (recipe.requiresVessel()) {
                if (!MachineUtilRegistry.isValidVessel(vessel)
                    || vessel.getItem() != recipe.vesselItem().getItem()) {
                    continue;
                }
            } else if (vessel != null) {
                continue;
            }

            return recipe;
        }

        return null;
    }
}
