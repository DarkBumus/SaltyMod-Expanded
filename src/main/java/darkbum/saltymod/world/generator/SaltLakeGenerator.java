//package darkbum.saltymod.world.generator;
//
//import java.util.Random;
//
//import net.minecraft.block.BlockDirt;
//import net.minecraft.block.BlockGrass;
//import net.minecraft.block.material.Material;
//import net.minecraft.init.Blocks;
//import net.minecraft.world.World;
//import net.minecraft.world.biome.BiomeGenBase;
//import net.minecraft.world.chunk.IChunkProvider;
//
//import cpw.mods.fml.common.IWorldGenerator;
//import darkbum.saltymod.common.config.ModConfigurationWorldGeneration;
//import darkbum.saltymod.init.ModBlocks;
//
//public class SaltLakeGenerator implements IWorldGenerator {
//
//    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
//        IChunkProvider chunkProvider) {
//        if (world.provider.dimensionId == 0) {
//            generateOverworld(world, random, chunkX * 16, chunkZ * 16);
//        }
//    }
//
//    public void generateOverworld(World world, Random random, int chunkX, int chunkZ) {
//        if (!world.isRemote) {
//            int lakeRadius = ModConfigurationWorldGeneration.saltLakeRadius;
//            int startX = chunkX + random.nextInt(16);
//            int startZ = chunkZ + random.nextInt(16);
//            if (random.nextInt(ModConfigurationWorldGeneration.saltLakeFrequency) == 0
//                && world.getBiomeGenForCoords(startX, startZ) != BiomeGenBase.swampland)
//
//                for (int lakeAttempt = 0; lakeAttempt < ModConfigurationWorldGeneration.saltLakeQuantity; lakeAttempt++) {
//
//                    for (int y = 60; y < 75; y++) {
//                        if ((world.getBlock(startX, y, startZ) instanceof BlockGrass
//                            || world.getBlock(startX, y, startZ) == Blocks.stone
//                            || world.getBlock(startX, y, startZ) == ModBlocks.salt_grass)
//                            && world.getBlock(startX - 2, y, startZ).getMaterial().isSolid()
//                            && world.getBlock(startX + 2, y, startZ).getMaterial().isSolid()
//                            && world.getBlock(startX, y, startZ - 2).getMaterial().isSolid()
//                            && world.getBlock(startX, y, startZ + 2).getMaterial().isSolid()
//                            && world.getBlock(startX, y - 3, startZ).getMaterial().isSolid()
//                            && world.getFullBlockLightValue(startX, y + 1, startZ) >= 13
//                            && world.getFullBlockLightValue(startX - 2, y + 1, startZ) >= 13
//                            && world.getFullBlockLightValue(startX + 2, y + 1, startZ) >= 13
//                            && world.getFullBlockLightValue(startX, y + 1, startZ - 2) >= 13
//                            && world.getFullBlockLightValue(startX, y + 1, startZ + 2) >= 13) {
//                            world.setBlockToAir(startX, y + 1, startZ);
//                            world.setBlockToAir(startX, y - 1, startZ);
//                            world.setBlock(startX, y - 2, startZ, ModBlocks.salt_lake);
//                            world.setBlock(startX, y - 3, startZ, ModBlocks.salt_ore);
//                            world.setBlock(startX, y - 4, startZ, ModBlocks.salt_ore);
//                            world.setBlock(startX, y - 5, startZ, Blocks.stone);
//                            world.setBlock(startX, y - 6, startZ, Blocks.stone);
//                            for (int i = 2; i <= lakeRadius; i++) {
//                                int j;
//                                for (j = startX - i; j <= startX + i; j++) {
//                                    for (int z = startZ - i; z <= startZ + i; z++) {
//                                        if (random.nextInt(2) == 0 && world.getBlock(j - 1, y, z).getMaterial().isSolid()
//                                            && world.getBlock(j + 1, y, z).getMaterial().isSolid()
//                                            && world.getBlock(j, y, z - 1).getMaterial().isSolid()
//                                            && world.getBlock(j, y, z + 1).getMaterial().isSolid()
//                                            && world.getBlock(j, y - 3, z).getMaterial().isSolid()
//                                            && world.getFullBlockLightValue(j, y + 1, z) >= 14
//                                            && (world.getBlock(j - 1, y - 2, z) == ModBlocks.salt_lake
//                                                || world.getBlock(j + 1, y - 2, z) == ModBlocks.salt_lake
//                                                || world.getBlock(j, y - 2, z - 1) == ModBlocks.salt_lake
//                                                || world.getBlock(j, y - 2, z + 1) == ModBlocks.salt_lake)) {
//                                            world.setBlockToAir(j, y + 1, z);
//                                            world.setBlockToAir(j, y - 1, z);
//                                            world.setBlock(j, y - 2, z, ModBlocks.salt_block);
//                                        }
//                                    }
//                                }
//                                for (j = startX - i; j <= startX + i; j++) {
//                                    for (int z = startZ - i; z <= startZ + i; z++) {
//                                        if (world.getBlock(j, y - 2, z) == ModBlocks.salt_block) {
//                                            world.setBlock(j, y - 2, z, ModBlocks.salt_lake);
//                                            world.setBlock(j, y - 5, z, Blocks.stone);
//                                            if (random.nextInt(2) == 0) {
//                                                world.setBlock(j, y - 3, z, ModBlocks.salt_ore);
//                                                world.setBlock(j, y - 6, z, Blocks.stone);
//                                                if (random.nextInt(5) == 0) {
//                                                    world.setBlock(j, y - 4, z, ModBlocks.salt_ore);
//                                                } else {
//                                                    world.setBlock(j, y - 4, z, Blocks.stone);
//                                                }
//                                            } else {
//                                                world.setBlock(j, y - 3, z, Blocks.stone);
//                                            }
//                                            if (world.getFullBlockLightValue(j, y + 1, z) <= 14
//                                                && random.nextInt(5) == 0) if (random.nextInt(4) == 0) {
//                                                    world.setBlock(j, y - 1, z, ModBlocks.salt_crystal, 1, 3);
//                                                } else {
//                                                    world.setBlock(j, y - 1, z, ModBlocks.salt_crystal, 2, 3);
//                                                }
//                                        }
//                                    }
//                                }
//                            }
//                            int x;
//                            for (x = startX - lakeRadius; x <= startX + lakeRadius; x++) {
//                                for (int z = startZ - lakeRadius; z <= startZ + lakeRadius; z++) {
//                                    if (world.getBlock(x, y - 2, z) == ModBlocks.salt_lake) {
//                                        world.setBlockToAir(x, y, z);
//                                    } else {
//                                        int horizontalAdjacentFlags = 0;
//                                        if (world.getBlock(x, y - 2, z - 1) == ModBlocks.salt_lake) horizontalAdjacentFlags++;
//                                        if (world.getBlock(x + 1, y - 2, z) == ModBlocks.salt_lake) horizontalAdjacentFlags += 2;
//                                        if (world.getBlock(x, y - 2, z + 1) == ModBlocks.salt_lake) horizontalAdjacentFlags += 4;
//                                        if (world.getBlock(x - 1, y - 2, z) == ModBlocks.salt_lake) horizontalAdjacentFlags += 8;
//                                        int diagonalAdjacentFlags = 0;
//                                        if (world.getBlock(x + 1, y - 2, z - 1) == ModBlocks.salt_lake) diagonalAdjacentFlags++;
//                                        if (world.getBlock(x + 1, y - 2, z + 1) == ModBlocks.salt_lake) diagonalAdjacentFlags += 2;
//                                        if (world.getBlock(x - 1, y - 2, z + 1) == ModBlocks.salt_lake) diagonalAdjacentFlags += 4;
//                                        if (world.getBlock(x - 1, y - 2, z - 1) == ModBlocks.salt_lake) diagonalAdjacentFlags += 8;
//                                        int j = getJ(horizontalAdjacentFlags, diagonalAdjacentFlags);
//                                        if (horizontalAdjacentFlags > 0) {
//                                            if (world.getBlock(x, y - 2, z) != ModBlocks.salt_dirt
//                                                && world.getBlock(x, y - 2, z) != ModBlocks.salt_dirt_lite
//                                                && world.getBlock(x, y - 2, z) != ModBlocks.salt_ore)
//                                                if (world.isAirBlock(x - 1, y - 2, z)
//                                                    || world.isAirBlock(x + 1, y - 2, z)
//                                                    || world.isAirBlock(x, y - 2, z - 1)
//                                                    || world.isAirBlock(x, y - 2, z + 1)) {
//                                                        world.setBlock(x, y - 2, z, Blocks.stone);
//                                                    } else {
//                                                        world.setBlock(x, y - 2, z, ModBlocks.salt_ore);
//                                                    }
//                                            if (random.nextInt(2) != 0) world.setBlock(x, y - 3, z, Blocks.stone);
//                                            if (world.getBlock(x, y - 1, z) == Blocks.stone
//                                                || world.getBlock(x, y - 1, z) == Blocks.coal_ore
//                                                || world.getBlock(x, y - 1, z) == Blocks.iron_ore
//                                                || (world.getBlock(x, y - 1, z) == ModBlocks.salt_ore
//                                                    && world.getBlockMetadata(x, y - 1, z) == 0))
//                                                world.setBlock(x, y - 1, z, ModBlocks.salt_ore, horizontalAdjacentFlags, 3);
//                                            if (world.getBlock(x, y - 1, z) instanceof BlockDirt
//                                                || world.getBlock(x, y - 1, z) == ModBlocks.mineral_mud)
//                                                world.setBlock(x, y - 1, z, ModBlocks.salt_dirt_lite, j, 3);
//                                            if (world.isAirBlock(x, y - 1, z)) {
//                                                int jld = 0;
//                                                if (world.getBlock(x, y - 3, z - 1) == ModBlocks.salt_lake
//                                                    || world.getBlock(x, y - 3, z - 1) == ModBlocks.salt_dirt)
//                                                    jld++;
//                                                if (world.getBlock(x + 1, y - 3, z) == ModBlocks.salt_lake
//                                                    || world.getBlock(x + 1, y - 3, z) == ModBlocks.salt_dirt)
//                                                    jld += 2;
//                                                if (world.getBlock(x, y - 3, z + 1) == ModBlocks.salt_lake
//                                                    || world.getBlock(x, y - 3, z + 1) == ModBlocks.salt_dirt)
//                                                    jld += 4;
//                                                if (world.getBlock(x - 1, y - 3, z) == ModBlocks.salt_lake
//                                                    || world.getBlock(x - 1, y - 3, z) == ModBlocks.salt_dirt)
//                                                    jld += 8;
//                                                if (jld > 0) {
//                                                    world.setBlock(x, y - 2, z, ModBlocks.salt_lake, jld, 3);
//                                                } else {
//                                                    world.setBlock(x, y - 2, z, ModBlocks.salt_dirt, 1, 3);
//                                                }
//                                            }
//                                            if (world.getFullBlockLightValue(x, y + 1, z) >= 12) {
//                                                if (world.getBlock(x - 1, y - 1, z) == ModBlocks.salt_lake
//                                                    || world.getBlock(x + 1, y - 1, z) == ModBlocks.salt_lake
//                                                    || world.getBlock(x, y - 1, z - 1) == ModBlocks.salt_lake
//                                                    || world.getBlock(x, y - 1, z + 1) == ModBlocks.salt_lake
//                                                    || world.getBlock(x - 1, y - 1, z) == ModBlocks.salt_dirt
//                                                    || world.getBlock(x + 1, y - 1, z) == ModBlocks.salt_dirt
//                                                    || world.getBlock(x, y - 1, z - 1) == ModBlocks.salt_dirt
//                                                    || world.getBlock(x, y - 1, z + 1) == ModBlocks.salt_dirt) {
//                                                    int jl = 0;
//                                                    if (world.getBlock(x, y - 2, z - 1) == ModBlocks.salt_lake
//                                                        || world.getBlock(x, y - 2, z - 1)
//                                                            == ModBlocks.salt_dirt)
//                                                        jl++;
//                                                    if (world.getBlock(x + 1, y - 2, z) == ModBlocks.salt_lake
//                                                        || world.getBlock(x + 1, y - 2, z)
//                                                            == ModBlocks.salt_dirt)
//                                                        jl += 2;
//                                                    if (world.getBlock(x, y - 2, z + 1) == ModBlocks.salt_lake
//                                                        || world.getBlock(x, y - 2, z + 1)
//                                                            == ModBlocks.salt_dirt)
//                                                        jl += 4;
//                                                    if (world.getBlock(x - 1, y - 2, z) == ModBlocks.salt_lake
//                                                        || world.getBlock(x - 1, y - 2, z)
//                                                            == ModBlocks.salt_dirt)
//                                                        jl += 8;
//                                                    world.setBlock(x, y - 1, z, ModBlocks.salt_lake, jl, 3);
//                                                }
//                                                if (world.getBlock(x - 1, y, z)
//                                                    .getMaterial() != Material.water
//                                                    && world.getBlock(x + 1, y, z)
//                                                        .getMaterial() != Material.water
//                                                    && world.getBlock(x, y, z - 1)
//                                                        .getMaterial() != Material.water
//                                                    && world.getBlock(x, y, z + 1)
//                                                        .getMaterial() != Material.water
//                                                    && world.getBlock(x - 1, y, z)
//                                                        .getMaterial() != Material.lava
//                                                    && world.getBlock(x + 1, y, z)
//                                                        .getMaterial() != Material.lava
//                                                    && world.getBlock(x, y, z - 1)
//                                                        .getMaterial() != Material.lava
//                                                    && world.getBlock(x, y, z + 1)
//                                                        .getMaterial() != Material.lava) {
//                                                    if (world.getBlock(x, y - 1, z) == ModBlocks.salt_dirt_lite
//                                                        && (world.getBlock(x, y, z) instanceof BlockGrass)
//                                                        || world.getBlock(x, y, z) == ModBlocks.salt_grass)
//                                                        world.setBlock(x, y - 1, z, ModBlocks.salt_grass, j, 3);
//                                                    world.setBlockToAir(x, y + 1, z);
//                                                    world.setBlockToAir(x, y, z);
//                                                    if (random.nextInt(10) == 0
//                                                        && (world.getBlock(x, y - 1, z) == ModBlocks.salt_grass
//                                                            || world.getBlock(x, y - 1, z)
//                                                                == ModBlocks.salt_dirt_lite))
//                                                        world.setBlock(x, y, z, ModBlocks.saltworts, 4, 3);
//                                                }
//                                            } else if (world.getFullBlockLightValue(x, y + 2, z) >= 12
//                                                && random.nextInt(2) == 0
//                                                && world.getBlock(x - 1, y + 1, z)
//                                                    .getMaterial() != Material.water
//                                                && world.getBlock(x + 1, y + 1, z)
//                                                    .getMaterial() != Material.water
//                                                && world.getBlock(x, y + 1, z - 1)
//                                                    .getMaterial() != Material.water
//                                                && world.getBlock(x, y + 1, z + 1)
//                                                    .getMaterial() != Material.water
//                                                && world.getBlock(x - 1, y + 1, z)
//                                                    .getMaterial() != Material.lava
//                                                && world.getBlock(x + 1, y + 1, z)
//                                                    .getMaterial() != Material.lava
//                                                && world.getBlock(x, y + 1, z - 1)
//                                                    .getMaterial() != Material.lava
//                                                && world.getBlock(x, y + 1, z + 1)
//                                                    .getMaterial() != Material.lava) {
//                                                        if (world.getBlock(x, y, z) instanceof BlockDirt
//                                                            || world.getBlock(x, y, z) == ModBlocks.mineral_mud) {
//                                                            world.setBlock(x, y, z, world.getBlock(x, y + 1, z));
//                                                        } else if (world.getBlock(x, y, z) == ModBlocks.salt_dirt_lite) {
//                                                                world.setBlock(x, y, z, ModBlocks.salt_grass, world.getBlockMetadata(x, y, z), 3);
//                                                            }
//                                                        world.setBlockToAir(x, y + 2, z);
//                                                        world.setBlockToAir(x, y + 1, z);
//                                                    }
//                                        } else if (diagonalAdjacentFlags > 0) {
//                                            if (world.getBlock(x, y - 1, z).getMaterial().isSolid()
//                                                && world.getBlock(x, y - 2, z) != ModBlocks.salt_dirt_lite
//                                                && world.getBlock(x, y - 2, z) != ModBlocks.salt_ore)
//                                                world.setBlock(x, y - 2, z, Blocks.stone);
//                                            if (world.getBlock(x, y - 1, z) instanceof BlockGrass
//                                                || world.getBlock(x, y - 1, z) == ModBlocks.salt_grass) {
//                                                world.setBlockToAir(x, y, z);
//                                                world.setBlock(x, y - 1, z, ModBlocks.salt_grass, j, 3);
//                                            } else if (world.getBlock(x, y - 1, z) instanceof BlockDirt
//                                                || world.getBlock(x, y - 1, z) == ModBlocks.mineral_mud) {
//                                                    world.setBlock(x, y - 1, z, ModBlocks.salt_dirt_lite, j, 3);
//                                                }
//                                        }
//                                    }
//                                }
//                            }
//                            for (x = startX - lakeRadius; x <= startX + lakeRadius; x++) {
//                                for (int z = startZ - lakeRadius; z <= startZ + lakeRadius; z++) {
//                                    if (world.getBlock(x, y - 2, z) == ModBlocks.salt_lake
//                                        && random.nextInt(3) == 0) {
//                                        world.setBlock(x, y - 2, z, ModBlocks.salt_dirt, 1, 3);
//                                        world.setBlock(x, y - 3, z, ModBlocks.mineral_mud);
//                                    }
//                                    if ((world.getBlock(x, y - 1, z) == ModBlocks.salt_grass
//                                        || world.getBlock(x, y - 1, z) == ModBlocks.salt_dirt_lite)
//                                        && world.isAirBlock(x, y, z)
//                                        && ((world.getBlock(x - 1, y, z) == ModBlocks.saltworts
//                                            && world.getBlockMetadata(x - 1, y, z) == 4)
//                                            || (world.getBlock(x + 1, y, z) == ModBlocks.saltworts
//                                                && world.getBlockMetadata(x + 1, y, z) == 4)
//                                            || (world.getBlock(x, y, z - 1) == ModBlocks.saltworts
//                                                && world.getBlockMetadata(x, y, z - 1) == 4)
//                                            || (world.getBlock(x, y, z + 1) == ModBlocks.saltworts
//                                                && world.getBlockMetadata(x, y, z + 1) == 4))
//                                        && random.nextInt(2) == 0)
//                                        world.setBlock(x, y, z, ModBlocks.saltworts, random.nextInt(2) + 2, 3);
//                                }
//                            }
//                        }
//                    }
//                    startX = startX + random.nextInt(ModConfigurationWorldGeneration.saltLakeDistance)
//                        - ModConfigurationWorldGeneration.saltLakeDistance / 2;
//                    startZ = startZ + random.nextInt(ModConfigurationWorldGeneration.saltLakeDistance)
//                        - ModConfigurationWorldGeneration.saltLakeDistance / 2;
//                }
//        }
//    }
//
//    private static int getJ(int horizontalAdjacentFlags, int diagonalAdjacentFlags) {
//        int j;
//        if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 1) {
//            j = 3;
//        } else if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 2) {
//            j = 4;
//        } else if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 4) {
//            j = 5;
//        } else if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 8) {
//            j = 6;
//        } else if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 9)
//            || (horizontalAdjacentFlags == 1 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 1 || diagonalAdjacentFlags == 8 || diagonalAdjacentFlags == 9))) {
//                j = 7;
//            } else if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 3)
//                || (horizontalAdjacentFlags == 2 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 1 || diagonalAdjacentFlags == 2 || diagonalAdjacentFlags == 3))) {
//                    j = 8;
//                } else if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 6)
//                    || (horizontalAdjacentFlags == 4 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 2 || diagonalAdjacentFlags == 4 || diagonalAdjacentFlags == 6))) {
//                        j = 9;
//                    } else if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 12)
//                        || (horizontalAdjacentFlags == 8 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 4 || diagonalAdjacentFlags == 8 || diagonalAdjacentFlags == 12))) {
//                            j = 10;
//                        } else if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 11 || horizontalAdjacentFlags == 1 && (diagonalAdjacentFlags == 2 || diagonalAdjacentFlags == 3 || diagonalAdjacentFlags == 10 || diagonalAdjacentFlags == 11) || horizontalAdjacentFlags == 2 && diagonalAdjacentFlags >= 8 && diagonalAdjacentFlags <= 11 || horizontalAdjacentFlags == 3 && (diagonalAdjacentFlags <= 3 || diagonalAdjacentFlags >= 8 && diagonalAdjacentFlags <= 11)) {
//                                    j = 11;
//                                } else
//                            if (horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 7 || horizontalAdjacentFlags == 2 && diagonalAdjacentFlags <= 7 || horizontalAdjacentFlags == 4 && (diagonalAdjacentFlags == 1 || diagonalAdjacentFlags == 3 || diagonalAdjacentFlags == 5 || diagonalAdjacentFlags == 7) || horizontalAdjacentFlags == 6 && (diagonalAdjacentFlags <= 7)) {
//                                        j = 12;
//                                    } else
//                                if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 14) || (horizontalAdjacentFlags == 4
//                                    && (diagonalAdjacentFlags == 8 || diagonalAdjacentFlags == 10 || diagonalAdjacentFlags == 12 || diagonalAdjacentFlags == 14))
//                                    || (horizontalAdjacentFlags == 8
//                                        && (diagonalAdjacentFlags == 2 || diagonalAdjacentFlags == 6 || diagonalAdjacentFlags == 10 || diagonalAdjacentFlags == 14))
//                                    || (horizontalAdjacentFlags == 12 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 2
//                                        || diagonalAdjacentFlags == 4
//                                        || diagonalAdjacentFlags == 6
//                                        || diagonalAdjacentFlags == 8
//                                        || diagonalAdjacentFlags == 10
//                                        || diagonalAdjacentFlags == 12
//                                        || diagonalAdjacentFlags == 14))) {
//                                            j = 13;
//                                        } else
//                                    if ((horizontalAdjacentFlags == 0 && diagonalAdjacentFlags == 13) || (horizontalAdjacentFlags == 1
//                                        && (diagonalAdjacentFlags == 4 || diagonalAdjacentFlags == 5 || diagonalAdjacentFlags == 12 || diagonalAdjacentFlags == 13))
//                                        || (horizontalAdjacentFlags == 8 && (diagonalAdjacentFlags == 1 || diagonalAdjacentFlags == 5
//                                            || diagonalAdjacentFlags == 9
//                                            || diagonalAdjacentFlags == 13))
//                                        || (horizontalAdjacentFlags == 9 && (diagonalAdjacentFlags == 0 || diagonalAdjacentFlags == 1
//                                            || diagonalAdjacentFlags == 4
//                                            || diagonalAdjacentFlags == 5
//                                            || diagonalAdjacentFlags == 8
//                                            || diagonalAdjacentFlags == 9
//                                            || diagonalAdjacentFlags == 12
//                                            || diagonalAdjacentFlags == 13))) {
//                                                j = 14;
//                                            } else {
//                                                j = 15;
//                                            }
//        return j;
//    }
//}

