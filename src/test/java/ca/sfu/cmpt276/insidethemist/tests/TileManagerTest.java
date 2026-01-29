package ca.sfu.cmpt276.insidethemist.tests;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;

import static org.junit.jupiter.api.Assertions.*;

import ca.sfu.cmpt276.insidethemist.TileManager;
import ca.sfu.cmpt276.insidethemist.EnvironmentTiles;
import ca.sfu.cmpt276.insidethemist.ItemTiles;
import ca.sfu.cmpt276.insidethemist.SpriteSet;

/**
 * Tests for the refactored TileManager facade and SpriteSet.
 * It verifyies that the singlton instance loads resources corectly.
 * Ensures that all image assets are available for the game to use.
 */
public class TileManagerTest {

    /**
     * Uses the JavaFX toolkit.
     * Required because TileManager creates Image objects.
     */
    @BeforeAll
    static void initJfx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit already initialized
        }
    }

    /**
     * Checks if the TileManager is a valid singlton.
     * Ensures subsequent calls return the same object reference.
     */
    @Test
    void singletonReturnsNonNullInstance() {
        TileManager tm1 = TileManager.get();
        TileManager tm2 = TileManager.get();

        // Singleton not null
        assertNotNull(tm1);
        assertSame(tm1, tm2, "TileManager.get() should return the same singleton instance");
    }

    /**
     * Verifies that sub-components are intialized.
     * The resource groups should not be null after construction.
     */
    @Test
    void environmentAndItemsObjectsAreCreated() {
        TileManager tm = TileManager.get();

        assertNotNull(tm.environment, "EnvironmentTiles should not be null");
        assertNotNull(tm.items, "ItemTiles should not be null");
        assertNotNull(tm.playerSprites, "Player SpriteSet should not be null");
        assertNotNull(tm.enemySprites, "Enemy SpriteSet should not be null");
    }

    /**
     * Checks that essential terrain tiles are loaded from disk.
     * Ensures we don't have missing assetts for the map.
     */
    @Test
    void importantEnvironmentTilesAreLoaded() {
        TileManager tm = TileManager.get();
        EnvironmentTiles env = tm.environment;

        assertNotNull(env.forestFloor, "forestFloor tile must be loaded");
        assertNotNull(env.forestWall, "forestWall tile must be loaded");
        assertNotNull(env.factoryFloor, "factoryFloor tile must be loaded");
        assertNotNull(env.factoryWall, "factoryWall tile must be loaded");
        assertNotNull(env.verticalFactoryWall, "verticalFactoryWall tile must be loaded");
    }

    /**
     * Checks that item sprites are present.
     * Verifies that the loder finds all the images needed for gameplay.
     */
    @Test
    void importantItemTilesAreLoaded() {
        TileManager tm = TileManager.get();
        ItemTiles items = tm.items;

        assertNotNull(items.engine, "engine tile must be loaded");
        assertNotNull(items.engineRepaired, "engineRepaired tile must be loaded");
        assertNotNull(items.gear, "gear tile must be loaded");
        assertNotNull(items.exit, "exit tile must be loaded");
        assertNotNull(items.trap, "trap tile must be loaded");
        assertNotNull(items.bonusMedkit, "bonusMedkit tile must be loaded");
        assertNotNull(items.bonusMap, "bonusMap tile must be loaded");
        assertNotNull(items.mistOverlay, "mistOverlay tile must be loaded");
    }

    /**
     * Validates the player animation frames.
     * Ensures arrays are filled with valid images for every direcion.
     */
    @Test
    void playerSpriteSetHasAllDirectionsAndFrames() {
        TileManager tm = TileManager.get();
        SpriteSet sprites = tm.playerSprites;

        // Arrays are allocated with correct length
        assertEquals(SpriteSet.FRAMES, sprites.up.length,   "Player up array size");
        assertEquals(SpriteSet.FRAMES, sprites.down.length, "Player down array size");
        assertEquals(SpriteSet.FRAMES, sprites.left.length, "Player left array size");
        assertEquals(SpriteSet.FRAMES, sprites.right.length,"Player right array size");

        // No null frames
        for (int i = 0; i < SpriteSet.FRAMES; i++) {
            assertNotNull(sprites.up[i],   "Player up frame " + i + " must be loaded");
            assertNotNull(sprites.down[i], "Player down frame " + i + " must be loaded");
            assertNotNull(sprites.left[i], "Player left frame " + i + " must be loaded");
            assertNotNull(sprites.right[i],"Player right frame " + i + " must be loaded");
        }
    }

    /**
     * Validates the enemy animation frames.
     * Checks that all movement sprites are loaded propperly.
     */
    @Test
    void enemySpriteSetHasAllDirectionsAndFrames() {
        TileManager tm = TileManager.get();
        SpriteSet sprites = tm.enemySprites;

        // Arrays are allocated with correct length
        assertEquals(SpriteSet.FRAMES, sprites.up.length,   "Enemy up array size");
        assertEquals(SpriteSet.FRAMES, sprites.down.length, "Enemy down array size");
        assertEquals(SpriteSet.FRAMES, sprites.left.length, "Enemy left array size");
        assertEquals(SpriteSet.FRAMES, sprites.right.length,"Enemy right array size");

        // No null frames
        for (int i = 0; i < SpriteSet.FRAMES; i++) {
            assertNotNull(sprites.up[i],   "Enemy up frame " + i + " must be loaded");
            assertNotNull(sprites.down[i], "Enemy down frame " + i + " must be loaded");
            assertNotNull(sprites.left[i], "Enemy left frame " + i + " must be loaded");
            assertNotNull(sprites.right[i],"Enemy right frame " + i + " must be loaded");
        }
    }
}