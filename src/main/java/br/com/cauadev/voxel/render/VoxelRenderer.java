package br.com.cauadev.voxel.render;

import br.com.cauadev.voxel.world.Chunk;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector3;

public final class VoxelRenderer {
    private final World world;
    private final BlockTextureAtlas atlas;
    private final ShaderProgram shader;
    private final Vector3 lightDirection = new Vector3(-0.45f, -1f, -0.35f).nor();

    public VoxelRenderer(World world, BlockTextureAtlas atlas) {
        this.world = world;
        this.atlas = atlas;
        ShaderProgram.pedantic = false;
        shader = new ShaderProgram(vertexShader(), fragmentShader());
        if (!shader.isCompiled()) {
            throw new IllegalStateException("Erro compilando shader voxel: " + shader.getLog());
        }
    }

    public void render(Camera camera) {
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);

        atlas.getTexture().bind(0);
        shader.bind();
        shader.setUniformMatrix("u_projViewTrans", camera.combined);
        shader.setUniformi("u_texture", 0);
        shader.setUniformf("u_lightDir", lightDirection);
        shader.setUniformf("u_ambient", 0.42f);

        for (Chunk chunk : world.getChunkManager().getLoadedChunks()) {
            Mesh mesh = chunk.getMesh();
            if (mesh != null && mesh.getNumVertices() > 0) {
                mesh.render(shader, GL20.GL_TRIANGLES);
            }
        }
    }

    public void dispose() {
        shader.dispose();
    }

    private static String vertexShader() {
        return """
                attribute vec3 a_position;
                attribute vec3 a_normal;
                attribute vec2 a_texCoord0;
                uniform mat4 u_projViewTrans;
                varying vec3 v_normal;
                varying vec2 v_texCoords;
                void main() {
                    v_normal = a_normal;
                    v_texCoords = a_texCoord0;
                    gl_Position = u_projViewTrans * vec4(a_position, 1.0);
                }
                """;
    }

    private static String fragmentShader() {
        return """
                #ifdef GL_ES
                precision mediump float;
                #endif
                varying vec3 v_normal;
                varying vec2 v_texCoords;
                uniform sampler2D u_texture;
                uniform vec3 u_lightDir;
                uniform float u_ambient;
                void main() {
                    vec4 texel = texture2D(u_texture, v_texCoords);
                    if (texel.a < 0.1) {
                        discard;
                    }
                    float diffuse = max(dot(normalize(v_normal), normalize(-u_lightDir)), 0.0);
                    float light = clamp(u_ambient + diffuse * 0.58, 0.0, 1.0);
                    gl_FragColor = vec4(texel.rgb * light, texel.a);
                }
                """;
    }
}
