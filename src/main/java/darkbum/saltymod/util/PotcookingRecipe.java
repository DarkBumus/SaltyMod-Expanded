package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.*;

import static net.minecraftforge.oredict.OreDictionary.*;

/**
 * Utility class for the management and processing of pot cooking recipes.
 * Recipes can be registered using item stacks or OreDictionary entries.
 * Each recipe can specify whether it requires a heater and a chance to drop experience.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class PotcookingRecipe extends IngredientRecipeRegistry<PotcookingRecipe.PotRecipe> {

    private static final PotcookingRecipe INSTANCE = new PotcookingRecipe();

    public static PotcookingRecipe cooking() {
        return INSTANCE;
    }

    @Desugar
    public record PotRecipe(
        ItemStack output,
        boolean requiresHeater,
        List<IIngredientMatcher> ingreds,
        float xpChance,
        boolean isBucketRecipe
    ) implements IngredientRecipe {
    }

    public void registerRecipe(
        ItemStack output,
        boolean requiresHeater,
        float xpChance,
        boolean isBucketRecipe,
        IIngredientMatcher... ingredMatchers
    ) {
        registerRecipe(new PotRecipe(output, requiresHeater, new ArrayList<>(Arrays.asList(ingredMatchers)), xpChance, isBucketRecipe));
    }

    public static IngredientMatchers.StackIngredient stack(ItemStack stack) {
        return IngredientMatchers.stack(stack);
    }

    public static IngredientMatchers.OreIngredient ore(String name) {
        return IngredientMatchers.ore(name);
    }
}
