package ca.sfu.cmpt276.insidethemist.tests;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ca.sfu.cmpt276.insidethemist.game.Direction;

/**
 * Tests for Direction.fromDelta() method.
 * It checks if vector math corectly maps to enum constants.
 * Verifies that invalid inputs return null as excpected.
 */
public class DirectionTest {
    
    /**
     * Checks all valdi primary directions.
     * Ensures UP, DOWN, LEFT, RIGHT map corectly.
     */
    @Test
    void testFromDeltaValidDirections() {
        // Test all valid directions
        assertEquals(Direction.UP, Direction.fromDelta(0, -1));
        assertEquals(Direction.DOWN, Direction.fromDelta(0, 1));
        assertEquals(Direction.LEFT, Direction.fromDelta(-1, 0));
        assertEquals(Direction.RIGHT, Direction.fromDelta(1, 0));
    }
    
    /**
     * Tests invalid combinations return null.
     * Diagonals and stationary inputs should result in no drection.
     */
    @Test
    void testFromDeltaInvalidDirections() {
        // Test invalid combinations return null
        assertNull(Direction.fromDelta(0, 0));   // No movement
        assertNull(Direction.fromDelta(1, 1));   // Diagonal
        assertNull(Direction.fromDelta(-1, -1)); // Diagonal
        assertNull(Direction.fromDelta(1, -1));  // Diagonal
        assertNull(Direction.fromDelta(-1, 1));  // Diagonal
        assertNull(Direction.fromDelta(2, 0));   // Too large
        assertNull(Direction.fromDelta(0, -2));  // Too large
    }
    
    /**
     * Test that we can convert direction to delta and back.
     * This ensures consistency in the enum definistions.
     */
    @Test
    void testFromDeltaRoundTrip() {
        // Test that we can convert direction to delta and back
        for (Direction dir : Direction.values()) {
            Direction result = Direction.fromDelta(dir.dx, dir.dy);
            assertEquals(dir, result);
        }
    }
}