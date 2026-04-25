package br.com.cauadev.voxel.network;

public final class MultiplayerConfig {
    public static final int DEFAULT_PORT = 25565;

    private final MultiplayerMode mode;
    private final String host;
    private final int port;

    private MultiplayerConfig(MultiplayerMode mode, String host, int port) {
        this.mode = mode;
        this.host = host;
        this.port = port;
    }

    public static MultiplayerConfig singlePlayer() {
        return new MultiplayerConfig(MultiplayerMode.SINGLE_PLAYER, "127.0.0.1", DEFAULT_PORT);
    }

    public static MultiplayerConfig host() {
        return new MultiplayerConfig(MultiplayerMode.HOST, "127.0.0.1", DEFAULT_PORT);
    }

    public static MultiplayerConfig client(String address) {
        String trimmed = address == null || address.isBlank() ? "127.0.0.1" : address.trim();
        String host = trimmed;
        int port = DEFAULT_PORT;
        int separator = trimmed.lastIndexOf(':');
        if (separator > 0 && separator < trimmed.length() - 1) {
            host = trimmed.substring(0, separator);
            try {
                port = Integer.parseInt(trimmed.substring(separator + 1));
            } catch (NumberFormatException ignored) {
                port = DEFAULT_PORT;
            }
        }
        return new MultiplayerConfig(MultiplayerMode.CLIENT, host, port);
    }

    public MultiplayerMode getMode() {
        return mode;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public boolean isMultiplayer() {
        return mode != MultiplayerMode.SINGLE_PLAYER;
    }
}
