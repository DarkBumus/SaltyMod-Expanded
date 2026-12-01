package darkbum.saltymod.compat.minetweaker;

import darkbum.saltymod.util.KettlebrewingRecipe;
import darkbum.saltymod.util.RemovedRecipe;
import minetweaker.IUndoableAction;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class KettleActions {

    public static class AddRecipeAction implements IUndoableAction {

        private final KettlebrewingRecipe.KettleRecipe recipe;

        public AddRecipeAction(KettlebrewingRecipe.KettleRecipe recipe) {
            this.recipe = recipe;
        }

        @Override
        public void apply() {
            KettlebrewingRecipe.brewing().registerRecipe(recipe);
        }

        @Override
        public boolean canUndo() {
            return true;
        }

        @Override
        public void undo() {
            KettlebrewingRecipe.brewing().removeRecipe(recipe);
        }

        @Override
        public String describe() {
            return "Adding Kettle recipe for " + recipe.output().getDisplayName();
        }

        @Override
        public String describeUndo() {
            return "Removing Kettle recipe for " + recipe.output().getDisplayName();
        }

        @Override
        public Object getOverrideKey() {
            return null;
        }
    }

    public static class RemoveRecipeAction implements IUndoableAction {

        private final ItemStack output;
        private List<RemovedRecipe<KettlebrewingRecipe.KettleRecipe>> removedRecipes = new ArrayList<>();

        public RemoveRecipeAction(ItemStack output) {
            this.output = output.copy();
        }

        @Override
        public void apply() {
            removedRecipes = KettlebrewingRecipe.brewing().removeRecipesByOutput(output);
        }

        @Override
        public boolean canUndo() {
            return true;
        }

        @Override
        public void undo() {
            KettlebrewingRecipe.brewing().restoreRecipes(removedRecipes);
        }

        @Override
        public String describe() {
            return "Removing Kettle recipes for " + output.getDisplayName();
        }

        @Override
        public String describeUndo() {
            return "Restoring Kettle recipes for " + output.getDisplayName();
        }

        @Override
        public Object getOverrideKey() {
            return null;
        }
    }
}
