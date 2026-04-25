package br.com.cauadev.voxel.util;

import br.com.cauadev.voxel.block.BlockFace;

public enum Direction {
    UP(0, 1, 0, BlockFace.TOP),
    DOWN(0, -1, 0, BlockFace.BOTTOM),
    NORTH(0, 0, 1, BlockFace.SIDE),
    SOUTH(0, 0, -1, BlockFace.SIDE),
    EAST(1, 0, 0, BlockFace.SIDE),
    WEST(-1, 0, 0, BlockFace.SIDE);

    public final int x;
    public final int y;
    public final int z;
    public final BlockFace blockFace;

    Direction(int x, int y, int z, BlockFace blockFace) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.blockFace = blockFace;
    }
}
