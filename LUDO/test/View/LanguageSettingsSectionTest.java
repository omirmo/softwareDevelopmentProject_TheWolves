package View;

import Model.AppSettings;
import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Unit tests of the language tab of the settings window.
 *
 * Every test gets a new empty folder from JUnit with its own settings file in it, and a fake
 * settings context that only counts how often the screens would be made again.
 * The tab is built without a window. Every test method checks one thing only,
 * and every test puts English back at the end.
 */
public class LanguageSettingsSectionTest {

    @TempDir
    File testFolder;

    private File settingsFile;
    private AppSettings settings;
    private int rebuildCount;

    @BeforeEach
    void createSettings() {
        settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        settings = new AppSettings(settingsFile);
        rebuildCount = 0;
    }

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // A fake settings window around the tab, it says if a game runs and counts the rebuilds
    private SettingsContext fakeContext(boolean gameRunning) {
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
                rebuildCount++;
            }
        };
    }

    // LT01. The list shows the three languages and the language of the screens is chosen in it
    @Test
    void listShowsTheLanguagesWithTheCurrentOne() {
        Texts.setLanguage(Language.ARABIC);
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(false));
        assertEquals(3, section.getLanguageChoice().getItemCount());
        assertEquals(Language.ARABIC, section.getLanguageChoice().getSelectedItem());
    }

    // LT02. Choosing Hebrew saves its code in the settings file, so a new start reads it again
    @Test
    void choosingHebrewSavesTheCode() {
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(false));
        section.getLanguageChoice().setSelectedItem(Language.HEBREW);
        assertEquals("he", new AppSettings(settingsFile).get(LanguageSettingsSection.SETTING_NAME, "none"));
    }

    // LT03. Choosing Arabic changes the texts to Arabic
    @Test
    void choosingArabicChangesTheTexts() {
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(false));
        section.getLanguageChoice().setSelectedItem(Language.ARABIC);
        assertEquals(Language.ARABIC, Texts.getLanguage());
    }

    // LT04. Choosing a new language makes the screens again one time
    @Test
    void choosingALanguageRebuildsOnce() {
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(false));
        section.getLanguageChoice().setSelectedItem(Language.HEBREW);
        assertEquals(1, rebuildCount);
    }

    // LT05. During a game the list is turned off
    @Test
    void listIsOffDuringAGame() {
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(true));
        assertFalse(section.getLanguageChoice().isEnabled());
    }

    // LT06. Opening the tab and choosing the same language again changes nothing
    @Test
    void sameLanguageDoesNotRebuild() {
        LanguageSettingsSection section = new LanguageSettingsSection(fakeContext(false));
        section.getLanguageChoice().setSelectedItem(Language.ENGLISH);
        assertEquals(0, rebuildCount);
    }

    // LT07. The saved code ar makes the game start in Arabic
    @Test
    void savedArabicIsUsedAtTheStart() {
        settings.set(LanguageSettingsSection.SETTING_NAME, "ar");
        LanguageSettingsSection.applySaved(settings);
        assertEquals(Language.ARABIC, Texts.getLanguage());
    }

    // LT08. An unknown saved code makes the game start in English
    @Test
    void unknownSavedCodeGivesEnglish() {
        Texts.setLanguage(Language.HEBREW);
        settings.set(LanguageSettingsSection.SETTING_NAME, "xx");
        LanguageSettingsSection.applySaved(settings);
        assertEquals(Language.ENGLISH, Texts.getLanguage());
    }
}
