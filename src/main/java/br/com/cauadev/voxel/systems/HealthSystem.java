package br.com.cauadev.voxel.systems;

public final class HealthSystem {
    private final int maxHealth;
    private int health;

    public HealthSystem(int maxHealth) {
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public void damage(int amount) {
        health = Math.max(0, health - Math.max(0, amount));
    }

    public void healFull() {
        health = maxHealth;
    }

    public boolean isDead() {
        return health <= 0;
    }
}
