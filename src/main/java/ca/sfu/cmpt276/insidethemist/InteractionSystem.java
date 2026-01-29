package ca.sfu.cmpt276.insidethemist;
import ca.sfu.cmpt276.insidethemist.game.*;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;

/**
 * Manages player interactions with world objects like engines and exits.
 * I extracted this logic to make the main controller smaller and eaiser to read.
 * It also handles the UI requests for pausing and quitting.
 */
public class InteractionSystem {

    private final Board board;
    private final Player player;
    private final GameEvents events;

    /**
     * Creates the interaction system.
     * @param board the game grid
     * @param player the user controlled entity
     * @param events callback interface for UI updates
     */
    public InteractionSystem(Board board, Player player, GameEvents events) {
        this.board = board;
        this.player = player;
        this.events = events;
    }

    /**
     * Determines what interaction to perform based on player location.
     * It checks if there is an engine or exit at the curren coordinates.
     */
    public void handleInteract() {
        int x = player.getX();
        int y = player.getY();

        // Engine interaction
        Engine eng = board.getEngineAt(x, y);
        if (eng != null) {
            handleEngineInteraction(eng);
            return;
        }

        // Exit interaction
        if (board.isExit(x, y)) {
            handleExitInteraction();
        }
    }

    /**
     * Process logic when the player tries to repair an engine.
     * @param eng the engine entity being touched
     */
    private void handleEngineInteraction(Engine eng) {
        if (!eng.isRepaired()) {
            switch (eng.repair(player)) {
                case SUCCESS -> {
                    SoundManager.getInstance().playSoundEffect("engine_repaired.wav");
                    events.onEngineRepaired();
                }
                case NOT_ENOUGH_GEARS -> {
                    SoundManager.getInstance().playSoundEffect("fail.wav");
                    events.onRepairFailedNotEnoughGears();
                }
                default -> {
                    SoundManager.getInstance().playSoundEffect("already.wav");
                    events.onEngineAlreadyRepaired();
                }
            }
        } else {
            SoundManager.getInstance().playSoundEffect("already.wav");
            events.onEngineAlreadyRepaired();
        }
    }

    /**
     * Checks if the win condition is met when touching the exit.
     * If not enough engines are fixxed, it plays a blocked sound.
     */
    private void handleExitInteraction() {
        if (player.getRepairedEngines() >= 4) {
            SoundManager.getInstance().playSoundEffect("victory.wav");
            events.onGameWon();
        } else {
            SoundManager.getInstance().playSoundEffect("blocked.wav");
            events.onExitBlocked();
        }
    }

    /**
     * Forwards the pause command to the event listener.
     */
    public void handlePauseRequested() {
        SoundManager.getInstance().playSoundEffect("ui_click.wav");
        events.onPauseRequested();
    }

    /**
     * Forwards the quit command.
     * This usually happens when the user gives up on the leve.
     */
    public void handleQuitRequested() {
        SoundManager.getInstance().playSoundEffect("ui_click.wav");
        events.onQuitRequested();
    }

}