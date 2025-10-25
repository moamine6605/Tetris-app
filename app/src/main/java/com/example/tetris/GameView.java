package com.example.tetris; // Change to your package name

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color; // Android Color
import android.graphics.Paint;
import android.graphics.Point;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import androidx.core.content.ContextCompat;

public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    private GameThread gameThread;
    private GameLogic gameLogic; // Reference to the logic

    private Paint paintBlock = new Paint();
    private Paint paintGrid = new Paint();
    private Paint paintText = new Paint();
    private float blockSize = 0f; // Calculated based on view size

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        getHolder().addCallback(this);
        paintGrid.setColor(Color.DKGRAY); // Example grid color
        paintGrid.setStyle(Paint.Style.STROKE);
        paintText.setColor(Color.YELLOW);
        paintText.setTextSize(60f); // Example text size
        paintText.setTextAlign(Paint.Align.CENTER);
    }

    // Method for Activity to set the GameLogic instance
    public void setGameLogic(GameLogic logic) {
        this.gameLogic = logic;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // Calculate block size here or in surfaceChanged
        // Start the game thread
        if (gameThread == null || !gameThread.isRunning()) {
            gameThread = new GameThread(getHolder(), this, gameLogic);
            gameThread.setRunning(true);
            gameThread.start();
        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Calculate block size based on width and board dimensions
        blockSize = (float) width / GameLogic.BOARD_WIDTH;
        // Adjust text size based on block size if desired
        paintText.setTextSize(blockSize * 2);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        if (gameThread != null) {
            gameThread.setRunning(false);
            while (retry) {
                try {
                    gameThread.join();
                    retry = false;
                } catch (InterruptedException e) {
                    // Retry or handle interruption
                }
            }
        }
    }

    // The main drawing method, called by GameThread
    public void drawGame(Canvas canvas) {
        if (canvas == null || gameLogic == null) {
            return;
        }

        // 1. Clear background
        canvas.drawColor(Color.BLACK);

        // 2. Draw Grid (optional)
        for (int i = 0; i <= GameLogic.BOARD_WIDTH; i++) {
            canvas.drawLine(i * blockSize, 0, i * blockSize, getHeight(), paintGrid);
        }
        // Only draw horizontal lines for the visible part (e.g., 20 rows)
        int visibleHeight = (int)(blockSize * (GameLogic.BOARD_HEIGHT - 2)); // Assuming 2 hidden rows
        for (int i = 0; i <= (GameLogic.BOARD_HEIGHT-2); i++) {
            canvas.drawLine(0, i * blockSize, getWidth(), i * blockSize, paintGrid);
        }


        // 3. Draw landed blocks
        Integer[][] board = gameLogic.getBoardState();
        for (int y = 0; y < GameLogic.BOARD_HEIGHT; y++) {
            // Only draw the visible rows (e.g., skip top 2 hidden rows)
            if (y < 2) continue;
            int drawY = y - 2; // Adjust Y for drawing

            for (int x = 0; x < GameLogic.BOARD_WIDTH; x++) {
                if (board[y][x] != null && board[y][x] != 0) { // Check for null and NoShape color ID
                    paintBlock.setColor(ContextCompat.getColor(getContext(), board[y][x]));
                    drawBlock(canvas, x, drawY, paintBlock);
                }
            }
        }

        // 4. Draw falling piece (if exists and game not over)
        if (!gameLogic.isGameOver() && gameLogic.getCurrentPieceColorResId() != 0) {
            int[][] coords = gameLogic.getCurrentPieceCoords();
            Point pos = gameLogic.getCurrentPiecePosition();
            int colorResId = gameLogic.getCurrentPieceColorResId();
            paintBlock.setColor(ContextCompat.getColor(getContext(), colorResId));

            for (int i = 0; i < 4; i++) {
                int blockX = pos.x + coords[i][0];
                int blockY = pos.y + coords[i][1];
                // Only draw visible parts of the falling piece
                if (blockY >= 2) {
                    int drawY = blockY - 2; // Adjust Y for drawing
                    drawBlock(canvas, blockX, drawY, paintBlock);
                }
            }
        }


        // 5. Draw Game Over / Paused text
        if (gameLogic.isGameOver()) {
            canvas.drawText("Game Over!", getWidth() / 2f, getHeight() / 2f, paintText);
            canvas.drawText("Tap to Restart", getWidth() / 2f, getHeight() / 2f + paintText.getTextSize()*1.2f, paintText); // Example restart
        } else if (gameLogic.isPaused()) {
            canvas.drawText("Paused", getWidth() / 2f, getHeight() / 2f, paintText);
        }
    }

    // Helper to draw a single block
    private void drawBlock(Canvas canvas, int x, int y, Paint paint) {
        float left = x * blockSize;
        float top = y * blockSize;
        float right = left + blockSize;
        float bottom = top + blockSize;
        // Draw slightly smaller rect for border effect
        canvas.drawRect(left + 1, top + 1, right - 1, bottom - 1, paint);
    }

    // --- Methods to be called by Activity ---
    public void pause() {
        if (gameThread != null) gameThread.setPaused(true);
        if (gameLogic != null) gameLogic.pause();
    }

    public void resume() {
        if (gameThread != null) gameThread.setPaused(false);
        if (gameLogic != null) gameLogic.resume();
    }

    // Optional: Handle taps for restart on game over
    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        if (gameLogic != null && gameLogic.isGameOver()) {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                gameLogic.startGame(); // Restart logic
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
}