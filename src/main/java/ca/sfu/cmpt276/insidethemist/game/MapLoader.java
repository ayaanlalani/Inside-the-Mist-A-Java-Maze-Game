package ca.sfu.cmpt276.insidethemist.game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads a tile-based map file from resources and turns it into a fully built game board.
 * The map uses numeric codes to describe terrain, objects, and spawn points,
 * making it easy to design a level with just a simple txt file.
 * <p>
 * This loader only builds structural content—runtime items like medkits or maps
 * get spawned later by the main GameEngine.
 */
public final class MapLoader {

    private static final int CODE_PLAYER_SPAWN   = 0;
    private static final int CODE_FOREST_WALL    = 1;
    private static final int CODE_FOREST_FLOOR   = 2;
    private static final int CODE_FACTORY_WALL   = 3;
    private static final int CODE_FACTORY_FLOOR  = 4;
    private static final int CODE_ENGINE         = 5;
    private static final int CODE_GEAR           = 6;
    private static final int CODE_EXIT           = 7;
    private static final int CODE_MIST           = 8;
    private static final int CODE_ENEMY_SPAWN    = 9;

    private MapLoader() {}

    /**
     * Loads a board from a map file stored on the classpath.
     * It first reads the map’s integer grid, then converts all codes into terrain,
     * overlays, and spawn locations.
     *
     * @param classpathMapFile the file path inside the resources folder
     * @return a fully constructed game board
     * @throws IllegalArgumentException if the file is empty or missing
     */
    public static Board load(String classpathMapFile) {
        List<int[]> rows = readGridFromResource(classpathMapFile);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Empty map: " + classpathMapFile);
        }
        return buildBoardFromRows(rows, classpathMapFile);
    }

    /**
     * Converts a list of row data into an actual board structure.
     * Every tile code is read and translated into the correct terrain or game object,
     * which makes this the “heart” of map interpretation.
     *
     * @param rows the raw number grid pulled from the resource
     * @param sourceDesc a short description for debugging
     * @return a complete board with all static elements populated
     */
    private static Board buildBoardFromRows(List<int[]> rows, String sourceDesc) {
        int height = rows.size();
        int width  = rows.get(0).length;

        Board board = new Board(width, height);

        for (int y = 0; y < height; y++) {
            int[] line = rows.get(y);
            if (line.length != width) {
                throw new IllegalStateException("Inconsistent row width at y=" + y);
            }

            for (int x = 0; x < width; x++) {
                int code = line[x];
                Cell cell = board.getCell(y, x);

                switch (code) {
                    // ---------- Forest ----------
                    case CODE_FOREST_WALL:
                        configureCell(cell, Cell.Ground.FOREST, true, false);
                        break;

                    case CODE_FOREST_FLOOR:
                        configureCell(cell, Cell.Ground.FOREST, false, true);
                        break;

                    // ---------- Factory ----------
                    case CODE_FACTORY_WALL:
                        configureCell(cell, Cell.Ground.FACTORY, true, false);
                        break;

                    case CODE_FACTORY_FLOOR:
                        configureCell(cell, Cell.Ground.FACTORY, false, true);
                        break;

                    // ---------- Overlays ----------
                    case CODE_ENGINE:
                        configureCell(cell, Cell.Ground.FACTORY, false, true);
                        board.addEngine(new Engine(x, y));
                        break;

                    case CODE_GEAR:
                        configureCell(cell, Cell.Ground.FOREST, false, true);
                        board.addGear(new Gear(new Point(x, y)));
                        break;

                    case CODE_EXIT:
                        configureCell(cell, Cell.Ground.FACTORY, false, true);
                        board.setExit(x, y);
                        break;

                    case CODE_MIST:
                        configureCell(cell, Cell.Ground.FOREST, false, true);
                        cell.setMist(true);
                        break;

                    // ---------- Spawns ----------
                    case CODE_PLAYER_SPAWN:
                        configureCell(cell, Cell.Ground.FACTORY, false, true);
                        board.setPlayerSpawn(x, y);
                        break;

                    case CODE_ENEMY_SPAWN:
                        configureCell(cell, Cell.Ground.FOREST, false, true);
                        board.addEnemySpawn(x, y);
                        break;

                    // ---------- Default ----------
                    default:
                        // unknown tiles fall back to walkable forest floor
                        configureCell(cell, Cell.Ground.FOREST, false, true);
                }
            }
        }

        return board;
    }

    /**
     * Applies terrain and walkability settings to a cell.
     * Just a little helper that keeps repeated code clean and readable.
     *
     * @param cell the cell to modify
     * @param ground which ground type it should have
     * @param wall whether the tile is a wall
     * @param walkable whether the tile can be walked on
     */
    private static void configureCell(Cell cell, Cell.Ground ground, boolean wall, boolean walkable) {
        cell.setGround(ground);
        cell.setWall(wall);
        cell.setWalkable(walkable);
    }

    /**
     * Reads a grid of integers from a resource file where each line contains space-separated values.
     * It’s lightweight but gets the job done nicely for early prototypes and small tile maps.
     *
     * @param classpathFile the file path under resources
     * @return a list of integer arrays, one row per line in the map
     * @throws RuntimeException if an I/O error occurs
     */
    private static List<int[]> readGridFromResource(String classpathFile) {
        List<int[]> rows = new ArrayList<>();
        try (InputStream is = MapLoader.class.getResourceAsStream(classpathFile)) {
            if (is == null) {
                throw new IllegalArgumentException("Map resource not found: " + classpathFile);
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split("\\s+");
                    int[] nums = new int[parts.length];
                    for (int i = 0; i < parts.length; i++) {
                        nums[i] = Integer.parseInt(parts[i]);
                    }
                    rows.add(nums);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read map: " + classpathFile, e);
        }
        return rows;
    }
}
