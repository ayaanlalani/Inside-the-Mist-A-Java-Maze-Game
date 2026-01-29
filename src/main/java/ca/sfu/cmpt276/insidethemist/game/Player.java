package ca.sfu.cmpt276.insidethemist.game;

import ca.sfu.cmpt276.insidethemist.ui.SoundManager;

/**
 * Represents the main character controlled by the player as they explore the map,
 * gather resources, and try their best not to get swallowed by the mist.
 * The class manages movement, health, items, and other survival stats.
 */
public class Player extends Character {
    private int score = 0;
    private int gears = 0;
    private int enginesRepaired = 0;
    
    // Health system - Minecraft-style hearts (10 hearts = 200 HP, 20 HP per heart)
    private static final int MAX_HEALTH = 200; 
    private int health = MAX_HEALTH;

    private Direction facing = Direction.DOWN;

    private double footstepCooldown = 0.0;

    /**
     * Creates a player positioned at the given coordinates, ready to start the journey.
     *
     * @param x starting x-position
     * @param y starting y-position
     */
    public Player(int x, int y) { super(x, y); }

    /**
     * Attempts to pick up a reward object if one exists on the tile.
     * These little bonuses help the player progress or score higher.
     *
     * @param reward the reward being collected
     */
    public void collect(Reward reward) {
        if (reward != null) reward.collect(this);
    }

    /**
     * Tries to repair the given engine and returns whatever result the engine reports.
     *
     * @param engine the engine the player is attempting to fix
     * @return the result of the repair interaction
     */
    public Engine.RepairResult repair(Engine engine) {
        if (engine != null) {
            return engine.repair(this);
        }
        return Engine.RepairResult.INVALID_PLAYER;
    }

    /**
     * Returns the direction the player is currently facing.
     *
     * @return the facing direction
     */
    public Direction getFacing(){
        return facing;
    }

    /**
     * Triggers a trap located under the player if one is present.
     *
     * @param trap the trap the player stepped on
     */
    public void stepOnTrap(Trap trap) {
        if (trap != null) trap.trigger(this);
    }

    /**
     * Adds a positive or negative value to the player's score.
     * Mist penalties and pickups both use this method.
     *
     * @param delta change in score
     */
    public void addScore(int delta) {
        score += delta;
    }

    /**
     * Returns the player's current score.
     *
     * @return the score value
     */
    public int getScore() { return score; }

    /**
     * Shows the player's current health.
     * The value is clamped between zero and the maximum allowed.
     *
     * @return current health
     */
    public int getHealth() { return health; }

    /**
     * Returns the maximum health a player can reach.
     *
     * @return max health
     */
    public int getMaxHealth() { return MAX_HEALTH; }
    
    /**
     * Sets the player's health, safely clamping the value within valid bounds.
     *
     * @param health the new health amount
     */
    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(health, MAX_HEALTH));
    }
    
    /**
     * Increases the player's health by a positive amount.
     * I use this mostly when medkits restore a bit of life.
     *
     * @param amount amount to heal
     */
    public void addHealth(int amount) {
        if (amount > 0) {
            setHealth(health + amount);
        }
    }
    
    /**
     * Reduces the player's health by the given amount.
     *
     * @param amount damage taken
     */
    public void removeHealth(int amount) {
        if (amount > 0) {
            setHealth(health - amount);
        }
    }

    /**
     * Returns how many gears the player has collected.
     *
     * @return gear count
     */
    public int getGears() { return gears; }

    /**
     * Adds gears to the player's inventory.
     *
     * @param n number of gears gained
     */
    public void addGear(int n) { 
        if (n > 0) gears += n; 
    }

    /**
     * Attempts to spend a given number of gears.
     * The method only succeeds if the player has enough gears to cover the cost.
     *
     * @param n cost in gears
     * @return true if the gears were successfully used
     */
    public boolean useGears(int n) {
        if (n <= 0) return true;
        if (gears >= n) { 
            gears -= n; 
            return true; 
        }
        return false;
    }

    /**
     * Returns the number of engines repaired so far.
     *
     * @return repaired engine count
     */
    public int getRepairedEngines() { return enginesRepaired; }

    /**
     * Increments the repaired engine counter after a successful repair.
     */
    public void onEngineRepaired() { enginesRepaired++; }

    /**
     * Resets the player's stats and starting position back to the default.
     * Health, gears, and score all return to their normal baseline values.
     */
    public void reset() {
        this.x = 1;
        this.y = 1;
        this.score = 0;
        this.gears = 0;
        this.enginesRepaired = 0;
        this.health = MAX_HEALTH;
    }

    /**
     * Moves the player a single tile in the chosen direction if the board allows it.
     * Footstep sounds are rate-limited so they don’t spam, and tile effects are applied on arrival.
     *
     * @param dir direction to move
     * @param board the game board that handles collision and item interactions
     */
    @Override
    public void move(Direction dir, Board board) {
        facing = dir;

        footstepCooldown -= 0.1;

        int nx = getX() + dir.dx;
        int ny = getY() + dir.dy;
        if (board.isWalkable(nx, ny)) {
            setPosition(nx, ny);

            if (footstepCooldown <= 0) {
                footstepCooldown = 0.25;
            }

            board.applyTileEffects(this);
            board.pickupAt(nx, ny, this);
        }
    }
}
