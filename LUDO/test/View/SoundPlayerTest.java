package View;

import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests of SoundPlayer and the sound files of the game.
 *
 * The tests never play a sound, so they pass on a computer without speakers and make no noise
 * while the tests run. They check the files, the volume and that a sound that is off is never read.
 * Every test method checks one thing only.
 */
public class SoundPlayerTest {

    // SP01. Every sound of the game has its file in the sounds folder
    @Test
    void everySoundHasItsFile() {
        for (SoundEffect effect : SoundEffect.values()) {
            assertNotNull(SoundPlayer.class.getResource(SoundPlayer.SOUNDS_FOLDER + effect.getFileName()),
                    effect.getFileName());
        }
    }

    // SP02. Every sound file is a WAV file that Java can read
    @Test
    void everySoundFileIsWav() throws IOException, UnsupportedAudioFileException {
        for (SoundEffect effect : SoundEffect.values()) {
            URL file = SoundPlayer.class.getResource(SoundPlayer.SOUNDS_FOLDER + effect.getFileName());
            assertEquals(AudioFileFormat.Type.WAVE, AudioSystem.getAudioFileFormat(file).getType(), effect.getFileName());
        }
    }

    // SP03. A file that does not exist gives no clip and no error
    @Test
    void missingFileGivesNoClip() {
        assertNull(SoundPlayer.loadClip(SoundPlayer.SOUNDS_FOLDER + "no-such-sound.wav"));
    }

    // SP04. Full volume plays the file as it is, a gain of 0 decibel
    @Test
    void fullVolumeIsZeroDecibel() {
        assertEquals(0f, SoundPlayer.gainFor(100), 0.001f);
    }

    // SP05. Half the volume is about 6 decibel quieter
    @Test
    void halfVolumeIsSixDecibelQuieter() {
        assertEquals(-6.02f, SoundPlayer.gainFor(50), 0.01f);
    }

    // SP06. Volume 0 is silent
    @Test
    void zeroVolumeIsSilent() {
        assertEquals(SoundPlayer.SILENT_GAIN, SoundPlayer.gainFor(0));
    }

    // SP07. A volume above 100 is kept at 100
    @Test
    void volumeAboveMaximumIsKeptAtMaximum() {
        SoundPlayer player = new SoundPlayer();
        player.setVolume(150);

        assertEquals(100, player.getVolume());
    }

    // SP08. A volume below 0 is kept at 0
    @Test
    void volumeBelowZeroIsKeptAtZero() {
        SoundPlayer player = new SoundPlayer();
        player.setVolume(-5);

        assertEquals(0, player.getVolume());
    }

    // SP09. When the sounds are off, playing a sound does not even read its file
    @Test
    void soundThatIsOffIsNotRead() {
        SoundPlayer player = new SoundPlayer();
        player.setEffectsOn(false);

        player.play(SoundEffect.DICE);

        assertFalse(player.hasLoaded(SoundEffect.DICE));
    }

    // SP10. Playing no sound at all is not an error
    @Test
    void playingNothingIsNoError() {
        assertDoesNotThrow(() -> new SoundPlayer().play(null));
    }
}
