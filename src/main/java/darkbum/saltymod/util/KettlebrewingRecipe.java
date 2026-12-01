package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KettlebrewingRecipe extends IngredientRecipeRegistry<KettlebrewingRecipe.KettleRecipe> {

    private static final KettlebrewingRecipe INSTANCE = new KettlebrewingRecipe();

    public static KettlebrewingRecipe brewing() {
        return INSTANCE;
    }

    @Desugar
    public record KettleRecipe(
        ItemStack output,
        boolean requiresHeater,
        List<IIngredientMatcher> ingreds,
        float xpChance
    ) implements IngredientRecipe {
    }

    public void registerRecipe(ItemStack output, boolean requiresHeater, float xpChance, IIngredientMatcher... ingredMatchers) {
        registerRecipe(new KettleRecipe(output, requiresHeater, new ArrayList<>(Arrays.asList(ingredMatchers)), xpChance));
    }

    public static IngredientMatchers.StackIngredient stack(ItemStack stack) {
        return IngredientMatchers.stack(stack);
    }

    public static IngredientMatchers.OreIngredient ore(String name) {
        return IngredientMatchers.ore(name);
    }
}
