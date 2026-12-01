package darkbum.saltymod.util;

import java.util.Random;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

import darkbum.saltymod.util.StructureUtils.Rotation;

/**
 * Places blocks in the local coordinate system of a structure: dx/dz are relative to the structure's origin and
 * turned by its rotation, dy is relative to the origin's height. Nothing outside the allowed area is ever read or
 * written, so a structure can't force neighboring chunks to generate.
 */
public final class StructureBuilder {

   /**
    * Area of the world (block coordinates, inclusive) a builder may touch.
    */
    @Desugar
    public record Bounds(int minX, int maxX, int minZ, int maxZ) {
        public boolean contains(int x, int z) {
                return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
            }
    }

    /** Offset from the foot of a bed to its head, indexed by the bed's direction (0 = +z, 1 = -x, 2 = -z, 3 = +x). */
    private static final int[][] BED_HEAD_OFFSET = { { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };

    private final World world;
    private final Random random;
    private final Bounds bounds;
    private final int originX;
    private final int originY;
    private final int originZ;
    private final Rotation rotation;

    public StructureBuilder(World world, Random random, Bounds bounds, int originX, int originY, int originZ,
                            Rotation rotation) {
        this.world = world;
        this.random = random;
        this.bounds = bounds;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.rotation = rotation;
    }

    /** A builder for a part of this structure, positioned and turned relative to it. */
    public StructureBuilder child(int dx, int dz, Rotation relativeRotation) {
        return new StructureBuilder(world, random, bounds, worldX(dx, dz), originY, worldZ(dx, dz),
            StructureUtils.rotateRelative(relativeRotation, rotation));
    }

    public Random random() {
        return random;
    }

    public int worldX(int dx, int dz) {
        return originX + StructureUtils.rotatePosition(dx, dz, rotation)[0];
    }

    public int worldZ(int dx, int dz) {
        return originZ + StructureUtils.rotatePosition(dx, dz, rotation)[1];
    }

    // ------------------------------------------------------------------
    // Reading
    // ------------------------------------------------------------------

    /** True for air and for everything outside the allowed area. */
    public boolean isAir(int dx, int dy, int dz) {
        int x = worldX(dx, dz);
        int z = worldZ(dx, dz);
        return !bounds.contains(x, z) || world.isAirBlock(x, originY + dy, z);
    }

    // ------------------------------------------------------------------
    // Writing
    // ------------------------------------------------------------------

    public boolean set(int dx, int dy, int dz, Block block, int meta) {
        int x = worldX(dx, dz);
        int y = originY + dy;
        int z = worldZ(dx, dz);
        if (!bounds.contains(x, z) || y < 0 || y > 255) return false;
        return world.setBlock(x, y, z, block, meta, 2);
    }

    /**
     * Only places the block if the position is empty, existing blocks are never overwritten.
     */
    public void setIfAir(int dx, int dy, int dz, Block block, int meta) {
        if (isAir(dx, dy, dz)) {
            set(dx, dy, dz, block, meta);
        }
    }

    /** Places the block with the given chance, but only on top of something solid. A random meta is picked from metas. */
    public void setWithChance(int dx, int dy, int dz, Block block, float chance, int... metas) {
        if (!isAir(dx, dy - 1, dz) && random.nextFloat() < chance) {
            set(dx, dy, dz, block, metas[random.nextInt(metas.length)]);
        }
    }

    /** A straight (or diagonal) line of blocks, both ends included. */
    public void fillRow(int startX, int dy, int startZ, int endX, int endZ, Block block, int meta) {
        int stepX = Integer.compare(endX, startX);
        int stepZ = Integer.compare(endZ, startZ);

        int x = startX;
        int z = startZ;
        while (true) {
            set(x, dy, z, block, meta);

            if (x == endX && z == endZ) break;
            if (x != endX) x += stepX;
            if (z != endZ) z += stepZ;
        }
    }

    /** A rectangle of blocks on one level, both corners included. */
    public void fillArea(int startX, int dy, int startZ, int endX, int endZ, Block block, int meta) {
        for (int x = Math.min(startX, endX); x <= Math.max(startX, endX); x++) {
            for (int z = Math.min(startZ, endZ); z <= Math.max(startZ, endZ); z++) {
                set(x, dy, z, block, meta);
            }
        }
    }

    /** Like fillRow, but the log's axis (meta bits 4 and 8) turns with the structure. */
    public void fillLogRow(int startX, int dy, int startZ, int endX, int endZ, Block log, int meta) {
        fillRow(startX, dy, startZ, endX, endZ, log, StructureUtils.rotateLogMeta(meta, rotation));
    }

    /**
     * Places a whole bed: the foot at the given position and the head one block further in the given direction
     * (0 = +z, 1 = -x, 2 = -z, 3 = +x, in the structure's own orientation).
     */
    public void placeBed(int dx, int dy, int dz, int direction) {
        int dir = direction & 3;
        int[] head = BED_HEAD_OFFSET[dir];
        set(dx, dy, dz, Blocks.bed, StructureUtils.rotateBedMeta(dir, rotation));
        set(dx + head[0], dy, dz + head[1], Blocks.bed, StructureUtils.rotateBedMeta(dir | 8, rotation));
    }

    /** Facing in the structure's own orientation: 2 = north, 3 = south, 4 = west, 5 = east. */
    public void placeChest(int dx, int dy, int dz, int facing, String lootCategory) {
        int meta = StructureUtils.rotateChestMeta(facing, rotation);
        if (!set(dx, dy, dz, Blocks.chest, meta)) return;

        int x = worldX(dx, dz);
        int y = originY + dy;
        int z = worldZ(dx, dz);

        // BlockChest.onBlockAdded turns a new chest to face away from nearby solid blocks and overwrites the meta
        // that was just set, so the facing has to be applied once more afterwards
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof IInventory) {
            ChestGenHooks info = ChestGenHooks.getInfo(lootCategory);
            WeightedRandomChestContent.generateChestContents(random, info.getItems(random), (IInventory) tileEntity,
                info.getCount(random));
        }
    }

    /** Fence gate direction in the structure's own orientation: 0 = south, 1 = west, 2 = north, 3 = east. */
    public void placeGate(int dx, int dy, int dz, int direction) {
        set(dx, dy, dz, Blocks.fence_gate, StructureUtils.rotateGateMeta(direction, rotation));
    }
}
