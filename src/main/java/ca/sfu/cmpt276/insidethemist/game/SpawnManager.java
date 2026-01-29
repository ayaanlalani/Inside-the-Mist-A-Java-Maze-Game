package ca.sfu.cmpt276.insidethemist.game;

import java.util.ArrayList;
import java.util.List;

/**
 * SpawnManager is responsible for keeping track of all spawn-related 
 * positions on the board. I created this class so that Board does not 
 * have to manage so many unrelated responsibilities by itself.
 *
 * This class stores the exit location, the single player spawn, and 
 * the list of enemy spawns. I tried to keep the logic simple and easy 
 * to follow.
 * @author Kush
 */
public class SpawnManager {

    private Point exitPoint;
    private Point playerSpawnPoint;
    private final List<Point> enemySpawnPoints;

    /**
     * Creates a new SpawnManager.
     * I wanted the constructor to be predictable, so I always initialize
     * the enemy spawn list even if it is empty at the start.
     *
     * 
     */
    public SpawnManager() {
        this.exitPoint = null;
        this.playerSpawnPoint = null;
        this.enemySpawnPoints = new ArrayList<>();
    }

    /**
     * Sets the exit position for the board.
     * I return nothing here because the Board already knows where 
     * the exit is supposed to go. 
     *
     * @param p the new exit position
     * 
     */
    public void setExit(Point p) {
        this.exitPoint = p;
    }

    /**
     * Gets the stored exit position.
     *
     * @return the exit point or null if none set
     * 
     */
    public Point getExit() {
        return exitPoint;
    }

    /**
     * Sets the player spawn position.
     *
     * @param p the new player spawn point
     * 
     */
    public void setPlayerSpawn(Point p) {
        this.playerSpawnPoint = p;
    }

    /**
     * Retrieves the stored player spawn.
     *
     * @return the player spawn point or null
     * 
     */
    public Point getPlayerSpawn() {
        return playerSpawnPoint;
    }

    /**
     * Adds a new enemy spawn point to the list.
     * I kept this flexible because the map may have multiple spawn zones.
     *
     * @param p the new enemy spawn position
     * 
     */
    public void addEnemySpawn(Point p) {
        this.enemySpawnPoints.add(p);
    }

    /**
     * Returns a list of all recorded enemy spawns.
     * Note to myself: I return a copy so callers do not mutate my list.
     *
     * @return a list containing the enemy spawn points
     * 
     */
    public List<Point> getEnemySpawns() {
        return new ArrayList<>(enemySpawnPoints);
    }

    /**
     * Copies all spawn-related state from another SpawnManager instance.
     * I wrote this so Board.copyFrom becomes much cleaner and less fragile.
     *
     * @param other the SpawnManager whose state to copy
     * 
     */
    public void copyFrom(SpawnManager other) {
        // Copy exit
        if (other.exitPoint == null) {
            this.exitPoint = null;
        } else {
            this.exitPoint = new Point(other.exitPoint.getX(), other.exitPoint.getY());
        }

        // Copy player spawn
        if (other.playerSpawnPoint == null) {
            this.playerSpawnPoint = null;
        } else {
            this.playerSpawnPoint = new Point(other.playerSpawnPoint.getX(), other.playerSpawnPoint.getY());
        }

        // Copy enemy spawns
        this.enemySpawnPoints.clear();
        for (Point p : other.enemySpawnPoints) {
            Point clone = new Point(p.getX(), p.getY());
            this.enemySpawnPoints.add(clone);
        }
    }

}
