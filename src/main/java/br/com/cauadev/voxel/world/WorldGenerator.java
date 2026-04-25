package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.util.Noise;

public final class WorldGenerator {
    public static final int SEA_LEVEL = 20;

    private final Noise terrainNoise;
    private final Noise detailNoise;
    private final BiomeGenerator biomeGenerator;

    public WorldGenerator(long seed, BiomeGenerator biomeGenerator) {
        this.terrainNoise = new Noise(seed);
        this.detailNoise = new Noise(seed ^ 0x7F4A7C15L);
        this.biomeGenerator = biomeGenerator;
    }

    public void generate(Chunk chunk) {
        int[][] heights = new int[Chunk.SIZE][Chunk.SIZE];
        Biome[][] biomes = new Biome[Chunk.SIZE][Chunk.SIZE];

        for (int lx = 0; lx < Chunk.SIZE; lx++) {
            for (int lz = 0; lz < Chunk.SIZE; lz++) {
                int wx = chunk.getWorldX() + lx;
                int wz = chunk.getWorldZ() + lz;
                Biome biome = biomeGenerator.getBiome(wx, wz);
                int height = terrainHeight(wx, wz, biome);
                heights[lx][lz] = height;
                biomes[lx][lz] = biome;
                fillColumn(chunk, lx, lz, height, biome);
            }
        }

        for (int lx = 1; lx < Chunk.SIZE - 1; lx++) {
            for (int lz = 1; lz < Chunk.SIZE - 1; lz++) {
                Biome biome = biomes[lx][lz];
                int wx = chunk.getWorldX() + lx;
                int wz = chunk.getWorldZ() + lz;
                int height = heights[lx][lz];
                if (height > SEA_LEVEL + 1 && detailNoise.randomUnit(wx, wz, 42) < biome.getTreeDensity()) {
                    placeTree(chunk, lx, height + 1, lz, wx, wz);
                }
            }
        }
    }

    private int terrainHeight(int worldX, int worldZ, Biome biome) {
        float continental = terrainNoise.fractal(worldX, worldZ, 4, 0.018f, 0.5f);
        float hills = terrainNoise.fractal(worldX + 800f, worldZ - 250f, 3, 0.045f, 0.45f) * 0.35f;
        int height = Math.round(biome.getBaseHeight() + (continental + hills) * biome.getHeightVariation());
        if (biome.isWaterRich()) {
            height = Math.min(height, SEA_LEVEL - 2 + Math.round(continental * 2f));
        }
        return Math.max(4, Math.min(Chunk.HEIGHT - 8, height));
    }

    private void fillColumn(Chunk chunk, int x, int z, int height, Biome biome) {
        for (int y = 0; y < Chunk.HEIGHT; y++) {
            if (y > height) {
                if (y <= SEA_LEVEL && (biome.isWaterRich() || height < SEA_LEVEL - 1)) {
                    chunk.setBlock(x, y, z, BlockRegistry.WATER);
                }
                continue;
            }

            if (y == height && y >= SEA_LEVEL - 1) {
                chunk.setBlock(x, y, z, biome.getSurfaceBlock());
            } else if (y > height - 4) {
                chunk.setBlock(x, y, z, BlockRegistry.DIRT);
            } else {
                chunk.setBlock(x, y, z, BlockRegistry.STONE);
            }
        }
    }

    private void placeTree(Chunk chunk, int x, int y, int z, int worldX, int worldZ) {
        int trunkHeight = 4 + Math.round(detailNoise.randomUnit(worldX, worldZ, 73) * 2f);
        for (int i = 0; i < trunkHeight && y + i < Chunk.HEIGHT; i++) {
            chunk.setBlock(x, y + i, z, BlockRegistry.OAK_LOG);
        }

        int leafCenter = y + trunkHeight;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -2; dy <= 1; dy++) {
                    int lx = x + dx;
                    int ly = leafCenter + dy;
                    int lz = z + dz;
                    int distance = Math.abs(dx) + Math.abs(dz) + Math.max(0, Math.abs(dy) - 1);
                    if (distance <= 3 && chunk.getBlock(lx, ly, lz) == BlockRegistry.AIR) {
                        chunk.setBlock(lx, ly, lz, BlockRegistry.OAK_LEAVES);
                    }
                }
            }
        }
    }
}
