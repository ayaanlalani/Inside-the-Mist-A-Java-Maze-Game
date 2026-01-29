package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Player movementt, obstacle blocking and pickups when moving.
 * It ensurees that the player interacts properly with the grid while walking.
 * Verifies collision logic and item collection triggers.
 */
public class PlayerMovementTest {

    /**
     * Checks if walls block the player correctly.
     * The position should stay the same if the destination is blocked.
     */
    @Test
    void playerCannotMoveThroughWall() {
        Board board = new Board(3, 3);
        Player player = new Player(1, 1);
        board.setPlayer(player);

        // Make tile to the right non-walkable
        board.getCell(1, 2).setWalkable(false);
        board.getCell(1, 2).setWall(true);

        player.move(Direction.RIGHT, board);

        // Position should remain unchanged
        assertEquals(1, player.getX());
        assertEquals(1, player.getY());
    }

    /**
     * Verifies that gears are colleced when walking over them.
     * It checks if the score increases and the item is removed from the board.
     */
    @Test
    void playerPicksUpGearWhenMovingOntoTile() {
        Board board = new Board(4, 3);
        Player player = new Player(1, 1);
        board.setPlayer(player);

        // Place a gear to the right of the player
        Gear gear = new Gear(new Point(2, 1));
        board.addGear(gear);

        assertNotNull(board.getGearAt(2, 1));
        assertEquals(0, player.getScore());
        assertEquals(0, player.getGears());

        player.move(Direction.RIGHT, board);

        // Player should have moved and collected the gear
        assertEquals(2, player.getX());
        assertEquals(1, player.getY());
        assertEquals(Gear.SCORE_VALUE, player.getScore());
        assertEquals(1, player.getGears());
        assertNull(board.getGearAt(2, 1), "Gear should be removed from board after pickup");
    }

    /**
     * Ensures medkits heal the player upon pickuping.
     * The health should increse but stay within the maximum limit.
     */
    @Test
    void medkitRestoresHealthWhenPickedUp() {
        Board board = new Board(3, 3);
        Player player = new Player(1, 1);
        board.setPlayer(player);

        // Reduce health
        player.removeHealth(100);
        int afterDamage = player.getHealth();
        assertTrue(afterDamage < player.getMaxHealth());

        // Place a MEDKIT below the player
        BonusItem medkit = new BonusItem(BonusItem.Type.MEDKIT, new Point(1, 2));
        board.addBonusItem(medkit);

        player.move(Direction.DOWN, board);

        // Health should increase by MEDKIT health amount (40), clamped to max
        int expected = Math.min(player.getMaxHealth(), afterDamage + BonusItem.healthOf(BonusItem.Type.MEDKIT));
        assertEquals(expected, player.getHealth());
        assertNull(board.getBonusItemAt(1, 2), "Bonus item should be removed after pickup");
    }
}