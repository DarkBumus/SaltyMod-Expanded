package darkbum.saltymod.world.biome;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import darkbum.saltymod.entity.EntityHornedSheep;
import darkbum.saltymod.init.ModBlocks;

import static darkbum.saltymod.common.config.ModConfigurationWorldGeneration.*;

public class BiomeGenSaltMarsh extends BiomeGenBase {

    private static final int WATER_COLOR = 0xE0FFAE;
    private static final int PLANT_COLOR_DARK = 0x609D2F;
    private static final int PLANT_COLOR_LIGHT = 0x889F33;
    private static final double PLANT_NOISE_SCALE = 0.0225D;
    private static final double PLANT_NOISE_THRESHOLD = -0.01D;

    /** Terrain noise above this gets salt grass over salt dirt, lower (wetter) ground gets ordinary grass and dirt. */
    private static final double SALT_TERRAIN_NOISE_THRESHOLD = -1.5D;
    /** Keeps the top layer depth computed in genBiomeTerrain from dropping to 0 on very low noise values. */
    private static final double MIN_TERRAIN_NOISE = -5.99D;

    // ---- Terrain flattening ----

    /** Y of the top solid block the terrain is squashed towards (vanilla water fills everything below 63). */
    private static final int BASE_LEVEL = 62;
    /** How far the surface may rise above / sink below BASE_LEVEL in the middle of the biome. */
    private static final int MAX_HEIGHT_ABOVE_BASE = 1;
    private static final int MAX_DEPTH_BELOW_BASE = 2;
    /** Larger values keep more of the original relief before it gets squashed into the limits above. */
    private static final double FLATTEN_SOFTNESS = 3.0D;
    /** Biome samples taken within this distance (every BORDER_STEP blocks) decide how close a column is to the border. */
    private static final int BORDER_RADIUS = 8;
    private static final int BORDER_STEP = 4;

    private final SaltMarshDecorator decorator = new SaltMarshDecorator();

