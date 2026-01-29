package ca.sfu.cmpt276.insidethemist.game;

/**
 * A small collectible bonus that gives the player either extra score or a helpful effect,
 * depending on its type.  
 * These items are usually quick boosts, nothing too fancy but still super handy.
 */
public class BonusItem extends Reward {

    /**
     * Lists the different kinds of bonus items the player can find,
     * each offering its own small perk when picked up.
     */
    public enum Type { MEDKIT, MAP }

    /**
     * Determines how many points this item awards based on its type.
     * Some items give a modest bonus, others give a little more kick.
     *
     * @param type the kind of bonus item
     * @return the number of score points tied to that item
     */
    public static int scoreOf(Type type) {
        if (type == Type.MEDKIT) {
            return 150;
        }
        return 200;
    }

    /**
     * Returns the healing effect for the chosen item type.
     * Only medkits restore health, and they give a small but noticeable bump.
     *
     * @param type the kind of bonus item
     * @return the health value restored when collected
     */
    public static int healthOf(Type type) {
        if (type == Type.MEDKIT) {
            return 40;
        }
        return 0;
    }

    private final Type type;

    /**
     * Creates a bonus item at a specific location, with its score value
     * automatically chosen based on the type.  
     * Pretty straightforward little helper object.
     *
     * @param type the category of bonus (like medkit or map)
     * @param pos  where the item sits on the game map
     */
    public BonusItem(Type type, Point pos) {
        super(pos, scoreOf(type));
        this.type = type;
    }

    /**
     * Reveals what kind of bonus this item represents.
     *
     * @return the type of this bonus item
     */
    public Type getType() {
        return type;
    }

    /**
     * Applies the effects of the bonus to the player who picks it up.
     * Every bonus boosts score, and medkits also restore a bit of health,
     * which can honestly be a lifesaver when things get rough.
     *
     * @param player the player collecting this item
     */
    @Override
    public void collect(Player player) {
        if (player == null) return;

        player.addScore(value);

        if (type == Type.MEDKIT) {
            player.addHealth(healthOf(type));
        }
    }
}
