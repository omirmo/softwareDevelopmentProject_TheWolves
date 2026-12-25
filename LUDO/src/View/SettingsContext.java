package View;

import Model.AppSettings;

/**
 * What a section of the settings window may use. The settings controller gives it to every section.
 *
 * Some choices, like the language, change the text of every screen. Those screens are simply made
 * again, which is easier and safer than changing every label one by one. Making the screens again
 * would end a running game, so a section asks isGameRunning first and offers such a choice only
 * when no game runs.
 */
public interface SettingsContext {

    /**
     * The saved choices of the player.
     */
    AppSettings getSettings();

    /**
     * True when the settings window was opened from a running game.
     */
    boolean isGameRunning();

    /**
     * Closes the settings window, makes every screen again with the new choices and opens the
     * settings window again on the same tab. Only allowed when no game runs.
     */
    void rebuildScreens();
}
