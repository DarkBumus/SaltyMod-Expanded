package darkbum.saltymod.world.worldgen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import darkbum.saltymod.init.ModBlocks;
import darkbum.saltymod.util.StructureBuilder;
import darkbum.saltymod.util.StructureUtils;
import darkbum.saltymod.util.StructureUtils.Rotation;
import darkbum.saltymod.world.structure.CampTent;
import darkbum.saltymod.world.structure.Campfire;
import darkbum.saltymod.world.structure.DryingPlace;

public class WorldGenBrickmakerCamp extends WorldGenerator {

    /** Wool colors of the tents: white, gray, light gray, brown, black. */
    private static final int[] WOOL_METAS = { 0, 7, 8, 12, 15 };

    // Footprint in the camp's own coordinates: x from 0 to 19, z from 0 to -16
    private static final int MIN_X = 0;
    private static final int MAX_X = 19;
    private static final int MIN_Z = -16;
    private static final int MAX_Z = 0;
    private static final int WIDTH = MAX_X - MIN_X + 1;
    private static final int LENGTH = MAX_Z - MIN_Z + 1;

    /** Levels above the camp's floor that are cleared of trees, grass and so on. */
    private static final int CLEAR_HEIGHT = 24;
    /** No column of the site may be higher or lower than the floor by more than this. */
    private static final int MAX_HEIGHT_DIFFERENCE = 1;
    /** At most this fraction of the columns may differ from the floor height at all. */
    private static final float MAX_UNEVEN_FRACTION = 0.2F;
    /** Decoration may touch the 2x2 chunk area from its origin: 32 blocks. */
    private static final int WINDOW_SIZE = 32;

    /**
     * Expects x/z to be chunkOrigin + 8 + rand(16), as the decorator picks them, which is what lets us recover the
     * safe 32x32 area below. The y parameter is ignored, the ground is searched for here.
     */
    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        Rotation rotation = Rotation.fromIndex(rand.nextInt(4));

        int windowX = ((x - 8) >> 4) << 4;
        int windowZ = ((z - 8) >> 4) << 4;
        StructureBuilder.Bounds bounds = new StructureBuilder.Bounds(
            windowX, windowX + WINDOW_SIZE - 1,
            windowZ, windowZ + WINDOW_SIZE - 1);

        // Move the camp so its whole (rotated) footprint lies inside the safe area
        int[] cornerA = StructureUtils.rotatePosition(MIN_X, MIN_Z, rotation);
        int[] cornerB = StructureUtils.rotatePosition(MAX_X, MAX_Z, rotation);
        int originX = clamp(x,
            bounds.minX() - Math.min(cornerA[0], cornerB[0]),
            bounds.maxX() - Math.max(cornerA[0], cornerB[0]));
        int originZ = clamp(z,
            bounds.minZ() - Math.min(cornerA[1], cornerB[1]),
            bounds.maxZ() - Math.max(cornerA[1], cornerB[1]));

        int[][] groundY = new int[WIDTH][LENGTH];
        if (!surveyGround(world, rotation, originX, originZ, groundY)) return false;

        int floorGroundY = mostCommonHeight(groundY);
        if (!isLevelEnough(groundY, floorGroundY)) return false;

        // The camp's origin sits on the first free level above the ground
        StructureBuilder camp = new StructureBuilder(world, rand, bounds, originX, floorGroundY + 1, originZ, rotation);
        clearSite(camp);
        buildCamp(camp, rand);
        return true;
    }

    // ------------------------------------------------------------------
    // Site selection
    // ------------------------------------------------------------------

    /** Records the ground height of every column of the footprint, false if anything is unsuitable. */
    private boolean surveyGround(World world, Rotation rotation, int originX, int originZ, int[][] groundY) {
        for (int lx = MIN_X; lx <= MAX_X; lx++) {
            for (int lz = MIN_Z; lz <= MAX_Z; lz++) {
                int[] offset = StructureUtils.rotatePosition(lx, lz, rotation);
                int worldX = originX + offset[0];
                int worldZ = originZ + offset[1];

                int y = findGroundY(world, worldX, worldZ);
                if (y < 0 || !isValidGround(world.getBlock(worldX, y, worldZ))) return false;

                groundY[lx - MIN_X][lz - MIN_Z] = y;
            }
        }
        return true;
    }

    /** Y of the topmost solid block, looking past plants and leaves. -1 if there is water or lava on top. */
    private static int findGroundY(World world, int x, int z) {
        for (int y = world.getHeightValue(x, z); y > 0; y--) {
            Material material = world.getBlock(x, y, z).getMaterial();
            if (material.isLiquid()) return -1;
            if (material.isSolid() && material != Material.leaves) return y;
        }
        return -1;
    }

    private static boolean isValidGround(Block block) {
        return block == Blocks.grass || block == Blocks.dirt || block == ModBlocks.salt_grass
            || block == ModBlocks.salt_dirt_lite || block == ModBlocks.mineral_mud;
    }

    /** The most common ground height becomes the floor, ties go to the lower one. */
    private static int mostCommonHeight(int[][] groundY) {
        int[] counts = new int[256];
        for (int[] column : groundY) {
            for (int height : column) {
                counts[height]++;
            }
        }

        int best = 0;
        for (int height = 1; height < counts.length; height++) {
            if (counts[height] > counts[best]) best = height;
        }
        return best;
    }

    private static boolean isLevelEnough(int[][] groundY, int floorGroundY) {
        int maxUneven = (int) (WIDTH * LENGTH * MAX_UNEVEN_FRACTION);
        int uneven = 0;

        for (int[] column : groundY) {
            for (int height : column) {
                int difference = Math.abs(height - floorGroundY);
                if (difference > MAX_HEIGHT_DIFFERENCE) return false;
                if (difference != 0) uneven++;
            }
        }
        return uneven <= maxUneven;
    }

    // ------------------------------------------------------------------
    // Site preparation and the camp itself
    // ------------------------------------------------------------------

    /** Removes everything above the floor inside the footprint: grass, flowers, trunks, leaves... */
    private void clearSite(StructureBuilder camp) {
        for (int lx = MIN_X; lx <= MAX_X; lx++) {
            for (int lz = MIN_Z; lz <= MAX_Z; lz++) {
                for (int dy = 0; dy < CLEAR_HEIGHT; dy++) {
                    if (!camp.isAir(lx, dy, lz)) {
                        camp.set(lx, dy, lz, Blocks.air, 0);
                    }
                }
            }
        }
    }

    private void buildCamp(StructureBuilder camp, Random rand) {
        // At least one tent, the drying place is optional, the campfire is always there
        boolean smallTent = rand.nextBoolean();
        boolean stableTent = !smallTent || rand.nextBoolean();
        boolean dryingPlace = rand.nextBoolean();

        if (smallTent) {
            new CampTent(randomWool(rand), rand.nextBoolean(), false).place(camp.child(7, -1, Rotation.WEST));
        }
        if (stableTent) {
            new CampTent(randomWool(rand), rand.nextBoolean(), true).place(camp.child(11, -9, Rotation.NORTH));
        }

        new Campfire().place(camp.child(10, 0, Rotation.NORTH));

        if (dryingPlace) {
            new DryingPlace(rand.nextBoolean()).place(camp.child(1, -7, Rotation.NORTH));
        }
    }

    private static int randomWool(Random rand) {
        return WOOL_METAS[rand.nextInt(WOOL_METAS.length)];
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
