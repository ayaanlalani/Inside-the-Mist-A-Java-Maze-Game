package ca.sfu.cmpt276.insidethemist.game;

/**
 * Represents a rectangular patch of mist on the map that lightly punishes the player
 * whenever they move inside it.  
 * Think of it as a spooky, draining area that chips away at your score step by step.
 */
public class Mist {

    public static final int STEP_PENALTY = 20;

    private final int x1, y1, x2, y2;

    /**
     * Creates a mist region defined by two opposite corners.
     * The constructor automatically normalizes the coordinates so that (x1,y1)
     * becomes the top-left corner and (x2,y2) becomes the bottom-right.
     *
     * @param minX one x-bound for the mist area
     * @param minY one y-bound for the mist area
     * @param maxX the opposite x-bound
     * @param maxY the opposite y-bound
     */
    public Mist(int minX, int minY, int maxX, int maxY) {
        this.x1 = Math.min(minX, maxX);
        this.y1 = Math.min(minY, maxY);
        this.x2 = Math.max(minX, maxX);
        this.y2 = Math.max(minY, maxY);
    }

    /**
     * Checks whether a given tile falls inside the mist zone.
     * It’s just a simple bounding-box check but it gets used constantly.
     *
     * @param x the tile’s x-coordinate
     * @param y the tile’s y-coordinate
     * @return true if the point is inside the mist
     */
    public boolean contains(int x, int y) {
        return x >= x1 && x <= x2 && y >= y1 && y <= y2;
    }

    /**
     * Applies the mist’s penalty effect to the player.
     * It reduces score rather than health, which kinda feels like the fog is slowing you down mentally.
     *
     * @param p the player stepping through the mist
     */
    public void applyEffect(Player p) {
        if (p == null) return;
        p.addScore(-STEP_PENALTY);
    }

    /**
     * Returns a human-readable representation of the mist’s bounding box.
     *
     * @return a string describing the mist region
     */
    @Override
    public String toString() {
        return "Mist[(" + x1 + "," + y1 + ")-(" + x2 + "," + y2 + ")]";
    }
}
