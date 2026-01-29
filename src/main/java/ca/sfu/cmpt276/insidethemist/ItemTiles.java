package ca.sfu.cmpt276.insidethemist;

import javafx.scene.image.Image;
import java.util.function.Function;

/**
 * Encapsulates all item-related tiles (engines, gears, traps, bonuses, exit, mist).
 * I grouped them here so we don't have to look for file paths in multiple placs.
 * This class ensures that all collectable sprites are loaded once and reused.
 */
public final class ItemTiles {

    public final Image engine;
    public final Image engineRepaired;
    public final Image gear;
    public final Image exit;
    public final Image trap;
    public final Image bonusMedkit;
    public final Image bonusMap;
    public final Image mistOverlay;

    /**
     * Loads the item sprites using the provided loder.
     * @param loader the function used to fetch images from disk
     */
    public ItemTiles(Function<String, Image> loader) {
        engine         = loader.apply("/assets/tiles/Engine.png");
        engineRepaired = loader.apply("/assets/tiles/RepairedEngine.png");
        gear           = loader.apply("/assets/tiles/Gear.png");
        exit           = loader.apply("/assets/tiles/Door.png");
        trap           = loader.apply("/assets/tiles/Trap.png");
        bonusMedkit    = loader.apply("/assets/tiles/Medkit.png");
        bonusMap       = loader.apply("/assets/tiles/Map.png");

        mistOverlay    = loader.apply("/assets/tiles/Mist.png");
    }
}