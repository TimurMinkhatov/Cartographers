package common;

public class GameState {
    private int[][] player1Field;
    private int[][] player2Field;
    private int[] scores;
    private int currentRound;
    private int[][] currentShape;
    private String player1Name;
    private String player2Name;

    public GameState() {
        player1Field = new int[Config.ROWS][Config.COLS];
        player2Field = new int[Config.ROWS][Config.COLS];
        scores = new int[2];
        currentRound = 0;
    }

    public int[][] getPlayer1Field() { return player1Field; }
    public void setPlayer1Field(int[][] field) { player1Field = field; }
    public int[][] getPlayer2Field() { return player2Field; }
    public void setPlayer2Field(int[][] field) { player2Field = field; }
    public int[] getScores() { return scores; }
    public void setScores(int[] s) { scores = s; }
    public void setCurrentRound(int round) { currentRound = round; }
    public int[][] getCurrentShape() { return currentShape; }
    public void setCurrentShape(int[][] shape) { currentShape = shape; }
    public String getPlayer1Name() { return player1Name; }
    public void setPlayer1Name(String name) { player1Name = name; }
    public String getPlayer2Name() { return player2Name; }
    public void setPlayer2Name(String name) { player2Name = name; }
}