package ca.sfu.cmpt276.insidethemist;
import ca.sfu.cmpt276.insidethemist.game.*;
import ca.sfu.cmpt276.insidethemist.ui.MenuUI;
import ca.sfu.cmpt276.insidethemist.ui.PauseMenuUI;
import ca.sfu.cmpt276.insidethemist.ui.GameOverUI;
import ca.sfu.cmpt276.insidethemist.ui.GameWonUI;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;
import ca.sfu.cmpt276.insidethemist.TileManager;
import ca.sfu.cmpt276.insidethemist.ui.NotificationUI; // (AL's code is here)

import javafx.scene.layout.StackPane; 
import ca.sfu.cmpt276.insidethemist.*;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.Animation;
import javafx.util.Duration;
import java.net.URL;
import java.util.Objects;
import javafx.scene.image.ImageView;

/**
 * GameDisplay extends GameEngine to handle the JavaFX display of the game.
 * It manages the scene graph, the camera viewport, and the overlay menus for the UI.
 * I spent a lot of time debugging the stacking order of the panes here.
 * This class is responsible for updating the screne every frame.
 */
public class GameDisplay extends GameEngine  implements GameEvents{

    private static final int TILE_SIZE = 32; // we can change this later if we want tiles to be 32x32 pixels
    private final Canvas canvas;
    private final Label hudLabel;
    private final BoardRenderer boardRenderer; //Make a BoardRender class to store render fucntion
    
    private HBox hudBar;
    // private final VBox root;    // need to change layout  (commented out for now.)
    private final StackPane root;     //    This is the NEW layout
    private Timeline gameLoop;

    // Camera view size
    private static final int VIEW_WIDTH = 30;  
    private static final int VIEW_HEIGHT = 20;
    // Camera position (in tiles btw)
    private double cameraX = 0;
    private double cameraY = 0;
    private static final double CAMERA_LERP = 0.1; // lower = smoother but also slower to follow
    // UI (kush) Instances. 

    private final Stage primaryStage;
    private final PauseMenuUI pause_menu;
    private final GameOverUI game_over_menu;
    private final GameWonUI game_won_menu;

    private final NotificationUI notification; // (AL's code is here)

    private Image heartFull;

    /* * <p> Keep a reference to the Scene we’re using.</p>
     * This allows callers (e.g., GameLauncher) to bind controls and avoids
     */
    private Scene scene;
    
