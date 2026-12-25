package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of AppSettings, the file that keeps the choices of the player between runs.
 *
 * Every test gets a new empty folder from JUnit, so the tests never touch the real choices
 * of the game and never depend on each other. Every test method checks one thing only.
 */
public class AppSettingsTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private File settingsFile;
    private AppSettings settings;

    @BeforeEach
    void createSettings() {
        settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        settings = new AppSettings(settingsFile);
    }

    // AS01. A choice that was never saved gives its default value
    @Test
    void missingChoiceGivesDefault() {
        assertEquals("en", settings.get("language", "en"));
    }

    // AS02. A saved choice is read again by a new object, like after the game was closed and opened
    @Test
    void savedChoiceIsReadAfterRestart() {
        settings.set("language", "he");

        assertEquals("he", new AppSettings(settingsFile).get("language", "en"));
    }

    // AS03. Hebrew and Arabic values are kept exactly
    @Test
    void hebrewAndArabicValuesAreKept() {
        settings.set("avatar.name", "זאב");
        settings.set("avatar.other", "ذئب");

        AppSettings reopened = new AppSettings(settingsFile);
        assertEquals("זאב", reopened.get("avatar.name", ""));
        assertEquals("ذئب", reopened.get("avatar.other", ""));
    }

    // AS04. An on or off choice is saved and read back
    @Test
    void booleanChoiceIsKept() {
        settings.setBoolean("look.dark", true);

        assertTrue(new AppSettings(settingsFile).getBoolean("look.dark", false));
    }

    // AS05. A value that is not true or false gives the default value
    @Test
    void wrongBooleanGivesDefault() {
        settings.set("look.dark", "maybe");

        assertFalse(settings.getBoolean("look.dark", false));
    }

    // AS06. A whole number is saved and read back
    @Test
    void numberChoiceIsKept() {
        settings.setInt("sound.volume", 70);

        assertEquals(70, new AppSettings(settingsFile).getInt("sound.volume", 100));
    }

    // AS07. A value that is not a whole number gives the default value
    @Test
    void wrongNumberGivesDefault() {
        settings.set("sound.volume", "loud");

        assertEquals(100, settings.getInt("sound.volume", 100));
    }

    // AS08. A damaged file is read as an empty one, so every choice gets its default value
    @Test
    void damagedFileGivesDefaults() throws IOException {
        Files.writeString(settingsFile.toPath(), "language=\\uZZZZ", StandardCharsets.UTF_8);

        assertEquals("en", new AppSettings(settingsFile).get("language", "en"));
    }

    // AS09. Without a file the choices still work while the game runs
    @Test
    void noFileKeepsChoicesInMemory() {
        AppSettings inMemory = new AppSettings(null);
        inMemory.set("language", "ar");

        assertEquals("ar", inMemory.get("language", "en"));
    }

    // AS10. A folder that cannot be written does not stop the game
    @Test
    void unwritableFileDoesNotStopTheGame() {
        // A folder with the name of the file cannot be written as a file
        File folderInTheWay = new File(testFolder, "inTheWay");
        assertTrue(folderInTheWay.mkdir());
        AppSettings blocked = new AppSettings(folderInTheWay);

        blocked.set("language", "he");

        assertEquals("he", blocked.get("language", "en"));
    }

    // AS11. A choice without a name is refused
    @Test
    void choiceWithoutNameIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> settings.set(" ", "x"));
    }

    // AS12. A choice without a value is refused
    @Test
    void choiceWithoutValueIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> settings.set("language", null));
    }
}
