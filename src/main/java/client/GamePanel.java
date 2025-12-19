package client;

import common.Config;
import common.Shape;
import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    private int[][] myField;
    private int[][] opponentField;
    private int[][] currentShape;
    private int shapeRotation;
    private int shapePreviewRow = 0;
    private int shapePreviewCol = 0;
    private Runnable placeShapeCallback;

    public GamePanel() {
        setBackground(Color.WHITE);
        myField = new int[Config.ROWS][Config.COLS];
        opponentField = new int[Config.ROWS][Config.COLS];

        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                if (currentShape != null) {
                    updateShapePosition(e.getX(), e.getY());
                }
            }
        });

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (currentShape != null && placeShapeCallback != null) {
                    updateShapePosition(e.getX(), e.getY());
                    placeShapeCallback.run();
                }
            }
        });
    }

    public void setPlaceShapeCallback(Runnable callback) {
        this.placeShapeCallback = callback;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        int cellSize = Math.min(panelWidth / (Config.COLS * 2), panelHeight / Config.ROWS);

        int offsetX = (panelWidth - cellSize * Config.COLS * 2) / 2;
        int offsetY = (panelHeight - cellSize * Config.ROWS) / 2;

        drawField(g2d, offsetX, offsetY, cellSize, myField, "Your Field");
        drawField(g2d, offsetX + cellSize * Config.COLS + 20, offsetY, cellSize, opponentField, "Opponent Field");

        if (currentShape != null) {
            drawShapePreview(g2d, offsetX, offsetY, cellSize);
        }
    }

    private void drawField(Graphics2D g2d, int x, int y, int cellSize, int[][] field, String title) {
        g2d.setColor(Color.BLACK);
        g2d.drawString(title, x, y - 10);

        for (int row = 0; row < Config.ROWS; row++) {
            for (int col = 0; col < Config.COLS; col++) {
                int cellX = x + col * cellSize;
                int cellY = y + row * cellSize;

                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(cellX, cellY, cellSize, cellSize);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(cellX, cellY, cellSize, cellSize);

                if (field[row][col] == 1) {
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(cellX + 2, cellY + 2, cellSize - 4, cellSize - 4);
                }
            }
        }
    }

    private void drawShapePreview(Graphics2D g2d, int x, int y, int cellSize) {
        int[][] rotatedShape = currentShape;
        for (int r = 0; r < shapeRotation; r++) {
            rotatedShape = Shape.rotate(rotatedShape);
        }
        int shapeRows = rotatedShape.length;
        int shapeCols = rotatedShape[0].length;

        boolean canPlace = canPlaceShape(shapePreviewRow, shapePreviewCol, rotatedShape);
        g2d.setColor(canPlace ? new Color(0, 255, 0, 128) : new Color(255, 0, 0, 128));

        for (int row = 0; row < shapeRows; row++) {
            for (int col = 0; col < shapeCols; col++) {
                if (rotatedShape[row][col] == 1) {
                    int fieldRow = shapePreviewRow + row;
                    int fieldCol = shapePreviewCol + col;
                    if (fieldRow >= 0 && fieldRow < Config.ROWS && fieldCol >= 0 && fieldCol < Config.COLS) {
                        int cellX = x + fieldCol * cellSize;
                        int cellY = y + fieldRow * cellSize;
                        g2d.fillRect(cellX + 2, cellY + 2, cellSize - 4, cellSize - 4);
                    }
                }
            }
        }
    }

    public void rotateShape() {
        shapeRotation = (shapeRotation + 1) % 4;
        repaint();
    }

    public void setCurrentShape(int[][] shape) {
        this.currentShape = shape;
        shapeRotation = 0;
        repaint();
    }

    public void setMyField(int[][] field) {
        this.myField = field;
    }

    public void setOpponentField(int[][] field) {
        this.opponentField = field;
    }

    private void updateShapePosition(int mouseX, int mouseY) {
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        int cellSize = Math.min(panelWidth / (Config.COLS * 2), panelHeight / Config.ROWS);
        int offsetX = (panelWidth - cellSize * Config.COLS * 2) / 2;
        int offsetY = (panelHeight - cellSize * Config.ROWS) / 2;

        int col = (mouseX - offsetX) / cellSize;
        int row = (mouseY - offsetY) / cellSize;

        if (col >= 0 && col < Config.COLS && row >= 0 && row < Config.ROWS) {
            shapePreviewCol = col;
            shapePreviewRow = row;
            repaint();
        }
    }

    private boolean canPlaceShape(int startRow, int startCol, int[][] shape) {
        int shapeRows = shape.length;
        int shapeCols = shape[0].length;

        for (int row = 0; row < shapeRows; row++) {
            for (int col = 0; col < shapeCols; col++) {
                if (shape[row][col] == 1) {
                    int fieldRow = startRow + row;
                    int fieldCol = startCol + col;
                    if (fieldRow < 0 || fieldRow >= Config.ROWS ||
                        fieldCol < 0 || fieldCol >= Config.COLS ||
                        myField[fieldRow][fieldCol] == 1) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int[][] placeShapeOnField() {
        if (currentShape == null || myField == null) {
            return null;
        }

        int[][] rotatedShape = currentShape;
        for (int r = 0; r < shapeRotation; r++) {
            rotatedShape = Shape.rotate(rotatedShape);
        }

        if (!canPlaceShape(shapePreviewRow, shapePreviewCol, rotatedShape)) {
            return null;
        }

        int[][] newField = new int[Config.ROWS][Config.COLS];
        for (int i = 0; i < Config.ROWS; i++) {
            System.arraycopy(myField[i], 0, newField[i], 0, Config.COLS);
        }

        int shapeRows = rotatedShape.length;
        int shapeCols = rotatedShape[0].length;
        for (int row = 0; row < shapeRows; row++) {
            for (int col = 0; col < shapeCols; col++) {
                if (rotatedShape[row][col] == 1) {
                    newField[shapePreviewRow + row][shapePreviewCol + col] = 1;
                }
            }
        }

        return newField;
    }
}