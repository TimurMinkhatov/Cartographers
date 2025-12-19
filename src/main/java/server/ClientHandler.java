package server;

import common.Message;
import utils.JSONUtils;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;

public class ClientHandler implements Runnable {
    private Socket socket;
    private GameServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String playerName;
    private GameSession session;

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            String json;
            while ((json = in.readLine()) != null) {
                Message msg = JSONUtils.fromJson(json, Message.class);
                processMessage(msg);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processMessage(Message msg) {
        switch (msg.getType()) {
            case CONNECT:
                playerName = (String) msg.getData().get("name");
                System.out.println("Player name received: " + playerName);
                server.onPlayerConnected(this);
                break;
            case PLACE_SHAPE:
                if (session != null) {
                    session.handlePlaceShape(this, (Map<String, Object>) msg.getData());
                }
                break;
            default:
                break;
        }
    }

    public void sendMessage(Message msg) {
        String json = JSONUtils.toJson(msg);
        System.out.println("Sending to " + playerName + ": " + json.substring(0, Math.min(100, json.length())) + "...");
        out.println(json);
    }

    public String getPlayerName() { return playerName; }
    public void setSession(GameSession session) { this.session = session; }
}