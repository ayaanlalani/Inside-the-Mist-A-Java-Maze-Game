package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Barrier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Barrier entity, which blocks movement.
 * I added these tests to make sure wallss actually stop players.
 * It verifyies the basic propertys of the static obstacles.
 */
public class BarrierTest {

    /**
     * Verifies that the constructor sets the position correctly.
     * Checks if the x and y cordinates are stored right.
     */
    @Test
    void constructorSetsPosition() {
        Barrier barrier = new Barrier(4, 7);

        // getX() and getY() are inherited from Entity
        assertEquals(4, barrier.getX(), "Barrier X coordinate should come from constructor");
        assertEquals(7, barrier.getY(), "Barrier Y coordinate should come from constructor");
    }

    /**
     * Ensures the barrier alwys reports itself as blocking.
     * This is crucial for the pathfinding to see it as an obsatcle.
     */
    @Test
    void barrierIsAlwaysBlocking() {
        Barrier barrier = new Barrier(0, 0);
        assertTrue(barrier.isBlocking(), "Barrier should always report as blocking");
    }

    /**
     * Checks that the update methood does not throw exceptions.
     * Even though it does nothing, calling it shouldn't cause crashing.
     */
    @Test
    void updateDoesNotThrow() {
        Barrier barrier = new Barrier(1, 1);

        // Currently update() does nothing, but we call it to ensure coverage
        assertDoesNotThrow(barrier::update,
                "Calling update() on Barrier should not throw any exception");
    }
}