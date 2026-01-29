package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Engine class:
 * Verifies repair logic, gear consumption, and scoring.
 * It ensurees that the interaction with engines behaves corectly.
 */
public class EngineTest {

    /**
     * Checks if repair works when condtions are met.
     * Verifies gear consumtion and score updates.
     */
    @Test
    void repairSucceedsWhenPlayerHasEnoughGears() {
        // A player with >= REQUIRED_GEARS should succeed and consume gears
        Player p = new Player(1, 1);
        p.addGear(Engine.REQUIRED_GEARS);
        Engine e = new Engine(3, 4);

        Engine.RepairResult result = e.repair(p);

        assertEquals(Engine.RepairResult.SUCCESS, result);
        assertTrue(e.isRepaired());
        assertEquals(0, p.getGears());
        assertEquals(Engine.REPAIR_SCORE, p.getScore());
        assertEquals(1, p.getRepairedEngines());
    }

    /**
     * Ensures repair fails properly without enough resources.
     * No gears should be lost in this case to prevent player frustation.
     */
    @Test
    void repairFailsWhenNotEnoughGears() {
        // Fails and does not consume gears or add score
        Player p = new Player(1, 1);
        p.addGear(2);
        Engine e = new Engine(3, 4);

        Engine.RepairResult result = e.repair(p);
        assertEquals(Engine.RepairResult.NOT_ENOUGH_GEARS, result);
        assertFalse(e.isRepaired());
        assertEquals(2, p.getGears());
        assertEquals(0, p.getScore());
    }

    /**
     * Verifies that fixing an engine twice doesn't work.
     * It should return the already repaired status imediatly.
     */
    @Test
    void repairingAlreadyRepairedEngineReturnsAlreadyRepaired() {
        // Second repair attempt should return ALREADY_REPAIRED
        Player p = new Player(1, 1);
        p.addGear(Engine.REQUIRED_GEARS * 2);
        Engine e = new Engine(3, 4);

        e.repair(p);
        Engine.RepairResult second = e.repair(p);
        assertEquals(Engine.RepairResult.ALREADY_REPAIRED, second);
    }

    /**
     * Edge case test for null player input.
     * Prevents crashs when reference is missing.
     */
    @Test
    void repairWithNullPlayerReturnsInvalidPlayer() {
        // Null player should not cause crash and return INVALID_PLAYER
        Engine e = new Engine(3, 4);
        Engine.RepairResult result = e.repair(null);
        assertEquals(Engine.RepairResult.INVALID_PLAYER, result);
        assertFalse(e.isRepaired());
    }
}