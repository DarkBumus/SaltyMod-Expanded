package darkbum.saltymod.world.structure;

import net.minecraft.init.Blocks;

import darkbum.saltymod.init.ModBlocks;
import darkbum.saltymod.util.StructureBuilder;

/** A tent, optionally with a fenced hay pen ("stable") attached to its side. Origin is the tent's corner. */
public class CampTent {

    private static final String LOOT_SMALL = "campChest_I";
    private static final String LOOT_WITH_STABLE = "campChest_II";

    private final int woolMeta;
    private final boolean hasChest;
    private final boolean hasStable;

    public CampTent(int woolMeta, boolean hasChest, boolean hasStable) {
        this.woolMeta = woolMeta;
        this.hasChest = hasChest;
        this.hasStable = hasStable;
    }

    public void place(StructureBuilder b) {
        placeFoundation(b);
        placeTent(b);
        if (hasStable) placeStable(b);
    }

    private void placeFoundation(StructureBuilder b) {
        int width = hasStable ? 7 : 4;
        for (int x = 0; x <= width; x++) {
            for (int z = 0; z >= -7; z--) {
                b.setIfAir(x, -1, z, ModBlocks.salt_dirt_lite, 0);
            }
        }
    }

    private void placeTent(StructureBuilder b) {
        // Level 0: walls, beds, chest and the posts of the entrance frame
        b.fillRow(0, 0, 0, 0, -7, Blocks.wool, woolMeta);
        b.placeBed(1, 0, -5, 2);
        b.set(2, 0, 0, Blocks.fence, 0);
        b.set(2, 0, -7, Blocks.fence, 0);
        b.placeBed(3, 0, -2, 0);
        if (hasChest) {
            b.placeChest(3, 0, -3, 4, hasStable ? LOOT_WITH_STABLE : LOOT_SMALL);
        }
        b.fillRow(4, 0, 0, 4, -7, Blocks.wool, woolMeta);

        // Level 1
        b.fillRow(0, 1, 0, 0, -7, Blocks.wool, woolMeta);
        b.set(2, 1, 0, Blocks.fence, 0);
        b.set(2, 1, -7, Blocks.fence, 0);
        b.fillRow(4, 1, 0, 4, -7, Blocks.wool, woolMeta);

        // Level 2
        b.fillRow(1, 2, 0, 1, -7, Blocks.wool, woolMeta);
        b.set(2, 2, 0, Blocks.fence, 0);
        b.set(2, 2, -7, Blocks.fence, 0);
        b.fillRow(3, 2, 0, 3, -7, Blocks.wool, woolMeta);

        // Level 3: ridge
        b.fillRow(2, 3, 0, 2, -7, Blocks.wool, woolMeta);
    }

    private void placeStable(StructureBuilder b) {
        // Level 0: fence pen with a gate, scattered hay
        b.set(5, 0, -1, Blocks.fence, 0);
        b.set(5, 0, -6, Blocks.fence, 0);
        b.placeGate(6, 0, -1, 2);
        b.set(6, 0, -6, Blocks.fence, 0);
        b.fillRow(7, 0, -1, 7, -6, Blocks.fence, 0);
        b.setWithChance(5, 0, -3, Blocks.hay_block, 0.5F, 0, 4, 8);
        b.setWithChance(5, 0, -4, Blocks.hay_block, 0.5F, 0, 4, 8);
        b.setWithChance(5, 0, -5, Blocks.hay_block, 0.5F, 0, 4, 8);
        b.setWithChance(6, 0, -3, Blocks.hay_block, 0.25F, 0, 4, 8);
        b.setWithChance(6, 0, -4, Blocks.hay_block, 0.5F, 0, 4, 8);
        b.setWithChance(6, 0, -5, Blocks.hay_block, 0.25F, 0, 4, 8);

        // Level 1
        b.set(7, 1, -1, Blocks.fence, 0);
        b.set(7, 1, -6, Blocks.fence, 0);
        b.setWithChance(5, 1, -4, Blocks.hay_block, 0.25F, 0, 4, 8);
        b.setWithChance(5, 1, -5, Blocks.hay_block, 0.1F, 0, 4, 8);
        b.setWithChance(6, 1, -4, Blocks.hay_block, 0.1F, 0, 4, 8);
        b.setWithChance(6, 1, -5, Blocks.hay_block, 0.25F, 0, 4, 8);

        // Level 2: slab roof
        b.fillArea(4, 2, -1, 7, -6, Blocks.wooden_slab, 0);
    }
}
