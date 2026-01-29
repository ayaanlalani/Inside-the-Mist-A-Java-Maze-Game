package ca.sfu.cmpt276.insidethemist.ui;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;
import java.util.*;

public class SfxPlayer {
    private final Map<String, List<Clip>> clipPools = new HashMap<>();
    private final Map<String, Integer> poolIndex = new HashMap<>();
    private double masterVolume = 1.0;

    public void setMasterVolume(double volume) {
        this.masterVolume = volume;
    }

    public void preload(String filename, int poolSize) {
        if (clipPools.containsKey(filename)) {
            return; // already loaded
        }

        List<Clip> pool = new ArrayList<>(poolSize);
        URL url = getSoundURL(filename);
        if (url == null) return;

        try {
            for (int i = 0; i < poolSize; i++) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                pool.add(clip);
            }
            clipPools.put(filename, pool);
            poolIndex.put(filename, 0);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error preloading SFX: " + filename);
            e.printStackTrace();
        }
    }

    public Clip playSfx(String filename, double volume) {
        List<Clip> pool = clipPools.get(filename);
        if (pool == null) {
            preload(filename, 1);
            pool = clipPools.get(filename);
            if (pool == null || pool.isEmpty()) {
                return null;
            }
        }

        Clip clip = acquireClip(filename, pool);
        if (clip == null) return null;

        applyVolume(clip, volume * masterVolume);

        // reset playhead
        clip.stop();
        clip.setFramePosition(0);

        clip.start();

        return clip; 
    }

    private Clip acquireClip(String filename, List<Clip> pool) {
        int idx = poolIndex.getOrDefault(filename, 0);
        int size = pool.size();

        for (int i = 0; i < size; i++) {
            Clip c = pool.get((idx + i) % size);
            if (!c.isRunning()) {
                int newIdx = (idx + i + 1) % size;
                poolIndex.put(filename, newIdx);
                return c;
            }
        }

        poolIndex.put(filename, (idx + 1) % size);
        return pool.get(0);
    }

    private void applyVolume(Clip clip, double linearVolume) {
        if (linearVolume <= 0.0) {
            linearVolume = 0.0001;
        }

        try {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (20.0 * Math.log10(linearVolume));

            if (dB < gain.getMinimum()) dB = gain.getMinimum();
            if (dB > gain.getMaximum()) dB = gain.getMaximum();

            gain.setValue(dB);
        } catch (IllegalArgumentException e) {
            System.err.println("Volume control not supported for this clip.");
        }
    }

    private URL getSoundURL(String filename) {
        String path = "/sounds/" + filename;
        URL resourceUrl = getClass().getResource(path);
        System.out.println("DEBUG SFX lookup: " + path + " -> " + resourceUrl);

        if (resourceUrl == null) {
            System.err.println("Error: Unable to find SFX file: " + filename);
            return null;
        }
        return resourceUrl;
    }
}
