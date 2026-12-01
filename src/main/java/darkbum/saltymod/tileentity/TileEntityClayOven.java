package darkbum.saltymod.tileentity;

import darkbum.saltymod.util.IngredientRecipeRegistry;
import darkbum.saltymod.util.OvenbakingRecipe;

/**
 * Tile Entity class for the clay oven block.
 * The clay oven is a tile entity container block that produces item in a cooking context.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class TileEntityClayOven extends TileEntityIngredientMachine<OvenbakingRecipe.OvenRecipe> {

    public static final int[] slotOutput = new int[]{4};
    private static final int[] SLOTS_INPUT = new int[]{0, 1, 2, 3};

    public TileEntityClayOven() {
        super(9);
    }

    @Override
    protected String getDefaultName() {
        return "container.clay_oven";
    }

    @Override
    protected int getProcessDuration() {
        return 200;
    }

    @Override
    protected IngredientRecipeRegistry<OvenbakingRecipe.OvenRecipe> getRegistry() {
        return OvenbakingRecipe.baking();
    }

    @Override
    protected int[] getInputSlots() {
        return SLOTS_INPUT;
    }

    @Override
    protected int getOutputSlot() {
        return slotOutput[0];
    }

    @Override
    public boolean shouldDropOnBreak(int slot) {
        return slot != slotOutput[0]; // preserved original behavior, see notes
    }
}
