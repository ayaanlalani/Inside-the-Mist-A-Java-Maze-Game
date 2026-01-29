package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Mist class:
 * Verifies area containment and score penalty effects.
 * It checks if the fog area is calculated corectly.
 */
public class MistTest {

    /**
     * Verifies the hit detection for the mist region.
     * It checks corners to ensure bounds are acurate.
     */
    @Test
    void containsDetectsPointsInsideAndOutside() {
        // Check that Mist correctly identifies points inside/outside its region
        Mist mist = new Mist(2, 3, 5, 6);
        assertTrue(mist.contains(2, 3));
        assertTrue(mist.contains(5, 6));
        assertTrue(mist.contains(3, 4));
        assertFalse(mist.contains(1, 3));
        assertFalse(mist.contains(6, 6));
    }

    /**
     * Checks the score penalty mechanic.
     * Ensurees the player loses points when the effect is aplied.
     */
    @Test
    void applyEffectReducesScoreByStepPenalty() {
        // applyEffect should reduce player's score by Mist.STEP_PENALTY
        Player p = new Player(1, 1);
        p.addScore(100);
        Mist mist = new Mist(0, 0, 10, 10);

        mist.applyEffect(p);
        assertEquals(100 - Mist.STEP_PENALTY, p.getScore());
    }

    /**
     * Prevents crashs when the target is null.
     * Handles edge cases gracefully.
     */
    @Test
    void applyEffectOnNullPlayerDoesNothing() {
        // Should not throw even if player is null
        Mist mist = new Mist(0, 0, 10, 10);
        assertDoesNotThrow(() -> mist.applyEffect(null));
    }
}