package darkbum.saltymod.world.generator;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;

import darkbum.saltymod.init.ModBlocks;

public class SavannaLakeGenerator extends WorldGenerator {

    // ---- Tunables: fixed values for now, hook these up to the config later ----

    /** Maximum distance of lake water from the lake center. */
    private static final int LAKE_RADIUS = 7;
    /** Number of overlapping circles that make up the lake outline. */
    private static final int BLOB_COUNT = 5;
    /** Lakes that end up smaller than this (after fitting to the terrain) are discarded. */
    private static final int MIN_LAKE_CELLS = 12;
    private static final int MIN_SURFACE_Y = 55;
    /** How many positions are tried to find flat terrain (the first is the one the decorator picked). */
    private static final int SEARCH_ATTEMPTS = 8;
    /** How far (per axis) the later attempts may move away from the original position. */
    private static final int SEARCH_JITTER = 8;
    /** Fraction of columns in and around the lake (outline + FLAT_MARGIN) that must be level. */
    private static final float MIN_FLATNESS = 0.85F;
    /** Width of the ring around the lake outline that is checked for flatness. */
    private static final int FLAT_MARGIN = 2;
    /** Podzol spread chance per step. Step 0 is the rim around the lake, later steps grow outwards. */
    private static final float[] PODZOL_CHANCES = { 1.0F, 0.7F, 0.5F, 0.35F, 0.2F, 0.1F };
    /** 1 in N podzol blocks gets a saltwort on top. */
    private static final int SALTWORT_CHANCE = 10;
    private static final int SALTWORT_META = 4;

    // ---- Derived constants ----

    /** Lake grid covers the lake, the podzol growth and one extra cell so neighbor checks never go out of bounds. */
    private static final int GRID_RADIUS = LAKE_RADIUS + PODZOL_CHANCES.length + 1;
    private static final int GRID_SIZE = GRID_RADIUS * 2 + 1;
    /** Decoration of a chunk may touch the 2x2 chunk area from its origin: origin..origin + 31 is safe. */
    private static final int WINDOW_SIZE = 32;

    /**
     * Expects x/z to come from a decorator as chunkOrigin + 8 + rand(16), which is what lets us recover the
     * safe 32x32 window below. The y parameter is ignored, the surface is searched for here.
     *
     * @return true if a lake was generated
     */
    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        int originX = ((x - 8) >> 4) << 4;
        int originZ = ((z - 8) >> 4) << 4;

        // Everything that is read around the center (water, rim, flatness check) stays inside the window
        int margin = LAKE_RADIUS + FLAT_MARGIN;
        BiomeGenBase homeBiome = world.getBiomeGenForCoords(x, z);

        boolean[][] outline = shapeLake(random);

