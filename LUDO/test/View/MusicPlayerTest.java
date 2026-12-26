package View;

import org.junit.jupiter.api.Test;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import java.io.IOException;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of MusicPlayer and the music files of the game.
 *
 * The tests never start the music, so they pass on a computer without sound and make no noise
 * while the tests run. They check the files, the order of the pieces and the volume of the notes.
 * Every test method checks one thing only.
 */
public class MusicPlayerTest {

    // MP01. Every piece of music has its file in the music folder
    @Test
    void everyPieceHasItsFile() {
        for (String track : MusicPlayer.TRACKS) {
            assertNotNull(MusicPlayer.class.getResource(MusicPlayer.MUSIC_FOLDER + track), track);
        }
    }

    // MP02. Every music file is a MIDI file that Java can read and that has notes in it
    @Test
    void everyPieceIsReadableMidi() throws IOException, InvalidMidiDataException {
        for (String track : MusicPlayer.TRACKS) {
            URL file = MusicPlayer.class.getResource(MusicPlayer.MUSIC_FOLDER + track);
            assertTrue(MidiSystem.getSequence(file).getTickLength() > 0, track);
        }
    }

    // MP03. After a piece comes the next one
    @Test
    void nextPieceFollows() {
        assertEquals(1, MusicPlayer.nextTrack(0, 3));
    }

    // MP04. After the last piece comes the first one again
    @Test
    void lastPieceIsFollowedByTheFirst() {
        assertEquals(0, MusicPlayer.nextTrack(2, 3));
    }

    // MP05. At full volume a note is played as hard as in the file
    @Test
    void fullVolumeKeepsTheNote() {
        assertEquals(100, MusicPlayer.scaleVelocity(100, 100));
    }

    // MP06. At half the volume a note is played half as hard
    @Test
    void halfVolumeHalvesTheNote() {
        assertEquals(50, MusicPlayer.scaleVelocity(100, 50));
    }

    // MP07. A quiet note stays a note at a low volume, it never turns into the end of a note
    @Test
    void quietNoteStaysANote() {
        assertEquals(1, MusicPlayer.scaleVelocity(5, 10));
    }

    // MP08. At volume 0 every note is silent
    @Test
    void zeroVolumeSilencesTheNote() {
        assertEquals(0, MusicPlayer.scaleVelocity(100, 0));
    }

    // MP09. A volume above 100 is kept at 100
    @Test
    void volumeAboveMaximumIsKeptAtMaximum() {
        MusicPlayer player = new MusicPlayer();
        player.setVolume(150);

        assertEquals(100, player.getVolume());
    }

    // MP10. A new music player plays nothing until it is started
    @Test
    void newPlayerIsQuiet() {
        assertFalse(new MusicPlayer().isPlaying());
    }
}
