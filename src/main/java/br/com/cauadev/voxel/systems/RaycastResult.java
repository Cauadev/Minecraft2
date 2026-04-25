package br.com.cauadev.voxel.systems;

import com.badlogic.gdx.math.Vector3;

public final class RaycastResult {
    private final int blockX;
    private final int blockY;
    private final int blockZ;
    private final int placeX;
    private final int placeY;
    private final int placeZ;

    public RaycastResult(int blockX, int blockY, int blockZ, int placeX, int placeY, int placeZ) {
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        this.placeX = placeX;
        this.placeY = placeY;
        this.placeZ = placeZ;
    }

    public Vector3 blockPosition() {
        return new Vector3(blockX, blockY, blockZ);
    }

    public Vector3 placePosition() {
        return new Vector3(placeX, placeY, placeZ);
    }

    public int getBlockX() {
        return blockX;
    }

    public int getBlockY() {
        return blockY;
    }

    public int getBlockZ() {
        return blockZ;
    }

    public int getPlaceX() {
        return placeX;
    }

    public int getPlaceY() {
        return placeY;
    }

    public int getPlaceZ() {
        return placeZ;
    }
}
