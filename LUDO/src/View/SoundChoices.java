package View;

import Model.AppSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * The choices of the player about the sound. Mute everything, music on or off, sounds on or off,
 * and the volume of the music and of the sounds.
 *
 * The choices are saved in AppSettings, so the game remembers them for the next time. Mute all
 * wins over everything else, so one click silences the game and a second click brings back the
 * choices the player had before.
 *
 * The choices of the running game are kept here once, because two places change them, the Sound
 * tab of the settings window and the mute button of the game screen. Whoever shows them can ask
 * to hear about every change, so both places always show the same.
 */
public class SoundChoices {

    // The names of the choices in the settings file
    public static final String MUTE_ALL = "sound.muteAll";
    public static final String MUSIC = "sound.music";
    public static final String EFFECTS = "sound.effects";
    public static final String MUSIC_VOLUME = "sound.musicVolume";
    public static final String EFFECTS_VOLUME = "sound.effectsVolume";
    // The music starts a bit softer than the sounds, so it stays in the background
    public static final int DEFAULT_MUSIC_VOLUME = 50;
    public static final int DEFAULT_EFFECTS_VOLUME = 80;

    // The choices of the running game
    private static SoundChoices current = new SoundChoices();
    // Who wants to hear about every change of the current choices
    private static final List<Runnable> changeListeners = new ArrayList<>();

    private boolean muteAll = false;
    private boolean musicOn = true;
    private boolean effectsOn = true;
    private int musicVolume = DEFAULT_MUSIC_VOLUME;
    private int effectsVolume = DEFAULT_EFFECTS_VOLUME;

    /**
     * Reads the saved choices. A choice that was never saved gets its default value.
     */
    public static SoundChoices load(AppSettings settings) {
        SoundChoices choices = new SoundChoices();
        choices.setMuteAll(settings.getBoolean(MUTE_ALL, false));
        choices.setMusicOn(settings.getBoolean(MUSIC, true));
        choices.setEffectsOn(settings.getBoolean(EFFECTS, true));
        choices.setMusicVolume(settings.getInt(MUSIC_VOLUME, DEFAULT_MUSIC_VOLUME));
        choices.setEffectsVolume(settings.getInt(EFFECTS_VOLUME, DEFAULT_EFFECTS_VOLUME));
        return choices;
    }

    /**
     * Saves every choice, so the game remembers it next time.
     */
    public void save(AppSettings settings) {
        settings.setBoolean(MUTE_ALL, muteAll);
        settings.setBoolean(MUSIC, musicOn);
        settings.setBoolean(EFFECTS, effectsOn);
        settings.setInt(MUSIC_VOLUME, musicVolume);
        settings.setInt(EFFECTS_VOLUME, effectsVolume);
    }

    /**
     * True when music should be heard, so nothing mutes it and its volume is above 0.
     */
    public boolean playsMusic() {
        return !muteAll && musicOn && musicVolume > 0;
    }

    /**
     * True when the short sounds should be heard, so nothing mutes them and their volume is above 0.
     */
    public boolean playsEffects() {
        return !muteAll && effectsOn && effectsVolume > 0;
    }

    /**
     * Hands the choices to the sound player and the music player, so they count right away.
     */
    void applyTo(SoundPlayer effects, MusicPlayer music) {
        effects.setEffectsOn(playsEffects());
        effects.setVolume(effectsVolume);
        music.setVolume(musicVolume);
        if (playsMusic()) {
            music.start();
        } else {
            music.stop();
        }
    }

    /**
     * The choices of the running game.
     */
    public static synchronized SoundChoices current() {
        return current;
    }

    /**
     * Makes these the choices of the running game. They count right away, also in the middle of a
     * game, and everybody who listens hears about it.
     */
    public static void use(SoundChoices choices) {
        synchronized (SoundChoices.class) {
            current = choices;
        }
        choices.applyTo(SoundPlayer.shared(), MusicPlayer.shared());
        for (Runnable listener : new ArrayList<>(changeListeners)) {
            listener.run();
        }
    }

    /**
     * Reads the saved choices and makes them the choices of the running game. The start of the
     * game calls it once, so the music starts with the main menu unless the player turned it off.
     */
    public static void useSaved(AppSettings settings) {
        use(load(settings));
    }

    public static void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    public static void removeChangeListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    /**
     * A copy with the same choices, so a screen can change a copy and then use it.
     */
    public SoundChoices copy() {
        SoundChoices copy = new SoundChoices();
        copy.muteAll = muteAll;
        copy.musicOn = musicOn;
        copy.effectsOn = effectsOn;
        copy.musicVolume = musicVolume;
        copy.effectsVolume = effectsVolume;
        return copy;
    }

    // A volume outside 0 to 100 is moved to the nearest end
    private static int keepInRange(int volume) {
        return Math.max(0, Math.min(SoundPlayer.MAX_VOLUME, volume));
    }

    public boolean isMuteAll() {
        return muteAll;
    }

    public void setMuteAll(boolean muteAll) {
        this.muteAll = muteAll;
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public void setMusicOn(boolean musicOn) {
        this.musicOn = musicOn;
    }

    public boolean isEffectsOn() {
        return effectsOn;
    }

    public void setEffectsOn(boolean effectsOn) {
        this.effectsOn = effectsOn;
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(int musicVolume) {
        this.musicVolume = keepInRange(musicVolume);
    }

    public int getEffectsVolume() {
        return effectsVolume;
    }

    public void setEffectsVolume(int effectsVolume) {
        this.effectsVolume = keepInRange(effectsVolume);
    }
}
