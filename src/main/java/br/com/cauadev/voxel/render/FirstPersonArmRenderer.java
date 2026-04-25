package br.com.cauadev.voxel.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;

public final class FirstPersonArmRenderer implements Disposable {
    private final ModelBatch modelBatch = new ModelBatch();
    private final Model model;
    private final ModelInstance arm;
    private final Texture skinTexture;
    private final Vector3 right = new Vector3();
    private final Vector3 up = new Vector3();
    private final Vector3 forward = new Vector3();
    private final Vector3 armUp = new Vector3();
    private final Vector3 armRight = new Vector3();
    private final Vector3 armForward = new Vector3();
    private final Vector3 position = new Vector3();
    private final Matrix4 transform = new Matrix4();

    public FirstPersonArmRenderer() {
        FileHandle skin = findSkin();
        if (skin.exists()) {
            Pixmap armTexture = extractArmTexture(skin);
            skinTexture = new Texture(armTexture);
            armTexture.dispose();
            skinTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        } else {
            skinTexture = null;
        }

        Material material = new Material(ColorAttribute.createDiffuse(new Color(0.78f, 0.52f, 0.36f, 1f)));
        if (skinTexture != null) {
            material.set(TextureAttribute.createDiffuse(skinTexture));
        }

        ModelBuilder builder = new ModelBuilder();
        model = builder.createBox(0.28f, 0.78f, 0.28f, material,
                com.badlogic.gdx.graphics.VertexAttributes.Usage.Position
                        | com.badlogic.gdx.graphics.VertexAttributes.Usage.Normal
                        | com.badlogic.gdx.graphics.VertexAttributes.Usage.TextureCoordinates);
        arm = new ModelInstance(model);
    }

    public void render(Camera camera) {
        right.set(camera.direction).crs(camera.up).nor();
        up.set(camera.up).nor();
        forward.set(camera.direction).nor();
        position.set(camera.position)
                .mulAdd(forward, 0.72f)
                .mulAdd(right, 0.43f)
                .mulAdd(up, -0.46f);

        armUp.set(up).scl(0.55f).mulAdd(forward, 0.78f).mulAdd(right, -0.16f).nor();
        armRight.set(right).nor();
        armForward.set(armRight).crs(armUp).nor();
        transform.set(armRight, armUp, armForward, position);
        arm.transform.set(transform);

        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
        modelBatch.begin(camera);
        modelBatch.render(arm);
        modelBatch.end();
    }

    @Override
    public void dispose() {
        modelBatch.dispose();
        model.dispose();
        if (skinTexture != null) {
            skinTexture.dispose();
        }
    }

    private static FileHandle findSkin() {
        FileHandle wideSteve = Gdx.files.internal("textures/entity/player/wide/steve.png");
        if (wideSteve.exists()) {
            return wideSteve;
        }
        FileHandle assetsWideSteve = Gdx.files.internal("textures/assets/entity/player/wide/steve.png");
        if (assetsWideSteve.exists()) {
            return assetsWideSteve;
        }
        FileHandle slimSteve = Gdx.files.internal("textures/entity/player/slim/steve.png");
        if (slimSteve.exists()) {
            return slimSteve;
        }
        FileHandle assetsSlimSteve = Gdx.files.internal("textures/assets/entity/player/slim/steve.png");
        if (assetsSlimSteve.exists()) {
            return assetsSlimSteve;
        }
        FileHandle wideAlex = Gdx.files.internal("textures/entity/player/wide/alex.png");
        if (wideAlex.exists()) {
            return wideAlex;
        }
        return Gdx.files.internal("textures/assets/entity/player/wide/alex.png");
    }

    private static Pixmap extractArmTexture(FileHandle skin) {
        Pixmap source = new Pixmap(skin);
        Pixmap arm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        arm.setBlending(Pixmap.Blending.None);
        arm.setColor(0.78f, 0.52f, 0.36f, 1f);
        arm.fill();

        int skinWidth = source.getWidth();
        int skinHeight = source.getHeight();
        int scale = Math.max(1, skinWidth / 64);
        int sx = 44 * scale;
        int sy = 20 * scale;
        int sw = 4 * scale;
        int sh = 12 * scale;
        if (sx + sw <= skinWidth && sy + sh <= skinHeight) {
            arm.drawPixmap(source, sx, sy, sw, sh, 0, 0, 16, 16);
        }
        source.dispose();
        return arm;
    }
}
