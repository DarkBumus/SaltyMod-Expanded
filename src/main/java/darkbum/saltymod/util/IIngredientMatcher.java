package darkbum.saltymod.util;

import net.minecraft.item.ItemStack;

public interface IIngredientMatcher {

    boolean matches(ItemStack stack);
}

