package ca.sfu.cmpt276.insidethemist.game;

/**
 * Represents one of the engines scattered across the map that the player must fix.
 * Each engine needs a certain number of gears and gives a score bonus when repaired,
 * making them a key objective during the escape.
 */
public class Engine {

    public static final int REQUIRED_GEARS = 4;
    public static final int REPAIR_SCORE   = 100;

    private final int x;
    private final int y;
    private boolean repaired = false;

    /**
     * Creates an engine at the given map position.
     * It's basically a small machine waiting for enough gears to get running again.
     *
     * @param x the engine’s x-position
     * @param y the engine’s y-position
     */
    public Engine(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the engine’s x-coordinate.
     *
     * @return the x-position
     */
    public int getX(){ return x; }

    /**
     * Returns the engine’s y-coordinate.
     *
     * @return the y-position
     */
    public int getY(){ return y; }

    /**
     * Checks if this engine sits at the given tile.
     * Helpful when the player stands nearby and the game needs to confirm it.
     *
     * @param px x to compare
     * @param py y to compare
     * @return true if the coordinates match
     */
    public boolean isAt(int px, int py){ return this.x == px && this.y == py; }

    /**
     * Indicates whether this engine has already been repaired.
     *
     * @return true if repaired
     */
    public boolean isRepaired(){ return repaired; }
    
    /**
     * Attempts to repair the engine using the player's gears.
     * If successful, the player earns a score bonus and the engine permanently switches to its repaired state.
     *
     * @param p the player trying to fix the engine
     * @return a RepairResult describing what happened
     */
    public RepairResult repair(Player p) {
        if (p == null) return RepairResult.INVALID_PLAYER;
        if (repaired) return RepairResult.ALREADY_REPAIRED;
        
        if (p.useGears(REQUIRED_GEARS)) {
            this.repaired = true;
            p.addScore(REPAIR_SCORE);
            p.onEngineRepaired();
            return RepairResult.SUCCESS;
        } else {
            return RepairResult.NOT_ENOUGH_GEARS;
        }
    }
    
    /**
     * Results that describe how an engine repair attempt turned out.
     * It’s a tiny state machine, but it keeps the logic clean and easy to follow.
     */
    public enum RepairResult {
        SUCCESS,
        NOT_ENOUGH_GEARS,
        ALREADY_REPAIRED,
        INVALID_PLAYER
    }

    /**
     * Returns a readable description of the engine's position and state.
     * I mostly use this for debugging when engines behave a bit funky.
     *
     * @return a string representing the engine
     */
    @Override
    public String toString() {
        return "Engine{x=" + x + ", y=" + y + ", repaired=" + repaired + "}";
    }
}
