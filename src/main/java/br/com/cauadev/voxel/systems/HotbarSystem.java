package br.com.cauadev.voxel.systems;

public final class HotbarSystem {
    private final InventorySystem inventory;

    public HotbarSystem(InventorySystem inventory) {
        this.inventory = inventory;
    }

    public void selectFromNumberKey(int keyCode) {
        int slot = keyCode - com.badlogic.gdx.Input.Keys.NUM_1;
        inventory.selectSlot(slot);
    }
}
