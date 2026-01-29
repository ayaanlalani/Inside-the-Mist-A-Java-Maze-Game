package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;

/**
 * Manages the high-level state of the current game session.
 * I put the win/loss logic here to keep the engine clean.
 * It tracks if the game is runing or paused and handles map reloading.
 */
public class GameStateSystem {
    private final Board board;
    private final Player player;
    private final EnemySystem enemies;
    private GameEvents events;

    private boolean running = false;
    private int score = 0;

    /**
     * Creates the state system with references to core components.
     * @param board the game grid
     * @param player the user controlled entity
     * @param enemies the AI manager
     */
    public GameStateSystem(Board board, Player player, EnemySystem enemies) {
        this.board = board;
        this.player = player;
        this.enemies = enemies;
    }

    /**
     * Connects the UI event listener.
     * @param events the interface for callbacks
     */
    public void setEvents(GameEvents events) {
        this.events = events;
    }

    /**
     * Initializes the game session.
     * It resets the player and spawns enemys.
     */
    public void start() {
        player.reset();
        board.setPlayer(player);
        enemies.spawnInitialEnemies();
        System.out.println("Game started");
        running = true;
    }

    /**
     * Reloads the map and resets everything.
     * Used when the player wants to try agian.
     */
    public void restart() {
        running = false;
        

        SoundManager sm = SoundManager.getInstance();
        sm.stopMusic();
        sm.playMusic("ingame_music.wav");
        Board newBoard = MapLoader.load("/maps/DigitalMap.txt");
        board.copyFrom(newBoard);
        player.reset();
        board.setPlayer(player);

        start();
    }

    /**
     * Checks if the player has won.
     * Verify that enough gears are colected and engines fixed.
     * @return true if victory conditions are met
     */
    public boolean checkWinCondition() {
        // Win condition: collected 16 gears and repaired 4 engines
        return player.getGears() >= 16 && player.getRepairedEngines() >= 4;
    }

    /**
     * Checks if the player has lost.
     * Usually hapens when health hits zero.
     * @return true if the player is dead
     */
    public boolean checkLoseCondition() {
        // Player loses when health reaches 0 (no hearts left)
        return player.getHealth() <= 0;
    }

    public boolean isRunning() {
        return running;
    }
    
    public void setRunning(boolean running) {
        this.running = running;
    }

    /**
     * Main state update loop.
     * Checks for win/loss conditions every frmae.
     * @param deltaTime time passed since last update
     */
    public void update(double deltaTime){
        if (!running) return;
        
        score = player.getScore();

        if (checkWinCondition()){
            running = false;
            events.onGameWon();
        }
        if (checkLoseCondition()){
            running = false;
            events.onGameOver();
        }
    }

}