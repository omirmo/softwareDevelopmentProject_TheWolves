package Model;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;

/**
 * The choices of the player that the game remembers between runs, like the language, the dark
 * mode or the volume of the music.
 *
 * Every choice is kept as a name and a value in a small text file in the data folder, see
 * DataFolder. The file is written again after every change, so a choice is kept even when the
 * game is closed in the middle. Every feature uses names that start with its own word, for
 * example language or sound, so two features never change the same choice.
 *
 * A missing file, a damaged file or a value that is not a number is not an error. The game then
 * simply uses the default value of that choice, because a lost choice must never stop the game.
 */
public class AppSettings {

    public static final String FILE_NAME = "settings.properties";

    // The one object the running game uses. It is created the first time somebody asks for it.
    private static AppSettings shared;

    // The file of the choices. When it is null the choices are kept only while the game runs.
    private final File file;
    // The choices that were read from the file or set while the game runs
    private final Properties values = new Properties();

    /**
     * Reads the choices from the given file. A null file keeps the choices only while the game
     * runs, which the game uses when it cannot create its data folder.
     */
    public AppSettings(File file) {
        this.file = file;
        load();
    }

    /**
     * The choices of the running game, saved in the data folder. When the data folder cannot be
     * created, the choices still work but are forgotten when the game closes.
     */
    public static synchronized AppSettings shared() {
        if (shared == null) {
            File settingsFile;
            try {
                settingsFile = DataFolder.getFile(FILE_NAME);
            } catch (IllegalStateException noFolder) {
                settingsFile = null;
            }
            shared = new AppSettings(settingsFile);
        }
        return shared;
    }

    // Reads the file. A damaged file counts as an empty one, so every choice gets its default value.
    private void load() {
        if (file == null || !file.isFile()) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException damagedFile) {
            values.clear();
        }
    }

    // Writes all the choices to the file. When the file cannot be written, the choice still
    // works until the game closes, so the player is not stopped by a message.
    private void save() {
        if (file == null) {
            return;
        }
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            values.store(writer, "The choices of the player, written by the game");
        } catch (IOException cannotWrite) {
            // The choice stays in memory, that is enough to keep playing
        }
    }

    // A choice must have a real name, otherwise it could never be read again
    private static void checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A setting needs a name.");
        }
    }

    /**
     * The saved value of a choice, or the default value when the choice was never saved.
     */
    public synchronized String get(String name, String defaultValue) {
        checkName(name);
        return values.getProperty(name, defaultValue);
    }

    /**
     * A choice that is on or off. Anything other than true or false counts as never saved.
     */
    public synchronized boolean getBoolean(String name, boolean defaultValue) {
        String value = get(name, null);
        if ("true".equals(value)) {
            return true;
        }
        if ("false".equals(value)) {
            return false;
        }
        return defaultValue;
    }

    /**
     * A choice that is a whole number. Anything that is not a whole number counts as never saved.
     */
    public synchronized int getInt(String name, int defaultValue) {
        String value = get(name, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException notANumber) {
            return defaultValue;
        }
    }

    /**
     * Saves a choice and writes the file right away.
     */
    public synchronized void set(String name, String value) {
        checkName(name);
        if (value == null) {
            throw new IllegalArgumentException("The setting " + name + " needs a value.");
        }
        values.setProperty(name, value);
        save();
    }

    public void setBoolean(String name, boolean value) {
        set(name, String.valueOf(value));
    }

    public void setInt(String name, int value) {
        set(name, String.valueOf(value));
    }
}
