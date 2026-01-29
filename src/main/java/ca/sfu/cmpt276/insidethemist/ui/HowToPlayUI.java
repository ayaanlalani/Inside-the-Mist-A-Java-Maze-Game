package ca.sfu.cmpt276.insidethemist.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;

/**
 * Shows the basic controls and info for the game.
 * <p>
 * Styled to match the main menu and options screens.
 * @author Kush
 */
public class HowToPlayUI {

    private final MenuUI menuRef;

    /**
     * Creates the HowToPlayUI using the same MenuUI instance.
     * @param menuRef the shared MenuUI controller used for screen transitions
     */
    public HowToPlayUI(MenuUI menuRef) {
        this.menuRef = menuRef;
    }

    /**
     * Builds the "How To Play" screen.
     * <p>
     * This gets added on top of the main background video by swapping
     * the foreground layer inside the permanent root.
     *
     * @param primaryStage the main application window
     * @param permanentRoot the root container used for foreground swapping
     * @return the constructed Parent containing the How To Play layout
     */
    public Parent createHowToPlayLayout(Stage primaryStage, StackPane permanentRoot) {
        primaryStage.setFullScreenExitHint("");
        if (!primaryStage.isFullScreen()) {
            primaryStage.setFullScreen(true);
        }

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        Label titleLabel = new Label("HOW TO PLAY");
        titleLabel.setId("title-label");

        Label instructions = new Label(
                "• Move with W, A, S, D\n" +
                "• Avoid the fog creatures — they react to noise\n" +
                "• Collect gears to repair engines\n" +
                "• Fix all engines to clear the mist and escape"
        );
        instructions.getStyleClass().add("info-text");
        instructions.setWrapText(true);
        instructions.setMaxWidth(800);
        instructions.setAlignment(Pos.CENTER);

        Button backButton = new Button("BACK TO OPTIONS");
        backButton.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");

            OptionsUI options = new OptionsUI(menuRef);
            Parent optionsLayout = options.buildOptionsScreen(primaryStage);
            MenuUI.swapForeground(permanentRoot, optionsLayout);

            primaryStage.setTitle("Inside The Mist - Options");
        });

        layout.getChildren().addAll(titleLabel, instructions, backButton);

        StackPane root = new StackPane();
        root.getChildren().add(layout);
        StackPane.setAlignment(layout, Pos.CENTER);

        try {
            URL cssUrl = getClass().getResource("/ui/style.css");
            if (cssUrl != null) {
                root.getStylesheets().add(cssUrl.toExternalForm());
                System.out.println("HowToPlayUI applied style.css");
            } else {
                System.err.println("Warning: style.css not found for HowToPlayUI");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return root;
    }
}
