package br.com.cauadev.voxel.systems;

public final class HungerSystem {
    private final int maxHunger;
    private int hunger;

    public HungerSystem(int maxHunger) {
        this.maxHunger = maxHunger;
        this.hunger = maxHunger;
    }

    public int getMaxHunger() {
        return maxHunger;
    }

    public int getHunger() {
        return hunger;
    }

    public void consume(int amount) {
        hunger = Math.max(0, hunger - Math.max(0, amount));
    }
}
