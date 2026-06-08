package com.voting.server;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * Main server driver class managing the backbone TCP listener socket infrastructure.
 * Listens continuously for new socket attachments and balances traffic across isolated runtime threads.
 */
public class ServerApp {

    /**
     * Main runtime gate launching the multithreaded network infrastructure.
     *
     * @param args System line arguments (not used).
     * @throws Exception If socket binding fails due to port blocking or conflicts.
     */
    public static void main(String[] args) throws Exception {
        // Instantiating a fixed ServerSocket listening on port 12345
        ServerSocket server = new ServerSocket(12345);
        System.out.println("=== MULTI-THREADED VOTING SERVER ENGINE STARTING ON PORT 12345 ===");

        try {
            while (true) {
                // Blocks execution flow until an incoming connection handshake occurs
                Socket s = server.accept();
                System.out.println("Network handshakes success: Client spawned from " + s.getRemoteSocketAddress());

                // Implements Thread-Per-Client paradigm to handle concurrent clients seamlessly
                new Thread(new ClientHandler(s)).start();
            }
        } finally {
            if (!server.isClosed()) {
                server.close();
            }
        }
    }
}