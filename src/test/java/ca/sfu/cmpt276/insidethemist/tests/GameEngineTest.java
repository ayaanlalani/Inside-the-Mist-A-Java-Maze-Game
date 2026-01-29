package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.GameEngine;
import ca.sfu.cmpt276.insidethemist.game.Board;
import ca.sfu.cmpt276.insidethemist.game.Enemy;
import ca.sfu.cmpt276.insidethemist.game.Killer;
import ca.sfu.cmpt276.insidethemist.game.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box tests for the GameEngine class.
 * After the refactor, GameEngine is mainly responsible for starting the game and updating the loop.
 * I prefer testing the engine in isolation to make sure the state transistions work.
 */
public class GameEngineTest {

    /**
     * Inits the JavaFX toolkit.
     */
    @BeforeAll
    static void initJfx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit already initialized
        }
    }

    /**
     * startGame should set runing flag and reset player health.
     * It also checks that enemies are spawned correctly.
     */
    @Test
    void startGameInitializesStateAndSpawnsEnemies() {
        Board board = new Board(50, 50);
        Player player = new Player(1, 1);
        board.setPlayer(player);

        GameEngine engine = new GameEngine(board, player);

        // Damage the player first so we can see it get reset.
        player.setHealth(10);

        engine.startGame();

        assertTrue(engine.isRunning(), "Game should be running after startGame()");
        assertEquals(player.getMaxHealth(), player.getHealth(),
                "Player health should be reset to max on game start");

        long enemyCount = board.getEntities().stream()
                .filter(e -> e instanceof Enemy)
                .count();
        long killerCount = board.getEntities().stream()
                .filter(e -> e instanceof Killer)
                .count();

        assertTrue(enemyCount >= 2, "There should be at least 2 Enemy instances after startGame()");
        assertTrue(killerCount >= 1, "There should be at least 1 Killer instance after startGame()");
    }

    /**
     * Checks that the game update loop doesn't crash.
     * It verifies that the game stays runing if no lose condition is met.
     */
    @Test
    void updateGameKeepsRunningWithoutWinOrDeath() {
        Board board = new Board(10, 10);
        Player player = new Player(1, 1);
        board.setPlayer(player);

        GameEngine engine = new GameEngine(board, player);
        engine.startGame();

        assertTrue(engine.isRunning(), "Precondition: game should be running after startGame()");

        int healthBefore = player.getHealth();

        engine.updateGame();

        assertTrue(engine.isRunning(),
                "Game should still be running after a normal update when no win/lose condition is met");
        assertTrue(player.getHealth() <= healthBefore,
                "Player health should not increase during updateGame()");
    }
}