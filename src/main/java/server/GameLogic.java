package server;

import common.Shape;
import common.Config;

public class GameLogic {
    public int[][] generateRandomShape() {
        int index = (int) (Math.random() * Shape.ALL_SHAPES.length);
        return Shape.ALL_SHAPES[index];
    }

    public boolean isValidPlacement(int[][] oldField, int[][] newField, int[][] shape) {
        if (newField == null || shape == null || oldField == null) {
            return false;
        }

        int diffCount = 0;
        for (int i = 0; i < Config.ROWS; i++) {
            for (int j = 0; j < Config.COLS; j++) {
                int diff = newField[i][j] - oldField[i][j];
                if (diff < 0) {
                    System.out.println("Invalid: cell value decreased at [" + i + "," + j + "]");
                    return false;
                }
                if (diff == 1) diffCount++;
                if (diff > 1) {
                    System.out.println("Invalid: cell value increased by more than 1 at [" + i + "," + j + "]");
                    return false;
                }
            }
        }
        int shapeCells = countCells(shape);
        System.out.println("Diff count: " + diffCount + ", Shape cells: " + shapeCells);
        return diffCount == shapeCells;
    }

    private int countCells(int[][] shape) {
        int count = 0;
        for (int[] row : shape) {
            for (int cell : row) {
                if (cell == 1) count++;
            }
        }
        return count;
    }

    public int calculateScore(int[][] field) {
        int score = 0;
        for (int i = 0; i < Config.ROWS; i++) {
            boolean fullRow = true;
            for (int j = 0; j < Config.COLS; j++) {
                if (field[i][j] == 1) score++;
                else fullRow = false;
            }
            if (fullRow) score += 5;
        }
        return score;
    }
}