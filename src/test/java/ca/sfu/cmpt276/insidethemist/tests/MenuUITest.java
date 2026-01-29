package ca.sfu.cmpt276.insidethemist.tests;
import ca.sfu.cmpt276.insidethemist.ui.MenuUI;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;

/**
 * I run the menu in windowed mode so the tests don't fight with fullscreen.
 * This keeps things predictable and stops TestFX from freaking out.
 */
public class MenuUITest extends ApplicationTest {

    private MenuUI menu;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Keeping it windowed makes everything easier to test.
        stage.setFullScreen(false);
        stage.setResizable(false);
        stage.setWidth(1280);
        stage.setHeight(720);

        menu = new MenuUI();
        menu.start(stage);
    }

    @BeforeEach
    void resetMenu() {
        interact(() -> {
            // If fullscreen sneaks in, the tests get messy.
            primaryStage.setFullScreen(false);
            menu.start(primaryStage);
        });
    }

    /**
     * Just checking that the main menu actually shows up
     * and I didn't break something somewhere else.
     */
    @Test
    void testMenuLoadsCorrectly() {
        verifyThat("INSIDE THE MIST", Node::isVisible);
    }

    /**
     * Making sure the options button actually opens the options screen.
     * Easy sanity check.
     */
    @Test
    void testOptionsButtonOpensOptionsMenu() {
        clickOn("OPTIONS");
        verifyThat("OPTIONS", Node::isVisible);
    }

    /**
     * Clicking Exit normally closes the window, but that kills the whole test run.
     * So here I just make sure clicking it doesn't blow things up.
     */
    @Test
    void testExitButtonDoesNotBreakTestFX() {
        Button exit = lookup("EXIT GAME").queryButton();
        assertNotNull(exit);

        clickOn(exit);

        // If we get here without TestFX dying, I'm happy.
        assertTrue(true);
    }

    /**
     * Checking that Play actually hides the menu.
     * I don't try to detect the gameplay window title because that’s unreliable in tests.
     */
    @Test
    void testPlayButtonTriggersGameStart() {
        Button play = lookup("ENTER THE MIST!").queryButton();
        assertNotNull(play);

        clickOn(play);

        boolean menuStillVisible = lookup("INSIDE THE MIST").tryQuery().isPresent();
        assertFalse(menuStillVisible, "Menu shouldn't stay visible after starting the game.");
    }

    /**
     * Making sure swapping the foreground works.
     * The root container should change its top child when I open Options.
     */
    @Test
    void testForegroundSwapWorks() {
        StackPane root = menu.getPermanentRoot();
        assertNotNull(root);

        Node before = root.getChildren().get(1);

        clickOn("OPTIONS");

        Node after = root.getChildren().get(1);

        assertNotEquals(before, after);
        verifyThat("OPTIONS", Node::isVisible);
    }
}
