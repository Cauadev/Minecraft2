package br.com.cauadev.voxel.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class MultiplayerServer implements AutoCloseable {
    private final int port;
    private final AtomicInteger nextId = new AtomicInteger(1);
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public MultiplayerServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        acceptThread = new Thread(this::acceptLoop, "voxel-multiplayer-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);
                int id = nextId.getAndIncrement();
                ClientHandler handler = new ClientHandler(id, socket);
                clients.put(id, handler);
                handler.start();
            } catch (IOException exception) {
                if (running) {
                    exception.printStackTrace();
                }
            }
        }
    }

    private void broadcast(String message) {
        for (ClientHandler client : clients.values()) {
            client.send(message);
        }
    }

    private void broadcastExcept(int ignoredId, String message) {
        for (ClientHandler client : clients.values()) {
            if (client.id != ignoredId) {
                client.send(message);
            }
        }
    }

    @Override
    public void close() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
        for (ClientHandler client : clients.values()) {
            client.close();
        }
        clients.clear();
    }

    private final class ClientHandler implements AutoCloseable {
        private final int id;
        private final Socket socket;
        private final List<String> pendingUntilHello = new ArrayList<>();
        private PrintWriter writer;
        private String name = "Player";
        private float x;
        private float y;
        private float z;
        private float dirX;
        private float dirY;
        private float dirZ = -1f;
        private int health = 20;
        private int ping;

        private ClientHandler(int id, Socket socket) {
            this.id = id;
            this.socket = socket;
        }

        private void start() {
            Thread thread = new Thread(this::readLoop, "voxel-client-" + id);
            thread.setDaemon(true);
            thread.start();
        }

        private void readLoop() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                writer = new PrintWriter(socket.getOutputStream(), true);
                String line;
                while ((line = reader.readLine()) != null) {
                    handle(line);
                }
            } catch (IOException ignored) {
            } finally {
                clients.remove(id);
                broadcast("DESPAWN " + id);
                close();
            }
        }

        private void handle(String line) {
            String[] parts = line.split(" ");
            if (parts.length == 0) {
                return;
            }
            switch (parts[0]) {
                case "HELLO":
                    name = parts.length > 1 ? sanitize(parts[1]) : "Player" + id;
                    send("WELCOME " + id);
                    for (ClientHandler other : clients.values()) {
                        if (other.id != id) {
                            send(other.spawnLine());
                        }
                    }
                    broadcastExcept(id, spawnLine());
                    flushPending();
                    break;
                case "STATE":
                    if (parts.length >= 8) {
                        x = parse(parts[1], x);
                        y = parse(parts[2], y);
                        z = parse(parts[3], z);
                        dirX = parse(parts[4], dirX);
                        dirY = parse(parts[5], dirY);
                        dirZ = parse(parts[6], dirZ);
                        health = Math.round(parse(parts[7], health));
                        if (parts.length >= 9) {
                            ping = Math.round(parse(parts[8], ping));
                        }
                        broadcastExcept(id, "STATE " + id + " " + x + " " + y + " " + z + " " + dirX + " " + dirY + " " + dirZ + " " + health + " " + ping);
                    }
                    break;
                case "BLOCK":
                    broadcastExcept(id, line);
                    break;
                case "HIT":
                    if (parts.length >= 5) {
                        int targetId = (int) parse(parts[1], -1);
                        ClientHandler target = clients.get(targetId);
                        if (target != null) {
                            float knockX = parse(parts[2], 0f) * 7f;
                            float knockY = Math.max(2.8f, parse(parts[3], 0f) * 2f + 2.8f);
                            float knockZ = parse(parts[4], 0f) * 7f;
                            target.health = Math.max(0, target.health - 4);
                            broadcast("HURT " + targetId + " 4 " + knockX + " " + knockY + " " + knockZ + " " + target.health);
                        }
                    }
                    break;
                case "PING":
                    if (parts.length >= 2) {
                        send("PONG " + parts[1]);
                    }
                    break;
                default:
                    break;
            }
        }

        private String spawnLine() {
            return "SPAWN " + id + " " + name + " " + x + " " + y + " " + z + " " + health + " " + ping;
        }

        private void send(String message) {
            if (writer == null) {
                pendingUntilHello.add(message);
                return;
            }
            writer.println(message);
        }

        private void flushPending() {
            for (String message : pendingUntilHello) {
                writer.println(message);
            }
            pendingUntilHello.clear();
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static String sanitize(String value) {
        String cleaned = value.replaceAll("[^A-Za-z0-9_-]", "");
        if (cleaned.isBlank()) {
            return "Player";
        }
        return cleaned.substring(0, Math.min(16, cleaned.length()));
    }

    private static float parse(String value, float fallback) {
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
