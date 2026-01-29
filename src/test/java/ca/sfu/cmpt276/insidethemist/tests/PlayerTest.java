package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Player class:
 * Covers health system, gear usage, scoring, and reset behavior.
 * It verifyies the health system, gear usage, and scoring logic.
 * Ensures reset behavior workss as expected.
 */
public class PlayerTest {

    /**
     * Verifies that a new player starts with defaults.
     * Checks full health, zero score, and empty inventory.
     */
    @Test
    void newPlayerStartsWithFullHealthAndZeroScore() {
        // Verify player starts with full health, zero score, zero gears, and zero engines repaired
        Player p = new Player(1, 1);
        assertEquals(p.getMaxHealth(), p.getHealth());
        assertEquals(0, p.getScore());
        assertEquals(0, p.getGears());
        assertEquals(0, p.getRepairedEngines());
    }

    /**
     * Ensures health doesn't go over the maximun limit.
     * Large heals should be clamped properly.
     */
    @Test
    void addHealthCannotExceedMaxHealth() {
        // Verify addHealth() never exceeds MAX_HEALTH
        Player p = new Player(1, 1);
        int max = p.getMaxHealth();

        p.addHealth(10);  // should not exceed max
        assertEquals(max, p.getHealth());

        p.removeHealth(50);
        p.addHealth(1000);  // large heal should be clamped
        assertEquals(max, p.getHealth());
    }

    /**
     * Checks that health stays non-negative.
     * Preventing weird bugs with negative life.
     */
    @Test
    void removeHealthCannotGoBelowZero() {
        // Verify removeHealth() never goes below zero
        Player p = new Player(1, 1);
        p.removeHealth(9999);
        assertEquals(0, p.getHealth());
        p.removeHealth(20);
        assertEquals(0, p.getHealth());
    }

    /**
     * Tests gear acumulation and consumtion.
     * Ensures we can't spend gears we don't have.
     */
    @Test
    void addGearAndUseGearsWorks() {
        // Test gear accumulation and consumption logic
        Player p = new Player(1, 1);
        p.addGear(3);
        assertEquals(3, p.getGears());

        assertTrue(p.useGears(2)); // consumes 2
        assertEquals(1, p.getGears());

        assertFalse(p.useGears(2)); // not enough gears
        assertEquals(1, p.getGears());
    }

    /**
     * Verifyies the repaired engine counter.
     * Increments when a fix is succesful.
     */
    @Test
    void repairedEnginesCounterIncreases() {
        // Each successful repair increments repaired engine counter
        Player p = new Player(1, 1);
        p.onEngineRepaired();
        p.onEngineRepaired();
        assertEquals(2, p.getRepairedEngines());
    }

    /**
     * Checks if reset restores the initial state.
     * Everything should be wiped clean for a new gam.
     */
    @Test
    void resetResetsPositionScoreGearsEnginesAndHealth() {
        // reset() should restore player to initial state
        Player p = new Player(5, 7);
        p.addScore(100);
        p.addGear(4);
        p.onEngineRepaired();
        p.removeHealth(60);

        p.reset();

        assertEquals(1, p.getX());
        assertEquals(1, p.getY());
        assertEquals(0, p.getScore());
        assertEquals(0, p.getGears());
        assertEquals(0, p.getRepairedEngines());
        assertEquals(p.getMaxHealth(), p.getHealth());
    }
}