    public BiomeGenSaltMarsh(int id) {
        super(id);
        setBiomeName("Salt Marsh");

        setHeight(new BiomeGenBase.Height(-0.175F, 0.0F));
        setTemperatureRainfall(0.9F, 0.9F);
        waterColorMultiplier = WATER_COLOR;

        // Vanilla decoration is reduced to ores only, everything else comes from SaltMarshDecorator
        this.theBiomeDecorator = new OresOnlyBiomeDecorator();

        flowers.clear();
        addFlower(Blocks.red_flower, 2, 10);
        addFlower(Blocks.tallgrass, 0, 2);
        addFlower(ModBlocks.saltworts, 0, 5);

        spawnableCreatureList.clear();
        spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntitySheep.class, 8, 2, 4));
        spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityHornedSheep.class, 8, 2, 4));

        BiomeDictionary.registerBiomeType(this, BiomeDictionary.Type.SWAMP, BiomeDictionary.Type.WET, BiomeDictionary.Type.BEACH);
        if (!keepSeedParity) {
            BiomeManager.addSpawnBiome(this);
            BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(this, saltMarshBiomeWeight));
        }
    }

    @Override
    public void genTerrainBlocks(World world, Random random, Block[] blocks, byte[] metadata, int x, int z, double noise) {
        flattenColumn(world, blocks, x, z);

        if (noise > SALT_TERRAIN_NOISE_THRESHOLD) {
            topBlock = ModBlocks.salt_grass;
            fillerBlock = ModBlocks.salt_dirt_lite;
        } else {
            topBlock = Blocks.grass;
            fillerBlock = Blocks.dirt;
        }

        genBiomeTerrain(world, random, blocks, metadata, x, z, Math.max(noise, MIN_TERRAIN_NOISE));
    }

    // ------------------------------------------------------------------
    // Terrain flattening
    // ------------------------------------------------------------------

    /**
     * Squashes the surface of one finished (stone and water only) terrain column towards BASE_LEVEL, by cutting off
     * the top of high columns and filling up low ones. The squash is a smooth curve, so neighboring columns stay
     * consistent, and it fades out towards the border of the biome so there are no cliffs against other biomes.
     */
    private void flattenColumn(World world, Block[] blocks, int x, int z) {
        int height = blocks.length / 256;
        int base = ((z & 15) * 16 + (x & 15)) * height;

        int surface = findSurface(blocks, base, height);
        if (surface < 0) return;

        // Vanilla calls genTerrainBlocks with (chunkX * 16 + localZ, chunkZ * 16 + localX), so x and z can't be used as
        // world coordinates directly. Put the real position back together from the chunk part of one parameter and
        // the local part of the other.
        int worldX = (x & ~15) | (z & 15);
        int worldZ = (z & ~15) | (x & 15);

        double weight = getInteriorWeight(world, worldX, worldZ);
        if (weight <= 0.0D) return;

        int offset = surface - BASE_LEVEL;
        double squashed = offset >= 0 ? MAX_HEIGHT_ABOVE_BASE * Math.tanh(offset / FLATTEN_SOFTNESS)
            : -MAX_DEPTH_BELOW_BASE * Math.tanh(-offset / FLATTEN_SOFTNESS);
        double target = BASE_LEVEL + squashed;
        int newSurface = (int) Math.round(surface + weight * (target - surface));

        if (newSurface < surface) {
            // Cut the top off: water below sea level, air above
            for (int y = newSurface + 1; y <= surface; y++) {
                blocks[base + y] = y < BASE_LEVEL ? Blocks.water : null;
            }
        } else if (newSurface > surface) {
            for (int y = surface + 1; y <= newSurface; y++) {
                blocks[base + y] = Blocks.stone;
            }
        }
    }

    /** Y of the highest solid block in the column (everything that isn't air or water), or -1. */
    private static int findSurface(Block[] blocks, int base, int height) {
        for (int y = height - 1; y >= 0; y--) {
            Block block = blocks[base + y];
            if (block != null && block != Blocks.air && block != Blocks.water) return y;
        }
        return -1;
    }

    /**
     * 0 at (and just inside) the border of the biome, rising smoothly to 1 once the surrounding area is entirely
     * Salt Marsh. Based on a few biome samples around the column.
     */
    private double getInteriorWeight(World world, int x, int z) {
        WorldChunkManager manager = world.getWorldChunkManager();
        int marsh = 0;
        int samples = 0;

        for (int dx = -BORDER_RADIUS; dx <= BORDER_RADIUS; dx += BORDER_STEP) {
            for (int dz = -BORDER_RADIUS; dz <= BORDER_RADIUS; dz += BORDER_STEP) {
                samples++;
                if (manager.getBiomeGenAt(x + dx, z + dz) == this) marsh++;
            }
        }

        double fraction = (double) marsh / samples;
        double t = Math.max(0.0D, Math.min(1.0D, (fraction - 0.6D) / 0.4D));
        return t * t * (3.0D - 2.0D * t); // smoothstep
    }

    // ------------------------------------------------------------------
    // Client colors and decoration
    // ------------------------------------------------------------------

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeGrassColor(int x, int y, int z) {
        return getPlantColor(x, z);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getBiomeFoliageColor(int x, int y, int z) {
        return getPlantColor(x, z);
    }

    @SideOnly(Side.CLIENT)
    private int getPlantColor(int x, int z) {
        double noise = plantNoise.func_151601_a(x * PLANT_NOISE_SCALE, z * PLANT_NOISE_SCALE);
        return noise < PLANT_NOISE_THRESHOLD ? PLANT_COLOR_DARK : PLANT_COLOR_LIGHT;
    }

    @Override
    public void decorate(World world, Random rand, int x, int z) {
        // Vanilla ores only (see OresOnlyBiomeDecorator), then the Salt Marsh features
        theBiomeDecorator.decorateChunk(world, rand, this, x, z);
        decorator.decorate(world, rand, x, z);
    }
}
