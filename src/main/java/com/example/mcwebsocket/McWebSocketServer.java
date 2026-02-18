package com.example.mcwebsocket;

import org.java_websocket.WebSocket;
import org.java_websocket.drafts.Draft;
import org.java_websocket.exceptions.InvalidDataException;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.handshake.ServerHandshakeBuilder;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

public class McWebSocketServer extends WebSocketServer {

    private final String token;

    public McWebSocketServer(int port, String token) {
        super(new InetSocketAddress("127.0.0.1", port));
        this.token = token;
        setReuseAddr(true);
    }

    @Override
    public ServerHandshakeBuilder onWebsocketHandshakeReceivedAsServer(
            WebSocket conn, Draft draft, ClientHandshake request
    ) throws InvalidDataException {
        ServerHandshakeBuilder builder = super.onWebsocketHandshakeReceivedAsServer(conn, draft, request);

        String clientToken = request.getFieldValue("Authorization");
        if (!token.equals(clientToken)) {
            throw new InvalidDataException(403, "Invalid token");
        }

        return builder;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        // Client connected
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        // Client disconnected
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // Incoming messages are not handled
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        // Errors are silently ignored to prevent data leakage
    }

    @Override
    public void onStart() {
        // Server ready
    }

    public boolean hasConnections() {
        return !getConnections().isEmpty();
    }
}
