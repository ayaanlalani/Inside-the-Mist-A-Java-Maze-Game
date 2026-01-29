package ca.sfu.cmpt276.insidethemist.ui;

import javafx.animation.FadeTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * NotificationUI provides temporary text popup notifications for game events.
 * These notifications appear on screen briefly and fade out automatically.
 */
public class NotificationUI extends StackPane {
    
    private Label notificationLabel;
    private Timeline hideTimeline;
    
    public NotificationUI() {
        initializeNotification();
    }
    
    private void initializeNotification() {
        // Create the notification label
        notificationLabel = new Label();
        notificationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        notificationLabel.setTextFill(Color.WHITE);
        notificationLabel.setStyle(
            "-fx-background-color: rgba(0, 0, 0, 0.8); " +
            "-fx-padding: 15 25 15 25; " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-color: rgba(255, 255, 255, 0.3); " +
            "-fx-border-width: 2;"
        );
        
        // Position the notification at the center of the screen
        this.setAlignment(Pos.CENTER);
        this.getChildren().add(notificationLabel);
        
        // Initially hidden
        this.setVisible(false);
        this.setMouseTransparent(true); // Don't block mouse events
    }
    
    /**
     * Show a notification with the given message
     * @param message The text to display
     * @param textColor The color of the text (default: white)
     * @param duration How long to show the notification in seconds (default: 2.5)
     */
    public void showNotification(String message, Color textColor, double duration) {
        // Stop any existing timeline
        if (hideTimeline != null) {
            hideTimeline.stop();
        }
        
        // Set the message and color
        notificationLabel.setText(message);
        notificationLabel.setTextFill(textColor);
        
        // Show the notification
        this.setVisible(true);
        this.setOpacity(1.0);
        
        // Create fade out animation after the specified duration
        hideTimeline = new Timeline(
            new KeyFrame(Duration.seconds(duration), e -> fadeOut())
        );
        hideTimeline.play();
    }
    
    /**
     * Show a notification with default settings (white text, 2.5 second duration)
     * @param message The text to display
     */
    public void showNotification(String message) {
        showNotification(message, Color.WHITE, 2.5);
    }
    
    /**
     * Show a success notification (green text)
     * @param message The text to display
     */
    public void showSuccessNotification(String message) {
        showNotification(message, Color.LIGHTGREEN, 2.5);
    }
    
    /**
     * Show an error notification (red text)
     * @param message The text to display
     */
    public void showErrorNotification(String message) {
        showNotification(message, Color.LIGHTCORAL, 2.5);
    }
    
    /**
     * Show a warning notification (yellow text)
     * @param message The text to display
     */
    public void showWarningNotification(String message) {
        showNotification(message, Color.YELLOW, 2.5);
    }
    
    private void fadeOut() {
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(0.5), this);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.0);
        fadeTransition.setOnFinished(e -> this.setVisible(false));
        fadeTransition.play();
    }
    
    /**
     * Hide the notification immediately
     */
    public void hideNotification() {
        if (hideTimeline != null) {
            hideTimeline.stop();
        }
        this.setVisible(false);
    }
}