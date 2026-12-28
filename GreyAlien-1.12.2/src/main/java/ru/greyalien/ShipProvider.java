package ru.greyalien;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

public class ShipProvider extends WorldProvider {
    @Override
    public DimensionType getDimensionType() {
        return GreyAlien.SHIP;
    }

    @Override
    public boolean isSurfaceWorld() {
        return false;
    }

    @Override
    public boolean canRespawnHere() {
        return false;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new Empty(world);
    }

    private static class Empty implements IChunkGenerator {
        private final World world;

        Empty(World world) {
            this.world = world;
        }

        @Override
        public Chunk generateChunk(int x, int z) {
            Chunk chunk = new Chunk(world, new ChunkPrimer(), x, z);
            chunk.generateSkylightMap();
            return chunk;
        }

        @Override
        public void populate(int x, int z) {
        }

        @Override
        public boolean generateStructures(Chunk chunk, int x, int z) {
            return false;
        }

        @Override
        public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, BlockPos pos) {
            return Collections.emptyList();
        }

        @Override
        public BlockPos getNearestStructurePos(World w, String name, BlockPos pos, boolean unexplored) {
            return null;
        }

        @Override
        public void recreateStructures(Chunk chunk, int x, int z) {
        }

        @Override
        public boolean isInsideStructure(World w, String name, BlockPos pos) {
            return false;
        }
    }
}
