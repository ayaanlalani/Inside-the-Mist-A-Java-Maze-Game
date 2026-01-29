package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;

/**
 * Controls the main game flow and coordinates logic between compnents.
 * It manages the update loop, physics, and game state transitions.
 * I decided to split the systems up to make the code cleaner.
 * This class ensures that everything runs in sync.
 */
public class GameEngine {

    public double elapsedTime;
    private int tickRate = 60;

    private final java.util.Random rng = new java.util.Random();

    private final Board board;
    private final Player player;
    private GameController controller;
    private CollisionSystem collisions;
    private EnemySystem enemies;
    private HazardSystem hazards;
    private final GameStateSystem gameState;
    
    /**
     * Creates the engine and initializes all sub-systems.
     * @param board the game grid
     * @param player the user controlled entity
     */
    public GameEngine(Board board, Player player) {
        this.board = board;
        this.player = player;
        this.collisions = new CollisionSystem(board, player);
        this.enemies = new EnemySystem(board, player);
        this.hazards = new HazardSystem(board, player, rng);
        this.gameState = new GameStateSystem(board, player, enemies);
    }

    /**
     * Attaches the input controller.
     * @param controller the input handler
     */
    public void setController(GameController controller) {
        this.controller = controller;
    }

    /**
     * Pauses or resumes the game loop logic.
     * @param running true to run, false to pause
     */
    public void setRunning(boolean running) {
        gameState.setRunning(running);
    }

    /**
     * Connects the event callbacks for collisions and state changes.
     * @param events the listener interface
     */
    public void setEvents(GameEvents events) {
        this.collisions.setEvents(events);
        this.gameState.setEvents(events);
    }
    
    private static boolean ingameMusicStarted = false;

    /**
     * Begins the game execution.
     * Resets timers and starts background music if needed.
     */
    public void startGame() {
        gameState.start();
        elapsedTime = 0.0;
        System.out.println("Game started");

        // ensure in-game music is started only once, but then plays always
        if (!GameEngine.ingameMusicStarted) {
            SoundManager.getInstance().playMusic("ingame_music.wav");
            GameEngine.ingameMusicStarted = true;
        }
    }

    /**
     * The main tick function called by the display loop.
     * It updates physics, AI, and hazards based on the delta time.
     * It skips updates if the game is paused.
     */
    public void updateGame() {

        if (!gameState.isRunning()) return;

        double delta = 1.0 / tickRate;

        elapsedTime += delta;
        
        if (controller != null) controller.update(delta);
        hazards.update(delta);
        enemies.update();
        collisions.update();
        gameState.update(delta);
    }

    /**
     * Resets the game state to the initial values.
     * Useful for when the player dyes or wins.
     */
    public void restartGame() {
        System.out.println("Restarting game...");
        gameState.restart();
        System.out.println("Game restarted");
    }

    public int getTickRate() { return tickRate; }
    public boolean isRunning() { return gameState.isRunning(); }
    public Board getBoard() { return board; }
    public Player getPlayer() { return player; }

}