package ca.sfu.cmpt276.insidethemist.tests;

import ca.sfu.cmpt276.insidethemist.game.Board;
import ca.sfu.cmpt276.insidethemist.game.MapLoader;
import ca.sfu.cmpt276.insidethemist.game.Point;

import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: create a temporary map file on the test classpath and assert
 * that `MapLoader.load` produces the expected `Board`.
 */
public class MapFileIntegrationTest {

    @Test
    void loadSmallTempMapFromClasspath() throws Exception {
        // Build a tiny 3x3 map with a player spawn (0) at (1,1) and exit (7) at (2,1)
        String content = "3 3 3\n3 0 7\n3 3 3\n";

        // Determine classpath root (typically target/test-classes at test time)
        URL rootUrl = MapLoader.class.getResource("/");
        assertNotNull(rootUrl, "Classpath root should be available during tests");

        Path classpathRoot;
        try {
            classpathRoot = Path.of(rootUrl.toURI());
        } catch (URISyntaxException e) {
            classpathRoot = Path.of(rootUrl.getPath());
        }

        Path mapsDir = classpathRoot.resolve("maps");
        Files.createDirectories(mapsDir);

        String filename = "temp_integration_map_" + System.currentTimeMillis() + ".txt";
        Path mapFile = mapsDir.resolve(filename);

        try {
            Files.writeString(mapFile, content, StandardCharsets.UTF_8);

            // Load via MapLoader using the classpath-style path
            Board board = MapLoader.load("/maps/" + filename);

            assertNotNull(board, "MapLoader should return a non-null board");
            assertEquals(3, board.getWidth(), "Width should be 3");
            assertEquals(3, board.getHeight(), "Height should be 3");

            Point spawn = board.getPlayerSpawn();
            assertNotNull(spawn, "Player spawn should exist");
            assertEquals(new Point(1, 1), spawn, "Player spawn should be at (1,1)");

            Point exit = board.getExit();
            assertNotNull(exit, "Exit should exist");
            assertEquals(new Point(2, 1), exit, "Exit should be at (2,1)");

        } finally {
            try {
                Files.deleteIfExists(mapFile);
            } catch (Exception ignore) {
                // cleanup best-effort
            }
        }
    }
}
