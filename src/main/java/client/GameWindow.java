package client;

import common.*;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class GameWindow extends JFrame {
    private GameClient client;
    private GamePanel gamePanel;
    private JLabel statusLabel;
    private JLabel scoreLabel;
    private JButton rotateButton;
    private JButton placeButton;
    private int[][] currentShape;
    private int[][] myField;
    private int[][] opponentField;
    private int[] scores;
    private String playerName;
    private String opponentName;

    public GameWindow(GameClient client) {
        this.client = client;
        setTitle("Cartographers");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        JMenuItem exitItem = new JMenuItem("Exit");
        gameMenu.add(newGameItem);
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);

        statusLabel = new JLabel("Enter your name and connect", SwingConstants.CENTER);
        add(statusLabel, BorderLayout.NORTH);

        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        rotateButton = new JButton("Rotate");
        placeButton = new JButton("Place");
        controlPanel.add(rotateButton);
        controlPanel.add(placeButton);
        add(controlPanel, BorderLayout.SOUTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        scoreLabel = new JLabel("Scores: 0 - 0");
        infoPanel.add(scoreLabel);
        add(infoPanel, BorderLayout.EAST);

        rotateButton.addActionListener(e -> gamePanel.rotateShape());
        placeButton.addActionListener(e -> placeShape());
        gamePanel.setPlaceShapeCallback(() -> placeShape());

        String name = null;
        while (name == null || name.trim().isEmpty()) {
            name = JOptionPane.showInputDialog(
                this,
                "Enter your name:",
                "Player Name",
                JOptionPane.PLAIN_MESSAGE
            );

            if (name == null) {
                int result = JOptionPane.showConfirmDialog(
                    this,
                    "You must enter a name to play. Do you want to exit?",
                    "Name Required",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
                name = null;
            } else if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Name cannot be empty. Please enter your name.",
                    "Invalid Name",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        }

        playerName = name.trim();
        client.sendConnect(playerName);
        statusLabel.setText("Waiting for another player...");
    }

    public void handleMessage(Message msg) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Received message: " + msg.getType());
            switch (msg.getType()) {
                case START_GAME:
                    Map<String, Object> data = msg.getData();
                    if (data != null) {
                        String player1 = (String) data.get("player1");
                        String player2 = (String) data.get("player2");
                        System.out.println("Player1: " + player1 + ", Player2: " + player2 + ", MyName: " + playerName);
                        opponentName = playerName.equals(player2) ? player1 : player2;
                        statusLabel.setText("Game started! Opponent: " + opponentName);
                        myField = new int[Config.ROWS][Config.COLS];
                        opponentField = new int[Config.ROWS][Config.COLS];
                    }
                    break;
                case NEW_SHAPE:
                    Map<String, Object> shapeData = msg.getData();
                    System.out.println("NEW_SHAPE received. Data: " + shapeData);
                    if (shapeData != null && shapeData.get("shape") != null) {
                        currentShape = convertToIntArray(shapeData.get("shape"));
                        System.out.println("Shape set: " + currentShape.length + "x" + currentShape[0].length);
                        gamePanel.setCurrentShape(currentShape);
                        gamePanel.setMyField(myField);
                        statusLabel.setText("Place the shape!");
                    } else {
                        System.out.println("Shape data is null or shape is null!");
                    }
                    break;
                case UPDATE_FIELD:
                    Map<String, Object> updateData = msg.getData();
                    if (updateData != null) {
                        myField = convertToIntArray(updateData.get("field1"));
                        opponentField = convertToIntArray(updateData.get("field2"));
                        scores = convertToIntArray1D(updateData.get("scores"));
                        System.out.println("UPDATE_FIELD received. Scores: " + scores[0] + " - " + scores[1]);
                        System.out.println("MyField has cells filled: " + countFilledCells(myField));
                        System.out.println("OpponentField has cells filled: " + countFilledCells(opponentField));
                        scoreLabel.setText("Scores: " + scores[0] + " - " + scores[1]);
                        gamePanel.setMyField(myField);
                        gamePanel.setOpponentField(opponentField);
                        gamePanel.repaint();
                    }
                    break;
                case GAME_OVER:
                    String winner = (String) msg.getData().get("winner");
                    JOptionPane.showMessageDialog(this, "Game Over! Winner: " + winner);
                    break;
                default:
                    break;
            }
        });
    }

    private void placeShape() {
        if (myField != null && currentShape != null) {
            int[][] newField = gamePanel.placeShapeOnField();
            if (newField != null) {
                System.out.println("Placing shape. Old field cells: " + countFilledCells(myField) + ", New field cells: " + countFilledCells(newField));
                myField = newField;
                client.sendPlaceShape(newField);
                currentShape = null;
                gamePanel.setCurrentShape(null);
                gamePanel.setMyField(myField);
                statusLabel.setText("Waiting for opponent...");
            } else {
                JOptionPane.showMessageDialog(this, "Cannot place shape here!", "Invalid placement", JOptionPane.WARNING_MESSAGE);
            }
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

    private int[] convertToIntArray1D(Object obj) {
        if (obj instanceof int[]) {
            return (int[]) obj;
        }
        if (obj instanceof java.util.List) {
            java.util.List<?> list = (java.util.List<?>) obj;
            int[] result = new int[list.size()];
            for (int i = 0; i < list.size(); i++) {
                Number num = (Number) list.get(i);
                result[i] = num.intValue();
            }
            return result;
        }
        return null;
    }

    private int countFilledCells(int[][] field) {
        if (field == null) return 0;
        int count = 0;
        for (int i = 0; i < field.length; i++) {
            for (int j = 0; j < field[i].length; j++) {
                if (field[i][j] == 1) count++;
            }
        }
        return count;
    }
}