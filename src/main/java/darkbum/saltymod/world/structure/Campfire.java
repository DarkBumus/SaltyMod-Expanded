package darkbum.saltymod.world.structure;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import darkbum.saltymod.init.ModBlocks;
import darkbum.saltymod.util.StructureBuilder;

/** Logs around a fire, sunk one block into the ground. */
public class Campfire {

    public void place(StructureBuilder b) {
        placeFoundation(b);
        placeFire(b);

        b.fillLogRow(0, 0, -2, 0, -4, ModBlocks.salt_crusted_oak_log, 8);
        b.fillLogRow(2, 0, -6, 4, -6, ModBlocks.salt_crusted_oak_log, 4);
    }

    private void placeFoundation(StructureBuilder b) {
        for (int dz = -2; dz >= -4; dz--) {
            b.setIfAir(0, -1, dz, ModBlocks.salt_dirt_lite, 0);
        }
        for (int dx = 2; dx <= 4; dx++) {
            b.setIfAir(dx, -1, -6, ModBlocks.salt_dirt_lite, 0);
        }
        b.setIfAir(3, -2, -3, ModBlocks.salt_dirt_lite, 0);
    }

    private void placeFire(StructureBuilder b) {
        Block campfire = Loader.isModLoaded("campfirebackport")
            ? GameRegistry.findBlock("campfirebackport", "campfire")
            : null;

        if (campfire != null) {
            b.set(3, -1, -3, Blocks.hay_block, 0);
            b.set(3, 0, -3, campfire, 3);
        } else {
            b.set(3, -1, -3, Blocks.netherrack, 0);
            b.set(3, 0, -3, Blocks.fire, 0);
        }
    }
}
