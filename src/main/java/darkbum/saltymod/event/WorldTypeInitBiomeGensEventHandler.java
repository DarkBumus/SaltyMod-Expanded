package darkbum.saltymod.event;

import java.lang.reflect.Field;
import java.util.Arrays;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import darkbum.saltymod.world.biome.GenLayerSaltMarshReplacement;
import darkbum.saltymod.world.biome.GenLayerConnectedBiomeFamilyReplacement;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMutated;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerRiverMix;
import net.minecraft.world.gen.layer.GenLayerShore;

import net.minecraftforge.event.terraingen.WorldTypeEvent;

import static darkbum.saltymod.common.config.ModConfigurationWorldGeneration.*;
import static darkbum.saltymod.init.ModBiomes.*;

/**
 * Inserts custom biome replacement layers into Vanilla's
 * biome generation chain directly after GenLayerShore.
 * Salt Marsh:
 * - Replaces connected regions of Swampland and Swampland M.
 * - Requires ocean adjacency.
 * Wet Savanna family:
 * - Replaces connected regions of Savanna and Savanna Plateau.
 * - Both variants share one replacement decision.
 * - Preserves the original biome variant of every cell.
 * - Excludes entire regions touching Mutated Savanna variants.
 *
 * @author DarkBum
 */
public class WorldTypeInitBiomeGensEventHandler {

    private static final long SALT_MARSH_LAYER_SEED =
        0x53414C544D415253L;

    private static final long WET_SAVANNA_LAYER_SEED =
        0x574554534156414EL;

    /**
     * Reflection access to GenLayer.parent.
     */
    private static final Field PARENT_FIELD = findParentField();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {

        /*
         * Salt Marsh uses its weighted biome registration
         * when seed parity is disabled.
         *
         * Wet Savanna replaces the original Vanilla Savanna
         * family according to one shared region decision.
         */
        boolean replaceSaltMarsh =
            keepSeedParity
                && saltMarsh != null
                && saltMarshReplacementChance > 0;

        /*
         * Both Wet Savanna variants are required.
         * Otherwise the entire family replacement is skipped.
         */
        boolean wetSavannaFamilyEnabled =
            wetSavanna != null
                && wetSavannaPlateau != null;

        /*
         * Temporary test setting.
         *
         * Production setting:
         */
        int wetSavannaChance = keepSeedParity ? wetSavannaReplacementChance : 100;

        boolean replaceWetSavannaFamily =
            wetSavannaFamilyEnabled
                && wetSavannaChance > 0;

        if (!replaceSaltMarsh && !replaceWetSavannaFamily) {
            return;
        }

        GenLayer[] layers = event.newBiomeGens;

        if (layers == null
            || layers.length < 2
            || layers[0] == null
            || layers[1] == null
            || !(layers[0] instanceof GenLayerRiverMix riverMix)) {

            System.err.println(
                "[SaltyMod] Could not locate Vanilla's GenLayerRiverMix. "
                    + "Biome replacement skipped."
            );

            return;
        }

        try {

            GenLayer biomeChain = findBiomeChain(riverMix);

            if (biomeChain == null) {

                System.err.println(
                    "[SaltyMod] Could not locate the biome generation chain. "
                        + "Biome replacement skipped."
                );

                return;
            }

            /*
             * ------------------------------------------------
             * Salt Marsh
             * ------------------------------------------------
             */

            if (replaceSaltMarsh) {

                int swampId = BiomeGenBase.swampland.biomeID;
                int mutatedSwampId = swampId + 128;

                BiomeGenBase mutatedSwamp =
                    BiomeGenBase.getBiome(mutatedSwampId);

                int[] sourceBiomeIds;

                if (mutatedSwamp != null
                    && mutatedSwamp.biomeID == mutatedSwampId) {

                    sourceBiomeIds = new int[] {
                        swampId,
                        mutatedSwampId
                    };

                } else {

                    sourceBiomeIds = new int[] {
                        swampId
                    };
                }

                boolean inserted = insertSaltMarshAfterShore(
                    biomeChain,
                    sourceBiomeIds,
                    saltMarsh.biomeID,
                    saltMarshReplacementChance
                );

                if (!inserted) {
                    System.err.println(
                        "[SaltyMod] Could not insert Salt Marsh replacement layer."
                    );
                }
            }

            /*
             * ------------------------------------------------
             * Wet Savanna family
             * ------------------------------------------------
             *
             * Savanna and Savanna Plateau share one connected
             * region decision.
             *
             * Their original biome variants are preserved:
             *
             * Savanna         -> Wet Savanna
             * Savanna Plateau -> Wet Savanna Plateau
             *
             * A region does not need to contain both variants.
             *
             * However, the entire region is excluded if any
             * cell touches Mutated Savanna or Mutated
             * Savanna Plateau, including diagonal neighbors.
             */

            if (replaceWetSavannaFamily) {

                int[] sourceBiomeIds = {
                    BiomeGenBase.savanna.biomeID,
                    BiomeGenBase.savannaPlateau.biomeID
                };

                int[] replacementBiomeIds = {
                    wetSavanna.biomeID,
                    wetSavannaPlateau.biomeID
                };

                /*
                 * Mutated Savanna variants are forbidden neighbors.
                 */
                int[] forbiddenBiomeIds =
                    getMutatedSavannaBiomeIds();

                boolean inserted = insertBiomeFamilyAfterShore(
                    biomeChain,
                    sourceBiomeIds,
                    replacementBiomeIds,
                    forbiddenBiomeIds,
                    wetSavannaChance
                );

                if (!inserted) {
                    System.err.println(
                        "[SaltyMod] Could not insert Wet Savanna family replacement layer."
                    );
                }
            }

            /*
             * Initialize the modified generation chain using
             * the original world seed.
             */
            layers[0].initWorldGenSeed(event.seed);
            layers[1].initWorldGenSeed(event.seed);

            event.newBiomeGens = layers;

        } catch (IllegalAccessException e) {

            throw new RuntimeException(
                "Failed to insert SaltyMod biome replacement layers.",
                e
            );
        }
    }

