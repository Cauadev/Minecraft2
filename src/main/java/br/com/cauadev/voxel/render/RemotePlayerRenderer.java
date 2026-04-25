package br.com.cauadev.voxel.render;

import br.com.cauadev.voxel.network.RemotePlayer;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class RemotePlayerRenderer implements Disposable {
    private final ModelBatch modelBatch = new ModelBatch();
    private final Model model;
    private final Map<Integer, ModelInstance> instances = new HashMap<>();
    private final Matrix4 transform = new Matrix4();
    private final Vector3 position = new Vector3();

    public RemotePlayerRenderer() {
        ModelBuilder builder = new ModelBuilder();
        Material material = new Material(ColorAttribute.createDiffuse(new Color(0.15f, 0.58f, 0.92f, 1f)));
        model = builder.createBox(0.65f, 1.8f, 0.65f, material,
                com.badlogic.gdx.graphics.VertexAttributes.Usage.Position
                        | com.badlogic.gdx.graphics.VertexAttributes.Usage.Normal);
    }

    public void render(Camera camera, Collection<RemotePlayer> players) {
        modelBatch.begin(camera);
        for (RemotePlayer player : players) {
            ModelInstance instance = instances.computeIfAbsent(player.getId(), id -> new ModelInstance(model));
            position.set(player.getPosition()).add(0f, 0.9f, 0f);
            float yaw = (float) Math.toDegrees(Math.atan2(player.getDirection().x, -player.getDirection().z));
            transform.idt().translate(position).rotate(Vector3.Y, yaw);
            instance.transform.set(transform);
            modelBatch.render(instance);
        }
        modelBatch.end();
    }

    @Override
    public void dispose() {
        modelBatch.dispose();
        model.dispose();
    }
}
