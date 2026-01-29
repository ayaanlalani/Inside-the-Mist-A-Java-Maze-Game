package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Player;
import ca.sfu.cmpt276.insidethemist.game.Trap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Player health and death-related beaviour.
 * It checks boundary conditions for health and verifies trap damge.
 * Ensures the player state is consistent during injury and death.
 */
public class PlayerHealthAndDeathTest {

    /**
     * Verifies that health stays within valid bounds.
     * It ensurees values don't go below zero or exceed the maxium.
     */
    @Test
    void healthClampsToZeroAndMax() {
        Player p = new Player(0, 0);

        // initial health should be max
        int max = p.getMaxHealth();
        assertEquals(max, p.getHealth());

        // remove more than max -> clamps to 0
        p.removeHealth(max + 50);
        assertEquals(0, p.getHealth(), "Health should not go below 0");

        // add negative health should do nothing
        p.addHealth(-10);
        assertEquals(0, p.getHealth(), "Adding negative health should be ignored");

        // setHealth clamps to range [0, max]
        p.setHealth(max + 1000);
        assertEquals(max, p.getHealth(), "setHealth should clamp to max");

        p.setHealth(-500);
        assertEquals(0, p.getHealth(), "setHealth should clamp to 0");
    }

    /**
     * Checks if traps deal correct damge.
     * Verifies that enough hits eventualy kill the player.
     */
    @Test
    void trapAppliesDamageAndCanKillPlayer() {
        Player p = new Player(1, 1);
        int before = p.getHealth();

        // Create a trap that deals a fixed damage
        Trap trap = new Trap(1, 1);
        trap.trigger(p);

        assertTrue(p.getHealth() < before, "Trap should decrease player health");

        // Trigger enough traps to kill
        while (p.getHealth() > 0) {
            trap.trigger(p);
        }
        assertEquals(0, p.getHealth(), "Player health should reach zero after repeated trap damage");
    }

    /**
     * Ensures reset puts the player back to default state.
     * It restors health and wipes the score for a fresh start.
     */
    @Test
    void resetRestoresFullHealthAndStats() {
        Player p = new Player(2, 2);
        p.removeHealth(150);
        assertTrue(p.getHealth() < p.getMaxHealth());

        p.reset();
        assertEquals(p.getMaxHealth(), p.getHealth(), "reset should restore full health");
        assertEquals(0, p.getScore(), "reset should clear score");
    }
}