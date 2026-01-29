package ca.sfu.cmpt276.insidethemist;

import javafx.scene.image.Image;

/**
 * Facade for all tile/sprite resources.
 * I implemented this singleton to access images globbaly.
 * This maneger handles loading everything from disk so we don't have duplicates.
 */
public final class TileManager {
    private static TileManager INSTANCE;

    // Environment-related tiles (floors, walls). 
    public final EnvironmentTiles environment;

    /** Item-related tiles (engines, gears, traps, bonus items, exit, mist). */
    public final ItemTiles items;

    // Player animation sprites (up/down/left/right). 
    public final SpriteSet playerSprites;

    // Enemy animation sprites (up/down/left/right). 
    public final SpriteSet enemySprites;

    private TileManager() {
        java.util.function.Function<String, Image> loader = this::load;

        this.environment  = new EnvironmentTiles(loader);
        this.items        = new ItemTiles(loader);
        this.playerSprites = new SpriteSet(loader, "PU", "PD", "PL", "PR");
        this.enemySprites  = new SpriteSet(loader, "EU", "ED", "EL", "ER");
    }

    private Image load(String path) {
        var is = getClass().getResourceAsStream(path);
        if (is == null) {
            throw new IllegalStateException("Missing resource: " + path);
        }
        return new Image(is);
    }

    /**
     * Gets the global instance of the manager.
     * @return the singlton instance
     */
    public static TileManager get() {
        if (INSTANCE == null) {
            INSTANCE = new TileManager();
        }
        return INSTANCE;
    }
}