        for (int attempt = 0; attempt < SEARCH_ATTEMPTS; attempt++) {
            int centerX = x;
            int centerZ = z;
            if (attempt > 0) {
                centerX += random.nextInt(SEARCH_JITTER * 2 + 1) - SEARCH_JITTER;
                centerZ += random.nextInt(SEARCH_JITTER * 2 + 1) - SEARCH_JITTER;
            }
            centerX = clampToWindow(centerX, originX, margin);
            centerZ = clampToWindow(centerZ, originZ, margin);

            // Don't wander into a neighboring biome while looking for flat ground
            if (world.getBiomeGenForCoords(centerX, centerZ) != homeBiome) continue;

            int groundY = findSurfaceY(world, centerX, centerZ);
            if (groundY < 0) continue;
            if (measureFlatness(world, outline, centerX, groundY, centerZ) < MIN_FLATNESS) continue;

            boolean[][] lake = copyOf(outline);
            removeUnsuitableCells(world, lake, centerX, groundY, centerZ);
            keepConnectedToCenter(lake);
            if (countCells(lake) < MIN_LAKE_CELLS) continue;

            carveLake(world, lake, centerX, groundY, centerZ);
            growPodzol(world, random, lake, centerX, groundY, centerZ, originX, originZ);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Lake outline
    // ------------------------------------------------------------------

    /** Grid index (i, j) maps to world (centerX + i - GRID_RADIUS, centerZ + j - GRID_RADIUS). */
    private static boolean[][] shapeLake(Random random) {
        boolean[][] lake = new boolean[GRID_SIZE][GRID_SIZE];

        addBlob(lake, 0, 0, LAKE_RADIUS * 3 / 5);
        for (int i = 1; i < BLOB_COUNT; i++) {
            int radius = LAKE_RADIUS / 2 + random.nextInt(LAKE_RADIUS / 3 + 1);
            int reach = LAKE_RADIUS - radius; // keeps the blob inside LAKE_RADIUS and overlapping the main one
            int offsetX = random.nextInt(reach * 2 + 1) - reach;
            int offsetZ = random.nextInt(reach * 2 + 1) - reach;
            addBlob(lake, offsetX, offsetZ, radius);
        }
        return lake;
    }

    private static void addBlob(boolean[][] grid, int offsetX, int offsetZ, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) {
                    grid[GRID_RADIUS + offsetX + dx][GRID_RADIUS + offsetZ + dz] = true;
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Flatness
    // ------------------------------------------------------------------

    /** Fraction (0..1) of the columns in and around the outline that are level with the given ground height. */
    private static float measureFlatness(World world, boolean[][] outline, int centerX, int groundY, int centerZ) {
        int checked = 0;
        int level = 0;

        for (int i = FLAT_MARGIN; i < GRID_SIZE - FLAT_MARGIN; i++) {
            for (int j = FLAT_MARGIN; j < GRID_SIZE - FLAT_MARGIN; j++) {
                if (!isNearOutline(outline, i, j)) continue;

                checked++;
                if (isLevel(world, worldX(centerX, i), groundY, worldZ(centerZ, j))) level++;
            }
        }
        return checked == 0 ? 0.0F : (float) level / checked;
    }

    private static boolean isNearOutline(boolean[][] outline, int i, int j) {
        for (int di = -FLAT_MARGIN; di <= FLAT_MARGIN; di++) {
            for (int dj = -FLAT_MARGIN; dj <= FLAT_MARGIN; dj++) {
                if (outline[i + di][j + dj]) return true;
            }
        }
        return false;
    }

    /** Solid ground at lake level with free space above it: not a step up, not a drop, not water. */
    private static boolean isLevel(World world, int x, int groundY, int z) {
        Material above = world.getBlock(x, groundY + 1, z).getMaterial();
        return isSolid(world, x, groundY, z) && !above.isSolid() && !above.isLiquid();
    }

    // ------------------------------------------------------------------
    // Fitting the outline to the terrain
    // ------------------------------------------------------------------

    private static void removeUnsuitableCells(World world, boolean[][] lake, int centerX, int groundY, int centerZ) {
        // Pass 1: only flat, solid ground with no caves underneath can hold water
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (lake[i][j] && !isLakeBed(world, worldX(centerX, i), groundY, worldZ(centerZ, j))) {
                    lake[i][j] = false;
                }
            }
        }

        // Pass 2: every neighbor of a lake cell must be lake or solid at water level, otherwise the water would run out.
        // Removed cells stay solid ground, so removing them can't create new leaks and a single pass is enough.
        for (int i = 1; i < GRID_SIZE - 1; i++) {
            for (int j = 1; j < GRID_SIZE - 1; j++) {
                if (!lake[i][j]) continue;
                int x = worldX(centerX, i);
                int z = worldZ(centerZ, j);
                boolean sealed = (lake[i - 1][j] || isSolid(world, x - 1, groundY, z))
                    && (lake[i + 1][j] || isSolid(world, x + 1, groundY, z))
                    && (lake[i][j - 1] || isSolid(world, x, groundY, z - 1))
                    && (lake[i][j + 1] || isSolid(world, x, groundY, z + 1));
                if (!sealed) lake[i][j] = false;
            }
        }
    }

    private static boolean isLakeBed(World world, int x, int groundY, int z) {
        Block ground = world.getBlock(x, groundY, z);
        Block above = world.getBlock(x, groundY + 1, z);
        return (ground instanceof BlockGrass || ground instanceof BlockDirt) && !above.getMaterial().isSolid()
            && !above.getMaterial().isLiquid()
            && isSolid(world, x, groundY - 1, z)
            && isSolid(world, x, groundY - 2, z)
            && isSolid(world, x, groundY - 3, z);
    }

    /** Flood fill from the center so the lake is always a single body of water. */
    private static void keepConnectedToCenter(boolean[][] lake) {
        boolean[][] connected = new boolean[GRID_SIZE][GRID_SIZE];
        Deque<int[]> queue = new ArrayDeque<>();

        if (lake[GRID_RADIUS][GRID_RADIUS]) {
            connected[GRID_RADIUS][GRID_RADIUS] = true;
            queue.add(new int[] { GRID_RADIUS, GRID_RADIUS });
        }

        int[][] directions = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            for (int[] direction : directions) {
                int i = cell[0] + direction[0];
                int j = cell[1] + direction[1];
                if (i >= 0 && i < GRID_SIZE && j >= 0 && j < GRID_SIZE && lake[i][j] && !connected[i][j]) {
                    connected[i][j] = true;
                    queue.add(new int[] { i, j });
                }
            }
        }

