package br.com.cauadev.voxel.systems;

import br.com.cauadev.voxel.block.Block;
import br.com.cauadev.voxel.block.BlockRegistry;

public final class InventorySystem {
    private final BlockRegistry registry;
    private final byte[] hotbar = {
            BlockRegistry.DIRT,
            BlockRegistry.GRASS,
            BlockRegistry.STONE,
            BlockRegistry.WATER,
            BlockRegistry.OAK_LOG,
            BlockRegistry.OAK_LEAVES,
            BlockRegistry.AIR,
            BlockRegistry.AIR,
            BlockRegistry.AIR
    };
    private int selectedSlot;
    private boolean open;

    public InventorySystem(BlockRegistry registry) {
        this.registry = registry;
    }

    public int getSlotCount() {
        return hotbar.length;
    }

    public byte getBlockIdAt(int slot) {
        return hotbar[slot];
    }

    public Block getBlockAt(int slot) {
        return registry.get(hotbar[slot]);
    }

    public byte getSelectedBlockId() {
        return hotbar[selectedSlot];
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void selectSlot(int slot) {
        if (slot >= 0 && slot < hotbar.length) {
            selectedSlot = slot;
        }
    }

    public void selectRelative(int offset) {
        selectedSlot = Math.floorMod(selectedSlot + offset, hotbar.length);
    }

    public boolean isOpen() {
        return open;
    }

    public void toggleOpen() {
        open = !open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }
}
