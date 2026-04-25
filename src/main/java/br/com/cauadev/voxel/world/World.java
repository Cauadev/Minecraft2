package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.block.Block;
import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.render.BlockTextureAtlas;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayDeque;
import java.util.Queue;

public final class World {
    private static final int MAX_WATER_LEVEL = 7;
    private static final int WATER_UPDATES_PER_FRAME = 180;

    private final BlockRegistry blockRegistry = new BlockRegistry();
    private final BiomeGenerator biomeGenerator;
    private final WorldGenerator worldGenerator;
    private final ChunkManager chunkManager;
    private final Queue<FluidCell> activeWater = new ArrayDeque<>();
    private float waterTickTimer;

    public World(BlockTextureAtlas atlas, long seed) {
        this.biomeGenerator = new BiomeGenerator(seed);
        this.worldGenerator = new WorldGenerator(seed, biomeGenerator);
        this.chunkManager = new ChunkManager(this, worldGenerator, atlas);
        chunkManager.loadAround(0, 0);
    }

    public BlockRegistry getBlockRegistry() {
        return blockRegistry;
    }

    public ChunkManager getChunkManager() {
        return chunkManager;
    }

    public Block getBlock(int x, int y, int z) {
        return blockRegistry.get(getBlockId(x, y, z));
    }

    public byte getBlockId(int x, int y, int z) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return BlockRegistry.AIR;
        }
        Chunk chunk = chunkManager.getChunk(Math.floorDiv(x, Chunk.SIZE), Math.floorDiv(z, Chunk.SIZE));
        if (chunk == null) {
            return BlockRegistry.AIR;
        }
        return chunk.getBlock(Math.floorMod(x, Chunk.SIZE), y, Math.floorMod(z, Chunk.SIZE));
    }

    public void setBlock(int x, int y, int z, byte blockId) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return;
        }
        int chunkX = Math.floorDiv(x, Chunk.SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.SIZE);
        Chunk chunk = chunkManager.getOrCreateChunk(chunkX, chunkZ);
        int lx = Math.floorMod(x, Chunk.SIZE);
        int lz = Math.floorMod(z, Chunk.SIZE);
        chunk.setBlock(lx, y, lz, blockId);
        if (blockId == BlockRegistry.WATER) {
            chunk.setWaterLevel(lx, y, lz, 0);
            enqueueWater(x, y, z);
        }
        enqueueWaterNeighbors(x, y, z);
        markNeighborEdgesDirty(chunkX, chunkZ, lx, lz);
    }

    public boolean isSolid(int x, int y, int z) {
        return getBlock(x, y, z).isSolid();
    }

    public boolean isWater(int x, int y, int z) {
        return getBlockId(x, y, z) == BlockRegistry.WATER;
    }

    public int getWaterLevel(int x, int y, int z) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return 0;
        }
        Chunk chunk = chunkManager.getChunk(Math.floorDiv(x, Chunk.SIZE), Math.floorDiv(z, Chunk.SIZE));
        if (chunk == null) {
            return 0;
        }
        return chunk.getWaterLevel(Math.floorMod(x, Chunk.SIZE), y, Math.floorMod(z, Chunk.SIZE));
    }

    public Vector3 findSafeSpawn() {
        int y = getSurfaceY(0, 0) + 2;
        return new Vector3(0.5f, y, 0.5f);
    }

    public int getSurfaceY(int x, int z) {
        for (int y = Chunk.HEIGHT - 1; y >= 0; y--) {
            Block block = getBlock(x, y, z);
            if (block.isSolid()) {
                return y;
            }
        }
        return WorldGenerator.SEA_LEVEL + 1;
    }

    public void update(Vector3 playerPosition, float delta) {
        chunkManager.loadAround((int) Math.floor(playerPosition.x), (int) Math.floor(playerPosition.z));
        updateWater(delta);
        chunkManager.rebuildDirtyChunks();
    }

    public void dispose() {
        chunkManager.dispose();
    }

    private void markNeighborEdgesDirty(int chunkX, int chunkZ, int localX, int localZ) {
        if (localX == 0) {
            chunkManager.markDirty(chunkX - 1, chunkZ);
        } else if (localX == Chunk.SIZE - 1) {
            chunkManager.markDirty(chunkX + 1, chunkZ);
        }
        if (localZ == 0) {
            chunkManager.markDirty(chunkX, chunkZ - 1);
        } else if (localZ == Chunk.SIZE - 1) {
            chunkManager.markDirty(chunkX, chunkZ + 1);
        }
    }

    private void updateWater(float delta) {
        waterTickTimer += delta;
        if (waterTickTimer < 0.12f) {
            return;
        }
        waterTickTimer = 0f;

        int processed = 0;
        while (!activeWater.isEmpty() && processed < WATER_UPDATES_PER_FRAME) {
            FluidCell cell = activeWater.poll();
            processed++;
            if (!isWater(cell.x, cell.y, cell.z)) {
                continue;
            }
            flowFrom(cell.x, cell.y, cell.z);
        }
    }

    private void flowFrom(int x, int y, int z) {
        int level = getWaterLevel(x, y, z);
        if (y > 0 && canWaterOccupy(x, y - 1, z, 0)) {
            setWater(x, y - 1, z, 0);
            return;
        }

        if (level >= MAX_WATER_LEVEL) {
            return;
        }

        int nextLevel = level + 1;
        tryFlowSide(x + 1, y, z, nextLevel);
        tryFlowSide(x - 1, y, z, nextLevel);
        tryFlowSide(x, y, z + 1, nextLevel);
        tryFlowSide(x, y, z - 1, nextLevel);
    }

    private void tryFlowSide(int x, int y, int z, int level) {
        if (canWaterOccupy(x, y, z, level)) {
            setWater(x, y, z, level);
        }
    }

    private boolean canWaterOccupy(int x, int y, int z, int level) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return false;
        }
        byte blockId = getBlockId(x, y, z);
        if (blockId == BlockRegistry.AIR) {
            return true;
        }
        return blockId == BlockRegistry.WATER && getWaterLevel(x, y, z) > level;
    }

    private void setWater(int x, int y, int z, int level) {
        int chunkX = Math.floorDiv(x, Chunk.SIZE);
        int chunkZ = Math.floorDiv(z, Chunk.SIZE);
        Chunk chunk = chunkManager.getOrCreateChunk(chunkX, chunkZ);
        int lx = Math.floorMod(x, Chunk.SIZE);
        int lz = Math.floorMod(z, Chunk.SIZE);
        chunk.setBlock(lx, y, lz, BlockRegistry.WATER);
        chunk.setWaterLevel(lx, y, lz, level);
        enqueueWater(x, y, z);
        enqueueWaterNeighbors(x, y, z);
        markNeighborEdgesDirty(chunkX, chunkZ, lx, lz);
    }

    private void enqueueWaterNeighbors(int x, int y, int z) {
        enqueueIfWater(x + 1, y, z);
        enqueueIfWater(x - 1, y, z);
        enqueueIfWater(x, y + 1, z);
        enqueueIfWater(x, y - 1, z);
        enqueueIfWater(x, y, z + 1);
        enqueueIfWater(x, y, z - 1);
    }

    private void enqueueIfWater(int x, int y, int z) {
        if (isWater(x, y, z)) {
            enqueueWater(x, y, z);
        }
    }

    private void enqueueWater(int x, int y, int z) {
        activeWater.offer(new FluidCell(x, y, z));
    }

    private static final class FluidCell {
        private final int x;
        private final int y;
        private final int z;

        private FluidCell(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
