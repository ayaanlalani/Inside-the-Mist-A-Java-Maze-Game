package ca.sfu.cmpt276.insidethemist.game;

/**
 * A simple hazard placed on the map that damages the player when stepped on.
 * Traps hit hard, so bumping into one usually feels like a pretty big mistake.
 */
public class Trap {

    public static final int HEALTH_DAMAGE = 100; // 5 hearts (5 * 20 HP per heart)

    private final int x;
    private final int y;

    /**
     * Creates a trap fixed at the given tile location.
     * These don’t move—they just wait for someone unlucky enough to step on them.
     *
     * @param x trap’s x-position
     * @param y trap’s y-position
     */
    public Trap(int x, int y) { 
        this.x = x; 
        this.y = y; 
    }

    /**
     * Returns the trap’s x-coordinate on the board.
     *
     * @return x-position
     */
    public int getX() { return x; }

    /**
     * Returns the trap’s y-coordinate on the board.
     *
     * @return y-position
     */
    public int getY() { return y; }

    /**
     * Activates the trap, dealing a chunk of damage to the player.
     * I always imagine this as a nasty spring-loaded snap or spike popping up.
     *
     * @param p the player triggering the trap
     */
    public void trigger(Player p) {
        if (p == null) return;
        p.removeHealth(HEALTH_DAMAGE);
    }

    /**
     * Returns a short text representation of the trap’s location.
     *
     * @return a string describing the trap
     */
    @Override
    public String toString() { 
        return "Trap(" + x + "," + y + ")"; 
    }
}
