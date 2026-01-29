package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for BonusItem logic.
 * Ensures that collecting items updates the player state corectly.
 * It verifyies score and health changes for different item types.
 */
public class BonusItemTest {

    /**
     * Checks if the medkit restoress health and adds points.
     * Verifies that the player gets the correct amount of healing.
     */
    @Test
    void medkitIncreasesScoreAndHealsHealth() {
        // MEDKIT should increase score and restore health (up to max)
        Player p = new Player(1, 1);
        p.removeHealth(60);
        int healthBefore = p.getHealth();

        BonusItem medkit = new BonusItem(BonusItem.Type.MEDKIT, new Point(2, 2));
        medkit.collect(p);

        assertEquals(BonusItem.scoreOf(BonusItem.Type.MEDKIT), p.getScore());
        assertEquals(healthBefore + BonusItem.healthOf(BonusItem.Type.MEDKIT), p.getHealth());
    }

    /**
     * Ensures healing does not go over the maxium health limit.
     * The health should be clamped to the player's max stat.
     */
    @Test
    void medkitDoesNotExceedMaxHealth() {
        // Healing is clamped to MAX_HEALTH
        Player p = new Player(1, 1);
        p.removeHealth(10);
        BonusItem medkit = new BonusItem(BonusItem.Type.MEDKIT, new Point(2, 2));
        medkit.collect(p);
        assertEquals(p.getMaxHealth(), p.getHealth());
    }

    /**
     * Verifies that the map item only increaes score.
     * It should not have any effect on the player's current health.
     */
    @Test
    void mapOnlyIncreasesScoreButNotHealth() {
        // MAP increases score but does not affect health
        Player p = new Player(1, 1);
        p.removeHealth(40);
        int healthBefore = p.getHealth();

        BonusItem mapItem = new BonusItem(BonusItem.Type.MAP, new Point(4, 5));
        mapItem.collect(p);

        assertEquals(BonusItem.scoreOf(BonusItem.Type.MAP), p.getScore());
        assertEquals(healthBefore, p.getHealth());
    }

    /**
     * Edge case test for null player referance.
     * Collecting an item with no player shouldn't cause a crash.
     */
    @Test
    void collectOnNullPlayerDoesNothing() {
        // Should not throw if player is null
        BonusItem medkit = new BonusItem(BonusItem.Type.MEDKIT, new Point(2, 2));
        assertDoesNotThrow(() -> medkit.collect(null));
    }
}