package ca.sfu.cmpt276.insidethemist;
import ca.sfu.cmpt276.insidethemist.game.*;
/**
 * Manges physics and overlapping entities for the entire level.
 * It checks the cordinates of the player against all other moving
 * things to see if they hit each other.
 * I decided to keep the logic separate from the main loop to make it easier to read.
 * This helps prevent bugs when addding new features later on.
 */
public class CollisionSystem {
    private final Board board;
    private final Player player;
    private GameEvents events;

    /**
     * Inits the system.
     * @param board the game level
     * @param player main charactor
     */
    public CollisionSystem(Board board, Player player) {
        this.board = board;
        this.player = player;
    }

    /**
     * Hook up the callbacks.
     * @param events the events listner
     */
    public void setEvents(GameEvents events) {
        this.events = events;
    }

    /**
     * Runs every frame to check collisons.
     */
    public void update() {
        for (Entity e : board.getEntities()) {
            if (e.getX() == player.getX() && e.getY() == player.getY()) {
                events.onGameOver();
                return;
            }
        }
    }
}
