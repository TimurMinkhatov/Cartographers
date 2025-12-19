package server;

import common.*;
import java.util.HashMap;
import java.util.Map;

public class GameSession {
    private ClientHandler player1;
    private ClientHandler player2;
    private GameState state;
    private GameLogic logic;
    private int roundsPlayed;
    private boolean player1PlacedThisRound = false;
    private boolean player2PlacedThisRound = false;

    public GameSession(ClientHandler p1, ClientHandler p2) {
        this.player1 = p1;
        this.player2 = p2;
        this.state = new GameState();
        this.logic = new GameLogic();
        this.roundsPlayed = 0;
        p1.setSession(this);
        p2.setSession(this);
    }

    public void startGame() {
        state.setPlayer1Name(player1.getPlayerName());
        state.setPlayer2Name(player2.getPlayerName());
        System.out.println("Starting game between " + player1.getPlayerName() + " and " + player2.getPlayerName());
        sendStartGame();
        nextRound();
    }

    private void sendStartGame() {
        Map<String, Object> data = new HashMap<>();
        data.put("player1", state.getPlayer1Name());
        data.put("player2", state.getPlayer2Name());
        Message msg = new Message(Message.MessageType.START_GAME, data);
        player1.sendMessage(msg);
        player2.sendMessage(msg);
    }

    private void nextRound() {
        System.out.println("nextRound called. Current rounds played: " + roundsPlayed);
        if (roundsPlayed >= Config.TOTAL_ROUNDS) {
            System.out.println("Game over! Total rounds reached: " + Config.TOTAL_ROUNDS);
            endGame();
            return;
        }
        roundsPlayed++;
        state.setCurrentRound(roundsPlayed);
        System.out.println("Starting round " + roundsPlayed);
        int[][] shape = logic.generateRandomShape();
        state.setCurrentShape(shape);
        sendNewShape(shape);
    }

    private void sendNewShape(int[][] shape) {
        Map<String, Object> data = new HashMap<>();
        data.put("shape", shape);
        data.put("round", roundsPlayed);
        System.out.println("Sending NEW_SHAPE for round " + roundsPlayed);
        System.out.println("Shape: " + shape.length + "x" + shape[0].length);
        Message msg = new Message(Message.MessageType.NEW_SHAPE, data);
        player1.sendMessage(msg);
        player2.sendMessage(msg);
        System.out.println("NEW_SHAPE sent to both players");
    }

    public void handlePlaceShape(ClientHandler player, Map<String, Object> data) {
        System.out.println("handlePlaceShape called for player: " + player.getPlayerName());

        if (player == player1 && player1PlacedThisRound) {
            System.out.println("Player1 already placed shape this round!");
            return;
        }
        if (player == player2 && player2PlacedThisRound) {
            System.out.println("Player2 already placed shape this round!");
            return;
        }

        Object fieldObj = data.get("field");
        int[][] newField = convertToIntArray(fieldObj);

        int[][] oldField = (player == player1) ? state.getPlayer1Field() : state.getPlayer2Field();
        int[][] shape = state.getCurrentShape();

        System.out.println("Validating placement...");
        if (logic.isValidPlacement(oldField, newField, shape)) {
            System.out.println("Placement valid!");
            if (player == player1) {
                state.setPlayer1Field(newField);
                player1PlacedThisRound = true;
                System.out.println("Player1 field updated");
            } else {
                state.setPlayer2Field(newField);
                player2PlacedThisRound = true;
                System.out.println("Player2 field updated");
            }
            checkRoundCompletion();
        } else {
            System.out.println("Placement invalid!");
        }
    }

    private int[][] convertToIntArray(Object obj) {
        if (obj instanceof int[][]) {
            return (int[][]) obj;
        }
        if (obj instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) obj;
            int[][] result = new int[list.size()][];
            for (int i = 0; i < list.size(); i++) {
                java.util.List<?> row = (java.util.List<?>) list.get(i);
                result[i] = new int[row.size()];
                for (int j = 0; j < row.size(); j++) {
                    Number num = (Number) row.get(j);
                    result[i][j] = num.intValue();
                }
            }
            return result;
        }
        return null;
    }

    private void checkRoundCompletion() {
        System.out.println("Checking round completion. Player1 placed: " + player1PlacedThisRound + ", Player2 placed: " + player2PlacedThisRound);

        if (player1PlacedThisRound && player2PlacedThisRound) {
            System.out.println("Both players placed shapes. Calculating scores...");

            int[][] field1 = state.getPlayer1Field();
            int[][] field2 = state.getPlayer2Field();

            int score1 = logic.calculateScore(field1);
            int score2 = logic.calculateScore(field2);

            state.setScores(new int[]{score1, score2});

            System.out.println("Scores: " + score1 + " - " + score2);
            sendUpdateField();

            player1PlacedThisRound = false;
            player2PlacedThisRound = false;

            nextRound();
        }
    }

    private void sendUpdateField() {
        Map<String, Object> data1 = new HashMap<>();
        data1.put("field1", state.getPlayer1Field());
        data1.put("field2", state.getPlayer2Field());
        data1.put("scores", state.getScores());
        Message msg1 = new Message(Message.MessageType.UPDATE_FIELD, data1);
        player1.sendMessage(msg1);

        Map<String, Object> data2 = new HashMap<>();
        data2.put("field1", state.getPlayer2Field());
        data2.put("field2", state.getPlayer1Field());
        data2.put("scores", new int[]{state.getScores()[1], state.getScores()[0]}); // swap scores for player2
        Message msg2 = new Message(Message.MessageType.UPDATE_FIELD, data2);
        player2.sendMessage(msg2);
    }

    private void endGame() {
        int[] scores = state.getScores();
        String winner = (scores[0] > scores[1]) ? state.getPlayer1Name() : state.getPlayer2Name();
        Map<String, Object> data = new HashMap<>();
        data.put("winner", winner);
        data.put("scores", scores);
        Message msg = new Message(Message.MessageType.GAME_OVER, data);
        player1.sendMessage(msg);
        player2.sendMessage(msg);
    }
}