    /**
     * Initializes the display layers and the JavaFX scene.
     * It sets up the canvas, the HUD, and loads the CSS styling.
     * @param board the game data model
     * @param player the main character
     * @param primaryStage the main window of the application
     */
    public GameDisplay(Board board, Player player, Stage primaryStage) {
        super(board, player);
        setEvents(this);
        
        this.primaryStage = primaryStage;
        int width = board.getWidth() * TILE_SIZE;
        int height = board.getHeight() * TILE_SIZE;

        canvas = new Canvas(VIEW_WIDTH * TILE_SIZE, VIEW_HEIGHT * TILE_SIZE);
    this.boardRenderer = new BoardRenderer(canvas, TILE_SIZE, VIEW_WIDTH, VIEW_HEIGHT);//Create new boardRenderer
    
        
        hudLabel = new Label();           // Keep as the text part only
        hudLabel.setId("hud-label");

        hudBar = new HBox(10);            // NEW: container for hearts + text
        hudBar.setAlignment(Pos.TOP_CENTER);

        hudBar.getChildren().add(hudLabel);  // temporarily just show text


        // Create root before scene selection
        root = new StackPane();
        StackPane.setAlignment(hudLabel, Pos.TOP_CENTER);

        // Reuse existing scene if available
        Scene existingScene = primaryStage.getScene();
        if (existingScene != null) {
            scene = existingScene;
            scene.setRoot(root); // reuse existing Scene (from MenuUI)
        } else {
            scene = new Scene(root, VIEW_WIDTH * TILE_SIZE, VIEW_HEIGHT * TILE_SIZE + 40);
        }

        /**
         * Attach CSS to the root instead of an internal Scene.</p>
         * This makes GameDisplay scene-independent so we can reuse a single Scene.</p>
         */
        try {
            URL cssUrl = getClass().getResource("/ui/style.css"); 
            if (cssUrl != null) {
                // CHANGED: add to root (Parent) stylesheets, not to a private Scene
                root.getStylesheets().add(cssUrl.toExternalForm());
                System.out.println("GameDisplay loaded style.css successfully.");
            } else {
                System.err.println("CRITICAL ERROR: GameDisplay could not find /ui/style.css");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.pause_menu = new PauseMenuUI(
                this.primaryStage,
                this::hidePauseMenu   // Pass 'Continue' action
                        // Pass 'Save' action
        );

        this.game_over_menu = new GameOverUI(
                this::restartGame,  // Pass 'Try Again' action
                this::goToMainMenu  // Pass 'Main Menu' action
        );

        this.game_won_menu = new GameWonUI(
                this::restartGame,  // Pass 'Play Again' action
                this::goToMainMenu  // Pass 'Main Menu' action
        );

        this.notification = new NotificationUI(); // (AL's code is here)

        // Layers are added bottom-to-top
        root.getChildren().addAll(
                canvas,           // Layer 0: The game
                hudBar,         // Layer 1: The HUD
                pause_menu,       // Layer 2: The pause menu (hidden)
                game_over_menu,   // Layer 3: Game Over (hidden)
                game_won_menu,    // Layer 4: Game Won (hidden)
                notification      // Layer 5: Notifications (hidden) (AL's code is here)
        );
        // The game starts by performing a game loop initialization.
        initGameLoop();
    }

    /**
     * <p> We intentionally remove the internal Scene and expose only the root.</p>
     * @return the current Scene for this display.
     */
    public Scene getScene() {
        return scene; 
    }

    /** * <p>Used by GameLauncher to replace Scene roots without re-entering fullscreen.</p>
     * @return the root pane for this game display (for scene swapping). 
     */
    public StackPane getRoot() {
        return root;
    }

    /** * Simplified launch method.
     * <p>
     * This version no longer touches fullscreen or stage scene settings —
     * that logic is handled by the caller.
     * </p>
     * @param stage the stage to set to fullscreen
     */
    public void launch(Stage stage) {
        stage.setFullScreen(true);
        stage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        System.out.println("GameDisplay ready for root swap launch.");
    }
    
    /**
     * Helper function to keep a value within a specific range.
     * Used primarily for keeping the camera inside the world bounds.
     * @param value the input value
     * @param min the minimum allowed
     * @param max the maximum allowed
     * @return the clamed value
     */
    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }

    /**
     * Calcualtes the new camera position based on the player's location.
     * It uses linear interpolation (LERP) to make the movment smooth.
     * @param player the entity to follow
     * @param board the boundaries of the world
     */
    private void updateCamera(Player player, Board board) {
        double targetX = player.getX() * TILE_SIZE - (VIEW_WIDTH * TILE_SIZE) / 2.0 + TILE_SIZE / 2.0;
        double targetY = player.getY() * TILE_SIZE - (VIEW_HEIGHT * TILE_SIZE) / 2.0 + TILE_SIZE / 2.0;

        targetX = clamp(targetX, 0, board.getWidth() * TILE_SIZE - VIEW_WIDTH * TILE_SIZE);
        targetY = clamp(targetY, 0, board.getHeight() * TILE_SIZE - VIEW_HEIGHT * TILE_SIZE);

        cameraX += (targetX - cameraX) * CAMERA_LERP;
        cameraY += (targetY - cameraY) * CAMERA_LERP;
    }

    /**
     * Main rendering method called every frame.
     * It updates the camera position and tells the renderer to draw the current state.
     * @param board the board data to render
     */
    public void render(Board board) {
    if (board == null) return;
            Player player = board.getPlayer();
        if (player == null) return;

        updateCamera(player, board);
        boardRenderer.render(board, cameraX, cameraY);
        boardRenderer.updateGlow(1.0 / getTickRate());
    }
    
    /**
     * Sets up the JavaFX Timeline for the game loop.
     * This ensures the game updates at a fixed tick rate defined in the engine.
     */
    private void initGameLoop() {
        double fps = getTickRate();
        System.out.println("Initializing game loop with tickRate=" + fps);

        Duration dt = Duration.millis(1000.0 / fps);
        System.out.println("Frame duration: " + dt.toMillis() + " ms");

        gameLoop = new Timeline(new KeyFrame(dt, e -> {
            if (isRunning()) {
                updateGame();
                render(getBoard());
                displayHUD(getPlayer());
            }
        }));
        gameLoop.setCycleCount(Animation.INDEFINITE);
    }

    /**
     * Updates the Heads-Up Display with current player stats.
     * It draws the heart icons and updates the text label for gears and engines.
     * @param player the player whose stats we are showing
     */
    public void displayHUD(Player player) {
        int currentHearts = player.getHealth() / 20;
        int maxHearts = player.getMaxHealth() / 20;

        if (heartFull == null) {
            // there are diff dimension hearts we cna adjust as we like dutring future testing
            heartFull = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/assets/heart_ui_32.png"))
            );
        }

        HBox heartsBox = new HBox(4);

        for (int i = 0; i < maxHearts; i++) {
            ImageView iv = new ImageView(heartFull);
            iv.setFitWidth(32);
            iv.setFitHeight(32);
            iv.setTranslateY(6);

            // filled vs empty heart
            if (i < currentHearts) {
                iv.setOpacity(1.0);   // full
            } else {
                iv.setOpacity(0.2);   // dimmed when lost heart
            }

            heartsBox.getChildren().add(iv);
        }

        String hudText = String.format(
            "Score: %d   Gears: %d/16   Engines: %d/4",
            player.getScore(),
            player.getGears(),
            player.getRepairedEngines()
        );

        hudLabel.setText(hudText);

        hudBar.getChildren().setAll(heartsBox, hudLabel);
    }



    /**
     * Pauses the game loop and shows the pause overlay.
     * Also plays the specific sound effect for opening the menu.
     */
    public void showPauseMenu() {
        this.setRunning(false);
        this.pause_menu.showPauseMenu(true);
        this.pause_menu.requestFocus(); 
        SoundManager.getInstance().playSoundEffect("pause_on.wav");
    }
    
