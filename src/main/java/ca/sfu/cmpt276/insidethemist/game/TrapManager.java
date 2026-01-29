package ca.sfu.cmpt276.insidethemist.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * I use this class to manage all trap-related responsibilities.
 * My goal was to keep Board cleaner by moving trap storage,
 * queries, and updates into a dedicated component.
 * @author Kush
 */
public class TrapManager {

    private final Map<Point, Trap> traps = new HashMap<>();

    /**
     * I add a trap to the map based on its location.
     *
     * @param trap the trap to add (ignored if null)
     *  
     */
    public void add(Trap trap) {
        if (trap == null) {
            return;
        }
        Point position = new Point(trap.getX(), trap.getY());
        traps.put(position, trap);
    }

    /**
     * I return the trap located at (x, y), or null if none exists.
     *
     * @param x the x-coordinate to check
     * @param y the y-coordinate to check
     * @return the trap at this position, or null if nothing is there
     *  
     */
    public Trap at(int x, int y) {
        Point p = new Point(x, y);
        return traps.get(p);
    }

    /**
     * I expose all traps on the board as a collection.
     *
     * @return a collection of all Trap instances being tracked
     *  
     */
    public Collection<Trap> all() {
        return traps.values();
    }

    /**
     * I remove a trap at a specific point.
     *
     * @param p the location from which the trap should be removed
     *  
     */
    public void remove(Point p) {
        traps.remove(p);
    }

    /**
     * I update traps by checking if the player is standing on one.
     * If so, I trigger it and then remove it.
     *
     * @param player the player whose position I should check 
     *  
     */
    public void update(Player player) {
        if (player == null) {
            return;
        }

        int x = player.getX();
        int y = player.getY();

        Trap trap = at(x, y);
        if (trap != null) {
            trap.trigger(player);
            remove(new Point(x, y));
        }
    }

    /**
     * I report how many traps currently exist.
     *
     * @return the number of traps being tracked
     *  
     */
    public int count() {
        return traps.size();
    }

    /**
     * I check if the trap count has reached the specified limit.
     *
     * @param maxLimit the maximum allowed number of traps
     * @return true if the limit is reached or exceeded, false otherwise
     *  
     */
    public boolean limitReached(int maxLimit) {
        return traps.size() >= maxLimit;
    }

    /**
     * I clear all traps (useful for restarting).
     *  
     */
    public void clear() {
        traps.clear();
    }

    /**
     * I copy all trap data from another TrapManager.
     *
     * @param other the TrapManager whose data should be copied
     *  
     */
    public void copyFrom(TrapManager other) {
        traps.clear();
        traps.putAll(other.traps);
    }
}
