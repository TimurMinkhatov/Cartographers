package common;

public class Shape {
    public static final int[][][] ALL_SHAPES = {
            {{1,1},{1,1}},
            {{1,1,1}},
            {{1,0},{1,1}},
            {{1,1,1},{0,1,0}}
    };

    public static int[][] rotate(int[][] shape) {
        int rows = shape.length;
        int cols = shape[0].length;
        int[][] rotated = new int[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = shape[i][j];
            }
        }
        return rotated;
    }
}