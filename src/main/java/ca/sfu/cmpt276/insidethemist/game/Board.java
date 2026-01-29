package ca.sfu.cmpt276.insidethemist.game;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import ca.sfu.cmpt276.insidethemist.ui.SoundManager;


/**
 * Board represents the game grid for Inside the Mist.
 * It tracks entities and defines spatial interactions.
 *  @author Kush Barai , Joey, AL 
 */
public class Board {
    private final int width;
    private final int height;
    private Cell[][] grid;
    private Map<Point, Entity> entities;
    private Player player;

    private TrapManager traps;                     // all traps on board

    private Map<Point, Barrier> barriers;          // static obstacles
    private Map<Point, Engine> engines;            // objectives

    private final BoardItems items;                // new item manager

    private final SpawnManager spawns;             

    private static final int MIST_HEALTH_DAMAGE = 10; // 0.5 hearts per second in mist
    
    /**
     * Creates a new game board with specified dimensions.
     * I use this constructor to build a fresh grid and all the supporting
     * collections that manage entities, traps, items, and spawns.
     *
     * @param width board width in cells
     * @param height board height in cells
     * 
     */
    public Board(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Cell[height][width]; // Note: grid[y][x] format
        this.entities = new HashMap<>();
        this.traps = new TrapManager();       // changed from new HashMap<>();
        this.barriers = new HashMap<>();
        this.engines = new HashMap<>();

        this.items = new BoardItems();
        this.spawns = new SpawnManager();     // added

        initializeGrid();
    }

    /**
     * To represent an immutable (x, y) coordinate on the game board.
     * and help reduce data clumps and make board interactions
     * more expressive.
     *
     * I implemted this to offer a static factory method so calling code can create
     * positions in a clear and consistent manner.
     * .
     */
    public record Position(int x, int y) {

        /**
         * Converts this Position into a Point.
         * I like to use this so I can move easily between my record type
         * and the Point-based APIs in the rest of the code.
         *
         * @return a new Point instance with the same x and y as this Position
         * 
         */
        public Point toPoint() { 
            return new Point(x, y);
        }

        /**
         * Static factory method to create a new Position.
         * I prefer this named constructor style because it reads nicely
         * at call sites and clearly shows the intent to build a Position.
         *
         * @param x the horizontal coordinate for the new position
         * @param y the vertical coordinate for the new position
         * @return a new Position instance with the given x and y values
         * 
         */
        public static Position of(int x, int y) { 
            return new Position(x, y);
        }
}


    // HELPER METHODS ADDED  @kush

    /**
     * Creates a simple Point object from x and y coordinates. 
     * I like to use this helper so that my code reads more clearly 
     * whenever I need to build a position for a map lookup or spawn.
     *
     * @param x the horizontal coordinate within the board
     * @param y the vertical coordinate within the board
     * @return a new Point instance representing (x, y) on the board
     *
     * 
     */
    private Point p(int x, int y) {
        return new Point(x, y);
    }

    /**
     * Fetches a value from a map that uses Point keys, based on x and y. 
     * I wrote this generic helper so I do not have to repeatedly create 
     * new Point objects in multiple places when I only want to read a value.
     *
     * @param <T> the type of object stored in the map
     * @param map the map that stores values keyed by Point
     * @param x the x coordinate of the desired position
     * @param y the y coordinate of the desired position
     * @return the value stored at the given (x, y) position, or null if none exists
     *
     * 
     */
    private <T> T getAt(Map<Point, T> map, int x, int y) {
        return map.get(p(x, y));
    }

    /**
     * Determines whether the given board position is already taken by 
     * any gameplay element. I wrote this method so I can keep all of my 
     * “is something on this tile?” logic in one place instead of repeating 
     * the same checks everywhere else in the Board class. 
     *
     * @param p the location on the board that I want to check
     * @return true if any trap, gear, bonus item, engine, barrier, or the exit
     *         is occupying this position; false otherwise
     *
     * 
     */
    private boolean isOccupied(Point p) {

        // check traps
        Trap t = traps.at(p.x, p.y);
        if (t != null) {
            return true;
        }

        // check gears
        Gear g = items.gearAt(p.x, p.y);
        if (g != null) {
            return true;
        }

        // check engines
        if (engines.containsKey(p)) {
            return true;
        }

        // check bonus items
        BonusItem b = items.bonusAt(p.x, p.y);
        if (b != null) {
            return true;
        }

        // check barriers
        if (barriers.containsKey(p)) {
            return true;
        }

        // check exit
        Point exit = spawns.getExit();
        if (exit != null && exit.equals(p)) {
            return true;
        }

        return false;
    }


