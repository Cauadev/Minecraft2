package br.com.cauadev.voxel.screens;

import br.com.cauadev.voxel.VoxelGame;
import br.com.cauadev.voxel.block.Block;
import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.game.GameManager;
import br.com.cauadev.voxel.network.MultiplayerConfig;
import br.com.cauadev.voxel.network.RemotePlayer;
import br.com.cauadev.voxel.player.PlayerController;
import br.com.cauadev.voxel.render.BlockTextureAtlas;
import br.com.cauadev.voxel.render.FirstPersonArmRenderer;
import br.com.cauadev.voxel.render.RemotePlayerRenderer;
import br.com.cauadev.voxel.render.VoxelRenderer;
import br.com.cauadev.voxel.systems.InventorySystem;
import br.com.cauadev.voxel.systems.RaycastResult;
import br.com.cauadev.voxel.ui.UIManager;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.math.Vector3;

public final class GameScreen extends ScreenAdapter {
    private static final float INTERACTION_RANGE = 6f;

    private final VoxelGame game;
    private final PerspectiveCamera camera;
    private final Environment environment;
    private final BlockTextureAtlas textureAtlas;
    private final GameManager gameManager;
    private final VoxelRenderer renderer;
    private final RemotePlayerRenderer remotePlayerRenderer;
    private final FirstPersonArmRenderer armRenderer;
    private final UIManager uiManager;
    private final InputAdapter inputAdapter;

    public GameScreen(VoxelGame game) {
        this(game, MultiplayerConfig.singlePlayer());
    }

    public GameScreen(VoxelGame game, MultiplayerConfig multiplayerConfig) {
        this.game = game;
        this.camera = new PerspectiveCamera(75f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        this.camera.near = 0.05f;
        this.camera.far = 420f;

        this.environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.42f, 0.44f, 0.46f, 1f));
        environment.add(new DirectionalLight().set(Color.WHITE, -0.45f, -1f, -0.35f));

