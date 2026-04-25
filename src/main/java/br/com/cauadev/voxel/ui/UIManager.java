package br.com.cauadev.voxel.ui;

import br.com.cauadev.voxel.block.Block;
import br.com.cauadev.voxel.block.BlockFace;
import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.network.NetworkManager;
import br.com.cauadev.voxel.network.RemotePlayer;
import br.com.cauadev.voxel.render.BlockTextureAtlas;
import br.com.cauadev.voxel.systems.HealthSystem;
import br.com.cauadev.voxel.systems.HungerSystem;
import br.com.cauadev.voxel.systems.InventorySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public final class UIManager {
    private final Stage stage;
    private final HudActor hudActor;
    private final HudTextures textures;

    public UIManager(InventorySystem inventory, HealthSystem health, HungerSystem hunger, BlockTextureAtlas blockAtlas, NetworkManager networkManager) {
        this.stage = new Stage(new ScreenViewport());
        this.textures = new HudTextures();
        this.hudActor = new HudActor(inventory, health, hunger, blockAtlas, textures, networkManager);
        stage.addActor(hudActor);
    }

    public Stage getStage() {
        return stage;
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        hudActor.setBounds(0f, 0f, width, height);
    }

    public void dispose() {
        stage.dispose();
        textures.dispose();
    }

    private static final class HudActor extends Actor {
        private static final float SCALE = 3f;
        private static final float SLOT_STEP = 20f * SCALE;
        private static final float HOTBAR_WIDTH = 182f * SCALE;
        private static final float HOTBAR_HEIGHT = 22f * SCALE;
        private static final float SLOT_SIZE = 16f * SCALE;

        private final InventorySystem inventory;
        private final HealthSystem health;
        private final HungerSystem hunger;
        private final BlockTextureAtlas blockAtlas;
        private final HudTextures textures;
        private final NetworkManager networkManager;
        private final Array<Rectangle> hotbarSlots = new Array<>();
        private final Array<Rectangle> inventorySlots = new Array<>();

        HudActor(InventorySystem inventory, HealthSystem health, HungerSystem hunger, BlockTextureAtlas blockAtlas, HudTextures textures, NetworkManager networkManager) {
            this.inventory = inventory;
            this.health = health;
            this.hunger = hunger;
            this.blockAtlas = blockAtlas;
            this.textures = textures;
            this.networkManager = networkManager;
            setBounds(0f, 0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            addListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    return selectSlotAt(x, y);
                }
            });
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            batch.setColor(Color.WHITE);
            updateSlotBounds();
            drawVitals(batch);
            drawHotbar(batch);
            drawCrosshair(batch);
            if (inventory.isOpen()) {
                drawInventory(batch);
            }
            if (Gdx.input.isKeyPressed(Input.Keys.TAB)) {
                drawPlayerList(batch);
            }
        }

        private void drawHotbar(Batch batch) {
            float x = (getWidth() - HOTBAR_WIDTH) * 0.5f;
            float y = 18f;
            batch.draw(textures.hotbar, x, y, HOTBAR_WIDTH, HOTBAR_HEIGHT);

            int selected = inventory.getSelectedSlot();
            if (selected >= 0 && selected < inventory.getSlotCount()) {
                Rectangle slot = hotbarSlots.get(selected);
                batch.draw(textures.hotbarSelection, slot.x - 6f, slot.y - 6f, 24f * SCALE, 24f * SCALE);
            }

            for (int i = 0; i < inventory.getSlotCount(); i++) {
                drawBlockIcon(batch, inventory.getBlockIdAt(i), hotbarSlots.get(i));
            }
        }

        private void drawVitals(Batch batch) {
            float hotbarX = (getWidth() - HOTBAR_WIDTH) * 0.5f;
            float hotbarTop = 18f + HOTBAR_HEIGHT;
            float rowY = hotbarTop + 10f;
            float iconSize = 9f * SCALE;

            for (int i = 0; i < 10; i++) {
                float x = hotbarX + i * 8f * SCALE;
                batch.draw(textures.heartContainer, x, rowY, iconSize, iconSize);
                int value = health.getHealth() - i * 2;
                if (value >= 2) {
                    batch.draw(textures.heartFull, x, rowY, iconSize, iconSize);
                } else if (value == 1) {
                    batch.draw(textures.heartHalf, x, rowY, iconSize, iconSize);
                }
            }

            for (int i = 0; i < 10; i++) {
                float x = hotbarX + HOTBAR_WIDTH - iconSize - i * 8f * SCALE;
                batch.draw(textures.foodEmpty, x, rowY, iconSize, iconSize);
                int value = hunger.getHunger() - i * 2;
                if (value >= 2) {
                    batch.draw(textures.foodFull, x, rowY, iconSize, iconSize);
                } else if (value == 1) {
                    batch.draw(textures.foodHalf, x, rowY, iconSize, iconSize);
                }
            }
        }

        private void drawCrosshair(Batch batch) {
            float size = 15f * 2f;
            batch.draw(textures.crosshair, (getWidth() - size) * 0.5f, (getHeight() - size) * 0.5f, size, size);
        }

        private void drawInventory(Batch batch) {
            float panelWidth = 176f * SCALE;
            float panelHeight = 86f * SCALE;
            float panelX = (getWidth() - panelWidth) * 0.5f;
            float panelY = (getHeight() - panelHeight) * 0.5f;

            batch.setColor(0.12f, 0.12f, 0.12f, 0.92f);
            batch.draw(textures.white, panelX, panelY, panelWidth, panelHeight);
            batch.setColor(Color.WHITE);

            for (int i = 0; i < inventorySlots.size; i++) {
                Rectangle slot = inventorySlots.get(i);
                batch.draw(textures.slot, slot.x - 3f, slot.y - 3f, 22f * SCALE, 22f * SCALE);
                if (i == inventory.getSelectedSlot()) {
                    batch.draw(textures.slotHighlight, slot.x - 3f, slot.y - 3f, 22f * SCALE, 22f * SCALE);
                }
                drawBlockIcon(batch, inventory.getBlockIdAt(i), slot);
            }
        }

        private void drawPlayerList(Batch batch) {
            int remoteCount = networkManager.getRemotePlayers().size();
            float panelWidth = 300f;
            float rowHeight = 24f;
            float panelHeight = 54f + rowHeight * (remoteCount + 1);
            float x = (getWidth() - panelWidth) * 0.5f;
            float y = getHeight() - panelHeight - 34f;

            batch.setColor(0f, 0f, 0f, 0.62f);
            batch.draw(textures.white, x, y, panelWidth, panelHeight);
            batch.setColor(Color.WHITE);

            textures.font.setColor(Color.WHITE);
            textures.font.draw(batch, "Players online", x + 14f, y + panelHeight - 16f);
            textures.font.setColor(0.75f, 0.85f, 1f, 1f);
            textures.font.draw(batch, networkManager.getStatus(), x + 14f, y + panelHeight - 34f);

            float rowY = y + panelHeight - 58f;
            textures.font.setColor(Color.WHITE);
            textures.font.draw(batch, "Voce", x + 18f, rowY);
            textures.font.draw(batch, networkManager.getLocalPing() + " ms", x + panelWidth - 74f, rowY);
            rowY -= rowHeight;

            for (RemotePlayer player : networkManager.getRemotePlayers()) {
                textures.font.setColor(player.getHealth() > 0 ? Color.WHITE : Color.LIGHT_GRAY);
                textures.font.draw(batch, player.getName(), x + 18f, rowY);
                textures.font.draw(batch, player.getPing() + " ms", x + panelWidth - 74f, rowY);
                rowY -= rowHeight;
            }
            batch.setColor(Color.WHITE);
        }

        private void drawBlockIcon(Batch batch, byte blockId, Rectangle slot) {
            if (blockId == BlockRegistry.AIR) {
                return;
            }
            Block block = inventory.getBlockAt(indexOfSlot(slot));
            TextureRegion region = blockAtlas.getRegion(block.getTexture(BlockFace.TOP));
            float padding = 2f * SCALE;
            batch.draw(region, slot.x + padding, slot.y + padding, SLOT_SIZE - padding * 2f, SLOT_SIZE - padding * 2f);
        }

        private int indexOfSlot(Rectangle slot) {
            for (int i = 0; i < hotbarSlots.size; i++) {
                if (hotbarSlots.get(i) == slot) {
                    return i;
                }
            }
            for (int i = 0; i < inventorySlots.size; i++) {
                if (inventorySlots.get(i) == slot) {
                    return i;
                }
            }
            return 0;
        }

        private boolean selectSlotAt(float x, float y) {
            updateSlotBounds();
            for (int i = 0; i < hotbarSlots.size; i++) {
                if (hotbarSlots.get(i).contains(x, y)) {
                    inventory.selectSlot(i);
                    return true;
                }
            }
            if (inventory.isOpen()) {
                for (int i = 0; i < inventorySlots.size; i++) {
                    if (inventorySlots.get(i).contains(x, y)) {
                        inventory.selectSlot(i);
                        return true;
                    }
                }
            }
            return inventory.isOpen();
        }

        private void updateSlotBounds() {
            hotbarSlots.clear();
            inventorySlots.clear();
            float hotbarX = (getWidth() - HOTBAR_WIDTH) * 0.5f;
            float hotbarY = 18f;
            for (int i = 0; i < inventory.getSlotCount(); i++) {
                hotbarSlots.add(new Rectangle(hotbarX + 3f * SCALE + i * SLOT_STEP, hotbarY + 3f * SCALE, SLOT_SIZE, SLOT_SIZE));
            }

            float startX = (getWidth() - inventory.getSlotCount() * SLOT_STEP) * 0.5f;
            float y = (getHeight() - 86f * SCALE) * 0.5f + 28f * SCALE;
            for (int i = 0; i < inventory.getSlotCount(); i++) {
                inventorySlots.add(new Rectangle(startX + i * SLOT_STEP, y, SLOT_SIZE, SLOT_SIZE));
            }
        }
    }

    private static final class HudTextures implements Disposable {
        private final Array<Texture> owned = new Array<>();
        private final TextureRegion hotbar = load("textures/gui/sprites/hud/hotbar.png");
        private final TextureRegion hotbarSelection = load("textures/gui/sprites/hud/hotbar_selection.png");
        private final TextureRegion slot = load("textures/gui/sprites/container/slot.png");
        private final TextureRegion slotHighlight = load("textures/gui/sprites/container/slot_highlight_front.png");
        private final TextureRegion crosshair = load("textures/gui/sprites/hud/crosshair.png");
        private final TextureRegion heartContainer = load("textures/gui/sprites/hud/heart/container.png");
        private final TextureRegion heartFull = load("textures/gui/sprites/hud/heart/full.png");
        private final TextureRegion heartHalf = load("textures/gui/sprites/hud/heart/half.png");
        private final TextureRegion foodEmpty = load("textures/gui/sprites/hud/food_empty.png");
        private final TextureRegion foodFull = load("textures/gui/sprites/hud/food_full.png");
        private final TextureRegion foodHalf = load("textures/gui/sprites/hud/food_half.png");
        private final TextureRegion white = createWhite();
        private final BitmapFont font = new BitmapFont();

        private TextureRegion load(String path) {
            FileHandle file = findTexture(path);
            Texture texture;
            if (file.exists()) {
                texture = new Texture(file);
            } else {
                Pixmap missing = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
                missing.setColor(1f, 0f, 1f, 1f);
                missing.fill();
                texture = new Texture(missing);
                missing.dispose();
            }
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            owned.add(texture);
            return new TextureRegion(texture);
        }

        private FileHandle findTexture(String path) {
            FileHandle file = Gdx.files.internal(path);
            if (file.exists()) {
                return file;
            }
            if (path.startsWith("textures/")) {
                FileHandle assets = Gdx.files.internal("textures/assets/" + path.substring("textures/".length()));
                if (assets.exists()) {
                    return assets;
                }
            }
            return file;
        }

        private TextureRegion createWhite() {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            Texture texture = new Texture(pixmap);
            pixmap.dispose();
            owned.add(texture);
            return new TextureRegion(texture);
        }

        @Override
        public void dispose() {
            for (Texture texture : owned) {
                texture.dispose();
            }
            font.dispose();
        }
    }
}
