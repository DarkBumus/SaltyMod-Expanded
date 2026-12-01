package darkbum.saltymod.world.biome;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

/**
 * Replaces complete, connected swamp regions with Salt Marsh.
 * Swampland and Swampland M belong to the same biome family.
 * A complete region is replaced if any of its cells borders
 * an ocean biome and the region's deterministic random check succeeds.
 *
 * @author DarkBum
 */
public class GenLayerSaltMarshReplacement extends GenLayer {

    /**
     * Maximum number of cells allowed in a connected swamp region.
     * Regions exceeding this limit are consistently excluded
     * from replacement to prevent excessive memory consumption
     * and unbounded searches.
     */
    private static final int MAX_REGION_CELLS = 131072;

    /**
     * Maximum number of individual biome-cell decisions retained in memory.
     */
    private static final int MAX_CACHED_CELLS = 262144;

    /**
     * Size of the cached source-biome tiles.
     */
    private static final int CACHE_TILE_SIZE = 32;

    /**
     * Four-way adjacency. Diagonal connections do not count.
     */
    private static final int[][] NEIGHBORS = {
        { 0, -1 },
        { 0, 1 },
        { -1, 0 },
        { 1, 0 }
    };

    private final GenLayer preShoreLayer;

    private final int[] sourceBiomeIds;
    private final int replacementBiomeId;
    private final int chancePercent;

