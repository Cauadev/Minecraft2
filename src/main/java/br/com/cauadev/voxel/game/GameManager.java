package br.com.cauadev.voxel.game;

import br.com.cauadev.voxel.network.MultiplayerConfig;
import br.com.cauadev.voxel.network.NetworkManager;
import br.com.cauadev.voxel.player.PlayerController;
import br.com.cauadev.voxel.render.BlockTextureAtlas;
import br.com.cauadev.voxel.systems.FallDamageSystem;
import br.com.cauadev.voxel.systems.HealthSystem;
import br.com.cauadev.voxel.systems.HotbarSystem;
import br.com.cauadev.voxel.systems.HungerSystem;
import br.com.cauadev.voxel.systems.InventorySystem;
import br.com.cauadev.voxel.systems.RaycastSystem;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.graphics.PerspectiveCamera;

public final class GameManager {
    private final BlockTextureAtlas textureAtlas;
    private final World world;
    private final HealthSystem healthSystem;
    private final HungerSystem hungerSystem;
    private final InventorySystem inventorySystem;
    private final HotbarSystem hotbarSystem;
    private final FallDamageSystem fallDamageSystem;
    private final RaycastSystem raycastSystem;
    private final PlayerController playerController;
    private final NetworkManager networkManager;
    private final PerspectiveCamera camera;

    public GameManager(BlockTextureAtlas textureAtlas, PerspectiveCamera camera, MultiplayerConfig multiplayerConfig) {
        this.camera = camera;
        this.textureAtlas = textureAtlas;
        this.world = new World(textureAtlas, 987654321L);
        this.healthSystem = new HealthSystem(20);
        this.hungerSystem = new HungerSystem(20);
        this.inventorySystem = new InventorySystem(world.getBlockRegistry());
        this.hotbarSystem = new HotbarSystem(inventorySystem);
        this.fallDamageSystem = new FallDamageSystem();
        this.raycastSystem = new RaycastSystem();
        this.playerController = new PlayerController(world, camera, healthSystem, fallDamageSystem);
        this.networkManager = new NetworkManager(multiplayerConfig, world, healthSystem);
    }

    public BlockTextureAtlas getTextureAtlas() {
        return textureAtlas;
    }

    public World getWorld() {
        return world;
    }

    public HealthSystem getHealthSystem() {
        return healthSystem;
    }

    public HungerSystem getHungerSystem() {
        return hungerSystem;
    }

    public InventorySystem getInventorySystem() {
        return inventorySystem;
    }

    public HotbarSystem getHotbarSystem() {
        return hotbarSystem;
    }

    public RaycastSystem getRaycastSystem() {
        return raycastSystem;
    }

    public PlayerController getPlayerController() {
        return playerController;
    }

    public NetworkManager getNetworkManager() {
        return networkManager;
    }

    public void update(float delta, boolean mouseCaptured) {
        playerController.update(delta, mouseCaptured);
        com.badlogic.gdx.math.Vector3 knockback = networkManager.consumePendingKnockback();
        if (knockback != null) {
            playerController.applyKnockback(knockback);
        }
        networkManager.update(delta, playerController.getPosition(), camera.direction);
        world.update(playerController.getPosition(), delta);
    }

    public void dispose() {
        networkManager.close();
        world.dispose();
    }
}
