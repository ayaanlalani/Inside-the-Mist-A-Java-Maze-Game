package ca.sfu.cmpt276.insidethemist.game;

/**
 * Represents a barrier or wall on the game board.
 * Barriers block movement for characters (player or enemies).
 * 
 * @author Kush
 */
public class Barrier extends Entity {

    /**
     * Constructor for Barrier.
     * @param x the x-coordinate of the barrier
     * @param y the y-coordinate of the barrier
     */
    public Barrier(int x, int y) {
        super(x, y);
    }

     public void update() {
        // no implementation for now
    }

    public boolean isBlocking() {
        return true; }
}
