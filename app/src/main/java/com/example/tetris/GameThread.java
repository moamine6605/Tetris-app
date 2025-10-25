package com.example.tetris; // Change to your package name

import android.graphics.Canvas;
import android.view.SurfaceHolder;

public class GameThread extends Thread {

    private SurfaceHolder surfaceHolder;
    private GameView gameView;
    private GameLogic gameLogic;
    private boolean running;
    private boolean paused; // Separate pause flag for the thread loop

    private static final long TARGET_FPS = 30; // Target frames per second
    private long fallDelayMillis = 500; // Initial delay (milliseconds)
    private long lastFallTime = 0;

    public GameThread(SurfaceHolder holder, GameView view, GameLogic logic) {
        super();
        this.surfaceHolder = holder;
        this.gameView = view;
        this.gameLogic = logic;
        this.running = false;
        this.paused = false;
    }

    public void setRunning(boolean isRunning) {
        this.running = isRunning;
    }
    public boolean isRunning() { return running; }

    public void setPaused(boolean isPaused) { this.paused = isPaused; }


    @Override
    public void run() {
        long targetTime = 1000 / TARGET_FPS;
        Canvas canvas;

        lastFallTime = System.currentTimeMillis();

        while (running) {
            if (paused) {
                // Simple busy wait or use wait/notify for better efficiency
                try {
                    Thread.sleep(100); // Sleep briefly when paused
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                continue; // Skip the rest of the loop if paused
            }

            long startTime = System.currentTimeMillis();
            canvas = null;

            try {
                // --- Update Game State ---
                if (!gameLogic.isGameOver()) {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastFallTime > fallDelayMillis) {
                        gameLogic.update(); // This handles falling, landing, new piece
                        lastFallTime = currentTime;
                        // TODO: Adjust fallDelayMillis based on score/lines if needed
                    }
                    // Process other inputs flags if set by Activity/View (not implemented here)
                }


                // --- Render ---
                canvas = this.surfaceHolder.lockCanvas();
                synchronized (surfaceHolder) {
                    if (canvas != null) {
                        this.gameView.drawGame(canvas);
                    }
                }
            } finally {
                if (canvas != null) {
                    try {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            // --- Frame Rate Control ---
            long timeMillis = System.currentTimeMillis() - startTime;
            long waitTime = targetTime - timeMillis;

            if (waitTime > 0) {
                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }
}