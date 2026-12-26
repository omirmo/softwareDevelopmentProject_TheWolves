package View;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Plays the short sounds of the game, like the dice or a capture.
 *
 * Every sound is a small WAV file in the sounds folder. A file is read once, the first time its
 * sound is needed, and kept as a Clip, so playing it again is fast. A Clip plays on its own
 * thread, so the game never waits for a sound to end.
 *
 * Sound must never stop the game. When a file is missing, or the computer has no sound device,
 * the sound is simply not played and the game goes on in silence.
 *
 * The sound files come from the Casino Audio, Interface Sounds, Impact Sounds and Music Jingles
 * packs by Kenney, kenney.nl, who gives them to everyone for free under the CC0 license. The file
 * credits.txt in the sounds folder lists the pack of every file.
 */
public class SoundPlayer implements EffectPlayer {

    // The folder of the sound files, inside the src folder and inside the JAR
    public static final String SOUNDS_FOLDER = "/sounds/";
    // The quietest gain we use, in decibel. Anything lower sounds like silence anyway.
    public static final float SILENT_GAIN = -80f;
    // The volume goes from 0, silent, to 100, the full loudness of the file
    public static final int MAX_VOLUME = 100;

    // The one player the running game uses, made the first time somebody asks for it
    private static SoundPlayer shared;

    // The sounds that were already read, ready to play again
    private final Map<SoundEffect, Clip> clips = new EnumMap<>(SoundEffect.class);
    // The sounds that could not be read, so we do not try again every time
    private final Set<SoundEffect> missing = EnumSet.noneOf(SoundEffect.class);
    private boolean effectsOn = true;
    private int volume = MAX_VOLUME;

    /**
     * The sound player of the running game.
     */
    public static synchronized SoundPlayer shared() {
        if (shared == null) {
            shared = new SoundPlayer();
        }
        return shared;
    }

    public synchronized boolean isEffectsOn() {
        return effectsOn;
    }

    /**
     * Turns the sounds on or off. When they are off, play does nothing at all.
     */
    public synchronized void setEffectsOn(boolean effectsOn) {
        this.effectsOn = effectsOn;
    }

    public synchronized int getVolume() {
        return volume;
    }

    /**
     * Sets the loudness of the sounds, from 0 to 100. A number outside that range is moved to the
     * nearest end, so a wrong value never makes the game too loud.
     */
    public synchronized void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(MAX_VOLUME, volume));
    }

    /**
     * Plays a sound from its start and returns right away. When the sounds are off, the volume is 0,
     * the file is missing or the computer cannot play sound, nothing happens.
     */
    @Override
    public synchronized void play(SoundEffect effect) {
        if (effect == null || !effectsOn || volume == 0) {
            return;
        }
        Clip clip = clipFor(effect);
        if (clip == null) {
            return;
        }
        try {
            // A sound that still plays starts again from the beginning
            clip.stop();
            clip.setFramePosition(0);
            setGain(clip, gainFor(volume));
            clip.start();
        } catch (RuntimeException brokenDevice) {
            // The sound device stopped working, the game goes on in silence
        }
    }

    /**
     * True when the file of this sound was already read. The tests use it to check that a sound
     * that is turned off is never even read.
     */
    synchronized boolean hasLoaded(SoundEffect effect) {
        return clips.containsKey(effect);
    }

    // The clip of a sound, read from its file the first time. Null when it cannot be played.
    private Clip clipFor(SoundEffect effect) {
        if (missing.contains(effect)) {
            return null;
        }
        Clip clip = clips.get(effect);
        if (clip == null) {
            clip = loadClip(SOUNDS_FOLDER + effect.getFileName());
            if (clip == null) {
                missing.add(effect);
            } else {
                clips.put(effect, clip);
            }
        }
        return clip;
    }

    /**
     * Reads a sound file into a clip. Returns null when the file is missing, is not a sound
     * file, or the computer has no sound device.
     */
    static Clip loadClip(String path) {
        URL file = SoundPlayer.class.getResource(path);
        if (file == null) {
            return null;
        }
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException
                | SecurityException noSound) {
            return null;
        }
    }

    /**
     * Turns a volume from 0 to 100 into the gain of a sound in decibel. Our ears hear loudness on a
     * scale of ratios, so half the volume is about 6 decibel quieter, not half of the number.
     * Full volume is 0 decibel, the file as it is, and volume 0 is silent.
     */
    static float gainFor(int volume) {
        if (volume <= 0) {
            return SILENT_GAIN;
        }
        double ratio = Math.min(volume, MAX_VOLUME) / (double) MAX_VOLUME;
        return (float) Math.max(SILENT_GAIN, 20 * Math.log10(ratio));
    }

    // Sets the gain when the sound device allows it, kept inside the range the device accepts
    private static void setGain(Clip clip, float gain) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), gain)));
    }
}
