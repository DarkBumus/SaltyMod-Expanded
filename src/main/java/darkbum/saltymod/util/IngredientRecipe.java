package darkbum.saltymod.util;

import net.minecraft.item.ItemStack;

import java.util.List;

public interface IngredientRecipe {

    ItemStack output();

    boolean requiresHeater();

    List<IIngredientMatcher> ingreds();

    float xpChance();

    default boolean shouldSpawnXp() {
        return Math.random() < xpChance();
    }
}
