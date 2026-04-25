package br.com.cauadev.voxel.systems;

import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;

public final class RaycastSystem {
    private static final float STEP = 0.05f;

    private final Vector3 sample = new Vector3();

    public RaycastResult raycast(Camera camera, World world, float range) {
        Ray ray = new Ray(camera.position, camera.direction);
        int previousX = MathUtils.floor(ray.origin.x);
        int previousY = MathUtils.floor(ray.origin.y);
        int previousZ = MathUtils.floor(ray.origin.z);

        for (float distance = 0f; distance <= range; distance += STEP) {
            sample.set(ray.direction).scl(distance).add(ray.origin);
            int x = MathUtils.floor(sample.x);
            int y = MathUtils.floor(sample.y);
            int z = MathUtils.floor(sample.z);
            byte blockId = world.getBlockId(x, y, z);
            if (blockId != BlockRegistry.AIR) {
                return new RaycastResult(x, y, z, previousX, previousY, previousZ);
            }
            previousX = x;
            previousY = y;
            previousZ = z;
        }
        return null;
    }
}
