package server;

import common.Config;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class GameServer {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private GameSession session;
    private int connectedPlayers = 0;

    public void start() {
        try {
            serverSocket = new ServerSocket(Config.PORT);
            System.out.println("Server started on port " + Config.PORT);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this);
                clients.add(handler);
                new Thread(handler).start();
                System.out.println("Client connected: " + clientSocket);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void onPlayerConnected(ClientHandler handler) {
        connectedPlayers++;
        System.out.println("Player connected: " + handler.getPlayerName() + " (Total: " + connectedPlayers + ")");
        if (connectedPlayers == 2 && session == null) {
            session = new GameSession(clients.get(0), clients.get(1));
            session.startGame();
        }
    }
}