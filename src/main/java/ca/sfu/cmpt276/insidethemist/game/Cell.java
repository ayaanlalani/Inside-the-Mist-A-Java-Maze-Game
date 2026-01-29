package ca.sfu.cmpt276.insidethemist.game;

/**
 * A single tile on the game board that holds basic terrain info and a few simple rules
 * like whether it's walkable or covered in mist.
 * Think of it as a tiny square that helps define the “feel” of the map.
 */
public class Cell {
    
     /**
     * Represents the type of ground a cell can have, such as forest or factory.
     */
    public enum Ground {
        /** A wooded forest tile. */
        FOREST,

        /** A factory-style metal floor tile. */
        FACTORY
    }
    
    private Ground ground = Ground.FOREST;
    private boolean wall = false;
    private boolean walkable;
    private boolean hasMist;

    /**
     * Builds a fresh cell that’s walkable by default and doesn’t have any mist on it yet.
     */
    public Cell() {
        this.walkable = true;
        this.hasMist = false;
    }

    /**
     * Builds a new cell but lets you decide right away if players can step on it.
     *
     * @param walkable true if the cell should allow movement
     */
    public Cell(boolean walkable) {
        this.walkable = walkable;
        this.hasMist = false;
    }

    /**
     * Tells you whether players can move across this cell.
     *
     * @return true if the tile can be walked on
     */
    public boolean isWalkable() {
        return walkable;
    }

    /**
     * Updates whether the cell can be walked on; making it walkable also clears any wall.
     *
     * @param walkable true if the cell should become walkable
     */
    public void setWalkable(boolean walkable) {
        this.walkable = walkable;
        if (walkable) {
            // If a cell becomes walkable, it cannot be a wall.
            this.wall = false;
        }
    }

    /**
     * Checks if this cell contains mist, which can affect visibility or movement depending on the game rules.
     *
     * @return true if mist is present
     */
    public boolean hasMist() {
        return hasMist;
    }

    /**
     * Sets whether this tile is covered in mist.
     *
     * @param hasMist true to mark the tile as misty
     */
    public void setMist(boolean hasMist) {
        this.hasMist = hasMist;
    }

    /**
     * Returns the ground type for this tile, like forest or factory flooring.
     *
     * @return the current ground type
     */
    public Ground getGround() { return ground; }

    /**
     * Updates the ground type of this cell.
     *
     * @param g the new ground category
     */
    public void setGround(Ground g) { this.ground = g; }

    /**
     * Checks whether this tile is marked as a wall, meaning it blocks movement.
     *
     * @return true if this cell is a wall
     */
    public boolean isWall() { return wall; }

    /**
     * Marks this tile as a wall or clears it; setting a wall always makes the tile non-walkable.
     *
     * @param wall true to make this cell a wall
     */
    public void setWall(boolean wall) { 
        this.wall = wall; 
        if (wall) {
            // Walls are not walkable — keep the invariant consistent.
            this.walkable = false;
        }
    }
}
