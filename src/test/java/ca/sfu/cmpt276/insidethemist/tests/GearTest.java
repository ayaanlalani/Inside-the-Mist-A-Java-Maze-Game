package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Gear class:
 * Ensures correct scoring and gear collection behavior.
 * It verifies that items are colected properly by the player.
 */
public class GearTest {

    /**
     * Verifies that collecting a gear increments the count.
     * Checks if the score updates corectly.
     */
    @Test
    void collectIncreasesScoreAndGearsByOne() {
        // When collected, gear adds score and +1 gear count
        Player p = new Player(1, 1);
        Gear gear = new Gear(new Point(3, 4));

        gear.collect(p);
        assertEquals(Gear.SCORE_VALUE, p.getScore());
        assertEquals(1, p.getGears());
    }

    /**
     * Ensures no crashs occur when the player is null.
     * This handles edge cases where the entity might be missing.
     */
    @Test
    void collectOnNullPlayerDoesNothing() {
        // Should not crash when player is null
        Gear gear = new Gear(new Point(3, 4));
        assertDoesNotThrow(() -> gear.collect(null));
    }

    /**
     * Checks if the cordinates are stored right.
     * Verifies the position getter.
     */
    @Test
    void gearStoresPositionCorrectly() {
        // Ensure stored coordinates match
        Point pos = new Point(5, 6);
        Gear gear = new Gear(pos);
        assertEquals(5, gear.getPosition().getX());
        assertEquals(6, gear.getPosition().getY());
    }
}