package ca.sfu.cmpt276.insidethemist.ui;

public class SoundManager {

    private static final SoundManager INSTANCE = new SoundManager();
    public static SoundManager getInstance() {
        return INSTANCE;
    }

    private boolean soundEnabled;
    private double currentVolume;

    private final MusicPlayer musicPlayer;
    private final SfxPlayer sfxPlayer;

    private SoundManager() {
        this.soundEnabled = true;
        this.currentVolume = 1.0;

        this.musicPlayer = new MusicPlayer();
        this.sfxPlayer = new SfxPlayer();

        // movement
        sfxPlayer.preload("footstep.wav", 8);

        // UI
        sfxPlayer.preload("ui_click.wav", 2);
        sfxPlayer.preload("click_on.wav", 2);
        sfxPlayer.preload("open.wav", 2);
        sfxPlayer.preload("pause_on.wav", 1);

        // player
        sfxPlayer.preload("hurt.wav", 2);
        sfxPlayer.preload("death.wav", 1);

        // pickups
        sfxPlayer.preload("gear_pickup.wav", 2);
        sfxPlayer.preload("bonus_pickup.wav", 2);

        // interactions
        sfxPlayer.preload("engine_repaired.wav", 1);
        sfxPlayer.preload("already.wav", 1);
        sfxPlayer.preload("fail.wav", 1);
        sfxPlayer.preload("blocked.wav", 1);
        sfxPlayer.preload("error.wav", 1);

        // enemy
        sfxPlayer.preload("monster_growl.wav", 1);

        // menu / state
        sfxPlayer.preload("game_over.wav", 1);
        sfxPlayer.preload("game_on.wav", 1);

    }

    // volume control

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setSoundStatus(boolean enabled) {
        this.soundEnabled = enabled;
        musicPlayer.setMuted(!enabled);
    }

    public void setVolume(double volume) {
        volume = Math.max(0.0, Math.min(volume, 1.0));
        this.currentVolume = volume;

        musicPlayer.setMasterVolume(volume);
        sfxPlayer.setMasterVolume(volume);
    }

    public double getVolume() {
        return currentVolume;
    }

    // music

    public void playMusic(String filename) {
        if (!soundEnabled) return;
        musicPlayer.playMusic(filename, currentVolume);
    }

    public void fadeOutMusic() {
        musicPlayer.fadeOut(2.0);
    }

    public void stopMusic() {
        musicPlayer.stop();
    }

    // sound effects

    public void playSoundEffect(String filename) {
        if (!soundEnabled) return;

        if ("footstep.wav".equalsIgnoreCase(filename)) {
            sfxPlayer.playSfx(filename, 0.55);
            return;}

        sfxPlayer.playSfx(filename, currentVolume);
    }
}
