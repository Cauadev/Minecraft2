package br.com.cauadev.voxel.network;

import br.com.cauadev.voxel.systems.HealthSystem;
import br.com.cauadev.voxel.world.World;
import com.badlogic.gdx.math.Vector3;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class NetworkManager implements AutoCloseable {
    private final MultiplayerConfig config;
    private final World world;
    private final HealthSystem localHealth;
    private final Map<Integer, RemotePlayer> remotePlayers = new ConcurrentHashMap<>();
    private MultiplayerServer server;
    private MultiplayerClient client;
    private int localId = -1;
    private String roomAddress = "";
    private String status = "Singleplayer";
    private float stateTimer;
    private float pingTimer;
    private long lastPingSentAt;
    private int localPing;
    private Vector3 pendingKnockback = new Vector3();

    public NetworkManager(MultiplayerConfig config, World world, HealthSystem localHealth) {
        this.config = config;
        this.world = world;
        this.localHealth = localHealth;
        start();
    }

    private void start() {
        if (!config.isMultiplayer()) {
            return;
        }
        try {
            if (config.getMode() == MultiplayerMode.HOST) {
                server = new MultiplayerServer(config.getPort());
                server.start();
                roomAddress = localAddress() + ":" + config.getPort();
                status = "Sala aberta: " + roomAddress;
            }
            client = new MultiplayerClient(config.getHost(), config.getPort());
            client.connect("Player" + (config.getMode() == MultiplayerMode.HOST ? "Host" : "Client"));
            if (config.getMode() == MultiplayerMode.CLIENT) {
                roomAddress = config.getHost() + ":" + config.getPort();
                status = "Conectando em " + roomAddress;
            }
        } catch (IOException exception) {
            status = "Erro multiplayer: " + exception.getMessage();
            close();
        }
    }

    public void update(float delta, Vector3 position, Vector3 direction) {
        if (client == null) {
            return;
        }

        String message;
        while ((message = client.poll()) != null) {
            handle(message);
        }

        stateTimer += delta;
        if (stateTimer >= 0.05f && client.isConnected()) {
            stateTimer = 0f;
            client.send("STATE " + position.x + " " + position.y + " " + position.z + " "
                    + direction.x + " " + direction.y + " " + direction.z + " " + localHealth.getHealth() + " " + localPing);
        }
        pingTimer += delta;
        if (pingTimer >= 1f && client.isConnected()) {
            pingTimer = 0f;
            lastPingSentAt = System.currentTimeMillis();
            client.send("PING " + lastPingSentAt);
        }
    }

    public void sendBlockChange(int x, int y, int z, byte blockId) {
        if (client != null && client.isConnected()) {
            client.send("BLOCK " + x + " " + y + " " + z + " " + Byte.toUnsignedInt(blockId));
        }
    }

    public void sendHit(int targetId, Vector3 direction) {
        if (client != null && client.isConnected()) {
            Vector3 knock = new Vector3(direction.x, 0f, direction.z);
            if (knock.len2() < 0.001f) {
                knock.set(0f, 0f, -1f);
            } else {
                knock.nor();
            }
            client.send("HIT " + targetId + " " + knock.x + " " + knock.y + " " + knock.z);
        }
    }

    public Vector3 consumePendingKnockback() {
        if (pendingKnockback.len2() < 0.0001f) {
            return null;
        }
        Vector3 knockback = new Vector3(pendingKnockback);
        pendingKnockback.setZero();
        return knockback;
    }

    public Collection<RemotePlayer> getRemotePlayers() {
        return Collections.unmodifiableCollection(remotePlayers.values());
    }

    public String getRoomAddress() {
        return roomAddress;
    }

    public String getStatus() {
        return status;
    }

    public int getLocalId() {
        return localId;
    }

    public int getLocalPing() {
        return localPing;
    }

    private void handle(String line) {
        String[] parts = line.split(" ");
        if (parts.length == 0) {
            return;
        }
        switch (parts[0]) {
            case "WELCOME":
                if (parts.length >= 2) {
                    localId = (int) parse(parts[1], localId);
                    status = config.getMode() == MultiplayerMode.HOST ? "Sala aberta: " + roomAddress : "Conectado em " + roomAddress;
                }
                break;
            case "SPAWN":
                if (parts.length >= 7) {
                    int id = (int) parse(parts[1], -1);
                    if (id != localId) {
                        RemotePlayer player = remotePlayers.computeIfAbsent(id, key -> new RemotePlayer(key, parts[2]));
                        player.setState(parse(parts[3], 0f), parse(parts[4], 0f), parse(parts[5], 0f), 0f, 0f, -1f, (int) parse(parts[6], 20));
                        if (parts.length >= 8) {
                            player.setPing((int) parse(parts[7], 0));
                        }
                    }
                }
                break;
            case "DESPAWN":
                if (parts.length >= 2) {
                    remotePlayers.remove((int) parse(parts[1], -1));
                }
                break;
            case "STATE":
                if (parts.length >= 9) {
                    int id = (int) parse(parts[1], -1);
                    if (id != localId) {
                        RemotePlayer player = remotePlayers.computeIfAbsent(id, key -> new RemotePlayer(key, "Player" + key));
                        player.setState(parse(parts[2], 0f), parse(parts[3], 0f), parse(parts[4], 0f),
                                parse(parts[5], 0f), parse(parts[6], 0f), parse(parts[7], -1f), (int) parse(parts[8], 20));
                        if (parts.length >= 10) {
                            player.setPing((int) parse(parts[9], 0));
                        }
                    }
                }
                break;
            case "BLOCK":
                if (parts.length >= 5) {
                    world.setBlock((int) parse(parts[1], 0), (int) parse(parts[2], 0), (int) parse(parts[3], 0), (byte) ((int) parse(parts[4], 0)));
                }
                break;
            case "HURT":
                if (parts.length >= 7) {
                    int targetId = (int) parse(parts[1], -1);
                    int damage = (int) parse(parts[2], 0);
                    if (targetId == localId) {
                        localHealth.damage(damage);
                        pendingKnockback.add(parse(parts[3], 0f), parse(parts[4], 0f), parse(parts[5], 0f));
                    } else {
                        RemotePlayer player = remotePlayers.get(targetId);
                        if (player != null) {
                            Vector3 pos = player.getPosition();
                            Vector3 dir = player.getDirection();
                            player.setState(pos.x, pos.y, pos.z, dir.x, dir.y, dir.z, (int) parse(parts[6], player.getHealth()));
                        }
                    }
                }
                break;
            case "PONG":
                if (parts.length >= 2) {
                    long sentAt = (long) parse(parts[1], lastPingSentAt);
                    localPing = (int) Math.max(0L, System.currentTimeMillis() - sentAt);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void close() {
        if (client != null) {
            client.close();
            client = null;
        }
        if (server != null) {
            server.close();
            server = null;
        }
    }

    private static float parse(String value, float fallback) {
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static String localAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException exception) {
            return "127.0.0.1";
        }
    }
}
