package ca.sfu.cmpt276.insidethemist.game;

/**
 * Represents the four basic movement directions on the board,
 * along with their coordinate offsets.  
 * Super simple but basically the backbone of how things move around.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    public final int dx;
    public final int dy;

    /**
     * Creates a direction with a fixed horizontal and vertical step.
     * I use these offsets a ton when shifting characters across the grid.
     *
     * @param dx the horizontal movement amount
     * @param dy the vertical movement amount
     */
    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Converts raw coordinate deltas into a matching direction.
     * If the deltas don't line up with a real direction, we just return null
     * instead of forcing something weird.
     *
     * @param dx the horizontal change (-1, 0, or 1)
     * @param dy the vertical change (-1, 0, or 1)
     * @return the corresponding Direction, or null if there isn't one
     */
    public static Direction fromDelta(int dx, int dy) {
        for (Direction dir : Direction.values()) {
            if (dir.dx == dx && dir.dy == dy) {
                return dir;
            }
        }
        return null;
    }
}
