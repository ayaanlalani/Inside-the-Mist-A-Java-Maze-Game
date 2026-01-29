package ca.sfu.cmpt276.insidethemist;

/**
 * Defines the contract for game events that the UI needs to handle.
 * I created this interface to separate the game logic from the display code.
 * This makes it easier to test the engine without loading JavaFX.
 */
public interface GameEvents {
    
    /**
     * Called when an engine is succefully repaired.
     */
    void onEngineRepaired();

    /**
     * Triggered when the player tries to repair but lacks gears.
     */
    void onRepairFailedNotEnoughGears();

    /**
     * Fired when interacting with an already active engine.
     */
    void onEngineAlreadyRepaired();

    /**
     * Called when the player tries to exit without finishing tasks.
     */
    void onExitBlocked();

    /**
     * Triggered when the game is won.
     */
    void onGameWon();

    /**
     * Triggered when the game is lost (e.g. player dyes).
     */
    void onGameOver();

    /**
     * Request to open the pause menu.
     */
    void onPauseRequested();

    /**
     * Request to quit the aplication.
     */
    void onQuitRequested();
}