    /**
     * Triggers the game over state and plays the sad sound effect.
     * It sets the final stats on the UI before making it visibile.
     */
    public void showGameOver() {
        this.setRunning(false);
        this.game_over_menu.setFinalStats(
            getPlayer().getScore(), 
            getPlayer().getGears(), 
            getPlayer().getRepairedEngines()
        );

        this.game_over_menu.setVisible(true);
        SoundManager.getInstance().stopMusic();
        SoundManager.getInstance().playSoundEffect("game_over.wav");
    }

    /**
     * Displays the victory screen when the player escapes.
     * Stops the background music and plays the winning jingle.
     */
    public void showGameWon() {
        this.setRunning(false);

        this.game_won_menu.setFinalStats(
            getPlayer().getScore(), 
            getPlayer().getGears(), 
            getPlayer().getRepairedEngines()
        );

        this.game_won_menu.setVisible(true);
        SoundManager.getInstance().stopMusic();
        SoundManager.getInstance().playSoundEffect("game_won.wav");
    }

    private void saveGame() {
        System.out.println("Saving game... (not implemented)");
        SoundManager.getInstance().playSoundEffect("save_game.wav");
    }

    private void goToMainMenu() {
        System.out.println("Returning to main menu...");
        SoundManager.getInstance().stopMusic();

        MenuUI menu = new MenuUI();

        try {
            Scene currentScene = primaryStage.getScene();

            if (currentScene != null) {
                currentScene.setRoot(menu.buildMenuLayout(primaryStage));
            } else {
                menu.start(primaryStage);
            }

            primaryStage.setTitle("Inside The Mist");
            primaryStage.setFullScreen(true);
            primaryStage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
            primaryStage.setFullScreenExitHint("");
            System.out.println("Main Menu restored without flicker.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hidePauseMenu() {
        this.pause_menu.showPauseMenu(false);
        this.setRunning(true);
        SoundManager.getInstance().playSoundEffect("pause_off.wav");
    }

    @Override
    public void restartGame() {
        super.restartGame();
        this.game_over_menu.setVisible(false);
        this.game_won_menu.setVisible(false);
    }

    @Override
    public void startGame() {
        super.startGame();   
        if (gameLoop != null) {
            gameLoop.play();
        }
        System.out.println("GameDisplay: Game loop started!");
    }

    // @Override
    // public void handleInteract() { // (AL's code is here)
    //     Player player = getPlayer();
    //     Board board = getBoard();
    //     int x = player.getX();
    //     int y = player.getY();

    //     Engine eng = board.getEngineAt(x, y);
    //     if (eng != null && !eng.isRepaired()) {
    //         Engine.RepairResult result = eng.repair(player);
    //         switch (result) {
    //             case SUCCESS:
    //                 notification.showSuccessNotification("Engine Repaired!");
    //                 break;
    //             case NOT_ENOUGH_GEARS:
    //                 notification.showErrorNotification("Not Enough Gears! (Need 4)");
    //                 break;
    //             case ALREADY_REPAIRED:
    //                 notification.showWarningNotification("Engine Already Repaired!");
    //                 break;
    //             default:
    //                 notification.showErrorNotification("Repair Failed!");
    //                 break;
    //         }
    //         return;
    //     } else if (eng != null && eng.isRepaired()) {
    //         notification.showWarningNotification("Engine Already Repaired!");
    //     }

    //     if (board.isExit(x, y)) {
    //         if (player.getRepairedEngines() >= 4) {
    //             running = false;
    //             showGameWon();
    //         } else {
    //             notification.showWarningNotification("Repair All 4 Engines First!");
    //         }
    //     }
    // }

    /**
     * Callback for when an engine is fixed.
     */
    @Override
    public void onEngineRepaired() {
        notification.showSuccessNotification("Engine repaired!");
    }

    /**
     * Callback when the user tries to repair but has insufficient resources.
     */
    @Override
    public void onRepairFailedNotEnoughGears() {
        notification.showErrorNotification("Not enough gears!");
    }

    /**
     * Callback if the user interacts with an already active engine.
     */
    @Override
    public void onEngineAlreadyRepaired() {
        notification.showWarningNotification("Engine already repaired!");
    }

    /**
     * Callback when the user tries to leave without finishing the objective.
     */
    @Override
    public void onExitBlocked() {
        notification.showWarningNotification("Repair all engines first!");
    }

    /**
     * Handler for the game winning condition.
     */
    @Override
    public void onGameWon() {
        this.setRunning(false);
        showGameWon();
    }

    /**
     * Handler for the game loss condition (death).
     */
    @Override
    public void onGameOver() {
        this.setRunning(false);
        showGameOver();
    }

    /**
     * Triggered when the user hits the ESC key.
     */
    @Override
    public void onPauseRequested() {
        showPauseMenu();
    }

    /**
     * Triggered when the user hits the Q key or quit button.
     */
    @Override
    public void onQuitRequested() {
        showGameOver();
    }
}