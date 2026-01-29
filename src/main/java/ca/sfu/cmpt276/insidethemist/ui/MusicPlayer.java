package ca.sfu.cmpt276.insidethemist.ui;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;

public class MusicPlayer {
    private MediaPlayer musicPlayer;
    private double masterVolume = 1.0;

    public void setMasterVolume(double volume) {
        this.masterVolume = volume;
        if (musicPlayer != null) {
            musicPlayer.setVolume(masterVolume);
        }
    }

    public void setMuted(boolean muted) {
        if (musicPlayer != null) {
            musicPlayer.setMute(muted);
        }
    }

    public boolean isActive() {
        return musicPlayer != null;
    }

    public void playMusic(String filename, double initialVolume) {
        stop();

        URL resourceUrl = getSoundURL(filename);
        if (resourceUrl == null) return;

        final Media media = new Media(resourceUrl.toExternalForm());
        final MediaPlayer player = new MediaPlayer(media);

        media.setOnError(() ->
            System.err.println("MEDIA ERROR (music): " + media.getError())
        );
        player.setOnError(() ->
            System.err.println("PLAYER ERROR (music): " + player.getError())
        );

        musicPlayer = player;

        player.setCycleCount(MediaPlayer.INDEFINITE);
        player.setVolume(0.0);
        player.play();

        this.masterVolume = initialVolume;

        Timeline fadeIn = new Timeline(
            new KeyFrame(Duration.seconds(3),
                new KeyValue(player.volumeProperty(), this.masterVolume))
        );
        fadeIn.play();
    }

    public void fadeOut(double seconds) {
        if (musicPlayer == null) return;

        Timeline fadeOut = new Timeline(
            new KeyFrame(Duration.seconds(seconds),
                new KeyValue(musicPlayer.volumeProperty(), 0.0))
        );
        fadeOut.setOnFinished(e -> stop());
        fadeOut.play();
    }

    public void stop() {
        if (musicPlayer != null) {
            MediaPlayer player = musicPlayer;
            musicPlayer = null;

            Platform.runLater(() -> {
                player.stop();
                player.dispose();
            });
        }
    }

    private URL getSoundURL(String filename) {
        String path = "/sounds/" + filename;
        URL resourceUrl = getClass().getResource(path);
        System.out.println("DEBUG Music lookup: " + path + " -> " + resourceUrl);

        if (resourceUrl == null) {
            System.err.println("Error: Unable to find music file: " + filename);
            return null;
        }
        return resourceUrl;
    }
}
