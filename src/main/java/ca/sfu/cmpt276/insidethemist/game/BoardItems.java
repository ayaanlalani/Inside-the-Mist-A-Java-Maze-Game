package ca.sfu.cmpt276.insidethemist.game;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * BoardItems is my small helper class that keeps track of all
 * collectible items on the board. I created this because the Board
 * class was starting to feel cluttered with too many maps.
 *
 * By moving item-specific logic here, I can keep Board cleaner and
 * avoid the “God Class” smell. (Note to myself: extracting this also made some
 * debugging easier.)
 * @author Kush
 */
public class BoardItems {

    //Stores all gears on the board, indexed by their position. 
    private final Map<Point, Gear> gears;

    // Stores all bonus items (Aid / Map) on the board. 
    private final Map<Point, BonusItem> bonusItems;

    /**
     * Constructor initializes the item maps.
     * I keep the structures simple because BoardItems only focuses on items.
     * 
     */
    public BoardItems() {
        gears = new HashMap<>();
        bonusItems = new HashMap<>();
    }

    /**
     * Add a gear to the board.
     * I rely on Gear.getPosition() to avoid duplicating its x/y logic here.
     * 
     */
    public void add(Gear gear) {
        if (gear == null) {
            return;
        }
        Point position = gear.getPosition();
        gears.put(position, gear);
    }

    /**
     * Add a bonus item to the board.
     * Same idea as add(Gear), but for BonusItem.
     * 
     */
    public void add(BonusItem item) {
        if (item == null) {
            return;
        }
        Point position = item.getPosition();
        bonusItems.put(position, item);
    }

    /**
     * Retrieve a gear at the specified coordinates.
     * If there is no gear at that position, this returns null.
     * 
     */
    public Gear gearAt(int x, int y) {
        Point position = new Point(x, y);
        return gears.get(position);
    }

    /**
     * Retrieve a bonus item at the specified coordinates.
     * 
     */
    public BonusItem bonusAt(int x, int y) {
        Point position = new Point(x, y);
        return bonusItems.get(position);
    }

    /**
     * Remove a gear from the board at the given location.
     * 
     */
    public void removeGear(Point position) {
        if (position == null) {
            return;
        }
        gears.remove(position);
    }

    /**
     * Remove a bonus item from the board at the given location.
     * 
     */
    public void removeBonus(Point position) {
        if (position == null) {
            return;
        }
        bonusItems.remove(position);
    }

    /**
     * Get a view of all gears.
     * Note to myself: the returned collection is backed by the original map,
     * so if I need an immutable copy I must wrap it later.
     * 
     */
    public Collection<Gear> allGears() {
        return gears.values();
    }

    /**
     * Get a view of all bonus items.
     * 
     */
    public Collection<BonusItem> allBonus() {
        return bonusItems.values();
    }

    /**
     * Clear ONLY the gears.
     * I added this because Board.clearGears() must not call clear()
     * on the values() collection (that would fail).
     * 
     */
    public void clearGears() {
        gears.clear();
    }

    /**
     * I added this to correctly support Board.clearBonusItems().
     * 
     */
    public void clearBonus() {
        bonusItems.clear();
    }

    /**
     * Copy the contents of another BoardItems instance into this one.
     * I use this when resetting or loading a game state.
     * 
     */
    public void copyFrom(BoardItems other) {
        if (other == null) {
            return;
        }

        gears.clear();
        bonusItems.clear();

        // Deep copy so source and target do not share references
        for (Gear g : other.allGears()) {
            Point p = g.getPosition();
            gears.put(new Point(p.getX(), p.getY()), g);
        }

        for (BonusItem b : other.allBonus()) {
            Point p = b.getPosition();
            bonusItems.put(new Point(p.getX(), p.getY()), b);
        }
    }
}