    /**
     * Caches the replacement decision for every known cell.
     * Access is synchronized because this cache may be queried
     * repeatedly during world generation.
     */
    private final Map<Long, Boolean> decisionCache =
        new LinkedHashMap<>(4096, 0.75F, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, Boolean> eldest) {
                return size() > MAX_CACHED_CELLS;
            }
        };

    public GenLayerSaltMarshReplacement(
        long seed,
        GenLayer shoreLayer,
        GenLayer preShoreLayer,
        int[] sourceBiomeIds,
        int replacementBiomeId,
        int chancePercent
    ) {
        super(seed);

        this.parent = shoreLayer;
        this.preShoreLayer = preShoreLayer;

        this.sourceBiomeIds = sourceBiomeIds.clone();
        this.replacementBiomeId = replacementBiomeId;
        this.chancePercent = Math.max(0, Math.min(100, chancePercent));
    }

    @Override
    public int[] getInts(
        int areaX,
        int areaZ,
        int areaWidth,
        int areaHeight
    ) {
        int areaSize = areaWidth * areaHeight;

        // Preserve the original Vanilla Shore layer result.
        int[] shoreBiomes = this.parent.getInts(
            areaX,
            areaZ,
            areaWidth,
            areaHeight
        );

        int[] result = IntCache.getIntCache(areaSize);

        System.arraycopy(
            shoreBiomes,
            0,
            result,
            0,
            areaSize
        );

        if (chancePercent <= 0) {
            return result;
        }

        // Local cache for source-biome tiles queried during flood fill.
        BiomeGrid sourceGrid = new BiomeGrid(preShoreLayer);

        for (int z = 0; z < areaHeight; z++) {
            for (int x = 0; x < areaWidth; x++) {

                int worldX = areaX + x;
                int worldZ = areaZ + z;

                int sourceBiome = sourceGrid.getBiome(worldX, worldZ);

                if (!isSourceBiome(sourceBiome)) {
                    continue;
                }

                if (shouldReplaceRegion(worldX, worldZ, sourceGrid)) {
                    result[x + z * areaWidth] = replacementBiomeId;
                }
            }
        }

        return result;
    }

    /**
     * Checks whether a biome belongs to the swamp family.
     */
    private boolean isSourceBiome(int biomeId) {
        for (int sourceId : sourceBiomeIds) {
            if (biomeId == sourceId) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the cached or newly calculated replacement decision
     * for the complete connected swamp region containing the given cell.
     */
    private boolean shouldReplaceRegion(
        int startX,
        int startZ,
        BiomeGrid sourceGrid
    ) {
        long startKey = pack(startX, startZ);

        Boolean cached = getCachedDecision(startKey);

        if (cached != null) {
            return cached;
        }

        Set<Long> region = new HashSet<>();
        Queue<Long> pending = new ArrayDeque<>();

        region.add(startKey);
        pending.add(startKey);

        int anchorX = startX;
        int anchorZ = startZ;

        boolean touchesOcean = false;
        boolean regionTooLarge = false;

        /*
         * Flood fill the entire connected swamp region.
         *
         * Both Swampland and Swampland M are treated identically.
         */
        while (!pending.isEmpty()) {

            long currentKey = pending.remove();

            int currentX = unpackX(currentKey);
            int currentZ = unpackZ(currentKey);

            for (int[] offset : NEIGHBORS) {

                int neighborX = currentX + offset[0];
                int neighborZ = currentZ + offset[1];

                int neighborBiome = sourceGrid.getBiome(
                    neighborX,
                    neighborZ
                );

                if (isSourceBiome(neighborBiome)) {

                    long neighborKey = pack(neighborX, neighborZ);

                    if (region.add(neighborKey)) {

                        if (region.size() > MAX_REGION_CELLS) {
                            regionTooLarge = true;
                            break;
                        }

                        pending.add(neighborKey);

                        // Find a deterministic anchor:
                        // smallest X, then smallest Z.
                        if (neighborX < anchorX
                            || (neighborX == anchorX && neighborZ < anchorZ)) {

                            anchorX = neighborX;
                            anchorZ = neighborZ;
                        }
                    }

                } else if (isBiomeOceanic(neighborBiome)) {

                    touchesOcean = true;
                }
            }

            if (regionTooLarge) {
                break;
            }
        }

        boolean replace = false;

        /*
         * Oversized regions are deliberately excluded.
         *
         * This decision is independent of the starting cell:
         * every starting point in the same oversized component
         * will eventually exceed the same limit.
         */
        if (!regionTooLarge && touchesOcean) {

            // One deterministic random decision per complete region.
            initChunkSeed(anchorX, anchorZ);

            replace = nextInt(100) < chancePercent;
        }

        // Store the same result for every discovered cell.
        cacheRegion(region, replace);

        return replace;
    }

    private Boolean getCachedDecision(long key) {
        synchronized (decisionCache) {
            return decisionCache.get(key);
        }
    }

    private void cacheRegion(Set<Long> region, boolean replace) {
        synchronized (decisionCache) {
            for (Long key : region) {
                decisionCache.put(key, replace);
            }
        }
    }

    /**
     * Packs two signed integer coordinates into one long.
     */
    private static long pack(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private static int unpackX(long key) {
        return (int) (key >> 32);
    }

    private static int unpackZ(long key) {
        return (int) key;
    }

    /**
     * Provides cached access to the original biome layer.
     * Tiles are copied because GenLayer results use IntCache,
     * whose backing arrays may be reused.
     */
    private static class BiomeGrid {

        private final GenLayer sourceLayer;
        private final Map<Long, int[]> tiles = new HashMap<>();

        private BiomeGrid(GenLayer sourceLayer) {
            this.sourceLayer = sourceLayer;
        }

        private int getBiome(int x, int z) {

            int tileX = Math.floorDiv(x, CACHE_TILE_SIZE);
            int tileZ = Math.floorDiv(z, CACHE_TILE_SIZE);

            int localX = x - tileX * CACHE_TILE_SIZE;
            int localZ = z - tileZ * CACHE_TILE_SIZE;

            long tileKey = pack(tileX, tileZ);

            int[] tile = tiles.get(tileKey);

            if (tile == null) {

                int originX = tileX * CACHE_TILE_SIZE;
                int originZ = tileZ * CACHE_TILE_SIZE;

                int[] generated = sourceLayer.getInts(
                    originX,
                    originZ,
                    CACHE_TILE_SIZE,
                    CACHE_TILE_SIZE
                );

                tile = Arrays.copyOf(
                    generated,
                    CACHE_TILE_SIZE * CACHE_TILE_SIZE
                );

                tiles.put(tileKey, tile);
            }

            return tile[localX + localZ * CACHE_TILE_SIZE];
        }
    }
}
