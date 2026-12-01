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
 * Replaces complete connected regions of a biome family.
 * Multiple source biomes share one replacement decision.
 * Each source biome is mapped to its corresponding replacement biome.
 * Regions touching forbidden biome variants are never replaced.
 *
 * @author DarkBum
 */
public class GenLayerConnectedBiomeFamilyReplacement extends GenLayer {

    private static final int MAX_REGION_CELLS = 131072;
    private static final int MAX_CACHED_CELLS = 262144;
    private static final int CACHE_TILE_SIZE = 32;

    /**
     * Four-way connectivity for the biome family.
     */
    private static final int[][] NEIGHBORS = {
        { 0, -1 },
        { 0, 1 },
        { -1, 0 },
        { 1, 0 }
    };

    /**
     * Eight-way adjacency for forbidden biome detection.
     * Diagonal contact also prevents replacement.
     */
    private static final int[][] ADJACENT_NEIGHBORS = {
        { 0, -1 },
        { 0, 1 },
        { -1, 0 },
        { 1, 0 },
        { -1, -1 },
        { -1, 1 },
        { 1, -1 },
        { 1, 1 }
    };

    private final GenLayer sourceLayer;

    private final int[] sourceBiomeIds;
    private final int[] replacementBiomeIds;

    /**
     * Biomes which prevent replacement when touching
     * any cell of a connected source biome region.
     */
    private final Set<Integer> forbiddenBiomeIds;

    private final int chancePercent;

    private final Map<Long, Boolean> decisionCache =
        new LinkedHashMap<>(4096, 0.75F, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, Boolean> eldest) {
                return size() > MAX_CACHED_CELLS;
            }
        };

    public GenLayerConnectedBiomeFamilyReplacement(
        long seed,
        GenLayer parent,
        GenLayer sourceLayer,
        int[] sourceBiomeIds,
        int[] replacementBiomeIds,
        int[] forbiddenBiomeIds,
        int chancePercent
    ) {
        super(seed);

        if (sourceBiomeIds == null
            || replacementBiomeIds == null
            || sourceBiomeIds.length == 0
            || sourceBiomeIds.length != replacementBiomeIds.length) {

            throw new IllegalArgumentException(
                "Source and replacement biome arrays must have the same non-zero length."
            );
        }

        this.parent = parent;
        this.sourceLayer = sourceLayer;

        this.sourceBiomeIds = sourceBiomeIds.clone();
        this.replacementBiomeIds = replacementBiomeIds.clone();

        this.forbiddenBiomeIds = new HashSet<>();

        if (forbiddenBiomeIds != null) {
            for (int biomeId : forbiddenBiomeIds) {
                this.forbiddenBiomeIds.add(biomeId);
            }
        }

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
        int[] original = this.parent.getInts(
            areaX,
            areaZ,
            areaWidth,
            areaHeight
        );

        int[] result = IntCache.getIntCache(areaSize);

        System.arraycopy(original, 0, result, 0, areaSize);

        if (chancePercent <= 0) {
            return result;
        }

        // Cached access to the original biome layer before Shore.
        BiomeGrid sourceGrid = new BiomeGrid(sourceLayer);

        for (int z = 0; z < areaHeight; z++) {
            for (int x = 0; x < areaWidth; x++) {

                int worldX = areaX + x;
                int worldZ = areaZ + z;

                int sourceBiome = sourceGrid.getBiome(worldX, worldZ);
                int mappingIndex = getSourceIndex(sourceBiome);

                if (mappingIndex < 0) {
                    continue;
                }

                int index = x + z * areaWidth;

                /*
                 * Preserve Vanilla's Shore modifications.
                 * Only replace cells which are still represented
                 * by their original biome after the Shore layer.
                 */
                if (original[index] != sourceBiome) {
                    continue;
                }

                /*
                 * ALWAYS evaluate the complete connected region.
                 *
                 * Even at 100% replacement chance, forbidden
                 * neighboring biomes must prevent replacement.
                 */
                boolean replace =
                    shouldReplaceRegion(worldX, worldZ, sourceGrid);

                if (replace) {
                    result[index] = replacementBiomeIds[mappingIndex];
                }
            }
        }

        return result;
    }

    /**
     * Finds the corresponding replacement index for a source biome.
     */
    private int getSourceIndex(int biomeId) {
        for (int i = 0; i < sourceBiomeIds.length; i++) {
            if (sourceBiomeIds[i] == biomeId) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Returns the replacement decision for the entire connected
     * biome family region containing the supplied coordinates.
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

        boolean regionTooLarge = false;

        /*
         * Flood fill across all source biome IDs.
         *
         * Savanna and Savanna Plateau therefore belong
         * to the same connected region.
         *
         * A region does not need to contain both variants.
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

                if (getSourceIndex(neighborBiome) < 0) {
                    continue;
                }

                long neighborKey = pack(neighborX, neighborZ);

                if (region.add(neighborKey)) {

                    if (region.size() > MAX_REGION_CELLS) {
                        regionTooLarge = true;
                        break;
                    }

                    pending.add(neighborKey);

                    // Deterministic anchor: smallest X, then smallest Z.
                    if (neighborX < anchorX
                        || (neighborX == anchorX && neighborZ < anchorZ)) {

                        anchorX = neighborX;
                        anchorZ = neighborZ;
                    }
                }
            }

            if (regionTooLarge) {
                break;
            }
        }

        boolean replace = false;

        /*
         * First check whether the entire region is eligible.
         *
         * Only after passing the forbidden biome check
         * may the replacement chance be evaluated.
         */
        if (!regionTooLarge
            && !touchesForbiddenBiome(region, sourceGrid)) {

            if (chancePercent >= 100) {
                replace = true;
            } else {
                initChunkSeed(anchorX, anchorZ);
                replace = nextInt(100) < chancePercent;
            }
        }

        // The entire discovered family region receives one decision.
        cacheRegion(region, replace);

        return replace;
    }

    /**
     * Checks whether any cell of the connected region touches
     * a forbidden biome in one of the eight surrounding directions.
     * A single forbidden contact excludes the entire region.
     */
    private boolean touchesForbiddenBiome(
        Set<Long> region,
        BiomeGrid sourceGrid
    ) {
        if (forbiddenBiomeIds.isEmpty()) {
            return false;
        }

        for (Long key : region) {

            int x = unpackX(key);
            int z = unpackZ(key);

            for (int[] offset : ADJACENT_NEIGHBORS) {

                int neighborX = x + offset[0];
                int neighborZ = z + offset[1];

                int neighborBiome = sourceGrid.getBiome(
                    neighborX,
                    neighborZ
                );

                if (forbiddenBiomeIds.contains(neighborBiome)) {
                    return true;
                }
            }
        }

        return false;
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
     * Cached access to the original biome layer.
     * GenLayer uses IntCache, so retrieved tiles must be copied.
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
