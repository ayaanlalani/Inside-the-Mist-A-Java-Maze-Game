package ca.sfu.cmpt276.insidethemist.game;

/**
 * A simple abstract base for anything that lives on the game board,
 * giving shared position data and an “in play” flag that objects can toggle.
 * Every moving or interactive thing in the world mostly starts from here.
 */
public abstract class Entity {

    protected int x;
    protected int y; 
    protected boolean in_play = true; 

    /**
     * Creates an entity positioned at the given coordinates.
     * The object begins active by default, ready to be used on the board.
     *
     * @param x starting x-position
     * @param y starting y-position
     */
    public Entity(int x, int y) { 
        this.x = x;
        this.y = y;
    }
    
    /**
     * Returns the entity’s current x-coordinate.
     * Pretty common little helper in game logic.
     *
     * @return the x-position
     */
    public int getX() {
        return x;
    }
    
    /**
     * Returns the entity’s current y-coordinate.
     *
     * @return the y-position
     */
    public int getY() {
        return y;
    }
    
    /**
     * Updates the entity’s position on the board.
     * I use this whenever the object moves or teleports (rare but still).
     *
     * @param x new x-position
     * @param y new y-position
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    /**
     * Checks whether the entity is still active in the game world.
     * Once something is removed, interactions will usually ignore it.
     *
     * @return true if the entity is active
     */
    public boolean isInPlay() {
        return in_play;
    }
    
    /**
     * Marks this entity as no longer active in the game.
     * It doesn't delete the object—just flags it as “not participating.”
     */
    public void removeFromPlay() {
        this.in_play = false;
    }
}
