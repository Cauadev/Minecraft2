package br.com.cauadev.voxel.systems;

public final class FallDamageSystem {
    private static final float SAFE_FALL_DISTANCE = 4f;

    public void applyLandingDamage(float fallStartY, float landingY, HealthSystem healthSystem) {
        float distance = fallStartY - landingY;
        if (distance < SAFE_FALL_DISTANCE) {
            return;
        }
        int damage = Math.max(1, Math.round((distance - SAFE_FALL_DISTANCE + 1f) * 2f));
        healthSystem.damage(damage);
    }
}
