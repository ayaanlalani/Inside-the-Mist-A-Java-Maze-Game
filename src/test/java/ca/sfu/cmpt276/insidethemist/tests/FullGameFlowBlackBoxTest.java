package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.GameEngine;
import ca.sfu.cmpt276.insidethemist.GameEvents;
import ca.sfu.cmpt276.insidethemist.InteractionSystem;

import ca.sfu.cmpt276.insidethemist.game.Board;
import ca.sfu.cmpt276.insidethemist.game.Engine;
import ca.sfu.cmpt276.insidethemist.game.Player;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing for the full game flow.
 * This ensures that the integration between systems works as expected.
 * I used a fake event listner to capture the callbacks from the engine.
 */
public class FullGameFlowBlackBoxTest {

    /**
     * Start JavaFX to allow SoundManager to load without crashing.
     */
    @BeforeAll
    static void initJfx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit already initialized
        }
    }

    private static class FakeGameEvents implements GameEvents {
        boolean won = false;
        boolean exitBlocked = false;
        boolean repaired = false;

        @Override
        public void onGameWon() {
            won = true;
        }

        @Override
        public void onExitBlocked() {
            exitBlocked = true;
        }

        @Override
        public void onEngineRepaired() {
            repaired = true;
        }

        @Override
        public void onRepairFailedNotEnoughGears() {
        }

        @Override
        public void onEngineAlreadyRepaired() {
        }

        @Override
        public void onGameOver() {
        }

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
     * Simulate a full gameplay scenario.
     * Checks if repairing engines and hitting the exit triggers the win state.
     */
    @Test
    void playerRepairsAllEnginesAndEscapes() {
        // Arrange board + player
        Board board = new Board(20, 20);
        Player player = new Player(5, 5);
        board.setPlayer(player);

        // check whether onGameWon() is called
        FakeGameEvents events = new FakeGameEvents();

        InteractionSystem inter = new InteractionSystem(board, player, events);

        // GameEngine still manages running state, tick rate, etc.
        GameEngine engine = new GameEngine(board, player);
        engine.startGame();
        player.setPosition(5, 5);

        // Give the player enough gears to repair 4 engines
        player.addGear(4 * Engine.REQUIRED_GEARS);

        // Repair 4 engines via Engine.repair()
        for (int i = 0; i < 4; i++) {
            Engine e = new Engine(10 + i, 10);
            Engine.RepairResult result = e.repair(player);
            assertEquals(Engine.RepairResult.SUCCESS, result,
                    "Repair " + i + " should succeed with enough gears");
        }

        assertEquals(4, player.getRepairedEngines(),
                "Player should have repaired 4 engines before escaping");

        board.setExit(5, 5);

        inter.handleInteract();

        assertTrue(events.won,
                "Player should win when exiting after repairing 4 engines");
        assertFalse(events.exitBlocked,
                "Exit should not be blocked after 4 repaired engines");
    }
}