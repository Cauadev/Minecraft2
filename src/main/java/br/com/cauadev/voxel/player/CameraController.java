package br.com.cauadev.voxel.player;

import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

public final class CameraController {
    private static final float MOUSE_SENSITIVITY = 0.12f;

    private final PerspectiveCamera camera;
    private float yaw = 25f;
    private float pitch = -8f;

    public CameraController(PerspectiveCamera camera) {
        this.camera = camera;
        updateDirection();
    }

    public void look(float deltaX, float deltaY) {
        yaw += deltaX * MOUSE_SENSITIVITY;
        pitch = MathUtils.clamp(pitch - deltaY * MOUSE_SENSITIVITY, -89f, 89f);
        updateDirection();
    }

    public void updatePosition(Vector3 feetPosition, float eyeHeight) {
        camera.position.set(feetPosition.x, feetPosition.y + eyeHeight, feetPosition.z);
        camera.update();
    }

    private void updateDirection() {
        float cosPitch = MathUtils.cosDeg(pitch);
        camera.direction.set(
                MathUtils.sinDeg(yaw) * cosPitch,
                MathUtils.sinDeg(pitch),
                -MathUtils.cosDeg(yaw) * cosPitch).nor();
        camera.up.set(Vector3.Y);
        camera.update();
    }
}
