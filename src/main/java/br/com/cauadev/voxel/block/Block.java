package br.com.cauadev.voxel.block;

public final class Block {
    private final byte id;
    private final String name;
    private final BlockType type;
    private final String topTexture;
    private final String sideTexture;
    private final String bottomTexture;
    private final boolean solid;
    private final boolean breakable;
    private final boolean placeable;

    public Block(int id, String name, BlockType type, String topTexture, String sideTexture, String bottomTexture,
                 boolean solid, boolean breakable, boolean placeable) {
        this.id = (byte) id;
        this.name = name;
        this.type = type;
        this.topTexture = topTexture;
        this.sideTexture = sideTexture;
        this.bottomTexture = bottomTexture;
        this.solid = solid;
        this.breakable = breakable;
        this.placeable = placeable;
    }

    public byte getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BlockType getType() {
        return type;
    }

    public String getTexture(BlockFace face) {
        if (face == BlockFace.TOP) {
            return topTexture;
        }
        if (face == BlockFace.BOTTOM) {
            return bottomTexture;
        }
        return sideTexture;
    }

    public boolean isAir() {
        return id == BlockRegistry.AIR;
    }

    public boolean isSolid() {
        return solid;
    }

    public boolean isBreakable() {
        return breakable;
    }

    public boolean isPlaceable() {
        return placeable;
    }
}
