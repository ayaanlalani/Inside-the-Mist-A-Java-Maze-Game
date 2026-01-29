package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.GameEvents;
import ca.sfu.cmpt276.insidethemist.InteractionSystem;
import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing exercise common faliure scenarios.
 * It checks that the game handles erors and bad inputs gracefuly.
 * Verifies that the player is punished for mistakes.
 */
public class FailureConditionsBlackBoxTest {

    private static class FakeEvents implements GameEvents {
        boolean engineRepaired = false;
        boolean notEnoughGears = false;
        boolean engineAlreadyRepaired = false;
        boolean exitBlocked = false;
        boolean gameWon = false;
        boolean gameOver = false;

        @Override
        public void onEngineRepaired() { engineRepaired = true; }

        @Override
        public void onRepairFailedNotEnoughGears() { notEnoughGears = true; }

        @Override
        public void onEngineAlreadyRepaired() { engineAlreadyRepaired = true; }

        @Override
        public void onExitBlocked() { exitBlocked = true; }

        @Override
        public void onGameWon() { gameWon = true; }

        @Override
        public void onGameOver() { gameOver = true; }

        @Override
        public void onPauseRequested() {
            // Handle pause request

        }
        @Override
        public void onQuitRequested() {
            // Handle quit request
        }
    }

    /**
     * Checks if repairing fails when the player is broke.
     * Ensures that no gears are consummed if the repair doesn't happen.
     */
    @Test
    void repairingEngineWithoutEnoughGearsFails() {
        Board board = new Board(10, 10);
        Player player = new Player(4, 4);
        board.setPlayer(player);

        Engine engine = new Engine(4, 4);
        board.addEngine(engine);

        FakeEvents events = new FakeEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        // Player has 0 gears.
        assertEquals(0, player.getGears());

        interaction.handleInteract();

        assertFalse(engine.isRepaired(), "Engine should not be repaired");
        assertTrue(events.notEnoughGears, "Not-enough-gears callback should fire");
        assertFalse(events.engineRepaired);
    }

    /**
     * Verifies that the exit is blocked if objectives aren't met.
     * The player shouldn't be able to win untill they fix everything.
     */
    @Test
    void exitingBeforeRepairingEnginesIsBlocked() {
        Board board = new Board(10, 10);
        Player player = new Player(2, 2);
        board.setPlayer(player);

        board.setExit(2, 2);    // Player stands on exit

        FakeEvents events = new FakeEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        // Player has 0 repaired engines
        assertEquals(0, player.getRepairedEngines());

        interaction.handleInteract();

        assertTrue(events.exitBlocked, "Exit should be blocked with 0 repaired engines");
        assertFalse(events.gameWon);
    }

    /**
     * Tests that hazards cause heatlh loss.
     * Checks both traps and mist to ensure dammage is calcualted.
     */
    @Test
    void trapsAndMistCauseHealthLoss() {
        // Trap damage
        Board boardTrap = new Board(5, 5);
        Player trapPlayer = new Player(1, 1);
        boardTrap.setPlayer(trapPlayer);

        int trapHealthBefore = trapPlayer.getHealth();

        boardTrap.addTrap(new Trap(1, 1));
        boardTrap.updateTraps(trapPlayer);

        assertTrue(trapPlayer.getHealth() < trapHealthBefore,
                "Stepping on a trap should reduce health");

        // Mist damage
        Board boardMist = new Board(5, 5);
        Player mistPlayer = new Player(2, 2);
        boardMist.setPlayer(mistPlayer);

        int mistHealthBefore = mistPlayer.getHealth();

        boardMist.getCell(2, 2).setMist(true);
        boardMist.applyTileEffects(mistPlayer);

        assertTrue(mistPlayer.getHealth() < mistHealthBefore,
                "Standing in mist should reduce health");
    }
}