    //   Player methods 
    
    /** Sets the player reference on the board. */
    public void setPlayer(Player player) {
        this.player = player;
    }

    /** Gets the current player reference. */
    public Player getPlayer() {
        return player;
    } 
    

    /**
     * Initialize all cells in the grid.
     * I use this when the board is first created so that every cell
     * has a valid Cell instance before any gameplay logic runs.
     *
     * 
     */
    private void initializeGrid() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = new Cell();
            }
        }
    }
    
    /**
     * Get board width.
     * I call this whenever I need to know how many columns the
     * board can support.
     *
     * @return the number of columns in the board
     * 
     */
    public int getWidth() {
        return width;
    }
    
    /**
     * Get board height.
     * I use this getter when I need to know how many rows are 
     * available in the grid.
     *
     * @return the number of rows in the board
     * 
     */
    public int getHeight() {
        return height;
    }
    
    /**
     * Check if coordinates are within board bounds.
     * I rely on this helper before accessing the grid so I do not 
     * accidentally read or write outside the valid range.
     *
     * @param x the x coordinate to validate
     * @param y the y coordinate to validate
     * @return true if (x, y) is inside the board; false otherwise
     * 
     */
    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
    
    /**
     * Check if a position is walkable (in bounds and cell allows walking).
     * I use this whenever the player or an enemy is considering moving
     * onto a tile so I know whether movement is legal.
     *
     * @param x the x coordinate of the tile
     * @param y the y coordinate of the tile
     * @return true if this tile is in bounds and walkable; false otherwise
     * 
     */
    public boolean isWalkable(int x, int y) {
        if (!isInBounds(x, y)) {
            return false;
        }
        return grid[y][x].isWalkable();
    }
    
    // expose cells for MapLoader & helpers

    /** Get cell by (row, col) = (y, x). Useful for MapLoader. */
    public Cell getCell(int row, int col) {
        if (row < 0 || row >= height || col < 0 || col >= width) {
            throw new IndexOutOfBoundsException("getCell out of bounds: (" + col + "," + row + ")");
        }
        return grid[row][col];
    }

    /** Convenience to set walkable at (x,y). */
    public void setCellWalkable(int x, int y, boolean walkable) {
        if (!isInBounds(x, y)) 
                return;
        grid[y][x].setWalkable(walkable);
    }
    
    // exit & spawns API (for MapLoader)

    /** Mark an exit tile. */
    public void setExit(int x, int y) {
        if (!isInBounds(x, y)) 
                return;
        spawns.setExit(p(x, y));
    }

    /**
     * Returns the current exit location for this board, if one exists. 
     * I call this when other parts of the game need to know where the 
     * player must reach in order to finish the level.
     *
     * @return the Point of the exit, or null if no exit has been set yet
     *
     * 
     */
    public Point getExit() {
        return spawns.getExit();
    }

    /**
     * Checks whether the given coordinates match the exit tile. 
     * I use this helper to keep the exit logic in one place instead of 
     * spreading direct exit comparisons throughout the code.
     *
     * @param x the x coordinate to check
     * @param y the y coordinate to check
     * @return true if the exit is defined and located at (x, y); false otherwise
     *
     * 
     */
    public boolean isExit(int x, int y) {
        Point e = spawns.getExit();
        return (e != null && e.equals(p(x, y)));
    }
    
    /** Set player spawn (0) — underlying should be factory floor (4). */
    public void setPlayerSpawn(int x, int y) {
        if (!isInBounds(x, y)) 
                return;
        spawns.setPlayerSpawn(p(x, y));
    }

    /**
     * Returns the current player spawn position. 
     * I find this useful whenever I need to reset the player back to 
     * the starting tile or when I reload a level.
     *
     * @return the Point representing where the player should spawn, or null if not set
     *
     * 
     */
    public Point getPlayerSpawn() { 
        return spawns.getPlayerSpawn(); 
    }

    /** Add an enemy spawn (9) — underlying should be forest floor (2). */
    public void addEnemySpawn(int x, int y) {
        if (!isInBounds(x, y)) 
                return;
        spawns.addEnemySpawn(p(x, y));
    }

    /**
     * Retrieves all enemy spawn points currently recorded for this board. 
     * I use this collection to create enemies when the level starts without 
     * hard-coding their positions in multiple places.
     *
     * @return a list of Points where enemies can spawn
     *
     * 
     */
    public List<Point> getEnemySpawns() { 
        return spawns.getEnemySpawns(); 
    }
    
     //  Tile effects 

    /**
     * Apply tile effects to a player (like mist damage).
     * Call this per second when player is in mist.
     *
     * I keep this logic here so that I can centralize how the board
     * environment affects the player as they move around.
     *
     * @param player the player currently standing on a tile
     * 
     */
    public void applyTileEffects(Player player) {

        if (player == null) 
                return;
        int px = player.getX();
        int py = player.getY();

        if (!isInBounds(px, py)) 
                return;

        Cell currentCell = grid[py][px];
        if (currentCell.hasMist()) {
            player.removeHealth(MIST_HEALTH_DAMAGE);
        }
    }

    /**
     * Return a list of all entities currently on the board.
     * I use this whenever I need to render or inspect all active
     * entities without worrying about their specific types.
     *
     * @return a new List containing all Entity instances on the board
     * 
     */
    public List<Entity> getEntities() {
        return new ArrayList<>(entities.values());
    }

    /** 
     * Add an entity to the board.
     *
     * I route entity placement through this method so the board is 
     * always the single source of truth for where entities live.
     *
     * @param e the entity to place onto the board (ignored if null)
     * 
     */
    public void addEntity(Entity e) {
        if (e == null) return;
        Point p = p(e.getX(), e.getY());
        entities.put(p, e);
    }

    /**
     * Handle pickup interactions at a specific position.
     * Checks for gears and bonus items, triggers player collection, removes items.
     *
     * I call this whenever the player moves so that the pickup logic 
     * stays in one place and is easy to reason about.
     *
     * @param x the x coordinate of the tile being checked
     * @param y the y coordinate of the tile being checked
     * @param player the player who might be collecting items
     * 
     */
    public void pickupAt(int x, int y, Player player) {
        if (player == null) return;
        
        Point position = p(x, y);

        Gear gear = items.gearAt(x, y);
        if (gear != null) {
            gear.collect(player);
            SoundManager.getInstance().playSoundEffect("gear_pickup.wav");
            items.removeGear(position);
        }

        BonusItem bonusItem = items.bonusAt(x, y);
        if (bonusItem != null) {
            bonusItem.collect(player);
            SoundManager.getInstance().playSoundEffect("bonus_pickup.wav");

            items.removeBonus(position);
        }
    }

    
    //  Item Management Methods
    
    /**
     * Add a gear to the board at its position.
     * I centralize gear insertion here so that all collectors
     * and generators go through a single point of control.
     *
     * @param gear the Gear to add; ignored if null
     * 
     */
    public void addGear(Gear gear) {
        if (gear == null) return;
        items.add(gear);
    }

    /**
     * Returns a list of all gear objects currently tracked by the board. 
     * I like to use this when I need to render or debug all collectible gears 
     * without digging into the internal item manager.
     *
     * @return a new List containing every Gear on the board
     *
     * 
     */
    public List<Gear> getGears() {
        return new ArrayList<>(items.allGears());
    }
    
    /**
     * Add a bonus item to the board at its position.
     * I use this when placing health kits, maps, or other bonus items
     * that the player can pick up later.
     *
     * @param item the BonusItem to add to the board
     * 
     */
    public void addBonusItem(BonusItem item) {
        items.add(item);
    }
    
    /**
     * Get gear at specific position (for testing/debugging).
     * I often call this when I am verifying that my random placement
     * logic put gears where I expected.
     *
     * @param x the x coordinate of the desired tile
     * @param y the y coordinate of the desired tile
     * @return the Gear at (x, y), or null if there is none
     * 
     */
    public Gear getGearAt(int x, int y) {
        return items.gearAt(x, y);
    }
    
    /**
     * Get bonus item at specific position (for testing/debugging).
     * I use this to double check that my bonus spawn logic is working
     * correctly in a particular location.
     *
     * @param x the x coordinate of the desired tile
     * @param y the y coordinate of the desired tile
     * @return the BonusItem at (x, y), or null if there is none
     * 
     */
    public BonusItem getBonusItemAt(int x, int y) {
        return items.bonusAt(x, y);
    }

    /**
     * Returns a list of all bonus items currently managed by the board. 
     * I call this when I need to show or inspect every bonus item, such as 
     * for a UI overlay or for debugging spawn locations.
     *
     * @return a new List containing all BonusItem objects on the board
     *
     * 
     */
    public List<BonusItem> getBonusItems() {
        return new ArrayList<>(items.allBonus());
    }
    
    /** 
     * Current number of bonus items on the board.
     * I use this to keep track of how many bonus items exist so I can
     * enforce a spawn limit or display stats.
     *
     * @return the number of BonusItem objects currently on the board
     * 
     */
    public int getBonusItemCount() {
        return items.allBonus().size();
    }

    /** 
     * Whether the number of bonus items has reached (or exceeded) the given limit. 
     * I call this helper to decide if I should stop spawning new bonus items.
     *
     * @param maxLimit the maximum allowed number of bonus items
     * @return true if the number of bonus items is at or above the limit
     * 
     */
    public boolean isBonusItemLimitReached(int maxLimit) {
        return items.allBonus().size() >= maxLimit;
    }
    
    // engines API (for MapLoader) 

    /**
     * Adds an engine to the board at its position.
     * I use this method to register level objectives that the player
     * needs to interact with.
     *
     * @param engine the Engine to add; ignored if null
     * 
     */
    public void addEngine(Engine engine) {
        if (engine == null) return;
        Point p = p(engine.getX(), engine.getY());
        engines.put(p, engine);
    }

    /**
     * Provides a list of all engines placed on the board. 
     * I use this when I want to iterate over every engine for rendering or 
     * for checking win conditions that depend on engine states.
     *
     * @return a new List containing all Engine objects
     *
     * 
     */
    public List<Engine> getEngines() {
        return new ArrayList<>(engines.values());
    }

    /**
     * Retrieves the engine at a specific board coordinate, if one exists.
     * I call this when I need to check whether the player is standing on
     * an engine or interacting with it.
     *
     * @param x the x coordinate of the tile to check
     * @param y the y coordinate of the tile to check
     * @return the Engine found at (x, y), or null if there is none
     * 
     */
    public Engine getEngineAt(int x, int y) {
        return getAt(engines, x, y);
    }
    
    // Trap Management Methods

    /**
     * Adds a trap to this board using the trap manager. 
     * I route all trap creation through this method so that I keep trap 
     * management logic in one central place instead of spreading it out.
     *
     * @param trap the Trap instance that should be placed on the board
     *
     * 
     */
    public void addTrap(Trap trap) {
        traps.add(trap);
    }

    /**
     * Looks up a trap at the given position, if one exists. 
     * I call this when I want to know whether stepping on a tile will 
     * trigger a trap or not.
     *
     * @param x the x coordinate of the tile to check
     * @param y the y coordinate of the tile to check
     * @return the Trap at that position, or null if none is present
     *
     * 
     */
    public Trap getTrapAt(int x, int y) {

        return traps.at(x, y);
    }

    /**
     * Returns a list of all traps currently managed by the trap manager. 
     * I find this helpful when I want to draw all traps in debug mode 
     * or log their positions.
     *
     * @return a new List containing every Trap on the board
     *
     * 
     */
    public List<Trap> getTraps() {
        return new ArrayList<>(traps.all());
    }

    /**
     * Updates trap interactions for the given player, such as triggering 
     * traps when the player steps on them. I like having this in one place 
     * so I do not sprinkle trap logic around the movement code.
     *
     * @param player the Player whose position should be checked against traps
     *
     * 
     */
    public void updateTraps(Player player) {
        traps.update(player);
    }
    
    /** 
     * Current number of traps on the board.
     * I use this count when deciding how many more traps I am allowed
     * to spawn on the level.
     *
     * @return the number of Trap objects currently on the board
     * 
     */
    public int getTrapCount() {
        return traps.count();
    }

    /** 
     * Whether the number of traps has reached (or exceeded) the given limit.
     * I call this to enforce any design limit on how many traps
     * should exist at the same time.
     *
     * @param maxLimit the maximum number of traps allowed
     * @return true if the current trap count is at or above the limit
     * 
     */
    public boolean isTrapLimitReached(int maxLimit) {
        return traps.limitReached(maxLimit);
    }
    
    // helpers for random placement 

    /**
     * Checks whether a given tile is valid and free for placing a trap. 
     * I use this when randomly generating trap locations so I do not place 
     * them on invalid tiles, exits, or directly under the player.
     *
     * @param x the x coordinate of the tile to check
     * @param y the y coordinate of the tile to check
     * @return true if this tile is a safe and legal place for a trap; false otherwise
     *
     * 
     */
    public boolean isFreeForTrap(int x, int y) {
        if (!isInBounds(x, y) || !isWalkable(x, y)) return false;
        if (traps.at(x, y) != null) return false;
        if (isExit(x, y)) return false;
        if (player != null && player.getX() == x && player.getY() == y) return false;
        return true;
    }

    /**
     * Checks whether a given tile is valid and free for placing a bonus item. 
     * I wrote this so that my random item placement code can stay clean and 
     * rely on a single method to enforce all the rules about where items may go.
     *
     * @param x the x coordinate of the tile to test
     * @param y the y coordinate of the tile to test
     * @return true if a bonus item can safely be placed here; false otherwise
     *
     * 
     */
    public boolean isFreeForBonus(int x, int y) {
        if (!isInBounds(x, y) || !isWalkable(x, y)) 
                return false;
        if (grid[y][x].hasMist()) 
                return false;                 
        if (isExit(x, y)) 
                return false;

        Point p = p(x, y);
        if (isOccupied(p)) 
                return false;

        if (player != null && player.getX() == x && player.getY() == y) 
                return false;
        return true;
    }

    /**
     * Clears all entities from the board's entity collection. 
     * I call this when restarting or unloading a level so that 
     * old entities do not leak into the new game state.
     *
     * 
     */
    public void clearEntities() {
        entities.clear();
    }

    /**
     * Removes all traps from the board using the trap manager. 
     * I use this reset when I want a completely clean board 
     * without any remaining trap state.
     *
     * 
     */
    public void clearTraps() {
        traps.clear();
    }

    /**
     * Clears all bonus items currently tracked by the board items manager. 
     * I find this useful during resets or when I want to quickly wipe 
     * all collectibles of that type.
     *
     * 
     */
    public void clearBonusItems() {
        items.clearBonus();   
    }

    /**
     * Clears all gear items currently tracked by the board items manager. 
     * I use this during board resets to make sure no old gear remains.
     *
     * 
     */
    public void clearGears() {
        items.clearGears();  

    }

    /**
     * Clears all engines from the engine map on this board. 
     * I call this when I am rebuilding or reloading the level layout 
     * so the new engine configuration can be applied cleanly.
     *
     * 
     */
    public void clearEngines() {
        engines.clear();
    }
        
    /**
     * Reload this board’s state from another Board instance.
     * I use this for restarting the game while keeping the same 
     * layout and objects, but resetting all the current state.
     *
     * @param other the Board whose state I want to copy into this one
     * 
     */
    public void copyFrom(Board other) {

        copyGridState(other);   // extracted helper 

        this.entities.clear();
        this.entities.putAll(other.entities);

        this.traps.copyFrom(other.traps);

        this.barriers.clear();
        this.barriers.putAll(other.barriers);

        this.engines.clear();
        this.engines.putAll(other.engines);

        this.items.copyFrom(other.items);

        this.spawns.copyFrom(other.spawns);

    }


    /**
     * Copies the grid-specific state (like walkable and mist flags)
     * from another board into this one. I extracted this into its own 
     * method so that copyFrom is shorter and easier to read.
     *
     * @param other the Board whose grid settings I want to mirror
     *  
     */
    private void copyGridState(Board other) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell thisCell = this.grid[y][x];
                Cell otherCell = other.grid[y][x];
                thisCell.setWalkable(otherCell.isWalkable());
                thisCell.setMist(otherCell.hasMist());
            }
        }
    }

}
