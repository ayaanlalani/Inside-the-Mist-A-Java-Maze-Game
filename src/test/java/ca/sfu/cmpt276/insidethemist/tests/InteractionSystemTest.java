package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.GameEvents;
import ca.sfu.cmpt276.insidethemist.InteractionSystem;
import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for InteractionSystem.
 * It verifyies that the interaction logic flows corectly between entities.
 * Ensures that events are dispatched to the UI layer properly.
 */
public class InteractionSystemTest {

    private static class FakeGameEvents implements GameEvents {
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
     * Verifies that repair works when resources are sufficent.
     * Checks score updates and gear consumtion logic.
     */
    @Test
    void repairsEngineWhenEnoughGears() {
        Board board = new Board(10, 10);
        Player player = new Player(3, 3);
        board.setPlayer(player);

        Engine engine = new Engine(3, 3);
        board.addEngine(engine);

        FakeGameEvents events = new FakeGameEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        // Give player enough gears
        player.addGear(Engine.REQUIRED_GEARS);

        int scoreBefore = player.getScore();
        int repairedBefore = player.getRepairedEngines();

        interaction.handleInteract();

        assertTrue(engine.isRepaired(), "Engine should be repaired");
        assertEquals(repairedBefore + 1, player.getRepairedEngines());
        assertEquals(scoreBefore + Engine.REPAIR_SCORE, player.getScore());
        assertEquals(0, player.getGears(), "Required gears should be consumed");

        assertTrue(events.engineRepaired, "onEngineRepaired should be fired");
        assertFalse(events.notEnoughGears);
        assertFalse(events.engineAlreadyRepaired);
    }

    /**
     * Ensures repair failes gracefully without enough items.
     * No gears should be taken if the repair is not succesful.
     */
    @Test
    void failsRepairWhenNotEnoughGears() {
        Board board = new Board(10, 10);
        Player player = new Player(3, 3);
        board.setPlayer(player);

        Engine engine = new Engine(3, 3);
        board.addEngine(engine);

        FakeGameEvents events = new FakeGameEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        // Player has 0 gears
        assertEquals(0, player.getGears());

        interaction.handleInteract();

        assertFalse(engine.isRepaired(), "Engine should not be repaired");
        assertTrue(events.notEnoughGears, "Not-enough-gears callback should fire");
        assertFalse(events.engineRepaired);
    }

    /**
     * Checks that interacting with a repaired engine warns the player.
     * Prevents wasted actions on completed objectss.
     */
    @Test
    void reportsAlreadyRepairedEngine() {
        Board board = new Board(10, 10);
        Player player = new Player(3, 3);
        board.setPlayer(player);

        Engine engine = new Engine(3, 3);
        player.addGear(Engine.REQUIRED_GEARS);
    engine.repair(player);
    assertTrue(engine.isRepaired());
        board.addEngine(engine);

        FakeGameEvents events = new FakeGameEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        interaction.handleInteract();

        assertTrue(events.engineAlreadyRepaired, "Should warn engine already repaired");
        assertFalse(events.engineRepaired);
        assertFalse(events.notEnoughGears);
    }

    /**
     * Trigers victory when exit is reached with all tasks done.
     * Ensures the win condition is met properly.
     */
    @Test
    void triggersGameWonWhenOnExitWithFourEngines() {
        Board board = new Board(10, 10);
        Player player = new Player(5, 5);
        board.setPlayer(player);

        board.setExit(5, 5);

        // Simulate 4 engines already repaired
        for (int i = 0; i < 4; i++) {
            player.onEngineRepaired();
        }
        assertEquals(4, player.getRepairedEngines());

        FakeGameEvents events = new FakeGameEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        interaction.handleInteract();

        assertTrue(events.gameWon, "Game should be won when exiting with 4 engines");
        assertFalse(events.exitBlocked);
    }

    /**
     * Prevents exiting if the work is incomplet.
     * The player must finish repairs before leaving the level.
     */
    @Test
    void blocksExitWhenNotEnoughEnginesRepaired() {
        Board board = new Board(10, 10);
        Player player = new Player(5, 5);
        board.setPlayer(player);

        board.setExit(5, 5);

        // 0 repaired engines
        assertEquals(0, player.getRepairedEngines());

        FakeGameEvents events = new FakeGameEvents();
        InteractionSystem interaction = new InteractionSystem(board, player, events);

        interaction.handleInteract();

        assertTrue(events.exitBlocked, "Exit should be blocked without all engines repaired");
        assertFalse(events.gameWon);
    }
}