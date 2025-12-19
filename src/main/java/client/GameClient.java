package client;

import common.*;
import utils.JSONUtils;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class GameClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameWindow window;
    private String playerName;

    public void connect() {
        try {
            socket = new Socket(Config.SERVER_HOST, Config.PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            window = new GameWindow(this);
            window.setVisible(true);
            new Thread(this::receiveMessages).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendConnect(String name) {
        playerName = name;
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        Message msg = new Message(Message.MessageType.CONNECT, data);
        sendMessage(msg);
    }

    public void sendPlaceShape(int[][] field) {
        Map<String, Object> data = new HashMap<>();
        data.put("field", field);
        Message msg = new Message(Message.MessageType.PLACE_SHAPE, data);
        sendMessage(msg);
    }

    private void sendMessage(Message msg) {
        String json = JSONUtils.toJson(msg);
        out.println(json);
    }

    private void receiveMessages() {
        try {
            String json;
            while ((json = in.readLine()) != null) {
                System.out.println("Received JSON: " + json.substring(0, Math.min(150, json.length())));
                Message msg = JSONUtils.fromJson(json, Message.class);
                System.out.println("Parsed message type: " + msg.getType());
                window.handleMessage(msg);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}