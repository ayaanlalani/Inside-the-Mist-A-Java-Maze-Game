package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.MapLoader;
import ca.sfu.cmpt276.insidethemist.game.Board;
import ca.sfu.cmpt276.insidethemist.game.Cell;
import ca.sfu.cmpt276.insidethemist.game.Engine;
import ca.sfu.cmpt276.insidethemist.game.Gear;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the MapLoader functionality.
 * It ensurees that the map file is loaded corectly and the board is built propely.
 * This verifies that the level data is parsed without crashing.
 */
public class MapLoaderTest {

    /**
     * Verifies that loading a valid file returns a board object.
     * It checks basic dimensions to ensure data was read corectly.
     */
    @Test
    void testLoadReturnsNonNullBoard() {
        Board board = MapLoader.load("/maps/DigitalMap.txt");

        assertNotNull(board, "MapLoader.load should not return null");
        assertTrue(board.getWidth() > 0, "Board width must be > 0");
        assertTrue(board.getHeight() > 0, "Board height must be > 0");
    }

    /**
     * Checks critical game elements like spawn and exit.
     * Without these, the leve is unplayable.
     */
    @Test
    void testMapContainsPlayerSpawnAndExit() {
        Board board = MapLoader.load("/maps/DigitalMap.txt");

        assertNotNull(board.getPlayerSpawn(), "Map should contain a player spawn");
        assertNotNull(board.getExit(), "Map should contain an exit");
    }

    /**
     * Ensures that collectables are present on the map.
     * Verifyies that lists are not empty so the game has objectives.
     */
    @Test
    void testMapContainsEnginesAndGears() {
        Board board = MapLoader.load("/maps/DigitalMap.txt");

        assertFalse(board.getEngines().isEmpty(),
                "Map should contain at least one engine");

        assertFalse(board.getGears().isEmpty(),
                "Map should contain at least one gear");
    }

    /**
     * Iterates through the grid to check collision flags.
     * Wallss must block movement to prevent walking through terrain.
     */
    @Test
    void testWallCellsAreNotWalkable() {
        Board board = MapLoader.load("/maps/DigitalMap.txt");

        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {

                Cell cell = board.getCell(y, x);

                if (cell.isWall()) {
                    assertFalse(cell.isWalkable(),
                            "A wall cell must not be walkable");
                }
            }
        }
    }
}