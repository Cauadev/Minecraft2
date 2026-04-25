package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.block.BlockRegistry;
import com.badlogic.gdx.graphics.Mesh;

public final class Chunk {
    public static final int SIZE = 16;
    public static final int HEIGHT = 64;

    private final int chunkX;
    private final int chunkZ;
    private final byte[] blocks = new byte[SIZE * HEIGHT * SIZE];
    private final byte[] waterLevels = new byte[SIZE * HEIGHT * SIZE];
    private Mesh mesh;
    private boolean dirty = true;

    public Chunk(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public int getWorldX() {
        return chunkX * SIZE;
    }

    public int getWorldZ() {
        return chunkZ * SIZE;
    }

    public byte getBlock(int x, int y, int z) {
        if (!isInside(x, y, z)) {
            return BlockRegistry.AIR;
        }
        return blocks[index(x, y, z)];
    }

    public void setBlock(int x, int y, int z, byte blockId) {
        if (!isInside(x, y, z)) {
            return;
        }
        int index = index(x, y, z);
        blocks[index] = blockId;
        if (blockId != BlockRegistry.WATER) {
            waterLevels[index] = 0;
        }
        dirty = true;
    }

    public byte getWaterLevel(int x, int y, int z) {
        if (!isInside(x, y, z)) {
            return 0;
        }
        return waterLevels[index(x, y, z)];
    }

    public void setWaterLevel(int x, int y, int z, int level) {
        if (!isInside(x, y, z)) {
            return;
        }
        waterLevels[index(x, y, z)] = (byte) Math.max(0, Math.min(7, level));
        dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public Mesh getMesh() {
        return mesh;
    }

    public void setMesh(Mesh mesh) {
        if (this.mesh != null) {
            this.mesh.dispose();
        }
        this.mesh = mesh;
        this.dirty = false;
    }

    public void dispose() {
        if (mesh != null) {
            mesh.dispose();
            mesh = null;
        }
    }

    private static boolean isInside(int x, int y, int z) {
        return x >= 0 && x < SIZE && y >= 0 && y < HEIGHT && z >= 0 && z < SIZE;
    }

    private static int index(int x, int y, int z) {
        return (y * SIZE + z) * SIZE + x;
    }
}
