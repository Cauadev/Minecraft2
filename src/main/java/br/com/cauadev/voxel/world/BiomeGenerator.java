package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.util.Noise;

public final class BiomeGenerator {
    private final Noise climateNoise;

    private final Biome plains = new Biome(BiomeType.PLAINS, BlockRegistry.GRASS, 22, 5, 0.015f, false);
    private final Biome forest = new Biome(BiomeType.FOREST, BlockRegistry.GRASS, 25, 8, 0.09f, false);
    private final Biome lake = new Biome(BiomeType.LAKE, BlockRegistry.DIRT, 16, 3, 0.004f, true);

    public BiomeGenerator(long seed) {
        this.climateNoise = new Noise(seed ^ 0x544D2A19L);
    }

    public Biome getBiome(int worldX, int worldZ) {
        float moisture = climateNoise.fractal(worldX + 5000f, worldZ - 3000f, 3, 0.006f, 0.55f);
        float lowland = climateNoise.fractal(worldX - 2000f, worldZ + 7000f, 2, 0.0045f, 0.5f);
        if (lowland < -0.28f && moisture > -0.1f) {
            return lake;
        }
        if (moisture > 0.1f) {
            return forest;
        }
        return plains;
    }
}
