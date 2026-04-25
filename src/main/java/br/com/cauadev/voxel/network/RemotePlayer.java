package br.com.cauadev.voxel.network;

import com.badlogic.gdx.math.Vector3;

public final class RemotePlayer {
    private final int id;
    private final String name;
    private final Vector3 position = new Vector3();
    private final Vector3 direction = new Vector3(0f, 0f, -1f);
    private int health = 20;
    private int ping;

    public RemotePlayer(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Vector3 getPosition() {
        return position;
    }

    public Vector3 getDirection() {
        return direction;
    }

    public int getHealth() {
        return health;
    }

    public int getPing() {
        return ping;
    }

    public void setPing(int ping) {
        this.ping = Math.max(0, ping);
    }

    public void setState(float x, float y, float z, float dirX, float dirY, float dirZ, int health) {
        position.set(x, y, z);
        direction.set(dirX, dirY, dirZ);
        if (direction.len2() < 0.0001f) {
            direction.set(0f, 0f, -1f);
        } else {
            direction.nor();
        }
        this.health = health;
    }
}
