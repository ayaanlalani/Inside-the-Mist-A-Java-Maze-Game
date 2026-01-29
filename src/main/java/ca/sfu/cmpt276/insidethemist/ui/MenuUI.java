package ca.sfu.cmpt276.insidethemist.ui;

import ca.sfu.cmpt276.insidethemist.GameLauncher;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.net.URL;

/**
 * Main menu controller.
 * <p>
 * Uses a permanent root container to keep the video background persistent,
 * while swapping only the foreground screen.
 * @author Kush
 */
public class MenuUI {

    private MediaView sharedVideo;
    private StackPane permanentRoot;

    /**
     * Checks whether the program is running in the test environment.
     * @return true if running under test conditions
     */
    private boolean isTestEnvironment() {
        return System.getProperty("testfx.headless") != null ||
               System.getProperty("surefire.test.class.path") != null;
    }

    /**
     * Swaps the active foreground layer without touching the video layer.
     * <p>
     * The video always remains at index 0 of the root children list.
     *
     * @param root the permanent root container holding the video and foreground
     * @param newForeground the new UI layer to display on top
     */
    public static void swapForeground(StackPane root, Parent newForeground) {
        root.getChildren().removeIf(node -> root.getChildren().indexOf(node) > 0);
        root.getChildren().add(newForeground);
    }

    /**
     * Creates or returns the shared video background.
     * <p>
     * The video instance is reused across all screens.
     *
     * @param stage the main window whose size the video should follow
     * @return the shared MediaView containing the looping background video
     */
    private MediaView buildVideo(Stage stage) {

        if (sharedVideo != null) return sharedVideo;

        try {
            URL videoURL = getClass().getResource("/ui/backgrounds/dbd_intro.mp4");

            if (videoURL != null) {
                Media media = new Media(videoURL.toExternalForm());
                MediaPlayer player = new MediaPlayer(media);

                player.setCycleCount(MediaPlayer.INDEFINITE);
                player.setAutoPlay(true);

                if (!isTestEnvironment()) {
                    player.setMute(true);
                } else {
                    player.setMute(true);
                    player.setVolume(0);
                }

                MediaView view = new MediaView(player);

                if (!isTestEnvironment()) {
                    view.fitWidthProperty()
                        .bind(stage.widthProperty());
                    view.fitHeightProperty()
                        .bind(stage.heightProperty());
                }

                view.setPreserveRatio(false);

                sharedVideo = view;

                if (!isTestEnvironment()) {
                    SoundManager.getInstance().stopMusic();
                    SoundManager.getInstance().playMusic("background_music.wav");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sharedVideo;
    }

    /**
     * Builds the menu screen foreground panel.
     *
     * @param stage the main application window
     * @return a Parent containing the menu UI elements
     */
    private Parent buildMenuScreen(Stage stage) {

        VBox layout = new VBox(30);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        Label title = new Label("INSIDE THE MIST");
        title.setId("title-label");

        FadeTransition pulse = new FadeTransition(Duration.seconds(7), title);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.7);
        pulse.setCycleCount(FadeTransition.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        Button play = new Button("ENTER THE MIST!");
        play.setOnAction(e -> {
            if (!isTestEnvironment()) {
                SoundManager.getInstance().playSoundEffect("open.wav");
                SoundManager.getInstance().stopMusic();
                GameLauncher.startGame(stage);
            } else {
                GameLauncher.startGame(stage);
            }
        });

        Button options = new Button("OPTIONS");
        options.setOnAction(e -> {
            if (!isTestEnvironment()) {
                SoundManager.getInstance().playSoundEffect("click_on.wav");
            }
            OptionsUI ui = new OptionsUI(this);
            Parent optionsScreen = ui.buildOptionsScreen(stage);
            swapForeground(permanentRoot, optionsScreen);
        });

        Button exit = new Button("EXIT GAME");
        exit.setOnAction(e -> {
            if (!isTestEnvironment()) {
                SoundManager.getInstance().playSoundEffect("click_on.wav");
                stage.close();
            }
        });

        layout.getChildren().addAll(title, play, options, exit);
        return layout;
    }

    /**
     * Initializes the permanent root, video background, and default foreground.
     *
     * @param stage the main window used to display the menu
     */
    public void start(Stage stage) {

        stage.setTitle("Inside The Mist");

        permanentRoot = new StackPane();
        permanentRoot.setStyle("-fx-background-color:black;");

        MediaView video = buildVideo(stage);
        if (video != null) permanentRoot.getChildren().add(video);

        Parent menuScreen = buildMenuScreen(stage);
        permanentRoot.getChildren().add(menuScreen);

        Scene scene = new Scene(permanentRoot, 1920, 1080, Color.BLACK);

        try {
            URL css = getClass().getResource("/ui/style.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
        } catch (Exception e) {
            e.printStackTrace();
        }

        stage.setScene(scene);

        if (!isTestEnvironment()) {
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        }

        stage.show();
    }

    /**
     * Returns the permanent root, used by other screens for swapping.
     *
     * @return the StackPane containing the video and active foreground layer
     */
    public StackPane getPermanentRoot() {
        return permanentRoot;
    }

    /**
     * Rebuilds a new main menu screen for returning transitions.
     *
     * @param stage the window used to create the menu screen
     * @return a fresh menu screen layout
     */
    public Parent getMenuScreen(Stage stage) {
        return buildMenuScreen(stage);
    }

    /**
     * Returns the full menu root layout.
     * <p>
     * This is used when returning from other screens.
     *
     * @param stage the main window whose size guides layout creation
     * @return the updated StackPane containing the menu layout
     */
    public Parent buildMenuLayout(Stage stage) {

        if (permanentRoot == null) {
            permanentRoot = new StackPane();
            permanentRoot.setStyle("-fx-background-color:black;");

            MediaView video = buildVideo(stage);
            if (video != null) permanentRoot.getChildren().add(video);
        }

        Parent menuScreen = buildMenuScreen(stage);
        MenuUI.swapForeground(permanentRoot, menuScreen);

        return permanentRoot;
    }

}
