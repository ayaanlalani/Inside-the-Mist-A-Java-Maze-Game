package ca.sfu.cmpt276.insidethemist.ui;

import javafx.geometry.Pos;
import javafx.scene.Scene;       
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Pause menu overlay displayed during gameplay.
 * <p>
 * Used to resume play, adjust audio, or return to the main menu.
 * Styled to match the rest of the game.
 */
public class PauseMenuUI extends StackPane {

    private final SoundManager sound_manager = SoundManager.getInstance();
    
    private final VBox pause_menu_layout;
    private final VBox warning_prompt_layout;

    /** Confirmation prompt for exiting the game. */
    private final VBox exit_prompt_layout;

    private final Runnable on_continue;
    private final Stage primary_stage;

    /**
     * Constructs the pause menu UI and prepares all interactive layouts.
     * @param primary_stage the stage where the menu is shown
     * @param on_continue action to run when the player resumes the game
     * <p>I create all UI panels here so the pause menu can be toggled quickly during gameplay.</p>
     */
    public PauseMenuUI(Stage primary_stage, Runnable on_continue) {
        this.primary_stage = primary_stage;
        this.on_continue = on_continue;

        this.pause_menu_layout = create_pause_menu_layout();
        this.warning_prompt_layout = create_warning_prompt_layout();

        /** Creates the exit confirmation prompt. */
        this.exit_prompt_layout = create_exit_prompt_layout();

        this.setAlignment(Pos.CENTER);
        this.getStyleClass().add("pause-menu-container");

        /** All pause-related layouts added to this container. */
        this.getChildren().addAll(pause_menu_layout, warning_prompt_layout, exit_prompt_layout);

        this.setVisible(false);
    }

