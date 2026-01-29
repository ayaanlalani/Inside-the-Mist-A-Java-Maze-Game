package ca.sfu.cmpt276.insidethemist.game;

import java.util.Objects;

/**
 * This calss represents a simple 2D point used for coordinates in the game world.
 */
public class Point {

    public int x;
    public int y;

    /**
     * Creates a point with the given x and y coordinates.
     *
     * @param x the horizontal coordinate
     * @param y the vertical coordinate
     */
    public Point(int x, int y) { this.x = x; this.y = y; }

    /**
     * Returns a new Point with the same coordinates.
     *
     * @return a copy of this point
     */
    public Point copy() { return new Point(x, y); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point p)) return false;
        return x == p.x && y == p.y;
    }

    /**
     * Returns the x-coordinate of this point.
     *
     * @return the x value
     */
    public int getX() { return x; }

    /**
     * Returns the y-coordinate of this point.
     *
     * @return the y value
     */
    public int getY() { return y; }

    @Override
    public int hashCode() { return Objects.hash(x, y); }

    /**
     * Returns this point as a string in (x,y) format.
     *
     * @return a string describing the coordinates
     */
    @Override
    public String toString() { return "(" + x + "," + y + ")"; }
}