        for (int i = 0; i < GRID_SIZE; i++) {
            System.arraycopy(connected[i], 0, lake[i], 0, GRID_SIZE);
        }
    }

    private static int countCells(boolean[][] grid) {
        int count = 0;
        for (boolean[] row : grid) {
            for (boolean cell : row) {
                if (cell) count++;
            }
        }
        return count;
    }

    private static boolean[][] copyOf(boolean[][] grid) {
        boolean[][] copy = new boolean[GRID_SIZE][GRID_SIZE];
        for (int i = 0; i < GRID_SIZE; i++) {
            System.arraycopy(grid[i], 0, copy[i], 0, GRID_SIZE);
        }
        return copy;
    }

    // ------------------------------------------------------------------
    // Carving
    // ------------------------------------------------------------------

    /** Interior cells get 2 blocks of water, cells at the edge get 1. One layer of mineral mud underneath. */
    private static void carveLake(World world, boolean[][] lake, int centerX, int groundY, int centerZ) {
        for (int i = 1; i < GRID_SIZE - 1; i++) {
            for (int j = 1; j < GRID_SIZE - 1; j++) {
                if (!lake[i][j]) continue;

                int x = worldX(centerX, i);
                int z = worldZ(centerZ, j);
                boolean deep = lake[i - 1][j] && lake[i + 1][j] && lake[i][j - 1] && lake[i][j + 1];

                // Clear grass/flowers above so nothing is left floating over the water
                for (int dy = 1; dy <= 2; dy++) {
                    if (!isSolid(world, x, groundY + dy, z)) {
                        world.setBlock(x, groundY + dy, z, Blocks.air, 0, 2);
                    }
                }

                world.setBlock(x, groundY, z, Blocks.water, 0, 2);
                if (deep) {
                    world.setBlock(x, groundY - 1, z, Blocks.water, 0, 2);
                    world.setBlock(x, groundY - 2, z, ModBlocks.mineral_mud, 0, 2);
                } else {
                    world.setBlock(x, groundY - 1, z, ModBlocks.mineral_mud, 0, 2);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Podzol
    // ------------------------------------------------------------------

    /**
     * Step 0 turns every grass block next to the lake into podzol. Each further step spreads from the cells added
     * in the previous step, with a lower chance each time, which gives irregular patches fading out from the shore.
     * Podzol follows the terrain by one block up or down, so it doesn't stop at small steps.
     */
    private static void growPodzol(World world, Random random, boolean[][] lake, int centerX, int groundY,
                                   int centerZ, int originX, int originZ) {
        boolean[][] taken = copyOf(lake); // lake or podzol already

        boolean[][] source = lake;
        for (float chance : PODZOL_CHANCES) {
            boolean[][] added = new boolean[GRID_SIZE][GRID_SIZE];

            for (int i = 1; i < GRID_SIZE - 1; i++) {
                for (int j = 1; j < GRID_SIZE - 1; j++) {
                    if (taken[i][j] || !touches(source, i, j) || random.nextFloat() >= chance) continue;

                    int x = worldX(centerX, i);
                    int z = worldZ(centerZ, j);
                    if (isOutsideWindow(x, originX) || isOutsideWindow(z, originZ)) continue;

                    int y = findGrassY(world, x, groundY, z);
                    if (y < 0) continue;

                    world.setBlock(x, y, z, Blocks.dirt, 2, 2); // dirt metadata 2 = podzol
                    added[i][j] = true;

                    if (random.nextInt(SALTWORT_CHANCE) == 0
                        && world.getBlock(x, y + 1, z).getMaterial().isReplaceable()) {
                        world.setBlock(x, y + 1, z, ModBlocks.saltworts, SALTWORT_META, 2);
                    }
                }
            }

            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    if (added[i][j]) taken[i][j] = true;
                }
            }
            source = added;
        }
    }

    /** Grass at lake level, or one block above or below it, with free space on top. Returns its Y or -1. */
    private static int findGrassY(World world, int x, int groundY, int z) {
        int[] offsets = { 0, 1, -1 };
        for (int offset : offsets) {
            int y = groundY + offset;
            if (world.getBlock(x, y, z) instanceof BlockGrass && !isSolid(world, x, y + 1, z)) return y;
        }
        return -1;
    }

    private static boolean touches(boolean[][] grid, int i, int j) {
        return grid[i - 1][j] || grid[i + 1][j] || grid[i][j - 1] || grid[i][j + 1];
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Walks down from the top and returns the Y of the first grass block, or -1 if something else is in the way. */
    private static int findSurfaceY(World world, int x, int z) {
        for (int y = world.getHeightValue(x, z); y >= MIN_SURFACE_Y; y--) {
            Block block = world.getBlock(x, y, z);
            if (block instanceof BlockGrass) return y;

            Material material = block.getMaterial();
            boolean foliage = material == Material.leaves || material == Material.wood;
            if (material.isLiquid() || (material.isSolid() && !foliage)) return -1;
        }
        return -1;
    }

    private static boolean isSolid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial().isSolid();
    }

    private static int worldX(int centerX, int gridIndex) {
        return centerX + gridIndex - GRID_RADIUS;
    }

    private static int worldZ(int centerZ, int gridIndex) {
        return centerZ + gridIndex - GRID_RADIUS;
    }

    private static boolean isOutsideWindow(int pos, int origin) {
        return pos < origin || pos >= origin + WINDOW_SIZE;
    }

    private static int clampToWindow(int pos, int origin, int margin) {
        int min = origin + margin;
        int max = origin + WINDOW_SIZE - 1 - margin;
        if (min > max) return origin + WINDOW_SIZE / 2; // radius too large to fit at all
        return Math.max(min, Math.min(max, pos));
    }
}
