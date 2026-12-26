package View;

import Model.AppSettings;
import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of SoundSettingsSection, the Sound tab of the settings window, and of MuteButton.
 *
 * Every test gets a new settings file from JUnit and a small fake of the settings window. The
 * music is turned off in that file, so nothing is heard while the tests run. The tab is never
 * shown on the screen, the tests click its boxes directly. Every test method checks one thing only.
 */
public class SoundSettingsSectionTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private File settingsFile;
    private AppSettings settings;

    @BeforeEach
    void createQuietSettings() {
        settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        settings = new AppSettings(settingsFile);
        settings.setBoolean(SoundChoices.MUSIC, false);
    }

    // The choices of the running game go back to quiet ones, so no other test starts the music
    @AfterEach
    void quietChoicesForTheNextTest() {
        SoundChoices quiet = new SoundChoices();
        quiet.setMusicOn(false);
        SoundChoices.use(quiet);
    }

    // A fake settings window that only gives the settings file and says if a game runs
    private SettingsContext context(boolean gameRunning) {
        return new SettingsContext() {
            @Override
            public AppSettings getSettings() {
                return settings;
            }

            @Override
            public boolean isGameRunning() {
                return gameRunning;
            }

            @Override
            public void rebuildScreens() {
                throw new AssertionError("The Sound tab never needs the screens made again.");
            }
        };
    }

    // Finds a check box of the tab by its text
    private static JCheckBox box(Container tab, String text) {
        for (Component child : allOf(tab)) {
            if (child instanceof JCheckBox && text.equals(((JCheckBox) child).getText())) {
                return (JCheckBox) child;
            }
        }
        throw new AssertionError("No box " + text);
    }

    // The sliders of the tab, the music first and the sounds second
    private static List<JSlider> sliders(Container tab) {
        List<JSlider> found = new ArrayList<>();
        for (Component child : allOf(tab)) {
            if (child instanceof JSlider) {
                found.add((JSlider) child);
            }
        }
        return found;
    }

    private static List<Component> allOf(Container container) {
        List<Component> all = new ArrayList<>();
        for (Component child : container.getComponents()) {
            all.add(child);
            if (child instanceof Container) {
                all.addAll(allOf((Container) child));
            }
        }
        return all;
    }

    // SS01. The tab shows the saved choice of Mute all
    @Test
    void tabShowsSavedMuteAll() {
        settings.setBoolean(SoundChoices.MUTE_ALL, true);

        assertTrue(box(new SoundSettingsSection(context(false)), "Mute all sounds").isSelected());
    }

    // SS02. Clicking Mute all saves it in the settings file
    @Test
    void muteAllIsSaved() {
        box(new SoundSettingsSection(context(false)), "Mute all sounds").doClick();

        assertTrue(new AppSettings(settingsFile).getBoolean(SoundChoices.MUTE_ALL, false));
    }

    // SS03. Turning the sound effects off saves it in the settings file
    @Test
    void effectsOffIsSaved() {
        box(new SoundSettingsSection(context(false)), "Sound effects").doClick();

        assertFalse(new AppSettings(settingsFile).getBoolean(SoundChoices.EFFECTS, true));
    }

    // SS04. While Mute all is on, the music choice is greyed out
    @Test
    void muteAllGreysOutTheOtherChoices() {
        SoundSettingsSection tab = new SoundSettingsSection(context(false));

        box(tab, "Mute all sounds").doClick();

        assertFalse(box(tab, "Background music").isEnabled());
    }

    // SS05. The sound choices can be changed during a game too
    @Test
    void choicesWorkDuringAGame() {
        assertTrue(box(new SoundSettingsSection(context(true)), "Sound effects").isEnabled());
    }

    // SS06. A change in the tab counts right away for the running game
    @Test
    void changeCountsRightAway() {
        box(new SoundSettingsSection(context(false)), "Sound effects").doClick();

        assertFalse(SoundChoices.current().playsEffects());
    }

    // SS07. Moving the music volume saves the new volume
    @Test
    void musicVolumeIsSaved() {
        sliders(new SoundSettingsSection(context(false))).get(0).setValue(30);

        assertEquals(30, new AppSettings(settingsFile).getInt(SoundChoices.MUSIC_VOLUME, 0));
    }

    // SS08. At the start of the game the saved choices become the choices of the running game
    @Test
    void savedChoicesCountAtTheStart() {
        settings.setBoolean(SoundChoices.MUTE_ALL, true);

        SoundSettingsSection.applySaved(settings);

        assertTrue(SoundChoices.current().isMuteAll());
    }

    // MB01. The mute button says Mute while the sound is on
    @Test
    void muteButtonSaysMuteWhileSoundIsOn() {
        assertEquals("Mute", new MuteButton().getText());
    }

    // MB02. The mute button says Unmute while everything is muted
    @Test
    void muteButtonSaysUnmuteWhileMuted() {
        SoundChoices muted = new SoundChoices();
        muted.setMuteAll(true);
        SoundChoices.use(muted);

        assertEquals("Unmute", new MuteButton().getText());
    }

    // SS09. In Hebrew every line of the Sound tab starts on the right, like the rest of the window
    @Test
    void soundTabStartsOnTheRightInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        try {
            assertLinesEndOnTheRight(new SoundSettingsSection(context(false)));
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }

    // Lays the tab out like the window does and checks that every line of its column ends at the
    // right edge, the place where a line starts in Hebrew and Arabic
    private static void assertLinesEndOnTheRight(JPanel tab) {
        tab.setSize(500, 400);
        tab.doLayout();
        Container column = (Container) tab.getComponent(0);
        column.doLayout();
        for (Component line : column.getComponents()) {
            if (!(line instanceof Box.Filler)) {
                assertEquals(column.getWidth(), line.getX() + line.getWidth());
            }
        }
    }
}
