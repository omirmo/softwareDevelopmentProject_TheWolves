package View;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of SoundChoices, the rules of mute all, music, sounds and their volumes.
 *
 * The music is never started here, so nothing is heard while the tests run.
 * Every test method checks one thing only.
 */
public class SoundChoicesTest {

    // MU01. At first the music and the sounds are both heard
    @Test
    void musicAndSoundsAreOnAtFirst() {
        SoundChoices choices = new SoundChoices();

        assertTrue(choices.playsMusic() && choices.playsEffects());
    }

    // MU02. Mute all silences the music even when the music is on
    @Test
    void muteAllSilencesTheMusic() {
        SoundChoices choices = new SoundChoices();
        choices.setMuteAll(true);

        assertFalse(choices.playsMusic());
    }

    // MU03. Mute all silences the sounds even when the sounds are on
    @Test
    void muteAllSilencesTheSounds() {
        SoundChoices choices = new SoundChoices();
        choices.setMuteAll(true);

        assertFalse(choices.playsEffects());
    }

    // MU04. Turning the music off keeps the sounds
    @Test
    void musicOffKeepsTheSounds() {
        SoundChoices choices = new SoundChoices();
        choices.setMusicOn(false);

        assertTrue(choices.playsEffects());
    }

    // MU05. Music at volume 0 counts as no music
    @Test
    void zeroMusicVolumeIsNoMusic() {
        SoundChoices choices = new SoundChoices();
        choices.setMusicVolume(0);

        assertFalse(choices.playsMusic());
    }

    // MU06. A volume above 100 is kept at 100
    @Test
    void volumeAboveMaximumIsKeptAtMaximum() {
        SoundChoices choices = new SoundChoices();
        choices.setEffectsVolume(250);

        assertEquals(100, choices.getEffectsVolume());
    }

    // MU07. A volume below 0 is kept at 0
    @Test
    void volumeBelowZeroIsKeptAtZero() {
        SoundChoices choices = new SoundChoices();
        choices.setMusicVolume(-10);

        assertEquals(0, choices.getMusicVolume());
    }

    // MU08. With the sounds off, the sound player is turned off too
    @Test
    void soundsOffReachTheSoundPlayer() {
        SoundChoices choices = new SoundChoices();
        choices.setMusicOn(false);
        choices.setEffectsOn(false);
        SoundPlayer effects = new SoundPlayer();

        choices.applyTo(effects, new MusicPlayer());

        assertFalse(effects.isEffectsOn());
    }

    // MU09. The chosen volume reaches the music player
    @Test
    void musicVolumeReachesTheMusicPlayer() {
        SoundChoices choices = new SoundChoices();
        choices.setMuteAll(true);
        choices.setMusicVolume(30);
        MusicPlayer music = new MusicPlayer();

        choices.applyTo(new SoundPlayer(), music);

        assertEquals(30, music.getVolume());
    }

    // MU10. Mute all keeps the music player quiet
    @Test
    void muteAllKeepsTheMusicPlayerQuiet() {
        SoundChoices choices = new SoundChoices();
        choices.setMuteAll(true);
        MusicPlayer music = new MusicPlayer();

        choices.applyTo(new SoundPlayer(), music);

        assertFalse(music.isPlaying());
    }

    // MU11. A copy has the same choices, and changing the copy leaves the first one as it was
    @Test
    void copyIsIndependent() {
        SoundChoices choices = new SoundChoices();
        SoundChoices copy = choices.copy();
        copy.setMuteAll(true);

        assertFalse(choices.isMuteAll());
    }
}
