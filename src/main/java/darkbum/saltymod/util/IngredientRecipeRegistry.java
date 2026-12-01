package darkbum.saltymod.util;

import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static net.minecraftforge.oredict.OreDictionary.*;

public class IngredientRecipeRegistry<R extends IngredientRecipe> {

    private final List<R> recipes = new ArrayList<>();

    public void registerRecipe(R recipe) {
        recipes.add(recipe);
    }

    public void removeRecipe(R recipe) {
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i) == recipe) {
                recipes.remove(i);
                return;
            }
        }
    }

    public List<RemovedRecipe<R>> removeRecipesByOutput(ItemStack output) {
        List<RemovedRecipe<R>> removed = new ArrayList<>();

        for (int i = recipes.size() - 1; i >= 0; i--) {
            R recipe = recipes.get(i);
            if (areOutputsEqual(recipe.output(), output)) {
                removed.add(new RemovedRecipe<>(i, recipe));
                recipes.remove(i);
            }
        }

        Collections.reverse(removed);
        return removed;
    }

    public void restoreRecipes(List<RemovedRecipe<R>> removedRecipes) {
        for (RemovedRecipe<R> removed : removedRecipes) {
            recipes.add(Math.min(removed.index(), recipes.size()), removed.recipe());
        }
    }

    public List<R> getRecipes() {
        return Collections.unmodifiableList(recipes);
    }

    public R getRecipeFor(List<ItemStack> ingreds) {
        for (R recipe : recipes) {
            List<IIngredientMatcher> matchers = recipe.ingreds();
            if (matchers.size() != ingreds.size()) continue;

            boolean[] used = new boolean[matchers.size()];
            boolean allMatched = true;

            for (ItemStack ingred : ingreds) {
                boolean matched = false;
                for (int j = 0; j < matchers.size(); j++) {
                    IIngredientMatcher matcher = matchers.get(j);
                    if (matcher != null && !used[j] && matcher.matches(ingred)) {
                        used[j] = true;
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    allMatched = false;
                    break;
                }
            }

            if (allMatched) return recipe;
        }
        return null;
    }

    private static boolean areOutputsEqual(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;

        return a.getItem() == b.getItem()
            && (a.getItemDamage() == WILDCARD_VALUE
            || b.getItemDamage() == WILDCARD_VALUE
            || a.getItemDamage() == b.getItemDamage())
            && ItemStack.areItemStackTagsEqual(a, b);
    }
}
