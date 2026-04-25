package br.com.cauadev.voxel.world;

public final class Biome {
    private final BiomeType type;
    private final byte surfaceBlock;
    private final int baseHeight;
    private final int heightVariation;
    private final float treeDensity;
    private final boolean waterRich;

    public Biome(BiomeType type, byte surfaceBlock, int baseHeight, int heightVariation, float treeDensity, boolean waterRich) {
        this.type = type;
        this.surfaceBlock = surfaceBlock;
        this.baseHeight = baseHeight;
        this.heightVariation = heightVariation;
        this.treeDensity = treeDensity;
        this.waterRich = waterRich;
    }

    public BiomeType getType() {
        return type;
    }

    public byte getSurfaceBlock() {
        return surfaceBlock;
    }

    public int getBaseHeight() {
        return baseHeight;
    }

    public int getHeightVariation() {
        return heightVariation;
    }

    public float getTreeDensity() {
        return treeDensity;
    }

    public boolean isWaterRich() {
        return waterRich;
    }
}