    /**
     * Retrieves the existing Mutated variants of Vanilla Savanna
     * and Savanna Plateau.
     * Vanilla creates mutated biomes using the original biome ID + 128.
     * Only registered BiomeGenMutated instances are accepted.
     */
    private static int[] getMutatedSavannaBiomeIds() {

        BiomeGenBase[] sourceBiomes = {
            BiomeGenBase.savanna,
            BiomeGenBase.savannaPlateau
        };

        int[] mutatedBiomeIds = new int[sourceBiomes.length];
        int count = 0;

        for (BiomeGenBase sourceBiome : sourceBiomes) {

            if (sourceBiome == null) {
                continue;
            }

            int mutatedId = sourceBiome.biomeID + 128;

            BiomeGenBase mutatedBiome =
                BiomeGenBase.getBiome(mutatedId);

            if (mutatedBiome != null
                && mutatedBiome.biomeID == mutatedId
                && mutatedBiome instanceof BiomeGenMutated) {

                mutatedBiomeIds[count++] = mutatedId;
            }
        }

        return Arrays.copyOf(mutatedBiomeIds, count);
    }

    /**
     * Finds the GenLayer field of GenLayerRiverMix containing
     * the original biome generation chain.
     */
    private static GenLayer findBiomeChain(GenLayerRiverMix riverMix)
        throws IllegalAccessException {

        Class<?> type = riverMix.getClass();

        while (type != null && type != GenLayer.class) {

            for (Field field : type.getDeclaredFields()) {

                if (!GenLayer.class.isAssignableFrom(field.getType())) {
                    continue;
                }

                field.setAccessible(true);

                Object value = field.get(riverMix);

                if (value instanceof GenLayer
                    && containsShore((GenLayer) value)) {

                    return (GenLayer) value;
                }
            }

            type = type.getSuperclass();
        }

        return null;
    }

    /**
     * Checks whether a layer's parent chain contains GenLayerShore.
     */
    private static boolean containsShore(GenLayer layer)
        throws IllegalAccessException {

        int depth = 0;

        while (layer != null && depth++ < 512) {

            if (layer instanceof GenLayerShore) {
                return true;
            }

            layer = getParent(layer);
        }

        return false;
    }

    /**
     * Inserts the Salt Marsh replacement layer immediately
     * after the Vanilla Shore layer.
     */
    private static boolean insertSaltMarshAfterShore(
        GenLayer biomeChain,
        int[] sourceBiomeIds,
        int replacementBiomeId,
        int chance
    ) throws IllegalAccessException {

        GenLayer child = biomeChain;
        int depth = 0;

        while (child != null && depth++ < 512) {

            GenLayer parent = getParent(child);

            if (parent == null) {
                return false;
            }

            if (parent instanceof GenLayerShore) {

                GenLayer preShoreLayer = getParent(parent);

                if (preShoreLayer == null) {
                    return false;
                }

                GenLayer replacement =
                    new GenLayerSaltMarshReplacement(
                        SALT_MARSH_LAYER_SEED,
                        parent,
                        preShoreLayer,
                        sourceBiomeIds,
                        replacementBiomeId,
                        chance
                    );

                PARENT_FIELD.set(child, replacement);

                return true;
            }

            child = parent;
        }

        return false;
    }

    /**
     * Inserts a connected biome family replacement layer
     * immediately after the Vanilla Shore layer.
     * Forbidden biome IDs are passed to the replacement layer
     * to prevent replacement of regions touching Mutated Savannas.
     */
    private static boolean insertBiomeFamilyAfterShore(
        GenLayer biomeChain,
        int[] sourceBiomeIds,
        int[] replacementBiomeIds,
        int[] forbiddenBiomeIds,
        int chance
    ) throws IllegalAccessException {

        GenLayer child = biomeChain;
        int depth = 0;

        while (child != null && depth++ < 512) {

            GenLayer parent = getParent(child);

            if (parent == null) {
                return false;
            }

            if (parent instanceof GenLayerShore) {

                GenLayer preShoreLayer = getParent(parent);

                if (preShoreLayer == null) {
                    return false;
                }

                GenLayer replacement =
                    new GenLayerConnectedBiomeFamilyReplacement(
                        WET_SAVANNA_LAYER_SEED,
                        parent,
                        preShoreLayer,
                        sourceBiomeIds,
                        replacementBiomeIds,
                        forbiddenBiomeIds,
                        chance
                    );

                PARENT_FIELD.set(child, replacement);

                return true;
            }

            child = parent;
        }

        return false;
    }

    /**
     * Retrieves the parent of a GenLayer.
     */
    private static GenLayer getParent(GenLayer layer)
        throws IllegalAccessException {

        return (GenLayer) PARENT_FIELD.get(layer);
    }

    /**
     * Finds GenLayer.parent without relying on its obfuscated name.
     */
    private static Field findParentField() {

        for (Field field : GenLayer.class.getDeclaredFields()) {

            if (field.getType() == GenLayer.class) {

                field.setAccessible(true);

                return field;
            }
        }

        throw new ExceptionInInitializerError(
            "Could not locate GenLayer.parent."
        );
    }
}
