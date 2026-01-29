package ca.sfu.cmpt276.insidethemist.game;

/**
 * A simple gear collectible that boosts the player's score and counts toward engine repairs.
 * These are sprinkled around the map and always feel kinda satisfying to pick up.
 */
public class Gear extends Reward {
    public static final int SCORE_VALUE = 50;

    /**
     * Creates a gear at the given location with a fixed score value.
     *
     * @param pos the position where this gear sits on the map
     */
    public Gear(Point pos) { 
        super(pos, SCORE_VALUE); 
    }

    /**
     * Gives the player one gear and a small score bonus when collected.
     * It's a tiny reward, but enough of them really add up during a long run.
     *
     * @param player the player picking up the gear
     */
    @Override
    public void collect(Player player) {
        if (player == null) return;
        player.addScore(value);
        player.addGear(1);
    }
}
