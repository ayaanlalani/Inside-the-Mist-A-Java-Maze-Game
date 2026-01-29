package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Handles initialization and transitioning from MenuUI to gameplay.
 * This version avoids fullscreen inconsistencies by reusing the existing Scene
 * and re-binds controls correctly for GameController.
 */
public class GameLauncher {

    /**
     * Starts the game without toggling fullscreen state.
     * Reuses the current Scene from the main Stage and swaps only its root.
     *
     * @param stage The primary JavaFX stage (main window)
     */
    public static void startGame(Stage stage) {
        try {
            // Load map and player
            Board board = MapLoader.load("/maps/DigitalMap.txt");
            if (board == null) {
                System.err.println("CRITICAL: MapLoader returned null board!");
                return;
            }

            Player player = new Player(1, 1);
            board.setPlayer(player);

            // Initialize display and controller
            GameDisplay display = new GameDisplay(board, player, stage);
            GameController controller = new GameController(board, player, display);
            display.setController(controller);

            // Reuse the existing Scene from MenuUI
            Scene activeScene = stage.getScene();
            if (activeScene == null) {
                System.err.println("Warning: no active Scene found; creating new one.");
                activeScene = new Scene(display.getRoot());
                stage.setScene(activeScene);
            } else {
                activeScene.setRoot(display.getRoot());
            }

            // Ensure black background (fixes white borders)
            activeScene.setFill(Color.BLACK);

            // Bind input controls to this active Scene
            controller.bindControls(activeScene);

            // Keep fullscreen ON
            stage.setFullScreen(true);
            stage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
            stage.setFullScreenExitHint("");
            stage.setTitle("Inside the Mist - Gameplay");

            // Launch the display and start the game
            display.launch(stage);
            display.startGame();

            System.out.println("Game started successfully (fullscreen preserved, black background applied).");

        } catch (Exception e) {
            System.err.println("Error starting game:");
            e.printStackTrace();
        }
    }
}