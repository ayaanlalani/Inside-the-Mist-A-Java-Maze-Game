package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * White-box tests for the Board class.
 * Testing on grid initialization, tile properties.
 * It verifyies that items are placed where they should be.
 */
public class BoardTest {

    /**
     * Testing width/height and default cell state.
     * Checks if the board initlizes with clean tiles.
     */
    @Test
    void boardInitializesWithWalkableCellsAndNoMist() {
        Board board = new Board(10, 8);

        assertEquals(10, board.getWidth(), "Width should match constructor argument");
        assertEquals(8, board.getHeight(), "Height should match constructor argument");

        // Every cell should be walkable and have no mist by default.
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                Cell c = board.getCell(y, x);
                assertTrue(c.isWalkable(), "New cells should be walkable by default");
                assertFalse(c.hasMist(), "New cells should not have mist by default");
            }
        }
    }

    /**
     * in-bounds and out-of-bounds checks.
     */
    @Test
    void isInBoundsWorksForValidAndInvalidPositions() {
        Board board = new Board(5, 5);

        // Inside
        assertTrue(board.isInBounds(0, 0));
        assertTrue(board.isInBounds(4, 4));

        // Outside
        assertFalse(board.isInBounds(-1, 0));
        assertFalse(board.isInBounds(0, -1));
        assertFalse(board.isInBounds(5, 0));
        assertFalse(board.isInBounds(0, 5));
    }

    /**
     * isWalkable() should respect the underlying cell's walkable flag
     * and return false for out-of-bounds coordinates.
     * This makes sure playres can't walk off the map.
     */
    @Test
    void isWalkableRespectsCellWalkableAndBounds() {
        Board board = new Board(3, 3);

        // Default is walkable
        assertTrue(board.isWalkable(1, 1));

        // Set a cell to non-walkable (wall)
        board.getCell(1, 1).setWalkable(false);
        board.getCell(1, 1).setWall(true);

        assertFalse(board.isWalkable(1, 1),
                "Non-walkable cell should not be walkable");

        // Out-of-bounds should be treated as non-walkable
        assertFalse(board.isWalkable(-1, 0));
        assertFalse(board.isWalkable(3, 3));
    }

    /**
     * Ground type and wall flag on Cell work as expected.
     * Tests setter and getter methodes.
     */
    @Test
    void cellGroundAndWallFlagsCanBeSetAndRead() {
        Cell cell = new Cell();

        // Default ground should be FOREST according to implementation
        assertEquals(Cell.Ground.FOREST, cell.getGround(),
                "Default ground should be FOREST");
        assertFalse(cell.isWall(), "Default cell should not be a wall");

        cell.setGround(Cell.Ground.FACTORY);
        cell.setWall(true);
        cell.setWalkable(false);

        assertEquals(Cell.Ground.FACTORY, cell.getGround(),
                "Ground should be changeable to FACTORY");
        assertTrue(cell.isWall(), "Cell should be a wall after setWall(true)");
        assertFalse(cell.isWalkable(),
                "Wall cells are expected to be non-walkable in this setup");
    }

    /**
     * Test adding and retrieving gears, bonus items, engines, traps and exit
     * to ensure Board keeps track of objects on tiles correctly.
     */
    @Test
    void addAndGetItemsAndExitOnBoard() {
        Board board = new Board(10, 10);
        Player player = new Player(0, 0);
        board.setPlayer(player);

        // Gear
        Gear gear = new Gear(new Point(2, 2));
        board.addGear(gear);
        assertEquals(gear, board.getGearAt(2, 2),
                "Gear should be retrievable by its tile position");

        // Bonus item
        BonusItem bonus = new BonusItem(BonusItem.Type.MAP, new Point(3, 3));
        board.addBonusItem(bonus);
        assertEquals(bonus, board.getBonusItemAt(3, 3),
                "Bonus item should be retrievable by its tile position");

        // Engine
        Engine engine = new Engine(4, 4);
        board.addEngine(engine);
        assertEquals(engine, board.getEngineAt(4, 4),
                "Engine should be retrievable by its tile position");

        // Trap
        Trap trap = new Trap(5, 5);
        board.addTrap(trap);
        assertEquals(trap, board.getTrapAt(5, 5),
                "Trap should be retrievable by its tile position");

        // Exit
        board.setExit(9, 9);
        assertTrue(board.isExit(9, 9),
                "Board should report an exit on the exit tile");
        assertNotNull(board.getExit(),
                "Exit point should be stored on the board");
    }

    /**
     * Verify that applyTileEffects only reduces health when the player
     * is standing on a mist tile.
     * This checks the dammage logic.
     */
    @Test
    void applyTileEffectsOnlyOnMistTiles() {
        Board board = new Board(5, 5);
        Player player = new Player(2, 2);
        board.setPlayer(player);

        int initialHealth = player.getHealth();

        // No mist on the current cell: health should stay the same
        board.applyTileEffects(player);
        assertEquals(initialHealth, player.getHealth(),
                "Health should not change when there is no mist");

        // Mark the current cell as mist
        board.getCell(2, 2).setMist(true);
        board.applyTileEffects(player);

        assertEquals(initialHealth - 10, player.getHealth(),
                "Health should be reduced by 10 when standing in mist");
    }

    /**
     * Check the isFreeForTrap function.
     * Ensures traps aren't placed on top of other objectss.
     */
    @Test
    void isFreeForTrapRespectsBoardConstraints() {
        Board board = new Board(5, 5);
        Player player = new Player(0, 0);
        board.setPlayer(player);

        board.getCell(3, 3).setWalkable(false);

        board.setExit(1, 1);

        board.addTrap(new Trap(2, 2));

        assertFalse(board.isFreeForTrap(3, 3),
                "Non-walkable tile should not be free for a trap");
        assertFalse(board.isFreeForTrap(1, 1),
                "Exit tile should not be free for a trap");
        assertFalse(board.isFreeForTrap(2, 2),
                "Existing trap position should not be free for another trap");
        assertFalse(board.isFreeForTrap(0, 0),
                "Player position should not be free for a trap");

        assertTrue(board.isFreeForTrap(4, 4),
                "An empty walkable tile should be free for a trap");
    }

    /**
     * Checks if bonus items can be placed safely.
     * Validates that we don't spawn items in walls or mists.
     */
    @Test
    void isFreeForBonusRespectsBoardConstraints() {
        Board board = new Board(6, 6);
        Player player = new Player(0, 0);
        board.setPlayer(player);

        // Non-walkable + mist tiles
        board.getCell(0, 1).setWalkable(false);
        board.getCell(1, 1).setMist(true);

        // Exit
        board.setExit(2, 0);

        // Engine, gear, bonus, trap
        board.addEngine(new Engine(2, 2));
        board.addGear(new Gear(new Point(3, 3)));
        board.addBonusItem(new BonusItem(BonusItem.Type.MEDKIT, new Point(4, 4)));
        board.addTrap(new Trap(5, 5));

        // All invalid positions
        assertFalse(board.isFreeForBonus(1, 0),
                "Non-walkable tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(1, 1),
                "Mist tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(2, 0),
                "Exit tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(2, 2),
                "Engine tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(3, 3),
                "Gear tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(4, 4),
                "Existing bonus tile should not be free for another bonus");
        assertFalse(board.isFreeForBonus(5, 5),
                "Trap tile should not be free for bonus");
        assertFalse(board.isFreeForBonus(0, 0),
                "Player tile should not be free for bonus");

        // Valid placement
        assertTrue(board.isFreeForBonus(0, 1),
                "A clean walkable tile should be free for bonus items");
    }

    /**
     * Verify that copyFrom correctly copies cells and collections.
     */
    @Test
    void copyFromCopiesBoardState() {
        Board source = new Board(5, 5);

        // Configure some cells
        source.getCell(1, 1).setWalkable(false);
        source.getCell(1, 1).setMist(true);

        // Add entities and items
        Enemy enemy = new Enemy(0, 0);
        source.addEntity(enemy);
        source.addTrap(new Trap(2, 2));
        source.addEngine(new Engine(3, 3));
        source.addGear(new Gear(new Point(1, 3)));
        source.addBonusItem(new BonusItem(BonusItem.Type.MAP, new Point(4, 1)));
        source.setExit(4, 4);

        Board target = new Board(5, 5);
        target.copyFrom(source);

        // Cell state
        assertFalse(target.getCell(1, 1).isWalkable(),
                "Walkable state should be copied");
        assertTrue(target.getCell(1, 1).hasMist(),
                "Mist state should be copied");

        // Collections
        assertEquals(source.getEntities().size(), target.getEntities().size(),
                "Entities should be copied");
        assertEquals(source.getTrapCount(), target.getTrapCount(),
                "Traps should be copied");
        assertEquals(source.getEngines().size(), target.getEngines().size(),
                "Engines should be copied");
        assertEquals(source.getGears().size(), target.getGears().size(),
                "Gears should be copied");
        assertEquals(source.getBonusItems().size(), target.getBonusItems().size(),
                "Bonus items should be copied");

        // Exit
        assertEquals(source.getExit(), target.getExit(),
                "Exit position should be copied");
    }
}