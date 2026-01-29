package ca.sfu.cmpt276.insidethemist.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Represents the pop-up screen shown when the player wins the game.
 * Displays final stats, achievements, and navigation options.
 * @author Kush
 */
public class GameWonUI extends VBox {

    private Label score_label;
    private Label gears_label;
    private Label engines_label;

    private final Runnable on_restart_action;
    private final Runnable on_main_menu_action;

    /**
     * Creates the "Game Won" pop-up screen.
     * Displays the victory message, performance stats, and navigation buttons.
     *
     * @param on_restart_action  action to execute when "Play Again" is pressed
     * @param on_main_menu_action action to execute when "Main Menu" is pressed
     */
    public GameWonUI(Runnable on_restart_action, Runnable on_main_menu_action) {
        this.on_restart_action = on_restart_action;
        this.on_main_menu_action = on_main_menu_action;

        // Main layout configuration
        this.setAlignment(Pos.CENTER);
        this.setSpacing(15);
        this.setPadding(new Insets(30));
        this.getStyleClass().add("pause-menu-container");
        this.setMaxWidth(450);

        // Title section
        Label title = new Label("ESCAPE SUCCESSFUL :)) You Won!");
        title.setId("title-label");
        title.setStyle("-fx-font-size: 36px;");
        title.getStyleClass().add("game-won-title");

        Label subtitle = new Label("Dave successfully escaped from the mist!");
        subtitle.getStyleClass().add("info-text");

        // Statistics section
        VBox stats_box = new VBox(10);
        stats_box.setAlignment(Pos.CENTER);

        Label final_score_header = new Label("Final Score");
        final_score_header.getStyleClass().add("final-score-header-victory");

        this.score_label = new Label("2640");
        this.score_label.setId("title-label");
        this.score_label.setStyle("-fx-font-size: 48px;");

        // Gears and engines subsection
        HBox final_stats_box = new HBox(40);
        final_stats_box.setAlignment(Pos.CENTER);

        VBox gears_box = new VBox(5);
        gears_box.setAlignment(Pos.CENTER);
        this.gears_label = new Label("16/16");
        this.gears_label.getStyleClass().add("info-text");
        Label gears_header = new Label("Gears");
        gears_header.getStyleClass().add("info-text");
        gears_box.getChildren().addAll(this.gears_label, gears_header);

        VBox engines_box = new VBox(5);
        engines_box.setAlignment(Pos.CENTER);
        this.engines_label = new Label("4/4");
        this.engines_label.getStyleClass().add("info-text");
        Label engines_header = new Label("Engines");
        engines_header.getStyleClass().add("info-text");
        engines_box.getChildren().addAll(this.engines_label, engines_header);

        final_stats_box.getChildren().addAll(gears_box, engines_box);
        stats_box.getChildren().addAll(final_score_header, this.score_label, final_stats_box);

        // Buttons section
        Button restart_button = new Button("Play Again");
        restart_button.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");
            this.on_restart_action.run();
        });

        Button main_menu_button = new Button("Main Menu");
        main_menu_button.setOnAction(e -> {
            SoundManager.getInstance().playSoundEffect("click_on.wav");
            this.on_main_menu_action.run();
        });

        // Final layout assembly
        this.getChildren().addAll(
            title,
            subtitle,
            stats_box,
            restart_button,
            main_menu_button
        );

        this.setVisible(false);
    }

    /**
     * Updates the displayed statistics before showing the victory screen.
     *
     * @param score   the player's final score
     * @param gears   the number of gears collected
     * @param engines the number of engines repaired
     */
    public void setFinalStats(int score, int gears, int engines) {
        this.score_label.setText(String.valueOf(score));
        this.gears_label.setText(gears + "/16");
        this.engines_label.setText(engines + "/4");
    }
}
