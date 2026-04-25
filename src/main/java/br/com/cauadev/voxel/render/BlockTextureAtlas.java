package br.com.cauadev.voxel.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;

public final class BlockTextureAtlas {
    private static final String[] TEXTURES = {
            "dirt",
            "grass_block_top",
            "grass_block_side",
            "stone",
            "water_still",
            "water_flow",
            "oak_log",
            "oak_log_top",
            "oak_leaves"
    };

    private final Map<String, Rectangle> uvs = new HashMap<>();
    private final Map<String, TextureRegion> regions = new HashMap<>();
    private final Array<Pixmap> waterFrames = new Array<>();
    private final Texture texture;
    private int waterAtlasX;
    private int waterAtlasY;
    private int waterFrameIndex;
    private float waterFrameTimer;

    public BlockTextureAtlas() {
        int tileSize = detectTileSize();
        int columns = 4;
        int rows = (int) Math.ceil(TEXTURES.length / (float) columns);
        Pixmap atlas = new Pixmap(columns * tileSize, rows * tileSize, Pixmap.Format.RGBA8888);
        atlas.setBlending(Pixmap.Blending.None);

        for (int i = 0; i < TEXTURES.length; i++) {
            String name = TEXTURES[i];
            Pixmap source = loadPixmap(name, tileSize);
            applyVanillaTint(source, name);
            if (!"water_still".equals(name) && !"water_flow".equals(name)) {
                forceAlpha(source, 255);
            }
            int x = (i % columns) * tileSize;
            int y = (i / columns) * tileSize;
            int frameSize = Math.min(source.getWidth(), source.getHeight());
            atlas.drawPixmap(source, 0, 0, frameSize, frameSize, x, y, tileSize, tileSize);
            if ("water_still".equals(name)) {
                waterAtlasX = x;
                waterAtlasY = y;
                buildWaterFrames(source, tileSize);
            }
            source.dispose();

            float inset = 0.5f;
            uvs.put(name, new Rectangle(
                    (x + inset) / atlas.getWidth(),
                    (y + inset) / atlas.getHeight(),
                    (tileSize - inset * 2f) / atlas.getWidth(),
                    (tileSize - inset * 2f) / atlas.getHeight()));
        }

        texture = new Texture(atlas);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        texture.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
        for (int i = 0; i < TEXTURES.length; i++) {
            String name = TEXTURES[i];
            int x = (i % columns) * tileSize;
            int y = (i / columns) * tileSize;
            regions.put(name, new TextureRegion(texture, x, y, tileSize, tileSize));
        }
        atlas.dispose();
    }

    public Texture getTexture() {
        return texture;
    }

    public Rectangle getUv(String name) {
        Rectangle uv = uvs.get(name);
        if (uv == null) {
            return uvs.get("dirt");
        }
        return uv;
    }

    public TextureRegion getRegion(String name) {
        TextureRegion region = regions.get(name);
        if (region == null) {
            return regions.get("dirt");
        }
        return region;
    }

    public void update(float delta) {
        if (waterFrames.size <= 1) {
            return;
        }
        waterFrameTimer += delta;
        if (waterFrameTimer < 0.12f) {
            return;
        }
        waterFrameTimer = 0f;
        waterFrameIndex = (waterFrameIndex + 1) % waterFrames.size;
        texture.draw(waterFrames.get(waterFrameIndex), waterAtlasX, waterAtlasY);
    }

    public void dispose() {
        for (Pixmap frame : waterFrames) {
            frame.dispose();
        }
        texture.dispose();
    }

    private static int detectTileSize() {
        FileHandle dirt = findTextureFile("dirt");
        if (!dirt.exists()) {
            return 16;
        }
        Pixmap pixmap = new Pixmap(dirt);
        int size = Math.min(pixmap.getWidth(), pixmap.getHeight());
        pixmap.dispose();
        return size;
    }

    private static Pixmap loadPixmap(String name, int tileSize) {
        if ("grass_block_side".equals(name)) {
            return loadGrassSide(tileSize);
        }
        FileHandle file = findTextureFile(name);
        if (file.exists()) {
            return new Pixmap(file);
        }
        Pixmap missing = new Pixmap(tileSize, tileSize, Pixmap.Format.RGBA8888);
        missing.setColor(1f, 0f, 1f, 1f);
        missing.fill();
        return missing;
    }

