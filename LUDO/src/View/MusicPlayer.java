package View;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiMessage;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Receiver;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Synthesizer;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.net.URL;

/**
 * Plays the background music of the game, from the main menu to the end of every game.
 *
 * The music is a few MIDI files, played one after the other. When the last one ends, the first one
 * starts again. A MIDI file only holds the notes, so it is tiny, and Java plays it with its own
 * built in synthesizer, no library is needed.
 *
 * Like the short sounds, the music must never stop the game. When the computer cannot play MIDI,
 * the game simply has no music.
 *
 * The three pieces are rags by Scott Joplin, which are in the public domain. The MIDI files come
 * from the Mutopia Project, see credits.txt in the sounds folder.
 */
public class MusicPlayer {

    // The folder of the music files, inside the src folder and inside the JAR
    public static final String MUSIC_FOLDER = "/sounds/music/";
    // The music files in the order they are played. After the last one comes the first one again.
    static final String[] TRACKS = {"the-entertainer.mid", "pineapple-rag.mid", "elite-syncopations.mid"};
    // The number of the MIDI message that says a piece has ended
    private static final int END_OF_TRACK = 47;

    // The one music player the running game uses, made the first time somebody asks for it
    private static MusicPlayer shared;

    // Plays the notes of a file in time, and the synthesizer turns the notes into sound
    private Sequencer sequencer;
    private Synthesizer synthesizer;
    // Sits between the two and makes the notes softer or louder, see VolumeReceiver
    private VolumeReceiver volumeReceiver;
    // True when the computer cannot play MIDI, so we never try again
    private boolean unavailable;
    // True while the player wants music, even in the moment the device is still opening
    private boolean playing;
    private int trackIndex;
    private int volume = SoundPlayer.MAX_VOLUME;

    /**
     * The music player of the running game.
     */
    public static synchronized MusicPlayer shared() {
        if (shared == null) {
            shared = new MusicPlayer();
        }
        return shared;
    }

    public synchronized boolean isPlaying() {
        return playing;
    }

    /**
     * Starts the music, or goes on from where it stopped. The first time, the synthesizer opens on a
     * thread of its own, because that takes a moment and the screens should not wait for it.
     */
    public synchronized void start() {
        if (playing || unavailable) {
            return;
        }
        playing = true;
        if (sequencer == null) {
            Thread opener = new Thread(this::openAndPlay, "Music");
            // The game may close while the music opens, this thread must not keep it running
            opener.setDaemon(true);
            opener.start();
        } else if (sequencer.getSequence() != null || loadTrack(trackIndex)) {
            sequencer.start();
        }
    }

    /**
     * Stops the music. It goes on from the same place when start is called again.
     */
    public synchronized void stop() {
        playing = false;
        if (sequencer != null && sequencer.isRunning()) {
            sequencer.stop();
        }
    }

    public synchronized int getVolume() {
        return volume;
    }

    /**
     * Sets the loudness of the music, from 0 to 100. A number outside that range is moved to the
     * nearest end. The new loudness counts from the next note on.
     */
    public synchronized void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(SoundPlayer.MAX_VOLUME, volume));
        if (volumeReceiver != null) {
            volumeReceiver.volume = this.volume;
        }
    }

    /**
     * Stops the music and lets go of the synthesizer. The game calls it when it closes, because
     * the sequencer runs on a thread of its own that would otherwise keep the program running.
     */
    public synchronized void close() {
        playing = false;
        closeDevices();
    }

    // Opens the synthesizer and the sequencer, then plays the current piece if music is still wanted
    private synchronized void openAndPlay() {
        try {
            synthesizer = MidiSystem.getSynthesizer();
            synthesizer.open();
            // false means the sequencer is not connected yet, we connect it through the volume receiver
            sequencer = MidiSystem.getSequencer(false);
            sequencer.open();
            volumeReceiver = new VolumeReceiver(synthesizer.getReceiver(), volume);
            sequencer.getTransmitter().setReceiver(volumeReceiver);
            sequencer.addMetaEventListener(this::onMetaMessage);
        } catch (MidiUnavailableException | SecurityException | IllegalStateException noMidi) {
            unavailable = true;
            playing = false;
            closeDevices();
            return;
        }
        if (playing && loadTrack(trackIndex)) {
            sequencer.start();
        }
    }

    // Puts a piece into the sequencer. Returns false when its file cannot be read.
    private boolean loadTrack(int index) {
        URL file = MusicPlayer.class.getResource(MUSIC_FOLDER + TRACKS[index]);
        if (file == null) {
            return false;
        }
        try {
            sequencer.setSequence(MidiSystem.getSequence(file));
            return true;
        } catch (IOException | InvalidMidiDataException brokenFile) {
            return false;
        }
    }

    // The sequencer tells us when a piece ended. It does that on its own thread, so the next piece
    // is started on the Swing thread, like every other change of the game.
    private void onMetaMessage(MetaMessage message) {
        if (message.getType() == END_OF_TRACK) {
            SwingUtilities.invokeLater(this::playNextTrack);
        }
    }

    private synchronized void playNextTrack() {
        if (!playing || sequencer == null) {
            return;
        }
        trackIndex = nextTrack(trackIndex, TRACKS.length);
        if (loadTrack(trackIndex)) {
            sequencer.setTickPosition(0);
            sequencer.start();
        }
    }

    // Closes what was opened, when the game closes or the computer turned out to have no MIDI
    private void closeDevices() {
        if (sequencer != null) {
            sequencer.close();
            sequencer = null;
        }
        if (synthesizer != null) {
            synthesizer.close();
            synthesizer = null;
        }
    }

    /**
     * The number of the piece after the given one. After the last piece comes the first again.
     */
    static int nextTrack(int current, int count) {
        return (current + 1) % count;
    }

    /**
     * How hard a note is played at the given volume. MIDI calls that the velocity, from 1 to 127,
     * and 0 means the note ends. A note that was heard stays at least 1, so a quiet note does not
     * turn into the end of a note, and volume 0 makes every note silent.
     */
    static int scaleVelocity(int velocity, int volume) {
        if (velocity <= 0 || volume <= 0) {
            return 0;
        }
        return Math.max(1, velocity * Math.min(volume, SoundPlayer.MAX_VOLUME) / SoundPlayer.MAX_VOLUME);
    }

    /**
     * Passes every note from the sequencer to the synthesizer, made softer by the volume.
     * Every MIDI file sets its own loudness, so changing the velocity of the notes is the one way
     * that works the same for every file.
     */
    private static class VolumeReceiver implements Receiver {

        private final Receiver synthesizerInput;
        // Read by the sequencer thread, so every change must be seen there right away
        private volatile int volume;

        VolumeReceiver(Receiver synthesizerInput, int volume) {
            this.synthesizerInput = synthesizerInput;
            this.volume = volume;
        }

        @Override
        public void send(MidiMessage message, long timeStamp) {
            if (message instanceof ShortMessage) {
                ShortMessage note = (ShortMessage) message;
                if (note.getCommand() == ShortMessage.NOTE_ON && note.getData2() > 0) {
                    try {
                        message = new ShortMessage(ShortMessage.NOTE_ON, note.getChannel(), note.getData1(),
                                scaleVelocity(note.getData2(), volume));
                    } catch (InvalidMidiDataException cannotHappen) {
                        // The values come from a valid note, so the note is simply passed on as it was
                    }
                }
            }
            synthesizerInput.send(message, timeStamp);
        }

        @Override
        public void close() {
            synthesizerInput.close();
        }
    }
}
