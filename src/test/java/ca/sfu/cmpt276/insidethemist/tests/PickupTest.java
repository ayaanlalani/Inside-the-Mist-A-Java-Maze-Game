package ca.sfu.cmpt276.insidethemist.tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import ca.sfu.cmpt276.insidethemist.game.*;

/**
 * Tests for Board pickup functionality.
 * It ensurees that items are removed from the map upon collection.
 * Checks scoring and inventory updates corectly.
 */
public class PickupTest {
    
    private Board board;
    private Player player;
    
    /**
     * Inits the board and player before each test.
     */
    @BeforeEach
    void setUp() {
        board = new Board(10, 8);
        player = new Player(5, 4); // Start at center
        board.setPlayer(player);
    }
    
    /**
     * Verifies that gears are colected and removed.
     * Checks if the score and gear count update properly.
     */
    @Test
    void testGearPickup() {
        // Setup: Place a gear at position (3, 2)
        Point gearPos = new Point(3, 2);
        Gear gear = new Gear(gearPos);
        board.addGear(gear);
        
        // Verify gear is on board
        assertNotNull(board.getGearAt(3, 2));
        
        // Record initial player state
        int initialScore = player.getScore();
        int initialGears = player.getGears();
        
        // Pickup the gear
        board.pickupAt(3, 2, player);
        
        // Verify gear was collected
        assertEquals(initialScore + Gear.SCORE_VALUE, player.getScore());
        assertEquals(initialGears + 1, player.getGears());
        
        // Verify gear was removed from board
        assertNull(board.getGearAt(3, 2));
    }
    
    /**
     * Tests the collection of medkits.
     * Ensures the item disapears from the board after pickup.
     */
    @Test
    void testBonusItemPickup() {
        // Setup: Place aid item at position (7, 1)
        Point aidPos = new Point(7, 1);
        BonusItem aid = new BonusItem(BonusItem.Type.MEDKIT, aidPos);
        board.addBonusItem(aid);
        
        // Verify item is on board
        assertNotNull(board.getBonusItemAt(7, 1));
        
        // Record initial score
        int initialScore = player.getScore();
        
        // Pickup the aid item
        board.pickupAt(7, 1, player);
        
        // Verify aid was collected (should add 150 points)
        assertEquals(initialScore + 150, player.getScore());
        
        // Verify item was removed from board
        assertNull(board.getBonusItemAt(7, 1));
    }
    
    /**
     * Tests the collection of map items.
     * Verifyies the score bonus is aplied.
     */
    @Test
    void testMapItemPickup() {
        // Setup: Place map item at position (2, 6)
        Point mapPos = new Point(2, 6);
        BonusItem map = new BonusItem(BonusItem.Type.MAP, mapPos);
        board.addBonusItem(map);
        
        // Record initial score
        int initialScore = player.getScore();
        
        // Pickup the map item
        board.pickupAt(2, 6, player);
        
        // Verify map was collected (should add 200 points)
        assertEquals(initialScore + 200, player.getScore());
        
        // Verify item was removed from board
        assertNull(board.getBonusItemAt(2, 6));
    }
    
    /**
     * Ensures nothing happens when picking up from an empty tile.
     * Prevents crashs or unexpected behavior.
     */
    @Test
    void testPickupEmptyLocation() {
        // Record initial player state
        int initialScore = player.getScore();
        int initialGears = player.getGears();
        
        // Try to pickup from empty location
        board.pickupAt(1, 1, player);
        
        // Verify nothing changed
        assertEquals(initialScore, player.getScore());
        assertEquals(initialGears, player.getGears());
    }
    
    /**
     * Tests picking up multiple items stacked on one tile.
     * Checks if all effects are aplied at once.
     */
    @Test
    void testMultipleItemsAtSameLocation() {
        // Setup: Place both gear and bonus item at same location
        Point pos = new Point(4, 4);
        Gear gear = new Gear(pos);
        BonusItem aid = new BonusItem(BonusItem.Type.MEDKIT, pos);
        
        board.addGear(gear);
        board.addBonusItem(aid);
        
        // Record initial state
        int initialScore = player.getScore();
        int initialGears = player.getGears();
        
        // Pickup from location with both items
        board.pickupAt(4, 4, player);
        
        // Verify both items were collected
        assertEquals(initialScore + Gear.SCORE_VALUE + 150, player.getScore());
        assertEquals(initialGears + 1, player.getGears());
        
        // Verify both items were removed
        assertNull(board.getGearAt(4, 4));
        assertNull(board.getBonusItemAt(4, 4));
    }
}