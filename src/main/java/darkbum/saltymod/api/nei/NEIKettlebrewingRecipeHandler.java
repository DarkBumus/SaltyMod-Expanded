package darkbum.saltymod.api.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import darkbum.saltymod.SaltyMod;
import darkbum.saltymod.inventory.gui.GuiKettle;
import darkbum.saltymod.tileentity.TileEntityKettle;
import darkbum.saltymod.util.IIngredientMatcher;
import darkbum.saltymod.util.IngredientMatchers;
import darkbum.saltymod.util.KettlebrewingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NEIKettlebrewingRecipeHandler extends TemplateRecipeHandler {

    public class KettlePair extends CachedRecipe {
        private final List<PositionedStack> ingreds = new ArrayList<>();
        private final PositionedStack result;
        private final PositionedStack bottle = new PositionedStack(new ItemStack(Items.glass_bottle), 111, 44);

        public KettlePair(KettlebrewingRecipe.KettleRecipe recipe) {
            for (int i = 0; i < recipe.ingreds().size(); i++) {
                IIngredientMatcher ingred = recipe.ingreds().get(i);

                int rX = 18 * i;
                int posX = ((rX % 36) + 30) + 5;
                int posY = (Math.floorDiv(rX, 36) + 1) * 18 - 12;

                if (ingred instanceof IngredientMatchers.MultiStackIngredient multi) {
                    ingreds.add(new PositionedStack(multi.stacks(), posX, posY));
                } else if (ingred instanceof IngredientMatchers.OreIngredient ore) {
                    ingreds.add(new PositionedStack(ore.getOres(), posX, posY));
                } else if (ingred instanceof IngredientMatchers.StackIngredient single) {
                    ingreds.add(new PositionedStack(single.stack(), posX, posY));
                }
            }

            this.result = new PositionedStack(recipe.output(), 111, 15);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return getCycledIngredients(cycleticks / 20, ingreds);
        }

        @Override
        public PositionedStack getResult() {
            return result;
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            return Collections.singletonList(bottle);
        }
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals(getOverlayIdentifier()) && getClass() == NEIKettlebrewingRecipeHandler.class) {
            for (KettlebrewingRecipe.KettleRecipe recipe : KettlebrewingRecipe.brewing().getRecipes()) {
                arecipes.add(new KettlePair(recipe));
            }
        } else {
            super.loadCraftingRecipes(outputId, results);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        for (KettlebrewingRecipe.KettleRecipe recipe : KettlebrewingRecipe.brewing().getRecipes()) {
            if (NEIServerUtils.areStacksSameType(recipe.output(), result)) {
                arecipes.add(new KettlePair(recipe));
            }
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (ingredient == null || ingredient.getItem() == null) return;

        for (KettlebrewingRecipe.KettleRecipe recipe : KettlebrewingRecipe.brewing().getRecipes()) {
            for (IIngredientMatcher matcher : recipe.ingreds()) {
                if (matcher.matches(ingredient)) {
                    arecipes.add(new KettlePair(recipe));
                    break;
                }
            }
        }
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if (ingredients.length > 0 && ingredients[0] instanceof ItemStack) {
            loadUsageRecipes((ItemStack) ingredients[0]);
        }
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new Rectangle(76, 14, 24, 18), getOverlayIdentifier()));
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiKettle.class;
    }

    @Override
    public String getGuiTexture() {
        return SaltyMod.MODID + ":textures/gui/container/kettle.png";
    }

    @Override
    public String getRecipeName() {
        return "Kettle";
    }

    @Override
    public String getOverlayIdentifier() {
        return SaltyMod.MODID + ".kettle";
    }

    @Override
    public void drawExtras(int recipe) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawProgressBar(76, 14, 176, 14, 24, 16, 48, 0);
        Minecraft.getMinecraft().fontRenderer.drawString(TileEntityKettle.WATER_PER_BATCH + " mB", 8, 50, 0x404040);
    }
}
