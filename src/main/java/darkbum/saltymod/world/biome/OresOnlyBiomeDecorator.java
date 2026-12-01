package darkbum.saltymod.world.biome;

import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;

/**
 * Vanilla biome decorator that only generates ores (dirt, gravel, coal, iron, gold, redstone, diamond, lapis).
 * Everything else the vanilla decorator does is skipped: sand/gravel/clay patches, trees, flowers, grass, mushrooms,
 * reeds, pumpkins, cacti and water/lava springs.
 */
public class OresOnlyBiomeDecorator extends BiomeDecorator {

    @Override
    protected void genDecorations(BiomeGenBase biome) {
        // Keep firing the Forge decoration events so other mods that listen to them still work
        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Pre(currentWorld, randomGenerator, chunk_X, chunk_Z));
        generateOres();
        MinecraftForge.EVENT_BUS.post(new DecorateBiomeEvent.Post(currentWorld, randomGenerator, chunk_X, chunk_Z));
    }
}
