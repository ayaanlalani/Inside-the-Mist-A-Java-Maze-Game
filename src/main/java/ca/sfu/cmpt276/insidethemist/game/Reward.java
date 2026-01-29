package ca.sfu.cmpt276.insidethemist.game;

/**
 * This class epresents a reward object that the player can collect during the game.
 * <p>
 * Each reward has a position on the map and a point value.
 */
public abstract class Reward {

    protected final Point position;
    protected final int value;

    /**
     * Creates a reward with a specific map position and point value.
     *
     * @param position the location of the reward in the game world
     * @param value    the amount of points the reward gives when collected
     */
    protected Reward(Point position, int value) {
        this.position = position;
        this.value = value;
    }

    /**
     * Returns the position of this reward.
     *
     * @return the Point representing the reward's location
     */
    public Point getPosition() { return position; }

    /**
     * Returns the point value this reward gives.
     *
     * @return the numeric value granted when collected
     */
    public int getValue() { return value; }

    /**
     * Allows the player to collect this reward and receive its effects.
     *
     * @param player the player interacting with the reward
     */
    public abstract void collect(Player player);
}
