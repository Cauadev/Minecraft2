package br.com.cauadev.voxel.player;

import br.com.cauadev.voxel.systems.FallDamageSystem;
import br.com.cauadev.voxel.systems.HealthSystem;
import br.com.cauadev.voxel.world.Chunk;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

public final class PlayerController {
    private static final float HEIGHT = 1.8f;
    private static final float EYE_HEIGHT = 1.62f;
    private static final float SNEAK_EYE_HEIGHT = 1.34f;
    private static final float RADIUS = 0.3f;
    private static final float MOVE_SPEED = 6f;
    private static final float SPRINT_SPEED = 9f;
    private static final float SNEAK_SPEED = 2.2f;
    private static final float SWIM_SPEED = 3.2f;
    private static final float JUMP_SPEED = 8.2f;
    private static final float GRAVITY = -24f;
    private static final float WATER_GRAVITY = -3.5f;
    private static final float SWIM_UP_SPEED = 3.8f;
    private static final float SWIM_DOWN_SPEED = -3.0f;

    private final World world;
    private final PerspectiveCamera camera;
    private final CameraController cameraController;
    private final HealthSystem healthSystem;
    private final FallDamageSystem fallDamageSystem;
    private final Vector3 position;
    private final Vector3 velocity = new Vector3();
    private final Vector3 desiredMove = new Vector3();
    private final Vector3 forward = new Vector3();
    private final Vector3 right = new Vector3();

    private boolean onGround;
    private boolean wasOnGround = true;
    private boolean sprinting;
    private float fallStartY;

    public PlayerController(World world, PerspectiveCamera camera, HealthSystem healthSystem, FallDamageSystem fallDamageSystem) {
        this.world = world;
        this.camera = camera;
        this.cameraController = new CameraController(camera);
        this.healthSystem = healthSystem;
        this.fallDamageSystem = fallDamageSystem;
        this.position = world.findSafeSpawn();
        this.fallStartY = position.y;
        cameraController.updatePosition(position, EYE_HEIGHT);
    }

    public void update(float delta, boolean mouseCaptured) {
        if (mouseCaptured) {
            cameraController.look(Gdx.input.getDeltaX(), Gdx.input.getDeltaY());
        }

        desiredMove.setZero();
        boolean inWater = isInWater();
        boolean forwardPressed = Gdx.input.isKeyPressed(Input.Keys.W);
        boolean sneakPressed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        boolean sneaking = sneakPressed && !inWater;
        boolean ctrlPressed = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);

        if (!forwardPressed || sneaking || inWater || Gdx.input.isKeyPressed(Input.Keys.S)) {
            sprinting = false;
        } else if (ctrlPressed) {
            sprinting = true;
        }

        forward.set(camera.direction.x, 0f, camera.direction.z);
        if (forward.len2() < 0.0001f) {
            forward.set(0f, 0f, -1f);
        } else {
            forward.nor();
        }
        right.set(forward).crs(Vector3.Y).nor();

        if (forwardPressed) {
            desiredMove.add(forward);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            desiredMove.sub(forward);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            desiredMove.add(right);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            desiredMove.sub(right);
        }
        if (desiredMove.len2() > 0f) {
            float speed = inWater ? SWIM_SPEED : (sneaking ? SNEAK_SPEED : (sprinting ? SPRINT_SPEED : MOVE_SPEED));
            desiredMove.nor().scl(speed);
        }

