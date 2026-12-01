package darkbum.saltymod.world.worldgen;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Brickmaker camps aren't built during decoration: every block is decorated by several overlapping chunks, and the
 * ones that decorate afterwards would grow grass, flowers and trees back into the cleared camp. Instead the
 * decorator only schedules a camp here, and it is built once all chunks around it have been decorated.
 * Camps that are still waiting when the game is closed are lost.
 */
public class DeferredCampGenerator {

    private static final int MAX_PENDING = 64;
    private static final int CHECK_INTERVAL_TICKS = 20;

    @Desugar
    private record PendingCamp(int dimension, int x, int z, long seed) {}

    private static final List<PendingCamp> PENDING = new ArrayList<>();
    private static final WorldGenBrickmakerCamp GENERATOR = new WorldGenBrickmakerCamp();

    /** x/z are the position a decorator would have passed to WorldGenBrickmakerCamp.generate. */
    public static void schedule(World world, int x, int z, long seed) {
        if (world.isRemote) return;

        synchronized (PENDING) {
            if (PENDING.size() >= MAX_PENDING) PENDING.remove(0);
            PENDING.add(new PendingCamp(world.provider.dimensionId, x, z, seed));
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote) return;
        if (world.getTotalWorldTime() % CHECK_INTERVAL_TICKS != 0) return;

        synchronized (PENDING) {
            Iterator<PendingCamp> iterator = PENDING.iterator();
            while (iterator.hasNext()) {
                PendingCamp camp = iterator.next();
                if (camp.dimension != world.provider.dimensionId) continue;
                if (!isSurroundingPopulated(world, camp)) continue;

                iterator.remove();
                GENERATOR.generate(world, new Random(camp.seed), camp.x, 0, camp.z);
            }
        }
    }

    /** True once the chunk the camp belongs to and all its neighbors have been decorated. */
    private static boolean isSurroundingPopulated(World world, PendingCamp camp) {
        IChunkProvider provider = world.getChunkProvider();
        int chunkX = (camp.x - 8) >> 4;
        int chunkZ = (camp.z - 8) >> 4;

        for (int cx = chunkX - 1; cx <= chunkX + 1; cx++) {
            for (int cz = chunkZ - 1; cz <= chunkZ + 1; cz++) {
                if (!provider.chunkExists(cx, cz) || !world.getChunkFromChunkCoords(cx, cz).isTerrainPopulated) {
                    return false;
                }
            }
        }
        return true;
    }
}
