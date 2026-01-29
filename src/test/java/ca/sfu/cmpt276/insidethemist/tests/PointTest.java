package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Point value object.
 * It verifyies that coordinates are stored and retrieved corectly.
 * Checks value semantics to ensure proper comparison logic.
 */
public class PointTest {

    /**
     * Checks if the constructor assignments work.
     * Verifies that getters return the corect values.
     */
    @Test
    void constructorAndGettersWork() {
        Point p = new Point(3, 4);
        assertEquals(3, p.getX(), "X coordinate should match constructor argument");
        assertEquals(4, p.getY(), "Y coordinate should match constructor argument");
    }

    /**
     * Ensures the copy method creates a distinct object.
     * It verifies that the data is preserved during duplicaton.
     */
    @Test
    void copyCreatesEqualButDifferentInstance() {
        Point p1 = new Point(5, 6);
        Point p2 = p1.copy();

        // Same coordinates
        assertEquals(p1, p2, "Copied point should be equal to original");
        // But not the same reference
        assertNotSame(p1, p2, "copy() should create a new instance");
    }

    /**
     * Tests equality logic for points.
     * Points with same coords should be consdered equal.
     */
    @Test
    void equalsAndHashCodeFollowValueSemantics() {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        Point c = new Point(2, 3);

        assertEquals(a, b, "Points with same coordinates should be equal");
        assertEquals(a.hashCode(), b.hashCode(),
                "Equal points must have the same hashCode");

        assertNotEquals(a, c, "Points with different coordinates should not be equal");
    }

    /**
     * Checks the string representation.
     * Useful for debuging output.
     */
    @Test
    void toStringHasExpectedFormat() {
        Point p = new Point(7, 8);
        assertEquals("(7,8)", p.toString(),
                "toString() should follow the format '(x,y)'");
    }
}