package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;

import net.minecraft.item.ItemStack;

import java.util.*;

public class OvenbakingRecipe extends IngredientRecipeRegistry<OvenbakingRecipe.OvenRecipe> {

    private static final OvenbakingRecipe INSTANCE = new OvenbakingRecipe();

    public static OvenbakingRecipe baking() {
        return INSTANCE;
    }

    @Desugar
    public record OvenRecipe(
        ItemStack output,
        boolean requiresHeater,
        List<IIngredientMatcher> ingreds,
        float xpChance
    ) implements IngredientRecipe {
    }

    public void registerRecipe(ItemStack output, boolean requiresHeater, float xpChance, IIngredientMatcher... ingredMatchers) {
        registerRecipe(new OvenRecipe(output, requiresHeater, new ArrayList<>(Arrays.asList(ingredMatchers)), xpChance));
    }

    public static IngredientMatchers.StackIngredient stack(ItemStack stack) {
        return IngredientMatchers.stack(stack);
    }

    public static IngredientMatchers.OreIngredient ore(String name) {
        return IngredientMatchers.ore(name);
    }
}
