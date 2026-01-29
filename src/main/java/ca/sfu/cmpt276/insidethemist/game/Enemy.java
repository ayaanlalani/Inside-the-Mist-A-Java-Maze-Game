package ca.sfu.cmpt276.insidethemist.game;

import java.util.*;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;

/**
 * An enemy that roams the map, searches for the player, and switches into chase mode
 * using a simple behavior system powered by A* pathfinding.
 */
public class Enemy extends Character {

    private enum State { PATROL, CHASE, SEARCH }
    private State state = State.PATROL;

    private Point lastKnownPlayerPos = null;
    private static final int VISION_RANGE = 8;
    private int searchCooldown = 0;

    private boolean hasGrowled = false;

    private boolean chaseMusicPlaying = false;


    /**
     * Creates an enemy positioned on the map and initially facing downward.
     * Nothing fancy here, just the baseline setup for a wandering monster.
     *
     * @param x initial x-coordinate
     * @param y initial y-coordinate
     */
    public Enemy(int x, int y) {
        super(x, y);
        direction = Direction.DOWN;
    }

    /**
     * Returns the direction this enemy is currently facing.
     * Helpful for animation or telling which way the monster "looks."
     *
     * @return the facing direction
     */
    public Direction getFacing() {
        return direction;
    }

    private double moveCooldown = 0.0;
    double dt = 1.0 / 60.0;

    /**
     * Runs the enemy's behavior for this update tick.  
     * Depending on the player's visibility, the enemy may roam, chase, or move toward
     * the last spotted location—it's a simple but effective behavior loop.
     *
     * @param board the game board used for movement checks
     * @param player the player the enemy is trying to hunt
     */
    public void update(Board board, Player player) {
        if (board == null || player == null) return;

        moveCooldown -= dt;
        if (moveCooldown > 0) return;

        double interval = (state == State.PATROL ? 0.40 : 0.15);
        moveCooldown = interval;

        // CHASE BEHAVIOR
        if (canSeePlayer(player, board)) {

            if (!hasGrowled) {
                SoundManager.getInstance().playSoundEffect("monster_growl.wav");
                hasGrowled = true;
            }

            if (!chaseMusicPlaying) {

                System.out.println("DEBUG: Enemy starting chase music…");

                SoundManager.getInstance().playMusic("chase_music.wav");

                chaseMusicPlaying = true;
            }

            state = State.CHASE;
            lastKnownPlayerPos = new Point(player.getX(), player.getY());
            moveTowards(player, board);
            searchCooldown = 600;
            return;
        }

        // SEARCHING / LOSING THE PLAYER
        if (searchCooldown > 0) searchCooldown--;

        if (state == State.CHASE || state == State.SEARCH) {

            if (lastKnownPlayerPos != null) {

                state = State.SEARCH;
                moveTowardsPoint(lastKnownPlayerPos, board);

                if (getX() == lastKnownPlayerPos.getX() &&
                    getY() == lastKnownPlayerPos.getY()) {

                    chaseMusicPlaying = false;
                    SoundManager.getInstance().stopMusic();
                    SoundManager.getInstance().playMusic("ingame_music.wav");

                    state = State.PATROL;
                    lastKnownPlayerPos = null;
                    hasGrowled = false;
                }

            } else {

                state = State.PATROL;
                SoundManager.getInstance().stopMusic();
                SoundManager.getInstance().playMusic("ingame_music.wav");
                chaseMusicPlaying = false;
                hasGrowled = false;
            }

        } else {
            roam(board);
        }
    }

    /**
     * Checks whether the enemy has a clean line-of-sight to the player.
     * Distance, wall blocking, and basic ray-stepping are used to determine visibility.
     *
     * @param player the player being checked
     * @param board the board that provides tile info
     * @return true if the enemy can see the player
     */
    private boolean canSeePlayer(Player player, Board board) {
        int dx = player.getX() - getX();
        int dy = player.getY() - getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance > VISION_RANGE) return false;

        double stepX = dx / distance;
        double stepY = dy / distance;

        int steps = (int) distance;
        for (int i = 1; i < steps; i++) {
            int x = (int) Math.round(getX() + stepX * i);
            int y = (int) Math.round(getY() + stepY * i);
            if (!board.isWalkable(x, y)) {
                state = State.SEARCH;
                lastKnownPlayerPos = new Point(player.getX(), player.getY());
                return false;
            }
        }
        return true;
    }

    /**
     * Patrol movement: picks a random direction.
     */
    private void roam(Board board) {
        Direction[] dirs = Direction.values();
        Direction dir = dirs[new Random().nextInt(dirs.length)];
        attemptMove(dir, board);
    }

    /**
     * Moves toward the player using A* pathfinding.
     */
    @Override
    public void move(Direction dir, Board board) {
        Character target = board.getPlayer();
        if (target == null) return;
        moveTowards(target, board);
    }

    /**
     * Moves one step along the path toward the target.
     */
    protected void moveTowards(Character target, Board board) {
        List<Pathfinder.Node> path =
                Pathfinder.findPath(getX(), getY(), target.getX(), target.getY(), board);
        if (path.size() > 1) {
            Pathfinder.Node nextStep = path.get(1);
            Direction dir =
                    Direction.fromDelta(nextStep.x - getX(), nextStep.y - getY());
            if (dir != null) {
                attemptMove(dir, board);
            }
        }
    }

    /**
     * Moves toward a remembered last-known location of the player.
     */
    private void moveTowardsPoint(Point p, Board board) {
        List<Pathfinder.Node> path =
                Pathfinder.findPath(getX(), getY(), p.getX(), p.getY(), board);
        if (path.size() > 1) {
            Pathfinder.Node next = path.get(1);
            Direction dir =
                    Direction.fromDelta(next.x - getX(), next.y - getY());
            if (dir != null) attemptMove(dir, board);
        }
    }
}
