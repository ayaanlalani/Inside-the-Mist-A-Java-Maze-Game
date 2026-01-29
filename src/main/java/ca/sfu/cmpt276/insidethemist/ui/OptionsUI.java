package ca.sfu.cmpt276.insidethemist.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Options menu screen.
 * <p>
 * Attached as a foreground layer while the video remains persistent behind it.
 */
public class OptionsUI {

    private final MenuUI menuRef;

    // constructor now takes the real MenuUI
    public OptionsUI(MenuUI menuRef) {
        this.menuRef = menuRef;
    }

    /**
     * Builds and returns the options foreground panel.
     * <p>
     * Uses the main menu reference for returning navigation and layout reuse.
     */
    public Parent buildOptionsScreen(Stage stage) {

        VBox layout = new VBox(25);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));

        Label title = new Label("OPTIONS");
        title.setId("title-label");

        SoundManager sm = SoundManager.getInstance();

        ToggleButton sfxToggle =
                new ToggleButton("Sound Effects: " + (sm.isSoundEnabled() ? "ON" : "OFF"));
        sfxToggle.setSelected(sm.isSoundEnabled());

        sfxToggle.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");
            boolean enabled = sfxToggle.isSelected();
            sm.setSoundStatus(enabled);
            sfxToggle.setText("Sound Effects: " + (enabled ? "ON" : "OFF"));
        });

        Label volumeLabel = new Label("Volume: " + (int) (sm.getVolume() * 100) + "%");

        Slider volumeSlider = new Slider(0, 1, sm.getVolume());
        volumeSlider.setPrefWidth(300);
        volumeSlider.setShowTickMarks(true);
        volumeSlider.setMajorTickUnit(0.25);
        volumeSlider.setBlockIncrement(0.05);

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            sm.setVolume(newVal.doubleValue());
            volumeLabel.setText("Volume: " + (int) (newVal.doubleValue() * 100) + "%");
        });

        VBox volumeBox = new VBox(10, volumeLabel, volumeSlider);
        volumeBox.setAlignment(Pos.CENTER);

        Button howToPlay = new Button("HOW TO PLAY");
        howToPlay.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");

            // FIX: give HowToPlayUI the real MenuUI
            HowToPlayUI how = new HowToPlayUI(menuRef);

            Parent screen = how.createHowToPlayLayout(stage, menuRef.getPermanentRoot());
            MenuUI.swapForeground(menuRef.getPermanentRoot(), screen);
        });

        Button back = new Button("BACK TO MAIN MENU");
        back.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");
            Parent menuScreen = menuRef.getMenuScreen(stage);
            MenuUI.swapForeground(menuRef.getPermanentRoot(), menuScreen);
            stage.setTitle("Inside The Mist");
        });

        layout.getChildren().addAll(title, sfxToggle, volumeBox, howToPlay, back);

        StackPane root = new StackPane();
        // remove the solid black background so video stays visible
        root.getChildren().add(layout);
        StackPane.setAlignment(layout, Pos.CENTER);

        return root;
    }
}
