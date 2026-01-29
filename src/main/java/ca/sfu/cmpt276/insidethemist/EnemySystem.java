package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;

/**
 * Manages all enemy-type entities on the board.
 * <p>
 * I use this class to update enemy behaviour and handle shared enemy operations.
 */
public class EnemySystem {

    private final Board board;
    private final Player player;

    /**
     * Creates a new enemy system that tracks enemies on the given board.
     * @param board the game board containing enemies
     * @param player the player that enemies react to
     */
    public EnemySystem(Board board, Player player) {
        this.board = board;
        this.player = player;
    }

    /**
     * Updates all enemies on the board by calling their individual update methods.
     * <p>I call this once per game tick to keep all AI behaviour active.</p>
     */
    public void update() {
        for (Entity e : board.getEntities()) {

            if (e instanceof Enemy enemy) {
                enemy.update(board, player);

            } else if (e instanceof Killer killer) {
                killer.update(board, player);
            }
        }
    }


    /**
     * Spawns the initial set of enemies when the game begins.
     * <p>I call this during world setup to place threats in fixed locations.</p>
     */
    public void spawnInitialEnemies() {
        board.addEntity(new Enemy(42, 3));
        board.addEntity(new Enemy(38, 10));
        board.addEntity(new Killer(25, 6));
    }
}
