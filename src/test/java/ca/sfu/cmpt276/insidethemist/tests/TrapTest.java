package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Trap class:
 * Ensures traps correctly damage players and store coordinates.
 * It verifyies that the damage calculation works as excpected.
 */
public class TrapTest {

    /**
     * Checks if the trap reduses health when triggered.
     * Verifies the exact ammount of injury applied to the player.
     */
    @Test
    void triggerReducesPlayerHealthByFixedAmount() {
        // Triggering a trap should reduce health by Trap.HEALTH_DAMAGE
        Player p = new Player(1, 1);
        int max = p.getMaxHealth();
        Trap trap = new Trap(3, 4);

        trap.trigger(p);
        assertEquals(max - Trap.HEALTH_DAMAGE, p.getHealth());
    }

    /**
     * esnures no crashs occur when the target is null.
     * Handles missing referances gracefully.
     */
    @Test
    void triggerOnNullPlayerDoesNothing() {
        // Should not crash on null player
        Trap trap = new Trap(3, 4);
        assertDoesNotThrow(() -> trap.trigger(null));
    }

    /**
     * verfies that the trap location is storeed propely.
     * Checks the getters and string representation.
     */
    @Test
    void trapStoresCoordinatesCorrectly() {
        // Coordinates are stored and printed correctly
        Trap trap = new Trap(7, 9);
        assertEquals(7, trap.getX());
        assertEquals(9, trap.getY());
        assertEquals("Trap(7,9)", trap.toString());
    }
}