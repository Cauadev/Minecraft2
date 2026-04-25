package br.com.cauadev.voxel.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class MultiplayerClient implements AutoCloseable {
    private final String host;
    private final int port;
    private final Queue<String> incoming = new ConcurrentLinkedQueue<>();
    private volatile boolean connected;
    private Socket socket;
    private PrintWriter writer;

    public MultiplayerClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect(String playerName) throws IOException {
        socket = new Socket(host, port);
        socket.setTcpNoDelay(true);
        writer = new PrintWriter(socket.getOutputStream(), true);
        connected = true;
        Thread readerThread = new Thread(this::readLoop, "voxel-multiplayer-client");
        readerThread.setDaemon(true);
        readerThread.start();
        send("HELLO " + playerName);
    }

    private void readLoop() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                incoming.offer(line);
            }
        } catch (IOException ignored) {
        } finally {
            connected = false;
        }
    }

    public String poll() {
        return incoming.poll();
    }

    public void send(String message) {
        if (writer != null && connected) {
            writer.println(message);
        }
    }

    public boolean isConnected() {
        return connected;
    }

    @Override
    public void close() {
        connected = false;
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}
