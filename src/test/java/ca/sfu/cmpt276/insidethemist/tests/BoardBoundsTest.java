package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Board bounds, out-of-bounds behavior and zero-dimension boards.
 * I created this class to ensure we don't get crashes when checking invalid cordinates.
 * It verifyies that the board throws the right exceptoins when accesed wrong.
 */
public class BoardBoundsTest {

    /**
     * Checks that getCell throws exception for invalid indices.
     * We expect it to fail if we ask for negative numbers or indices too high.
     */
    @Test
    void getCellThrowsForOutOfBoundsIndices() {
        Board board = new Board(3, 3);

        assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(-1, 0),
                "getCell should throw for negative row index");

        assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(0, -1),
                "getCell should throw for negative column index");

        assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(3, 0),
                "getCell should throw for row index equal to height");

        assertThrows(IndexOutOfBoundsException.class, () -> board.getCell(0, 3),
                "getCell should throw for column index equal to width");
    }

    /**
     * Verifies isInBounds logic for edge cases.
     * I specifically tested the zero-sized board to make sure it handles empty maps properly.
     */
    @Test
    void isInBoundsReturnsFalseForOutOfRangeAndZeroDimension() {
        Board board = new Board(2, 2);

        // valid
        assertTrue(board.isInBounds(0, 0));
        assertTrue(board.isInBounds(1, 1));

        // invalid
        assertFalse(board.isInBounds(-1, 0));
        assertFalse(board.isInBounds(0, -1));
        assertFalse(board.isInBounds(2, 0));
        assertFalse(board.isInBounds(0, 2));

        // zero-dimension board
        Board zero = new Board(0, 0);
        assertEquals(0, zero.getWidth(), "Zero board width should be 0");
        assertEquals(0, zero.getHeight(), "Zero board height should be 0");

        assertFalse(zero.isInBounds(0, 0), "No coordinates are in bounds for a 0x0 board");
        assertThrows(IndexOutOfBoundsException.class, () -> zero.getCell(0, 0),
                "getCell on a 0x0 board should throw IndexOutOfBoundsException");
    }
}