        this.textureAtlas = new BlockTextureAtlas();
        this.gameManager = new GameManager(textureAtlas, camera, multiplayerConfig);
        this.renderer = new VoxelRenderer(gameManager.getWorld(), textureAtlas);
        this.remotePlayerRenderer = new RemotePlayerRenderer();
        this.armRenderer = new FirstPersonArmRenderer();
        this.uiManager = new UIManager(gameManager.getInventorySystem(), gameManager.getHealthSystem(), gameManager.getHungerSystem(), textureAtlas, gameManager.getNetworkManager());
        this.inputAdapter = new GameInputAdapter();
        Gdx.input.setInputProcessor(new InputMultiplexer(uiManager.getStage(), inputAdapter));
        Gdx.input.setCursorCatched(true);
    }

    @Override
    public void render(float delta) {
        InventorySystem inventory = gameManager.getInventorySystem();
        boolean mouseCaptured = Gdx.input.isCursorCatched() && !inventory.isOpen();
        gameManager.update(Math.min(delta, 1f / 30f), mouseCaptured);
        textureAtlas.update(delta);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(0.54f, 0.72f, 0.92f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        renderer.render(camera);
        remotePlayerRenderer.render(camera, gameManager.getNetworkManager().getRemotePlayers());
        armRenderer.render(camera);
        uiManager.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        uiManager.resize(width, height);
    }

    @Override
    public void dispose() {
        uiManager.dispose();
        armRenderer.dispose();
        remotePlayerRenderer.dispose();
        renderer.dispose();
        gameManager.dispose();
        textureAtlas.dispose();
    }

    private final class GameInputAdapter extends InputAdapter {
        @Override
        public boolean keyDown(int keycode) {
            InventorySystem inventory = gameManager.getInventorySystem();
            if (keycode == Input.Keys.ESCAPE) {
                if (inventory.isOpen()) {
                    inventory.setOpen(false);
                    Gdx.input.setCursorCatched(true);
                } else {
                    game.setScreen(new MainMenuScreen(game));
                    GameScreen.this.dispose();
                }
                return true;
            }
            if (keycode == Input.Keys.E) {
                inventory.toggleOpen();
                Gdx.input.setCursorCatched(!inventory.isOpen());
                return true;
            }
            if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_9) {
                gameManager.getHotbarSystem().selectFromNumberKey(keycode);
                return true;
            }
            return false;
        }

        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            InventorySystem inventory = gameManager.getInventorySystem();
            if (inventory.isOpen()) {
                return false;
            }
            if (!Gdx.input.isCursorCatched()) {
                Gdx.input.setCursorCatched(true);
                return true;
            }
            if (button == Input.Buttons.LEFT) {
                if (!hitRemotePlayer()) {
                    breakSelectedBlock();
                }
                return true;
            }
            if (button == Input.Buttons.RIGHT) {
                placeSelectedBlock();
                return true;
            }
            return false;
        }

        @Override
        public boolean scrolled(float amountX, float amountY) {
            InventorySystem inventory = gameManager.getInventorySystem();
            if (inventory.isOpen()) {
                return false;
            }
            inventory.selectRelative(amountY > 0f ? 1 : -1);
            return true;
        }
    }

    private void breakSelectedBlock() {
        World world = gameManager.getWorld();
        RaycastResult hit = gameManager.getRaycastSystem().raycast(camera, world, INTERACTION_RANGE);
        if (hit == null) {
            return;
        }
        Block block = world.getBlock(hit.getBlockX(), hit.getBlockY(), hit.getBlockZ());
        if (block.isBreakable()) {
            world.setBlock(hit.getBlockX(), hit.getBlockY(), hit.getBlockZ(), BlockRegistry.AIR);
            gameManager.getNetworkManager().sendBlockChange(hit.getBlockX(), hit.getBlockY(), hit.getBlockZ(), BlockRegistry.AIR);
        }
    }

    private void placeSelectedBlock() {
        World world = gameManager.getWorld();
        InventorySystem inventory = gameManager.getInventorySystem();
        PlayerController player = gameManager.getPlayerController();
        RaycastResult hit = gameManager.getRaycastSystem().raycast(camera, world, INTERACTION_RANGE);
        if (hit == null) {
            return;
        }

        byte selectedBlockId = inventory.getSelectedBlockId();
        Block selectedBlock = world.getBlockRegistry().get(selectedBlockId);
        byte hitBlockId = world.getBlockId(hit.getBlockX(), hit.getBlockY(), hit.getBlockZ());
        int x = hitBlockId == BlockRegistry.WATER ? hit.getBlockX() : hit.getPlaceX();
        int y = hitBlockId == BlockRegistry.WATER ? hit.getBlockY() : hit.getPlaceY();
        int z = hitBlockId == BlockRegistry.WATER ? hit.getBlockZ() : hit.getPlaceZ();
        byte targetBlockId = world.getBlockId(x, y, z);
        boolean replaceable = targetBlockId == BlockRegistry.AIR || targetBlockId == BlockRegistry.WATER;
        if (!selectedBlock.isPlaceable() || !replaceable || player.intersectsBody(x, y, z)) {
            return;
        }
        world.setBlock(x, y, z, selectedBlockId);
        gameManager.getNetworkManager().sendBlockChange(x, y, z, selectedBlockId);
    }

    private boolean hitRemotePlayer() {
        RemotePlayer target = findRemoteTarget();
        if (target == null) {
            return false;
        }
        gameManager.getNetworkManager().sendHit(target.getId(), camera.direction);
        return true;
    }

    private RemotePlayer findRemoteTarget() {
        Vector3 origin = camera.position;
        Vector3 direction = camera.direction;
        RemotePlayer best = null;
        float bestDistance = Float.MAX_VALUE;
        for (RemotePlayer player : gameManager.getNetworkManager().getRemotePlayers()) {
            float hitDistance = intersectsPlayer(origin, direction, player);
            if (hitDistance >= 0f && hitDistance < bestDistance) {
                bestDistance = hitDistance;
                best = player;
            }
        }
        return best;
    }

    private float intersectsPlayer(Vector3 origin, Vector3 direction, RemotePlayer player) {
        Vector3 pos = player.getPosition();
        for (float distance = 0f; distance <= 4.2f; distance += 0.08f) {
            float x = origin.x + direction.x * distance;
            float y = origin.y + direction.y * distance;
            float z = origin.z + direction.z * distance;
            if (x >= pos.x - 0.38f && x <= pos.x + 0.38f
                    && y >= pos.y && y <= pos.y + 1.9f
                    && z >= pos.z - 0.38f && z <= pos.z + 0.38f) {
                return distance;
            }
        }
        return -1f;
    }
}
