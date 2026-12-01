package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

import static net.minecraftforge.oredict.OreDictionary.*;

public final class IngredientMatchers {

    private IngredientMatchers() {}

    public static StackIngredient stack(ItemStack stack) {
        return new StackIngredient(stack);
    }

    public static OreIngredient ore(String name) {
        return new OreIngredient(name);
    }

    public static boolean areStacksEqual(ItemStack recipeStack, ItemStack input) {
        if (recipeStack == null || input == null) return false;

        return input.getItem() == recipeStack.getItem()
            && (recipeStack.getItemDamage() == WILDCARD_VALUE || input.getItemDamage() == recipeStack.getItemDamage())
            && ItemStack.areItemStackTagsEqual(recipeStack, input);
    }

    @Desugar
    public record StackIngredient(ItemStack stack) implements IIngredientMatcher {

        @Override
        public boolean matches(ItemStack input) {
            return areStacksEqual(stack, input);
        }
    }

    @Desugar
    public record MultiStackIngredient(List<ItemStack> stacks) implements IIngredientMatcher {

        public MultiStackIngredient(List<ItemStack> stacks) {
            this.stacks = new ArrayList<>();
            for (ItemStack stack : stacks) {
                if (stack != null) this.stacks.add(stack.copy());
            }
        }

        @Override
        public boolean matches(ItemStack input) {
            for (ItemStack stack : stacks) {
                if (areStacksEqual(stack, input)) return true;
            }
            return false;
        }

        @Override
        public List<ItemStack> stacks() {
            List<ItemStack> result = new ArrayList<>();
            for (ItemStack stack : stacks) result.add(stack.copy());
            return result;
        }
    }

    public static class OreIngredient implements IIngredientMatcher {

        private final String oreName;

        public OreIngredient(String oreName) {
            this.oreName = oreName;
        }

        @Override
        public boolean matches(ItemStack input) {
            if (input == null) return false;
            for (ItemStack oreStack : OreDictionary.getOres(oreName)) {
                if (areStacksEqual(oreStack, input)) return true;
            }
            return false;
        }

        public List<ItemStack> getOres() {
            return OreDictionary.getOres(oreName);
        }
    }
}
