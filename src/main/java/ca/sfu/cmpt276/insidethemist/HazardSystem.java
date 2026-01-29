package ca.sfu.cmpt276.insidethemist;

import ca.sfu.cmpt276.insidethemist.game.*;
import java.util.Random;

/**
 * Controls environmental hazards and random event spawning.
 * I moved this logic out of the main loop to keep things organized.
 * It ensures the game gets harder as time progresss by spawning traps.
 */
public class HazardSystem {

    private final Board board;
    private final Player player;
    private final Random rng;

    // timers
    private double mistTimer = 0.0;
    private double trapTimer = 0.0;
    private double bonusTimer = 0.0;

    private static final double MIST_INTERVAL = 1.0;
    private static final int TRAP_LIMIT = 10;
    private static final int BONUS_LIMIT = 5;

    /**
     * Setups the hazard manager.
     * @param board the game map
     * @param player the user entity
     * @param rng random number genrator
     */
    public HazardSystem(Board board, Player player, Random rng) {
        this.board = board;
        this.player = player;
        this.rng = rng;
    }

    /**
     * Main update method (called once per tick).
     * It checks timers and spawns items if enough time has pased.
     * @param delta time since last frame
     */
    public void update(double delta) {

        mistTimer  += delta;
        trapTimer  += delta;
        bonusTimer += delta;

        // mist/tile effects
        if (mistTimer >= MIST_INTERVAL) {
            board.applyTileEffects(player);
            mistTimer = 0.0;
        }

        // item pickups
        board.pickupAt(player.getX(), player.getY(), player);

        // update traps logic in board
        board.updateTraps(player);

        // trap spawning
        if (trapTimer >= 30.0) {
            spawnTrapNearEnemy();
            trapTimer = 0.0;
        }

        // bonus item spawning
        if (bonusTimer >= 30.0) {
            spawnBonusItem();
            bonusTimer = 0.0;
        }
    }

    /**
     * Spawn a trap near a random enemy.
     * It looks for a valid spot nearby before chosing a random one.
     */
    private void spawnTrapNearEnemy() {

        if (board.isTrapLimitReached(TRAP_LIMIT)) {
            return;
        }

        java.util.List<Entity> enemies = new java.util.ArrayList<>();
        for (Entity e : board.getEntities()) {
            if (e instanceof Enemy || e instanceof Killer) {
                enemies.add(e);
            }
        }

        if (enemies.isEmpty()) return;

        Entity chosen = enemies.get(rng.nextInt(enemies.size()));
        int ex = chosen.getX();
        int ey = chosen.getY();

        for (int tries = 0; tries < 30; tries++) {
            int dx = rng.nextInt(5) - 2;
            int dy = rng.nextInt(5) - 2;

            int x = ex + dx;
            int y = ey + dy;

            if (board.isFreeForTrap(x, y)) {
                board.addTrap(new Trap(x, y));
                return;
            }
        }

        for (int tries = 0; tries < 300; tries++) {
            int x = rng.nextInt(board.getWidth());
            int y = rng.nextInt(board.getHeight());
            if (board.isFreeForTrap(x, y)) {
                board.addTrap(new Trap(x, y));
                return;
            }
        }
    }

    /**
     * Spawn a bonus item at free location.
     * This helps the player servive longer in the mist.
     */
    private void spawnBonusItem() {

        if (board.isBonusItemLimitReached(BONUS_LIMIT)) {
            return;
        }

        for (int tries = 0; tries < 300; tries++) {
            int x = rng.nextInt(board.getWidth());
            int y = rng.nextInt(board.getHeight());
            if (board.isFreeForBonus(x, y)) {
                BonusItem.Type type = rng.nextBoolean() ?
                        BonusItem.Type.MEDKIT : BonusItem.Type.MAP;
                board.addBonusItem(new BonusItem(type, new Point(x, y)));
                return;
            }
        }
    }
}