package com.example.tetris;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements GameLogic.GameListener {

    private GameView gameView;
    private GameLogic gameLogic;
    private TextView scoreTextView;
    private TextView linesTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gameView = findViewById(R.id.gameView);
        scoreTextView = findViewById(R.id.scoreTextView);
        linesTextView = findViewById(R.id.linesTextView);

        // Initialize Game Logic and link it to the View
        gameLogic = new GameLogic(this); // 'this' implements GameListener
        gameView.setGameLogic(gameLogic);

        // --- Setup Button Listeners ---
        Button leftButton = findViewById(R.id.leftButton);
        leftButton.setOnClickListener(v -> {
            if (gameLogic != null && !gameLogic.isPaused() && !gameLogic.isGameOver()) {
                gameLogic.moveLeft();
            }
        });

        Button rightButton = findViewById(R.id.rightButton);
        rightButton.setOnClickListener(v -> {
            if (gameLogic != null && !gameLogic.isPaused() && !gameLogic.isGameOver()) {
                gameLogic.moveRight();
            }
        });

        Button rotateButton = findViewById(R.id.rotateButton);
        rotateButton.setOnClickListener(v -> {
            if (gameLogic != null && !gameLogic.isPaused() && !gameLogic.isGameOver()) {
                gameLogic.rotate();
            }
        });

        Button downButton = findViewById(R.id.downButton);
        downButton.setOnClickListener(v -> {
            if (gameLogic != null && !gameLogic.isPaused() && !gameLogic.isGameOver()) {
                gameLogic.dropDown(); // Or make it soft drop if preferred
            }
        });

        // Start the game initially
        gameLogic.startGame();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.pause(); // Pause the game view's thread
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameView.resume(); // Resume the game view's thread
    }

    // --- GameListener Implementation ---

    @Override
    public void onScoreUpdated(final int score) {
        // Update UI elements on the main thread
        runOnUiThread(() -> scoreTextView.setText("Score: " + score));
    }

    @Override
    public void onLinesUpdated(final int lines) {
        runOnUiThread(() -> linesTextView.setText("Lines: " + lines));
    }

    @Override
    public void onGameOver() {
        // Optionally show a dialog or handle game over state in UI
        runOnUiThread(() -> {
            // The GameView will draw the "Game Over" text.
            // You could add a restart button enable here.
            android.widget.Toast.makeText(this, "Game Over!", android.widget.Toast.LENGTH_SHORT).show();
        });
    }
}