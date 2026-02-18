package com.example.mcwebsocket;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.UUID;

public class McWebSocketMod implements ClientModInitializer {

    private static McWebSocketServer wsServer;
    private static String currentToken;
    private int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        startServer();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (wsServer != null && wsServer.hasConnections() && client.player != null) {
                tickCounter++;
                if (tickCounter >= 40) {
                    tickCounter = 0;
                    String json = WorldDataCollector.collectData(client);
                    wsServer.broadcast(json);
                }
            }
        });
    }

    private void startServer() {
        if (wsServer != null) {
            stopServer();
        }
        try {
            currentToken = UUID.randomUUID().toString();
            wsServer = new McWebSocketServer(8765, currentToken);
            wsServer.setDaemon(true);
            wsServer.start();
            System.out.println("[MC-WebSocket] Server started on 127.0.0.1:8765");
            System.out.println("[MC-WebSocket] Auth token: " + currentToken);
        } catch (Exception e) {
            System.err.println("[MC-WebSocket] Failed to start server: " + e.getMessage());
            e.printStackTrace();
            wsServer = null;
        }
    }

    private void stopServer() {
        if (wsServer != null) {
            try {
                wsServer.stop(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            wsServer = null;
            currentToken = null;
        }
    }
}
