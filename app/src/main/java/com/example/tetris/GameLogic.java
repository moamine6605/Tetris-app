package com.example.tetris; // Change to your package name

import android.graphics.Point; // Use Point for coordinates if convenient
import java.util.Arrays;

public class GameLogic {

    public static final int BOARD_WIDTH = 10;
    public static final int BOARD_HEIGHT = 22; // Or 20 visible + 2 hidden

    private Integer[][] board; // Store color resource IDs (Integer allows null)

    private Tetromino currentPieceType;
    private Tetromino nextPieceType;
    private int[][] currentCoords;
    private Point currentPos; // Use Point(x, y)

    private int score = 0;
    private int linesRemoved = 0;
    private boolean isGameOver = false;
    private boolean isPaused = false;

    // Interface for communicating back to the UI (View/Activity)
    public interface GameListener {
        void onScoreUpdated(int score);
        void onLinesUpdated(int lines);
        void onGameOver();
        // void onNextPieceChanged(Tetromino next); // Optional for preview
    }
    private GameListener listener;

    public GameLogic(GameListener listener) {
        this.listener = listener;
        board = new Integer[BOARD_HEIGHT][BOARD_WIDTH];
        currentPos = new Point(0, 0);
        currentCoords = new int[4][2];
        // Don't initialize pieces here, do it in startGame
    }

    public void startGame() {
        clearBoard();
        score = 0;
        linesRemoved = 0;
        isGameOver = false;
        isPaused = false;
        nextPieceType = Tetromino.getRandomShape();
        newPiece();
        if (listener != null) {
            listener.onScoreUpdated(score);
            listener.onLinesUpdated(linesRemoved);
        }
    }

    public void pause() { isPaused = true; }
    public void resume() { isPaused = false; }
    public boolean isPaused() { return isPaused; }
    public boolean isGameOver() { return isGameOver; }


    private void clearBoard() {
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                board[i][j] = null;
            }
        }
    }

    private void newPiece() {
        currentPieceType = nextPieceType;
        nextPieceType = Tetromino.getRandomShape();
        // Deep copy base coordinates
        for(int i=0; i < 4; i++){
            currentCoords[i] = Arrays.copyOf(currentPieceType.coords[i], currentPieceType.coords[i].length);
        }

        // Calculate starting position (center top)
        currentPos.x = BOARD_WIDTH / 2;
        int lowestY = 0;
        for (int i = 0; i < 4; i++) {
            lowestY = Math.min(lowestY, currentCoords[i][1]);
        }
        currentPos.y = -lowestY; // Start above or at the very top

        if (!tryMove(currentCoords, currentPos.x, currentPos.y)) {
            isGameOver = true;
            if (listener != null) listener.onGameOver();
        }
        // if (listener != null) listener.onNextPieceChanged(nextPieceType); // Update preview
    }

    // --- Movement Methods Called by Input Handlers ---
    public synchronized void moveLeft() {
        if (tryMove(currentCoords, currentPos.x - 1, currentPos.y)) {
            currentPos.x--;
        }
    }

    public synchronized void moveRight() {
        if (tryMove(currentCoords, currentPos.x + 1, currentPos.y)) {
            currentPos.x++;
        }
    }

    public synchronized void rotate() {
        if (currentPieceType == Tetromino.NoShape) return;

        int[][] potentialCoords = currentPieceType.rotatedCoords(currentCoords, true); // Rotate clockwise
        if (tryMove(potentialCoords, currentPos.x, currentPos.y)) {
            currentCoords = potentialCoords; // Commit rotation
        }
    }

    public synchronized void dropDown() {
        int newY = currentPos.y;
        while (tryMove(currentCoords, currentPos.x, newY + 1)) {
            newY++;
        }
        currentPos.y = newY; // Update Y before dropping
        pieceDropped();
    }

    // --- Game Step (Called by Game Thread) ---
    public synchronized void update() {
        if (isPaused || isGameOver) return;

        if (!tryMove(currentCoords, currentPos.x, currentPos.y + 1)) {
            pieceDropped();
        } else {
            currentPos.y++; // Move was successful
        }
    }


    private boolean tryMove(int[][] pieceCoords, int newX, int newY) {
        for (int i = 0; i < 4; ++i) {
            int x = newX + pieceCoords[i][0];
            int y = newY + pieceCoords[i][1];

            // Check boundaries
            if (x < 0 || x >= BOARD_WIDTH || y < 0 || y >= BOARD_HEIGHT) {
                return false;
            }
            // Check collision with landed blocks
            if (board[y][x] != null) { // y >= 0 check is implicit from bounds check
                return false;
            }
        }
        return true;
    }

    private void pieceDropped() {
        // Add piece to board
        for (int i = 0; i < 4; i++) {
            int x = currentPos.x + currentCoords[i][0];
            int y = currentPos.y + currentCoords[i][1];
            // Ensure it's within bounds before placing (should be if tryMove worked)
            if (y >= 0 && y < BOARD_HEIGHT && x >= 0 && x < BOARD_WIDTH) {
                board[y][x] = currentPieceType.colorResId;
            } else {
                // This might indicate a logic error if a piece tries to drop outside bounds
                System.err.println("Warning: Piece dropped partly out of bounds!");
            }
        }

        removeFullLines();

        if (!isGameOver) {
            newPiece();
        }
    }

    private void removeFullLines() {
        int numFullLines = 0;
        for (int i = BOARD_HEIGHT - 1; i >= 0; i--) {
            boolean lineIsFull = true;
            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (board[i][j] == null) {
                    lineIsFull = false;
                    break;
                }
            }

            if (lineIsFull) {
                numFullLines++;
                // Move lines above down
                for (int k = i; k > 0; k--) {
                    for (int j = 0; j < BOARD_WIDTH; j++) {
                        board[k][j] = board[k - 1][j];
                    }
                }
                // Clear top line
                for (int j = 0; j < BOARD_WIDTH; j++) {
                    board[0][j] = null;
                }
                // Recheck the same line index 'i' since content shifted down
                i++;
            }
        }

        if (numFullLines > 0) {
            score += 10 * numFullLines * numFullLines; // Example scoring
            linesRemoved += numFullLines;
            if (listener != null) {
                listener.onScoreUpdated(score);
                listener.onLinesUpdated(linesRemoved);
            }
            // TODO: Maybe increase speed?
        }
    }

    // --- Getters for Drawing ---
    public synchronized Integer[][] getBoardState() {
        return board; // Be careful with synchronization if modifying elsewhere
    }

    public synchronized int[][] getCurrentPieceCoords() {
        return currentCoords;
    }

    public synchronized Point getCurrentPiecePosition() {
        return currentPos;
    }

    public synchronized int getCurrentPieceColorResId() {
        return (currentPieceType != null) ? currentPieceType.colorResId : 0; // Return 0 if no piece
    }
}