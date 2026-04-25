package br.com.cauadev.voxel.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BlockRegistry {
    public static final byte AIR = 0;
    public static final byte DIRT = 1;
    public static final byte GRASS = 2;
    public static final byte STONE = 3;
    public static final byte WATER = 4;
    public static final byte OAK_LOG = 5;
    public static final byte OAK_LEAVES = 6;

    private final List<Block> blocks = new ArrayList<>();

    public BlockRegistry() {
        registerDefaults();
    }

    private void registerDefaults() {
        register(new Block(AIR, "Ar", BlockType.AIR, null, null, null, false, false, false));
        register(new Block(DIRT, "Terra", BlockType.SOIL, "dirt", "dirt", "dirt", true, true, true));
        register(new Block(GRASS, "Grama", BlockType.SOIL, "grass_block_top", "grass_block_side", "dirt", true, true, true));
        register(new Block(STONE, "Pedra", BlockType.STONE, "stone", "stone", "stone", true, true, true));
        register(new Block(WATER, "Agua", BlockType.LIQUID, "water_still", "water_flow", "water_still", false, false, true));
        register(new Block(OAK_LOG, "Madeira", BlockType.WOOD, "oak_log_top", "oak_log", "oak_log_top", true, true, true));
        register(new Block(OAK_LEAVES, "Folha", BlockType.FOLIAGE, "oak_leaves", "oak_leaves", "oak_leaves", true, true, true));
    }

    public void register(Block block) {
        while (blocks.size() <= Byte.toUnsignedInt(block.getId())) {
            blocks.add(null);
        }
        blocks.set(Byte.toUnsignedInt(block.getId()), block);
    }

    public Block get(byte id) {
        int index = Byte.toUnsignedInt(id);
        if (index < 0 || index >= blocks.size() || blocks.get(index) == null) {
            return blocks.get(AIR);
        }
        return blocks.get(index);
    }

    public List<Block> all() {
        return Collections.unmodifiableList(blocks);
    }
}
