package br.com.cauadev.voxel.world;

import br.com.cauadev.voxel.block.Block;
import br.com.cauadev.voxel.block.BlockRegistry;
import br.com.cauadev.voxel.render.BlockTextureAtlas;
import br.com.cauadev.voxel.util.Direction;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.FloatArray;

public final class ChunkMeshBuilder {
    private static final int FLOATS_PER_VERTEX = 8;

    private final World world;
    private final BlockTextureAtlas atlas;

    public ChunkMeshBuilder(World world, BlockTextureAtlas atlas) {
        this.world = world;
        this.atlas = atlas;
    }

    public Mesh build(Chunk chunk) {
        FloatArray vertices = new FloatArray(false, 8192);
        for (int x = 0; x < Chunk.SIZE; x++) {
            for (int y = 0; y < Chunk.HEIGHT; y++) {
                for (int z = 0; z < Chunk.SIZE; z++) {
                    byte blockId = chunk.getBlock(x, y, z);
                    Block block = world.getBlockRegistry().get(blockId);
                    if (block.isAir()) {
                        continue;
                    }
                    for (Direction direction : Direction.values()) {
                        int wx = chunk.getWorldX() + x;
                        int wz = chunk.getWorldZ() + z;
                        if (shouldRenderFace(blockId, wx + direction.x, y + direction.y, wz + direction.z)) {
                            Rectangle uv = atlas.getUv(block.getTexture(direction.blockFace));
                            addFace(vertices, wx, y, wz, direction, uv, blockId == BlockRegistry.WATER ? waterHeight(wx, y, wz) : 1f);
                        }
                    }
                }
            }
        }

        int vertexCount = vertices.size / FLOATS_PER_VERTEX;
        Mesh mesh = new Mesh(true, Math.max(1, vertexCount), 0,
                new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.Normal, 3, "a_normal"),
                new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, "a_texCoord0"));
        if (vertexCount > 0) {
            mesh.setVertices(vertices.items, 0, vertices.size);
        }
        return mesh;
    }

    private boolean shouldRenderFace(byte currentId, int neighborX, int neighborY, int neighborZ) {
        byte neighborId = world.getBlockId(neighborX, neighborY, neighborZ);
        if (currentId == BlockRegistry.WATER) {
            if (neighborId == BlockRegistry.WATER) {
                return false;
            }
            return neighborId == BlockRegistry.AIR || !world.getBlockRegistry().get(neighborId).isSolid();
        }
        if (neighborId == BlockRegistry.AIR) {
            return true;
        }
        Block neighbor = world.getBlockRegistry().get(neighborId);
        return !neighbor.isSolid();
    }

    private float waterHeight(int x, int y, int z) {
        if (world.isWater(x, y + 1, z)) {
            return 1f;
        }
        int level = world.getWaterLevel(x, y, z);
        return Math.max(0.22f, 0.92f - level * 0.09f);
    }

    private void addFace(FloatArray out, float x, float y, float z, Direction direction, Rectangle uv, float height) {
        float u0 = uv.x;
        float v0 = uv.y;
        float u1 = uv.x + uv.width;
        float v1 = uv.y + uv.height;
        float top = y + height;

        switch (direction) {
            case UP:
                vertex(out, x, top, z, direction, u0, v1);
                vertex(out, x + 1, top, z, direction, u1, v1);
                vertex(out, x + 1, top, z + 1, direction, u1, v0);
                vertex(out, x, top, z, direction, u0, v1);
                vertex(out, x + 1, top, z + 1, direction, u1, v0);
                vertex(out, x, top, z + 1, direction, u0, v0);
                break;
            case DOWN:
                vertex(out, x, y, z + 1, direction, u0, v1);
                vertex(out, x + 1, y, z + 1, direction, u1, v1);
                vertex(out, x + 1, y, z, direction, u1, v0);
                vertex(out, x, y, z + 1, direction, u0, v1);
                vertex(out, x + 1, y, z, direction, u1, v0);
                vertex(out, x, y, z, direction, u0, v0);
                break;
            case NORTH:
                vertex(out, x, y, z + 1, direction, u0, v1);
                vertex(out, x + 1, top, z + 1, direction, u1, v0);
                vertex(out, x + 1, y, z + 1, direction, u1, v1);
                vertex(out, x, y, z + 1, direction, u0, v1);
                vertex(out, x, top, z + 1, direction, u0, v0);
                vertex(out, x + 1, top, z + 1, direction, u1, v0);
                break;
            case SOUTH:
                vertex(out, x + 1, y, z, direction, u0, v1);
                vertex(out, x + 1, top, z, direction, u0, v0);
                vertex(out, x, top, z, direction, u1, v0);
                vertex(out, x + 1, y, z, direction, u0, v1);
                vertex(out, x, top, z, direction, u1, v0);
                vertex(out, x, y, z, direction, u1, v1);
                break;
            case EAST:
                vertex(out, x + 1, y, z + 1, direction, u0, v1);
                vertex(out, x + 1, top, z, direction, u1, v0);
                vertex(out, x + 1, y, z, direction, u1, v1);
                vertex(out, x + 1, y, z + 1, direction, u0, v1);
                vertex(out, x + 1, top, z + 1, direction, u0, v0);
                vertex(out, x + 1, top, z, direction, u1, v0);
                break;
            case WEST:
                vertex(out, x, y, z, direction, u0, v1);
                vertex(out, x, top, z, direction, u0, v0);
                vertex(out, x, top, z + 1, direction, u1, v0);
                vertex(out, x, y, z, direction, u0, v1);
                vertex(out, x, top, z + 1, direction, u1, v0);
                vertex(out, x, y, z + 1, direction, u1, v1);
                break;
        }
    }

    private static void vertex(FloatArray out, float x, float y, float z, Direction normal, float u, float v) {
        out.add(x);
        out.add(y);
        out.add(z);
        out.add(normal.x);
        out.add(normal.y);
        out.add(normal.z);
        out.add(u);
        out.add(v);
    }
}
