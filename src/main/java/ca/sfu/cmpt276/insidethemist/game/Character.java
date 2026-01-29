package ca.sfu.cmpt276.insidethemist.game;

/**
 * A general movable entity on the board, used as the shared foundation
 * for both the player and any enemies that roam around.
 * It basically handles position, direction, and simple movement helpers.
 */
public abstract class Character extends Entity {
    
    protected Direction direction = Direction.UP;
    protected int speed = 1;

    /**
     * Creates a character positioned at the given location.
     * Meant to be called by subclasses as they get placed onto the board.
     *
     * @param x starting x-position
     * @param y starting y-position
     */
    public Character(int x, int y) {
        super(x, y);
    }
    
    /**
     * Defines how this character moves across the board.
     * Each subclass supplies its own logic—some wander, some chase, and some just vibe a bit.
     *
     * @param dir   the direction to move toward
     * @param board the board controlling movement rules
     */
    public abstract void move(Direction dir, Board board);

    /**
     * Attempts a simple one-step movement in the chosen direction.
     * If the destination is inside the map and walkable, the character shifts over.
     *
     * @param dir   the movement direction
     * @param board the current game board
     */
    protected void attemptMove(Direction dir, Board board) {
        int newX = x + dir.dx;
        int newY = y + dir.dy;

        if (board.isInBounds(newX, newY) && board.isWalkable(newX, newY)) {
            x = newX;
            y = newY;
            direction = dir;
        }
    }
    
    /**
     * Returns whichever direction the character is currently facing.
     * Useful for animations or attack logic later on.
     *
     * @return the current facing direction
     */
    public Direction get_direction() {
        return direction;
    }
    
    /**
     * Sets the direction the character is now facing.
     * Does not move the character—just rotates their orientation.
     *
     * @param dir the new facing direction
     */
    public void set_direction(Direction dir) { 
        this.direction = dir; 
    }

    /**
     * Reports the movement speed for this character.
     * It's the number of tiles they try to move per “step,” more or less.
     *
     * @return the current speed value
     */
    public int getSpeed() { 
        return speed; 
    }

    /**
     * Sets the movement speed; by default, subclasses override this
     * when they want a custom or dynamic speed behavior.
     */
    public void setSpeed() { 
        this.speed = speed; 
    }
}
