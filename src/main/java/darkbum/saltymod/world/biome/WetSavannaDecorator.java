package darkbum.saltymod.world.biome;

import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenDoublePlant;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenShrub;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenerator;

import darkbum.saltymod.world.generator.SavannaLakeGenerator;

public class WetSavannaDecorator {

    // ---- Lakes: 1 in N decorated chunks tries to generate one ----
    private static final int LAKE_CHANCE = 20;
    private static final int PLATEAU_LAKE_CHANCE = 2;

    // ---- Vegetation: generation passes per decorated chunk ----
    // Vanilla rolls a random Y for every pass, so roughly half of its passes land underground and do nothing.
    // Every pass here starts at the surface, so the numbers are about half of vanilla's (20 grass, 7 double grass).
    private static final int SAVANNA_TREES = 4; // vanilla savanna: 1
    private static final int PLATEAU_SAVANNA_TREES = 1;
    private static final int PLATEAU_JUNGLE_SHRUBS = 2;
    private static final int TALL_GRASS = 10;
    private static final int PLATEAU_TALL_GRASS = 3;
    private static final int DOUBLE_TALL_GRASS = 3; // none on plateaus
    private static final int BLUE_ORCHIDS = 1;

    private final WorldGenSavannaTree worldGenSavannaTree = new WorldGenSavannaTree(false);
    private final WorldGenShrub worldGenJungleShrub = new WorldGenShrub(3, 0);
    private final WorldGenTallGrass worldGenTallGrass = new WorldGenTallGrass(Blocks.tallgrass, 1);
    private final WorldGenDoublePlant worldGenDoubleTallGrass = new WorldGenDoublePlant();
    private final WorldGenFlowers worldGenBlueOrchid = new WorldGenFlowers(Blocks.red_flower);
    private final SavannaLakeGenerator worldGenSavannaLake = new SavannaLakeGenerator();

    public WetSavannaDecorator() {
        worldGenDoubleTallGrass.func_150548_a(2); // double plant metadata 2 = double tall grass
        worldGenBlueOrchid.func_150550_a(Blocks.red_flower, 1); // red_flower (ID 38) metadata 1 = blue orchid
    }

    protected final int offsetXZ(Random rand) {
        return rand.nextInt(16) + 8;
    }

    public final void decorate(World world, Random rand, int x, int z, boolean plateau) {
        generatePasses(world, rand, x, z, plateau ? PLATEAU_SAVANNA_TREES : SAVANNA_TREES, worldGenSavannaTree);
        generatePasses(world, rand, x, z, plateau ? PLATEAU_JUNGLE_SHRUBS : 0, worldGenJungleShrub);
        generatePasses(world, rand, x, z, BLUE_ORCHIDS, worldGenBlueOrchid);
        generatePasses(world, rand, x, z, plateau ? PLATEAU_TALL_GRASS : TALL_GRASS, worldGenTallGrass);
        generatePasses(world, rand, x, z, plateau ? 0 : DOUBLE_TALL_GRASS, worldGenDoubleTallGrass);

        generateLake(world, rand, x, z);
    }

    /** Runs the generator the given number of times at random surface positions inside the decorated area. */
    private void generatePasses(World world, Random rand, int x, int z, int passes, WorldGenerator generator) {
        for (int pass = 0; pass < passes; ++pass) {
            int passX = x + offsetXZ(rand);
            int passZ = z + offsetXZ(rand);
            generator.generate(world, rand, passX, world.getHeightValue(passX, passZ), passZ);
        }
    }

    private void generateLake(World world, Random rand, int x, int z) {
        int passX = x + offsetXZ(rand);
        int passZ = z + offsetXZ(rand);

        // The biome in the middle of the decorated area triggers this, so keep lakes out of neighboring biomes
        BiomeGenBase biome = world.getBiomeGenForCoords(passX, passZ);
        if (!(biome instanceof BiomeGenWetSavanna)) return;

        int chance = ((BiomeGenWetSavanna) biome).isWetPlateau() ? PLATEAU_LAKE_CHANCE : LAKE_CHANCE;
        if (rand.nextInt(chance) == 0) {
            worldGenSavannaLake.generate(world, rand, passX, world.getTopSolidOrLiquidBlock(passX, passZ), passZ);
        }
    }
}
