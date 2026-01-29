package ca.sfu.cmpt276.insidethemist;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.input.KeyCombination;
import ca.sfu.cmpt276.insidethemist.ui.MenuUI;

/**
 * Entry point for the application.
 * I set up the stage here so it defaults to fullscreen immediately.
 * This class handles the intial setup of the window properties.
 */
public class Main extends Application {

    /**
     * Configures the window settings and loads the main menu.
     * @param stage the primary window of the app
     */
    @Override
    public void start(Stage stage) {

        // Fullscreen configuartion applied ONCE at app start
        stage.initStyle(StageStyle.UNDECORATED);
        
        // allow test mode to disable fullscreen
        if (Boolean.getBoolean("testfx.disableFullscreen")) {
            stage.setFullScreen(false);
        } else {
            stage.setFullScreen(true);
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreenExitHint("");
        }

        
        MenuUI menu = new MenuUI();
        menu.start(stage);
    }

    /**
     * Standard main method.
     * Lauches the JavaFX runtime.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}