    /**
     * Builds the primary pause menu layout containing volume controls and buttons.
     * @return a VBox containing the pause menu UI
     * <p>I separate this to keep construction of the interface organized and readable.</p>
     */
    private VBox create_pause_menu_layout() {
        VBox menu_layout = new VBox(18);
        menu_layout.setAlignment(Pos.CENTER);
        menu_layout.getStyleClass().add("pause-menu-layout");
        menu_layout.setMaxSize(420, 560);

        Label title_label = new Label("PAUSED");
        title_label.setId("title-label");
        title_label.setStyle("-fx-font-size: 60px;");

        Label volume_label = new Label("Volume");
        volume_label.getStyleClass().add("info-header");

        Slider volume_slider = new Slider(0, 1.0, sound_manager.getVolume());
        volume_slider.getStyleClass().add("slider");

        Label volume_value_label = new Label(String.format("%.0f%%", sound_manager.getVolume() * 100));
        volume_value_label.getStyleClass().add("info-text");
        volume_value_label.setStyle("-fx-font-size: 20px; -fx-text-fill: #ff3b3b;");

        volume_slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double percent = newVal.doubleValue() * 100;
            volume_value_label.setText(String.format("%.0f%%", percent));
            sound_manager.setVolume(newVal.doubleValue());
        });

        ToggleButton mute_toggle = new ToggleButton("Mute");
        mute_toggle.getStyleClass().add("toggle-button");
        mute_toggle.setSelected(!sound_manager.isSoundEnabled());
        mute_toggle.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");
            sound_manager.setSoundStatus(!mute_toggle.isSelected());
        });

        Button continue_button = new Button("Continue Game");
        continue_button.getStyleClass().add("button");
        continue_button.setOnAction(e -> {
            e.consume();
            sound_manager.playSoundEffect("click_on.wav");
            showPauseMenu(false);
            on_continue.run();
        });

        Button main_menu_button = new Button("Return to Main Menu");
        main_menu_button.getStyleClass().add("button");
        main_menu_button.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");

            /** Shows the main menu confirmation prompt. */
            pause_menu_layout.setVisible(false);
            warning_prompt_layout.setVisible(true);
        });

        Button exit_button = new Button("Exit Game");
        exit_button.getStyleClass().add("button");
        exit_button.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");

            /**
             * Shows the exit confirmation prompt instead of the main menu prompt.
             */
            pause_menu_layout.setVisible(false);
            exit_prompt_layout.setVisible(true);
        });

        menu_layout.getChildren().addAll(
            title_label,
            continue_button,
            volume_label,
            volume_slider,
            volume_value_label,
            mute_toggle,
            main_menu_button,
            exit_button
        );

        return menu_layout;
    }

    /**
     * Builds the confirmation prompt for returning to the main menu.
     * @return VBox containing the warning prompt layout
     * <p>I keep this separate to make the menu system modular and easy to update.</p>
     */
    private VBox create_warning_prompt_layout() {
        VBox warning_layout = new VBox(20);
        warning_layout.setAlignment(Pos.CENTER);
        warning_layout.getStyleClass().add("warning-prompt-container");
        warning_layout.setMaxSize(420, 320);

        Label header_label = new Label("Return to Menu");
        header_label.getStyleClass().add("info-header");

        Label message_label = new Label("Are you sure you want to return to the main menu?");
        message_label.getStyleClass().add("info-text");
        message_label.setStyle("-fx-text-alignment: center;");

        Button proceed_button = new Button("Return to Main Menu");
        proceed_button.getStyleClass().add("button");
        proceed_button.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");
            sound_manager.stopMusic();
            go_to_main_menu();
        });

        Button cancel_button = new Button("Cancel");
        cancel_button.getStyleClass().add("button");
        cancel_button.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");
            warning_prompt_layout.setVisible(false);
            pause_menu_layout.setVisible(true);
        });

        warning_layout.getChildren().addAll(
            header_label, message_label,
            proceed_button, cancel_button
        );

        warning_layout.setVisible(false);
        return warning_layout;
    }

    /**
     * Constructs the exit confirmation layout for quitting the game.
     * @return a VBox containing the exit confirmation UI
     * <p>I separate this so the exit and main-menu prompts do not interfere with each other.</p>
     */
    private VBox create_exit_prompt_layout() {
        VBox exit_layout = new VBox(20);
        exit_layout.setAlignment(Pos.CENTER);
        exit_layout.getStyleClass().add("warning-prompt-container");
        exit_layout.setMaxSize(420, 320);

        Label header = new Label("Exit Game");
        header.getStyleClass().add("info-header");

        Label message = new Label("Are you sure you want to exit the game?");
        message.getStyleClass().add("info-text");
        message.setStyle("-fx-text-alignment: center;");

        Button yes = new Button("Exit Game");
        yes.getStyleClass().add("button");
        yes.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");
            System.exit(0);
        });

        Button no = new Button("Cancel");
        no.getStyleClass().add("button");
        no.setOnAction(e -> {
            sound_manager.playSoundEffect("click_on.wav");

            /** Hides the exit confirmation prompt and returns to pause menu. */
            exit_prompt_layout.setVisible(false);
            pause_menu_layout.setVisible(true);
        });

        exit_layout.getChildren().addAll(header, message, yes, no);
        exit_layout.setVisible(false);
        return exit_layout;
    }

    /**
     * Switches the scene root back to the main menu.
     * <p>I use this when the player confirms returning to the main menu during pause.</p>
     */
    private void go_to_main_menu() {
        MenuUI main_menu = new MenuUI();
        try {
            Scene currentScene = primary_stage.getScene();
            if (currentScene == null) {
                main_menu.start(primary_stage);
            } else {
                currentScene.setRoot(main_menu.buildMenuLayout(primary_stage));
            }

            /** Keeps fullscreen active when returning to menu. */
            primary_stage.setFullScreen(true);
            primary_stage.setFullScreenExitHint("");

            System.out.println("Returned to Main Menu (fullscreen preserved)");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Shows or hides the pause menu overlay.
     * @param visible true to display the pause menu, false to hide it
     * <p>I call this whenever the user presses the pause key during gameplay.</p>
     */
    public void showPauseMenu(boolean visible) {
        super.setVisible(visible);
        super.setMouseTransparent(!visible);

        if (!visible) {
            pause_menu_layout.setVisible(true);
            warning_prompt_layout.setVisible(false);

            /** Resets the exit confirmation prompt when closing the menu. */
            exit_prompt_layout.setVisible(false);
        }
    }
}
