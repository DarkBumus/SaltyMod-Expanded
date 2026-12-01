package darkbum.saltymod.init;

import darkbum.saltymod.world.biome.BiomeGenSaltMarsh;
import darkbum.saltymod.world.biome.BiomeGenWetSavanna;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeManager;

import static darkbum.saltymod.common.config.ModConfigurationBlocks.*;
import static darkbum.saltymod.common.config.ModConfigurationItems.*;
import static darkbum.saltymod.common.config.ModConfigurationWorldGeneration.*;

/**
 * Biome class.
 *
 * @author DarkBum
 * @since 1.9.f
 */
public class ModBiomes {

    public static BiomeGenBase saltMarsh;

    public static BiomeGenWetSavanna wetSavanna;
    public static BiomeGenWetSavanna wetSavannaPlateau;

    /**
     * Initializes all biomes.
     */
    public static void init() {
        if (enableSaltDirt && enableMineralMud && enableSaltMarsh && saltMarshBiomeID != -1) {
            saltMarsh = new BiomeGenSaltMarsh(saltMarshBiomeID);
            saltMarsh.setBiomeName("Salt Marsh");
        }
        if (enableWetSavanna) {
            if (wetSavannaBiomeID != -1) {
                wetSavanna = new BiomeGenWetSavanna(wetSavannaBiomeID, false);
                wetSavanna.setBiomeName("Wet Savanna");
            }
            if (wetSavannaPlateauBiomeID != -1) {
                wetSavannaPlateau = new BiomeGenWetSavanna(wetSavannaPlateauBiomeID, true);
                wetSavannaPlateau.setBiomeName("Wet Savanna Plateau");
            }
        }
    }
}