    private static Pixmap loadGrassSide(int tileSize) {
        FileHandle baseFile = findTextureFile("grass_block_side");
        if (!baseFile.exists()) {
            return loadMissing(tileSize);
        }

        Pixmap base = new Pixmap(baseFile);
        FileHandle overlayFile = findTextureFile("grass_block_side_overlay");
        if (!overlayFile.exists()) {
            return base;
        }

        Pixmap overlay = new Pixmap(overlayFile);
        applyTint(overlay, new Color(0.46f, 0.74f, 0.24f, 1f), 0.95f);
        base.setBlending(Pixmap.Blending.SourceOver);
        int frameSize = Math.min(overlay.getWidth(), overlay.getHeight());
        base.drawPixmap(overlay, 0, 0, frameSize, frameSize, 0, 0, Math.min(base.getWidth(), base.getHeight()), Math.min(base.getWidth(), base.getHeight()));
        overlay.dispose();
        return base;
    }

    private static Pixmap loadMissing(int tileSize) {
        Pixmap missing = new Pixmap(tileSize, tileSize, Pixmap.Format.RGBA8888);
        missing.setColor(1f, 0f, 1f, 1f);
        missing.fill();
        return missing;
    }

    private static void applyVanillaTint(Pixmap pixmap, String name) {
        if ("grass_block_top".equals(name)) {
            applyTint(pixmap, new Color(0.46f, 0.74f, 0.24f, 1f), 0.95f);
        } else if ("oak_leaves".equals(name)) {
            applyTint(pixmap, new Color(0.38f, 0.70f, 0.24f, 1f), 0.9f);
        } else if ("water_still".equals(name) || "water_flow".equals(name)) {
            applyTint(pixmap, new Color(0.25f, 0.46f, 0.90f, 1f), 0.78f);
            forceAlpha(pixmap, 176);
        }
    }

    private static void forceAlpha(Pixmap pixmap, int alpha) {
        for (int y = 0; y < pixmap.getHeight(); y++) {
            for (int x = 0; x < pixmap.getWidth(); x++) {
                int pixel = pixmap.getPixel(x, y);
                if ((pixel & 0xff) == 0) {
                    continue;
                }
                pixmap.drawPixel(x, y, (pixel & 0xffffff00) | clamp(alpha));
            }
        }
    }

    private static void applyTint(Pixmap pixmap, Color tint, float strength) {
        int tintR = Math.round(tint.r * 255f);
        int tintG = Math.round(tint.g * 255f);
        int tintB = Math.round(tint.b * 255f);

        for (int y = 0; y < pixmap.getHeight(); y++) {
            for (int x = 0; x < pixmap.getWidth(); x++) {
                int pixel = pixmap.getPixel(x, y);
                int r = (pixel >>> 24) & 0xff;
                int g = (pixel >>> 16) & 0xff;
                int b = (pixel >>> 8) & 0xff;
                int a = pixel & 0xff;
                if (a == 0) {
                    continue;
                }

                int luminance = (r * 30 + g * 59 + b * 11) / 100;
                int tintedR = Math.round(lerp(r, luminance * tintR / 255f, strength));
                int tintedG = Math.round(lerp(g, luminance * tintG / 255f, strength));
                int tintedB = Math.round(lerp(b, luminance * tintB / 255f, strength));
                pixmap.drawPixel(x, y, (clamp(tintedR) << 24) | (clamp(tintedG) << 16) | (clamp(tintedB) << 8) | a);
            }
        }
    }

    private void buildWaterFrames(Pixmap source, int tileSize) {
        int frameSize = Math.min(source.getWidth(), tileSize);
        int frameCount = Math.max(1, source.getHeight() / frameSize);
        for (int i = 0; i < frameCount; i++) {
            Pixmap frame = new Pixmap(tileSize, tileSize, Pixmap.Format.RGBA8888);
            frame.setBlending(Pixmap.Blending.None);
            frame.drawPixmap(source, 0, i * frameSize, frameSize, frameSize, 0, 0, tileSize, tileSize);
            waterFrames.add(frame);
        }
    }

    private static FileHandle findTextureFile(String name) {
        FileHandle modern = Gdx.files.internal("textures/block/" + name + ".png");
        if (modern.exists()) {
            return modern;
        }
        FileHandle assets = Gdx.files.internal("textures/assets/block/" + name + ".png");
        if (assets.exists()) {
            return assets;
        }
        return Gdx.files.internal("textures/blocks/" + name + ".png");
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