package darkbum.saltymod.world.generator;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import cpw.mods.fml.common.IWorldGenerator;
import darkbum.saltymod.common.config.ModConfigurationWorldGeneration;
import darkbum.saltymod.init.ModBlocks;

public class SaltLakeGenerator implements IWorldGenerator {

    /** Y range (max exclusive) scanned for a surface to start a lake on. */
    private static final int MIN_SURFACE_Y = 60;
    private static final int MAX_SURFACE_Y = 75;

    /**
     * Metadata variant for edge blocks (salt grass / salt dirt lite / salt ore), indexed [edges][corners].
     * edges   = bitmask of which sides touch the lake:    N=1, E=2, S=4, W=8
     * corners = bitmask of which corners touch the lake: NE=1, SE=2, SW=4, NW=8
     */
    private static final int[][] EDGE_VARIANTS = {
        { 15,  3,  4,  8,  5, 15,  9, 12,  6,  7, 15, 11, 10, 14, 13, 15 },  // 0
        {  7,  7, 11, 11, 14, 14, 15, 15,  7,  7, 11, 11, 14, 14, 15, 15 },  // 1
        {  8,  8,  8,  8, 12, 12, 12, 12, 11, 11, 11, 11, 15, 15, 15, 15 },  // 2
        { 11, 11, 11, 11, 15, 15, 15, 15, 11, 11, 11, 11, 15, 15, 15, 15 },  // 3
        {  9, 12,  9, 12,  9, 12,  9, 12, 13, 15, 13, 15, 13, 15, 13, 15 },  // 4
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 5
        { 12, 12, 12, 12, 12, 12, 12, 12, 15, 15, 15, 15, 15, 15, 15, 15 },  // 6
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 7
        { 10, 14, 13, 15, 10, 14, 13, 15, 10, 14, 13, 15, 10, 14, 13, 15 },  // 8
        { 14, 14, 15, 15, 14, 14, 15, 15, 14, 14, 15, 15, 14, 14, 15, 15 },  // 9
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 10
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 11
        { 13, 15, 13, 15, 13, 15, 13, 15, 13, 15, 13, 15, 13, 15, 13, 15 },  // 12
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 13
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 14
        { 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15 },  // 15
    };

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId == 0) {
            generateOverworld(world, random, chunkX * 16, chunkZ * 16);
        }
    }

    /**
     * generate() is only called once the 2x2 chunk area starting at the given chunk exists,
     * so blocks from origin to origin + 31 can be touched without forcing neighboring chunk generation.
     */
    private static final int WINDOW_SIZE = 32;

    public void generateOverworld(World world, Random random, int originX, int originZ) {
        if (world.isRemote) return;

        int radius = ModConfigurationWorldGeneration.saltLakeRadius;
        int distance = ModConfigurationWorldGeneration.saltLakeDistance;
        // Furthest distance from the lake center that is read or written
        int margin = Math.max(radius + 1, 2);

        // +8 so the 16x16 start areas of neighboring chunks tile without gaps (same as vanilla decorators)
        int startX = originX + 8 + random.nextInt(16);
        int startZ = originZ + 8 + random.nextInt(16);

        if (random.nextInt(ModConfigurationWorldGeneration.saltLakeFrequency) != 0
            || world.getBiomeGenForCoords(startX, startZ) == BiomeGenBase.swampland) {
            return;
        }

        // Never loses the first lake: for radius <= 7 this is a no-op, for larger radii it nudges the center inwards
        startX = clampToWindow(startX, originX, margin);
        startZ = clampToWindow(startZ, originZ, margin);

        for (int attempt = 0; attempt < ModConfigurationWorldGeneration.saltLakeQuantity; attempt++) {
            if (fitsInWindow(startX, originX, margin) && fitsInWindow(startZ, originZ, margin)) {
                for (int y = MIN_SURFACE_Y; y < MAX_SURFACE_Y; y++) {
                    if (canStartLake(world, startX, y, startZ)) {
                        generateLake(world, random, startX, startZ, y, radius);
                        break;
                    }
                }
            }
            // Drift the start point for the next lake of this cluster
            startX += random.nextInt(distance) - distance / 2;
            startZ += random.nextInt(distance) - distance / 2;
        }
    }

    private static boolean fitsInWindow(int pos, int origin, int margin) {
        return pos - margin >= origin && pos + margin <= origin + WINDOW_SIZE - 1;
    }

    private static int clampToWindow(int pos, int origin, int margin) {
        int min = origin + margin;
        int max = origin + WINDOW_SIZE - 1 - margin;
        if (min > max) return origin + WINDOW_SIZE / 2; // radius too large to fit at all
        return Math.max(min, Math.min(max, pos));
    }

    // ------------------------------------------------------------------
    // Lake generation steps
    // ------------------------------------------------------------------

    private void generateLake(World world, Random random, int centerX, int centerZ, int y, int radius) {
        placeSeed(world, centerX, y, centerZ);
        growLake(world, random, centerX, centerZ, y, radius);
        shapeShoreline(world, random, centerX, centerZ, y, radius);
        decorateSurface(world, random, centerX, centerZ, y, radius);
    }

    private static boolean canStartLake(World world, int x, int y, int z) {
        Block ground = world.getBlock(x, y, z);
        boolean validGround = ground instanceof BlockGrass || ground == Blocks.stone
            || ground == ModBlocks.salt_grass;

        return validGround && isSolidAround(world, x, y, z, 2)
            && isSolid(world, x, y - 3, z)
            && isLit(world, x, y + 1, z, 13)
            && isLit(world, x - 2, y + 1, z, 13)
            && isLit(world, x + 2, y + 1, z, 13)
            && isLit(world, x, y + 1, z - 2, 13)
            && isLit(world, x, y + 1, z + 2, 13);
    }

    /** Carves the single-column "seed" the lake grows from. */
    private static void placeSeed(World world, int x, int y, int z) {
        world.setBlockToAir(x, y + 1, z);
        world.setBlockToAir(x, y - 1, z);
        world.setBlock(x, y - 2, z, ModBlocks.salt_lake);
        world.setBlock(x, y - 3, z, ModBlocks.salt_ore);
        world.setBlock(x, y - 4, z, ModBlocks.salt_ore);
        world.setBlock(x, y - 5, z, Blocks.stone);
        world.setBlock(x, y - 6, z, Blocks.stone);
    }

    /** Grows the lake outwards ring by ring (each ring re-scans the square of that half-size). */
    private static void growLake(World world, Random random, int centerX, int centerZ, int y, int radius) {
        for (int ring = 2; ring <= radius; ring++) {
            markNewLakeCells(world, random, centerX, centerZ, y, ring);
            convertMarkedCells(world, random, centerX, centerZ, y, ring);
        }
    }

    /** Pass 1: randomly mark cells next to existing lake cells, using salt_block as a temporary marker. */
    private static void markNewLakeCells(World world, Random random, int centerX, int centerZ, int y, int ring) {
        for (int x = centerX - ring; x <= centerX + ring; x++) {
            for (int z = centerZ - ring; z <= centerZ + ring; z++) {
                if (random.nextInt(2) == 0 && canSpreadTo(world, x, y, z)) {
                    world.setBlockToAir(x, y + 1, z);
                    world.setBlockToAir(x, y - 1, z);
                    world.setBlock(x, y - 2, z, ModBlocks.salt_block);
                }
            }
        }
    }

    private static boolean canSpreadTo(World world, int x, int y, int z) {
        return isSolidAround(world, x, y, z, 1) && isSolid(world, x, y - 3, z)
            && isLit(world, x, y + 1, z, 14)
            && cardinalMask(world, x, y - 2, z, ModBlocks.salt_lake, ModBlocks.salt_lake) != 0;
    }

    /** Pass 2: turn the markers into real lake cells, with the layers of ore/stone underneath. */
    private static void convertMarkedCells(World world, Random random, int centerX, int centerZ, int y, int ring) {
        for (int x = centerX - ring; x <= centerX + ring; x++) {
            for (int z = centerZ - ring; z <= centerZ + ring; z++) {
                if (world.getBlock(x, y - 2, z) != ModBlocks.salt_block) continue;

                world.setBlock(x, y - 2, z, ModBlocks.salt_lake);
                world.setBlock(x, y - 5, z, Blocks.stone);

                if (random.nextInt(2) == 0) {
                    world.setBlock(x, y - 3, z, ModBlocks.salt_ore);
                    world.setBlock(x, y - 6, z, Blocks.stone);
                    if (random.nextInt(5) == 0) {
                        world.setBlock(x, y - 4, z, ModBlocks.salt_ore);
                    } else {
                        world.setBlock(x, y - 4, z, Blocks.stone);
                    }
                } else {
                    world.setBlock(x, y - 3, z, Blocks.stone);
                }

                if (world.getFullBlockLightValue(x, y + 1, z) <= 14 && random.nextInt(5) == 0) {
                    int crystalMeta = random.nextInt(4) == 0 ? 1 : 2;
                    world.setBlock(x, y - 1, z, ModBlocks.salt_crystal, crystalMeta, 3);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Shoreline shaping
    // ------------------------------------------------------------------

    /** Clears the surface above lake cells and builds the rim of salt dirt / grass / ore around them. */
    private static void shapeShoreline(World world, Random random, int centerX, int centerZ, int y, int radius) {
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                if (world.getBlock(x, y - 2, z) == ModBlocks.salt_lake) {
                    world.setBlockToAir(x, y, z);
                    continue;
                }

                int edges = cardinalMask(world, x, y - 2, z, ModBlocks.salt_lake, ModBlocks.salt_lake);
                int corners = cornerMask(world, x, y - 2, z);
                int variant = EDGE_VARIANTS[edges][corners];

                if (edges > 0) {
                    shapeEdgeColumn(world, random, x, y, z, edges, variant);
                } else if (corners > 0) {
                    shapeCornerColumn(world, x, y, z, variant);
                }
            }
        }
    }

    /** A column that directly borders the lake on at least one side. */
    private static void shapeEdgeColumn(World world, Random random, int x, int y, int z, int edges, int variant) {
        // Rim at lake level: stone next to open air, salt ore otherwise
        Block rim = world.getBlock(x, y - 2, z);
        if (rim != ModBlocks.salt_dirt && rim != ModBlocks.salt_dirt_lite && rim != ModBlocks.salt_ore) {
            if (hasAirNeighbour(world, x, y - 2, z)) {
                world.setBlock(x, y - 2, z, Blocks.stone);
            } else {
                world.setBlock(x, y - 2, z, ModBlocks.salt_ore);
            }
        }

        if (random.nextInt(2) != 0) {
            world.setBlock(x, y - 3, z, Blocks.stone);
        }

        // Layer below the surface: ores become edge-aware salt ore, dirt becomes salt dirt
        Block below = world.getBlock(x, y - 1, z);
        if (below == Blocks.stone || below == Blocks.coal_ore || below == Blocks.iron_ore
            || (below == ModBlocks.salt_ore && world.getBlockMetadata(x, y - 1, z) == 0)) {
            world.setBlock(x, y - 1, z, ModBlocks.salt_ore, edges, 3);
        }

        below = world.getBlock(x, y - 1, z);
        if (below instanceof BlockDirt || below == ModBlocks.mineral_mud) {
            world.setBlock(x, y - 1, z, ModBlocks.salt_dirt_lite, variant, 3);
        }

        // The cell below the surface is empty: fill it with lake or salt dirt
        if (world.isAirBlock(x, y - 1, z)) {
            int bedMask = cardinalMask(world, x, y - 3, z, ModBlocks.salt_lake, ModBlocks.salt_dirt);
            if (bedMask > 0) {
                world.setBlock(x, y - 2, z, ModBlocks.salt_lake, bedMask, 3);
            } else {
                world.setBlock(x, y - 2, z, ModBlocks.salt_dirt, 1, 3);
            }
        }

        if (world.getFullBlockLightValue(x, y + 1, z) >= 12) {
            finishLitEdge(world, random, x, y, z, variant);
        } else if (world.getFullBlockLightValue(x, y + 2, z) >= 12 && random.nextInt(2) == 0
            && !hasLiquidNeighbour(world, x, y + 1, z)) {
            finishUnlitEdge(world, x, y, z);
        }
    }

    private static void finishLitEdge(World world, Random random, int x, int y, int z, int variant) {
        // Extend the lake sideways under the surface
        if (cardinalMask(world, x, y - 1, z, ModBlocks.salt_lake, ModBlocks.salt_dirt) != 0) {
            int mask = cardinalMask(world, x, y - 2, z, ModBlocks.salt_lake, ModBlocks.salt_dirt);
            world.setBlock(x, y - 1, z, ModBlocks.salt_lake, mask, 3);
        }

        if (hasLiquidNeighbour(world, x, y, z)) return;

        // NOTE: kept exactly as in the original, i.e. (A && B) || C. See notes below the code.
        if ((world.getBlock(x, y - 1, z) == ModBlocks.salt_dirt_lite && world.getBlock(x, y, z) instanceof BlockGrass)
            || world.getBlock(x, y, z) == ModBlocks.salt_grass) {
            world.setBlock(x, y - 1, z, ModBlocks.salt_grass, variant, 3);
        }
        world.setBlockToAir(x, y + 1, z);
        world.setBlockToAir(x, y, z);

        Block ground = world.getBlock(x, y - 1, z);
        if (random.nextInt(10) == 0 && (ground == ModBlocks.salt_grass || ground == ModBlocks.salt_dirt_lite)) {
            world.setBlock(x, y, z, ModBlocks.saltworts, 4, 3);
        }
    }

    private static void finishUnlitEdge(World world, int x, int y, int z) {
        Block surface = world.getBlock(x, y, z);
        if (surface instanceof BlockDirt || surface == ModBlocks.mineral_mud) {
            world.setBlock(x, y, z, world.getBlock(x, y + 1, z));
        } else if (surface == ModBlocks.salt_dirt_lite) {
            world.setBlock(x, y, z, ModBlocks.salt_grass, world.getBlockMetadata(x, y, z), 3);
        }
        world.setBlockToAir(x, y + 2, z);
        world.setBlockToAir(x, y + 1, z);
    }

    /** A column that only touches the lake diagonally. */
    private static void shapeCornerColumn(World world, int x, int y, int z, int variant) {
        if (isSolid(world, x, y - 1, z) && world.getBlock(x, y - 2, z) != ModBlocks.salt_dirt_lite
            && world.getBlock(x, y - 2, z) != ModBlocks.salt_ore) {
            world.setBlock(x, y - 2, z, Blocks.stone);
        }

        Block below = world.getBlock(x, y - 1, z);
        if (below instanceof BlockGrass || below == ModBlocks.salt_grass) {
            world.setBlockToAir(x, y, z);
            world.setBlock(x, y - 1, z, ModBlocks.salt_grass, variant, 3);
        } else if (below instanceof BlockDirt || below == ModBlocks.mineral_mud) {
            world.setBlock(x, y - 1, z, ModBlocks.salt_dirt_lite, variant, 3);
        }
    }

    // ------------------------------------------------------------------
    // Final decoration
    // ------------------------------------------------------------------

    /** Sprinkles salt dirt islands into the lake and spreads saltworts around existing saltworts. */
    private static void decorateSurface(World world, Random random, int centerX, int centerZ, int y, int radius) {
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                if (world.getBlock(x, y - 2, z) == ModBlocks.salt_lake && random.nextInt(3) == 0) {
                    world.setBlock(x, y - 2, z, ModBlocks.salt_dirt, 1, 3);
                    world.setBlock(x, y - 3, z, ModBlocks.mineral_mud);
                }

                Block ground = world.getBlock(x, y - 1, z);
                if ((ground == ModBlocks.salt_grass || ground == ModBlocks.salt_dirt_lite)
                    && world.isAirBlock(x, y, z)
                    && hasSaltwortNeighbour(world, x, y, z)
                    && random.nextInt(2) == 0) {
                    world.setBlock(x, y, z, ModBlocks.saltworts, random.nextInt(2) + 2, 3);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Small world-query helpers
    // ------------------------------------------------------------------

    private static boolean isSolid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z).getMaterial().isSolid();
    }

    /** True if the four horizontal neighbors at the given distance are all solid. */
    private static boolean isSolidAround(World world, int x, int y, int z, int distance) {
        return isSolid(world, x - distance, y, z) && isSolid(world, x + distance, y, z)
            && isSolid(world, x, y, z - distance) && isSolid(world, x, y, z + distance);
    }

    private static boolean isLit(World world, int x, int y, int z, int minLight) {
        return world.getFullBlockLightValue(x, y, z) >= minLight;
    }

    private static boolean isLiquid(World world, int x, int y, int z) {
        Material material = world.getBlock(x, y, z).getMaterial();
        return material == Material.water || material == Material.lava;
    }

    private static boolean hasLiquidNeighbour(World world, int x, int y, int z) {
        return isLiquid(world, x - 1, y, z) || isLiquid(world, x + 1, y, z) || isLiquid(world, x, y, z - 1)
            || isLiquid(world, x, y, z + 1);
    }

    private static boolean hasAirNeighbour(World world, int x, int y, int z) {
        return world.isAirBlock(x - 1, y, z) || world.isAirBlock(x + 1, y, z) || world.isAirBlock(x, y, z - 1)
            || world.isAirBlock(x, y, z + 1);
    }

    private static boolean isSaltwort(World world, int x, int y, int z) {
        return world.getBlock(x, y, z) == ModBlocks.saltworts && world.getBlockMetadata(x, y, z) == 4;
    }

    private static boolean hasSaltwortNeighbour(World world, int x, int y, int z) {
        return isSaltwort(world, x - 1, y, z) || isSaltwort(world, x + 1, y, z) || isSaltwort(world, x, y, z - 1)
            || isSaltwort(world, x, y, z + 1);
    }

    private static boolean isEither(World world, int x, int y, int z, Block a, Block b) {
        Block block = world.getBlock(x, y, z);
        return block == a || block == b;
    }

    /** Bitmask of which sides (N=1, E=2, S=4, W=8) hold block a or b at the given height. */
    private static int cardinalMask(World world, int x, int y, int z, Block a, Block b) {
        int mask = 0;
        if (isEither(world, x, y, z - 1, a, b)) mask |= 1;
        if (isEither(world, x + 1, y, z, a, b)) mask |= 2;
        if (isEither(world, x, y, z + 1, a, b)) mask |= 4;
        if (isEither(world, x - 1, y, z, a, b)) mask |= 8;
        return mask;
    }

    /** Bitmask of which corners (NE=1, SE=2, SW=4, NW=8) hold salt lake at the given height. */
    private static int cornerMask(World world, int x, int y, int z) {
        Block lake = ModBlocks.salt_lake;
        int mask = 0;
        if (world.getBlock(x + 1, y, z - 1) == lake) mask |= 1;
        if (world.getBlock(x + 1, y, z + 1) == lake) mask |= 2;
        if (world.getBlock(x - 1, y, z + 1) == lake) mask |= 4;
        if (world.getBlock(x - 1, y, z - 1) == lake) mask |= 8;
        return mask;
    }
}
