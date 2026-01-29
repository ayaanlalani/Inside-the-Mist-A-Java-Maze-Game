package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the abstract Reward base class.
 * A small concrete subclass is used to verify behaivor.
 * It checkss basic properties common to all rewards.
 */
public class RewardTest {

    /**
     * Simple concrete Reward implementation for testing.
     * It just adds its value to the player's score when colected.
     */
    private static class TestReward extends Reward {
        public TestReward(Point position, int value) {
            super(position, value);
        }

        @Override
        public void collect(Player player) {
            if (player != null) {
                player.addScore(value);
            }
        }
    }

    /**
     * Verifies that the construtor stores data fields properly.
     * Checkss if the position and value are saved without eror.
     */
    @Test
    void constructorStoresPositionAndValue() {
        Point pos = new Point(2, 3);
        int value = 123;

        TestReward reward = new TestReward(pos, value);

        assertSame(pos, reward.getPosition(),
                "Reward should keep the exact Point reference passed in");
        assertEquals(value, reward.getValue(),
                "Reward value should match constructor parameter");
    }

    /**
     * Ensures the collection logic updates the player score.
     * Verifys that the points are added correctly to the total.
     */
    @Test
    void collectAddsScoreToPlayer() {
        Player player = new Player(1, 1);
        int baseScore = player.getScore();

        TestReward reward = new TestReward(new Point(0, 0), 50);
        reward.collect(player);

        assertEquals(baseScore + 50, player.getScore(),
                "collect() should add reward value to player's score");
    }

    /**
     * Prevents crashs when the target is invalid.
     * Handles null referances gracefuly without throwing exceptions.
     */
    @Test
    void collectWithNullPlayerDoesNotThrow() {
        TestReward reward = new TestReward(new Point(0, 0), 10);

        // Should not throw any exception even when player is null
        assertDoesNotThrow(() -> reward.collect(null),
                "collect(null) should be safe and not throw");
    }
}