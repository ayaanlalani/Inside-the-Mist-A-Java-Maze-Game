package ca.sfu.cmpt276.insidethemist.game;

/**
 * A special type of enemy that drops traps while hunting the player.
 * Killers behave like regular enemies but leave nasty surprises behind them,
 * making them feel a bit more unpredictable (and honestly kinda mean).
 */
public class Killer extends Enemy {

    // should this be private or protected? we can figure out later
    private double trapCooldown;
    double dt = 1.0 / 60.0;  // tickRate = 60

    /**
     * Creates a Killer enemy at the given position, starting with no trap delay.
     * They’re basically “armed” right from the beginning.
     *
     * @param x starting x-position
     * @param y starting y-position
     */
    public Killer(int x, int y) {
        super(x, y);
        this.trapCooldown = 0.0;
    }

    /**
     * Updates the Killer’s behavior, including trap cooldown
     * and regular movement inherited from Enemy.update.
     * Once the cooldown hits zero again, the killer will try to drop a new trap.
     *
     * @param board the board used for pathing and trap placement
     * @param player the player being hunted
     */
    public void update(Board board, Player player) {
        if (board == null || player == null) return;

        if (trapCooldown > 0) {
            trapCooldown -= dt;
            if (trapCooldown < 0) trapCooldown = 0;
        }

        super.update(board, player);
        
        if (trapCooldown == 0) {
            setTrap(board);
        }
    }

    /**
     * Attempts to place a trap on the Killer’s current tile if the cooldown is ready.
     * I kinda like how this makes the map feel more dangerous the longer the chase goes on.
     *
     * @param board the game board where the trap will be placed
     * @return a new Trap if the cooldown reached zero, otherwise null
     */
    public Trap setTrap(Board board){
        if (trapCooldown > 0) {
            return null; // cant place trap yet
        }

        Trap trap = new Trap(getX(), getY());
        board.addTrap(trap);
        trapCooldown = 5.0;
        return trap;
    }
}
