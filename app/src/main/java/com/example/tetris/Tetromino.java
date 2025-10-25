package com.example.tetris; // Change to your package name

// REMOVE: import java.awt.Color;
import java.util.Random;

public enum Tetromino {
    NoShape(new int[][]{{0, 0}, {0, 0}, {0, 0}, {0, 0}}, 0), // Use 0 or a specific 'empty' color int
    ZShape(new int[][]{{0, -1}, {0, 0}, {-1, 0}, {-1, 1}}, R.color.tetromino_z), // Use R.color references
    SShape(new int[][]{{0, -1}, {0, 0}, {1, 0}, {1, 1}}, R.color.tetromino_s),
    LineShape(new int[][]{{0, -1}, {0, 0}, {0, 1}, {0, 2}}, R.color.tetromino_line),
    TShape(new int[][]{{-1, 0}, {0, 0}, {1, 0}, {0, 1}}, R.color.tetromino_t),
    SquareShape(new int[][]{{0, 0}, {1, 0}, {0, 1}, {1, 1}}, R.color.tetromino_square),
    LShape(new int[][]{{-1, -1}, {0, -1}, {0, 0}, {0, 1}}, R.color.tetromino_l),
    MirroredLShape(new int[][]{{1, -1}, {0, -1}, {0, 0}, {0, 1}}, R.color.tetromino_mirrored_l);

    public final int[][] coords;
    public final int colorResId; // Store the resource ID for the color

    Tetromino(int[][] coords, int colorResId) {
        this.coords = coords;
        this.colorResId = colorResId;
    }

    public static Tetromino getRandomShape() {
        Random r = new Random();
        Tetromino[] shapes = values();
        return shapes[r.nextInt(shapes.length - 1) + 1]; // Skip NoShape
    }

    // --- Helper methods ---
    public int x(int index) {
        return coords[index][0];
    }

    public int y(int index) {
        return coords[index][1];
    }

    // Rotation logic (can be kept here or moved to GameLogic if preferred)
    public int[][] rotatedCoords(int[][] currentCoords, boolean clockwise) {
        if (this == SquareShape) {
            return currentCoords; // Return original if it's a square
        }

        int[][] rotated = new int[4][2];
        for (int i = 0; i < 4; i++) {
            int oldX = currentCoords[i][0];
            int oldY = currentCoords[i][1];
            if (clockwise) {
                rotated[i][0] = -oldY; // New X = -Old Y
                rotated[i][1] = oldX;  // New Y = Old X
            } else { // Counter-clockwise
                rotated[i][0] = oldY;  // New X = Old Y
                rotated[i][1] = -oldX; // New Y = -Old X
            }
        }
        return rotated;
    }
}