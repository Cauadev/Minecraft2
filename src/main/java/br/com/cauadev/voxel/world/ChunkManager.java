package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.render.BlockTextureAtlas;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class ChunkManager {
    private static final int VIEW_DISTANCE_CHUNKS = 4;

    private final Map<Long, Chunk> chunks = new HashMap<>();
    private final World world;
    private final WorldGenerator generator;
    private final ChunkMeshBuilder meshBuilder;

    public ChunkManager(World world, WorldGenerator generator, BlockTextureAtlas atlas) {
        this.world = world;
        this.generator = generator;
        this.meshBuilder = new ChunkMeshBuilder(world, atlas);
    }

    public void loadAround(int worldX, int worldZ) {
        int centerChunkX = Math.floorDiv(worldX, Chunk.SIZE);
        int centerChunkZ = Math.floorDiv(worldZ, Chunk.SIZE);
        boolean created = false;

        for (int dx = -VIEW_DISTANCE_CHUNKS; dx <= VIEW_DISTANCE_CHUNKS; dx++) {
            for (int dz = -VIEW_DISTANCE_CHUNKS; dz <= VIEW_DISTANCE_CHUNKS; dz++) {
                int chunkX = centerChunkX + dx;
                int chunkZ = centerChunkZ + dz;
                if (!chunks.containsKey(key(chunkX, chunkZ))) {
                    Chunk chunk = new Chunk(chunkX, chunkZ);
                    generator.generate(chunk);
                    chunks.put(key(chunkX, chunkZ), chunk);
                    created = true;
                }
            }
        }

        if (created) {
            for (Chunk chunk : chunks.values()) {
                chunk.setDirty(true);
            }
        }
    }

    public Chunk getChunk(int chunkX, int chunkZ) {
        return chunks.get(key(chunkX, chunkZ));
    }

    public Chunk getOrCreateChunk(int chunkX, int chunkZ) {
        Chunk chunk = getChunk(chunkX, chunkZ);
        if (chunk == null) {
            chunk = new Chunk(chunkX, chunkZ);
            generator.generate(chunk);
            chunks.put(key(chunkX, chunkZ), chunk);
        }
        return chunk;
    }

    public Collection<Chunk> getLoadedChunks() {
        return chunks.values();
    }

    public void markDirty(int chunkX, int chunkZ) {
        Chunk chunk = getChunk(chunkX, chunkZ);
        if (chunk != null) {
            chunk.setDirty(true);
        }
    }

    public void rebuildDirtyChunks() {
        int rebuilt = 0;
        for (Chunk chunk : chunks.values()) {
            if (chunk.isDirty()) {
                chunk.setMesh(meshBuilder.build(chunk));
                rebuilt++;
                if (rebuilt >= 4) {
                    return;
                }
            }
        }
    }

    public void dispose() {
        for (Chunk chunk : chunks.values()) {
            chunk.dispose();
        }
        chunks.clear();
    }

    private static long key(int chunkX, int chunkZ) {
        return (((long) chunkX) << 32) ^ (chunkZ & 0xffffffffL);
    }
}
