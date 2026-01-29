package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

/**
 * GameController connects user input to game actions.
 * It handles keyboard events and updates the game state based on what the user presses.
 * I decided to put the input logic here so it doesn't clutter the main class.
 * This class ensures that the game responds smoothly to user comands.
 */
public class GameController {

    private final Board board;
    private final Player player;
    private final GameDisplay display;
    private final InteractionSystem interactions;
    

    private double moveTimer = 0.0;
    private static final double MOVE_INTERVAL = 0.1; 

    /**
     * Constructs a new controller with the necesary dependencies.
     * @param board the game board data
     * @param player the user controlled entity
     * @param display the view component
     */
    public GameController(Board board, Player player, GameDisplay display) {
        this.board = board;
        this.player = player;
        this.display = display;
        this.interactions = new InteractionSystem(board, player, display);
        
    }

    /** Bind key input to actions. */
    private KeyCode currentKey = null;


    /**
     * Attaches key listeners to the provided Scene.
     * This allows us to track when keys are pressed and released.
     * @param scene the JavaFX scene to listen on
     */
    public void bindControls(Scene scene) {
        scene.setOnKeyPressed(e -> currentKey = e.getCode());
        scene.setOnKeyReleased(e -> {
            if (e.getCode() == currentKey) {
                currentKey = null;
            }
        });
    }


    /**
     * Map key to a PlayerAction enum.
     * Converts a raw key code into a semantic game action.
     * @param key the key that was pressed
     * @return the corresponding player action, or NONE
     */
    public PlayerAction mapKeyToAction(KeyCode key) {
        return switch (key) {
            case W    -> PlayerAction.MOVE_UP;
            case A    -> PlayerAction.MOVE_LEFT;
            case S    -> PlayerAction.MOVE_DOWN;
            case D    -> PlayerAction.MOVE_RIGHT;
            case SPACE -> PlayerAction.INTERACT;
            case ESCAPE -> PlayerAction.OPEN_MENU; 
            case Q    -> PlayerAction.QUIT;
            default   -> PlayerAction.NONE;
        };
    }

    /**
     * Map PlayerAction to handleMove.
     * Delegates the action to the appropriate handler method.
     * @param action the action to exectue
     */
    public void handleAction(PlayerAction action) {

        switch (action) {
            case MOVE_UP -> handleMove(Direction.UP);
            case MOVE_LEFT -> handleMove(Direction.LEFT);
            case MOVE_DOWN -> handleMove(Direction.DOWN);
            case MOVE_RIGHT -> handleMove(Direction.RIGHT);
            case INTERACT -> interactions.handleInteract();
            case OPEN_MENU -> interactions.handlePauseRequested();
            case QUIT      -> interactions.handleQuitRequested();
            default -> {}
        }

    }

    private Direction lastDir = null;

    private long lastFootstepTime = 0;
    private static final long FOOTSTEP_COOLDOWN_MS = 235;

    /**
     * Placeholder for handling player movement.
     * Later, this can handle animations, action delays, and more idk
     * @param dir Direction to move
     */
    private void handleMove(Direction dir) {
        if (lastDir != dir) {
            moveTimer = MOVE_INTERVAL;
        }
        lastDir = dir;

        int oldX = player.getX();
        int oldY = player.getY();
        int oldHealth = player.getHealth();

        player.move(dir, board);

        // Only play a footstep if the player ACTUALLY moved to a new tile
        if (player.getX() != oldX || player.getY() != oldY) {
            long now = System.currentTimeMillis();

            if (now - lastFootstepTime >= FOOTSTEP_COOLDOWN_MS &&
                currentKey != null) {

                SoundManager.getInstance().playSoundEffect("footstep.wav");
                lastFootstepTime = now;
            }
        }

        if (player.getHealth() < oldHealth) {
            SoundManager.getInstance().playSoundEffect("hurt.wav");
        }

        if (player.getHealth() <= 0) {
            SoundManager.getInstance().playSoundEffect("death.wav");
        }

        moveTimer = 0;
    }

    /**
     * Gets the currently pressed key.
     * @return the KeyCode of the key currently being held down
     */
    public KeyCode getCurrentKey() {
        return currentKey;
    }

    /**
     * Updates the controller state.
     * Checks if enough time has passed to process another move input.
     * @param delta the time elapsed since the last frame in secconds
     */
    public void update(double delta) {
        if (currentKey == null) return;

        moveTimer += delta;
        if (moveTimer < MOVE_INTERVAL) return;

        handleAction(mapKeyToAction(currentKey));
        moveTimer = 0;
    }
}
