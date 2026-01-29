package ca.sfu.cmpt276.insidethemist;

import javafx.scene.image.Image;
import java.util.function.Function;

/**
 * Represents a 4-direction sprite set with 6 frames each.
 * Used for both player and enemy animations.
 */
public final class SpriteSet {

    public static final int FRAMES = 6;

    public final Image[] up   = new Image[FRAMES];
    public final Image[] down = new Image[FRAMES];
    public final Image[] left = new Image[FRAMES];
    public final Image[] right= new Image[FRAMES];

    /**
     *Loader function to load an image from a path

     */
    public SpriteSet(Function<String, Image> loader,
                     String upPrefix,
                     String downPrefix,
                     String leftPrefix,
                     String rightPrefix) {

        for (int i = 0; i < FRAMES; i++) {
            int frameIndex = i + 1;
            down[i]  = loader.apply("/assets/tiles/" + downPrefix  + frameIndex + ".png");
            left[i]  = loader.apply("/assets/tiles/" + leftPrefix  + frameIndex + ".png");
            right[i] = loader.apply("/assets/tiles/" + rightPrefix + frameIndex + ".png");
            up[i]    = loader.apply("/assets/tiles/" + upPrefix    + frameIndex + ".png");
        }
    }
}

