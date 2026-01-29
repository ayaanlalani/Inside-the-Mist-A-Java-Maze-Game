package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests enemy pathfinding and chase behavior in deterministic scenarios.
 * I wrote these tests to ensure the A* algorithm doesn't get stuck on walls.
 * It sets up small board configuations to verify movement logic.
 */
public class EnemyBehaviorTest {

    /**
     * Inits the JavaFX toolkit so images/sounds don't crash the test.
     */
    @BeforeAll
    static void initJfx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit already initialized, ignore
        }
    }

    /**
     * Verifies that an enemy takes a step toward the player.
     * It checks the X cordinate specifically.
     */
    @Test
    void enemyMovesOneStepTowardsPlayerWhenVisible() {
        Board board = new Board(5, 1);
        // place player at x=2,y=0 and enemy at x=0,y=0
        Player player = new Player(2, 0);
        Enemy enemy = new Enemy(0, 0);
        board.setPlayer(player);

        // Update enemy: should take a single step toward player
        enemy.update(board, player);

        // Expect enemy moved right by one
        assertEquals(1, enemy.getX(), "Enemy should move one step towards player (x)");
        assertEquals(0, enemy.getY(), "Enemy y should remain the same");
    }

    /**
     * Checks if the enemy can navigate around a wall.
     * I added this case becuase enemies were getting stuck on corners.
     */
    @Test
    void enemyFindsPathAroundObstacle() {
        // 3x3 grid: enemy at (0,1), player at (2,1), block middle (1,1)
        Board board = new Board(3, 3);
        Player player = new Player(2, 1);
        Enemy enemy = new Enemy(0, 1);
        board.setPlayer(player);

        // Block the straight path
        board.getCell(1, 1).setWalkable(false);

        // Ensure obstacle set
        assertFalse(board.isWalkable(1, 1));

        // Update enemy: A* should route around the blocked center; the first step
        // from (0,1) toward (2,1) with (1,1) blocked is expected to be (0,0)
        enemy.update(board, player);

        // Enemy should have moved off (0,1). The deterministic A* implemented
        // finds the path through (0,0)->(1,0)->(2,0)->(2,1) so next step is (0,0)
        assertEquals(0, enemy.getX());
        assertEquals(0, enemy.getY());
    }
}