        velocity.x = desiredMove.x;
        velocity.z = desiredMove.z;
        if (inWater) {
            velocity.y += WATER_GRAVITY * delta;
            velocity.y *= 0.88f;
            if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
                velocity.y = SWIM_UP_SPEED;
            } else if (sneakPressed) {
                velocity.y = SWIM_DOWN_SPEED;
            }
            fallStartY = position.y;
        } else if (onGround && Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            velocity.y = JUMP_SPEED;
            onGround = false;
            fallStartY = position.y;
        } else {
            velocity.y += GRAVITY * delta;
        }

        wasOnGround = onGround;
        onGround = false;
        boolean keepSneakGround = sneaking && wasOnGround;
        moveAxis(velocity.x * delta, 0f, 0f, keepSneakGround);
        moveAxis(0f, velocity.y * delta, 0f);
        moveAxis(0f, 0f, velocity.z * delta, keepSneakGround);

        if (!inWater && !wasOnGround && onGround) {
            fallDamageSystem.applyLandingDamage(fallStartY, position.y, healthSystem);
        }
        if (!onGround && wasOnGround) {
            fallStartY = position.y;
        }
        if (!onGround && position.y > fallStartY) {
            fallStartY = position.y;
        }

        if (position.y < -10f || healthSystem.isDead()) {
            respawn();
        }

        cameraController.updatePosition(position, sneaking ? SNEAK_EYE_HEIGHT : EYE_HEIGHT);
    }

    public boolean intersectsBody(int blockX, int blockY, int blockZ) {
        float minX = position.x - RADIUS;
        float maxX = position.x + RADIUS;
        float minY = position.y;
        float maxY = position.y + HEIGHT;
        float minZ = position.z - RADIUS;
        float maxZ = position.z + RADIUS;

        return maxX > blockX && minX < blockX + 1f
                && maxY > blockY && minY < blockY + 1f
                && maxZ > blockZ && minZ < blockZ + 1f;
    }

    public Vector3 getPosition() {
        return position;
    }

    public PerspectiveCamera getCamera() {
        return camera;
    }

    public void applyKnockback(Vector3 knockback) {
        velocity.add(knockback);
        onGround = false;
        fallStartY = Math.max(fallStartY, position.y);
    }

    public void respawn() {
        position.set(world.findSafeSpawn());
        velocity.setZero();
        healthSystem.healFull();
        onGround = false;
        wasOnGround = false;
        fallStartY = position.y;
    }

    private void moveAxis(float dx, float dy, float dz) {
        moveAxis(dx, dy, dz, false);
    }

    private void moveAxis(float dx, float dy, float dz, boolean preventEdgeFall) {
        if (dx == 0f && dy == 0f && dz == 0f) {
            return;
        }
        Vector3 next = new Vector3(position.x + dx, position.y + dy, position.z + dz);
        if (preventEdgeFall && (dx != 0f || dz != 0f) && !hasSupportBelow(next)) {
            return;
        }
        if (canOccupy(next)) {
            position.set(next);
            return;
        }

        if (dy < 0f) {
            onGround = true;
        }
        if (dy != 0f) {
            velocity.y = 0f;
        }
    }

    private boolean canOccupy(Vector3 feet) {
        if (feet.y < 0 || feet.y + HEIGHT >= Chunk.HEIGHT) {
            return false;
        }

        int minX = MathUtils.floor(feet.x - RADIUS);
        int maxX = MathUtils.floor(feet.x + RADIUS);
        int minY = MathUtils.floor(feet.y);
        int maxY = MathUtils.floor(feet.y + HEIGHT - 0.01f);
        int minZ = MathUtils.floor(feet.z - RADIUS);
        int maxZ = MathUtils.floor(feet.z + RADIUS);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (world.isSolid(x, y, z)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean hasSupportBelow(Vector3 feet) {
        float y = feet.y - 0.08f;
        int blockY = MathUtils.floor(y);
        int minX = MathUtils.floor(feet.x - RADIUS);
        int maxX = MathUtils.floor(feet.x + RADIUS);
        int minZ = MathUtils.floor(feet.z - RADIUS);
        int maxZ = MathUtils.floor(feet.z + RADIUS);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (world.isSolid(x, blockY, z)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isInWater() {
        int minX = MathUtils.floor(position.x - RADIUS);
        int maxX = MathUtils.floor(position.x + RADIUS);
        int minY = MathUtils.floor(position.y);
        int maxY = MathUtils.floor(position.y + HEIGHT - 0.01f);
        int minZ = MathUtils.floor(position.z - RADIUS);
        int maxZ = MathUtils.floor(position.z + RADIUS);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (world.isWater(x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
