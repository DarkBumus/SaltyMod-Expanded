package darkbum.saltymod.world.worldgen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenLakesMod extends WorldGenerator {

    /**
     * A lake cell is only generated if no column within this many blocks of it (square area) has its surface above
     * the lake cell's. Walls therefore always keep a flat shore of this width between them and the water, instead of
     * dropping two blocks straight into the lake. Keep this at 2 or lower, the lake reads this far beyond its radius
     * and decoration is only safe inside its 32x32 area.
     */
    private static final int SHORE_BUFFER = 1;

    private final Block fluidBlock;
    private final Block subWaterBlock;
    private final int fixedRadius;
    private final int minY;
    private final int maxY;

    public WorldGenLakesMod(Block fluidBlock, Block subWaterBlock, int radius, int minY, int maxY) {
        this.fluidBlock = fluidBlock;
        this.subWaterBlock = subWaterBlock;
        this.fixedRadius = radius;
        this.minY = minY;
        this.maxY = maxY;
    }

    @Override
    public boolean generate(World world, Random rand, int x, int y, int z) {
        int radius = rand.nextInt(3) + fixedRadius;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                double distX = dx + rand.nextGaussian() * 0.5;
                double distZ = dz + rand.nextGaussian() * 0.5;
                double dist = distX * distX + distZ * distZ;

                if (dist <= radius * radius) {
                    int realX = x + dx;
                    int realZ = z + dz;

                    int topY = world.getHeightValue(realX, realZ);
                    int waterY = topY - 1;

                    if (waterY < minY || waterY > maxY) continue;

                    Block blockBelow = world.getBlock(realX, waterY, realZ);
                    Block blockAbove = world.getBlock(realX, waterY + 1, realZ);

                    if (blockBelow.getMaterial().isSolid() && !blockAbove.getMaterial().isSolid()
                        && isBlockSurroundedBySolidOrWater(world, realX, waterY, realZ)
                        && !hasHigherGroundNearby(world, realX, realZ, waterY)) {
                        // The block below the water
                        world.setBlock(realX, waterY - 1, realZ, subWaterBlock, 0, 2);
                        // The water block
                        world.setBlock(realX, waterY, realZ, fluidBlock, 0, 2);
                    }
                }
            }
        }

        return true;
    }

    /** True if any column within SHORE_BUFFER blocks has its surface above the given water level. */
    private boolean hasHigherGroundNearby(World world, int x, int z, int waterY) {
        for (int dx = -SHORE_BUFFER; dx <= SHORE_BUFFER; dx++) {
            for (int dz = -SHORE_BUFFER; dz <= SHORE_BUFFER; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (world.getHeightValue(x + dx, z + dz) - 1 > waterY) return true;
            }
        }
        return false;
    }

    private boolean isBlockSurroundedBySolidOrWater(World world, int x, int y, int z) {
        return isSolidOrLiquid(world, x + 1, y, z) && isSolidOrLiquid(world, x - 1, y, z)
            && isSolidOrLiquid(world, x, y, z + 1) && isSolidOrLiquid(world, x, y, z - 1)
            && isSolidOrLiquid(world, x, y - 1, z);
    }

    private boolean isSolidOrLiquid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial().isSolid() || world.getBlock(x, y, z).getMaterial().isLiquid();
    }
}
