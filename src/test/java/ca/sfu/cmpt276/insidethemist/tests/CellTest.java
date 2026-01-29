package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Cell;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Cell class, which represents a tile on the board.
 * It ensures that the basic building blocks of the map behave corectly.
 * Checks default values and state mutations.
 */
public class CellTest {

    /**
     * Verifies the default state of a new cell.
     * The cell should be clean and allow movement by defualt.
     */
    @Test
    void defaultConstructorCreatesWalkableForestCellWithoutMistOrWall() {
        Cell cell = new Cell();

        assertTrue(cell.isWalkable(), "Default cell should be walkable");
        assertFalse(cell.hasMist(), "Default cell should not have mist");
        assertEquals(Cell.Ground.FOREST, cell.getGround(),
                "Default ground type should be FOREST");
        assertFalse(cell.isWall(), "Default cell should not be a wall");
    }

    /**
     * Checks that the constuctor accepts the walkable flag.
     * This is useful for quickly creating walls or open spaces.
     */
    @Test
    void constructorWithWalkableFlagRespectsValue() {
        Cell walkableCell = new Cell(true);
        Cell blockedCell = new Cell(false);

        assertTrue(walkableCell.isWalkable(), "Cell(true) should be walkable");
        assertFalse(blockedCell.isWalkable(), "Cell(false) should not be walkable");
    }

    /**
     * Tests that setters modfiy the internal state as expected.
     * Ensures that changes to mist, ground, and walls are stored properly.
     */
    @Test
    void settersModifyCellStateCorrectly() {
        Cell cell = new Cell();

        cell.setWalkable(false);
        assertFalse(cell.isWalkable(), "setWalkable(false) should make cell non-walkable");

        cell.setMist(true);
        assertTrue(cell.hasMist(), "setMist(true) should mark the cell as misty");

        cell.setGround(Cell.Ground.FACTORY);
        assertEquals(Cell.Ground.FACTORY, cell.getGround(),
                "setGround should change the ground type");

        cell.setWall(true);
        assertTrue(cell.isWall(), "setWall(true) should mark this cell as a wall");
    }
}