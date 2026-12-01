package darkbum.saltymod.world.structure;

import darkbum.saltymod.init.ModBlocks;
import darkbum.saltymod.util.StructureBuilder;

/** A grid of drying wet mud bricks, optionally with a chest buried underneath one of them. */
public class DryingPlace {

    private static final String LOOT = "campChest_III";
    private static final int CHEST_X = 5;
    private static final int CHEST_Z = -5;

    /** Chance of a wet mud brick per spot. Rows go from z = -1 to z = -7, columns from x = 1 to x = 7 (every 2nd block). */
    private static final float[][] MUD_BRICK_CHANCE = {
        { 0.5F, 0.5F, 0.25F, 0.25F },
        { 0.75F, 0.75F, 0.5F, 0.5F },
        { 1.0F, 1.0F, 1.0F, 0.75F },
        { 1.0F, 1.0F, 1.0F, 0.75F },
    };

    private final boolean hasChest;

    public DryingPlace(boolean hasChest) {
        this.hasChest = hasChest;
    }

    public void place(StructureBuilder b) {
        placeFoundation(b);
        if (hasChest) {
            b.placeChest(CHEST_X, -1, CHEST_Z, 3, LOOT);
        }
        placeMudBricks(b);
    }

    private void placeFoundation(StructureBuilder b) {
        for (int dx = 1; dx <= 7; dx += 2) {
            for (int dz = -1; dz >= -7; dz -= 2) {
                // The chest is sunk one block deeper than the rest, so its foundation goes one block deeper too
                int foundationY = (hasChest && dx == CHEST_X && dz == CHEST_Z) ? -2 : -1;
                b.setIfAir(dx, foundationY, dz, ModBlocks.salt_dirt_lite, 0);
            }
        }
    }

    private void placeMudBricks(StructureBuilder b) {
        for (int row = 0; row < MUD_BRICK_CHANCE.length; row++) {
            for (int column = 0; column < MUD_BRICK_CHANCE[row].length; column++) {
                int dx = 1 + column * 2;
                int dz = -1 - row * 2;
                b.setWithChance(dx, 0, dz, ModBlocks.wet_mud_brick, MUD_BRICK_CHANCE[row][column], 0, 1, 2);
            }
        }
    }
}
