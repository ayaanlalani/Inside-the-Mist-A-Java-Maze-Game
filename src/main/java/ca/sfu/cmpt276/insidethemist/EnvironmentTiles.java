package ca.sfu.cmpt276.insidethemist;

import javafx.scene.image.Image;
import java.util.function.Function;

/**
 * Encapsulates all environment-related tiles (floors &amp; walls).
 */
public final class EnvironmentTiles {

    public final Image forestFloor;
    public final Image forestWall;       
    public final Image factoryFloor;
    public final Image factoryWall;
    public final Image verticalFactoryWall; 

    /**
     * Loads the images using the provided loader.
     * @param loader a function to get imagse from paths
     */
    public EnvironmentTiles(Function<String, Image> loader) {
        forestFloor       = loader.apply("/assets/tiles/ForestPath.png");
        forestWall        = loader.apply("/assets/tiles/DarkTreeWall.png");
        factoryFloor      = loader.apply("/assets/tiles/RuinPath.png");
        factoryWall       = loader.apply("/assets/tiles/RuinWall.png");
        verticalFactoryWall = loader.apply("/assets/tiles/VerticalRuinWall.png");
    }
}

